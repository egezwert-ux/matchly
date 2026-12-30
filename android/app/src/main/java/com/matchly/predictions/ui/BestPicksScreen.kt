package com.matchly.predictions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.RiskLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BestPicksScreen(
    picks: List<Match>,
    isVip: Boolean,
    unlockedIds: Set<String>,
    onUnlock: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Best Picks Today", color = Color(0xFF00E676), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F1216))
            )
        },
        containerColor = Color(0xFF0F1216)
    ) { padding ->
        LazyColumn(
            contentPadding = padding,
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Daily curated picks for maximum profit",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
            
            items(picks) { pick ->
                BestPickCard(pick = pick, isVip = isVip, isUnlocked = unlockedIds.contains(pick.id), onUnlock = { onUnlock(pick.id) })
            }
        }
    }
}

@Composable
fun BestPickCard(pick: Match, isVip: Boolean, isUnlocked: Boolean, onUnlock: () -> Unit) {
    val shouldLock = pick.is_locked && !isVip && !isUnlocked
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(pick.league.uppercase(), color = Color.Gray, fontSize = 12.sp)
                RiskLabelBadge(pick.risk_level)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text("${pick.home_team} vs ${pick.away_team}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (shouldLock) {
                Button(
                    onClick = onUnlock,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Watch Ad to Unlock Pick", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("PREDICTION", color = Color.Gray, fontSize = 10.sp)
                        Text(pick.home_main_pick, color = Color(0xFF00E676), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        val confidenceColor = when {
                            pick.confidence_percent >= 80 -> Color(0xFF00E676)
                            pick.confidence_percent >= 70 -> Color(0xFFFFC107)
                            else -> Color(0xFFFF5252)
                        }
                        Text("CONFIDENCE", color = Color.Gray, fontSize = 10.sp)
                        Text("${pick.confidence_percent}%", color = confidenceColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RiskLabelBadge(risk: RiskLevel) {
    val color = when(risk) {
        RiskLevel.LOW -> Color(0xFF00E676)
        RiskLevel.MEDIUM -> Color(0xFFFFC107)
        RiskLevel.HIGH -> Color(0xFFFF5252)
    }
    
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color)
    ) {
        Text(
            text = risk.name,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
