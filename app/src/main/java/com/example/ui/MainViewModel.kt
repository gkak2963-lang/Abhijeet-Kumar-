package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.SparkyAiRepository
import com.example.data.ActiveQuizSession
import com.example.data.AiMode
import com.example.data.AiResultState
import com.example.data.AssistantTool
import com.example.data.CallStage
import com.example.data.CallTranscriptLine
import com.example.data.ChatMessageUi
import com.example.data.KidSparkDatabase
import com.example.data.KidSparkPreferences
import com.example.data.KidSparkRepository
import com.example.data.Language
import com.example.data.LearningContent
import com.example.data.QuizQuestion
import com.example.data.SoundAndSpeechHelper
import com.example.data.Subject
import com.example.data.SubjectStatUi
import com.example.data.UnfinishedQuiz
import com.example.data.UserPreferences
import com.example.data.AgeGroup
import com.example.data.AppTab
import com.example.data.LabTool
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = KidSparkDatabase.getInstance(application)
    private val preferences = KidSparkPreferences(application)
    private val repository = KidSparkRepository(database.kidSparkDao(), preferences)
    private val aiRepository = SparkyAiRepository()
    val audio = SoundAndSpeechHelper(application)

    val userPrefs: StateFlow<UserPreferences> = repository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val subjectStats: StateFlow<List<SubjectStatUi>> = repository.subjectStats
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            Subject.entries.map { SubjectStatUi(it) }
        )

    val chatMessages: StateFlow<List<ChatMessageUi>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _activeLabTool = MutableStateFlow(LabTool.FLASHCARDS)
    val activeLabTool: StateFlow<LabTool> = _activeLabTool.asStateFlow()

    private val _activeAiMode = MutableStateFlow(AiMode.CHAT)
    val activeAiMode: StateFlow<AiMode> = _activeAiMode.asStateFlow()

    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _showAvatarDialog = MutableStateFlow(false)
    val showAvatarDialog: StateFlow<Boolean> = _showAvatarDialog.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _confettiBurstId = MutableStateFlow(0)
    val confettiBurstId: StateFlow<Int> = _confettiBurstId.asStateFlow()

    // AI Chat state
    private val _chatStreamingText = MutableStateFlow("")
    val chatStreamingText: StateFlow<String> = _chatStreamingText.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    // AI Assistant state
    private val _selectedAssistantTool = MutableStateFlow(AssistantTool.HOMEWORK)
    val selectedAssistantTool: StateFlow<AssistantTool> = _selectedAssistantTool.asStateFlow()

    private val _assistantState = MutableStateFlow<AiResultState>(AiResultState.Idle)
    val assistantState: StateFlow<AiResultState> = _assistantState.asStateFlow()

    private val _generatedQuizReady = MutableStateFlow<ActiveQuizSession?>(null)
    val generatedQuizReady: StateFlow<ActiveQuizSession?> = _generatedQuizReady.asStateFlow()

    // AI Call state
    private val _isCallActive = MutableStateFlow(false)
    val isCallActive: StateFlow<Boolean> = _isCallActive.asStateFlow()

    private val _callStage = MutableStateFlow(CallStage.IDLE)
    val callStage: StateFlow<CallStage> = _callStage.asStateFlow()

    private val _callDurationSeconds = MutableStateFlow(0)
    val callDurationSeconds: StateFlow<Int> = _callDurationSeconds.asStateFlow()

    private val _callSpeakerEnabled = MutableStateFlow(true)
    val callSpeakerEnabled: StateFlow<Boolean> = _callSpeakerEnabled.asStateFlow()

    private val _callError = MutableStateFlow<String?>(null)
    val callError: StateFlow<String?> = _callError.asStateFlow()

    private val _callTranscript = MutableStateFlow<List<CallTranscriptLine>>(emptyList())
    val callTranscript: StateFlow<List<CallTranscriptLine>> = _callTranscript.asStateFlow()

    private val _callStreamingReply = MutableStateFlow("")
    val callStreamingReply: StateFlow<String> = _callStreamingReply.asStateFlow()

    private var callTimerJob: Job? = null
    private var toastJob: Job? = null
    private var activeAiJob: Job? = null

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun openAiMode(mode: AiMode) {
        _activeAiMode.value = mode
        _currentTab.value = AppTab.AI_HUB
    }

    fun selectLabTool(tool: LabTool) {
        _activeLabTool.value = tool
    }

    fun setAvatarDialogVisible(visible: Boolean) {
        _showAvatarDialog.value = visible
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _toastMessage.value = message
        toastJob = viewModelScope.launch {
            delay(2600)
            _toastMessage.value = null
        }
    }

    fun triggerConfetti() {
        _confettiBurstId.value += 1
    }

    fun toggleTheme() {
        viewModelScope.launch { repository.toggleTheme() }
    }

    fun toggleLanguage() {
        viewModelScope.launch { repository.toggleLanguage() }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val next = !userPrefs.value.soundEnabled
            repository.toggleSound()
            if (!next) audio.stopSpeaking()
        }
    }

    fun setAgeGroup(ageGroup: AgeGroup) {
        viewModelScope.launch { repository.setAgeGroup(ageGroup) }
    }

    fun setAvatar(avatar: String) {
        viewModelScope.launch {
            repository.setAvatar(avatar)
            _showAvatarDialog.value = false
            val msg = if (userPrefs.value.language == Language.HI) {
                "$avatar बढ़िया नया अवतार!"
            } else {
                "$avatar Awesome new avatar!"
            }
            showToast(msg)
        }
    }

    fun rewardLabActivity(stars: Int, badgeId: String?, toastHi: String, toastEn: String) {
        viewModelScope.launch {
            repository.addStars(stars, badgeId)
            audio.playSuccessChime(userPrefs.value.soundEnabled)
            triggerConfetti()
            showToast(if (userPrefs.value.language == Language.HI) toastHi else toastEn)
        }
    }

    fun recommendedSubject(): Subject {
        val stats = subjectStats.value
        val unplayed = stats.firstOrNull { it.attempted == 0 }
        if (unplayed != null) return unplayed.subject
        return stats.minByOrNull { it.accuracyPercent }?.subject ?: Subject.MATH
    }

    // Quiz Engine
    fun startQuiz(subject: Subject, resumeFrom: UnfinishedQuiz? = null) {
        val prefs = userPrefs.value
        val ageGroup = resumeFrom?.let { saved ->
            AgeGroup.entries.find { it.id == saved.ageGroupId }
        } ?: prefs.ageGroup
        val questions = LearningContent.questionsFor(subject, ageGroup)
        _activeQuiz.value = ActiveQuizSession(
            titleHi = subject.titleHi,
            titleEn = subject.titleEn,
            subject = subject,
            questions = questions,
            currentIndex = (resumeFrom?.currentIndex ?: 0).coerceIn(0, (questions.size - 1).coerceAtLeast(0)),
            score = resumeFrom?.score ?: 0,
            earnedStars = (resumeFrom?.score ?: 0) * 5
        )
    }

    fun resumeSavedQuiz() {
        val saved = userPrefs.value.unfinishedQuiz ?: return
        val subject = Subject.entries.find { it.id == saved.subjectId } ?: Subject.MATH
        startQuiz(subject, saved)
    }

    fun discardSavedQuiz() {
        viewModelScope.launch { repository.saveUnfinishedQuiz(null) }
    }

    fun answerQuizOption(optionIndex: Int) {
        val session = _activeQuiz.value ?: return
        if (session.selectedOption != null || session.isFinished) return
        val question = session.questions[session.currentIndex]
        val isCorrect = optionIndex == question.correctIndex
        val gained = if (isCorrect) 5 else 1
        _activeQuiz.value = session.copy(
            selectedOption = optionIndex,
            score = session.score + if (isCorrect) 1 else 0,
            earnedStars = session.earnedStars + gained
        )
        if (isCorrect) {
            audio.playSuccessChime(userPrefs.value.soundEnabled)
            triggerConfetti()
        } else {
            audio.playWrongBuzz(userPrefs.value.soundEnabled)
        }
        session.subject?.let { subj ->
            viewModelScope.launch { repository.recordSubjectAnswer(subj, isCorrect) }
        }
    }

    fun nextQuizQuestion() {
        val session = _activeQuiz.value ?: return
        val nextIndex = session.currentIndex + 1
        if (nextIndex >= session.questions.size) {
            _activeQuiz.value = session.copy(isFinished = true)
            viewModelScope.launch {
                repository.saveUnfinishedQuiz(null)
                repository.addStars(session.earnedStars, "quiz_whiz")
            }
            audio.playSuccessChime(userPrefs.value.soundEnabled)
            triggerConfetti()
        } else {
            _activeQuiz.value = session.copy(
                currentIndex = nextIndex,
                selectedOption = null
            )
            session.subject?.let { subj ->
                viewModelScope.launch {
                    repository.saveUnfinishedQuiz(
                        UnfinishedQuiz(
                            subjectId = subj.id,
                            titleHi = session.titleHi,
                            titleEn = session.titleEn,
                            currentIndex = nextIndex,
                            totalCount = session.questions.size,
                            score = session.score,
                            ageGroupId = userPrefs.value.ageGroup.id
                        )
                    )
                }
            }
        }
    }

    fun exitQuiz() {
        val session = _activeQuiz.value
        if (session != null && !session.isFinished && session.subject != null && session.currentIndex > 0) {
            viewModelScope.launch {
                repository.saveUnfinishedQuiz(
                    UnfinishedQuiz(
                        subjectId = session.subject.id,
                        titleHi = session.titleHi,
                        titleEn = session.titleEn,
                        currentIndex = session.currentIndex,
                        totalCount = session.questions.size,
                        score = session.score,
                        ageGroupId = userPrefs.value.ageGroup.id
                    )
                )
            }
        }
        _activeQuiz.value = null
    }

    fun playGeneratedQuiz() {
        val ready = _generatedQuizReady.value ?: return
        _generatedQuizReady.value = null
        _activeQuiz.value = ready
    }

    // AI Chat
    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _chatLoading.value) return
        val prefs = userPrefs.value
        val priorHistory = chatMessages.value

        _chatError.value = null
        _chatLoading.value = true
        _chatStreamingText.value = ""

        activeAiJob = viewModelScope.launch {
            try {
                repository.addChatMessage(isUser = true, text = text, mode = "chat")
                val reply = aiRepository.streamChatReply(
                    history = priorHistory,
                    userMessage = text,
                    language = prefs.language,
                    ageGroup = prefs.ageGroup,
                    onChunk = { partial -> _chatStreamingText.value = partial }
                )
                if (reply.isNotBlank()) {
                    repository.addChatMessage(isUser = false, text = reply, mode = "chat")
                    repository.addStars(2, "ai_buddy")
                } else {
                    _chatError.value = "Sparky returned an empty answer. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                _chatError.value = if (prefs.language == Language.HI) {
                    "Sparky को सोचने में थोड़ा समय लग रहा है। कृपया फिर कोशिश करें!"
                } else {
                    "Sparky took too long to reply. Please try again!"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _chatError.value = e.localizedMessage ?: "Could not reach Sparky right now."
            } finally {
                _chatLoading.value = false
                _chatStreamingText.value = ""
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory("chat")
            _chatError.value = null
        }
    }

    // AI Assistant
    fun selectAssistantTool(tool: AssistantTool) {
        _selectedAssistantTool.value = tool
        _assistantState.value = AiResultState.Idle
        _generatedQuizReady.value = null
    }

    fun runAssistant(rawInput: String) {
        val input = rawInput.trim()
        if (input.isEmpty()) return
        val tool = _selectedAssistantTool.value
        val prefs = userPrefs.value

        _generatedQuizReady.value = null
        _assistantState.value = AiResultState.Loading

        viewModelScope.launch {
            try {
                if (tool.isQuizGenerator) {
                    val (titleHi, titleEn, questions) = aiRepository.generateCustomQuiz(
                        topic = input,
                        ageGroup = prefs.ageGroup
                    )
                    _generatedQuizReady.value = ActiveQuizSession(
                        titleHi = titleHi,
                        titleEn = titleEn,
                        subject = null,
                        questions = questions,
                        isAiGenerated = true
                    )
                    _assistantState.value = AiResultState.Success(
                        if (prefs.language == Language.HI) {
                            "🎉 आपका \"$titleHi\" क्विज़ तैयार है (${questions.size} प्रश्न)!"
                        } else {
                            "🎉 Your \"$titleEn\" quiz is ready (${questions.size} questions)!"
                        }
                    )
                    repository.addStars(4, "ai_buddy")
                    triggerConfetti()
                } else {
                    val result = aiRepository.streamAssistantTool(
                        tool = tool,
                        userInput = input,
                        language = prefs.language,
                        ageGroup = prefs.ageGroup,
                        onChunk = { partial ->
                            _assistantState.value = AiResultState.Streaming(partial)
                        }
                    )
                    if (result.isNotBlank()) {
                        _assistantState.value = AiResultState.Success(result)
                        repository.addStars(3, "ai_buddy")
                    } else {
                        _assistantState.value = AiResultState.Error("Sparky returned an empty answer.")
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI assistant timed out", e)
                _assistantState.value = AiResultState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI assistant failed", e)
                _assistantState.value = AiResultState.Error(
                    e.localizedMessage ?: "Something went wrong with Sparky."
                )
            }
        }
    }

    // AI Voice Call
    fun startAiCall() {
        val prefs = userPrefs.value
        _isCallActive.value = true
        _callError.value = null
        _callDurationSeconds.value = 0
        _callStreamingReply.value = ""
        val greeting = if (prefs.language == Language.HI) {
            "नमस्ते छोटे दोस्त! मैं Sparky हूँ। आज हम किस बारे में बात करें?"
        } else {
            "Hi super explorer! I'm Sparky. What exciting thing should we talk about today?"
        }
        _callTranscript.value = listOf(CallTranscriptLine(isUser = false, text = greeting))
        startCallTimer()
        speakCallLine(greeting)
        viewModelScope.launch { repository.unlockBadge("ai_buddy") }
    }

    fun endAiCall() {
        callTimerJob?.cancel()
        audio.stopSpeaking()
        _isCallActive.value = false
        _callStage.value = CallStage.IDLE
        _callStreamingReply.value = ""
        _callError.value = null
    }

    fun setCallListening(listening: Boolean) {
        if (!_isCallActive.value) return
        if (listening) {
            audio.stopSpeaking()
            _callError.value = null
            _callStage.value = CallStage.LISTENING
        } else if (_callStage.value == CallStage.LISTENING) {
            _callStage.value = CallStage.IDLE
        }
    }

    fun toggleCallSpeaker() {
        val next = !_callSpeakerEnabled.value
        _callSpeakerEnabled.value = next
        if (!next) audio.stopSpeaking()
    }

    fun reportCallError(message: String) {
        _callError.value = message
        if (_callStage.value == CallStage.LISTENING) {
            _callStage.value = CallStage.IDLE
        }
    }

    fun sendCallTurn(spokenRaw: String) {
        val spoken = spokenRaw.trim()
        if (spoken.isEmpty() || !_isCallActive.value) return
        val prefs = userPrefs.value
        val historyPairs = _callTranscript.value.map { it.isUser to it.text }

        _callError.value = null
        _callTranscript.value = _callTranscript.value + CallTranscriptLine(isUser = true, text = spoken)
        _callStage.value = CallStage.THINKING
        _callStreamingReply.value = ""

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamCallTurn(
                    history = historyPairs,
                    spokenText = spoken,
                    language = prefs.language,
                    ageGroup = prefs.ageGroup,
                    onChunk = { partial -> _callStreamingReply.value = partial }
                )
                if (!_isCallActive.value) return@launch
                if (reply.isNotBlank()) {
                    _callTranscript.value = _callTranscript.value + CallTranscriptLine(isUser = false, text = reply)
                    _callStreamingReply.value = ""
                    repository.addStars(2, "ai_buddy")
                    speakCallLine(reply)
                } else {
                    _callStage.value = CallStage.IDLE
                    _callError.value = "Sparky didn't catch that. Try again!"
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI call turn timed out", e)
                _callStage.value = CallStage.IDLE
                _callError.value = "Connection timed out. Tap mic to speak again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI call turn failed", e)
                _callStage.value = CallStage.IDLE
                _callError.value = e.localizedMessage ?: "Could not reach Sparky on this call."
            }
        }
    }

    private fun speakCallLine(text: String) {
        if (!_callSpeakerEnabled.value || !userPrefs.value.soundEnabled) {
            _callStage.value = CallStage.IDLE
            return
        }
        _callStage.value = CallStage.SPEAKING
        audio.speak(
            text = text,
            language = userPrefs.value.language,
            enabled = true,
            onComplete = {
                if (_isCallActive.value && _callStage.value == CallStage.SPEAKING) {
                    _callStage.value = CallStage.IDLE
                }
            }
        )
    }

    private fun startCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (_isCallActive.value) {
                delay(1000)
                _callDurationSeconds.value += 1
            }
        }
    }

    fun speakText(text: String) {
        audio.speak(text, userPrefs.value.language, userPrefs.value.soundEnabled)
    }

    override fun onCleared() {
        super.onCleared()
        activeAiJob?.cancel()
        callTimerJob?.cancel()
        audio.release()
    }
}
