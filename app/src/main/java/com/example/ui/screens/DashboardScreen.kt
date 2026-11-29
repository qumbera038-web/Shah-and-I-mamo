package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.data.local.WorkspaceMetadataEntity
import com.example.domain.ShahgeeModelCatalog
import com.example.domain.WorkspaceCatalog
import com.example.domain.WorkspaceKind
import com.example.domain.WorkspaceModule
import com.example.ui.components.DashboardV35NavRail
import com.example.ui.components.DirectoryWorkspaceCard
import com.example.ui.components.FrostedCompanionCard
import com.example.ui.components.PinWorkspacesDialog
import com.example.ui.components.QuickActionsSection
import com.example.ui.components.RoomSyncHeaderIndicator
import com.example.ui.components.StudioCoverageDonutCard
import com.example.ui.components.WorkspacePaletteDialog
import com.example.ui.theme.StudioTheme

private val DIRECTORY_CATEGORIES = listOf(
    "All",
    "Reasoning",
    "Engineering",
    "Agents",
    "Operations",
    "System"
)

private fun WorkspaceModule.matchesDirectoryCategory(category: String): Boolean = when (category) {
    "All" -> true
    "Reasoning" -> id in setOf("ai_brain", "neural_lab", "research_web", "biotech_sim")
    "Engineering" -> id in setOf("code_studio", "security_guardian", "media_studio")
    "Agents" -> id in setOf("agent_hub", "automation_studio")
    "Operations" -> id in setOf("trading_analysis", "human_resources")
    "System" -> id in setOf("files_system", "memory_knowledge", "settings")
    else -> true
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    selectedTitle: String,
    statusText: String,
    savedBanner: String?,
    settings: StudioSettings,
    isSpeaking: Boolean,
    isPlayingAliVoice: Boolean,
    memoryCount: Int = 0,
    cachedWorkspaces: List<WorkspaceMetadataEntity> = emptyList(),
    isDeviceOnline: Boolean = true,
    isLiveGeminiEnabled: Boolean = false,
    onSpeakClick: () -> Unit,
    onVoiceTestClick: () -> Unit,
    onStopVoiceClick: () -> Unit,
    onOpenChatClick: () -> Unit,
    onToggleAliVoiceClick: () -> Unit,
    onToggleHologramClick: () -> Unit,
    onPinToHomeClick: () -> Unit,
    onClearSavedBanner: () -> Unit,
    onOpenWorkspace: (WorkspaceModule) -> Unit,
    onOpenWorkspaceById: (String) -> Unit = { id ->
        WorkspaceCatalog.findById(id)?.let(onOpenWorkspace)
    },
    onOpenVoiceSettingsClick: () -> Unit = {},
    onTogglePinWorkspace: (String) -> Unit = {},
    onSyncCacheClick: () -> Unit = {},
    onSelectWorkspacePalette: (String?) -> Unit = {}
) {
    val palette = StudioTheme.palette
    val snackbarHostState = remember { SnackbarHostState() }
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var showPinDialog by rememberSaveable { mutableStateOf(false) }
    var showPaletteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(savedBanner) {
        if (!savedBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(savedBanner)
            onClearSavedBanner()
        }
    }

    val allModules = remember(cachedWorkspaces) {
        if (cachedWorkspaces.isNotEmpty()) {
            cachedWorkspaces.map { it.toWorkspaceModule() }
        } else {
            WorkspaceCatalog.all
        }
    }
    val metadataById = remember(cachedWorkspaces) {
        cachedWorkspaces.associateBy { it.id }
    }

    val filteredModules = remember(allModules, searchQuery, selectedCategory) {
        val query = searchQuery.trim().lowercase()
        allModules.filter { module ->
            val categoryMatch = module.matchesDirectoryCategory(selectedCategory)
            val queryMatch = query.isBlank() ||
                module.title.lowercase().contains(query) ||
                module.cardLabel.lowercase().contains(query) ||
                module.category.lowercase().contains(query) ||
                module.shortTag.lowercase().contains(query)
            categoryMatch && queryMatch
        }
    }

    val activeModelProfile = ShahgeeModelCatalog.findById(settings.selectedModelId)
    val activeModelLabel = if (activeModelProfile.isMergedEnsemble) {
        ShahgeeModelCatalog.formatMergeLabel(settings.mergedMemberIds)
    } else {
        "${activeModelProfile.displayName} • Active"
    }

    val aiWorkspacesCount = remember(allModules) {
        allModules.count { it.kind == WorkspaceKind.AI_INTERACTIVE }
    }

    val pinnedModules = remember(settings.pinnedWorkspaceIds, allModules) {
        val byId = allModules.associateBy { it.id }
        settings.pinnedWorkspaceIds.mapNotNull { byId[it] ?: WorkspaceCatalog.findById(it) }
    }
    val pinnedIdSet = remember(settings.pinnedWorkspaceIds) {
        settings.pinnedWorkspaceIds.toSet()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = palette.canvasTop,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(palette.canvasTop, palette.canvasMid, palette.canvasBottom)
                    )
                )
                .padding(innerPadding)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                val showLeftRail = maxWidth >= 340.dp
                val contentWidth = if (showLeftRail) maxWidth - 66.dp else maxWidth
                val useSplitOverview = contentWidth >= 600.dp
                val gridColumns = when {
                    contentWidth >= 660.dp -> 3
                    contentWidth >= 360.dp -> 2
                    else -> 1
                }
                val chunkedModules = remember(filteredModules, gridColumns) {
                    filteredModules.chunked(gridColumns)
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (showLeftRail) {
                        DashboardV35NavRail(
                            useAliHologram = settings.useAliHologram,
                            onDashboardClick = {
                                searchQuery = ""
                                selectedCategory = "All"
                                coroutineScope.launch {
                                    lazyListState.animateScrollToItem(0)
                                }
                            },
                            onOpenChatClick = onOpenChatClick,
                            onOpenBrainClick = { onOpenWorkspaceById("ai_brain") },
                            onOpenMemoryClick = { onOpenWorkspaceById("memory_knowledge") },
                            onOpenVoiceSettingsClick = onOpenVoiceSettingsClick,
                            onOpenSettingsClick = { onOpenWorkspaceById("settings") },
                            onPinToHomeClick = onPinToHomeClick
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 1040.dp)
                                .testTag("workspace_grid"),
                            contentPadding = PaddingValues(bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "top_utility_bar") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = palette.cardWhite,
                                                border = BorderStroke(1.dp, palette.border)
                                            ) {
                                                Text(
                                                    text = "ALiRaZa Studio V200",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.primary,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Surface(
                                                onClick = { showPaletteDialog = true },
                                                shape = RoundedCornerShape(999.dp),
                                                color = palette.secondaryTint,
                                                border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.25f)),
                                                modifier = Modifier.testTag("workspace_palette_pill")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Palette,
                                                        contentDescription = "Switch workspace color palette",
                                                        tint = palette.secondary,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(7.dp)
                                                            .clip(CircleShape)
                                                            .background(palette.primary)
                                                    )
                                                    Text(
                                                        text = "$selectedTitle • ${palette.paletteName}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.secondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.testTag("selected_workspace_title")
                                                    )
                                                }
                                            }
                                            RoomSyncHeaderIndicator(
                                                isDeviceOnline = isDeviceOnline,
                                                isLiveCloudEnabled = isLiveGeminiEnabled,
                                                cachedWorkspaceCount = cachedWorkspaces.size,
                                                onSyncClick = onSyncCacheClick
                                            )
                                        }
                                        Text(
                                            text = if (isDeviceOnline) {
                                                statusText
                                            } else {
                                                "Offline mode • ${cachedWorkspaces.size} workspaces cached locally in Room"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.slate,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("dashboard_status_text")
                                        )
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (!showLeftRail) {
                                            IconButton(
                                                onClick = onPinToHomeClick,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("pin_home_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AddToHomeScreen,
                                                    contentDescription = "Pin ALiRaZa Studio to mobile home screen",
                                                    tint = palette.primary
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = onOpenChatClick,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("top_open_chat_button"),
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.primary,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "Chat",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "quick_actions_top") {
                                QuickActionsSection(
                                    pinnedModules = pinnedModules,
                                    onOpenWorkspace = onOpenWorkspace,
                                    onTogglePinWorkspace = onTogglePinWorkspace,
                                    onOpenCustomizeDialog = { showPinDialog = true }
                                )
                            }

                            item(key = "editorial_hero") {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = palette.ink,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append("ALiRaZa Studio ")
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    fontFamily = FontFamily.Serif,
                                                    fontStyle = FontStyle.Italic,
                                                    fontWeight = FontWeight.Medium,
                                                    color = palette.secondary
                                                )
                                            ) {
                                                append("directory")
                                            }
                                        },
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontSize = 27.sp
                                    )
                                    Text(
                                        text = "${filteredModules.size} workspaces • Gemma 3, Dolphin, Qwen 2.5 & Gemini merged",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.slate
                                    )
                                }
                            }

                            item(key = "search_bar") {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dashboard_search_input"),
                                    placeholder = {
                                        Text(
                                            text = "Search workspaces, models, tools…",
                                            color = palette.muted,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Search directory",
                                            tint = palette.muted
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { searchQuery = "" },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("clear_search_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Clear search",
                                                    tint = palette.muted
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(999.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = palette.cardWhite,
                                        unfocusedContainerColor = palette.cardWhite,
                                        focusedBorderColor = palette.primary,
                                        unfocusedBorderColor = palette.border,
                                        focusedTextColor = palette.ink,
                                        unfocusedTextColor = palette.ink,
                                        cursorColor = palette.primary
                                    )
                                )
                            }

                            item(key = "category_chips") {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(vertical = 2.dp)
                                ) {
                                    items(DIRECTORY_CATEGORIES, key = { it }) { category ->
                                        val isSelected = selectedCategory == category
                                        Surface(
                                            onClick = { selectedCategory = category },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("filter_chip_${category.lowercase()}"),
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (isSelected) palette.railNavy else palette.cardWhite,
                                            border = BorderStroke(
                                                width = 1.dp,
                                                color = if (isSelected) palette.railNavy else palette.border
                                            ),
                                            shadowElevation = if (isSelected) 2.dp else 0.dp
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = category,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isSelected) Color.White else palette.slate,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "companion_and_coverage") {
                                if (useSplitOverview) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        FrostedCompanionCard(
                                            isSpeaking = isSpeaking,
                                            isPlayingAliVoice = isPlayingAliVoice,
                                            pulseEnabled = settings.hologramPulseEnabled,
                                            useAliHologram = settings.useAliHologram,
                                            activeModelLabel = activeModelLabel,
                                            isDeviceOnline = isDeviceOnline,
                                            cachedModulesCount = allModules.size,
                                            onSpeakClick = onSpeakClick,
                                            onVoiceTestClick = onVoiceTestClick,
                                            onStopVoiceClick = onStopVoiceClick,
                                            onOpenChatClick = onOpenChatClick,
                                            onToggleAliVoiceClick = onToggleAliVoiceClick,
                                            onToggleHologramClick = onToggleHologramClick,
                                            onOpenVoiceSettingsClick = onOpenVoiceSettingsClick,
                                            modifier = Modifier.weight(1.35f)
                                        )
                                        StudioCoverageDonutCard(
                                            totalWorkspaces = allModules.size,
                                            mergedModelsCount = settings.mergedMemberIds.size,
                                            aiWorkspacesCount = aiWorkspacesCount,
                                            memoryCount = memoryCount,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        FrostedCompanionCard(
                                            isSpeaking = isSpeaking,
                                            isPlayingAliVoice = isPlayingAliVoice,
                                            pulseEnabled = settings.hologramPulseEnabled,
                                            useAliHologram = settings.useAliHologram,
                                            activeModelLabel = activeModelLabel,
                                            isDeviceOnline = isDeviceOnline,
                                            cachedModulesCount = allModules.size,
                                            onSpeakClick = onSpeakClick,
                                            onVoiceTestClick = onVoiceTestClick,
                                            onStopVoiceClick = onStopVoiceClick,
                                            onOpenChatClick = onOpenChatClick,
                                            onToggleAliVoiceClick = onToggleAliVoiceClick,
                                            onToggleHologramClick = onToggleHologramClick,
                                            onOpenVoiceSettingsClick = onOpenVoiceSettingsClick
                                        )
                                        StudioCoverageDonutCard(
                                            totalWorkspaces = allModules.size,
                                            mergedModelsCount = settings.mergedMemberIds.size,
                                            aiWorkspacesCount = aiWorkspacesCount,
                                            memoryCount = memoryCount
                                        )
                                    }
                                }
                            }

                            item(key = "directory_section_header") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Workspaces (${filteredModules.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.ink
                                    )
                                    if (selectedCategory != "All" || searchQuery.isNotBlank()) {
                                        TextButton(
                                            onClick = {
                                                selectedCategory = "All"
                                                searchQuery = ""
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = "Reset filter",
                                                color = palette.primary
                                            )
                                        }
                                    }
                                }
                            }

                            if (chunkedModules.isEmpty()) {
                                item(key = "empty_directory") {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = palette.cardWhite),
                                        border = BorderStroke(1.dp, palette.border)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "No matching workspaces",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.ink
                                            )
                                            Text(
                                                text = "Clear your search or select another category pill to view all modules.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.slate
                                            )
                                            Button(
                                                onClick = {
                                                    searchQuery = ""
                                                    selectedCategory = "All"
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = palette.primary,
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Text("Show all workspaces")
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(
                                    items = chunkedModules,
                                    key = { rowModules -> rowModules.joinToString("_") { it.id } }
                                ) { rowModules ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowModules.forEach { module ->
                                            val isCardActive = module.id == settings.activeWorkspaceId ||
                                                module.title == selectedTitle
                                            DirectoryWorkspaceCard(
                                                module = module,
                                                isSelected = isCardActive,
                                                isPinned = module.id in pinnedIdSet,
                                                cachedMetadata = metadataById[module.id],
                                                onTogglePin = { onTogglePinWorkspace(module.id) },
                                                onClick = { onOpenWorkspace(module) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(gridColumns - rowModules.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            item(key = "tribute_footer") {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.tribute_footer),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        PinWorkspacesDialog(
            allModules = allModules,
            pinnedIds = settings.pinnedWorkspaceIds,
            onTogglePin = onTogglePinWorkspace,
            onDismiss = { showPinDialog = false }
        )
    }

    if (showPaletteDialog) {
        WorkspacePaletteDialog(
            allModules = allModules,
            activeWorkspaceId = settings.activeWorkspaceId,
            dynamicPaletteEnabled = settings.dynamicWorkspacePalette,
            onSelectWorkspacePalette = onSelectWorkspacePalette,
            onDismiss = { showPaletteDialog = false }
        )
    }
}
