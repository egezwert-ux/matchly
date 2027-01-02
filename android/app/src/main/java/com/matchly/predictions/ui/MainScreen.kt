package com.matchly.predictions.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.matchly.predictions.R
import com.matchly.predictions.data.model.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    matches: List<Match>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    isMatchUnlocked: (String) -> Boolean,
    credits: Int,
    onMatchClick: (Match) -> Unit,
    onProfileClick: () -> Unit,
    onClaimDaily: () -> Unit,
    streakCount: Int = 0,
    matchOfTheDay: Match? = null,
    isVip: Boolean = false,
    selectedDate: LocalDate = LocalDate.now(java.time.ZoneId.of("Europe/Istanbul")),
    onDateSelected: (LocalDate) -> Unit = {},
    onVipClick: () -> Unit = {}
) {
    var selectedSport by remember { mutableStateOf<SportType?>(SportType.FOOTBALL) }
    val pullRefreshState = rememberPullToRefreshState()

    Scaffold(
        topBar = {
            HomeHeaderNew(credits = credits, onProfileClick = onProfileClick)
        },
        containerColor = Color(0xFF070B14),
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                state = pullRefreshState,
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullRefreshState,
                        isRefreshing = isRefreshing,
                        modifier = Modifier.align(Alignment.TopCenter),
                        containerColor = Color(0xFF1A2232),
                        color = Color(0xFF00FF9F)
                    )
                }
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { 
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StreakCardNew(streak = streakCount, modifier = Modifier.weight(1.2f))
                            DailyRewardCard(onClaim = onClaimDaily, modifier = Modifier.weight(1f))
                        }
                    }

                    item {
                        DateSelectorRowBar(selectedDate = selectedDate, onDateSelected = onDateSelected)
                    }
                    
                    item {
                        SportFilterRowNew(selectedSport = selectedSport, onSportSelected = { 
                            selectedSport = if (selectedSport == it) null else it 
                        })
                    }

                    // FEATURED MATCH OF THE DAY
                    val filteredMotd = matchOfTheDay?.takeIf { selectedSport == null || it.sport == selectedSport }
                    if (filteredMotd != null) {
                        item {
                            SectionHeaderNew(title = "👑 GÜNÜN TERCİHİ / TOP PICK")
                            Spacer(modifier = Modifier.height(8.dp))
                            MotdCardPremium(
                                match = filteredMotd,
                                onClick = { onMatchClick(filteredMotd) }
                            )
                        }
                    }

                    item { SectionHeaderNew(title = "🔥 AKTİF TAHMİNLER / LIVE ANALYSIS") }

                    if (!isVip) {
                        item { VipPromoBannerAnimated(onVipClick) }
                    }

                    val filteredMatches = matches.filter { 
                        it.status == MatchStatus.PENDING && 
                        it.id != matchOfTheDay?.id &&
                        (selectedSport == null || it.sport == selectedSport)
                    }
                    
                    if (filteredMatches.isNotEmpty()) {
                        items(filteredMatches) { match ->
                            MatchCardBettingPro(
                                match = match,
                                isUnlocked = isMatchUnlocked(match.id),
                                isVip = isVip,
                                onClick = { onMatchClick(match) }
                            )
                        }
                    } else {
                        item {
                            EmptyStateNew(message = stringResource(R.string.no_matches_sport))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeHeaderNew(credits: Int, onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(Color(0xFF070B14))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "MATCHLY",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
            )
            Text(
                "PREMIUM SPORTS AI",
                color = Color(0xFF00FF9F),
                fontWeight = FontWeight.Black,
                fontSize = 8.sp,
                letterSpacing = 1.sp
            )
        }
        
        Surface(
            color = Color.White.copy(alpha = 0.05f),
            shape = RoundedCornerShape(12.dp),
            onClick = onProfileClick,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("💰", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    credits.toString(),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.size(20.dp).background(Color(0xFF00FF9F), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, null, tint = Color.Black, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun StreakCardNew(streak: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(90.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF1E40AF)))),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🔥", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("STREAK", color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Black, fontSize = 9.sp, letterSpacing = 1.sp)
                    Text("$streak DAYS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
fun DailyRewardCard(onClaim: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClaim,
        modifier = modifier.height(90.dp),
        color = Color(0xFF00FF9F).copy(alpha = 0.1f),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00FF9F).copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎁", fontSize = 22.sp)
            Text("GÜNLÜK HEDİYE", color = Color(0xFF00FF9F), fontWeight = FontWeight.Black, fontSize = 9.sp)
        }
    }
}

