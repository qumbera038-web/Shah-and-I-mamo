package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ai.GeminiAiRepository
import com.example.data.ai.GeminiApiClient
import com.example.data.local.BrainConfigRepository
import com.example.data.local.MemoryRepository
import com.example.data.local.SettingsRepository
import com.example.data.local.StudioDatabase
import com.example.data.local.WorkspaceCacheRepository
import com.example.domain.WorkspaceCatalog
import com.example.ui.StudioViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ShahgeeChatScreen
import com.example.ui.screens.VoiceSettingsScreen
import com.example.ui.screens.WorkspaceDetailScreen
import com.example.ui.theme.ALiRaZaStudioTheme
import com.example.util.HomeScreenPinHelper
import com.example.util.NetworkStatusMonitor
import com.example.voice.ShahgeeVoiceController
import java.util.Locale

private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_SHAHGEE_CHAT = "shahgee_chat"
private const val ROUTE_VOICE_SETTINGS = "voice_settings"
private const val ROUTE_WORKSPACE = "workspace/{workspaceId}"

class MainActivity : ComponentActivity() {
    private lateinit var voiceController: ShahgeeVoiceController
    private lateinit var networkMonitor: NetworkStatusMonitor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        voiceController = ShahgeeVoiceController(this)
        networkMonitor = NetworkStatusMonitor(applicationContext)
        val database = StudioDatabase.getInstance(applicationContext)
        val memoryRepository = MemoryRepository(database.memoryDao())
        val workspaceCacheRepository = WorkspaceCacheRepository(database.workspaceMetadataDao())
        val settingsRepository = SettingsRepository(applicationContext)
        val brainConfigRepository = BrainConfigRepository(applicationContext)
        val aiRepository = GeminiAiRepository(GeminiApiClient())

        setContent {
            val studioViewModel: StudioViewModel = viewModel(
                factory = StudioViewModel.Factory(
                    aiRepository = aiRepository,
                    memoryRepository = memoryRepository,
                    settingsRepository = settingsRepository,
                    brainConfigRepository = brainConfigRepository,
                    workspaceCacheRepository = workspaceCacheRepository
                )
            )
            val settings by studioViewModel.settings.collectAsStateWithLifecycle()

            ALiRaZaStudioTheme(
                activeWorkspaceId = settings.activeWorkspaceId,
                dynamicPaletteEnabled = settings.dynamicWorkspacePalette
            ) {
                val selectedTitle by studioViewModel.selectedTitle.collectAsStateWithLifecycle()
                val statusText by studioViewModel.statusText.collectAsStateWithLifecycle()
                val aiState by studioViewModel.aiState.collectAsStateWithLifecycle()
                val chatMessages by studioViewModel.chatMessages.collectAsStateWithLifecycle()
                val isChatGenerating by studioViewModel.isChatGenerating.collectAsStateWithLifecycle()
                val savedBanner by studioViewModel.savedBanner.collectAsStateWithLifecycle()
                val memories by studioViewModel.memories.collectAsStateWithLifecycle()
                val cachedWorkspaces by studioViewModel.cachedWorkspaces.collectAsStateWithLifecycle()
                val isDeviceOnline by networkMonitor.isOnline.collectAsStateWithLifecycle()
                val brainConfig by studioViewModel.brainConfig.collectAsStateWithLifecycle()
                val discoveredLocalModels by studioViewModel.discoveredLocalModels.collectAsStateWithLifecycle()
                val localServerStatus by studioViewModel.localServerStatus.collectAsStateWithLifecycle()
                val isScanningLocalServer by studioViewModel.isScanningLocalServer.collectAsStateWithLifecycle()
                val isTtsReady by voiceController.isReady.collectAsStateWithLifecycle()
                val isSpeaking by voiceController.isSpeaking.collectAsStateWithLifecycle()
                val isPlayingAliVoice by voiceController.isPlayingAliVoice.collectAsStateWithLifecycle()
                val availableSystemVoices by voiceController.availableSystemVoices.collectAsStateWithLifecycle()

                LaunchedEffect(
                    settings.preferredLocaleTag,
                    settings.voiceSpeechRate,
                    settings.voicePitch,
                    settings.systemVoiceName,
                    settings.voiceResponseDelayMs,
                    settings.conciseVoiceReplies
                ) {
                    voiceController.applyVoiceSettings(
                        localeTag = settings.preferredLocaleTag,
                        speechRate = settings.voiceSpeechRate,
                        pitch = settings.voicePitch,
                        systemVoiceName = settings.systemVoiceName,
                        responseDelayMs = settings.voiceResponseDelayMs,
                        conciseVoiceReplies = settings.conciseVoiceReplies
                    )
                }

                var pendingWorkspaceId by remember { mutableStateOf<String?>(null) }
                var pendingVoiceForChat by remember { mutableStateOf(false) }
                val isSpeechAvailable = remember {
                    SpeechRecognizer.isRecognitionAvailable(this@MainActivity)
                }

                val speechLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        val phrase = result.data
                            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                            ?.firstOrNull()
                        if (!phrase.isNullOrBlank()) {
                            if (pendingVoiceForChat) {
                                studioViewModel.sendChatMessage(
                                    prompt = phrase,
                                    onAutoSpeak = { voiceController.speak(it) }
                                )
                            } else {
                                studioViewModel.askShahgee(
                                    prompt = phrase,
                                    workspaceId = pendingWorkspaceId,
                                    onAutoSpeak = { voiceController.speak(it) }
                                )
                            }
                        } else {
                            studioViewModel.updateStatus("No speech detected. Try again or type a prompt.")
                        }
                    }
                }

