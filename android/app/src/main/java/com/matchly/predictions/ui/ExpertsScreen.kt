package com.matchly.predictions.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matchly.predictions.data.model.AiExpert
import com.matchly.predictions.data.model.KuponItem
import com.matchly.predictions.data.model.Match
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpertsScreen(
    allMatches: List<Match>,
    onGenerateWizardKupon: (Double, Double, Int) -> Boolean,
    onNavigateToKupon: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var selectedExpertForSlip by remember { mutableStateOf<AiExpert?>(null) }
    var generatedSlipMatches by remember { mutableStateOf<List<Match>>(emptyList()) }

    val experts = remember {
        listOf(
            AiExpert(
                id = "banko_berat",
                name = "Banko Berat",
                category = "EKSTRA GÜVENLİ",
                badgeColorHex = "#00FF9F",
                description = "Uygulamadaki en düşük riskli, güveni yüksek maçlardan banko seçim yapar.",
                profit90d = "+24% (90d)",
                winRatePercent = 60,
                avgOdds = "1.4x",
                bestStreakDays = 17,
                last7DaysHistory = listOf("WON", "LOST", "LOST", "LOST", "WON", "PENDING", "PENDING"),
                targetMinOdds = 1.35,
                targetMaxOdds = 1.70,
                matchCount = 2
            ),
            AiExpert(
                id = "dengeli_derya",
                name = "Dengeli Derya",
                category = "SAFE",
                badgeColorHex = "#FF9800",
                description = "Uygulamadaki maçlardan dengeli oranları seçer, sürdürülebilir kupon kurar.",
                profit90d = "+54% (30d)",
                winRatePercent = 58,
                avgOdds = "1.8x",
                bestStreakDays = 17,
                last7DaysHistory = listOf("WON", "LOST", "WON", "LOST", "WON", "PENDING", "PENDING"),
                targetMinOdds = 1.70,
                targetMaxOdds = 2.40,
                matchCount = 2
            ),
            AiExpert(
                id = "surpriz_selim",
                name = "Sürpriz Selim",
                category = "SÜRPRİZ",
                badgeColorHex = "#FF5252",
                description = "Uygulamadaki yüksek oranlı sürpriz maçları tarar, büyük ikramiye hedefler.",
                profit90d = "+120% (30d)",
                winRatePercent = 42,
                avgOdds = "3.8x",
                bestStreakDays = 8,
                last7DaysHistory = listOf("WON", "LOST", "LOST", "WON", "LOST", "PENDING", "PENDING"),
                targetMinOdds = 3.50,
                targetMaxOdds = 7.50,
                matchCount = 3
            ),
            AiExpert(
                id = "analist_ada",
                name = "Analist Ada",
                category = "İSTATİSTİK",
                badgeColorHex = "#00E5FF",
                description = "Uygulamadaki istatistik ve oran verilerine göre 2.5 Üst/KG gibi seçimler yapar.",
                profit90d = "+82% (60d)",
                winRatePercent = 65,
                avgOdds = "2.1x",
                bestStreakDays = 12,
                last7DaysHistory = listOf("WON", "WON", "LOST", "WON", "WON", "PENDING", "PENDING"),
                targetMinOdds = 2.00,
                targetMaxOdds = 3.00,
                matchCount = 2
            )
        )
    }

    val filteredExperts = remember(selectedCategory) {
        if (selectedCategory == "Tümü") experts
        else experts.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UZMANLAR", color = Color.White, fontWeight = FontWeight.Black) },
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
                    // Footer: Yakında yeni uzmanlar katılıyor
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
                            "Yakında yeni uzmanlar katılıyor",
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
                    Text("KUPONUMU GÖR & OYNA", color = Color.Black, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedExpertForSlip = null }) {
                    Text("Kapat", color = Color.Gray)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👤 ${expert.name} Tahmini", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Text(
                        "${expert.name} bugün için en güvendiği kombinasyonu kuponunuza aktardı!",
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
                            Text("Kupon Durumu", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                            Text("HAZIR ✅", color = Color(0xFF00FF9F), fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    }
                }
            }
        )
    }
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
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1F2C47),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(expert.name.take(1), color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                    }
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
                                "Bugün: ${expert.avgOdds} (${expert.matchCount} tahmin)",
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

            // Stats Row: +24% (90d) | %60 K | 1.4x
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
                    "%${expert.winRatePercent} Başarı",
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
                    "En iyi seri: ${expert.bestStreakDays} G",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                // 7 Days History Icons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val days = listOf("Cm", "Pa", "Pz", "Sa", "Ça", "Pe", "Cu")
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
                    "📋 Bugünün bahsini gör • ${expert.avgOdds}",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}
