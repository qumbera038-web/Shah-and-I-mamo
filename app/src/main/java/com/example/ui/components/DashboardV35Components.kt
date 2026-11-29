package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.WorkspaceMetadataEntity
import com.example.domain.WorkspaceModule
import com.example.ui.theme.DashV35Amber
import com.example.ui.theme.DashV35AmberTint
import com.example.ui.theme.DashV35Coral
import com.example.ui.theme.DashV35Emerald
import com.example.ui.theme.DashV35MintTint
import com.example.ui.theme.StudioTheme
import com.example.ui.theme.WorkspacePaletteCatalog

@Composable
fun DashboardV35NavRail(
    useAliHologram: Boolean,
    onDashboardClick: () -> Unit,
    onOpenChatClick: () -> Unit,
    onOpenBrainClick: () -> Unit,
    onOpenMemoryClick: () -> Unit,
    onOpenVoiceSettingsClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onPinToHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    Surface(
        modifier = modifier
            .width(54.dp)
            .fillMaxHeight()
            .testTag("dashboard_v35_nav_rail"),
        shape = RoundedCornerShape(24.dp),
        color = palette.railNavy,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 12.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(
                    id = if (useAliHologram) {
                        R.drawable.img_ali_hologram
                    } else {
                        R.drawable.img_shahgee_hologram_1795295913720
                    }
                ),
                contentDescription = "ALiRaZa Studio emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape)
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                color = Color.White.copy(alpha = 0.14f)
            )

            RailNavIconButton(
                icon = Icons.Rounded.GridView,
                contentDescription = "Dashboard directory",
                selected = true,
                onClick = onDashboardClick,
                tag = "rail_dashboard_button"
            )
            RailNavIconButton(
                icon = Icons.Rounded.ChatBubbleOutline,
                contentDescription = "Open Shahgee Chat",
                selected = false,
                onClick = onOpenChatClick,
                tag = "rail_chat_button"
            )
            RailNavIconButton(
                icon = Icons.Rounded.Psychology,
                contentDescription = "Open AI Brain and model merge",
                selected = false,
                onClick = onOpenBrainClick,
                tag = "rail_brain_button"
            )
            RailNavIconButton(
                icon = Icons.Rounded.Memory,
                contentDescription = "Open Memory Vault",
                selected = false,
                onClick = onOpenMemoryClick,
                tag = "rail_memory_button"
            )
            RailNavIconButton(
                icon = Icons.Rounded.AddToHomeScreen,
                contentDescription = "Pin ALiRaZa Studio to mobile home screen",
                selected = false,
                onClick = onPinToHomeClick,
                tag = "pin_home_button"
            )
            RailNavIconButton(
                icon = Icons.Rounded.Tune,
                contentDescription = "Open Voice Studio settings",
                selected = false,
                onClick = onOpenVoiceSettingsClick,
                tag = "rail_voice_settings_button"
            )

            Spacer(modifier = Modifier.weight(1f))

            RailNavIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Open Settings",
                selected = false,
                onClick = onOpenSettingsClick,
                tag = "rail_settings_button"
            )
        }
    }
}

