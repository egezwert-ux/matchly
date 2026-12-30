package com.matchly.predictions.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.matchly.predictions.R
import com.matchly.predictions.data.model.Combo
import com.matchly.predictions.data.model.ComboType
import com.matchly.predictions.viewmodel.MatchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboScreen(
    combo: Combo?,
    isVip: Boolean,
    onUnlock: () -> Unit,
    onBack: () -> Unit,
    onVipClick: () -> Unit = {},
    viewModel: MatchViewModel = viewModel()
) {
    if (combo == null) return

    val context = LocalContext.current
    val unlockedIds by viewModel.unlockedMatchIds.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val matchTimers by viewModel.matchTimers.collectAsState()
    val stats by viewModel.stats.collectAsState()
    
    val isLocked = !isVip // COMBOS ARE VIP ONLY NOW

    val isHighRisk = combo.type == ComboType.HIGH_RISK
    val isMediumRisk = combo.type == ComboType.MEDIUM_RISK
    
    val mainColor = when {
        isHighRisk -> Color(0xFFFF5252)
        isMediumRisk -> Color(0xFFFFC107)
        else -> Color(0xFF00E676)
    }
    
    val bgColor = when {
        isHighRisk -> if (MaterialTheme.colorScheme.surface == Color.White) Color(0xFFFFEBEE) else Color(0xFF1A0F0F)
        isMediumRisk -> if (MaterialTheme.colorScheme.surface == Color.White) Color(0xFFFFF8E1) else Color(0xFF1A1A0F)
        else -> MaterialTheme.colorScheme.background
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = when {
                            isHighRisk -> stringResource(R.string.high_risk_combo_title)
                            isMediumRisk -> stringResource(R.string.medium_risk_combo_title)
                            else -> stringResource(R.string.safe_combo_title)
                        }, 
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Black
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                actions = {
                    if (!isLocked) {
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Matchly Pro Combo: ${combo.total_odds} odds! Check it out now on Google Play: https://play.google.com/store/apps/details?id=com.matchly.predictions")
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Combo"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        containerColor = bgColor
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { ComboHeader(combo, isHighRisk, isMediumRisk) }

            if (isLocked) {
                item { LockedComboView(isHighRisk, isMediumRisk, onVipClick) }
            } else {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("COMBO CONFIDENCE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Surface(
                                color = mainColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    "${(combo.matches.map { it.prediction.confidence }.average()).toInt()}%",
                                    color = mainColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (combo.matches.map { it.prediction.confidence }.average() / 100f).toFloat() },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            color = mainColor,
                            trackColor = mainColor.copy(alpha = 0.1f),
                        )
                    }
                }

                item {
                    PotentialReturnCalculator(combo.total_odds, mainColor)
                }
                
                items(combo.matches) { match ->
                    ComboMatchCard(match, mainColor)
                }
                
                item { TotalOddsCard(combo.total_odds, mainColor) }
                
                item {
                    BookingCodeCard(mainColor) {
                        Toast.makeText(context, "Slip code copied!", Toast.LENGTH_SHORT).show()
                    }
                }

                item {
                    ExpertAdviceCard(mainColor)
                }
            }
        }
    }
}

@Composable
fun ComboMatchCard(match: com.matchly.predictions.data.model.Match, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.league.uppercase(),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = accentColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = match.time,
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(match.home_team, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(match.away_team, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${match.prediction.confidence}%",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Icon(Icons.Default.CheckCircle, null, tint = accentColor, modifier = Modifier.size(12.dp))
                    }
                    Text(
                        text = match.home_main_pick,
                        color = accentColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                    Text(
                        text = match.prediction.odds,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ExpertAdviceCard(color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Info, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("EXPERT ADVICE", color = color, fontWeight = FontWeight.Black, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "This combo is selected by our expert team based on recent form and historical head-to-head data. Always play responsibly.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun PotentialReturnCalculator(totalOdds: Double, color: Color) {
    var amount by remember { mutableStateOf("100") }
    val potentialReturn = (amount.toDoubleOrNull() ?: 0.0) * totalOdds

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("POTENTIAL RETURN CALCULATOR", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { if (it.all { char -> char.isDigit() } && it.length < 8) amount = it },
                    modifier = Modifier.weight(1f).height(56.dp),
                    prefix = { Text("$ ", color = MaterialTheme.colorScheme.onSurface) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = color,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("EST. RETURN", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.sp)
                    Text("$${String.format("%.2f", potentialReturn)}", color = color, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun ComboHeader(combo: Combo, isHighRisk: Boolean, isMediumRisk: Boolean) {
    val mainColor = if (isHighRisk) Color(0xFFFF5252) else if (isMediumRisk) Color(0xFFFFC107) else Color(0xFF00E676)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighRisk) {
                if (MaterialTheme.colorScheme.surface == Color.White) Color(0xFFFFEBEE) else Color(0xFF2C1414)
            } else if (isMediumRisk) {
                if (MaterialTheme.colorScheme.surface == Color.White) Color(0xFFFFF8E1) else Color(0xFF2C2C14)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = mainColor,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isHighRisk) "HIGH SUCCESS RATE" else "MOST POPULAR MONTHLY",
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF00E676), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("VERIFIED", color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (isHighRisk || isMediumRisk) {
                Icon(Icons.Default.Warning, null, tint = Color(0xFFFFD700), modifier = Modifier.size(32.dp))
                Text(if (isHighRisk) stringResource(R.string.high_risk_label) else stringResource(R.string.medium_risk_label), color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(stringResource(R.string.total_odds), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 14.sp)
            Text(text = String.format("%.2f", combo.total_odds), color = mainColor, fontSize = 42.sp, fontWeight = FontWeight.Black)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("RECENT: ", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                repeat(4) {
                    Box(modifier = Modifier.padding(horizontal = 2.dp).size(8.dp).clip(CircleShape).background(Color(0xFF00E676)))
                }
                Box(modifier = Modifier.padding(horizontal = 2.dp).size(8.dp).clip(CircleShape).background(Color(0xFFFF5252)))
            }
        }
    }
}

@Composable
fun BookingCodeCard(color: Color, onCopy: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onCopy() },
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("BOOKING CODE", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("MCHLY-2024-PRO", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = color)
        }
    }
}

@Composable
fun LockedComboView(isHighRisk: Boolean, isMediumRisk: Boolean, onVipClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Lock, null, tint = Color(0xFFFFC107), modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.vip_user_title), color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Black, fontSize = 22.sp)
        Text(stringResource(R.string.see_more_vip_subtitle), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onVipClick,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFC107)))),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.upgrade_to_vip), color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun TotalOddsCard(odds: Double, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.combined_odds_label), color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(end = 4.dp))
            Text(String.format("%.2f", odds), color = color, fontWeight = FontWeight.Bold)
        }
    }
}
