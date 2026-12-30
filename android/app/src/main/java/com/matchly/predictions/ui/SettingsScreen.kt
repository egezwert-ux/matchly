package com.matchly.predictions.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.matchly.predictions.data.model.Language

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentLanguage: Language,
    onLanguageChange: (Language) -> Unit,
    isDarkMode: Boolean,
    onDarkModeToggle: (Boolean) -> Unit,
    pushHighOdds: Boolean,
    onPushHighOddsToggle: (Boolean) -> Unit,
    pushSafePicks: Boolean,
    onPushSafePicksToggle: (Boolean) -> Unit,
    isScreenshotAllowed: Boolean,
    onScreenshotUnlock: (String) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    isLoggedIn: Boolean
) {
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showScreenshotDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(com.matchly.predictions.R.string.settings_title), fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }
            
            item {
                Text(stringResource(com.matchly.predictions.R.string.tools_title), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            
            item {
                ProfileSettingItemPremium(
                    icon = Icons.Default.Language,
                    title = stringResource(com.matchly.predictions.R.string.app_language),
                    value = currentLanguage.displayName
                ) { showLanguageDialog = true }
            }

            item {
                ProfileSettingItemPremium(
                    icon = if (isScreenshotAllowed) Icons.Default.Screenshot else Icons.Default.ScreenLockPortrait,
                    title = "Allow Screenshots",
                    value = if (isScreenshotAllowed) "ENABLED" else "LOCKED"
                ) {
                    if (!isScreenshotAllowed) showScreenshotDialog = true
                }
            }

            item {
                SwitchSettingItem(
                    icon = Icons.Default.DarkMode,
                    title = stringResource(com.matchly.predictions.R.string.dark_mode),
                    checked = isDarkMode,
                    onCheckedChange = onDarkModeToggle
                )
            }

            item {
                Text(stringResource(com.matchly.predictions.R.string.notifications_title), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            }

            item {
                SwitchSettingItem(
                    icon = Icons.Default.NotificationsActive,
                    title = stringResource(com.matchly.predictions.R.string.high_odds_alerts),
                    checked = pushHighOdds,
                    onCheckedChange = onPushHighOddsToggle
                )
            }

            item {
                SwitchSettingItem(
                    icon = Icons.Default.Verified,
                    title = stringResource(com.matchly.predictions.R.string.safe_picks_alerts),
                    checked = pushSafePicks,
                    onCheckedChange = onPushSafePicksToggle
                )
            }

            item {
                Text(stringResource(com.matchly.predictions.R.string.support_legal_title), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            }

            item {
                ProfileSettingItemPremium(icon = Icons.Default.Gavel, title = stringResource(com.matchly.predictions.R.string.privacy_policy), value = stringResource(com.matchly.predictions.R.string.read)) { 
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sites.google.com/view/matchlytermsofuse/ana-sayfa")))
                }
            }

            item {
                ProfileSettingItemPremium(icon = Icons.Default.Info, title = stringResource(com.matchly.predictions.R.string.view_terms), value = stringResource(com.matchly.predictions.R.string.read)) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sites.google.com/view/matchlytermsofuse/ana-sayfa")))
                }
            }

            item {
                ProfileSettingItemPremium(
                    icon = Icons.Default.Share,
                    title = "Share Matchly",
                    value = ""
                ) {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Check out Matchly for expert AI sports predictions! Download here: https://play.google.com/store/apps/details?id=com.matchly.predictions")
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Matchly"))
                }
            }

            item {
                ProfileSettingItemPremium(
                    icon = Icons.Default.Star,
                    title = "Rate Us",
                    value = ""
                ) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.matchly.predictions"))
                    try { context.startActivity(intent) } catch (_: Exception) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.matchly.predictions")))
                    }
                }
            }

            if (isLoggedIn) {
                item {
                    Button(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f), contentColor = Color.Red),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(com.matchly.predictions.R.string.logout), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguageDialog(currentLanguage, onLanguageChange) { showLanguageDialog = false }
    }

    if (showScreenshotDialog) {
        var code by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showScreenshotDialog = false },
            title = { Text("Unlock Screenshots") },
            text = {
                Column {
                    Text("Enter the special access code to enable screenshots across the app.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        placeholder = { Text("entercode") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onScreenshotUnlock(code)
                    showScreenshotDialog = false
                }) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                TextButton(onClick = { showScreenshotDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SwitchSettingItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF00E676),
                    checkedTrackColor = Color(0xFF00E676).copy(alpha = 0.5f)
                )
            )
        }
    }
}
