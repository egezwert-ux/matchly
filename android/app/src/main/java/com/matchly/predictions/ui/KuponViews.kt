package com.matchly.predictions.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.matchly.predictions.R
import com.matchly.predictions.data.model.KuponItem
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.SportType
import com.valentinilk.shimmer.shimmer

/**
 * 3D Sensör Derinlik Efektli, Çoklu Seçenekli İddaa / Bahis Kartı (Pro Match Card)
 */
@Composable
fun MatchCardBettingPro(
    match: Match,
    isUnlocked: Boolean,
    isVip: Boolean,
    onClick: () -> Unit
) {
    val sportColor = if (match.sport == SportType.FOOTBALL) Color(0xFF00FF9F) else Color(0xFFFF9800)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() },
        color = Color(0xFF0D1424),
        border = androidx.compose.foundation.BorderStroke(
            width = if (match.is_match_of_the_day) 2.dp else 1.5.dp,
            brush = if (match.is_match_of_the_day) {
                Brush.horizontalGradient(listOf(sportColor, Color(0xFFFFD700), sportColor))
            } else {
                Brush.linearGradient(
                    listOf(
                        sportColor.copy(alpha = 0.5f),
                        Color(0xFF3B82F6).copy(alpha = 0.3f),
                        Color.White.copy(alpha = 0.05f)
                    )
                )
            }
        ),
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF131D31), Color(0xFF090E1A))
                    )
                )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Header: Lig, Saat & Rozet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (match.is_match_of_the_day) {
                            Surface(
                                color = sportColor,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "👑 TOP PICK",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    color = Color.Black,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = match.league.uppercase(),
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (match.sport == SportType.FOOTBALL) Icons.Default.SportsFootball else Icons.Default.SportsBasketball,
                                contentDescription = null,
                                tint = sportColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(match.time, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Takımlar (Matchup Row) + form seridi (W/D/L)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TeamAvatar(name = match.home_team, color = sportColor, logoUrl = match.homeLogo)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(match.home_team, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp, maxLines = 1)
                            FormBadges(form = match.homeForm)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TeamAvatar(name = match.away_team, color = Color(0xFF3B82F6), logoUrl = match.awayLogo)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(match.away_team, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp, maxLines = 1)
                            FormBadges(form = match.awayForm)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // İddia Seçenekleri (Multi-Market Odds Grid)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MarketChipPro(
                        label = "MAÇ SONUCU",
                        value = match.prediction.mainPick,
                        odds = match.prediction.odds,
                        isUnlocked = isUnlocked || isVip,
                        sportColor = sportColor,
                        modifier = Modifier.weight(1.2f)
                    )

                    if (match.prediction.overUnder.isNotBlank() && match.prediction.overUnder != "N/A") {
                        MarketChipPro(
                            label = "2.5 ALT/ÜST",
                            value = match.prediction.overUnder,
                            odds = "1.85",
                            isUnlocked = isUnlocked || isVip,
                            sportColor = Color(0xFFFFD700),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (match.prediction.btts.isNotBlank() && match.prediction.btts != "N/A") {
                        MarketChipPro(
                            label = "KG VAR/YOK",
                            value = match.prediction.btts,
                            odds = "1.75",
                            isUnlocked = isUnlocked || isVip,
                            sportColor = Color(0xFF00E5FF),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Alt Bar: AI Güven ve Durum Rozeti
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("AI Güven: ", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Text("%${match.confidence_percent}", color = sportColor, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }

                    if (isVip) {
                        Surface(color = Color(0xFFFFD700).copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("VIP PASS", color = Color(0xFFFFD700), fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    } else if (!isUnlocked) {
                        Surface(
                            color = sportColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, sportColor.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = sportColor, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("KİLİTLİ", color = sportColor, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    } else {
                        Surface(color = Color(0xFF00FF9F).copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text("AÇIK 🔓", color = Color(0xFF00FF9F), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
/** Son maclar formu: W (yesil) / D (gri) / L (kirmizi). Ornek: "LLDLDW" */
@Composable
fun FormBadges(form: String, modifier: Modifier = Modifier) {
    val letters = form.uppercase().filter { it in "WDL" }.take(6)
    if (letters.isEmpty()) return
    Row(modifier = modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        letters.forEach { ch ->
            val color = when (ch) {
                'W' -> Color(0xFF00E676)
                'L' -> Color(0xFFFF5252)
                else -> Color(0xFF9E9E9E)
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(color.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(ch.toString(), color = color, fontSize = 9.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun TeamAvatar(name: String, color: Color, logoUrl: String = "") {
    val initial = name.firstOrNull()?.uppercase() ?: "T"
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(color.copy(alpha = 0.2f), CircleShape)
            .border(1.dp, color.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (logoUrl.isNotBlank()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = name,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(initial, color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
        }
    }
}

@Composable
fun MarketChipPro(
    label: String,
    value: String,
    odds: String,
    isUnlocked: Boolean,
    sportColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = if (isUnlocked) sportColor.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isUnlocked) sportColor.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = Color.Gray, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Box(contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.then(if (!isUnlocked) Modifier.blur(10.dp) else Modifier),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(value.ifBlank { "Home Win" }.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp, maxLines = 1)
                    Text("@$odds", color = sportColor, fontWeight = FontWeight.Black, fontSize = 10.sp)
                }
                if (!isUnlocked) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = sportColor, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun MatchCardTeaser(
    match: Match,
    isUnlocked: Boolean,
    isVip: Boolean,
    timerText: String?,
    onUnlockWithAd: () -> Unit,
    onVipClick: () -> Unit,
    onClick: () -> Unit
) {
    MatchCardBettingPro(
        match = match,
        isUnlocked = isUnlocked,
        isVip = isVip,
        onClick = onClick
    )
}

@Composable
fun KuponItemRowPro(item: KuponItem, isLocked: Boolean, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.match.league.uppercase(),
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${item.match.home_team} vs ${item.match.away_team}",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isLocked) "XXXXXX" else "${stringResource(R.string.prediction)}: ${item.prediction}",
                        color = Color(0xFF00E676),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.then(if (isLocked) Modifier.blur(8.dp) else Modifier)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLocked) "@?.??" else "@${item.odds}",
                        color = Color(0xFFFFC107),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.then(if (isLocked) Modifier.blur(6.dp) else Modifier)
                    )
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = Color.Red,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MatchCardShimmer() {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        repeat(5) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(vertical = 6.dp)
                    .shimmer(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.Gray.copy(alpha = 0.2f))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(12.dp)
                                .background(Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .width(180.dp)
                                .height(16.dp)
                                .background(Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyKuponView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color(0xFF1B2228), modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.no_history_found), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(stringResource(R.string.no_stats), color = Color.Gray, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}
