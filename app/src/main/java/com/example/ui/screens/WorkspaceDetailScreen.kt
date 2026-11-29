package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AiResponse
import com.example.data.local.BrainConfig
import com.example.data.local.MemoryEntity
import com.example.data.local.StudioSettings
import com.example.domain.ShahgeeConfig
import com.example.domain.ShahgeeModelCatalog
import com.example.domain.VoiceProfileCatalog
import com.example.domain.WorkspaceCatalog
import com.example.domain.WorkspaceKind
import com.example.domain.WorkspaceModule
import com.example.ui.AiUiState
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.AiResponseCard
import com.example.ui.theme.StudioMint
import com.example.ui.theme.StudioTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceDetailScreen(
    module: WorkspaceModule,
    aiState: AiUiState,
    savedBanner: String?,
    memories: List<MemoryEntity>,
    settings: StudioSettings,
    brainConfig: BrainConfig,
    discoveredLocalModels: List<String>,
    localServerStatus: String?,
    isScanningLocalServer: Boolean,
    isSpeechAvailable: Boolean,
    isLiveGeminiEnabled: Boolean,
    isPlayingAliVoice: Boolean,
    cachedWorkspaceCount: Int = 0,
    onBack: () -> Unit,
    onSpeakClick: () -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onReadAloud: (String) -> Unit,
    onSaveResponse: (AiResponse) -> Unit,
    onAddMemory: (String, String, String) -> Unit,
    onTogglePin: (MemoryEntity) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onSetAutoSpeak: (Boolean) -> Unit,
    onSetHologramPulse: (Boolean) -> Unit,
    onSetUseAliHologram: (Boolean) -> Unit,
    onToggleAliVoiceClick: () -> Unit,
    onSetPreferredLocale: (String) -> Unit,
    onSaveBrainDirective: (String) -> Unit,
    onResetBrainDirective: () -> Unit,
    onSelectModel: (String) -> Unit,
    onToggleMergedMember: (String) -> Unit,
    onSaveLocalServerUrl: (String) -> Unit,
    onScanLocalServer: (String) -> Unit,
    onPinStudioToHome: () -> Unit,
    onPinChatToHome: () -> Unit,
    onClearSavedBanner: () -> Unit,
    onOpenVoiceSettingsClick: () -> Unit = {},
    onClearWorkspaceCache: () -> Unit = {},
    onSyncWorkspaceCache: () -> Unit = {},
    onSetDynamicWorkspacePalette: (Boolean) -> Unit = {}
) {
    val palette = StudioTheme.palette
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddMemoryDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(savedBanner) {
        if (!savedBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(savedBanner)
            onClearSavedBanner()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = palette.night,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.darkTextPrimary
                        )
                        Text(
                            text = "${module.shortTag} • ${module.category} • ${palette.paletteName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.darkSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("workspace_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Studio",
                            tint = palette.darkPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.nightTop
                )
            )
        },
        floatingActionButton = {
            if (module.kind == WorkspaceKind.MEMORY_VAULT) {
                FloatingActionButton(
                    onClick = { showAddMemoryDialog = true },
                    containerColor = palette.darkPrimary,
                    contentColor = palette.night,
                    modifier = Modifier.testTag("add_memory_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add memory note"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(palette.nightTop, palette.night)))
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                when (module.kind) {
                    WorkspaceKind.AI_INTERACTIVE -> {
                        InteractiveWorkspaceContent(
                            module = module,
                            aiState = aiState,
                            brainConfig = brainConfig,
                            settings = settings,
                            discoveredLocalModels = discoveredLocalModels,
                            localServerStatus = localServerStatus,
                            isScanningLocalServer = isScanningLocalServer,
                            isLiveGeminiEnabled = isLiveGeminiEnabled,
                            onSpeakClick = onSpeakClick,
                            onSubmitPrompt = onSubmitPrompt,
                            onReadAloud = onReadAloud,
                            onSaveResponse = onSaveResponse,
                            onSaveBrainDirective = onSaveBrainDirective,
                            onResetBrainDirective = onResetBrainDirective,
                            onSelectModel = onSelectModel,
                            onToggleMergedMember = onToggleMergedMember,
                            onSaveLocalServerUrl = onSaveLocalServerUrl,
                            onScanLocalServer = onScanLocalServer
                        )
                    }
                    WorkspaceKind.MEMORY_VAULT -> {
                        MemoryVaultContent(
                            memories = memories,
                            onTogglePin = onTogglePin,
                            onDeleteMemory = onDeleteMemory
                        )
                    }
                    WorkspaceKind.SETTINGS -> {
                        SettingsWorkspaceContent(
                            settings = settings,
                            isSpeechAvailable = isSpeechAvailable,
                            isLiveGeminiEnabled = isLiveGeminiEnabled,
                            isPlayingAliVoice = isPlayingAliVoice,
                            cachedWorkspaceCount = cachedWorkspaceCount,
                            onSetAutoSpeak = onSetAutoSpeak,
                            onSetHologramPulse = onSetHologramPulse,
                            onSetUseAliHologram = onSetUseAliHologram,
                            onToggleAliVoiceClick = onToggleAliVoiceClick,
                            onSetPreferredLocale = onSetPreferredLocale,
                            onPinStudioToHome = onPinStudioToHome,
                            onPinChatToHome = onPinChatToHome,
                            onOpenVoiceSettingsClick = onOpenVoiceSettingsClick,
                            onClearWorkspaceCache = onClearWorkspaceCache,
                            onSyncWorkspaceCache = onSyncWorkspaceCache,
                            onSetDynamicWorkspacePalette = onSetDynamicWorkspacePalette
                        )
                    }
                }
            }
        }
    }

    if (showAddMemoryDialog) {
        AddMemoryDialog(
            onDismiss = { showAddMemoryDialog = false },
            onConfirm = { title, content, category ->
                onAddMemory(title, content, category)
                showAddMemoryDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveWorkspaceContent(
    module: WorkspaceModule,
    aiState: AiUiState,
    brainConfig: BrainConfig,
    settings: StudioSettings,
    discoveredLocalModels: List<String>,
    localServerStatus: String?,
    isScanningLocalServer: Boolean,
    isLiveGeminiEnabled: Boolean,
    onSpeakClick: () -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onReadAloud: (String) -> Unit,
    onSaveResponse: (AiResponse) -> Unit,
    onSaveBrainDirective: (String) -> Unit,
    onResetBrainDirective: () -> Unit,
    onSelectModel: (String) -> Unit,
    onToggleMergedMember: (String) -> Unit,
    onSaveLocalServerUrl: (String) -> Unit,
    onScanLocalServer: (String) -> Unit
) {
    val palette = StudioTheme.palette
    var prompt by rememberSaveable(module.id) { mutableStateOf("") }
    val isAnyLiveEngine = isLiveGeminiEnabled || settings.localServerUrl.isNotBlank()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, palette.darkBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = module.icon,
                            contentDescription = null,
                            tint = palette.darkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Workspace Brief",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.darkTextPrimary
                        )
                    }
                    Text(
                        text = module.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.darkTextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.night.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, palette.darkBorder.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = StudioMint,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = module.safetyNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.darkTextSecondary
                            )
                        }
                    }
                }
            }
        }

        if (module.id == "ai_brain") {
            item {
                ModelMergeStudioCard(
                    settings = settings,
                    discoveredLocalModels = discoveredLocalModels,
                    localServerStatus = localServerStatus,
                    isScanningLocalServer = isScanningLocalServer,
                    onSelectModel = onSelectModel,
                    onToggleMergedMember = onToggleMergedMember,
                    onSaveLocalServerUrl = onSaveLocalServerUrl,
                    onScanLocalServer = onScanLocalServer
                )
            }
            item {
                BrainConfigManifestCard(
                    brainConfig = brainConfig,
                    customDirective = settings.customBrainDirective,
                    onSaveDirective = onSaveBrainDirective,
                    onResetDirective = onResetBrainDirective
                )
            }
        }

        if (!isAnyLiveEngine) {
            item {
                AiNoticeBanner()
            }
        }

        if (module.quickPrompts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "QUICK PROMPTS",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.darkSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        module.quickPrompts.forEachIndexed { index, suggestion ->
                            AssistChip(
                                onClick = {
                                    prompt = suggestion
                                    onSubmitPrompt(suggestion)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("quick_prompt_$index"),
                                label = {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.darkTextPrimary
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = palette.cardElevated
                                ),
                                border = BorderStroke(1.dp, palette.darkBorder)
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workspace_prompt_input"),
                    label = { Text("Ask Shahgee inside ${module.shortTag}") },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.card,
                        unfocusedContainerColor = palette.card,
                        focusedBorderColor = palette.darkPrimary,
                        unfocusedBorderColor = palette.darkBorder,
                        focusedTextColor = palette.darkTextPrimary,
                        unfocusedTextColor = palette.darkTextPrimary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSpeakClick,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("workspace_voice_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_speak))
                    }

                    Button(
                        onClick = {
                            if (prompt.isNotBlank()) {
                                onSubmitPrompt(prompt)
                            }
                        },
                        enabled = prompt.isNotBlank() && aiState !is AiUiState.Loading,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("workspace_run_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (aiState is AiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = palette.night
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Thinking...")
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Run in Workspace")
                        }
                    }
                }
            }
        }

        item {
            when (aiState) {
                is AiUiState.Success -> {
                    AiResponseCard(
                        response = aiState.response,
                        onReadAloud = { onReadAloud(aiState.response.content) },
                        onSaveToMemory = { onSaveResponse(aiState.response) }
                    )
                }
                is AiUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelMergeStudioCard(
    settings: StudioSettings,
    discoveredLocalModels: List<String>,
    localServerStatus: String?,
    isScanningLocalServer: Boolean,
    onSelectModel: (String) -> Unit,
    onToggleMergedMember: (String) -> Unit,
    onSaveLocalServerUrl: (String) -> Unit,
    onScanLocalServer: (String) -> Unit
) {
    val palette = StudioTheme.palette
    var serverUrlDraft by remember(settings.localServerUrl) {
        mutableStateOf(settings.localServerUrl)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("model_merge_studio_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardElevated),
        border = BorderStroke(1.dp, palette.darkSecondary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.darkSecondary
                    )
                    Text(
                        text = "INSTALLED & MERGED MODELS",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.darkSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StudioMint.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${ShahgeeModelCatalog.all.size} PROFILES",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioMint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Gemma 3, Dolphin 2.9, Qwen 2.5 & Gemini are configured. Tap any model to run solo, or select Shahgee Fusion to merge the best strengths of all active models.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.darkTextSecondary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShahgeeModelCatalog.all.forEach { profile ->
                    val isSelected = profile.id == settings.selectedModelId
                    Surface(
                        onClick = { onSelectModel(profile.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) palette.darkPrimary.copy(alpha = 0.14f) else palette.card,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) palette.darkPrimary else palette.darkBorder.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("model_profile_card_${profile.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = profile.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSelected) palette.darkPrimary else palette.darkTextPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (profile.isMergedEnsemble) {
                                            palette.darkSecondary.copy(alpha = 0.2f)
                                        } else {
                                            palette.night.copy(alpha = 0.7f)
                                        }
                                    ) {
                                        Text(
                                            text = profile.shortBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (profile.isMergedEnsemble) palette.darkSecondary else palette.darkTextSecondary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = profile.roleSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.darkTextSecondary
                                )
                                Text(
                                    text = "Tag: ${profile.googleApiModelId ?: profile.localModelTag} • ${profile.strengths}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.darkTextMuted
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected model",
                                    tint = palette.darkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = palette.darkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "SHAHGEE FUSION MIX (MODELS TO MERGE)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.darkPrimary
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShahgeeModelCatalog.mergeableMembers.forEach { member ->
                        val included = member.id in settings.mergedMemberIds
                        FilterChip(
                            selected = included,
                            onClick = { onToggleMergedMember(member.id) },
                            label = { Text(member.displayName) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("merge_member_chip_${member.id}"),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = palette.card,
                                labelColor = palette.darkTextSecondary,
                                selectedContainerColor = palette.darkSecondary.copy(alpha = 0.18f),
                                selectedLabelColor = palette.darkSecondary
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "LOCAL OLLAMA / OPENAI BRIDGE (OPTIONAL)",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.darkSecondary
                )
                OutlinedTextField(
                    value = serverUrlDraft,
                    onValueChange = { serverUrlDraft = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_server_url_input"),
                    label = { Text("Local/LAN Endpoint URL") },
                    placeholder = { Text("http://127.0.0.1:11434", color = palette.darkTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.card,
                        unfocusedContainerColor = palette.card,
                        focusedBorderColor = palette.darkPrimary,
                        unfocusedBorderColor = palette.darkBorder,
                        focusedTextColor = palette.darkTextPrimary,
                        unfocusedTextColor = palette.darkTextPrimary
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSaveLocalServerUrl(serverUrlDraft) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("save_local_server_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save URL")
                    }
                    Button(
                        onClick = { onScanLocalServer(serverUrlDraft) },
                        enabled = !isScanningLocalServer,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("scan_local_models_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isScanningLocalServer) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = palette.night
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Scanning...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Scan Local Models")
                        }
                    }
                }
                if (!localServerStatus.isNullOrBlank()) {
                    Text(
                        text = localServerStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (discoveredLocalModels.isNotEmpty()) StudioMint else palette.darkTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun BrainConfigManifestCard(
    brainConfig: BrainConfig,
    customDirective: String,
    onSaveDirective: (String) -> Unit,
    onResetDirective: () -> Unit
) {
    val palette = StudioTheme.palette
    val activeValue = customDirective.ifBlank { brainConfig.defaultDirective }
    var draftDirective by remember(activeValue) { mutableStateOf(activeValue) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("brain_manifest_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardElevated),
        border = BorderStroke(1.dp, palette.darkPrimary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = palette.darkPrimary
                    )
                    Text(
                        text = "BRAIN.MD CONFIGURATION",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.darkPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StudioMint.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "AUTO-LOADED",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioMint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "${brainConfig.brainName} • ${brainConfig.brainModels}",
                style = MaterialTheme.typography.titleSmall,
                color = palette.darkTextPrimary
            )
            Text(
                text = "Gemini Model: ${ShahgeeConfig.defaultPersona.modelId} (temp ${ShahgeeConfig.defaultPersona.temperature})",
                style = MaterialTheme.typography.bodySmall,
                color = palette.darkSecondary
            )
            Text(
                text = "Persona Traits: ${ShahgeeConfig.defaultPersona.behavioralTraits.joinToString(" • ")}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.darkTextSecondary
            )

            OutlinedTextField(
                value = draftDirective,
                onValueChange = { draftDirective = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brain_directive_input"),
                label = { Text("Active Brain Directive") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.card,
                    unfocusedContainerColor = palette.card,
                    focusedBorderColor = palette.darkPrimary,
                    unfocusedBorderColor = palette.darkBorder,
                    focusedTextColor = palette.darkTextPrimary,
                    unfocusedTextColor = palette.darkTextPrimary
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        draftDirective = brainConfig.defaultDirective
                        onResetDirective()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("reset_brain_directive_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Reset Default")
                }
                Button(
                    onClick = { onSaveDirective(draftDirective) },
                    enabled = draftDirective.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("save_brain_directive_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Brain Directive")
                }
            }

            if (brainConfig.dependencies.isNotEmpty()) {
                Text(
                    text = "CONFIGURED DEPENDENCIES",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.darkSecondary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    brainConfig.dependencies.forEach { dep ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.darkBorder.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${dep.layer} • ${dep.library}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.darkTextPrimary
                                    )
                                    Text(
                                        text = dep.purpose,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.darkTextSecondary
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = StudioMint,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = dep.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StudioMint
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

@Composable
private fun MemoryVaultContent(
    memories: List<MemoryEntity>,
    onTogglePin: (MemoryEntity) -> Unit,
    onDeleteMemory: (Long) -> Unit
) {
    val palette = StudioTheme.palette
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filtered = remember(memories, searchQuery) {
        if (searchQuery.isBlank()) {
            memories
        } else {
            memories.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                    it.content.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memory_search_input"),
                placeholder = { Text("Search stored knowledge & briefs...", color = palette.darkTextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.darkPrimary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.card,
                    unfocusedContainerColor = palette.card,
                    focusedBorderColor = palette.darkPrimary,
                    unfocusedBorderColor = palette.darkBorder,
                    focusedTextColor = palette.darkTextPrimary,
                    unfocusedTextColor = palette.darkTextPrimary
                )
            )
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.card),
                    border = BorderStroke(1.dp, palette.darkBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No matching memory entries",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.darkTextPrimary
                        )
                        Text(
                            text = "Tap + to add a local knowledge note or save Shahgee outputs from any workspace.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.darkTextSecondary
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isPinned) palette.cardElevated else palette.card
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (item.isPinned) palette.darkSecondary.copy(alpha = 0.55f) else palette.darkBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("memory_item_${item.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.darkPrimary
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.darkTextPrimary
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onTogglePin(item) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("memory_pin_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = if (item.isPinned) "Unpin note" else "Pin note",
                                        tint = if (item.isPinned) palette.darkSecondary else palette.darkTextMuted
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteMemory(item.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("memory_delete_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete note",
                                        tint = palette.darkTextMuted
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.darkTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsWorkspaceContent(
    settings: StudioSettings,
    isSpeechAvailable: Boolean,
    isLiveGeminiEnabled: Boolean,
    isPlayingAliVoice: Boolean,
    cachedWorkspaceCount: Int,
    onSetAutoSpeak: (Boolean) -> Unit,
    onSetHologramPulse: (Boolean) -> Unit,
    onSetUseAliHologram: (Boolean) -> Unit,
    onToggleAliVoiceClick: () -> Unit,
    onSetPreferredLocale: (String) -> Unit,
    onPinStudioToHome: () -> Unit,
    onPinChatToHome: () -> Unit,
    onOpenVoiceSettingsClick: () -> Unit,
    onClearWorkspaceCache: () -> Unit,
    onSyncWorkspaceCache: () -> Unit,
    onSetDynamicWorkspacePalette: (Boolean) -> Unit
) {
    val palette = StudioTheme.palette
    val locales = listOf(
        "en-US" to "English (US)",
        "en-GB" to "English (UK)",
        "ur-PK" to "Urdu (Pakistan)"
    )
    var showClearCacheConfirm by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.cardElevated),
                border = BorderStroke(1.dp, palette.darkPrimary.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("home_screen_install_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddToHomeScreen,
                            contentDescription = null,
                            tint = palette.darkPrimary
                        )
                        Text(
                            text = "MOBILE HOME SCREEN INSTALL",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.darkPrimary
                        )
                    }
                    Text(
                        text = "Pin ALiRaZa Studio or a direct Shahgee Chat icon permanently onto your mobile home screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.darkTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPinStudioToHome,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_pin_studio_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Pin Studio Icon")
                        }
                        OutlinedButton(
                            onClick = onPinChatToHome,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_pin_chat_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Pin Shahgee Chat")
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.cardElevated),
                border = BorderStroke(1.dp, palette.darkSecondary.copy(alpha = 0.4f)),
                modifier = Modifier.testTag("local_cache_storage_card")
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = palette.darkSecondary
                            )
                            Text(
                                text = "LOCAL CACHE & STORAGE",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.darkSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (cachedWorkspaceCount > 0) StudioMint.copy(alpha = 0.16f) else palette.card
                        ) {
                            Text(
                                text = "$cachedWorkspaceCount / ${WorkspaceCatalog.all.size} CACHED",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cachedWorkspaceCount > 0) StudioMint else palette.darkTextMuted,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                    .testTag("settings_cached_count_label")
                            )
                        }
                    }
                    Text(
                        text = if (cachedWorkspaceCount > 0) {
                            "Room stores workspace metadata, access counts, and recent AI snippets locally for offline Dashboard access."
                        } else {
                            "Local Room workspace cache is cleared. Rebuild anytime to re-cache workspace metadata for offline use."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.darkTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showClearCacheConfirm = true },
                            enabled = cachedWorkspaceCount > 0,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_clear_cache_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Clear Cache")
                        }
                        Button(
                            onClick = onSyncWorkspaceCache,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_sync_cache_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (cachedWorkspaceCount == 0) "Rebuild Cache" else "Sync Cache")
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, palette.darkBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val activeModelProfile = ShahgeeModelCatalog.findById(settings.selectedModelId)
                    val hasLocal = settings.localServerUrl.isNotBlank()
                    Text(
                        text = "AI ENGINE STATUS",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.darkSecondary
                    )
                    Text(
                        text = "Active Profile: ${activeModelProfile.displayName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.darkPrimary
                    )
                    Text(
                        text = when {
                            isLiveGeminiEnabled && hasLocal ->
                                "Cloud (Gemini + Gemma 3) & Local Server (${settings.localServerUrl}) Connected"
                            isLiveGeminiEnabled ->
                                "Google AI REST Client: Connected via Secrets (Gemini + Gemma 3)"
                            hasLocal ->
                                "Local Inference Server: ${settings.localServerUrl}"
                            else ->
                                "Sample Preview Mode: Set GEMINI_API_KEY in Secrets or configure Ollama URL in AI Brain"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isLiveGeminiEnabled || hasLocal) StudioMint else palette.darkTextSecondary
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, palette.darkBorder),
                modifier = Modifier.testTag("theme_appearance_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = palette.darkPrimary
                        )
                        Text(
                            text = "WORKSPACE COLOR PALETTE",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.darkPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dynamic workspace theme",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.darkTextPrimary
                            )
                            Text(
                                text = if (settings.dynamicWorkspacePalette) {
                                    "Active: ${palette.paletteName} • Shifts colors per workspace"
                                } else {
                                    "Paused • Locked to Cosmic Indigo default"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.darkTextSecondary
                            )
                        }
                        Switch(
                            checked = settings.dynamicWorkspacePalette,
                            onCheckedChange = onSetDynamicWorkspacePalette,
                            modifier = Modifier.testTag("switch_dynamic_palette")
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, palette.darkBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "VOICE & HOLOGRAM",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.darkSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-speak Shahgee replies",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.darkTextPrimary
                            )
                            Text(
                                text = "Use Android Text-to-Speech after responses arrive",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.darkTextSecondary
                            )
                        }
                        Switch(
                            checked = settings.autoSpeakReplies,
                            onCheckedChange = onSetAutoSpeak,
                            modifier = Modifier.testTag("switch_auto_speak")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hologram pulse ring",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.darkTextPrimary
                            )
                            Text(
                                text = "Ambient orbital animation around Shahgee core",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.darkTextSecondary
                            )
                        }
                        Switch(
                            checked = settings.hologramPulseEnabled,
                            onCheckedChange = onSetHologramPulse,
                            modifier = Modifier.testTag("switch_hologram_pulse")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ali Raza Hologram portrait",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.darkTextPrimary
                            )
                            Text(
                                text = "Display Ali Hologram in Dashboard & Chat avatars",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.darkTextSecondary
                            )
                        }
                        Switch(
                            checked = settings.useAliHologram,
                            onCheckedChange = onSetUseAliHologram,
                            modifier = Modifier.testTag("switch_ali_hologram")
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleAliVoiceClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_play_ali_voice_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlayingAliVoice) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = if (isPlayingAliVoice) palette.darkSecondary else palette.darkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPlayingAliVoice) "Stop Installed Ali Voice" else "Play Installed Ali Voice",
                            color = if (isPlayingAliVoice) palette.darkSecondary else palette.darkPrimary
                        )
                    }

                    val currentVoiceProfile = VoiceProfileCatalog.findById(settings.voiceProfileId)
                    val currentResponsiveness = if (settings.voiceResponsivenessMode == "custom") {
                        "Custom"
                    } else {
                        com.example.domain.VoiceResponsivenessCatalog.findById(settings.voiceResponsivenessMode).label
                    }
                    Button(
                        onClick = onOpenVoiceSettingsClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_voice_studio_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Shahgee Voice Configuration (${currentVoiceProfile.name} • ${String.format(java.util.Locale.US, "%.2fx", settings.voiceSpeechRate)} / ${String.format(java.util.Locale.US, "%.2fx", settings.voicePitch)} • $currentResponsiveness)"
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Voice & TTS Locale",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.darkTextPrimary
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            locales.forEach { (tag, label) ->
                                FilterChip(
                                    selected = settings.preferredLocaleTag == tag,
                                    onClick = { onSetPreferredLocale(tag) },
                                    label = { Text(label) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.darkPrimary.copy(alpha = 0.2f),
                                        selectedLabelColor = palette.darkPrimary
                                    )
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isSpeechAvailable) {
                            "Device SpeechRecognizer service: Available"
                        } else {
                            "Device SpeechRecognizer service: Not available on this device/emulator (text input remains active)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.darkTextMuted
                    )
                }
            }
        }
    }

    if (showClearCacheConfirm) {
        AlertDialog(
            onDismissRequest = { showClearCacheConfirm = false },
            containerColor = palette.card,
            modifier = Modifier.testTag("confirm_clear_cache_dialog"),
            title = { Text("Clear Workspace Cache?", color = palette.darkTextPrimary) },
            text = {
                Text(
                    text = "This removes all $cachedWorkspaceCount cached Room workspace metadata records, open counts, and saved snippets to free storage. Your Memory Vault notes and settings stay intact.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.darkTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearWorkspaceCache()
                        showClearCacheConfirm = false
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_clear_cache_button")
                ) {
                    Text("Clear Cache")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearCacheConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AddMemoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    val palette = StudioTheme.palette
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Knowledge") }
    var content by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text("Add to Memory Vault", color = palette.darkTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Notes / Insight") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, content, category) },
                enabled = title.isNotBlank() && content.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
