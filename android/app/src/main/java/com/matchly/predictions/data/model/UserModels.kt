package com.matchly.predictions.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val uid: String = "",
    val username: String = "Guest",
    val avatarUrl: String = "",
    val country: String = "US",
    val joinDate: Long = System.currentTimeMillis(),
    val isVip: Boolean = false,
    val xp: Int = 0,
    val level: Int = 1,
    val totalPredictions: Int = 0,
    val correctPicks: Int = 0,
    val wrongPicks: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val credits: Int = 0,
    val guessWins: Int = 0,
    val accuracy: Double = 0.0,
    val leaderboardScore: Double = 0.0,
    val favoriteLeague: String = "",
    val achievements: List<String> = emptyList(),
    val referralCode: String = "",
    val isAdmin: Boolean = false,
    val lastDailyClaim: Long = 0
) {
    val levelName: String get() = when {
        level >= 50 -> "Matchly Legend"
        level >= 20 -> "Elite Predictor"
        level >= 10 -> "Expert"
        level >= 5 -> "Analyst"
        else -> "Rookie"
    }
    
    val nextLevelXp: Int get() = level * 100 // Simple formula: Lvl 1 needs 100, Lvl 2 needs 200, etc.
}

@Serializable
enum class LeaderboardType {
    GLOBAL, WEEKLY, MONTHLY, ACCURACY, GUESS_MASTERS, PROFIT
}

@Serializable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val xpReward: Int,
    val creditReward: Int
)