@Composable
private fun RailNavIconButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val palette = StudioTheme.palette
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.primary else Color.Transparent,
        modifier = Modifier.size(48.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .testTag(tag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) Color.White else Color(0xFFB4C0E0),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FrostedCompanionCard(
    isSpeaking: Boolean,
    isPlayingAliVoice: Boolean,
    pulseEnabled: Boolean,
    useAliHologram: Boolean,
    activeModelLabel: String,
    isDeviceOnline: Boolean = true,
    cachedModulesCount: Int = 0,
    onSpeakClick: () -> Unit,
    onVoiceTestClick: () -> Unit,
    onStopVoiceClick: () -> Unit,
    onOpenChatClick: () -> Unit,
    onToggleAliVoiceClick: () -> Unit,
    onToggleHologramClick: () -> Unit,
    onOpenVoiceSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isAudioActive = isSpeaking || isPlayingAliVoice
    val effectiveScale = if (pulseEnabled || isAudioActive) {
        val transition = rememberInfiniteTransition(label = "v35_hologram_pulse")
        val haloScale by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = if (isAudioActive) 1.08f else 1.03f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isAudioActive) 650 else 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "v35_halo_scale"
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
                    modifier = Modifier.size(78.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .scale(effectiveScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        palette.primary.copy(alpha = if (isAudioActive) 0.35f else 0.18f),
                                        palette.secondary.copy(alpha = 0.10f),
                                        Color.Transparent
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
                            .size(68.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(palette.primary, palette.secondary)),
                                shape = CircleShape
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
                            text = stringResource(R.string.shahgee_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.ink
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isDeviceOnline) DashV35MintTint else DashV35AmberTint,
                            modifier = Modifier.testTag("online_ui_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isDeviceOnline) DashV35Emerald else DashV35Amber)
                                )
                                Text(
                                    text = if (isDeviceOnline) {
                                        "Online"
                                    } else {
                                        "Offline • ${cachedModulesCount} cached"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDeviceOnline) DashV35Emerald else DashV35Amber
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.shahgee_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.slate
                    )

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.secondaryTint,
                        border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.25f)),
                        modifier = Modifier.testTag("active_model_pill")
                    ) {
                        Text(
                            text = activeModelLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSpeakClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("speak_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_speak))
                }

                if (isSpeaking) {
                    OutlinedButton(
                        onClick = onStopVoiceClick,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("stop_voice_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DashV35Amber),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DashV35AmberTint,
                            contentColor = palette.ink
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = null,
                            tint = DashV35Amber,
                            modifier = Modifier.size(16.dp)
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
                        border = BorderStroke(1.dp, palette.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.cardSoft,
                            contentColor = palette.ink
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_voice_test))
                    }
                }

                OutlinedButton(
                    onClick = onToggleAliVoiceClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ali_voice_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isPlayingAliVoice) DashV35Amber else palette.secondary.copy(alpha = 0.35f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isPlayingAliVoice) DashV35AmberTint else palette.secondaryTint,
                        contentColor = if (isPlayingAliVoice) palette.ink else palette.secondary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = if (isPlayingAliVoice) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlayingAliVoice) "Stop Ali Voice" else "Ali Voice")
                }

                OutlinedButton(
                    onClick = onToggleHologramClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_hologram_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.cardSoft,
                        contentColor = palette.slate
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (useAliHologram) "Ali Hologram" else "Shahgee Core")
                }

                OutlinedButton(
                    onClick = onOpenChatClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_shahgee_chat_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.primaryTint,
                        contentColor = palette.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Chat")
                }

                OutlinedButton(
                    onClick = onOpenVoiceSettingsClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_voice_settings_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.cardSoft,
                        contentColor = palette.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Voice Studio")
                }
            }
        }
    }
}

