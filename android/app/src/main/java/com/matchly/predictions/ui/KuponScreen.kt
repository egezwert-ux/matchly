package com.matchly.predictions.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matchly.predictions.R
import com.matchly.predictions.data.model.Kupon
import com.matchly.predictions.data.model.KuponItem
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KuponScreen(
    kupon: Kupon,
    isVip: Boolean,
    isMatchUnlocked: (String) -> Boolean,
    onRemoveItem: (KuponItem) -> Unit,
    onClearKupon: () -> Unit,
    onGenerateWizardKupon: (Double, Double, Int) -> Boolean = { _, _, _ -> false },
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showWizardDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KUPONUM & AI SIHIRBAZI", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                actions = {
                    if (kupon.items.isNotEmpty()) {
                        IconButton(onClick = onClearKupon) {
                            Icon(Icons.Default.Delete, contentDescription = "Temizle", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (kupon.items.isEmpty()) {
                AiWizardCard(
                    onGenerate = { minOdds, maxOdds, count ->
                        val success = onGenerateWizardKupon(minOdds, maxOdds, count)
                        if (success) {
                            Toast.makeText(context, "🧙‍♂️ AI Kuponu Başarıyla Oluşturuldu!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Analiz edilmiş uygun maç bulunamadı.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "SEÇİLEN MAÇLAR (${kupon.items.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00FF9F)
                    )
                    TextButton(onClick = { showWizardDialog = true }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Yeniden Oluştur", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(kupon.items) { item ->
                        SlipItemRow(item = item, onRemove = { onRemoveItem(item) })
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Total Odds Card
                Surface(
                    color = Color(0xFF0D1424),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00FF9F).copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Toplam Oran", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
                                Text(
                                    text = "@${String.format(Locale.US, "%.2f", kupon.total_odds)}",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF00FF9F)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Tahmini Kazanma İhtimali", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
                                val winPercentage = ((kupon.total_odds - 1) * 100).toInt()
                                Text(
                                    text = "+$winPercentage%",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFFD700)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                Toast.makeText(context, "Kupon kaydedildi!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF9F)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Kuponu Kaydet / Oyna", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }

    if (showWizardDialog) {
        AlertDialog(
            onDismissRequest = { showWizardDialog = false },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showWizardDialog = false }) {
                    Text("Kapat", color = Color.Gray)
                }
            },
            title = null,
            text = {
                AiWizardCard(
                    onGenerate = { minOdds, maxOdds, count ->
                        val success = onGenerateWizardKupon(minOdds, maxOdds, count)
                        showWizardDialog = false
                        if (success) {
                            Toast.makeText(context, "🧙‍♂️ AI Kuponu Başarıyla Oluşturuldu!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Analiz edilmiş uygun maç bulunamadı.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            },
            containerColor = Color(0xFF0D1424),
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun AiWizardCard(
    onGenerate: (minOdds: Double, maxOdds: Double, count: Int) -> Unit
) {
    var selectedOddsPreset by remember { mutableStateOf(1) } // 0: Banko, 1: İdeal, 2: Sürpriz, 3: Riskli
    var selectedMatchCount by remember { mutableStateOf(2) } // 2, 3, 4

    val oddsPresets = listOf(
        Triple("🎯 2.0x Banko", 1.8, 2.5),
        Triple("⚡ 3.5x İdeal", 3.0, 4.5),
        Triple("🔥 5.0x Sürpriz", 4.5, 7.5),
        Triple("💣 10.0x Riskli", 8.0, 15.0)
    )

    Surface(
        color = Color(0xFF131D31),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(Color(0xFF00FF9F), Color(0xFFFFD700)))),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFF00FF9F), modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("🧙‍♂️ AI KUPON SİHİRBAZI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Yapay zeka bugün analiz edilen tüm maçları filtreler ve hedef oranınıza en uygun yüksek güvenli kuponu otomatik oluşturur.",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.7f),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("HEDEF ORAN SEÇİN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00FF9F))

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                oddsPresets.chunked(2).forEach { rowPresets ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        rowPresets.forEach { preset ->
                            val index = oddsPresets.indexOf(preset)
                            val isSelected = selectedOddsPreset == index
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedOddsPreset = index },
                                color = if (isSelected) Color(0xFF00FF9F) else Color(0xFF1A263D),
                                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                            ) {
                                Text(
                                    preset.first,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("MAÇ SAYISI", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00FF9F))
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(2, 3, 4).forEach { count ->
                    val isSelected = selectedMatchCount == count
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedMatchCount = count },
                        color = if (isSelected) Color(0xFFFFD700) else Color(0xFF1A263D),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Text(
                            "$count Maç",
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val targetPreset = oddsPresets[selectedOddsPreset]
                    onGenerate(targetPreset.second, targetPreset.third, selectedMatchCount)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF9F)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text("✨ OTOMATİK KUPON OLUŞTUR", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun SlipItemRow(item: KuponItem, onRemove: () -> Unit) {
    Surface(
        color = Color(0xFF131D31),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.match.home_team, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Text(item.match.away_team, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(color = Color(0xFF00FF9F).copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                    Text(item.prediction, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelMedium, color = Color(0xFF00FF9F), fontWeight = FontWeight.Bold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("@${item.odds}", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFD700), fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
fun EmptySlipView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Kuponunuz Boş", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text("AI Sihirbazı ile otomatik kupon oluşturun", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
    }
}
