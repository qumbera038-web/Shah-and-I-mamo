package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.ShahgeeModelCatalog
import com.example.domain.VoiceProfileCatalog
import com.example.domain.VoiceResponsivenessCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "shahgee_v200_settings")

data class StudioSettings(
    val autoSpeakReplies: Boolean = true,
    val hologramPulseEnabled: Boolean = true,
    val useAliHologram: Boolean = true,
    val preferredLocaleTag: String = "en-US",
    val voiceProfileId: String = VoiceProfileCatalog.DEFAULT_ID,
    val voiceSpeechRate: Float = 1.00f,
    val voicePitch: Float = 1.00f,
    val systemVoiceName: String = "",
    val voiceResponsivenessMode: String = VoiceResponsivenessCatalog.DEFAULT_ID,
    val voiceResponseDelayMs: Int = 180,
    val voiceSilenceTimeoutMs: Long = 2000L,
    val voiceBargeInEnabled: Boolean = true,
    val conciseVoiceReplies: Boolean = false,
    val customBrainDirective: String = "",
    val selectedModelId: String = ShahgeeModelCatalog.MERGED_ID,
    val mergedMemberIds: Set<String> = ShahgeeModelCatalog.defaultMergedMemberIds,
    val localServerUrl: String = "",
    val pinnedWorkspaceIds: List<String> = DEFAULT_PINNED_WORKSPACE_IDS,
    val activeWorkspaceId: String = "",
    val dynamicWorkspacePalette: Boolean = true
)

