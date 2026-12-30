package com.matchly.predictions.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.matchly.predictions.data.model.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreManager(private val context: Context) {

    companion object {
        val AD_UNLOCK_COUNT = intPreferencesKey("ad_unlock_count")
        val FREE_UNLOCK_ID = stringPreferencesKey("free_unlock_id")
        val FREE_UNLOCK_DATE = stringPreferencesKey("free_unlock_date")
        val LAST_VALID_TIME = longPreferencesKey("last_valid_time")
        val IS_VIP = booleanPreferencesKey("is_vip")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val UNLOCKED_IDS = stringSetPreferencesKey("unlocked_ids")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LEGAL_ACCEPTED = booleanPreferencesKey("legal_accepted")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val PUSH_HIGH_ODDS = booleanPreferencesKey("push_high_odds")
        val PUSH_SAFE_PICKS = booleanPreferencesKey("push_safe_picks")
        val IS_RATING_PROMPT_SHOWN = booleanPreferencesKey("is_rating_prompt_shown")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val LAST_STREAK_DATE = stringPreferencesKey("last_streak_date")
        val HAS_USED_STREAK_REWARD = booleanPreferencesKey("has_used_streak_reward")
        val STREAK_VIP_END_DATE = longPreferencesKey("streak_vip_end_date")
        val USER_CORRECT_COUNT = intPreferencesKey("user_correct_count")
        val USER_WRONG_COUNT = intPreferencesKey("user_wrong_count")
        val USERNAME = stringPreferencesKey("username")
        val USER_XP = intPreferencesKey("user_xp")
        val USER_LEVEL = intPreferencesKey("user_level")
        val USER_GUESSES = stringPreferencesKey("user_guesses")
        val CREDITS = intPreferencesKey("user_credits")
        val LAST_DAILY_CLAIM = stringPreferencesKey("last_daily_claim")
        val PROCESSED_GUESSES = stringSetPreferencesKey("processed_guesses")
        val IS_SCREENSHOT_ALLOWED = booleanPreferencesKey("is_screenshot_allowed")
    }

    val adUnlockCount: Flow<Int> = context.dataStore.data.map { it[AD_UNLOCK_COUNT] ?: 0 }
    val freeUnlockId: Flow<String> = context.dataStore.data.map { it[FREE_UNLOCK_ID] ?: "" }
    val freeUnlockDate: Flow<String> = context.dataStore.data.map { it[FREE_UNLOCK_DATE] ?: "" }
    val lastValidTime: Flow<Long> = context.dataStore.data.map { it[LAST_VALID_TIME] ?: 0L }
    val isVip: Flow<Boolean> = context.dataStore.data.map { it[IS_VIP] ?: false }
    val appLanguage: Flow<String> = context.dataStore.data.map { it[APP_LANGUAGE] ?: Language.ENGLISH.name }
    val unlockedIds: Flow<Set<String>> = context.dataStore.data.map { it[UNLOCKED_IDS] ?: emptySet() }
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }
    val legalAccepted: Flow<Boolean> = context.dataStore.data.map { it[LEGAL_ACCEPTED] ?: false }
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { it[IS_DARK_MODE] ?: true }
    val pushHighOdds: Flow<Boolean> = context.dataStore.data.map { it[PUSH_HIGH_ODDS] ?: true }
    val pushSafePicks: Flow<Boolean> = context.dataStore.data.map { it[PUSH_SAFE_PICKS] ?: true }
    val isRatingPromptShown: Flow<Boolean> = context.dataStore.data.map { it[IS_RATING_PROMPT_SHOWN] ?: false }
    val streakCount: Flow<Int> = context.dataStore.data.map { it[STREAK_COUNT] ?: 0 }
    val lastStreakDate: Flow<String> = context.dataStore.data.map { it[LAST_STREAK_DATE] ?: "" }
    val hasUsedStreakReward: Flow<Boolean> = context.dataStore.data.map { it[HAS_USED_STREAK_REWARD] ?: false }
    val streakVipEndDate: Flow<Long> = context.dataStore.data.map { it[STREAK_VIP_END_DATE] ?: 0L }
    val userCorrectCount: Flow<Int> = context.dataStore.data.map { it[USER_CORRECT_COUNT] ?: 0 }
    val userWrongCount: Flow<Int> = context.dataStore.data.map { it[USER_WRONG_COUNT] ?: 0 }
    val username: Flow<String> = context.dataStore.data.map { it[USERNAME] ?: "" }
    val userXp: Flow<Int> = context.dataStore.data.map { it[USER_XP] ?: 0 }
    val userLevel: Flow<Int> = context.dataStore.data.map { it[USER_LEVEL] ?: 1 }
    val userGuesses: Flow<String> = context.dataStore.data.map { it[USER_GUESSES] ?: "{}" }
    val credits: Flow<Int> = context.dataStore.data.map { it[CREDITS] ?: 240 }
    val lastDailyClaim: Flow<String> = context.dataStore.data.map { it[LAST_DAILY_CLAIM] ?: "" }
    val processedGuesses: Flow<Set<String>> = context.dataStore.data.map { it[PROCESSED_GUESSES] ?: emptySet() }
    val isScreenshotAllowed: Flow<Boolean> = context.dataStore.data.map { it[IS_SCREENSHOT_ALLOWED] ?: false }

    suspend fun saveAdUnlockCount(count: Int) { context.dataStore.edit { it[AD_UNLOCK_COUNT] = count } }
    suspend fun setFreeUnlockMatch(id: String, date: String) { 
        context.dataStore.edit { 
            it[FREE_UNLOCK_ID] = id
            it[FREE_UNLOCK_DATE] = date
        } 
    }
    suspend fun saveLastValidTime(time: Long) { context.dataStore.edit { it[LAST_VALID_TIME] = time } }
    suspend fun saveVipStatus(isVip: Boolean) { context.dataStore.edit { it[IS_VIP] = isVip } }
    suspend fun saveLanguage(language: String) { context.dataStore.edit { it[APP_LANGUAGE] = language } }
    suspend fun saveUnlockedIds(ids: Set<String>) { context.dataStore.edit { it[UNLOCKED_IDS] = ids } }
    suspend fun setOnboardingCompleted(completed: Boolean) { context.dataStore.edit { it[ONBOARDING_COMPLETED] = completed } }
    suspend fun setLegalAccepted(accepted: Boolean) { context.dataStore.edit { it[LEGAL_ACCEPTED] = accepted } }
    suspend fun setDarkMode(isDark: Boolean) { context.dataStore.edit { it[IS_DARK_MODE] = isDark } }
    suspend fun setPushHighOdds(enabled: Boolean) { context.dataStore.edit { it[PUSH_HIGH_ODDS] = enabled } }
    suspend fun setPushSafePicks(enabled: Boolean) { context.dataStore.edit { it[PUSH_SAFE_PICKS] = enabled } }
    suspend fun setRatingPromptShown(shown: Boolean) { context.dataStore.edit { it[IS_RATING_PROMPT_SHOWN] = shown } }
    suspend fun saveStreak(count: Int, date: String) { context.dataStore.edit { it[STREAK_COUNT] = count; it[LAST_STREAK_DATE] = date } }
    suspend fun setStreakRewardUsed() { context.dataStore.edit { it[HAS_USED_STREAK_REWARD] = true } }
    suspend fun setStreakVipEndDate(time: Long) { context.dataStore.edit { it[STREAK_VIP_END_DATE] = time } }
    suspend fun updateUserStats(correct: Int, wrong: Int) {
        context.dataStore.edit { 
            it[USER_CORRECT_COUNT] = (it[USER_CORRECT_COUNT] ?: 0) + correct
            it[USER_WRONG_COUNT] = (it[USER_WRONG_COUNT] ?: 0) + wrong
        }
    }
    suspend fun saveUsername(name: String) { context.dataStore.edit { it[USERNAME] = name } }
    suspend fun saveUserXp(xp: Int) { context.dataStore.edit { it[USER_XP] = xp } }
    suspend fun saveUserLevel(level: Int) { context.dataStore.edit { it[USER_LEVEL] = level } }
    suspend fun saveUserGuesses(guessesJson: String) { context.dataStore.edit { it[USER_GUESSES] = guessesJson } }
    suspend fun saveCredits(count: Int) { context.dataStore.edit { it[CREDITS] = count } }
    suspend fun saveDailyClaim(date: String) { context.dataStore.edit { it[LAST_DAILY_CLAIM] = date } }
    suspend fun saveProcessedGuesses(ids: Set<String>) { context.dataStore.edit { it[PROCESSED_GUESSES] = ids } }
    suspend fun setScreenshotAllowed(allowed: Boolean) { context.dataStore.edit { it[IS_SCREENSHOT_ALLOWED] = allowed } }
}
