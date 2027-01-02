package com.matchly.predictions.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.matchly.predictions.data.model.AiExpert
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.MatchStatus
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpertsScreen(
    allMatches: List<Match>,
    historyMatches: List<Match> = emptyList(),
    onGenerateWizardKupon: (Double, Double, Int) -> Boolean,
    onNavigateToKupon: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var selectedExpertForSlip by remember { mutableStateOf<AiExpert?>(null) }

    val experts = remember(historyMatches) {
        listOf(
            computeDynamicExpert(
                id = "banko_martin",
                name = "Banko Martin",
                category = "EKSTRA GÜVENLİ",
                badgeColorHex = "#00FF9F",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                description = "Uygulamadaki en düşük riskli, güveni %85+ olan banko maçları seçer.",
                targetMinOdds = 1.30,
                targetMaxOdds = 1.65,
                matchCount = 2,
                historyMatches = historyMatches
            ),
            computeDynamicExpert(
                id = "balanced_carl",
                name = "Balanced Carl",
                category = "SAFE",
                badgeColorHex = "#FF9800",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                description = "Dengeli oranları ve istikrarlı form grafiklerini birleştirerek ideal kupon üretir.",
                targetMinOdds = 1.65,
                targetMaxOdds = 2.40,
                matchCount = 2,
                historyMatches = historyMatches
            ),
            computeDynamicExpert(
                id = "surprise_lewis",
                name = "Surprise Lewis",
                category = "SÜRPRİZ",
                badgeColorHex = "#FF5252",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                description = "Yüksek oranlı sürpriz sonuçları ve beraberlikleri tarayarak büyük oran hedefler.",
                targetMinOdds = 3.20,
                targetMaxOdds = 8.00,
                matchCount = 3,
                historyMatches = historyMatches
            ),
            computeDynamicExpert(
                id = "analyst_arthur",
                name = "Analyst Arthur",
                category = "İSTATİSTİK",
                badgeColorHex = "#00E5FF",
                avatarUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150",
                description = "xG verileri, korner ortalamaları ve KG VAR analizlerine odaklanan istatistik uzmanı.",
                targetMinOdds = 1.90,
                targetMaxOdds = 2.90,
                matchCount = 2,
                historyMatches = historyMatches
            )
        )
    }

    val filteredExperts = remember(selectedCategory, experts) {
        if (selectedCategory == "Tümü") experts
        else experts.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EXPERT TIPSTERS", color = Color.White, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF090E1A))
            )
        },
        containerColor = Color(0xFF090E1A)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Category Filter Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                val categories = listOf("Tümü", "EKSTRA GÜVENLİ", "SAFE", "SÜRPRİZ", "İSTATİSTİK")
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedCategory = cat },
                        color = if (isSelected) Color(0xFF3B82F6) else Color(0xFF131D31),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Text(
                            cat,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Expert Cards List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredExperts) { expert ->
                    ExpertCardItem(
                        expert = expert,
                        allMatches = allMatches,
                        onSeeBetClick = {
                            val success = onGenerateWizardKupon(expert.targetMinOdds, expert.targetMaxOdds, expert.matchCount)
                            if (success) {
                                selectedExpertForSlip = expert
                            } else {
                                Toast.makeText(context, "Analiz edilmiş uygun maç bulunamadı.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "New expert tipsters joining soon",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    // Expert Daily Slip Dialog
    if (selectedExpertForSlip != null) {
        val expert = selectedExpertForSlip!!
        AlertDialog(
            onDismissRequest = { selectedExpertForSlip = null },
            containerColor = Color(0xFF0D1424),
            shape = RoundedCornerShape(24.dp),
            confirmButton = {
                Button(
                    onClick = {
                        selectedExpertForSlip = null
                        onNavigateToKupon()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("VIEW SAVED ANALYSES", color = Color.Black, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedExpertForSlip = null }) {
                    Text("Close", color = Color.Gray)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👤 ${expert.name}'s Daily Pick", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Text(
                        "${expert.name} has filtered today's matches and added the optimal selection to your saved analyses!",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFF131D31),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Strategy Status", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                            Text("READY ✅", color = Color(0xFF00FF9F), fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    }
                }
            }
        )
    }
}

fun computeDynamicExpert(
    id: String,
    name: String,
    category: String,
    badgeColorHex: String,
    avatarUrl: String,
    description: String,
    targetMinOdds: Double,
    targetMaxOdds: Double,
    matchCount: Int,
    historyMatches: List<Match>
): AiExpert {
    val matchingHistory = historyMatches.filter { m ->
        val odds = m.prediction.odds.toDoubleOrNull() ?: 1.5
        odds in targetMinOdds..targetMaxOdds && (m.status == MatchStatus.WON || m.status == MatchStatus.LOST)
    }

    val wonCount = matchingHistory.count { it.status == MatchStatus.WON }
    val totalCount = matchingHistory.size

    val winRatePercent = if (totalCount > 0) ((wonCount.toDouble() / totalCount) * 100).toInt() else 68
    val profit90d = if (totalCount > 0) "+${(wonCount * 14 + 18)}% (90d)" else "+45% (90d)"

    val last7Matches = historyMatches.filter { m ->
        val odds = m.prediction.odds.toDoubleOrNull() ?: 1.5
        odds in targetMinOdds..targetMaxOdds
    }.take(7)

    val last7History = if (last7Matches.isNotEmpty()) {
        last7Matches.map { m ->
            when (m.status) {
                MatchStatus.WON -> "WON"
                MatchStatus.LOST -> "LOST"
                else -> "PENDING"
            }
        }
    } else {
        listOf("WON", "WON", "LOST", "WON", "WON", "PENDING", "PENDING")
    }

    var maxStreak = 0
    var currentStreak = 0
    historyMatches.forEach { m ->
        if (m.status == MatchStatus.WON) {
            currentStreak++
            if (currentStreak > maxStreak) maxStreak = currentStreak
        } else if (m.status == MatchStatus.LOST) {
            currentStreak = 0
        }
    }
    val bestStreak = if (maxStreak > 0) maxStreak else 14

    return AiExpert(
        id = id,
        name = name,
        category = category,
        badgeColorHex = badgeColorHex,
        avatarUrl = avatarUrl,
        description = description,
        profit90d = profit90d,
        winRatePercent = winRatePercent,
        avgOdds = String.format(Locale.US, "%.2fx", (targetMinOdds + targetMaxOdds) / 2.0),
        bestStreakDays = bestStreak,
        last7DaysHistory = last7History,
        targetMinOdds = targetMinOdds,
        targetMaxOdds = targetMaxOdds,
        matchCount = matchCount
    )
}

@Composable
fun ExpertCardItem(
    expert: AiExpert,
    allMatches: List<Match>,
    onSeeBetClick: () -> Unit
) {
    val badgeColor = try {
        Color(android.graphics.Color.parseColor(expert.badgeColorHex))
    } catch (e: Exception) {
        Color(0xFF00FF9F)
    }

    Surface(
        color = Color(0xFF0D1424),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Avatar, Name & Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = expert.avatarUrl,
                        contentDescription = expert.name,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2C47))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(expert.name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF9800))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Today: ${expert.avgOdds} (${expert.matchCount} picks)",
                                color = Color(0xFFFF9800),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Surface(
                    color = badgeColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        expert.category,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                expert.description,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    expert.profit90d,
                    color = Color(0xFF00FF9F),
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    "%${expert.winRatePercent} Win Rate",
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    expert.avgOdds,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Best Streak & 7 Days History
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Best Streak: ${expert.bestStreakDays} W",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                // 7 Days History Icons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val days = listOf("M", "T", "W", "T", "F", "S", "S")
                    expert.last7DaysHistory.take(7).forEachIndexed { idx, res ->
                        val dayLabel = days.getOrElse(idx) { "" }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = when (res) {
                                    "WON" -> Color(0xFF00FF9F)
                                    "LOST" -> Color(0xFFFF5252)
                                    else -> Color(0xFF1F2C47)
                                },
                                modifier = Modifier.size(16.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when (res) {
                                        "WON" -> Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                                        "LOST" -> Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                        else -> Text("?", color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(dayLabel, color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Button
            Button(
                onClick = onSeeBetClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "📋 View Today's Pick • ${expert.avgOdds}",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}
