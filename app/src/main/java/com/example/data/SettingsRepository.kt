package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "quizmaster_settings")

data class AppSettings(
    val themePreference: ThemePreference = ThemePreference.DARK,
    val language: String = "English",
    val soundEffectsEnabled: Boolean = true,
    val dailyRemindersEnabled: Boolean = true,
    val achievementAlertsEnabled: Boolean = true,
    val redeemedRewards: Set<String> = emptySet(),
    val spentRewardPoints: Long = 0L,
    val bonusPoints: Long = 0L,
    val lastDailyBonusDate: String? = null,
    val bookmarkedQuestionIds: Set<String> = emptySet(),
    val preferredQuestionCount: Int = 10
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val LANGUAGE = stringPreferencesKey("language")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val DAILY_REMINDERS = booleanPreferencesKey("daily_reminders")
        val ACHIEVEMENT_ALERTS = booleanPreferencesKey("achievement_alerts")
        val REDEEMED_REWARDS = stringSetPreferencesKey("redeemed_rewards")
        val SPENT_REWARD_POINTS = longPreferencesKey("spent_reward_points")
        val BONUS_POINTS = longPreferencesKey("bonus_points")
        val LAST_DAILY_BONUS_DATE = stringPreferencesKey("last_daily_bonus_date")
        val BOOKMARKED_QUESTIONS = stringSetPreferencesKey("bookmarked_questions")
        val PREFERRED_QUESTION_COUNT = intPreferencesKey("preferred_question_count")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val themeRaw = prefs[Keys.THEME] ?: ThemePreference.DARK.name
        val theme = ThemePreference.entries.firstOrNull { it.name == themeRaw } ?: ThemePreference.DARK
        AppSettings(
            themePreference = theme,
            language = prefs[Keys.LANGUAGE] ?: "English",
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
            dailyRemindersEnabled = prefs[Keys.DAILY_REMINDERS] ?: true,
            achievementAlertsEnabled = prefs[Keys.ACHIEVEMENT_ALERTS] ?: true,
            redeemedRewards = prefs[Keys.REDEEMED_REWARDS] ?: emptySet(),
            spentRewardPoints = prefs[Keys.SPENT_REWARD_POINTS] ?: 0L,
            bonusPoints = prefs[Keys.BONUS_POINTS] ?: 0L,
            lastDailyBonusDate = prefs[Keys.LAST_DAILY_BONUS_DATE],
            bookmarkedQuestionIds = prefs[Keys.BOOKMARKED_QUESTIONS] ?: emptySet(),
            preferredQuestionCount = (prefs[Keys.PREFERRED_QUESTION_COUNT] ?: 10).coerceIn(3, 50)
        )
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.settingsDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setLanguage(language: String) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setDailyRemindersEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DAILY_REMINDERS] = enabled }
    }

    suspend fun setAchievementAlertsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.ACHIEVEMENT_ALERTS] = enabled }
    }

    suspend fun redeemReward(rewardId: String, cost: Long) {
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.REDEEMED_REWARDS] ?: emptySet()
            if (rewardId !in current) {
                prefs[Keys.REDEEMED_REWARDS] = current + rewardId
                prefs[Keys.SPENT_REWARD_POINTS] = (prefs[Keys.SPENT_REWARD_POINTS] ?: 0L) + cost
            }
        }
    }

    suspend fun claimDailyBonus(todayDate: String, rewardAmount: Long): Boolean {
        var claimed = false
        context.settingsDataStore.edit { prefs ->
            val lastDate = prefs[Keys.LAST_DAILY_BONUS_DATE]
            if (lastDate != todayDate) {
                prefs[Keys.LAST_DAILY_BONUS_DATE] = todayDate
                prefs[Keys.BONUS_POINTS] = (prefs[Keys.BONUS_POINTS] ?: 0L) + rewardAmount
                claimed = true
            }
        }
        return claimed
    }

    suspend fun toggleBookmarkQuestion(questionId: String): Boolean {
        var added = false
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_QUESTIONS] ?: emptySet()
            if (questionId in current) {
                prefs[Keys.BOOKMARKED_QUESTIONS] = current - questionId
                added = false
            } else {
                prefs[Keys.BOOKMARKED_QUESTIONS] = current + questionId
                added = true
            }
        }
        return added
    }

    suspend fun setPreferredQuestionCount(count: Int) {
        context.settingsDataStore.edit {
            it[Keys.PREFERRED_QUESTION_COUNT] = count.coerceIn(3, 50)
        }
    }
}
