package com.matchly.predictions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.matchly.predictions.data.model.LeaderboardEntry
import com.matchly.predictions.data.model.LeaderboardType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    currentType: LeaderboardType,
    onTypeChange: (LeaderboardType) -> Unit,
    onBack: () -> Unit,
) {
    val accentColor = Color(0xFF00E676)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(stringResource(com.matchly.predictions.R.string.leaderboard_title).uppercase(), fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text("TOP PREDICTORS WORLDWIDE", color = accentColor, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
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
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Modern Tab Row
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                color = Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    LeaderboardType.entries.forEach { type ->
                        val isSelected = currentType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) accentColor else Color.Transparent)
                                .clickable { onTypeChange(type) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                type.name.replace("_", " "),
                                color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.4f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Podium Section
                if (entries.isNotEmpty()) {
                    item {
                        PodiumSectionNew(entries.take(3))
                    }
                }
                
                item {
                    Text(
                        "GLOBAL RANKING",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                itemsIndexed(entries.drop(3)) { index, entry ->
                    LeaderboardRowNew(entry, index + 4)
                }
            }
        }
    }
}

@Composable
fun PodiumSectionNew(top3: List<LeaderboardEntry>) {
    Row(
        modifier = Modifier.fillMaxWidth().height(260.dp).padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // Silver (2nd)
        if (top3.size >= 2) {
            PodiumCard(top3[1], 2, 160.dp, Color(0xFFC0C0C0), Modifier.weight(1f))
        }
        
        // Gold (1st)
        if (top3.isNotEmpty()) {
            PodiumCard(top3[0], 1, 200.dp, Color(0xFFFFD700), Modifier.weight(1.2f))
        }
        
        // Bronze (3rd)
        if (top3.size >= 3) {
            PodiumCard(top3[2], 3, 140.dp, Color(0xFFCD7F32), Modifier.weight(1f))
        }
    }
}

@Composable
fun PodiumCard(entry: LeaderboardEntry, rank: Int, height: androidx.compose.ui.unit.Dp, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.5f)))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    entry.username.take(1).uppercase(),
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp
                )
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).size(24.dp),
                color = Color(0xFF0B1220),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(2.dp, color)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(rank.toString(), color = color, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        Text(entry.username, color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
        Text("${entry.accuracy}%", color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Surface(
            modifier = Modifier.fillMaxWidth().height(height),
            color = Color.White.copy(alpha = 0.05f),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Icon(
                    imageVector = if (rank == 1) Icons.Default.EmojiEvents else Icons.Default.MilitaryTech,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    when(rank) {
                        1 -> "LEGEND"
                        2 -> "PRO"
                        else -> "ELITE"
                    },
                    color = color.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun LeaderboardRowNew(entry: LeaderboardEntry, rank: Int) {
    val accentColor = Color(0xFF00E676)
    Surface(
        color = if (entry.isCurrentUser) accentColor.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(20.dp),
        border = if (entry.isCurrentUser) androidx.compose.foundation.BorderStroke(1.dp, accentColor) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(
                    "#$rank",
                    color = if (entry.isCurrentUser) accentColor else Color.White.copy(alpha = 0.3f),
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    modifier = Modifier.width(44.dp)
                )
                
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        entry.username.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        entry.username,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val league = when {
                            rank <= 10 -> "Diamond League"
                            rank <= 25 -> "Platinum League"
                            else -> "Gold League"
                        }
                        val leagueColor = when {
                            rank <= 10 -> Color(0xFFB9F2FF)
                            rank <= 25 -> Color(0xFFE5E4E2)
                            else -> Color(0xFFFFD700)
                        }
                        Icon(Icons.Default.Star, null, tint = leagueColor, modifier = Modifier.size(10.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            league,
                            color = leagueColor.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${entry.accuracy}%",
                    color = accentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFFF5252), modifier = Modifier.size(12.dp))
                    Text(
                        "WIN RATE",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
