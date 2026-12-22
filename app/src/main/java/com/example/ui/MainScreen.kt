package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AiMode
import com.example.data.AppTab
import com.example.data.AssistantTool
import com.example.data.Language
import com.example.ui.components.AvatarPickerDialog
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.KidSparkTopBar
import com.example.ui.components.ToastBanner
import com.example.ui.screens.AiHubScreen
import com.example.ui.screens.BadgesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LabsScreen
import com.example.ui.screens.QuizScreen

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, "होम", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(AppTab.LABS, R.string.nav_labs, "लैब्स", Icons.Rounded.Extension, Icons.Outlined.Extension),
    NavDestination(AppTab.AI_HUB, R.string.nav_ai, "Sparky AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestination(AppTab.BADGES, R.string.nav_badges, "बैज", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents)
)

@Composable
fun KidSparkApp(viewModel: MainViewModel) {
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val subjectStats by viewModel.subjectStats.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeLabTool by viewModel.activeLabTool.collectAsStateWithLifecycle()
    val activeAiMode by viewModel.activeAiMode.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val showAvatarDialog by viewModel.showAvatarDialog.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val confettiBurstId by viewModel.confettiBurstId.collectAsStateWithLifecycle()

    // AI states
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatStreamingText by viewModel.chatStreamingText.collectAsStateWithLifecycle()
    val chatLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val selectedAssistantTool by viewModel.selectedAssistantTool.collectAsStateWithLifecycle()
    val assistantState by viewModel.assistantState.collectAsStateWithLifecycle()
    val generatedQuizReady by viewModel.generatedQuizReady.collectAsStateWithLifecycle()
    val isCallActive by viewModel.isCallActive.collectAsStateWithLifecycle()
    val callStage by viewModel.callStage.collectAsStateWithLifecycle()
    val callDurationSeconds by viewModel.callDurationSeconds.collectAsStateWithLifecycle()
    val callSpeakerEnabled by viewModel.callSpeakerEnabled.collectAsStateWithLifecycle()
    val callError by viewModel.callError.collectAsStateWithLifecycle()
    val callTranscript by viewModel.callTranscript.collectAsStateWithLifecycle()
    val callStreamingReply by viewModel.callStreamingReply.collectAsStateWithLifecycle()

    val isHi = prefs.language == Language.HI

    BackHandler(enabled = activeQuiz == null && currentTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    val bgBrush = if (prefs.isDarkTheme) {
        Brush.verticalGradient(
            listOf(Color(0xFF0C1026), Color(0xFF151436), Color(0xFF0F1F38))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFFFFF7E6), Color(0xFFEAF4FF), Color(0xFFF3ECFF))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail && activeQuiz == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isHi) dest.labelHi else stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && activeQuiz == null) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isHi) dest.labelHi else stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val quizSession = activeQuiz
                        if (quizSession != null) {
                            QuizScreen(
                                session = quizSession,
                                language = prefs.language,
                                onSelectOption = viewModel::answerQuizOption,
                                onNext = viewModel::nextQuizQuestion,
                                onExit = viewModel::exitQuiz,
                                onSpeak = viewModel::speakText,
                                modifier = Modifier.widthIn(max = 760.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 900.dp)
                            ) {
                                KidSparkTopBar(
                                    prefs = prefs,
                                    onToggleTheme = viewModel::toggleTheme,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onToggleSound = viewModel::toggleSound
                                )

                                Crossfade(
                                    targetState = currentTab,
                                    modifier = Modifier.weight(1f),
                                    label = "tab_crossfade"
                                ) { tab ->
                                    when (tab) {
                                        AppTab.HOME -> HomeScreen(
                                            prefs = prefs,
                                            recommendedSubject = viewModel.recommendedSubject(),
                                            onSelectAgeGroup = viewModel::setAgeGroup,
                                            onAvatarClick = { viewModel.setAvatarDialogVisible(true) },
                                            onStartQuiz = { subj -> viewModel.startQuiz(subj) },
                                            onResumeQuiz = viewModel::resumeSavedQuiz,
                                            onDiscardQuiz = viewModel::discardSavedQuiz,
                                            onOpenAiMode = viewModel::openAiMode,
                                            onOpenAiQuizBuilder = {
                                                viewModel.selectAssistantTool(AssistantTool.QUIZ_GEN)
                                                viewModel.openAiMode(AiMode.ASSISTANT)
                                            }
                                        )

                                        AppTab.LABS -> LabsScreen(
                                            activeTool = activeLabTool,
                                            language = prefs.language,
                                            soundEnabled = prefs.soundEnabled,
                                            onSelectTool = viewModel::selectLabTool,
                                            onSpeak = viewModel::speakText,
                                            onPlayTone = { freq ->
                                                viewModel.audio.playTone(freq, 260, prefs.soundEnabled)
                                            },
                                            onReward = viewModel::rewardLabActivity
                                        )

                                        AppTab.AI_HUB -> AiHubScreen(
                                            activeMode = activeAiMode,
                                            language = prefs.language,
                                            chatMessages = chatMessages,
                                            chatStreamingText = chatStreamingText,
                                            chatLoading = chatLoading,
                                            chatError = chatError,
                                            selectedTool = selectedAssistantTool,
                                            assistantState = assistantState,
                                            generatedQuizReady = generatedQuizReady,
                                            isCallActive = isCallActive,
                                            callStage = callStage,
                                            callDurationSeconds = callDurationSeconds,
                                            callSpeakerEnabled = callSpeakerEnabled,
                                            callError = callError,
                                            callTranscript = callTranscript,
                                            callStreamingReply = callStreamingReply,
                                            onSelectMode = viewModel::openAiMode,
                                            onSendChat = viewModel::sendChatMessage,
                                            onClearChat = viewModel::clearChatHistory,
                                            onSelectTool = viewModel::selectAssistantTool,
                                            onRunAssistant = viewModel::runAssistant,
                                            onPlayGeneratedQuiz = viewModel::playGeneratedQuiz,
                                            onStartCall = viewModel::startAiCall,
                                            onEndCall = viewModel::endAiCall,
                                            onSetCallListening = viewModel::setCallListening,
                                            onSendCallTurn = viewModel::sendCallTurn,
                                            onToggleCallSpeaker = viewModel::toggleCallSpeaker,
                                            onReportCallError = viewModel::reportCallError,
                                            onSpeak = viewModel::speakText
                                        )

                                        AppTab.BADGES -> BadgesScreen(
                                            prefs = prefs,
                                            subjectStats = subjectStats
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Global confetti burst & toast feedback
        ConfettiOverlay(burstId = confettiBurstId)
        ToastBanner(
            message = toastMessage,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 86.dp)
        )

        if (showAvatarDialog) {
            AvatarPickerDialog(
                currentAvatar = prefs.avatar,
                language = prefs.language,
                onSelect = viewModel::setAvatar,
                onDismiss = { viewModel.setAvatarDialogVisible(false) }
            )
        }
    }
}