@Composable
fun StudioCoverageDonutCard(
    totalWorkspaces: Int,
    mergedModelsCount: Int,
    aiWorkspacesCount: Int,
    memoryCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    val segments = listOf(
        Triple("Merged Models", mergedModelsCount.coerceAtLeast(1), palette.secondary),
        Triple("AI Consoles", aiWorkspacesCount.coerceAtLeast(1), palette.primary),
        Triple("Memory Vault", memoryCount.coerceAtLeast(1), DashV35Emerald),
        Triple("Voice & Config", 2, DashV35Amber)
    )
    val totalValue = segments.sumOf { it.second }.coerceAtLeast(1).toFloat()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_coverage_card"),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Studio coverage",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.ink
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = DashV35MintTint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(DashV35Emerald)
                        )
                        Text(
                            text = "Live",
                            style = MaterialTheme.typography.labelSmall,
                            color = DashV35Emerald
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(106.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        val strokePx = 12.dp.toPx()
                        val gapDegrees = 5f
                        var startAngle = -90f
                        segments.forEach { (_, count, color) ->
                            val sweep = ((count / totalValue) * 360f) - gapDegrees
                            if (sweep > 0f) {
                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            startAngle += sweep + gapDegrees
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = totalWorkspaces.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.ink
                        )
                        Text(
                            text = "MODULES",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = palette.muted
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    segments.forEachIndexed { idx, (label, _, color) ->
                        val displayCount = if (idx == 2) memoryCount else segments[idx].second
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.slate
                                )
                            }
                            Text(
                                text = displayCount.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun workspaceAccentColors(module: WorkspaceModule): Pair<Color, Color> {
    val modulePalette = WorkspacePaletteCatalog.forWorkspace(module.id)
    return modulePalette.primary to modulePalette.primaryTint
}

private val QUICK_ACTION_GROUPS = listOf(
    "All",
    "Development",
    "Writing",
    "Research",
    "System"
)

fun WorkspaceModule.quickActionGroup(): String = when (id) {
    "code_studio", "agent_hub", "automation_studio", "security_guardian", "files_system" -> "Development"
    "media_studio", "memory_knowledge", "human_resources" -> "Writing"
    "ai_brain", "neural_lab", "research_web", "biotech_sim", "trading_analysis" -> "Research"
    "settings" -> "System"
    else -> "Research"
}

@Composable
fun RoomSyncHeaderIndicator(
    isDeviceOnline: Boolean,
    isLiveCloudEnabled: Boolean,
    cachedWorkspaceCount: Int,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    val (bgColor, fgColor, icon, label) = when {
        !isDeviceOnline -> listOf(
            DashV35AmberTint,
            DashV35Amber,
            Icons.Rounded.CloudOff,
            if (cachedWorkspaceCount > 0) "Offline • Room ($cachedWorkspaceCount)" else "Offline • Cache Empty"
        )
        cachedWorkspaceCount == 0 -> listOf(
            DashV35AmberTint,
            DashV35Amber,
            Icons.Rounded.Storage,
            "Cache Cleared • Sync"
        )
        isLiveCloudEnabled -> listOf(
            DashV35MintTint,
            DashV35Emerald,
            Icons.Rounded.CloudDone,
            "Room Synced • Cloud"
        )
        else -> listOf(
            palette.primaryTint,
            palette.primary,
            Icons.Rounded.CloudSync,
            "Room Local • Online"
        )
    }

    @Suppress("UNCHECKED_CAST")
    val resolvedBg = bgColor as Color
    val resolvedFg = fgColor as Color
    val resolvedIcon = icon as ImageVector
    val resolvedLabel = label as String

    Surface(
        onClick = onSyncClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("room_sync_status_badge"),
        shape = RoundedCornerShape(999.dp),
        color = resolvedBg,
        border = BorderStroke(1.dp, resolvedFg.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = resolvedIcon,
                contentDescription = resolvedLabel,
                tint = resolvedFg,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = resolvedLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = resolvedFg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun QuickActionsSection(
    pinnedModules: List<WorkspaceModule>,
    onOpenWorkspace: (WorkspaceModule) -> Unit,
    onTogglePinWorkspace: (String) -> Unit,
    onOpenCustomizeDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGroup by rememberSaveable { mutableStateOf("All") }
    val groupCounts = remember(pinnedModules) {
        QUICK_ACTION_GROUPS.associateWith { group ->
            if (group == "All") pinnedModules.size
            else pinnedModules.count { it.quickActionGroup() == group }
        }
    }
    val visibleModules = remember(pinnedModules, selectedGroup) {
        if (selectedGroup == "All") {
            pinnedModules
        } else {
            pinnedModules.filter { it.quickActionGroup() == selectedGroup }
        }
    }
    val groupedModules = remember(visibleModules) {
        visibleModules.groupBy { it.quickActionGroup() }
    }

    val palette = StudioTheme.palette
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quick_actions_section"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardWhite),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Surface(
                        shape = CircleShape,
                        color = palette.secondaryTint,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.secondaryTint
                    ) {
                        Text(
                            text = "${pinnedModules.size} pinned",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                TextButton(
                    onClick = onOpenCustomizeDialog,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("customize_quick_actions_button"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Pin Tools",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (pinnedModules.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.testTag("quick_actions_filter_row")
                ) {
                    items(QUICK_ACTION_GROUPS, key = { it }) { group ->
                        val isSelected = selectedGroup == group
                        val count = groupCounts[group] ?: 0
                        Surface(
                            onClick = { selectedGroup = group },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quick_action_filter_${group.lowercase()}"),
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) palette.railNavy else palette.cardSoft,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) palette.railNavy else palette.border
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (count > 0 || group == "All") "$group ($count)" else group,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else palette.slate
                                )
                            }
                        }
                    }
                }
            }

            if (pinnedModules.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardSoft,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pin your favorite AI workspaces for 1-tap launch.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.slate,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onOpenCustomizeDialog,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("empty_pin_workspaces_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text("Pin Now")
                        }
                    }
                }
            } else if (visibleModules.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardSoft,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "No pinned workspaces in $selectedGroup yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.slate,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = onOpenCustomizeDialog,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Pin $selectedGroup", color = palette.primary)
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedGroup == "All" && groupedModules.size > 1) {
                        groupedModules.forEach { (groupName, modulesInGroup) ->
                            Text(
                                text = groupName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.muted,
                                modifier = Modifier.padding(top = 2.dp, start = 2.dp)
                            )
                            modulesInGroup.forEach { module ->
                                key(module.id) {
                                    SwipeableQuickActionItem(
                                        module = module,
                                        onOpen = { onOpenWorkspace(module) },
                                        onRemove = { onTogglePinWorkspace(module.id) }
                                    )
                                }
                            }
                        }
                    } else {
                        visibleModules.forEach { module ->
                            key(module.id) {
                                SwipeableQuickActionItem(
                                    module = module,
                                    onOpen = { onOpenWorkspace(module) },
                                    onRemove = { onTogglePinWorkspace(module.id) }
                                )
                            }
                        }
                    }
                    Text(
                        text = "Tip: Swipe left or right on any pinned workspace to remove it.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeableQuickActionItem(
    module: WorkspaceModule,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    val (accent, softTint) = workspaceAccentColors(module)
    val latestOnRemove by rememberUpdatedState(onRemove)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { targetValue ->
            targetValue != SwipeToDismissBoxValue.Settled
        }
    )

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            latestOnRemove()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("swipe_quick_action_${module.id}"),
        backgroundContent = {
            val isTriggered = dismissState.targetValue != SwipeToDismissBoxValue.Settled
            val bgColor by animateColorAsState(
                targetValue = if (isTriggered) DashV35Coral else DashV35Coral.copy(alpha = 0.14f),
                label = "quick_action_swipe_bg"
            )
            val contentTint = if (isTriggered) Color.White else DashV35Coral
            val alignment = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                else -> Alignment.CenterEnd
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .padding(horizontal = 16.dp),
                contentAlignment = alignment
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove ${module.title} from Quick Actions",
                        tint = contentTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Remove",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = contentTint
                    )
                }
            }
        }
    ) {
        val palette = StudioTheme.palette
        Surface(
            onClick = onOpen,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .testTag("quick_action_card_${module.id}"),
            shape = RoundedCornerShape(16.dp),
            color = palette.cardSoft,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = softTint,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = module.icon,
                            contentDescription = "${module.title} shortcut",
                            tint = accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${module.shortTag} • ${module.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("unpin_quick_action_${module.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Unpin ${module.title}",
                        tint = palette.muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PinWorkspacesDialog(
    allModules: List<WorkspaceModule>,
    pinnedIds: List<String>,
    onTogglePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = StudioTheme.palette
    val pinnedSet = pinnedIds.toSet()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardWhite,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Pin Quick Actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.ink
                )
                Text(
                    text = "Choose AI workspaces to keep at the top of your Dashboard.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.slate
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .testTag("pin_workspaces_dialog_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(allModules, key = { it.id }) { module ->
                    val isPinned = module.id in pinnedSet
                    val (accent, softTint) = workspaceAccentColors(module)
                    Surface(
                        onClick = { onTogglePin(module.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("pin_dialog_item_${module.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isPinned) palette.primaryTint else palette.cardSoft,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isPinned) palette.primary.copy(alpha = 0.45f) else palette.border
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = softTint,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = module.icon,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = module.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = module.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                            Checkbox(
                                checked = isPinned,
                                onCheckedChange = { onTogglePin(module.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = palette.primary,
                                    uncheckedColor = palette.muted
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("pin_dialog_done_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = Color.White
                )
            ) {
                Text("Done")
            }
        }
    )
}

@Composable
fun WorkspacePaletteDialog(
    allModules: List<WorkspaceModule>,
    activeWorkspaceId: String,
    dynamicPaletteEnabled: Boolean,
    onSelectWorkspacePalette: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = StudioTheme.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardWhite,
        modifier = Modifier.testTag("workspace_palette_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = palette.primary
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Workspace Color Palette",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink
                    )
                    Text(
                        text = if (dynamicPaletteEnabled) {
                            "Select an active workspace to shift the studio theme."
                        } else {
                            "Enable Dynamic Palette in Settings to apply workspace themes."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.slate
                    )
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .testTag("workspace_palette_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "palette_default") {
                    val isSelected = activeWorkspaceId.isBlank()
                    val defaultPal = WorkspacePaletteCatalog.Default
                    Surface(
                        onClick = {
                            onSelectWorkspacePalette(null)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("palette_option_default"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) defaultPal.primaryTint else palette.cardSoft,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) defaultPal.primary else palette.border
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(defaultPal.primary)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(defaultPal.secondary)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Studio Default • ${defaultPal.paletteName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.ink
                                )
                                Text(
                                    text = "Balanced Indigo & Violet Dashboard theme",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = defaultPal.primary
                                )
                            }
                        }
                    }
                }

                items(allModules, key = { it.id }) { module ->
                    val modPal = WorkspacePaletteCatalog.forWorkspace(module.id)
                    val isSelected = activeWorkspaceId == module.id
                    Surface(
                        onClick = {
                            onSelectWorkspacePalette(module.id)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("palette_option_${module.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) modPal.primaryTint else palette.cardSoft,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) modPal.primary else palette.border
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(modPal.primary)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(modPal.secondary)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = module.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${modPal.paletteName} • ${module.shortTag}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = modPal.primary
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = modPal.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("workspace_palette_close_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = Color.White
                )
            ) {
                Text("Done")
            }
        }
    )
}

@Composable
fun DirectoryWorkspaceCard(
    module: WorkspaceModule,
    isSelected: Boolean,
    isPinned: Boolean = false,
    cachedMetadata: WorkspaceMetadataEntity? = null,
    onTogglePin: () -> Unit = {},
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    val modulePalette = WorkspacePaletteCatalog.forWorkspace(module.id)
    val accent = modulePalette.primary
    val softTint = modulePalette.primaryTint

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 148.dp)
            .testTag("workspace_card_${module.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) softTint.copy(alpha = 0.45f) else palette.cardWhite
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accent else palette.border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = softTint,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = "${module.title} icon",
                        tint = accent,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(20.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = if (isSelected) "Active" else "Ready",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) accent else DashV35Emerald
                    )
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pin_workspace_${module.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = if (isPinned) "Unpin ${module.title}" else "Pin ${module.title} to Quick Actions",
                            tint = if (isPinned) palette.primary else palette.muted.copy(alpha = 0.55f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = cachedMetadata?.lastSummarySnippet?.takeIf { it.isNotBlank() } ?: module.cardLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.slate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = softTint
                ) {
                    Text(
                        text = "${module.shortTag} • ${modulePalette.paletteName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val opens = cachedMetadata?.accessCount ?: 0
                    Text(
                        text = when {
                            opens > 0 -> "$opens opens"
                            module.quickPrompts.isNotEmpty() -> "${module.quickPrompts.size} prompts"
                            else -> module.category
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.border.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (isSelected) 1f else 0.65f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(listOf(accent, modulePalette.secondary))
                        )
                )
            }
        }
    }
}
