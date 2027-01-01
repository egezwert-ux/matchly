package com.matchly.predictions.ui

import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.matchly.predictions.data.model.MatchStatus
import com.matchly.predictions.ui.theme.MatchlyTheme
import com.matchly.predictions.viewmodel.MatchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MatchlyApp(viewModel: MatchViewModel, onGoogleLogin: () -> Unit) {
    var showSplash by remember { mutableStateOf(value = true) }
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    val legalAccepted by viewModel.legalAccepted.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isVip by viewModel.isVip.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val context = LocalContext.current
    val localizedContext = remember(currentLanguage) {
        LocaleHelper.updateLocale(context, currentLanguage.code)
    }

    CompositionLocalProvider(LocalContext provides localizedContext) {
        MatchlyTheme(darkTheme = isDarkMode) {
            if (showSplash) {
                MatchlySplashScreen { showSplash = false }
            } else {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                if (!legalAccepted) {
                    LegalConsentDialog(onAccept = { viewModel.acceptLegal() })
                } else if (!onboardingCompleted) {
                    OnboardingScreen(onComplete = { viewModel.completeOnboarding() })
                } else {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            val hideBottomBar = currentDestination?.route == "settings" || 
                                              currentDestination?.route == "leaderboard" || 
                                              currentDestination?.route?.startsWith("detail/") == true
                            if (!hideBottomBar) {
                                NavigationBar(containerColor = Color(0xFF121826), tonalElevation = 0.dp) {
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "main",
                                        onClick = { navController.navigate("main") { popUpTo("main") { inclusive = true }; launchSingleTop = true } },
                                        icon = { Icon(if (currentDestination?.route == "main") Icons.Default.SportsFootball else Icons.Default.Home, null) },
                                        label = { Text(localizedContext.getString(com.matchly.predictions.R.string.nav_home)) },
                                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF00E676), indicatorColor = Color.Transparent)
                                    )
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "guess",
                                        onClick = { navController.navigate("guess") },
                                        icon = { Icon(if (currentDestination?.route == "guess") Icons.Default.SportsBasketball else Icons.AutoMirrored.Filled.TrendingUp, null) },
                                        label = { Text(localizedContext.getString(com.matchly.predictions.R.string.nav_guess)) }
                                    )
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "experts",
                                        onClick = { navController.navigate("experts") },
                                        icon = { Icon(Icons.Default.Group, null) },
                                        label = { Text("Uzmanlar") },
                                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFFFF9800), indicatorColor = Color.Transparent)
                                    )
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "kupon",
                                        onClick = { navController.navigate("kupon") },
                                        icon = { Icon(Icons.Default.ConfirmationNumber, null) },
                                        label = { Text("Kupon") },
                                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF00FF9F), indicatorColor = Color.Transparent)
                                    )
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "vip",
                                        onClick = { navController.navigate("vip") },
                                        icon = { Icon(Icons.Default.Payment, null) },
                                        label = { Text(localizedContext.getString(com.matchly.predictions.R.string.nav_access)) }
                                    )
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "history",
                                        onClick = { navController.navigate("history") },
                                        icon = { Icon(Icons.Default.History, null) },
                                        label = { Text(localizedContext.getString(com.matchly.predictions.R.string.nav_history)) }
                                    )
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "wof",
                                        onClick = { navController.navigate("wof") },
                                        icon = { Icon(Icons.Default.AutoAwesome, null) },
                                        label = { Text("Fame") },
                                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFFFFD700), indicatorColor = Color.Transparent)
                                    )
                                    NavigationBarItem(
                                        selected = currentDestination?.route == "profile",
                                        onClick = { navController.navigate("profile") },
                                        icon = { Icon(Icons.Default.Person, null) },
                                        label = { Text(localizedContext.getString(com.matchly.predictions.R.string.nav_profile)) },
                                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF00E676), indicatorColor = Color.Transparent)
                                    )
                                }
                            }
                        }
                    ) { padding ->
                        NavHost(
                            navController = navController,
                            startDestination = "main",
                            modifier = Modifier.padding(padding)
                        ) {
                            composable("main") {
                                val matches by viewModel.matches.collectAsState()
                                val isRefreshing by viewModel.isRefreshing.collectAsState()
                                val selectedDate by viewModel.selectedDate.collectAsState()
                                
                                MainScreen(
                                    matches = matches,
                                    isRefreshing = isRefreshing,
                                    onRefresh = { viewModel.refreshData() },
                                    isMatchUnlocked = { viewModel.isUnlocked(it) },
                                    credits = viewModel.creditsBalance.collectAsState().value,
                                    onMatchClick = { navController.navigate("detail/${it.id}") },
                                    onProfileClick = { navController.navigate("profile") },
                                    onClaimDaily = { viewModel.claimDailyReward() },
                                    streakCount = viewModel.streakCount.collectAsState().value,
                                    matchOfTheDay = viewModel.matchOfTheDay.collectAsState().value,
                                    isVip = isVip,
                                    selectedDate = selectedDate,
                                    onDateSelected = { viewModel.selectDate(it) }
                                )
                            }
                            composable("detail/{matchId}") { entry ->
                                val id = entry.arguments?.getString("matchId") ?: ""
                                val allMatches by viewModel.allMatches.collectAsState()
                                val history by viewModel.historyMatches.collectAsState()
                                val comments by viewModel.matchComments.collectAsState()
                                val reactions by viewModel.matchReactions.collectAsState()
                                val match = (allMatches + history).find { it.id == id }
                                
                                LaunchedEffect(id) { viewModel.loadComments(id) }

                                if (match != null) {
                                    val profile by viewModel.userProfile.collectAsState()
                                    val dailyFreeMatchDate by viewModel.dailyFreeMatchDate.collectAsState()
                                val today = java.time.LocalDate.now(java.time.ZoneId.of("Europe/Istanbul")).toString()
                                val dailyFreeUsed = dailyFreeMatchDate == today

                                MatchDetailScreen(
                                    match = match,
                                    isVip = isVip,
                                    comments = comments[id] ?: emptyList(),
                                    isLoggedIn = currentUser != null,
                                    onPostComment = { viewModel.postComment(id, it) },
                                    onDeleteComment = { commentId -> viewModel.deleteComment(id, commentId) },
                                    isAdmin = profile.isAdmin,
                                    credits = viewModel.creditsBalance.collectAsState().value,
                                    onGoToStore = { navController.navigate("vip") },
                                    dailyFreeUsed = dailyFreeUsed,
                                    onUseDailyFree = { viewModel.useDailyFreeUnlock(match.id) },
                                    isSectionUnlocked = { viewModel.isUnlocked(match.id, it) },
                                    onUnlockSection = { s, c -> 
                                        if (currentUser == null) {
                                            scope.launch { snackbarHostState.showSnackbar("Please login to use credits!") }
                                        } else {
                                            viewModel.unlockSection(match.id, s, match.sport, c)
                                        }
                                    },
                                    onAddToKupon = { p, o -> viewModel.addToKupon(match, p, o) },
                                    reactions = reactions[id] ?: emptyMap(),
                                    onAddReaction = { emoji -> viewModel.addReaction(id, emoji) },
                                    onBack = { navController.popBackStack() }
                                )
                                } else {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = Color(0xFF00FF9F))
                                        LaunchedEffect(id) {
                                            delay(2000L.milliseconds)
                                            if (match == null) navController.popBackStack()
                                        }
                                    }
                                }
                            }
                            composable("guess") {
                                val guessMatches by viewModel.guessMatches.collectAsState()
                                val history by viewModel.historyMatches.collectAsState()
                                val userGuesses by viewModel.userGuesses.collectAsState()
                                val credits by viewModel.creditsBalance.collectAsState()

                                GuessScreen(
                                    activeMatches = guessMatches,
                                    historyMatches = history,
                                    userGuesses = userGuesses,
                                    onGuessSubmit = { matchId, guess ->
                                        if (currentUser == null) {
                                            scope.launch { snackbarHostState.showSnackbar("Please login to participate!") }
                                        } else {
                                            viewModel.submitGuess(matchId, guess)
                                        }
                                    },
                                    credits = credits
                                )
                            }
                            composable("wof") {
                                val history by viewModel.historyMatches.collectAsState()
                                val winners = history.filter { it.status == MatchStatus.WON && (it.prediction.odds.toDoubleOrNull() ?: 0.0) >= 1.8 }
                                WallOfFameScreen(
                                    winningPicks = winners,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("history") {
                                val history by viewModel.historyMatches.collectAsState()
                                HistoryScreen(
                                    historyMatches = history,
                                    onMatchClick = { navController.navigate("detail/${it.id}") },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("leaderboard") {
                                val entries by viewModel.leaderboardEntries.collectAsState()
                                val type by viewModel.leaderboardType.collectAsState()
                                LeaderboardScreen(
                                    entries = entries,
                                    currentType = type,
                                    onTypeChange = { viewModel.setLeaderboardType(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("profile") {
                                val profile by viewModel.userProfile.collectAsState()
                                val history by viewModel.historyMatches.collectAsState()
                                ProfileScreen(
                                    user = currentUser,
                                    profile = profile,
                                    onGoogleLogin = onGoogleLogin,
                                    onFeedbackSubmit = { viewModel.submitFeedback(it) },
                                    onApplyReferral = { code -> 
                                        viewModel.applyReferralCode(code) { _, msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    },
                                    onSettingsClick = { navController.navigate("settings") },
                                    pastPredictions = history
                                )
                            }
                            composable("settings") {
                                val isDarkMode by viewModel.isDarkMode.collectAsState()
                                val pushHighOdds by viewModel.pushHighOdds.collectAsState()
                                val pushSafePicks by viewModel.pushSafePicks.collectAsState()
                                val isScreenshotAllowed by viewModel.isScreenshotAllowed.collectAsState()
                                
                                SettingsScreen(
                                    currentLanguage = currentLanguage,
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    isDarkMode = isDarkMode,
                                    onDarkModeToggle = { viewModel.setDarkMode(it) },
                                    pushHighOdds = pushHighOdds,
                                    onPushHighOddsToggle = { viewModel.setPushHighOdds(it) },
                                    pushSafePicks = pushSafePicks,
                                    onPushSafePicksToggle = { viewModel.setPushSafePicks(it) },
                                    isScreenshotAllowed = isScreenshotAllowed,
                                    onScreenshotUnlock = { code ->
                                        viewModel.unlockScreenshot(code) { _, msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                    onLogout = { viewModel.signOut() },
                                    isLoggedIn = currentUser != null
                                )
                            }
                            composable("vip") {
                                VipScreen(
                                    onPurchaseSuccess = { sport -> 
                                        viewModel.setVip(sport, true)
                                        navController.popBackStack() 
                                    }, 
                                    onBack = { navController.popBackStack() }, 
                                    viewModel = viewModel
                                )
                            }
                            composable("kupon") {
                                val kupon by viewModel.kupon.collectAsState()
                                KuponScreen(
                                    kupon = kupon,
                                    isVip = isVip,
                                    isMatchUnlocked = { viewModel.isUnlocked(it) },
                                    onRemoveItem = { viewModel.removeFromKupon(it) },
                                    onClearKupon = { viewModel.clearKupon() },
                                    onGenerateWizardKupon = { minOdds, maxOdds, count ->
                                        viewModel.generateWizardKupon(minOdds, maxOdds, count)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("experts") {
                                val allMatches by viewModel.allMatches.collectAsState()
                                ExpertsScreen(
                                    allMatches = allMatches,
                                    onGenerateWizardKupon = { minOdds, maxOdds, count ->
                                        viewModel.generateWizardKupon(minOdds, maxOdds, count)
                                    },
                                    onNavigateToKupon = { navController.navigate("kupon") },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