                fun launchSpeechRecognition(workspaceId: String?, forChat: Boolean) {
                    pendingWorkspaceId = workspaceId
                    pendingVoiceForChat = forChat
                    if (!SpeechRecognizer.isRecognitionAvailable(this@MainActivity)) {
                        val msg = getString(R.string.speech_unavailable)
                        studioViewModel.updateStatus(msg)
                        voiceController.speak(msg)
                        return
                    }
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE,
                            Locale.forLanguageTag(settings.preferredLocaleTag).toLanguageTag()
                        )
                        putExtra(
                            RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
                            settings.voiceSilenceTimeoutMs
                        )
                        putExtra(
                            RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                            (settings.voiceSilenceTimeoutMs * 0.75).toLong().coerceAtLeast(800L)
                        )
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Shahgee")
                    }
                    runCatching { speechLauncher.launch(intent) }
                        .onFailure {
                            studioViewModel.updateStatus(getString(R.string.speech_unavailable))
                        }
                }

                val micPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) {
                        launchSpeechRecognition(pendingWorkspaceId, pendingVoiceForChat)
                    } else {
                        studioViewModel.updateStatus(getString(R.string.mic_permission_denied))
                    }
                }

                fun requestVoiceInput(workspaceId: String?, forChat: Boolean = false) {
                    pendingWorkspaceId = workspaceId
                    pendingVoiceForChat = forChat
                    if (settings.voiceBargeInEnabled) {
                        voiceController.stop()
                    }
                    val hasMicPermission = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasMicPermission) {
                        launchSpeechRecognition(workspaceId, forChat)
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }

                fun pinStudioToHome() {
                    val requested = HomeScreenPinHelper.pinStudioToHomeScreen(this@MainActivity)
                    studioViewModel.showBanner(
                        if (requested) {
                            "Pin prompt sent for ALiRaZa Studio home screen icon."
                        } else {
                            "Launcher does not support in-app pinning; add ALiRaZa Studio from your app drawer."
                        }
                    )
                }

                fun pinChatToHome() {
                    val requested = HomeScreenPinHelper.pinShahgeeChatToHomeScreen(this@MainActivity)
                    studioViewModel.showBanner(
                        if (requested) {
                            "Pin prompt sent for Shahgee Chat home screen shortcut."
                        } else {
                            "Launcher does not support in-app pinning; open Shahgee Chat from Dashboard."
                        }
                    )
                }

                val navController = rememberNavController()
                val initialRoute = remember {
                    if (intent?.action == HomeScreenPinHelper.ACTION_OPEN_SHAHGEE_CHAT) {
                        ROUTE_SHAHGEE_CHAT
                    } else {
                        ROUTE_DASHBOARD
                    }
                }

                fun toggleAliVoice() {
                    val started = voiceController.playAliVoice()
                    studioViewModel.updateStatus(
                        if (started) "Playing installed Ali voice recording." else "Ali voice playback stopped."
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = initialRoute
                ) {
                    composable(ROUTE_DASHBOARD) {
                        DashboardScreen(
                            selectedTitle = selectedTitle,
                            statusText = statusText,
                            savedBanner = savedBanner,
                            settings = settings,
                            isSpeaking = isSpeaking,
                            isPlayingAliVoice = isPlayingAliVoice,
                            memoryCount = memories.size,
                            cachedWorkspaces = cachedWorkspaces,
                            isDeviceOnline = isDeviceOnline,
                            isLiveGeminiEnabled = studioViewModel.isLiveGeminiEnabled,
                            onSpeakClick = {
                                studioViewModel.updateStatus("Listening request sent to Android speech service.")
                                requestVoiceInput(workspaceId = null, forChat = true)
                            },
                            onVoiceTestClick = {
                                val greeting = getString(R.string.speech_greeting)
                                if (isTtsReady) {
                                    voiceController.speak(greeting)
                                    studioViewModel.updateStatus("Shahgee voice greeting started.")
                                } else {
                                    studioViewModel.showBanner("Android Text-to-Speech is unavailable or initializing on this device.")
                                }
                            },
                            onStopVoiceClick = {
                                voiceController.stop()
                                studioViewModel.updateStatus("Voice playback stopped.")
                            },
                            onOpenChatClick = {
                                navController.navigate(ROUTE_SHAHGEE_CHAT)
                            },
                            onToggleAliVoiceClick = { toggleAliVoice() },
                            onToggleHologramClick = {
                                studioViewModel.setUseAliHologram(!settings.useAliHologram)
                            },
                            onPinToHomeClick = { pinStudioToHome() },
                            onClearSavedBanner = { studioViewModel.clearSavedBanner() },
                            onOpenWorkspace = { module ->
                                studioViewModel.selectWorkspace(module)
                                studioViewModel.recordWorkspaceOpened(module.id)
                                voiceController.speak("${module.title} selected")
                                navController.navigate("workspace/${module.id}")
                            },
                            onOpenWorkspaceById = { id ->
                                WorkspaceCatalog.findById(id)?.let { module ->
                                    studioViewModel.selectWorkspace(module)
                                    studioViewModel.recordWorkspaceOpened(module.id)
                                    navController.navigate("workspace/${module.id}")
                                }
                            },
                            onOpenVoiceSettingsClick = {
                                navController.navigate(ROUTE_VOICE_SETTINGS)
                            },
                            onTogglePinWorkspace = { id ->
                                studioViewModel.togglePinnedWorkspace(id)
                            },
                            onSyncCacheClick = {
                                studioViewModel.syncWorkspaceCache()
                            },
                            onSelectWorkspacePalette = { workspaceId ->
                                studioViewModel.selectWorkspacePalette(workspaceId)
                            }
                        )
                    }

                    composable(ROUTE_SHAHGEE_CHAT) {
                        ShahgeeChatScreen(
                            messages = chatMessages,
                            isGenerating = isChatGenerating,
                            isLiveGeminiEnabled = studioViewModel.isLiveGeminiEnabled,
                            hasLocalServer = settings.localServerUrl.isNotBlank(),
                            selectedModelId = settings.selectedModelId,
                            mergedMemberIds = settings.mergedMemberIds,
                            useAliHologram = settings.useAliHologram,
                            isPlayingAliVoice = isPlayingAliVoice,
                            isSpeechAvailable = isSpeechAvailable,
                            preferredLocaleTag = settings.preferredLocaleTag,
                            savedBanner = savedBanner,
                            onBack = { navController.popBackStack() },
                            onSelectModel = { studioViewModel.selectModel(it) },
                            onSendMessage = { prompt ->
                                studioViewModel.sendChatMessage(
                                    prompt = prompt,
                                    onAutoSpeak = { voiceController.speak(it) }
                                )
                            },
                            onSpeakInputClick = {
                                requestVoiceInput(workspaceId = null, forChat = true)
                            },
                            onToggleAliVoiceClick = { toggleAliVoice() },
                            onReadAloud = { text -> voiceController.speak(text) },
                            onSaveMessageToMemory = { studioViewModel.saveChatMessageToMemory(it) },
                            onClearChat = { studioViewModel.clearChatHistory() },
                            onClearSavedBanner = { studioViewModel.clearSavedBanner() },
                            onOpenVoiceSettingsClick = {
                                navController.navigate(ROUTE_VOICE_SETTINGS)
                            }
                        )
                    }

                    composable(ROUTE_VOICE_SETTINGS) {
                        VoiceSettingsScreen(
                            settings = settings,
                            isTtsReady = isTtsReady,
                            isSpeaking = isSpeaking,
                            isPlayingAliVoice = isPlayingAliVoice,
                            availableSystemVoices = availableSystemVoices,
                            savedBanner = savedBanner,
                            onBack = { navController.popBackStack() },
                            onSelectVoiceProfile = { studioViewModel.selectVoiceProfile(it) },
                            onSetSpeechRate = { studioViewModel.setVoiceSpeechRate(it) },
                            onSetPitch = { studioViewModel.setVoicePitch(it) },
                            onSetAutoSpeak = { studioViewModel.setAutoSpeak(it) },
                            onSetPreferredLocale = { studioViewModel.setPreferredLocale(it) },
                            onSetSystemVoiceName = { studioViewModel.setSystemVoiceName(it) },
                            onPreviewSpeech = { text ->
                                if (isTtsReady) {
                                    voiceController.speak(text)
                                    studioViewModel.updateStatus("Previewing Shahgee voice profile.")
                                } else {
                                    studioViewModel.showBanner("Android Text-to-Speech is unavailable or initializing on this device.")
                                }
                            },
                            onToggleAliVoiceClick = { toggleAliVoice() },
                            onStopVoiceClick = { voiceController.stop() },
                            onResetVoiceDefaults = { studioViewModel.resetVoiceSettings() },
                            onClearSavedBanner = { studioViewModel.clearSavedBanner() },
                            onSelectResponsivenessMode = { studioViewModel.selectVoiceResponsivenessMode(it) },
                            onSetResponseDelayMs = { studioViewModel.setVoiceResponseDelayMs(it) },
                            onSetSilenceTimeoutMs = { studioViewModel.setVoiceSilenceTimeoutMs(it) },
                            onSetVoiceBargeIn = { studioViewModel.setVoiceBargeInEnabled(it) },
                            onSetConciseVoiceReplies = { studioViewModel.setConciseVoiceReplies(it) }
                        )
                    }

                    composable(
                        route = ROUTE_WORKSPACE,
                        arguments = listOf(
                            navArgument("workspaceId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val workspaceId = backStackEntry.arguments?.getString("workspaceId")
                        val module = workspaceId?.let { WorkspaceCatalog.findById(it) }
                            ?: WorkspaceCatalog.all.first()

                        WorkspaceDetailScreen(
                            module = module,
                            aiState = aiState,
                            savedBanner = savedBanner,
                            memories = memories,
                            settings = settings,
                            brainConfig = brainConfig,
                            discoveredLocalModels = discoveredLocalModels,
                            localServerStatus = localServerStatus,
                            isScanningLocalServer = isScanningLocalServer,
                            isSpeechAvailable = isSpeechAvailable,
                            isLiveGeminiEnabled = studioViewModel.isLiveGeminiEnabled,
                            isPlayingAliVoice = isPlayingAliVoice,
                            cachedWorkspaceCount = cachedWorkspaces.size,
                            onBack = { navController.popBackStack() },
                            onSpeakClick = { requestVoiceInput(workspaceId = module.id, forChat = false) },
                            onSubmitPrompt = { prompt ->
                                studioViewModel.askShahgee(
                                    prompt = prompt,
                                    workspaceId = module.id,
                                    onAutoSpeak = { voiceController.speak(it) }
                                )
                            },
                            onReadAloud = { text -> voiceController.speak(text) },
                            onSaveResponse = { studioViewModel.saveResponseToMemory(it) },
                            onAddMemory = { title, content, category ->
                                studioViewModel.addMemory(title, content, category)
                            },
                            onTogglePin = { studioViewModel.toggleMemoryPin(it) },
                            onDeleteMemory = { studioViewModel.deleteMemory(it) },
                            onSetAutoSpeak = { studioViewModel.setAutoSpeak(it) },
                            onSetHologramPulse = { studioViewModel.setHologramPulse(it) },
                            onSetUseAliHologram = { studioViewModel.setUseAliHologram(it) },
                            onToggleAliVoiceClick = { toggleAliVoice() },
                            onSetPreferredLocale = { studioViewModel.setPreferredLocale(it) },
                            onSaveBrainDirective = { studioViewModel.saveBrainDirective(it) },
                            onResetBrainDirective = { studioViewModel.resetBrainDirectiveToDefault() },
                            onSelectModel = { studioViewModel.selectModel(it) },
                            onToggleMergedMember = { studioViewModel.toggleMergedMember(it) },
                            onSaveLocalServerUrl = { studioViewModel.saveLocalServerUrl(it) },
                            onScanLocalServer = { studioViewModel.scanLocalServer(it) },
                            onPinStudioToHome = { pinStudioToHome() },
                            onPinChatToHome = { pinChatToHome() },
                            onClearSavedBanner = { studioViewModel.clearSavedBanner() },
                            onOpenVoiceSettingsClick = {
                                navController.navigate(ROUTE_VOICE_SETTINGS)
                            },
                            onClearWorkspaceCache = {
                                studioViewModel.clearWorkspaceCache()
                            },
                            onSyncWorkspaceCache = {
                                studioViewModel.syncWorkspaceCache()
                            },
                            onSetDynamicWorkspacePalette = { enabled ->
                                studioViewModel.setDynamicWorkspacePalette(enabled)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (::networkMonitor.isInitialized) {
            networkMonitor.unregister()
        }
        if (::voiceController.isInitialized) {
            voiceController.shutdown()
        }
        super.onDestroy()
    }
}
