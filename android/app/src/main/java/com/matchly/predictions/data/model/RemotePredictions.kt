package com.matchly.predictions.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PredictionResponse(
    val version: String? = "v2.2.1",
    val summary: String? = null,
    val monetization: MonetizationConfig? = MonetizationConfig(),
    val matches: List<MatchPrediction> = emptyList(),
    val winners: List<LeagueWinner>? = emptyList()
)

@Serializable
data class LeagueWinner(
    val name: String,
    val reward: String,
    val days: Int = 7
)

data class RemoteFetchResult(
    val matches: List<Match>,
    val stats: PerformanceStats?,
    val monetization: MonetizationConfig?,
    val winners: List<LeagueWinner>? = emptyList(),
    val history: List<Match> = emptyList()
)

@Serializable
data class MonetizationConfig(
    val vip: VipConfig = VipConfig()
)

@Serializable
data class VipConfig(
    @SerialName("ads_removed") val adsRemoved: Boolean = true
)

@Serializable
data class MatchPrediction(
    val id: String = "",
    val league: String = "",
    @SerialName("homeTeam") val homeTeamAlt: String? = null,
    @SerialName("home_team") val home_team_alt: String? = null,
    @SerialName("awayTeam") val awayTeamAlt: String? = null,
    @SerialName("away_team") val away_team_alt: String? = null,
    val sport: String? = "FOOTBALL",
    val date: String? = null,
    val time: String? = null,
    val status: String? = "PENDING",
    val access_type: String? = "FREE",
    @SerialName("accessType") val accessTypeAlt: String? = null,
    val riskLevel: String? = "MEDIUM",
    @SerialName("risk_level") val risk_level_alt: String? = null,
    @SerialName("isMatchOfTheDay") val isMatchOfTheDayAlt: Boolean? = null,
    @SerialName("is_match_of_the_day") val is_match_of_the_day_alt: Boolean? = null,
    val prediction: PredictionDetail = PredictionDetail(mainPick = "", odds = ""),
    val result: RemoteMatchResult? = null,
    val kickoff_timestamp: Long? = null,
    val predictedScore: PredictedScoreDetail? = null,
    val correctScoreOptions: List<CorrectScoreOptionDetail>? = null,
    val homeForm: String? = null,
    val awayForm: String? = null,
    val homeLogo: String? = null,
    val awayLogo: String? = null,
    val analysis: String? = null,
    val kickoff_utc: String? = null,
    val avgGoals: Double? = null,
    val usersPickedPercent: Int? = null,
    val credit_cost: Int? = null,
    
    // Sport specific fields from JSON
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
    val homeTeam: String get() = homeTeamAlt ?: home_team_alt ?: "Home Team"
    val awayTeam: String get() = awayTeamAlt ?: away_team_alt ?: "Away Team"
    val isMatchOfTheDay: Boolean get() = isMatchOfTheDayAlt ?: is_match_of_the_day_alt ?: false
    val effectiveAccessType: String get() = access_type ?: accessTypeAlt ?: "FREE"
}

@Serializable
data class RemoteMatchResult(
    val finalScore: String? = "",
    val isCorrect: Boolean? = null
)

@Serializable
data class PredictionDetail(
    val mainPick: String,
    val odds: String,
    val confidence: Int = 75,
    val overUnder: String? = null,
    val btts: String? = null,
    val card: String? = null,
    val corner: String? = null
)

@Serializable
data class CorrectScoreOptionDetail(
    val score: String,
    val probability: Int,
    val odds: String,
    val result: String? = "PENDING",
    val isCorrect: Boolean = false
)

@Serializable
data class PredictedScoreDetail(
    val score: String,
    val odds: String
)
