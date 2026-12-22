package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class KidSparkRepository(
    private val dao: KidSparkDao,
    private val prefs: KidSparkPreferences
) {
    val userPreferences: Flow<UserPreferences> = prefs.preferencesFlow

    val chatMessages: Flow<List<ChatMessageUi>> = dao.observeMessages("chat").map { rows ->
        rows.map {
            ChatMessageUi(
                id = it.id,
                isUser = it.role == "user",
                text = it.text,
                mode = it.mode,
                timestamp = it.timestamp
            )
        }
    }

    val subjectStats: Flow<List<SubjectStatUi>> = dao.observeSubjectStats().map { rows ->
        val byId = rows.associateBy { it.subjectId }
        Subject.entries.map { subject ->
            val entity = byId[subject.id]
            SubjectStatUi(
                subject = subject,
                attempted = entity?.attempted ?: 0,
                correct = entity?.correct ?: 0
            )
        }
    }

    suspend fun recordSubjectAnswer(subject: Subject, isCorrect: Boolean) {
        val existing = dao.getSubjectStat(subject.id)
        dao.upsertSubjectStat(
            SubjectStatEntity(
                subjectId = subject.id,
                attempted = (existing?.attempted ?: 0) + 1,
                correct = (existing?.correct ?: 0) + if (isCorrect) 1 else 0,
                lastPlayed = System.currentTimeMillis()
            )
        )
    }

    suspend fun addChatMessage(isUser: Boolean, text: String, mode: String = "chat"): Long {
        return dao.insertMessage(
            ChatMessageEntity(
                role = if (isUser) "user" else "model",
                text = text,
                mode = mode,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearChatHistory(mode: String = "chat") {
        dao.clearMessages(mode)
    }

    suspend fun addStars(amount: Int, badgeIdToUnlock: String? = null) =
        prefs.addStars(amount, badgeIdToUnlock)

    suspend fun unlockBadge(badgeId: String) = prefs.unlockBadge(badgeId)

    suspend fun toggleTheme() = prefs.toggleTheme()

    suspend fun toggleLanguage() = prefs.toggleLanguage()

    suspend fun toggleSound() = prefs.toggleSound()

    suspend fun setAgeGroup(ageGroup: AgeGroup) = prefs.setAgeGroup(ageGroup)

    suspend fun setAvatar(avatar: String) = prefs.setAvatar(avatar)

    suspend fun saveUnfinishedQuiz(unfinished: UnfinishedQuiz?) =
        prefs.saveUnfinishedQuiz(unfinished)
}
