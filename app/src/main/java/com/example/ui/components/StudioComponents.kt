package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiResponse
import com.example.domain.WorkspaceModule
import com.example.ui.theme.StudioTheme

@Composable
fun ShahgeeHologramCard(
    isSpeaking: Boolean,
    isPlayingAliVoice: Boolean = false,
    pulseEnabled: Boolean,
    useAliHologram: Boolean = true,
    activeModelLabel: String = "Shahgee Fusion (Merged)",
    onSpeakClick: () -> Unit,
    onVoiceTestClick: () -> Unit,
    onStopVoiceClick: () -> Unit,
    onOpenChatClick: () -> Unit,
    onToggleAliVoiceClick: () -> Unit = {},
    onToggleHologramClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isAudioActive = isSpeaking || isPlayingAliVoice
    val effectiveScale = if (pulseEnabled || isAudioActive) {
        val transition = rememberInfiniteTransition(label = "shahgee_pulse")
        val haloScale by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = if (isAudioActive) 1.07f else 1.02f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isAudioActive) 650 else 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo_scale"
        )
        haloScale
    } else {
        1.0f
    }

    val palette = StudioTheme.palette
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shahgee_hologram_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.darkPrimary.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(124.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(122.dp)
                        .scale(effectiveScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    palette.darkPrimary.copy(alpha = if (isAudioActive) 0.45f else 0.25f),
                                    palette.darkPrimaryDim,
                                    palette.night
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(
                        id = if (useAliHologram) {
                            R.drawable.img_ali_hologram
                        } else {
                            R.drawable.img_shahgee_hologram_1795295913720
                        }
                    ),
                    contentDescription = if (useAliHologram) "Ali Raza hologram emblem" else "Shahgee hologram emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(palette.darkPrimary, palette.darkSecondary)),
                            shape = CircleShape
                        )
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.shahgee_name),
                color = palette.darkTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(R.string.shahgee_tagline),
                color = palette.darkPrimary,
                fontSize = 12.sp,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.darkSecondary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, palette.darkSecondary.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("active_model_pill")
            ) {
                Text(
                    text = activeModelLabel,
                    color = palette.darkSecondary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSpeakClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("speak_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_speak),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isSpeaking) {
                    OutlinedButton(
                        onClick = onStopVoiceClick,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("stop_voice_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.darkSecondary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.darkSecondary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_stop_voice))
                    }
                } else {
                    OutlinedButton(
                        onClick = onVoiceTestClick,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("voice_test_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.darkBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.darkTextPrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = palette.darkSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_voice_test))
                    }
                }

                OutlinedButton(
                    onClick = onOpenChatClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_shahgee_chat_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.darkPrimary.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.darkPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Chat")
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleAliVoiceClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ali_voice_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isPlayingAliVoice) palette.darkSecondary else palette.darkPrimary.copy(alpha = 0.45f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isPlayingAliVoice) palette.darkSecondary.copy(alpha = 0.16f) else Color.Transparent,
                        contentColor = if (isPlayingAliVoice) palette.darkSecondary else palette.darkTextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (isPlayingAliVoice) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = if (isPlayingAliVoice) palette.darkSecondary else palette.darkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPlayingAliVoice) "Stop Ali Voice" else "Ali Voice",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = onToggleHologramClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_hologram_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.darkBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.darkSecondary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (useAliHologram) "Ali Hologram" else "Shahgee Core",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun AiNoticeBanner(
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("firebase_ai_notice_banner"),
        shape = RoundedCornerShape(14.dp),
        color = palette.darkSecondary.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, palette.darkSecondary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Sample AI mode notice",
                tint = palette.darkSecondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Sample Preview Mode",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.darkSecondary
                )
                Text(
                    text = "Set GEMINI_API_KEY in Secrets (for Gemini & Gemma 3) or add a local Ollama/OpenAI URL in AI Brain (for Gemma, Dolphin & Qwen 2.5).",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.darkTextSecondary
                )
            }
        }
    }
}

@Composable
fun AiResponseCard(
    response: AiResponse,
    onReadAloud: () -> Unit,
    onSaveToMemory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (response.isSampleMode) {
            AiNoticeBanner()
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_response_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = palette.cardElevated),
            border = BorderStroke(1.dp, palette.darkPrimary.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = response.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.darkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = palette.darkSecondary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (response.isSampleMode) "${response.modelBadge} • SAMPLE" else response.modelBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.darkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = response.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.darkTextPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onReadAloud,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("read_aloud_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_read_aloud))
                    }
                    Spacer(Modifier.width(4.dp))
                    TextButton(
                        onClick = onSaveToMemory,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("save_memory_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            tint = palette.darkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_save_memory),
                            color = palette.darkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkspaceModuleCard(
    module: WorkspaceModule,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .testTag("workspace_card_${module.id}"),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) palette.cardElevated else palette.card
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) palette.darkPrimary.copy(alpha = 0.7f) else palette.darkBorder.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = (if (isSelected) palette.darkSecondary else palette.darkPrimary).copy(alpha = 0.14f)
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = "${module.title} icon",
                        tint = if (isSelected) palette.darkSecondary else palette.darkPrimary,
                        modifier = Modifier
                            .padding(7.dp)
                            .size(18.dp)
                    )
                }
                Text(
                    text = module.shortTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.darkSecondary
                )
            }

            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = module.title,
                    color = palette.darkTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = module.cardLabel,
                    color = palette.darkTextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