val DEFAULT_PINNED_WORKSPACE_IDS = listOf("ai_brain", "code_studio", "memory_knowledge")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak_replies")
        val HOLOGRAM_PULSE = booleanPreferencesKey("hologram_pulse_enabled")
        val USE_ALI_HOLOGRAM = booleanPreferencesKey("use_ali_hologram")
        val LOCALE_TAG = stringPreferencesKey("preferred_locale_tag")
        val VOICE_PROFILE_ID = stringPreferencesKey("voice_profile_id")
        val VOICE_SPEECH_RATE = floatPreferencesKey("voice_speech_rate")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val SYSTEM_VOICE_NAME = stringPreferencesKey("system_voice_name")
        val VOICE_RESPONSIVENESS_MODE = stringPreferencesKey("voice_responsiveness_mode")
        val VOICE_RESPONSE_DELAY_MS = intPreferencesKey("voice_response_delay_ms")
        val VOICE_SILENCE_TIMEOUT_MS = longPreferencesKey("voice_silence_timeout_ms")
        val VOICE_BARGE_IN_ENABLED = booleanPreferencesKey("voice_barge_in_enabled")
        val CONCISE_VOICE_REPLIES = booleanPreferencesKey("concise_voice_replies")
        val BRAIN_DIRECTIVE = stringPreferencesKey("custom_brain_directive")
        val SELECTED_MODEL_ID = stringPreferencesKey("selected_model_id")
        val MERGED_MEMBER_IDS = stringSetPreferencesKey("merged_member_ids")
        val LOCAL_SERVER_URL = stringPreferencesKey("local_server_url")
        val PINNED_WORKSPACE_IDS = stringPreferencesKey("pinned_workspace_ids_ordered")
        val ACTIVE_WORKSPACE_ID = stringPreferencesKey("active_workspace_id")
        val DYNAMIC_WORKSPACE_PALETTE = booleanPreferencesKey("dynamic_workspace_palette")
    }

    val settings: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val rawMembers = prefs[Keys.MERGED_MEMBER_IDS]
        StudioSettings(
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK] ?: true,
            hologramPulseEnabled = prefs[Keys.HOLOGRAM_PULSE] ?: true,
            useAliHologram = prefs[Keys.USE_ALI_HOLOGRAM] ?: true,
            preferredLocaleTag = prefs[Keys.LOCALE_TAG] ?: "en-US",
            voiceProfileId = prefs[Keys.VOICE_PROFILE_ID] ?: VoiceProfileCatalog.DEFAULT_ID,
            voiceSpeechRate = (prefs[Keys.VOICE_SPEECH_RATE] ?: 1.00f).coerceIn(0.50f, 2.00f),
            voicePitch = (prefs[Keys.VOICE_PITCH] ?: 1.00f).coerceIn(0.60f, 1.60f),
            systemVoiceName = prefs[Keys.SYSTEM_VOICE_NAME] ?: "",
            voiceResponsivenessMode = prefs[Keys.VOICE_RESPONSIVENESS_MODE] ?: VoiceResponsivenessCatalog.DEFAULT_ID,
            voiceResponseDelayMs = (prefs[Keys.VOICE_RESPONSE_DELAY_MS] ?: 180).coerceIn(0, 600),
            voiceSilenceTimeoutMs = (prefs[Keys.VOICE_SILENCE_TIMEOUT_MS] ?: 2000L).coerceIn(1000L, 4000L),
            voiceBargeInEnabled = prefs[Keys.VOICE_BARGE_IN_ENABLED] ?: true,
            conciseVoiceReplies = prefs[Keys.CONCISE_VOICE_REPLIES] ?: false,
            customBrainDirective = prefs[Keys.BRAIN_DIRECTIVE] ?: "",
            selectedModelId = prefs[Keys.SELECTED_MODEL_ID] ?: ShahgeeModelCatalog.MERGED_ID,
            mergedMemberIds = if (rawMembers.isNullOrEmpty()) {
                ShahgeeModelCatalog.defaultMergedMemberIds
            } else {
                rawMembers
            },
            localServerUrl = prefs[Keys.LOCAL_SERVER_URL] ?: "",
            pinnedWorkspaceIds = prefs[Keys.PINNED_WORKSPACE_IDS]?.let { raw ->
                if (raw == "__EMPTY__") {
                    emptyList()
                } else {
                    raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                }
            } ?: DEFAULT_PINNED_WORKSPACE_IDS,
            activeWorkspaceId = prefs[Keys.ACTIVE_WORKSPACE_ID] ?: "",
            dynamicWorkspacePalette = prefs[Keys.DYNAMIC_WORKSPACE_PALETTE] ?: true
        )
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setHologramPulse(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.HOLOGRAM_PULSE] = enabled }
    }

    suspend fun setUseAliHologram(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.USE_ALI_HOLOGRAM] = enabled }
    }

    suspend fun setPreferredLocale(localeTag: String) {
        context.studioDataStore.edit { it[Keys.LOCALE_TAG] = localeTag }
    }

    suspend fun setVoiceProfile(profileId: String, speechRate: Float, pitch: Float) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.VOICE_PROFILE_ID] = profileId
            prefs[Keys.VOICE_SPEECH_RATE] = speechRate.coerceIn(0.50f, 2.00f)
            prefs[Keys.VOICE_PITCH] = pitch.coerceIn(0.60f, 1.60f)
        }
    }

    suspend fun setVoiceSpeechRate(rate: Float) {
        context.studioDataStore.edit { it[Keys.VOICE_SPEECH_RATE] = rate.coerceIn(0.50f, 2.00f) }
    }

    suspend fun setVoicePitch(pitch: Float) {
        context.studioDataStore.edit { it[Keys.VOICE_PITCH] = pitch.coerceIn(0.60f, 1.60f) }
    }

    suspend fun setSystemVoiceName(voiceName: String) {
        context.studioDataStore.edit { it[Keys.SYSTEM_VOICE_NAME] = voiceName }
    }

    suspend fun setVoiceResponsivenessPreset(
        modeId: String,
        responseDelayMs: Int,
        silenceTimeoutMs: Long
    ) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.VOICE_RESPONSIVENESS_MODE] = modeId
            prefs[Keys.VOICE_RESPONSE_DELAY_MS] = responseDelayMs.coerceIn(0, 600)
            prefs[Keys.VOICE_SILENCE_TIMEOUT_MS] = silenceTimeoutMs.coerceIn(1000L, 4000L)
        }
    }

    suspend fun setVoiceResponseDelayMs(delayMs: Int) {
        context.studioDataStore.edit { prefs ->
            val clamped = delayMs.coerceIn(0, 600)
            prefs[Keys.VOICE_RESPONSE_DELAY_MS] = clamped
            prefs[Keys.VOICE_RESPONSIVENESS_MODE] =
                VoiceResponsivenessCatalog.all.firstOrNull { it.responseDelayMs == clamped }?.id ?: "custom"
        }
    }

    suspend fun setVoiceSilenceTimeoutMs(timeoutMs: Long) {
        context.studioDataStore.edit { prefs ->
            val clamped = timeoutMs.coerceIn(1000L, 4000L)
            prefs[Keys.VOICE_SILENCE_TIMEOUT_MS] = clamped
            prefs[Keys.VOICE_RESPONSIVENESS_MODE] =
                VoiceResponsivenessCatalog.all.firstOrNull { it.silenceTimeoutMs == clamped }?.id ?: "custom"
        }
    }

    suspend fun setVoiceBargeInEnabled(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.VOICE_BARGE_IN_ENABLED] = enabled }
    }

    suspend fun setConciseVoiceReplies(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.CONCISE_VOICE_REPLIES] = enabled }
    }

    suspend fun resetVoiceTuning() {
        val defaultProfile = VoiceProfileCatalog.findById(VoiceProfileCatalog.DEFAULT_ID)
        val defaultResp = VoiceResponsivenessCatalog.findById(VoiceResponsivenessCatalog.DEFAULT_ID)
        context.studioDataStore.edit { prefs ->
            prefs[Keys.VOICE_PROFILE_ID] = defaultProfile.id
            prefs[Keys.VOICE_SPEECH_RATE] = defaultProfile.speechRate
            prefs[Keys.VOICE_PITCH] = defaultProfile.pitch
            prefs[Keys.SYSTEM_VOICE_NAME] = ""
            prefs[Keys.VOICE_RESPONSIVENESS_MODE] = defaultResp.id
            prefs[Keys.VOICE_RESPONSE_DELAY_MS] = defaultResp.responseDelayMs
            prefs[Keys.VOICE_SILENCE_TIMEOUT_MS] = defaultResp.silenceTimeoutMs
            prefs[Keys.VOICE_BARGE_IN_ENABLED] = true
            prefs[Keys.CONCISE_VOICE_REPLIES] = false
        }
    }

    suspend fun setCustomBrainDirective(directive: String) {
        context.studioDataStore.edit { it[Keys.BRAIN_DIRECTIVE] = directive.trim() }
    }

    suspend fun setSelectedModelId(modelId: String) {
        context.studioDataStore.edit { it[Keys.SELECTED_MODEL_ID] = modelId }
    }

    suspend fun setMergedMemberIds(memberIds: Set<String>) {
        val safeSet = memberIds.ifEmpty { ShahgeeModelCatalog.defaultMergedMemberIds }
        context.studioDataStore.edit { it[Keys.MERGED_MEMBER_IDS] = safeSet }
    }

    suspend fun setLocalServerUrl(url: String) {
        context.studioDataStore.edit { it[Keys.LOCAL_SERVER_URL] = url.trim().trimEnd('/') }
    }

    suspend fun setPinnedWorkspaces(workspaceIds: List<String>) {
        val cleaned = workspaceIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        context.studioDataStore.edit { prefs ->
            prefs[Keys.PINNED_WORKSPACE_IDS] = if (cleaned.isEmpty()) "__EMPTY__" else cleaned.joinToString(",")
        }
    }

    suspend fun setActiveWorkspaceId(workspaceId: String) {
        context.studioDataStore.edit { it[Keys.ACTIVE_WORKSPACE_ID] = workspaceId.trim() }
    }

    suspend fun setDynamicWorkspacePalette(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.DYNAMIC_WORKSPACE_PALETTE] = enabled }
    }

    suspend fun ensureDefaultSettingsInitialized() {
        val defaultVoice = VoiceProfileCatalog.findById(VoiceProfileCatalog.DEFAULT_ID)
        val defaultResp = VoiceResponsivenessCatalog.findById(VoiceResponsivenessCatalog.DEFAULT_ID)
        context.studioDataStore.edit { prefs ->
            if (Keys.AUTO_SPEAK !in prefs) prefs[Keys.AUTO_SPEAK] = true
            if (Keys.HOLOGRAM_PULSE !in prefs) prefs[Keys.HOLOGRAM_PULSE] = true
            if (Keys.USE_ALI_HOLOGRAM !in prefs) prefs[Keys.USE_ALI_HOLOGRAM] = true
            if (Keys.LOCALE_TAG !in prefs) prefs[Keys.LOCALE_TAG] = "en-US"
            if (Keys.VOICE_PROFILE_ID !in prefs) prefs[Keys.VOICE_PROFILE_ID] = defaultVoice.id
            if (Keys.VOICE_SPEECH_RATE !in prefs) prefs[Keys.VOICE_SPEECH_RATE] = defaultVoice.speechRate
            if (Keys.VOICE_PITCH !in prefs) prefs[Keys.VOICE_PITCH] = defaultVoice.pitch
            if (Keys.SYSTEM_VOICE_NAME !in prefs) prefs[Keys.SYSTEM_VOICE_NAME] = ""
            if (Keys.VOICE_RESPONSIVENESS_MODE !in prefs) prefs[Keys.VOICE_RESPONSIVENESS_MODE] = defaultResp.id
            if (Keys.VOICE_RESPONSE_DELAY_MS !in prefs) prefs[Keys.VOICE_RESPONSE_DELAY_MS] = defaultResp.responseDelayMs
            if (Keys.VOICE_SILENCE_TIMEOUT_MS !in prefs) prefs[Keys.VOICE_SILENCE_TIMEOUT_MS] = defaultResp.silenceTimeoutMs
            if (Keys.VOICE_BARGE_IN_ENABLED !in prefs) prefs[Keys.VOICE_BARGE_IN_ENABLED] = true
            if (Keys.CONCISE_VOICE_REPLIES !in prefs) prefs[Keys.CONCISE_VOICE_REPLIES] = false
            if (Keys.SELECTED_MODEL_ID !in prefs) prefs[Keys.SELECTED_MODEL_ID] = ShahgeeModelCatalog.MERGED_ID
            if (Keys.MERGED_MEMBER_IDS !in prefs) prefs[Keys.MERGED_MEMBER_IDS] = ShahgeeModelCatalog.defaultMergedMemberIds
            if (Keys.PINNED_WORKSPACE_IDS !in prefs) {
                prefs[Keys.PINNED_WORKSPACE_IDS] = DEFAULT_PINNED_WORKSPACE_IDS.joinToString(",")
            }
            if (Keys.ACTIVE_WORKSPACE_ID !in prefs) prefs[Keys.ACTIVE_WORKSPACE_ID] = ""
            if (Keys.DYNAMIC_WORKSPACE_PALETTE !in prefs) prefs[Keys.DYNAMIC_WORKSPACE_PALETTE] = true
        }
    }
}
