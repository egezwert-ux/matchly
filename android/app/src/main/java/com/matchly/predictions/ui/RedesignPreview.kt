package com.matchly.predictions.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.matchly.predictions.data.model.*
import com.matchly.predictions.ui.theme.MatchlyTheme

@Preview(showBackground = true, backgroundColor = 0xFF070B14)
@Composable
fun MainScreenPreview() {
    MatchlyTheme {
        MainScreen(
            matches = listOf(
                Match(
                    id = "1",
                    league = "Premier League",
                    home_team = "Arsenal",
                    away_team = "Liverpool",
                    time = "21:00",
                    local_date_key = "2026-08-17",
                    prediction = PredictionData("Home Win", "1.95", 85),
                    sport = SportType.FOOTBALL
                )
            ),
            isRefreshing = false,
            onRefresh = {},
            isMatchUnlocked = { false },
            credits = 250,
            onMatchClick = {},
            onProfileClick = {},
            onClaimDaily = {},
            streakCount = 5,
            matchOfTheDay = null
        )
    }
}
