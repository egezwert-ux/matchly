package com.matchly.predictions.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.matchly.predictions.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

object PredictionRepository {
    private const val FOOTBALL_URL = "https://raw.githubusercontent.com/egezwert-ux/matchly/main/docs/predictions.json"
    private const val BASKETBALL_URL = "https://raw.githubusercontent.com/egezwert-ux/matchly/refs/heads/main/docs/basketpred"
    
    private lateinit var applicationContext: Context
    
    // Formatters for Local Display
    private fun getLocalDateFormatter() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private fun getLocalTimeFormatter() = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun initialize(context: Context) {
        applicationContext = context.applicationContext
    }
    
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    private fun isNetworkAvailable(): Boolean {
        return try {
            val connectivityManager = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchRemoteData(userLang: String = "en"): RemoteFetchResult = withContext(Dispatchers.IO) {
        val timestamp = System.currentTimeMillis()
        
        val footballResponse = fetchFromJsonUrl("$FOOTBALL_URL?t=$timestamp")
        val basketballResponse = fetchFromJsonUrl("$BASKETBALL_URL?t=$timestamp")

        val combinedMatches = mutableListOf<Match>()
        var finalStats: PerformanceStats? = null
        var finalMonetization: MonetizationConfig? = null
        val finalWinners = mutableListOf<LeagueWinner>()

        footballResponse?.let {
            val result = processResponse(it, userLang, SportType.FOOTBALL)
            combinedMatches.addAll(result.matches)
            finalStats = result.stats
            finalMonetization = result.monetization
            result.winners?.let { w -> finalWinners.addAll(w) }
        }

        basketballResponse?.let {
            val result = processResponse(it, userLang, SportType.BASKETBALL)
            combinedMatches.addAll(result.matches)
            // Use stats from football as primary, or merge if needed
        }

        if (combinedMatches.isEmpty()) {
            getCachedResponse()?.let { 
                return@withContext processResponse(it, userLang, SportType.FOOTBALL) 
            } ?: run {
                return@withContext getFallbackMockData()
            }
        } else {
            // Cache only football for now as legacy fallback
            footballResponse?.let { saveResponseToCache(it) }
        }

        RemoteFetchResult(combinedMatches, finalStats, finalMonetization, finalWinners)
    }

    private fun fetchFromJsonUrl(url: String): PredictionResponse? {
        if (!isNetworkAvailable()) return null
        return try {
            val request = Request.Builder().url(url).cacheControl(CacheControl.FORCE_NETWORK).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                json.decodeFromString<PredictionResponse>(response.body?.string() ?: return null)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun processResponse(response: PredictionResponse, userLang: String, forceSport: SportType? = null): RemoteFetchResult {
        val matches = response.matches.map { remote ->
            // 1. JSON'dan gelen TR saatini Parse et
            val trFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("Europe/Istanbul") // Kaynak her zaman TR saati
            }
            
            val dateObj = try {
                if (!remote.date.isNullOrBlank() && !remote.time.isNullOrBlank()) {
                    // JSON'daki tarihi TR saati olarak parse et
                    val trFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("Europe/Istanbul")
                    }
                    trFormat.parse("${remote.date} ${remote.time}") ?: Date()
                } else {
                    Date((remote.kickoff_timestamp ?: (System.currentTimeMillis()/1000)) * 1000L)
                }
            } catch (e: Exception) {
                Date()
            }
            
            // 2. Kullanıcının Yerel Formatına Çevir
            // ÖNEMLİ: localDateKey maçın yerel cihazdaki GÜNÜDÜR. Shifting olmaması için bu kilit.
            val localDateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(dateObj)
            val localTimeStr = SimpleDateFormat("HH:mm", Locale.US).format(dateObj)

            // Skor Tahminleri İşleme
            val processedCorrectScores = remote.correctScoreOptions?.map { opt ->
                CorrectScoreOption(
                    score = opt.score,
                    probability = opt.probability,
                    odds = opt.odds,
                    isCorrect = opt.isCorrect,
                    result = if (opt.isCorrect) "WON" else "PENDING"
                )
            }

            val (hScore, aScore) = try {
                val score = remote.result?.finalScore
                if (!score.isNullOrBlank() && score.contains("-")) {
                    val parts = score.split("-")
                    parts[0].trim().toIntOrNull() to parts[1].trim().toIntOrNull()
                } else null to null
            } catch (e: Exception) { null to null }

            Match(
                id = remote.id,
                league = remote.league, // Stop translating as requested
                home_team = remote.homeTeam,
                away_team = remote.awayTeam,
                kickoff_timestamp = remote.kickoff_timestamp ?: (dateObj.time / 1000L),
                local_date_key = localDateKey, 
                time = localTimeStr,
                sport = forceSport ?: try { SportType.valueOf(remote.sport?.uppercase() ?: "FOOTBALL") } catch(e: Exception) { SportType.FOOTBALL },
                prediction = PredictionData(
                    mainPick = remote.prediction.mainPick, // Stop translating as requested
                    odds = remote.prediction.odds,
                    confidence = remote.prediction.confidence,
                    overUnder = remote.prediction.overUnder ?: "N/A",
                    btts = remote.prediction.btts ?: "N/A",
                    card = remote.prediction.card ?: "",
                    corner = remote.prediction.corner ?: ""
                ),
                predictedScore = remote.predictedScore?.let {
                    PredictedScoreOption(score = it.score, odds = it.odds)
                },
                homeScore = hScore,
                awayScore = aScore,
                isFinished = !remote.result?.finalScore.isNullOrBlank(),
                correctScoreOptions = processedCorrectScores,
                access_type = when(remote.effectiveAccessType.uppercase()) {
                    "FREE" -> AccessType.FREE
                    "CREDIT" -> AccessType.CREDIT
                    "AD_UNLOCK" -> AccessType.AD_UNLOCK
                    "VIP" -> AccessType.VIP
                    else -> AccessType.FREE
                },
                risk_level = when (remote.riskLevel?.uppercase()) {
                    "LOW" -> RiskLevel.LOW
                    "HIGH" -> RiskLevel.HIGH
                    else -> RiskLevel.MEDIUM
                },
                status = when (remote.status?.uppercase()) {
                    "WON" -> MatchStatus.WON
                    "LOST" -> MatchStatus.LOST
                    "CANCELLED" -> MatchStatus.CANCELLED
                    else -> MatchStatus.PENDING
                },
                is_match_of_the_day = remote.isMatchOfTheDay,
                analysis = remote.analysis ?: "",
                credit_cost = remote.credit_cost ?: 20,
                
                // Sport specific fields mapping
                spread = remote.spread,
                totalPoints = remote.totalPoints,
                player1 = remote.player1,
                player2 = remote.player2,
                tournament = remote.tournament,
                sets = remote.sets,
                games = remote.games,
                handicap = remote.handicap,
                firstHalf = remote.firstHalf
            )
        }

        // Statleri gercek sonuclardan hesapla (sabit/uydurma degerler yerine)
        val settled = matches.filter { it.status == MatchStatus.WON || it.status == MatchStatus.LOST }
        val wins = settled.count { it.status == MatchStatus.WON }
        val losses = settled.size - wins
        val winRate = if (settled.isEmpty()) "0%" else "${(wins * 100.0 / settled.size).roundToInt()}%"
        val oddsValues = matches.mapNotNull { it.prediction.odds.toDoubleOrNull() }
        val avgOdds = if (oddsValues.isEmpty()) "0.00" else String.format(Locale.US, "%.2f", oddsValues.average())
        val lastResults = settled
            .sortedByDescending { it.kickoff_timestamp }
            .take(5)
            .map { it.status == MatchStatus.WON }

        return RemoteFetchResult(
            matches = matches,
            stats = PerformanceStats(
                win_count = wins,
                loss_count = losses,
                win_rate = winRate,
                total_win_rate = winRate,
                avg_odds = avgOdds,
                total_predictions = matches.size,
                last_results = lastResults,
                yesterday_summary = response.summary ?: ""
            ),
            monetization = response.monetization,
            winners = response.winners
        )
    }

    private fun getFallbackMockData(): RemoteFetchResult {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val mockMatches = listOf(
            Match(
                id = "mock_fb_1",
                league = "Premier League",
                home_team = "Arsenal",
                away_team = "Liverpool",
                local_date_key = todayStr,
                time = "20:30",
                sport = SportType.FOOTBALL,
                prediction = PredictionData(mainPick = "Home Win", odds = "1.95", confidence = 85, overUnder = "Over 2.5", btts = "Yes"),
                predictedScore = PredictedScoreOption(score = "2 - 1", odds = "8.50"),
                analysis = "Arsenal evinde yüksek gol temposuna sahip. Liverpool deplasmanda skora katkı veriyor.",
                access_type = AccessType.FREE,
                is_match_of_the_day = true
            ),
            Match(
                id = "mock_fb_2",
                league = "La Liga",
                home_team = "Real Madrid",
                away_team = "Barcelona",
                local_date_key = todayStr,
                time = "22:00",
                sport = SportType.FOOTBALL,
                prediction = PredictionData(mainPick = "Over 2.5", odds = "1.75", confidence = 80, overUnder = "Over 2.5", btts = "Yes"),
                predictedScore = PredictedScoreOption(score = "2 - 2", odds = "12.00"),
                analysis = "El Clasico mücadelesinde her iki takım da gol yollarında çok etkili.",
                access_type = AccessType.CREDIT,
                credit_cost = 20
            ),
            Match(
                id = "mock_bb_1",
                league = "NBA",
                home_team = "LA Lakers",
                away_team = "Boston Celtics",
                local_date_key = todayStr,
                time = "03:30",
                sport = SportType.BASKETBALL,
                prediction = PredictionData(mainPick = "Home Win", odds = "1.80", confidence = 78),
                spread = "Lakers -3.5",
                totalPoints = "Over 224.5",
                analysis = "Lakers kendi sahasındaki tempolu hücum oyunuyla avantajlı.",
                access_type = AccessType.CREDIT,
                credit_cost = 25
            ),
            Match(
                id = "mock_bb_2",
                league = "EuroLeague",
                home_team = "Anadolu Efes",
                away_team = "Fenerbahçe Beko",
                local_date_key = todayStr,
                time = "19:30",
                sport = SportType.BASKETBALL,
                prediction = PredictionData(mainPick = "Over 162.5", odds = "1.85", confidence = 82),
                spread = "Efes -2.5",
                totalPoints = "Over 162.5",
                analysis = "EuroLeague derbisinde yüksek skor beklenen bir mücadele.",
                access_type = AccessType.FREE
            )
        )

        return RemoteFetchResult(
            matches = mockMatches,
            stats = PerformanceStats(
                total_win_rate = "85%",
                avg_odds = "1.82",
                total_predictions = mockMatches.size,
                last_results = listOf(true, true, true, false, true),
                yesterday_summary = "Bülten güncellendi."
            ),
            monetization = null
        )
    }

    private fun saveResponseToCache(response: PredictionResponse) {
        try {
            val jsonString = json.encodeToString(response)
            applicationContext.getSharedPreferences("matchly_cache", Context.MODE_PRIVATE)
                .edit().putString("latest_json_response", jsonString).apply()
        } catch (e: Exception) {}
    }

    private fun getCachedResponse(): PredictionResponse? {
        return try {
            val jsonString = applicationContext.getSharedPreferences("matchly_cache", Context.MODE_PRIVATE)
                .getString("latest_json_response", null) ?: return null
            json.decodeFromString<PredictionResponse>(jsonString)
        } catch (e: Exception) { null }
    }
}
