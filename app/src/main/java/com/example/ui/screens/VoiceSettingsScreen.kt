package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StudioSettings
import com.example.domain.ShahgeeVoiceProfile
import com.example.domain.SystemVoiceOption
import com.example.domain.VoiceProfileCatalog
import com.example.domain.VoiceResponsivenessCatalog
import com.example.ui.theme.DashV35Amber
import com.example.ui.theme.DashV35AmberTint
import com.example.ui.theme.DashV35Emerald
import com.example.ui.theme.DashV35MintTint
import com.example.ui.theme.StudioTheme
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceSettingsScreen(
    settings: StudioSettings,
    isTtsReady: Boolean,
    isSpeaking: Boolean,
    isPlayingAliVoice: Boolean,
    availableSystemVoices: List<SystemVoiceOption>,
    savedBanner: String?,
    onBack: () -> Unit,
    onSelectVoiceProfile: (String) -> Unit,
    onSetSpeechRate: (Float) -> Unit,
    onSetPitch: (Float) -> Unit,
    onSetAutoSpeak: (Boolean) -> Unit,
    onSetPreferredLocale: (String) -> Unit,
    onSetSystemVoiceName: (String) -> Unit,
    onPreviewSpeech: (String) -> Unit,
    onToggleAliVoiceClick: () -> Unit,
    onStopVoiceClick: () -> Unit,
    onResetVoiceDefaults: () -> Unit,
    onClearSavedBanner: () -> Unit,
    onSelectResponsivenessMode: (String) -> Unit = {},
    onSetResponseDelayMs: (Int) -> Unit = {},
    onSetSilenceTimeoutMs: (Long) -> Unit = {},
    onSetVoiceBargeIn: (Boolean) -> Unit = {},
    onSetConciseVoiceReplies: (Boolean) -> Unit = {}
) {
    val palette = StudioTheme.palette
    val snackbarHostState = remember { SnackbarHostState() }
    val activeProfile = VoiceProfileCatalog.findById(settings.voiceProfileId)
    val activeResponsivenessLabel = if (settings.voiceResponsivenessMode == "custom") {
        "Custom"
    } else {
        VoiceResponsivenessCatalog.findById(settings.voiceResponsivenessMode).label
    }

    var previewText by rememberSaveable { mutableStateOf(activeProfile.sampleLine) }
    var sliderSpeed by remember(settings.voiceSpeechRate) { mutableFloatStateOf(settings.voiceSpeechRate) }
    var sliderPitch by remember(settings.voicePitch) { mutableFloatStateOf(settings.voicePitch) }
    var sliderDelayMs by remember(settings.voiceResponseDelayMs) { mutableIntStateOf(settings.voiceResponseDelayMs) }
    var sliderSilenceMs by remember(settings.voiceSilenceTimeoutMs) { mutableLongStateOf(settings.voiceSilenceTimeoutMs) }

    LaunchedEffect(activeProfile.id) {
        previewText = activeProfile.sampleLine
    }

    LaunchedEffect(savedBanner) {
        if (!savedBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(savedBanner)
            onClearSavedBanner()
        }
    }

    val isAudioPlaying = isSpeaking || isPlayingAliVoice
    val wavePhase: Float
    val haloScale: Float
    if (isAudioPlaying) {
        val waveTransition = rememberInfiniteTransition(label = "voice_studio_wave")
        val animatedWavePhase by waveTransition.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = (1100f / sliderSpeed.coerceIn(0.6f, 1.8f)).toInt().coerceIn(500, 1800),
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
        val animatedHaloScale by waveTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "voice_halo_scale"
        )
        wavePhase = animatedWavePhase
        haloScale = animatedHaloScale
    } else {
        wavePhase = 0f
        haloScale = 1.0f
    }

    val locales = listOf(
        "en-US" to "English (US)",
        "en-GB" to "English (UK)",
        "ur-PK" to "Urdu (Pakistan)"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = palette.canvasTop,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.canvasTop.copy(alpha = 0.94f),
                    titleContentColor = palette.ink
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.ink
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = palette.ink, fontWeight = FontWeight.Bold)) {
                                    append("Shahgee ")
                                }
                                withStyle(
                                    SpanStyle(
                                        fontFamily = FontFamily.Serif,
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.secondary
                                    )
                                ) {
                                    append("Voice Configuration")
                                }
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activeProfile.name} • ${formatMultiplier(sliderSpeed)} • ${formatMultiplier(sliderPitch)} • $activeResponsivenessLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.slate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            onResetVoiceDefaults()
                            previewText = VoiceProfileCatalog.findById(VoiceProfileCatalog.DEFAULT_ID).sampleLine
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reset_voice_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", color = palette.primary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(palette.canvasTop, palette.canvasMid, palette.canvasBottom)
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "live_preview_card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_preview_card"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.cardWhite),
                        border = BorderStroke(1.dp, palette.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(68.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .scale(haloScale)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        palette.primary.copy(alpha = if (isAudioPlaying) 0.35f else 0.16f),
                                                        palette.secondary.copy(alpha = 0.08f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                    Image(
                                        painter = painterResource(
                                            id = if (settings.useAliHologram) {
                                                R.drawable.img_ali_hologram
                                            } else {
                                                R.drawable.img_shahgee_hologram_1795295913720
                                            }
                                        ),
                                        contentDescription = if (settings.useAliHologram) "Ali Hologram preview avatar" else "Shahgee Core preview avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                            .border(
                                                2.dp,
                                                Brush.linearGradient(listOf(palette.primary, palette.secondary)),
                                                CircleShape
                                            )
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = activeProfile.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.ink
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (isAudioPlaying) DashV35AmberTint else DashV35MintTint
                                        ) {
                                            Text(
                                                text = when {
                                                    isPlayingAliVoice -> "Ali Voice"
                                                    isSpeaking -> "Speaking"
                                                    isTtsReady -> "TTS Ready"
                                                    else -> "TTS Init"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isAudioPlaying) DashV35Amber else DashV35Emerald,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = activeProfile.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.slate
                                    )
                                }
                            }

                            VoiceAcousticWaveform(
                                phase = wavePhase,
                                isAnimating = isAudioPlaying,
                                speedMultiplier = sliderSpeed,
                                pitchMultiplier = sliderPitch
                            )

                            OutlinedTextField(
                                value = previewText,
                                onValueChange = { previewText = it },
                                label = { Text("Sample voice script") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("voice_preview_input"),
                                maxLines = 3,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = palette.cardSoft,
                                    unfocusedContainerColor = palette.cardSoft,
                                    focusedBorderColor = palette.primary,
                                    unfocusedBorderColor = palette.border,
                                    focusedTextColor = palette.ink,
                                    unfocusedTextColor = palette.ink
                                )
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val script = previewText.trim().ifBlank { activeProfile.sampleLine }
                                        onPreviewSpeech(script)
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("preview_tts_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Test Shahgee Voice")
                                }

                                OutlinedButton(
                                    onClick = onToggleAliVoiceClick,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("preview_ali_voice_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isPlayingAliVoice) DashV35Amber else palette.secondary.copy(alpha = 0.4f)
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isPlayingAliVoice) DashV35AmberTint else palette.secondaryTint,
                                        contentColor = if (isPlayingAliVoice) palette.ink else palette.secondary
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingAliVoice) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isPlayingAliVoice) "Stop Ali Voice" else "Ali Voice")
                                }

                                if (isAudioPlaying) {
                                    OutlinedButton(
                                        onClick = onStopVoiceClick,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("stop_preview_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, DashV35Amber),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = DashV35AmberTint,
                                            contentColor = palette.ink
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stop,
                                            contentDescription = null,
                                            tint = DashV35Amber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Stop")
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "tuning_sliders_card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_tuning_card"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.cardWhite),
                        border = BorderStroke(1.dp, palette.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = palette.primary
                                )
                                Text(
                                    text = "Playback Speed & Pitch",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.ink
                                )
                            }

                            // Playback speed slider
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Speed,
                                            contentDescription = null,
                                            tint = palette.secondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Text(
                                            text = "Playback Speed",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.ink
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.primaryTint
                                    ) {
                                        Text(
                                            text = formatMultiplier(sliderSpeed),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Slider(
                                    value = sliderSpeed,
                                    onValueChange = { sliderSpeed = it },
                                    onValueChangeFinished = { onSetSpeechRate(sliderSpeed) },
                                    valueRange = 0.50f..2.00f,
                                    steps = 29,
                                    colors = SliderDefaults.colors(
                                        thumbColor = palette.primary,
                                        activeTrackColor = palette.primary,
                                        inactiveTrackColor = palette.border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("voice_speed_slider")
                                )

                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(0.75f, 1.00f, 1.25f, 1.50f).forEach { preset ->
                                        val selected = abs(sliderSpeed - preset) < 0.03f
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                sliderSpeed = preset
                                                onSetSpeechRate(preset)
                                            },
                                            label = { Text(formatMultiplier(preset)) },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.railNavy,
                                                selectedLabelColor = Color.White,
                                                containerColor = palette.cardSoft,
                                                labelColor = palette.slate
                                            )
                                        )
                                    }
                                }
                            }

                            // Pitch slider
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GraphicEq,
                                            contentDescription = null,
                                            tint = palette.secondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Text(
                                            text = "Voice Pitch",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.ink
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.secondaryTint
                                    ) {
                                        Text(
                                            text = formatMultiplier(sliderPitch),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.secondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Slider(
                                    value = sliderPitch,
                                    onValueChange = { sliderPitch = it },
                                    onValueChangeFinished = { onSetPitch(sliderPitch) },
                                    valueRange = 0.60f..1.60f,
                                    steps = 19,
                                    colors = SliderDefaults.colors(
                                        thumbColor = palette.secondary,
                                        activeTrackColor = palette.secondary,
                                        inactiveTrackColor = palette.border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("voice_pitch_slider")
                                )

                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        0.85f to "Deep 0.85x",
                                        1.00f to "Natural 1.00x",
                                        1.20f to "Bright 1.20x"
                                    ).forEach { (preset, label) ->
                                        val selected = abs(sliderPitch - preset) < 0.03f
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                sliderPitch = preset
                                                onSetPitch(preset)
                                            },
                                            label = { Text(label) },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.railNavy,
                                                selectedLabelColor = Color.White,
                                                containerColor = palette.cardSoft,
                                                labelColor = palette.slate
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "responsiveness_card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_responsiveness_card"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.cardWhite),
                        border = BorderStroke(1.dp, palette.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = palette.primary
                                    )
                                    Text(
                                        text = "Assistant Responsiveness",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.ink
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = palette.secondaryTint
                                ) {
                                    Text(
                                        text = activeResponsivenessLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.secondary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VoiceResponsivenessCatalog.all.forEach { preset ->
                                    val selected = settings.voiceResponsivenessMode == preset.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            sliderDelayMs = preset.responseDelayMs
                                            sliderSilenceMs = preset.silenceTimeoutMs
                                            onSelectResponsivenessMode(preset.id)
                                        },
                                        label = { Text(preset.label) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("responsiveness_preset_${preset.id}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.railNavy,
                                            selectedLabelColor = Color.White,
                                            containerColor = palette.cardSoft,
                                            labelColor = palette.slate
                                        )
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Timer,
                                            contentDescription = null,
                                            tint = palette.secondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Text(
                                            text = "Reply Cadence Delay",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.ink
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.primaryTint
                                    ) {
                                        Text(
                                            text = if (sliderDelayMs == 0) "0 ms (Instant)" else "${sliderDelayMs} ms",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Slider(
                                    value = sliderDelayMs.toFloat(),
                                    onValueChange = { sliderDelayMs = it.toInt() },
                                    onValueChangeFinished = { onSetResponseDelayMs(sliderDelayMs) },
                                    valueRange = 0f..600f,
                                    steps = 11,
                                    colors = SliderDefaults.colors(
                                        thumbColor = palette.primary,
                                        activeTrackColor = palette.primary,
                                        inactiveTrackColor = palette.border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("voice_response_delay_slider")
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Listening Silence Cutoff",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.secondaryTint
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "%.1fs", sliderSilenceMs / 1000f),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.secondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Slider(
                                    value = sliderSilenceMs.toFloat(),
                                    onValueChange = { sliderSilenceMs = it.toLong() },
                                    onValueChangeFinished = { onSetSilenceTimeoutMs(sliderSilenceMs) },
                                    valueRange = 1000f..4000f,
                                    steps = 5,
                                    colors = SliderDefaults.colors(
                                        thumbColor = palette.secondary,
                                        activeTrackColor = palette.secondary,
                                        inactiveTrackColor = palette.border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("voice_silence_timeout_slider")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Speak-to-Interrupt (Barge-In)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink
                                    )
                                    Text(
                                        text = "Stop Shahgee voice playback immediately when you tap Speak",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.slate
                                    )
                                }
                                Switch(
                                    checked = settings.voiceBargeInEnabled,
                                    onCheckedChange = onSetVoiceBargeIn,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = palette.primary
                                    ),
                                    modifier = Modifier.testTag("voice_barge_in_switch")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Fast Voice Briefs",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink
                                    )
                                    Text(
                                        text = "Keep spoken replies crisp (~240 chars) for faster back-and-forth",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.slate
                                    )
                                }
                                Switch(
                                    checked = settings.conciseVoiceReplies,
                                    onCheckedChange = onSetConciseVoiceReplies,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = palette.secondary
                                    ),
                                    modifier = Modifier.testTag("voice_concise_replies_switch")
                                )
                            }
                        }
                    }
                }

                item(key = "voice_profiles_header") {
                    Column(
                        modifier = Modifier.testTag("voice_profiles_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Shahgee Voice Profiles",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.ink
                        )

                        VoiceProfileCatalog.all.forEach { profile ->
                            val isSelected = settings.voiceProfileId == profile.id
                            VoiceProfileCard(
                                profile = profile,
                                isSelected = isSelected,
                                onClick = { onSelectVoiceProfile(profile.id) }
                            )
                        }
                    }
                }

                item(key = "locale_and_system_voices") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.cardWhite),
                        border = BorderStroke(1.dp, palette.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Auto-speak Shahgee replies",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink
                                    )
                                    Text(
                                        text = "Read answers aloud automatically in Chat & Workspaces",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.slate
                                    )
                                }
                                Switch(
                                    checked = settings.autoSpeakReplies,
                                    onCheckedChange = onSetAutoSpeak,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = palette.primary
                                    ),
                                    modifier = Modifier.testTag("voice_auto_speak_switch")
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Speech Language & Region",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.ink
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    locales.forEach { (tag, label) ->
                                        val selected = settings.preferredLocaleTag == tag
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSetPreferredLocale(tag) },
                                            label = { Text(label) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("voice_locale_$tag"),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.railNavy,
                                                selectedLabelColor = Color.White,
                                                containerColor = palette.cardSoft,
                                                labelColor = palette.slate
                                            )
                                        )
                                    }
                                }
                            }

                            if (availableSystemVoices.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Installed Device TTS Engine Voice",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = settings.systemVoiceName.isBlank(),
                                            onClick = { onSetSystemVoiceName("") },
                                            label = { Text("Auto Match") },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("system_voice_auto_chip"),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.primary,
                                                selectedLabelColor = Color.White,
                                                containerColor = palette.cardSoft,
                                                labelColor = palette.slate
                                            )
                                        )
                                        availableSystemVoices.forEachIndexed { idx, voiceOption ->
                                            val selected = settings.systemVoiceName == voiceOption.name
                                            FilterChip(
                                                selected = selected,
                                                onClick = { onSetSystemVoiceName(voiceOption.name) },
                                                label = { Text(voiceOption.label) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("system_voice_$idx"),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = palette.primary,
                                                    selectedLabelColor = Color.White,
                                                    containerColor = palette.cardSoft,
                                                    labelColor = palette.slate
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceProfileCard(
    profile: ShahgeeVoiceProfile,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = StudioTheme.palette
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_profile_${profile.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) palette.cardWhite else palette.cardSoft
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) palette.primary else palette.border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isSelected) palette.primary else palette.secondaryTint,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = profile.icon,
                        contentDescription = "${profile.name} icon",
                        tint = if (isSelected) Color.White else palette.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.secondaryTint
                    ) {
                        Text(
                            text = profile.trait,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = profile.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.slate
                )
                Text(
                    text = "Speed ${formatMultiplier(profile.speechRate)} • Pitch ${formatMultiplier(profile.pitch)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected voice profile",
                    tint = DashV35Emerald,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun VoiceAcousticWaveform(
    phase: Float,
    isAnimating: Boolean,
    speedMultiplier: Float,
    pitchMultiplier: Float
) {
    val palette = StudioTheme.palette
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.cardSoft,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val barCount = 26
            val gap = size.width / barCount
            val barWidth = (gap * 0.52f).coerceAtLeast(3.dp.toPx())
            val centerY = size.height / 2f
            val freq = 0.55f + (pitchMultiplier - 0.6f) * 0.45f
            val ampScale = if (isAnimating) 1f else 0.42f

            for (i in 0 until barCount) {
                val wave = sin(i * freq + (if (isAnimating) phase else 0.8f * speedMultiplier))
                val norm = (0.28f + 0.72f * abs(wave)) * ampScale
                val barHeight = (size.height * norm).coerceAtLeast(4.dp.toPx())
                val x = i * gap + (gap - barWidth) / 2f
                val color = if (i % 3 == 0) palette.secondary else palette.primary
                drawRoundRect(
                    color = color.copy(alpha = if (isAnimating) 0.9f else 0.48f),
                    topLeft = Offset(x, centerY - barHeight / 2f),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}

private fun formatMultiplier(value: Float): String =
    String.format(Locale.US, "%.2fx", value)
