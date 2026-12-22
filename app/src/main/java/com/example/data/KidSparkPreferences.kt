package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.kidSparkDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kidspark_prefs"
)

data class UserPreferences(
    val stars: Int = 0,
    val dailyStars: Int = 0,
    val streak: Int = 1,
    val lastActiveDay: String = "",
    val isDarkTheme: Boolean = false,
    val language: Language = Language.HI,
    val soundEnabled: Boolean = true,
    val ageGroup: AgeGroup = AgeGroup.EXPLORER,
    val avatar: String = "🦁",
    val unlockedBadges: Set<String> = emptySet(),
    val unfinishedQuiz: UnfinishedQuiz? = null
) {
    val level: Int
        get() = (stars / 100) + 1
}

class KidSparkPreferences(private val context: Context) {
    private object Keys {
        val STARS = intPreferencesKey("stars")
        val DAILY_STARS = intPreferencesKey("daily_stars")
        val STREAK = intPreferencesKey("streak")
        val LAST_ACTIVE_DAY = stringPreferencesKey("last_active_day")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language")
        val SOUND = booleanPreferencesKey("sound")
        val AGE_GROUP = stringPreferencesKey("age_group")
        val AVATAR = stringPreferencesKey("avatar")
        val BADGES = stringSetPreferencesKey("badges")
        val UNFINISHED_QUIZ = stringPreferencesKey("unfinished_quiz")
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val preferencesFlow: Flow<UserPreferences> = context.kidSparkDataStore.data.map { prefs ->
        val today = todayKey()
        val lastDay = prefs[Keys.LAST_ACTIVE_DAY] ?: ""
        val dailyStars = if (lastDay == today) prefs[Keys.DAILY_STARS] ?: 0 else 0
        UserPreferences(
            stars = prefs[Keys.STARS] ?: 0,
            dailyStars = dailyStars,
            streak = (prefs[Keys.STREAK] ?: 1).coerceAtLeast(1),
            lastActiveDay = lastDay,
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            language = Language.entries.find { it.code == prefs[Keys.LANGUAGE] } ?: Language.HI,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            ageGroup = AgeGroup.entries.find { it.id == prefs[Keys.AGE_GROUP] } ?: AgeGroup.EXPLORER,
            avatar = prefs[Keys.AVATAR] ?: "🦁",
            unlockedBadges = prefs[Keys.BADGES] ?: emptySet(),
            unfinishedQuiz = prefs[Keys.UNFINISHED_QUIZ]?.let(::decodeUnfinishedQuiz)
        )
    }

    suspend fun addStars(amount: Int, badgeIdToUnlock: String? = null) {
        if (amount <= 0 && badgeIdToUnlock == null) return
        val today = todayKey()
        context.kidSparkDataStore.edit { prefs ->
            val currentStars = prefs[Keys.STARS] ?: 0
            val lastDay = prefs[Keys.LAST_ACTIVE_DAY] ?: ""
            val currentDaily = if (lastDay == today) prefs[Keys.DAILY_STARS] ?: 0 else 0
            val currentStreak = prefs[Keys.STREAK] ?: 0
            val updatedStreak = when {
                lastDay == today -> currentStreak.coerceAtLeast(1)
                lastDay.isEmpty() -> 1
                else -> currentStreak + 1
            }
            val newStars = currentStars + amount
            val newDaily = currentDaily + amount
            prefs[Keys.STARS] = newStars
            prefs[Keys.DAILY_STARS] = newDaily
            prefs[Keys.STREAK] = updatedStreak
            prefs[Keys.LAST_ACTIVE_DAY] = today

            val badges = (prefs[Keys.BADGES] ?: emptySet()).toMutableSet()
            if (newStars >= 10) badges.add("first_spark")
            if (newStars >= 100) badges.add("star_collector")
            if (newDaily >= DAILY_STAR_GOAL) badges.add("daily_hero")
            if (badgeIdToUnlock != null) badges.add(badgeIdToUnlock)
            prefs[Keys.BADGES] = badges
        }
    }

    suspend fun unlockBadge(badgeId: String) {
        context.kidSparkDataStore.edit { prefs ->
            val badges = (prefs[Keys.BADGES] ?: emptySet()).toMutableSet()
            badges.add(badgeId)
            prefs[Keys.BADGES] = badges
        }
    }

    suspend fun toggleTheme() {
        context.kidSparkDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = !(prefs[Keys.DARK_THEME] ?: false)
        }
    }

    suspend fun toggleLanguage() {
        context.kidSparkDataStore.edit { prefs ->
            val current = prefs[Keys.LANGUAGE] ?: Language.HI.code
            prefs[Keys.LANGUAGE] = if (current == Language.HI.code) Language.EN.code else Language.HI.code
        }
    }

    suspend fun toggleSound() {
        context.kidSparkDataStore.edit { prefs ->
            prefs[Keys.SOUND] = !(prefs[Keys.SOUND] ?: true)
        }
    }

    suspend fun setAgeGroup(ageGroup: AgeGroup) {
        context.kidSparkDataStore.edit { prefs ->
            prefs[Keys.AGE_GROUP] = ageGroup.id
        }
    }

    suspend fun setAvatar(avatar: String) {
        context.kidSparkDataStore.edit { prefs ->
            prefs[Keys.AVATAR] = avatar
        }
    }

    suspend fun saveUnfinishedQuiz(unfinished: UnfinishedQuiz?) {
        context.kidSparkDataStore.edit { prefs ->
            if (unfinished == null) {
                prefs.remove(Keys.UNFINISHED_QUIZ)
            } else {
                val json = JSONObject().apply {
                    put("subjectId", unfinished.subjectId)
                    put("titleHi", unfinished.titleHi)
                    put("titleEn", unfinished.titleEn)
                    put("currentIndex", unfinished.currentIndex)
                    put("totalCount", unfinished.totalCount)
                    put("score", unfinished.score)
                    put("ageGroupId", unfinished.ageGroupId)
                }
                prefs[Keys.UNFINISHED_QUIZ] = json.toString()
            }
        }
    }

    private fun decodeUnfinishedQuiz(raw: String): UnfinishedQuiz? {
        return try {
            val obj = JSONObject(raw)
            UnfinishedQuiz(
                subjectId = obj.getString("subjectId"),
                titleHi = obj.optString("titleHi", "क्विज़"),
                titleEn = obj.optString("titleEn", "Quiz"),
                currentIndex = obj.optInt("currentIndex", 0),
                totalCount = obj.optInt("totalCount", 5),
                score = obj.optInt("score", 0),
                ageGroupId = obj.optString("ageGroupId", AgeGroup.EXPLORER.id)
            )
        } catch (_: Exception) {
            null
        }
    }
}
