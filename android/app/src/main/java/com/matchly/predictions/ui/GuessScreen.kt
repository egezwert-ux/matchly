package com.matchly.predictions.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.MatchStatus

@Composable
fun GuessScreen(
    activeMatches: List<Match>,
    historyMatches: List<Match>,
    userGuesses: Map<String, String>,
    onGuessSubmit: (String, String) -> Unit,
    credits: Int,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingMatchId by remember { mutableStateOf("") }
    var pendingGuess by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "GUESS & WIN",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            
            Surface(
                color = Color(0xFF00FF9F).copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00FF9F).copy(alpha = 0.3f))
            ) {
                Text(
                    "$credits CR",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color(0xFF00FF9F),
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = Color(0xFF00FF9F),
            divider = {},
            indicator = { TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(it[selectedTab]), color = Color(0xFF00FF9F)) }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("ACTIVE", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Black)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("RESULTS", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (selectedTab == 0) {
                items(activeMatches.filter { !it.isFinished }) { match ->
                    GuessCardNew(
                        match = match,
                        selectedGuess = userGuesses[match.id]
                    ) { guess ->
                        pendingMatchId = match.id
                        pendingGuess = guess
                        showConfirmDialog = true
                    }
                }
            } else {
                items(historyMatches) { match ->
                    val userGuess = userGuesses[match.id]
                    if (userGuess != null) {
                        ResultGuessCard(match, userGuess)
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("CONFIRM GUESS", fontWeight = FontWeight.Black) },
            text = { Text("Are you sure about your guess? You cannot change it later.", color = Color.White.copy(alpha = 0.7f)) },
            confirmButton = {
                Button(
                    onClick = {
                        onGuessSubmit(pendingMatchId, pendingGuess)
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF9F))
                ) {
                    Text("YES, SUBMIT", color = Color.Black, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("CANCEL", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1A2232),
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun GuessCardNew(
    match: Match,
    selectedGuess: String?,
    onGuessSelect: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(match.league.uppercase(), color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Black)
                Text(match.time, color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(match.home_team.uppercase(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Text(match.away_team.uppercase(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Home", "Draw", "Away").forEach { label ->
                    val isSelected = selectedGuess == label
                    ModernGuessButton(
                        label = label,
                        isSelected = isSelected,
                        isLocked = selectedGuess != null,
                        color = Color(0xFF00FF9F),
                        modifier = Modifier.weight(1f)
                    ) { if (selectedGuess == null) onGuessSelect(label) }
                }
            }
        }
    }
}

@Composable
fun ResultGuessCard(match: Match, userGuess: String) {
    val h = match.homeScore ?: 0
    val a = match.awayScore ?: 0
    val actual = when {
        h > a -> "Home"
        a > h -> "Away"
        else -> "Draw"
    }
    val isWin = actual == userGuess

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${match.home_team} $h - $a ${match.away_team}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("YOUR GUESS: $userGuess", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Surface(
                color = if (isWin) Color(0xFF00FF9F).copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    if (isWin) "WON +10 CR" else "LOST",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color = if (isWin) Color(0xFF00FF9F) else Color.Red,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun ModernGuessButton(
    label: String,
    isSelected: Boolean,
    isLocked: Boolean,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val alpha by animateFloatAsState(if (isSelected) 1f else 0.6f, label = "alpha")
    
    Surface(
        onClick = onClick,
        enabled = !isLocked,
        modifier = modifier.height(48.dp),
        color = if (isSelected) color else Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label.uppercase(),
                color = (if (isSelected) Color.Black else Color.White).copy(alpha = alpha),
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }
    }
}
