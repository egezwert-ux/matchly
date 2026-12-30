package com.matchly.predictions.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matchly.predictions.R
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.MatchStatus
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LastMatchesScreen(
    matches: List<Match>,
    isVip: Boolean,
    onBack: () -> Unit
) {
    var selectedLeague by remember { mutableStateOf("All Leagues") }
    var selectedOddsRange by remember { mutableStateOf("All Odds") }

    val leagues = remember(matches) { listOf("All Leagues") + matches.map { it.league }.distinct().sorted() }
    val oddsRanges = listOf("All Odds", "1.0 - 1.50", "1.50 - 2.00", "2.00+")

    val filteredMatches = remember(matches, selectedLeague, selectedOddsRange) {
        matches.filter { match ->
            val leagueMatch = selectedLeague == "All Leagues" || match.league == selectedLeague
            val oddsMatch = when (selectedOddsRange) {
                "1.0 - 1.50" -> match.main_pick_odds in 1.0..1.50
                "1.50 - 2.00" -> match.main_pick_odds > 1.50 && match.main_pick_odds <= 2.00
                "2.00+" -> match.main_pick_odds > 2.00
                else -> true
            }
            leagueMatch && oddsMatch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = stringResource(R.string.winning_predictions), 
                        color = Color(0xFF00E676), 
                        fontWeight = FontWeight.Black, 
                        fontSize = 22.sp,
                        letterSpacing = 1.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F1216))
            )
        },
        containerColor = Color(0xFF0F1216)
    ) { padding ->
        val wonMatches = filteredMatches.filter { it.status == MatchStatus.WON }
        val lostMatches = filteredMatches.filter { it.status == MatchStatus.LOST }
        val totalFinished = wonMatches.size + lostMatches.size
        
        val totalInvestment = totalFinished.toDouble()
        val totalReturn = wonMatches.sumOf { it.main_pick_odds }
        val roi = if (totalInvestment > 0) ((totalReturn - totalInvestment) / totalInvestment) * 100 else 0.0

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text("FILTERS", color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(oddsRanges) { range ->
                            FilterChipPro(label = range, isSelected = selectedOddsRange == range) { selectedOddsRange = range }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(leagues) { league ->
                            FilterChipPro(label = league, isSelected = selectedLeague == league) { selectedLeague = league }
                        }
                    }
                }
            }

            if (totalFinished > 0) {
                item {
                    HistorySummaryCard(wonMatches.size, lostMatches.size, totalFinished, roi)
                }

                item {
                    AnalyticsChartCard(filteredMatches.take(20).reversed())
                }

                item {
                    Text(
                        text = if (isVip) "Filtered Results" else "Recent Verified Wins",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black
                    )
                }

                val displayedMatches = if (isVip) filteredMatches.filter { it.status == MatchStatus.WON } 
                                     else filteredMatches.filter { it.status == MatchStatus.WON }.take(10)

                items(displayedMatches) { match ->
                    WonMatchCard(match)
                }
            } else {
                item {
                    Box(modifier = Modifier.fillParentMaxSize().padding(bottom = 100.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.FilterList, null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No matches found for selected filters.", color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun FilterChipPro(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = if (isSelected) Color(0xFF00E676) else Color(0xFF1B2228),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) null else BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.Black else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun AnalyticsChartCard(recentMatches: List<Match>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TrendingUp, null, tint = Color(0xFF00E676), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Performance Trend", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                PerformanceLineChart(recentMatches)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Visual trend based on current filters. Points indicate win/loss sequence.", color = Color.Gray, fontSize = 10.sp)
        }
    }
}

@Composable
fun PerformanceLineChart(matches: List<Match>) {
    val dataPoints = matches.map { if (it.status == MatchStatus.WON) 1f else 0f }
    if (dataPoints.size < 2) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val spacing = width / (dataPoints.size - 1)
        
        val path = Path()
        dataPoints.forEachIndexed { index, value ->
            val x = index * spacing
            val y = height - (value * height * 0.8f) - (height * 0.1f)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(path = path, color = Color(0xFF00E676).copy(alpha = 0.5f), style = Stroke(width = 2.dp.toPx()))

        dataPoints.forEachIndexed { index, value ->
            val x = index * spacing
            val y = height - (value * height * 0.8f) - (height * 0.1f)
            drawCircle(
                color = if (value > 0.5f) Color(0xFF00E676) else Color(0xFFFF5252),
                radius = 4.dp.toPx(), center = Offset(x, y)
            )
        }
    }
}

@Composable
fun HistorySummaryCard(wins: Int, losses: Int, total: Int, roi: Double) {
    val winRate = (wins * 100) / total
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "WIN RATE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(text = "%$winRate", color = Color(0xFF00E676), fontSize = 24.sp, fontWeight = FontWeight.Black)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "ESTIMATED ROI", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${if (roi >= 0) "+" else ""}${String.format(Locale.US, "%.1f", roi)}%",
                        color = if (roi >= 0) Color(0xFF00E676) else Color(0xFFFF5252),
                        fontSize = 24.sp, fontWeight = FontWeight.Black
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.Gray.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.history_summary_format, wins, losses, winRate),
                color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun WonMatchCard(match: Match) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = match.league.uppercase(), color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Text(text = "${match.home_team} vs ${match.away_team}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = match.home_main_pick, color = Color(0xFF00E676), fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "@${match.main_pick_odds}", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, fontWeight = FontWeight.Black)
                }
            }
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "WON", tint = Color(0xFF00E676), modifier = Modifier.size(24.dp))
        }
    }
}
