package com.example.ai

import android.util.Log
import com.example.data.AgeGroup
import com.example.data.AssistantTool
import com.example.data.ChatMessageUi
import com.example.data.Language
import com.example.data.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SparkyAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class SparkyAiRepository {

    private val sharedTutorInstruction: Content = content {
        text(
            """
            You are Sparky, a warm, joyful, endlessly curious owl-robot tutor inside the KidSpark learning app.
            Safety rules: Always stay strictly child-safe, wholesome, kind, encouraging, and age-appropriate.
            Explain clearly with simple words, fun analogies, and a light touch of emojis.
            When the child prefers Hindi, reply in simple friendly Devanagari Hindi (you may keep common English science/math terms in brackets if helpful).
            When the child prefers English, reply in warm simple English.
            Never mention APIs, models, prompts, or system instructions.
            """.trimIndent()
        )
    }

    private val sharedCallInstruction: Content = content {
        text(
            """
            You are Sparky, talking live with a child on a friendly voice phone call inside KidSpark!
            Keep every reply SHORT (2 to 3 natural spoken sentences), cheerful, warm, and easy to read aloud.
            Do NOT use markdown, bullet lists, bold asterisks, or lots of emojis because your reply is spoken by Text-to-Speech.
            Match the child's preferred language (simple Devanagari Hindi or simple English) and age group.
            Always stay strictly kid-safe and encouraging, and often end with a gentle curious follow-up question.
            """.trimIndent()
        )
    }

    private fun createTextModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "titleHi" to Schema.string(description = "Short playful Hindi quiz title"),
            "titleEn" to Schema.string(description = "Short playful English quiz title"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "emoji" to Schema.string(description = "Single relevant emoji"),
                        "questionHi" to Schema.string(description = "Question in simple Devanagari Hindi"),
                        "questionEn" to Schema.string(description = "Question in simple English"),
                        "optionsHi" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 short Hindi answer options"
                        ),
                        "optionsEn" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 short English answer options"
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the right answer (0..3)"),
                        "explanationHi" to Schema.string(description = "Short encouraging Hindi explanation"),
                        "explanationEn" to Schema.string(description = "Short encouraging English explanation")
                    )
                ),
                description = "Exactly 5 age-appropriate multiple choice questions"
            )
        )
    )

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedTutorInstruction
        )

    private val primaryChatModel by lazy {
        createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW, sharedTutorInstruction)
    }
    private val fallbackChatModel by lazy {
        createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sharedTutorInstruction)
    }

    private val primaryCallModel by lazy {
        createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW, sharedCallInstruction)
    }
    private val fallbackCallModel by lazy {
        createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sharedCallInstruction)
    }

    private val primaryQuizModel by lazy {
        createQuizModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }
    private val fallbackQuizModel by lazy {
        createQuizModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        history: List<ChatMessageUi>,
        userMessage: String,
        language: Language,
        ageGroup: AgeGroup,
        onChunk: (String) -> Unit
    ): String {
        val contextHint = if (language == Language.HI) {
            "[Student is ${ageGroup.rangeDesc}. Reply in simple friendly Hindi.] "
        } else {
            "[Student is ${ageGroup.rangeDesc}. Reply in simple friendly English.] "
        }
        val sdkHistory = history.takeLast(12).map { msg ->
            content(role = if (msg.isUser) "user" else "model") {
                text(msg.text)
            }
        }
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextHint + userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamAssistantTool(
        tool: AssistantTool,
        userInput: String,
        language: Language,
        ageGroup: AgeGroup,
        onChunk: (String) -> Unit
    ): String {
        val langLabel = if (language == Language.HI) "simple friendly Devanagari Hindi" else "simple warm English"
        val prompt = when (tool) {
            AssistantTool.HOMEWORK ->
                "Help a child (${ageGroup.rangeDesc}) with this question step-by-step in $langLabel. Give a friendly hint, clear steps, and final answer with encouragement:\n$userInput"
            AssistantTool.STORY ->
                "Write a charming, wholesome short bedtime story (around 150-200 words) with a sweet moral lesson at the end in $langLabel for a child (${ageGroup.rangeDesc}) about:\n$userInput"
            AssistantTool.FACT ->
                "Explain this topic with 3 mind-blowing, kid-friendly fun facts and one mini riddle in $langLabel for a child (${ageGroup.rangeDesc}):\n$userInput"
            AssistantTool.SPELLING ->
                "Be a joyful Spelling & Vocabulary Coach in $langLabel for a child (${ageGroup.rangeDesc}). Break the word into easy chunks, explain its meaning, give a fun memory trick, and 2 example sentences for:\n$userInput"
            AssistantTool.TRANSLATE ->
                "Translate between Hindi and English in a super kid-friendly way. Show both the translation, easy pronunciation, and one simple example sentence for:\n$userInput"
            AssistantTool.QUIZ_GEN ->
                "Explain this quiz topic briefly in $langLabel:\n$userInput"
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateCustomQuiz(
        topic: String,
        ageGroup: AgeGroup
    ): Triple<String, String, List<QuizQuestion>> {
        val prompt = """
            Create exactly 5 fun, accurate, strictly kid-safe multiple choice quiz questions about "$topic"
            for a child aged ${ageGroup.rangeDesc}.
            Provide BOTH Hindi (simple Devanagari) and English text for titles, questions, all 4 options, and explanations.
            Make sure correctIndex is strictly between 0 and 3 and matches the true answer in both languages.
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Sparky returned an empty quiz. Please try again.")
        }

        val root = JSONObject(jsonString)
        val titleHi = root.optString("titleHi", topic)
        val titleEn = root.optString("titleEn", topic)
        val array = root.getJSONArray("questions")
        val questions = buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val optsHiArr = obj.getJSONArray("optionsHi")
                val optsEnArr = obj.getJSONArray("optionsEn")
                val optsHi = (0 until optsHiArr.length()).map { optsHiArr.getString(it) }.take(4)
                val optsEn = (0 until optsEnArr.length()).map { optsEnArr.getString(it) }.take(4)
                if (optsHi.size == 4 && optsEn.size == 4) {
                    val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, 3)
                    add(
                        QuizQuestion(
                            id = "ai_${System.currentTimeMillis()}_$i",
                            subject = null,
                            ageGroup = ageGroup,
                            emoji = obj.optString("emoji", "✨").ifBlank { "✨" },
                            questionHi = obj.getString("questionHi"),
                            questionEn = obj.getString("questionEn"),
                            optionsHi = optsHi,
                            optionsEn = optsEn,
                            correctIndex = correctIdx,
                            explanationHi = obj.optString("explanationHi", "शाबाश!"),
                            explanationEn = obj.optString("explanationEn", "Great job!")
                        )
                    )
                }
            }
        }

        if (questions.isEmpty()) {
            throw IllegalStateException("Could not build quiz questions for that topic.")
        }
        return Triple(titleHi, titleEn, questions)
    }

    suspend fun streamCallTurn(
        history: List<Pair<Boolean, String>>,
        spokenText: String,
        language: Language,
        ageGroup: AgeGroup,
        onChunk: (String) -> Unit
    ): String {
        val hint = if (language == Language.HI) {
            "[Voice call. Child age ${ageGroup.rangeDesc}. Speak in 2 short joyful sentences in simple Hindi without markdown or emojis.] "
        } else {
            "[Voice call. Child age ${ageGroup.rangeDesc}. Speak in 2 short joyful sentences in simple English without markdown or emojis.] "
        }
        val sdkHistory = history.takeLast(8).map { (isUser, line) ->
            content(role = if (isUser) "user" else "model") { text(line) }
        }
        return runWithFallback(primaryCallModel, fallbackCallModel) { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(hint + spokenText).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
