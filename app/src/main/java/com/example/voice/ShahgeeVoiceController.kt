package com.example.voice

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.R
import com.example.domain.SystemVoiceOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class ShahgeeVoiceController(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isPlayingAliVoice = MutableStateFlow(false)
    val isPlayingAliVoice: StateFlow<Boolean> = _isPlayingAliVoice.asStateFlow()

    private val _availableSystemVoices = MutableStateFlow<List<SystemVoiceOption>>(emptyList())
    val availableSystemVoices: StateFlow<List<SystemVoiceOption>> = _availableSystemVoices.asStateFlow()

    private val mainHandler = Handler(Looper.getMainLooper())
    private var pendingSpeakRunnable: Runnable? = null

    private var currentLocaleTag: String = "en-US"
    private var currentSpeechRate: Float = 1.00f
    private var currentPitch: Float = 1.00f
    private var currentSystemVoiceName: String = ""
    private var currentResponseDelayMs: Int = 180
    private var currentConciseVoiceReplies: Boolean = false

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                refreshAvailableVoices()
                applyAllTtsSettings()
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })
                _isReady.value = true
            } else {
                _isReady.value = false
            }
        }
    }

    fun applyVoiceSettings(
        localeTag: String,
        speechRate: Float,
        pitch: Float,
        systemVoiceName: String,
        responseDelayMs: Int = currentResponseDelayMs,
        conciseVoiceReplies: Boolean = currentConciseVoiceReplies
    ) {
        currentLocaleTag = localeTag
        currentSpeechRate = speechRate.coerceIn(0.50f, 2.00f)
        currentPitch = pitch.coerceIn(0.60f, 1.60f)
        currentSystemVoiceName = systemVoiceName
        currentResponseDelayMs = responseDelayMs.coerceIn(0, 600)
        currentConciseVoiceReplies = conciseVoiceReplies
        if (_isReady.value) {
            applyAllTtsSettings()
        }
    }

    fun setLocale(localeTag: String) {
        currentLocaleTag = localeTag
        if (_isReady.value) {
            applyLocale(localeTag)
        }
    }

    private fun refreshAvailableVoices() {
        val rawVoices = runCatching { tts?.voices }.getOrNull().orEmpty()
        val mapped = rawVoices
            .filter { voice ->
                val lang = voice.locale?.language.orEmpty()
                lang == "en" || lang == "ur"
            }
            .sortedWith(compareByDescending<Voice> { it.quality }.thenBy { it.locale?.toLanguageTag().orEmpty() })
            .take(10)
            .mapIndexed { idx, voice ->
                val locTag = voice.locale?.toLanguageTag().orEmpty().ifBlank { "en-US" }
                val qualityTag = when {
                    voice.quality >= Voice.QUALITY_HIGH -> "HD"
                    voice.quality >= Voice.QUALITY_NORMAL -> "Std"
                    else -> "Compact"
                }
                SystemVoiceOption(
                    name = voice.name,
                    localeTag = locTag,
                    label = "${locTag.uppercase()} Voice ${idx + 1} ($qualityTag)",
                    isNetworkRequired = voice.isNetworkConnectionRequired
                )
            }
        _availableSystemVoices.value = mapped
    }

    private fun applyAllTtsSettings() {
        applyLocale(currentLocaleTag)
        tts?.setSpeechRate(currentSpeechRate)
        tts?.setPitch(currentPitch)
        if (currentSystemVoiceName.isNotBlank()) {
            val matched = runCatching {
                tts?.voices?.firstOrNull { it.name == currentSystemVoiceName }
            }.getOrNull()
            if (matched != null) {
                runCatching { tts?.voice = matched }
            }
        }
    }

    private fun applyLocale(localeTag: String) {
        val locale = Locale.forLanguageTag(localeTag)
        val result = tts?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.language = Locale.US
        }
    }

    fun speak(text: String) {
        if (!_isReady.value || text.isBlank()) return
        cancelPendingSpeak()
        stopAliVoice()
        applyAllTtsSettings()
        val maxChars = if (currentConciseVoiceReplies) 240 else 500
        val sanitized = text
            .replace("[Sample AI Output — Firebase AI Logic not connected]", "Sample AI output.")
            .trim()
            .take(maxChars)

        val speakAction = Runnable {
            pendingSpeakRunnable = null
            if (_isReady.value && sanitized.isNotBlank()) {
                tts?.speak(sanitized, TextToSpeech.QUEUE_FLUSH, null, "shahgee_${System.currentTimeMillis()}")
            }
        }
        if (currentResponseDelayMs <= 0) {
            speakAction.run()
        } else {
            pendingSpeakRunnable = speakAction
            mainHandler.postDelayed(speakAction, currentResponseDelayMs.toLong())
        }
    }

    private fun cancelPendingSpeak() {
        pendingSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingSpeakRunnable = null
    }

    fun playAliVoice(): Boolean {
        if (_isPlayingAliVoice.value) {
            stopAliVoice()
            return false
        }
        tts?.stop()
        _isSpeaking.value = false
        releaseMediaPlayer()

        val player = runCatching { MediaPlayer.create(appContext, R.raw.ali_voice) }.getOrNull()
            ?: return false
        mediaPlayer = player
        player.setOnCompletionListener {
            releaseMediaPlayer()
        }
        player.setOnErrorListener { _, _, _ ->
            releaseMediaPlayer()
            true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                player.playbackParams = PlaybackParams()
                    .setSpeed(currentSpeechRate.coerceIn(0.50f, 2.00f))
                    .setPitch(currentPitch.coerceIn(0.60f, 1.60f))
            }
        }
        return runCatching {
            player.start()
            _isPlayingAliVoice.value = true
            true
        }.getOrElse {
            releaseMediaPlayer()
            false
        }
    }

    fun stopAliVoice() {
        releaseMediaPlayer()
    }

    private fun releaseMediaPlayer() {
        runCatching {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
        }
        mediaPlayer = null
        _isPlayingAliVoice.value = false
    }

    fun stop() {
        cancelPendingSpeak()
        tts?.stop()
        _isSpeaking.value = false
        stopAliVoice()
    }

    fun shutdown() {
        cancelPendingSpeak()
        tts?.stop()
        tts?.shutdown()
        tts = null
        _isReady.value = false
        _isSpeaking.value = false
        releaseMediaPlayer()
    }
}
