package com.matchly.predictions.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.matchly.predictions.data.model.AccessType
import com.matchly.predictions.data.model.Comment
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.MatchStatus
import com.matchly.predictions.data.model.SportType
import com.matchly.predictions.data.CreditManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    match: Match,
    isVip: Boolean,
    comments: List<Comment>,
    isLoggedIn: Boolean,
    onPostComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    isAdmin: Boolean,
    credits: Int,
    onGoToStore: () -> Unit,
    dailyFreeUsed: Boolean,
    onUseDailyFree: () -> Unit,
    isSectionUnlocked: (String) -> Boolean,
    onUnlockSection: (String, Int) -> Unit,
    onAddToKupon: (String, String) -> Unit,
    reactions: Map<String, Int> = emptyMap(),
    onAddReaction: (String) -> Unit,
    onBack: () -> Unit
) {
    val sportColor = if (match.sport == SportType.FOOTBALL) Color(0xFF00FF9F) else Color(0xFFFF9800)
    val isMatchFinished = match.status == MatchStatus.WON || match.status == MatchStatus.LOST
    val isMotd = match.is_match_of_the_day

    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingCost by remember { mutableIntStateOf(0) }
    var pendingSection by remember { mutableStateOf("") }
    var showInsufficientDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        match.league.uppercase(), 
                        style = MaterialTheme.typography.labelLarge, 
                        fontWeight = FontWeight.Black,
                        color = Color.White.copy(alpha = 0.9f),
                        letterSpacing = 1.5.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { onAddToKupon(match.prediction.mainPick, match.prediction.odds) }) {
                        Icon(Icons.Default.ConfirmationNumber, null, tint = sportColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color(0xFF070B14)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            PremiumMatchHeader(match, sportColor)

            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // MOTD Indicator
                if (isMotd) {
                    Surface(
                        color = sportColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, sportColor.copy(alpha = 0.3f))
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, null, tint = sportColor)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("GÜNÜN MAÇI: TÜM TAHMİNLER ÜCRETSİZ!", color = sportColor, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }

                // Main Pick Block
                PredictionBlockPremium(
                    title = if(match.sport == SportType.FOOTBALL) "GÜNÜN TAHMİNİ / MAIN PICK" else "NBA EXPERT PICK",
                    value = match.prediction.mainPick,
                    odds = match.prediction.odds,
                    cost = CreditManager.getCost(match.sport, "MAIN_PICK"),
                    accessType = match.access_type,
                    isUnlocked = isSectionUnlocked("MAIN_PICK") || isVip || isMatchFinished || isMotd,
                    sportColor = sportColor,
                    isMain = true,
                    dailyFreeUsed = dailyFreeUsed
                ) {
                    if (!dailyFreeUsed && !isVip && !isMatchFinished && !isMotd && !isSectionUnlocked("MAIN_PICK")) {
                        onUseDailyFree()
                    } else {
                        pendingSection = "MAIN_PICK"
                        pendingCost = CreditManager.getCost(match.sport, "MAIN_PICK")
                        showConfirmDialog = true
                    }
                }

                // Correct Score Section (FOOTBALL ONLY)
                if (match.sport == SportType.FOOTBALL && (match.predictedScore != null || !match.correctScoreOptions.isNullOrEmpty())) {
                    CorrectScoreSection(match, isVip, isMotd, isMatchFinished, isSectionUnlocked, onUnlockSection, sportColor)
                }

                // AI Insight
                AnalysisBlockPremium(
                    analysis = match.analysis,
                    isUnlocked = isSectionUnlocked("ANALYSIS") || isVip || isMatchFinished || isMotd,
                    cost = CreditManager.getCost(match.sport, "FULL_ANALYSIS"),
                    accessType = match.access_type,
                    sportColor = sportColor,
                    dailyFreeUsed = dailyFreeUsed
                ) {
                    if (!dailyFreeUsed && !isVip && !isMatchFinished && !isMotd && !isSectionUnlocked("ANALYSIS")) {
                        onUseDailyFree()
                    } else {
                        pendingSection = "ANALYSIS"
                        pendingCost = CreditManager.getCost(match.sport, "FULL_ANALYSIS")
                        showConfirmDialog = true
                    }
                }

                // EXTRA PICKS (Dynamic based on sport)
                ExtraPicksSection(match, isVip, isMotd, isMatchFinished, isSectionUnlocked, onUnlockSection, sportColor)

                // SOCIAL
                ReactionSectionNew(reactions, onAddReaction)
                SocialSectionNew(comments, isLoggedIn, onPostComment, onDeleteComment, isAdmin)
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (showConfirmDialog) {
        PremiumUnlockDialog(
            cost = pendingCost,
            onDismiss = { showConfirmDialog = false },
            onConfirm = {
                if (credits >= pendingCost || isVip) {
                    onUnlockSection(pendingSection, pendingCost)
                    showConfirmDialog = false
                } else {
                    showConfirmDialog = false
                    showInsufficientDialog = true
                }
            }
        )
    }

    if (showInsufficientDialog) {
        InsufficientCreditsDialog(
            onDismiss = { showInsufficientDialog = false },
            onGoToStore = { 
                showInsufficientDialog = false
                onGoToStore() 
            }
        )
    }
}

@Composable
fun CorrectScoreSection(
    match: Match,
    isVip: Boolean,
    isMotd: Boolean,
    isFinished: Boolean,
    isUnlocked: (String) -> Boolean,
    onUnlock: (String, Int) -> Unit,
    sportColor: Color
) {
    val unlocked = isUnlocked("CORRECT_SCORE") || isVip || isMotd || isFinished
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (unlocked) Color(0xFFFFD700).copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("SKOR TAHMİNİ / CORRECT SCORE", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.fillMaxWidth().then(if (!unlocked) Modifier.blur(20.dp) else Modifier),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    match.predictedScore?.let { score ->
                        Text(score.score, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                        Text("@${score.odds}", color = Color(0xFFFFD700), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                if (!unlocked) {
                    UnlockOverlaySmall(CreditManager.getCost(match.sport, "CORRECT_SCORE"), sportColor) {
                        onUnlock("CORRECT_SCORE", CreditManager.getCost(match.sport, "CORRECT_SCORE"))
                    }
                }
            }
        }
    }
}

@Composable
fun UnlockOverlaySmall(cost: Int, sportColor: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = sportColor.copy(alpha = 0.2f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, sportColor.copy(alpha = 0.5f))
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Lock, null, tint = sportColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("UNLOCK: $cost CR", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun PremiumMatchHeader(match: Match, sportColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .background(
                Brush.verticalGradient(
                    listOf(sportColor.copy(alpha = 0.3f), Color(0xFF070B14))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamAvatarPremium(match.home_team, match.homeLogo, Modifier.weight(1f))
                
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 16.dp)) {
                    if (match.isFinished) {
                        Text(
                            "${match.homeScore ?: 0}-${match.awayScore ?: 0}",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Surface(color = Color.Red.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text("BİTTİ / FINISHED", color = Color.Red, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    } else {
                        Text(match.time, fontSize = 38.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Surface(color = sportColor.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text("LIVE / AKTİF", color = sportColor, modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                TeamAvatarPremium(match.away_team, match.awayLogo, Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Surface(
                color = Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Text(
                    match.local_date_key,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TeamAvatarPremium(name: String, logoUrl: String, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(95.dp).shadow(20.dp, CircleShape, ambientColor = Color.White, spotColor = Color.White),
            shape = CircleShape,
            color = Color(0xFF1A2232),
            border = androidx.compose.foundation.BorderStroke(3.dp, Color.White.copy(alpha = 0.15f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (logoUrl.isNotBlank()) {
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(name.take(1).uppercase(), color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            name.uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun PredictionBlockPremium(
    title: String,
    value: String,
    odds: String,
    cost: Int,
    accessType: AccessType,
    isUnlocked: Boolean,
    sportColor: Color,
    isMain: Boolean = false,
    dailyFreeUsed: Boolean = true,
    onUnlock: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(if(isMain) 30.dp else 0.dp, spotColor = sportColor),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isUnlocked) sportColor.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                if (isUnlocked) Icon(Icons.Default.Verified, null, tint = sportColor, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier.fillMaxWidth().then(if (!isUnlocked) Modifier.blur(22.dp) else Modifier),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(value.ifBlank { "PENDING" }, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                    if (odds.isNotEmpty() && odds != "-") {
                        Surface(
                            color = Color(0xFFFFD700),
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 10.dp
                        ) {
                            Text("@$odds", color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                        }
                    }
                }
                
                if (!isUnlocked) {
                    UnlockOverlayNew(cost, accessType, sportColor, dailyFreeUsed, onUnlock)
                }
            }
        }
    }
}

@Composable
fun UnlockOverlayNew(cost: Int, accessType: AccessType, sportColor: Color, dailyFreeUsed: Boolean = true, onUnlock: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable { onUnlock() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!dailyFreeUsed) {
            Button(
                onClick = onUnlock,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF9F)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(50.dp).padding(horizontal = 20.dp)
            ) {
                Icon(Icons.Default.Celebration, null, tint = Color.Black)
                Spacer(modifier = Modifier.width(10.dp))
                Text("GÜNLÜK HAKKINI KULLAN / FREE UNLOCK", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        } else {
            Surface(
                onClick = onUnlock,
                color = sportColor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, sportColor.copy(alpha = 0.6f))
            ) {
                Row(modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, null, tint = sportColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        if (accessType == AccessType.VIP) "PREMIUM EXCLUSIVE" else "UNLOCK FOR $cost CR",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ExtraPicksSection(
    match: Match,
    isVip: Boolean,
    isMotd: Boolean,
    isFinished: Boolean,
    isUnlocked: (String) -> Boolean,
    onUnlock: (String, Int) -> Unit,
    sportColor: Color
) {
    val picks = mutableListOf<Triple<String, String, String>>() 
    if (match.sport == SportType.FOOTBALL) {
        if (match.prediction.btts.isNotBlank() && match.prediction.btts != "N/A") picks.add(Triple("BTTS", "BTTS / KG", match.prediction.btts))
        if (match.prediction.overUnder.isNotBlank() && match.prediction.overUnder != "N/A") picks.add(Triple("OVER_UNDER", "TOTAL GOALS", match.prediction.overUnder))
        if (match.prediction.corner.isNotBlank() && match.prediction.corner != "N/A") picks.add(Triple("CORNERS", "TOTAL CORNERS", match.prediction.corner))
        if (match.prediction.card.isNotBlank() && match.prediction.card != "N/A") picks.add(Triple("CARDS", "TOTAL CARDS", match.prediction.card))
    } else {
        if (!match.spread.isNullOrBlank()) picks.add(Triple("SPREAD", "SPREAD / HANDICAP", match.spread))
        if (!match.totalPoints.isNullOrBlank()) picks.add(Triple("TOTAL_POINTS", "TOTAL POINTS", match.totalPoints))
        if (!match.handicap.isNullOrBlank()) picks.add(Triple("HANDICAP", "ALTERNATIVE SPREAD", match.handicap))
        if (!match.firstHalf.isNullOrBlank()) picks.add(Triple("FIRST_HALF", "1ST HALF RESULT", match.firstHalf))
    }

    if (picks.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("DETAYLI TAHMİNLER / EXTRA PICKS", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
            
            picks.chunked(2).forEach { rowPicks ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rowPicks.forEach { (key, label, value) ->
                        SmallPickCardPremium(
                            label = label,
                            value = value,
                            isUnlocked = isUnlocked(key) || isVip || isFinished || isMotd,
                            modifier = Modifier.weight(1f),
                            sportColor = sportColor
                        ) {
                            onUnlock(key, CreditManager.getCost(match.sport, key))
                        }
                    }
                    if (rowPicks.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun SmallPickCardPremium(
    label: String,
    value: String,
    isUnlocked: Boolean,
    modifier: Modifier,
    sportColor: Color,
    onUnlock: () -> Unit
) {
    Surface(
        onClick = { if(!isUnlocked) onUnlock() },
        color = Color.White.copy(alpha = 0.04f),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier.height(95.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isUnlocked) sportColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(modifier = Modifier.padding(16.dp).then(if(!isUnlocked) Modifier.blur(14.dp) else Modifier), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(8.dp))
                Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
            }
            if (!isUnlocked) {
                Icon(Icons.Default.Lock, null, tint = sportColor.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun AnalysisBlockPremium(
    analysis: String,
    isUnlocked: Boolean,
    cost: Int,
    accessType: AccessType,
    sportColor: Color,
    dailyFreeUsed: Boolean = true,
    onUnlock: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoGraph, null, tint = sportColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("AI DATA ANALYSIS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    analysis.ifBlank { "Analysis data is being compiled by our AI engine..." },
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 15.sp,
                    lineHeight = 26.sp,
                    modifier = Modifier.then(if (!isUnlocked) Modifier.blur(20.dp) else Modifier)
                )
                
                if (!isUnlocked) {
                    UnlockOverlayNew(cost, accessType, sportColor, dailyFreeUsed, onUnlock)
                }
            }
        }
    }
}

@Composable
fun PremiumUnlockDialog(cost: Int, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PREMIUM UNLOCK", fontWeight = FontWeight.Black) },
        text = { Text("Are you sure you want to spend $cost credits to unlock this premium analysis?") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF9F))) {
                Text("UNLOCK NOW", color = Color.Black, fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Color.Gray)
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color(0xFF1A2232)
    )
}

@Composable
fun ReactionSectionNew(reactions: Map<String, Int>, onAddReaction: (String) -> Unit) {
    val emojis = listOf("🔥", "👏", "🙌", "😲", "💰")
    Column {
        Text("FAN REACTIONS", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            emojis.forEach { emoji ->
                Surface(
                    onClick = { onAddReaction(emoji) },
                    color = Color.White.copy(alpha = 0.04f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                ) {
                    Column(modifier = Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(emoji, fontSize = 24.sp)
                        Text((reactions[emoji] ?: 0).toString(), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun SocialSectionNew(comments: List<Comment>, isLoggedIn: Boolean, onPost: (String) -> Unit, onDelete: (String) -> Unit, isAdmin: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("COMMUNITY CHAT", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
        if (isLoggedIn) {
            var text by remember { mutableStateOf("") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("What are your thoughts?", color = Color.Gray) },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00FF9F), unfocusedBorderColor = Color.White.copy(alpha = 0.1f))
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = { if(text.isNotBlank()) { onPost(text); text = "" } },
                    modifier = Modifier.background(Color(0xFF00FF9F), CircleShape).size(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.Black)
                }
            }
        }
        comments.take(15).forEach { comment ->
            Surface(color = Color.White.copy(alpha = 0.03f), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).background(Brush.linearGradient(listOf(Color(0xFF4DA3FF), Color(0xFF00FF9F))), CircleShape), contentAlignment = Alignment.Center) {
                        Text(comment.username.take(1).uppercase(), color = Color.Black, fontWeight = FontWeight.Black)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(comment.username, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Text(comment.text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    if (isAdmin) {
                        IconButton(onClick = { onDelete(comment.id) }) {
                            Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}
