package com.matchly.predictions.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class MatchStatus { PENDING, WON, LOST, CANCELLED }

@Serializable
enum class AccessType { FREE, CREDIT, AD_UNLOCK, VIP }

@Serializable
enum class SportType { FOOTBALL, BASKETBALL }

object CreditCosts {
    // Football Costs
    const val FB_MAIN_PICK = 20
    const val FB_SCORE_PREDICTION = 30
    const val FB_CORRECT_SCORE = 40
    const val FB_BTTS = 15
    const val FB_OVER_UNDER = 15
    
    // Basketball Costs
    const val BB_MAIN_PICK = 25
    const val BB_SPREAD = 20
    const val BB_TOTAL_POINTS = 20
    const val BB_QUARTER_WINNER = 15

    // Shared Costs
    const val CARDS = 10
    const val CORNERS = 10
    const val ADVANCED_ANALYSIS = 25
    const val FULL_ANALYSIS = 40
}

object Rewards {
    const val DAILY_REWARD = 20
    const val CORRECT_GUESS = 10
    const val DAILY_GUESS_LIMIT = 5
}

@Serializable
enum class RiskLevel { LOW, MEDIUM, HIGH }

@Serializable
enum class ComboType { SAFE, MEDIUM_RISK, HIGH_RISK }

@Serializable
data class LeaderboardEntry(
    val username: String,
    val accuracy: Int,
    val rank: Int,
    val isCurrentUser: Boolean = false
)

@Serializable
data class CorrectScoreOption(
    val score: String,
    val probability: Int,
    val odds: String,
    val isCorrect: Boolean = false,
    val result: String = "PENDING"
)

@Serializable
data class PredictedScoreOption(
    val score: String,
    val odds: String
)

@Serializable
data class Comment(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val text: String = "",
    val timestamp: Long = 0,
    val censored: Boolean = false
)

@Serializable
data class Match(
    val id: String,
    val league: String,
    @SerialName("homeTeam") val home_team: String,
    @SerialName("awayTeam") val away_team: String,
    val kickoff_timestamp: Long = 0,
    @SerialName("date") val local_date_key: String,
    val time: String,
    val sport: SportType = SportType.FOOTBALL,
    val prediction: PredictionData,
    val predictedScore: PredictedScoreOption? = null,
    
    // Root level result fields matching user JSON
    @SerialName("home_score") val homeScore: Int? = null,
    @SerialName("away_score") val awayScore: Int? = null,
    @SerialName("is_finished") val isFinished: Boolean = false,
    
    val correctScoreOptions: List<CorrectScoreOption>? = null,
    val homeForm: String = "",
    val awayForm: String = "",
    val homeLogo: String = "",
    val awayLogo: String = "",
    val avgGoals: Double = 0.0,
    val usersPickedPercent: Int = 50,
    val analysis: String = "",
    val access_type: AccessType = AccessType.FREE,
    val risk_level: RiskLevel = RiskLevel.MEDIUM,
    val status: MatchStatus = MatchStatus.PENDING,
    val is_match_of_the_day: Boolean = false,
    val kickoff_utc: String = "",
    val special_analysis: String = "",
    val credit_cost: Int = 20,

    // Sport Specific Fields (Optional)
    val spread: String? = null,
    val totalPoints: String? = null,
    val player1: String? = null,
    val player2: String? = null,
    val tournament: String? = null,
    val sets: String? = null,
    val games: String? = null,
    val handicap: String? = null,
    val firstHalf: String? = null
) {
    val home_main_pick: String get() = prediction.mainPick
    val main_pick_odds: Double get() = prediction.odds.toDoubleOrNull() ?: 0.0
    val confidence_percent: Int get() = prediction.confidence
    
    val is_locked: Boolean get() = access_type != AccessType.FREE
    val match_finished: Boolean get() = isFinished
    
    // Check if a specific part of prediction is unlocked (to be managed by ViewModel)
    var isMainPickUnlocked: Boolean = access_type == AccessType.FREE
    var isOverUnderUnlocked: Boolean = access_type == AccessType.FREE
    var isBttsUnlocked: Boolean = access_type == AccessType.FREE
    var isCorrectScoreUnlocked: Boolean = access_type == AccessType.FREE
    var isAnalysisUnlocked: Boolean = access_type == AccessType.FREE

    // Advanced Logic to calculate WIN/LOSS based on result
    val calculatedStatus: MatchStatus get() {
        if (!isFinished) return MatchStatus.PENDING
        val h = homeScore ?: return MatchStatus.PENDING
        val a = awayScore ?: return MatchStatus.PENDING
        
        val pick = prediction.mainPick.lowercase()
        return when {
            pick.contains("home win") -> if (h > a) MatchStatus.WON else MatchStatus.LOST
            pick.contains("away win") -> if (a > h) MatchStatus.WON else MatchStatus.LOST
            pick.contains("draw") -> if (h == a) MatchStatus.WON else MatchStatus.LOST
            pick.contains("over 2.5") -> if (h + a > 2.5) MatchStatus.WON else MatchStatus.LOST
            pick.contains("under 2.5") -> if (h + a < 2.5) MatchStatus.WON else MatchStatus.LOST
            pick.contains("over 1.5") -> if (h + a > 1.5) MatchStatus.WON else MatchStatus.LOST
            pick.contains("under 3.5") -> if (h + a < 3.5) MatchStatus.WON else MatchStatus.LOST
            pick.contains("btts yes") || pick.contains("gg") -> if (h > 0 && a > 0) MatchStatus.WON else MatchStatus.LOST
            pick.contains("btts no") || pick.contains("ng") -> if (h == 0 || a == 0) MatchStatus.WON else MatchStatus.LOST
            else -> MatchStatus.PENDING
        }
    }
}

@Serializable
data class PredictionData(
    val mainPick: String,
    val odds: String,
    val confidence: Int,
    val overUnder: String = "",
    val btts: String = "",
    val card: String = "",
    val corner: String = ""
)

@Serializable
data class PerformanceStats(
    val win_count: Int = 0,
    val loss_count: Int = 0,
    val win_rate: String = "0%",
    val total_win_rate: String,
    val avg_odds: String,
    val total_predictions: Int,
    val last_results: List<Boolean>,
    val yesterday_summary: String
)

@Serializable
data class KuponItem(
    val match: Match,
    val prediction: String,
    val odds: String
)

@Serializable
data class Kupon(
    val items: List<KuponItem> = emptyList()
) {
    val total_odds: Double get() = if (items.isEmpty()) 0.0 else items.fold(1.0) { acc, item ->
        acc * (item.odds.toDoubleOrNull() ?: 1.0)
    }
}

@Serializable
data class Combo(
    val id: String,
    val type: ComboType,
    val matches: List<Match>,
    val total_odds: Double
)

@Serializable
data class AiExpert(
    val id: String,
    val name: String,
    val category: String, // "EKSTRA GÜVENLİ", "SAFE", "HIGH RISK", "STATS"
    val badgeColorHex: String,
    val avatarUrl: String = "",
    val description: String,
    val profit90d: String,
    val winRatePercent: Int,
    val avgOdds: String,
    val bestStreakDays: Int,
    val last7DaysHistory: List<String>, // "WON", "LOST", "PENDING"
    val targetMinOdds: Double,
    val targetMaxOdds: Double,
    val matchCount: Int
)
