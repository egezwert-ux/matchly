package com.matchly.predictions.data

import com.matchly.predictions.data.model.*
import java.time.LocalDate

object PredictionDataSource {
    
    val manualPredictions = listOf(
        Match(
            id = "offline_1",
            league = "Sistem Kontrol",
            home_team = "İnternet Bağlantısı",
            away_team = "Bekleniyor...",
            kickoff_timestamp = System.currentTimeMillis() / 1000,
            local_date_key = LocalDate.now().toString(),
            time = "00:00",
            prediction = PredictionData(
                mainPick = "Bağlantı Yok",
                odds = "1.00",
                confidence = 100,
                overUnder = "0.5 Alt",
                btts = "N/A"
            ),
            access_type = AccessType.FREE,
            risk_level = RiskLevel.LOW,
            status = MatchStatus.PENDING,
            kickoff_utc = "2025-02-24T22:45:00Z"
        )
    )

    val stats = PerformanceStats(
        total_win_rate = "0%",
        avg_odds = "0.00",
        total_predictions = 0,
        last_results = emptyList(),
        yesterday_summary = "Veri yüklenemedi, lütfen bağlantınızı kontrol edin."
    )

    val safeCombo: Combo? = null
    val mediumRiskCombo: Combo? = null
    val highRiskCombo: Combo? = null
}
