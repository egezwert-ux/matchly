package com.matchly.predictions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.MatchStatus
import com.matchly.predictions.data.model.SportType
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    historyMatches: List<Match>,
    onMatchClick: (Match) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Football, 2: Basketball
    
    val filteredHistory = remember(historyMatches, selectedTab) {
        historyMatches.filter { 
            when (selectedTab) {
                1 -> it.sport == SportType.FOOTBALL
                2 -> it.sport == SportType.BASKETBALL
                else -> true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(com.matchly.predictions.R.string.history_title), fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B1220))
            )
        },
        containerColor = Color(0xFF0B1220)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Filter Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = Color(0xFF00E676),
                divider = {}
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("ALL") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("FOOTBALL") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("BASKETBALL") })
            }

            if (filteredHistory.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(com.matchly.predictions.R.string.no_history_found), color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { PerformanceSummaryCard(filteredHistory) }
                    item { RateUsCardAnimated() }
                    items(filteredHistory) { match ->
                        HistoryCard(match = match, onClick = { onMatchClick(match) })
                    }
                }
            }
        }
    }
}

@Composable
fun PerformanceSummaryCard(history: List<Match>) {
    val settled = history.filter { it.status == MatchStatus.WON || it.status == MatchStatus.LOST }
    val wins = settled.count { it.status == MatchStatus.WON }
    val losses = settled.size - wins
    val winRate = if (settled.isEmpty()) 0 else (wins * 100.0 / settled.size).roundToInt()
    val odds = settled.mapNotNull { it.prediction.odds.toDoubleOrNull() }
    val avgOdds = if (odds.isEmpty()) "-" else String.format(java.util.Locale.US, "%.2f", odds.average())
    val recentForm = settled.sortedByDescending { it.kickoff_timestamp }.take(6)
        .joinToString("") { if (it.status == MatchStatus.WON) "W" else "L" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2E))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("PAST PERFORMANCE", color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryStat("$winRate%", "WIN RATE")
                SummaryStat("$wins - $losses", "W - L")
                SummaryStat(avgOdds, "AVG ODDS")
                SummaryStat("${settled.size}", "SETTLED")
            }
            if (recentForm.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("LAST RESULTS (new → old)", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                FormBadges(form = recentForm)
            }
        }
    }
}

@Composable
private fun SummaryStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = Color.White.copy(alpha = 0.45f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RateUsCardAnimated() {
    val context = androidx.compose.ui.platform.LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF131D31),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFFFFD700), Color(0xFF00FF9F))))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⭐ ⭐ ⭐ ⭐ ⭐", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Liking Matchly AI Predictions?", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                "Rate us 5 Stars on Google Play Store to support daily free tips!",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=com.matchly.predictions"))
                    try { context.startActivity(intent) } catch (_: Exception) {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://play.google.com/store/apps/details?id=com.matchly.predictions")))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("⭐⭐⭐⭐⭐ RATE 5 STARS", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun HistoryCard(match: Match, onClick: () -> Unit) {
    val sportColor = if (match.sport == SportType.FOOTBALL) Color(0xFF00E676) else Color(0xFFFFA000)
    val statusColor = when (match.status) {
        MatchStatus.WON -> Color(0xFF00E676)
        MatchStatus.LOST -> Color(0xFFFF5252)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(match.league.uppercase(), color = sportColor, fontSize = 9.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(4.dp))
                Text("${match.home_team} vs ${match.away_team}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                val scoreText = if (match.homeScore != null && match.awayScore != null) "  ·  ${match.homeScore} - ${match.awayScore}" else ""
                Text(match.local_date_key + scoreText, color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        match.status.name,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = statusColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    match.prediction.mainPick,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
