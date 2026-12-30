package com.matchly.predictions.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.google.firebase.auth.FirebaseUser
import com.matchly.predictions.data.model.UserProfile
import com.matchly.predictions.data.model.Match
import com.matchly.predictions.data.model.Language

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: FirebaseUser?,
    profile: UserProfile,
    onGoogleLogin: () -> Unit,
    onFeedbackSubmit: (String) -> Unit,
    onApplyReferral: (String) -> Unit,
    onSettingsClick: () -> Unit,
    pastPredictions: List<Match>
) {
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showReferralDialog by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(com.matchly.predictions.R.string.my_profile), fontWeight = FontWeight.Black) },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                ProfileHeader(user, profile, onGoogleLogin)
            }

            // Progress Section
            item {
                LevelProgressCard(profile)
            }

            // Stats Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCardMiniProfile(
                            stringResource(com.matchly.predictions.R.string.credits_label),
                            profile.credits.toString(),
                            Color(0xFFFFC107),
                            Modifier.weight(1f),
                            Icons.Default.MonetizationOn
                        )
                        StatCardMiniProfile(
                            stringResource(com.matchly.predictions.R.string.accuracy_label),
                            "${profile.accuracy.toInt()}%",
                            Color(0xFF00E676),
                            Modifier.weight(1f),
                            Icons.Default.TrackChanges
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCardMiniProfile(
                            stringResource(com.matchly.predictions.R.string.streak_label),
                            "🔥 ${profile.currentStreak}",
                            Color(0xFFFF5252),
                            Modifier.weight(1f),
                            Icons.Default.Whatshot
                        )
                        StatCardMiniProfile(
                            stringResource(com.matchly.predictions.R.string.rank_label),
                            "#${profile.level}",
                            Color(0xFF4DA3FF),
                            Modifier.weight(1f),
                            Icons.Default.Leaderboard
                        )
                    }
                }
            }

            item {
                Text(stringResource(com.matchly.predictions.R.string.quick_actions), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
                    if (profile.referralCode.isNotEmpty()) {
                        ProfileSettingItemMini(
                            icon = Icons.Default.ContentCopy,
                            title = stringResource(com.matchly.predictions.R.string.your_referral_code),
                            value = profile.referralCode
                        ) {
                            clipboardManager.setText(AnnotatedString(profile.referralCode))
                            Toast.makeText(context, context.getString(com.matchly.predictions.R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
                        }

                        ProfileSettingItemMini(
                            icon = Icons.Default.Share,
                            title = "Share My Code",
                            value = ""
                        ) {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Join me on Matchly and use my referral code ${profile.referralCode} to get 1 Day VIP pass & 50 Credits! Download here: https://play.google.com/store/apps/details?id=com.matchly.predictions")
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Referral Code"))
                        }
                    }
                    ProfileSettingItemMini(icon = Icons.Default.GroupAdd, title = stringResource(com.matchly.predictions.R.string.refer_friend), value = stringResource(com.matchly.predictions.R.string.referral_reward_desc)) { showReferralDialog = true }
                    ProfileSettingItemMini(icon = Icons.Default.Feedback, title = stringResource(com.matchly.predictions.R.string.help_feedback), value = "") { showFeedbackDialog = true }
                }
            }

            item {
                Text(stringResource(com.matchly.predictions.R.string.recent_activity), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            
            items(pastPredictions.take(5)) { match ->
                HistoryCard(match, onClick = {})
            }
        }
    }

    if (showFeedbackDialog) {
        FeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSubmit = onFeedbackSubmit
        )
    }
    if (showReferralDialog) {
        ReferralDialog(
            onDismiss = { showReferralDialog = false },
            onSubmit = onApplyReferral
        )
    }
}

@Composable
fun ProfileHeader(user: FirebaseUser?, profile: UserProfile, onLogin: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), Color.Transparent)
                    )
                )
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF4DA3FF), Color(0xFF00E676))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (user?.displayName ?: profile.username).take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp
                    )
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        user?.displayName ?: profile.username,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (profile.isVip) Color(0xFFFFD700).copy(alpha = 0.1f) else Color(0xFF00E676).copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                if (profile.isVip) stringResource(com.matchly.predictions.R.string.premium_member) else stringResource(com.matchly.predictions.R.string.standard_user),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = if (profile.isVip) Color(0xFFFFD700) else Color(0xFF00E676),
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                if (user == null) {
                    Button(
                        onClick = onLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Text(stringResource(com.matchly.predictions.R.string.login_btn), fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.Black)
                    }
                } else if (profile.isVip) {
                    Icon(
                        Icons.Default.WorkspacePremium,
                        contentDescription = "VIP",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LevelProgressCard(profile: UserProfile) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(com.matchly.predictions.R.string.level_format, profile.level), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black)
                Text("${profile.xp} / ${profile.nextLevelXp} XP", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { profile.xp.toFloat() / profile.nextLevelXp },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = Color(0xFF00E676),
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun StatCardMiniProfile(label: String, value: String, color: Color, modifier: Modifier, icon: ImageVector) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label.uppercase(), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 9.sp, fontWeight = FontWeight.Black)
                Icon(icon, null, tint = color.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    slideInVertically { height -> height } + fadeIn() togetherWith
                            slideOutVertically { height -> -height } + fadeOut()
                }, label = ""
            ) { targetValue ->
                Text(
                    targetValue,
                    color = color,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
            }
        }
    }
}

@Composable
fun ProfileSettingItemMini(icon: ImageVector, title: String, value: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
            }
            if (value.isNotEmpty()) {
                Text(value, color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun FeedbackDialog(onDismiss: () -> Unit, onSubmit: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(com.matchly.predictions.R.string.feedback_dialog_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                placeholder = { Text(stringResource(com.matchly.predictions.R.string.feedback_dialog_hint)) }
            )
        },
        confirmButton = {
            Button(onClick = { if (text.isNotBlank()) { onSubmit(text); onDismiss() } }) {
                Text(stringResource(com.matchly.predictions.R.string.submit_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(com.matchly.predictions.R.string.cancel))
            }
        }
    )
}

@Composable
fun ReferralDialog(onDismiss: () -> Unit, onSubmit: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(com.matchly.predictions.R.string.referral_dialog_title)) },
        text = {
            Column {
                Text(stringResource(com.matchly.predictions.R.string.referral_dialog_desc), fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, placeholder = { Text("CODE123") })
            }
        },
        confirmButton = { Button(onClick = { if (code.isNotBlank()) { onSubmit(code); onDismiss() } }) { Text(stringResource(com.matchly.predictions.R.string.apply_btn)) } }
    )
}

@Composable
fun LanguageDialog(current: Language, onSelect: (Language) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(com.matchly.predictions.R.string.select_lang_title)) },
        text = {
            Column {
                listOf(Language.ENGLISH, Language.TURKISH, Language.SPANISH).forEach { lang ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(lang); onDismiss() }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = lang == current, onClick = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(lang.displayName)
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun ProfileSettingItemPremium(icon: ImageVector, title: String, value: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = Color(0xFF121A2C),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, color = Color.White, style = MaterialTheme.typography.bodyLarge)
            }
            if (value.isNotEmpty()) {
                Text(value, color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
