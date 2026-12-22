package com.example.data

enum class Language(val code: String, val displayName: String, val switchLabel: String) {
    HI("hi", "हिंदी", "English"),
    EN("en", "English", "हिंदी")
}

enum class AgeGroup(val id: String, val label: String, val rangeDesc: String) {
    JUNIOR("junior", "4–6 yrs", "4 to 6 years old"),
    EXPLORER("explorer", "7–9 yrs", "7 to 9 years old"),
    GENIUS("genius", "10–12 yrs", "10 to 12 years old")
}

enum class Subject(
    val id: String,
    val emoji: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String
) {
    MATH("math", "🔢", "गणित (Maths)", "Maths", "एडैप्टिव मैथ्स और पहेलियाँ", "Adaptive Math & Adventure"),
    ENGLISH("english", "🔤", "इंग्लिश (English)", "English", "व्याकरण, शब्द और विलोम", "Grammar, Words & Opposites"),
    SCIENCE("science", "🔬", "साइंस (Science)", "Science", "अंतरिक्ष, प्रकृति और शरीर", "Space, Nature & Body"),
    GK("gk", "🇮🇳", "GK & India", "GK & India", "राज्य, राजधानी और दुनिया", "States, Capitals & World"),
    LOGIC("logic", "🧩", "लॉजिक (Logic)", "Logic", "पैटर्न और ब्रेन टीज़र", "Patterns & Brain Teasers")
}

enum class AppTab {
    HOME,
    LABS,
    AI_HUB,
    BADGES
}

enum class LabTool(val titleHi: String, val titleEn: String, val emoji: String) {
    FLASHCARDS("फ्लैशकार्ड", "Flashcards", "🃏"),
    CODING("कोडिंग", "Coding", "🤖"),
    DRAW("ड्राइंग", "Drawing", "🎨"),
    MEMORY("मेमोरी", "Memory", "🧠"),
    PIANO("पियानो", "Piano", "🎹"),
    TABLES("पहाड़े", "Tables", "✖️"),
    EXPLORER("खोज", "Explorer", "🌍")
}

enum class AiMode(val titleHi: String, val titleEn: String, val emoji: String) {
    CHAT("AI चैट", "AI Chat", "💬"),
    ASSISTANT("AI सहायक", "Assistant", "✨"),
    CALL("AI कॉल", "AI Call", "📞")
}

enum class AssistantTool(
    val id: String,
    val emoji: String,
    val titleHi: String,
    val titleEn: String,
    val hintHi: String,
    val hintEn: String,
    val isQuizGenerator: Boolean = false
) {
    HOMEWORK(
        "homework", "📝", "होमवर्क हेल्पर", "Homework Helper",
        "जैसे: 3/4 + 1/2 कैसे जोड़ें?", "e.g., How do plants make food?"
    ),
    STORY(
        "story", "📖", "कहानी निर्माता", "Story Maker",
        "जैसे: एक बहादुर कछुए की कहानी", "e.g., A brave puppy on the Moon"
    ),
    QUIZ_GEN(
        "quiz", "🎯", "AI क्विज़ बनाएं", "AI Quiz Builder",
        "जैसे: डायनासोर या सौरमंडल", "e.g., Dinosaurs, Space, Fractions",
        isQuizGenerator = true
    ),
    FACT(
        "fact", "💡", "मज़ेदार तथ्य", "Fun Fact",
        "जैसे: आसमान नीला क्यों है?", "e.g., Why do stars twinkle?"
    ),
    SPELLING(
        "spelling", "🔤", "स्पेलिंग कोच", "Spelling Coach",
        "जैसे: Astronaut या Photosynthesis", "e.g., Butterfly, Telescope"
    ),
    TRANSLATE(
        "translate", "🌐", "हिंदी ↔ इंग्लिश", "Translator",
        "कोई शब्द या वाक्य लिखें...", "Type a word or sentence..."
    )
}

enum class CallStage {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

data class QuizQuestion(
    val id: String,
    val subject: Subject?,
    val ageGroup: AgeGroup,
    val emoji: String,
    val questionHi: String,
    val questionEn: String,
    val optionsHi: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationHi: String,
    val explanationEn: String
)

data class ActiveQuizSession(
    val titleHi: String,
    val titleEn: String,
    val subject: Subject?,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val score: Int = 0,
    val earnedStars: Int = 0,
    val isFinished: Boolean = false,
    val isAiGenerated: Boolean = false
)

data class UnfinishedQuiz(
    val subjectId: String,
    val titleHi: String,
    val titleEn: String,
    val currentIndex: Int,
    val totalCount: Int,
    val score: Int,
    val ageGroupId: String
)

data class FlashcardItem(
    val id: String,
    val categoryHi: String,
    val categoryEn: String,
    val emoji: String,
    val frontHi: String,
    val frontEn: String,
    val backHi: String,
    val backEn: String
)

data class ExplorerFact(
    val id: String,
    val topicHi: String,
    val topicEn: String,
    val emoji: String,
    val factHi: String,
    val factEn: String
)

data class GridPos(val row: Int, val col: Int)

enum class BotCommand(val symbol: String, val label: String) {
    UP("⬆️", "Up"),
    DOWN("⬇️", "Down"),
    LEFT("⬅️", "Left"),
    RIGHT("➡️", "Right")
}

data class CodingLevel(
    val id: Int,
    val titleHi: String,
    val titleEn: String,
    val start: GridPos,
    val goal: GridPos,
    val walls: Set<GridPos>,
    val hintSteps: Int
)

data class BadgeItem(
    val id: String,
    val emoji: String,
    val titleHi: String,
    val titleEn: String,
    val descHi: String,
    val descEn: String
)

data class ChatMessageUi(
    val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val mode: String = "chat",
    val timestamp: Long = System.currentTimeMillis()
)

data class SubjectStatUi(
    val subject: Subject,
    val attempted: Int = 0,
    val correct: Int = 0
) {
    val accuracyPercent: Int
        get() = if (attempted == 0) 0 else (correct * 100) / attempted
}

data class CallTranscriptLine(
    val isUser: Boolean,
    val text: String
)

sealed interface AiResultState {
    data object Idle : AiResultState
    data object Loading : AiResultState
    data class Streaming(val text: String) : AiResultState
    data class Success(val text: String) : AiResultState
    data class Error(val message: String) : AiResultState
}

val AVATAR_CHOICES = listOf("🦁", "🐼", "🦊", "🦄", "🐸", "🐯", "🦉", "🚀")
const val DAILY_STAR_GOAL = 50