@Composable
fun MatchCardCompact(match: Match, isUnlocked: Boolean, onClick: () -> Unit) {
    val sportColor = if (match.sport == SportType.FOOTBALL) Color(0xFF00FF9F) else Color(0xFFFF9800)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isUnlocked) sportColor.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(match.league.uppercase(), color = sportColor.copy(alpha = 0.6f), fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TeamAvatar(name = match.home_team, color = sportColor, logoUrl = match.homeLogo)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(match.home_team.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TeamAvatar(name = match.away_team, color = Color(0xFF3B82F6), logoUrl = match.awayLogo)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(match.away_team.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(match.time, color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        match.prediction.mainPick.uppercase(),
                        color = sportColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        modifier = if (!isUnlocked) Modifier.blur(8.dp) else Modifier
                    )
                    if (!isUnlocked) {
                        Icon(Icons.Default.Lock, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DateSelectorRowBar(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val today = remember { LocalDate.now(java.time.ZoneId.of("Europe/Istanbul")) }
    val dates = remember { (-1..7).map { today.plusDays(it.toLong()) } }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(dates) { date ->
            val isSelected = date == selectedDate
            val dayName = when (date) {
                today -> "Bugün"
                today.plusDays(1) -> "Yarın"
                today.minusDays(1) -> "Dün"
                else -> date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            }
            Surface(
                onClick = { onDateSelected(date) },
                color = if (isSelected) Color(0xFF00FF9F) else Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF00FF9F) else Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(dayName, color = if (isSelected) Color.Black else Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(date.dayOfMonth.toString(), color = if (isSelected) Color.Black else Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun SportFilterRowNew(selectedSport: SportType?, onSportSelected: (SportType?) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SportCardPremium("FOOTBALL", Icons.Default.SportsFootball, Color(0xFF00FF9F), selectedSport == SportType.FOOTBALL || selectedSport == null, Modifier.weight(1f)) {
            onSportSelected(SportType.FOOTBALL)
        }
        SportCardPremium("BASKETBALL", Icons.Default.SportsBasketball, Color(0xFFFF9800), selectedSport == SportType.BASKETBALL, Modifier.weight(1f)) {
            onSportSelected(SportType.BASKETBALL)
        }
    }
}

@Composable
fun SportCardPremium(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        color = if (isSelected) color.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) color else Color.White.copy(alpha = 0.05f))
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isSelected) color else Color.White.copy(alpha = 0.3f), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, color = if (isSelected) Color.White else Color.White.copy(alpha = 0.3f), fontWeight = FontWeight.Black, fontSize = 10.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun MotdCardPremium(match: Match, onClick: () -> Unit) {
    val sportColor = if (match.sport == SportType.FOOTBALL) Color(0xFF00FF9F) else Color(0xFFFF9800)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, spotColor = sportColor),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF111A2E),
        border = androidx.compose.foundation.BorderStroke(2.dp, Brush.linearGradient(listOf(sportColor, Color(0xFFFFD700))))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = sportColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, sportColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("👑 GÜNÜN TERCİHİ", color = sportColor, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(match.league.uppercase(), color = Color.White.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(match.time, color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Teams Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    TeamAvatar(name = match.home_team, color = sportColor, logoUrl = match.homeLogo)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(match.home_team, color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, textAlign = TextAlign.Center, maxLines = 1)
                }

                Surface(color = Color.White.copy(alpha = 0.05f), shape = CircleShape) {
                    Text("VS", color = sportColor, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    TeamAvatar(name = match.away_team, color = Color(0xFF3B82F6), logoUrl = match.awayLogo)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(match.away_team, color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, textAlign = TextAlign.Center, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Prediction & Odds Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ANA TERCİH", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(match.prediction.mainPick.uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }

                Surface(
                    color = Color(0xFFFFD700),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "@${match.prediction.odds}",
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Confidence progress bar
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("AI Güven Seviyesi", color = Color.Gray, fontSize = 10.sp)
                    Text("%${match.confidence_percent}", color = sportColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { match.confidence_percent / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = sportColor,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
            }
        }
    }
}

@Composable
fun SectionHeaderNew(title: String) {
    Text(
        title,
        color = Color.White.copy(alpha = 0.6f),
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
fun EmptyStateNew(message: String) {
    Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
        Text(message, color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun VipPromoBannerAnimated(onVipClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onVipClick() },
        color = Color(0xFF0D1424),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFD700), Color(0xFF00FF9F)))
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(color = Color(0xFFFFD700).copy(alpha = 0.15f), shape = CircleShape) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.padding(8.dp).size(24.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("UNLIMITED VIP PASS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    Text("Unlock 100% of all AI predictions & experts", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
            }
            Surface(color = Color(0xFFFFD700), shape = RoundedCornerShape(12.dp)) {
                Text("UPGRADE", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
