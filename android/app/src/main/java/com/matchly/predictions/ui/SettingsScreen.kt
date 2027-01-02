package com.matchly.predictions.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
                    icon = Icons.Default.DeveloperMode,
                    title = "Developer Options",
                    value = if (isScreenshotAllowed) "UNLOCKED" else "LOCKED"
                ) { showScreenshotDialog = true }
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
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                androidx.compose.foundation.lazy.LazyColumn {
                    items(Language.values().size) { index ->
                        val lang = Language.values()[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLanguageChange(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currentLanguage == lang,
                                onClick = {
                                    onLanguageChange(lang)
                                    showLanguageDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(lang.displayName, color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF0D1424),
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showScreenshotDialog) {
        var inputCode by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showScreenshotDialog = false },
            title = { Text("Developer Mode", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter developer password to enable screenshots:", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = inputCode,
                        onValueChange = { inputCode = it },
                        placeholder = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (errorMsg) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Incorrect password!", color = Color.Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (inputCode == "18246343EGE4532") {
                        onScreenshotUnlock(inputCode)
                        showScreenshotDialog = false
                    } else {
                        errorMsg = true
                    }
                }) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                TextButton(onClick = { showScreenshotDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF0D1424),
            shape = RoundedCornerShape(24.dp)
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
