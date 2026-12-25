package com.example.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.GlassNavigationDock
import com.example.ui.components.NavigationDockItem
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LiquidTheme
import com.example.viewmodel.HistoryViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.VoiceAssistantViewModel

object NavigationRoutes {
    const val HOME = "home"
    const val LIVE = "live"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation(
    assistantViewModel: VoiceAssistantViewModel = viewModel()
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(NavigationRoutes.HOME) }

    val historyViewModel: HistoryViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(
                    application = assistantViewModel.getApplication(),
                    ttsHelper = assistantViewModel.textToSpeechHelper
                ) as T
            }
        }
    )

    val uiState by assistantViewModel.uiState.collectAsState()
    val speechState by assistantViewModel.speechRecognizerHelper.speechState.collectAsState()

    val historyConversations by historyViewModel.conversations.collectAsState()
    val historySearchQuery by historyViewModel.searchQuery.collectAsState()

    val voiceSettings by settingsViewModel.voiceSettings.collectAsState()
    val availableVoices by settingsViewModel.availableVoices.collectAsState()
    val isSpeakingPreview by settingsViewModel.isSpeakingPreview.collectAsState()

    // Microphone Permission Launcher
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            assistantViewModel.startListening(
                onPermissionRequired = { /* Already handled */ }
            )
        } else {
            Toast.makeText(
                context,
                "Microphone permission is required for voice commands.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val requestMicAndStartListening = {
        val permissionCheck = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        )
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            assistantViewModel.startListening(
                onPermissionRequired = {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val dockItems = remember {
        listOf(
            NavigationDockItem(
                route = NavigationRoutes.HOME,
                title = "Home",
                icon = Icons.Default.AutoAwesome,
                testTag = "tab_home"
            ),
            NavigationDockItem(
                route = NavigationRoutes.LIVE,
                title = "Live",
                icon = Icons.Default.Forum,
                testTag = "tab_live"
            ),
            NavigationDockItem(
                route = NavigationRoutes.HISTORY,
                title = "History",
                icon = Icons.Default.History,
                testTag = "tab_history"
            ),
            NavigationDockItem(
                route = NavigationRoutes.SETTINGS,
                title = "Settings",
                icon = Icons.Default.Settings,
                testTag = "tab_settings"
            )
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.fillMaxSize()
    ) { _ ->
        // Background with subtle atmospheric fluid caustics
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LiquidTheme.glass.canvasBackground)
        ) {
            val glassColors = LiquidTheme.glass

            // Atmospheric Caustics Background Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                // Top-left cyan caustic glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glassColors.ambientCausticCyan,
                            Color.Transparent
                        ),
                        center = Offset(width * 0.15f, height * 0.15f),
                        radius = width * 0.7f
                    ),
                    radius = width * 0.7f,
                    center = Offset(width * 0.15f, height * 0.15f),
                    blendMode = BlendMode.Screen
                )

                // Bottom-right aurora violet caustic glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glassColors.ambientCausticViolet,
                            Color.Transparent
                        ),
                        center = Offset(width * 0.85f, height * 0.8f),
                        radius = width * 0.85f
                    ),
                    radius = width * 0.85f,
                    center = Offset(width * 0.85f, height * 0.8f),
                    blendMode = BlendMode.Screen
                )
            }

            // Screen content container with insets padding
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Crossfade(targetState = currentTab, label = "TabCrossfade") { tab ->
                    when (tab) {
                        NavigationRoutes.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                speechState = speechState,
                                onMicClick = requestMicAndStartListening,
                                onStopListening = { assistantViewModel.stopListening() },
                                onSendMessage = { text ->
                                    assistantViewModel.sendTextMessage(text)
                                },
                                onStopSpeaking = { assistantViewModel.stopSpeaking() },
                                onNavigateToLive = { currentTab = NavigationRoutes.LIVE },
                                onNavigateToHistory = { currentTab = NavigationRoutes.HISTORY },
                                onNavigateToSettings = { currentTab = NavigationRoutes.SETTINGS },
                                onDismissError = { assistantViewModel.dismissError() },
                                onRetryClick = { assistantViewModel.retryLastQuery() }
                            )
                        }

                        NavigationRoutes.LIVE -> {
                            ConversationScreen(
                                uiState = uiState,
                                speechState = speechState,
                                onBackClick = { currentTab = NavigationRoutes.HOME },
                                onNewChatClick = { assistantViewModel.startNewChat() },
                                onSendMessage = { text ->
                                    assistantViewModel.sendTextMessage(text)
                                },
                                onMicClick = requestMicAndStartListening,
                                onStopListening = { assistantViewModel.stopListening() },
                                onSpeakMessage = { id, text ->
                                    assistantViewModel.speakMessage(id, text)
                                },
                                onStopSpeaking = { assistantViewModel.stopSpeaking() },
                                onDismissError = { assistantViewModel.dismissError() },
                                onRetryClick = { assistantViewModel.retryLastQuery() }
                            )
                        }

                        NavigationRoutes.HISTORY -> {
                            HistoryScreen(
                                conversations = historyConversations,
                                searchQuery = historySearchQuery,
                                onSearchQueryChange = { historyViewModel.updateSearchQuery(it) },
                                onSelectConversation = { id ->
                                    assistantViewModel.loadConversation(id)
                                    currentTab = NavigationRoutes.LIVE
                                },
                                onDeleteConversation = { id ->
                                    historyViewModel.deleteConversation(id)
                                },
                                onClearAll = {
                                    historyViewModel.clearAllConversations()
                                    assistantViewModel.startNewChat()
                                }
                            )
                        }

                        NavigationRoutes.SETTINGS -> {
                            SettingsScreen(
                                voiceSettings = voiceSettings,
                                availableVoices = availableVoices,
                                isSpeakingPreview = isSpeakingPreview,
                                onSelectVoice = { voice -> settingsViewModel.selectVoice(voice) },
                                onSpeedChange = { speed -> settingsViewModel.updateSpeed(speed) },
                                onPitchChange = { pitch -> settingsViewModel.updatePitch(pitch) },
                                onAutoSpeakChange = { auto -> settingsViewModel.toggleAutoSpeak(auto) },
                                onPreviewVoice = { settingsViewModel.previewVoice() }
                            )
                        }
                    }
                }

                // Floating Liquid Glass Navigation Dock at bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    GlassNavigationDock(
                        items = dockItems,
                        selectedRoute = currentTab,
                        onItemSelected = { currentTab = it }
                    )
                }
            }
        }
    }
}
