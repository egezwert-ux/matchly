package com.matchly.predictions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.SportType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallOfFameScreen(
    winningPicks: List<Match>,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("WALL OF FAME", fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text("BIGGEST WINS OF THE WEEK", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                },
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
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                WofHeader()
            }

            if (winningPicks.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                        Text("Searching for legends...", color = Color.White.copy(alpha = 0.3f), fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                items(winningPicks.sortedByDescending { it.prediction.odds.toDoubleOrNull() ?: 0.0 }) { match ->
                    WofMatchCard(match)
                }
            }
        }
    }
}

@Composable
fun WofHeader() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(Color(0xFF2C1E12), Color(0xFF1A120B))))
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp).background(Color(0xFFFFD700).copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFFFD700), modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text("HALL OF LEGENDS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Text("High odds winners this week", color = Color(0xFFFFD700).copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun WofMatchCard(match: Match) {
    Surface(
        color = Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(match.league, color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
                Surface(color = Color(0xFF00E676).copy(alpha = 0.15f), shape = CircleShape) {
                    Text("WON", color = Color(0xFF00E676), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(match.home_team, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Text(match.away_team, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("@${match.prediction.odds}", color = Color(0xFFFFD700), fontWeight = FontWeight.Black, fontSize = 24.sp)
                    Text(match.prediction.mainPick, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF00E676), CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Final Score: ${match.homeScore}-${match.awayScore}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFFFD700).copy(alpha = 0.3f), modifier = Modifier.size(20.dp))
            }
        }
    }
}
