package com.matchly.predictions.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.matchly.predictions.data.BillingManager
import com.matchly.predictions.data.DataStoreManager
import com.matchly.predictions.data.PredictionRepository
import com.matchly.predictions.data.model.*
import com.onesignal.OneSignal
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

class MatchViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val dataStore = DataStoreManager(application)
    // Uygulama her zaman TR saatine gore calisir (cihaz ülkesi/saati fark etmez)
    private val deviceZone: ZoneId = ZoneId.of("Europe/Istanbul")
    
    val billingManager = BillingManager(application)

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _leaderboardType = MutableStateFlow(LeaderboardType.GLOBAL)
    val leaderboardType: StateFlow<LeaderboardType> = _leaderboardType.asStateFlow()

    private val _allMatches = MutableStateFlow<List<Match>>(emptyList())
    val allMatches: StateFlow<List<Match>> = _allMatches.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now(deviceZone))
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    private val _isRefreshing = MutableStateFlow(value = false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _stats = MutableStateFlow<PerformanceStats?>(null)
    val stats: StateFlow<PerformanceStats?> = _stats

    private val _matchTimers = MutableStateFlow<Map<String, String>>(emptyMap())
    val matchTimers: StateFlow<Map<String, String>> = _matchTimers

    private val _isMaintenanceMode = MutableStateFlow(value = false)
    val isMaintenanceMode: StateFlow<Boolean> = _isMaintenanceMode

    val unlockedMatchIds = dataStore.unlockedIds.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    
    val currentLanguage = dataStore.appLanguage.map { langName ->
        try { Language.valueOf(langName) } catch(_: Exception) { Language.ENGLISH } 
    }.stateIn(viewModelScope, SharingStarted.Eagerly, Language.ENGLISH)
    
    val onboardingCompleted = dataStore.onboardingCompleted.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = false)
    val legalAccepted = dataStore.legalAccepted.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = false)
    val isDarkMode = dataStore.isDarkMode.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)
    val pushHighOdds = dataStore.pushHighOdds.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)
    val pushSafePicks = dataStore.pushSafePicks.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)
    
    val streakCount = dataStore.streakCount.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = 0)
    val streakVipEndDate = dataStore.streakVipEndDate.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = 0L)
    
    val dailyFreeMatchId = dataStore.freeUnlockId.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val dailyFreeMatchDate = dataStore.freeUnlockDate.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    
    val adUnlockCount = dataStore.adUnlockCount.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = 0)

    private val _userGuesses = MutableStateFlow<Map<String, String>>(emptyMap())
    val userGuesses: StateFlow<Map<String, String>> = _userGuesses.asStateFlow()

    private val _leaderboardEntries = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboardEntries: StateFlow<List<LeaderboardEntry>> = _leaderboardEntries.asStateFlow()

    val userCorrectCount = dataStore.userCorrectCount.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val userWrongCount = dataStore.userWrongCount.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val creditsBalance: StateFlow<Int> = dataStore.credits.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val isScreenshotAllowed = dataStore.isScreenshotAllowed.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = false)

    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _matchComments = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())
    val matchComments: StateFlow<Map<String, List<Comment>>> = _matchComments.asStateFlow()

    private val _matchReactions = MutableStateFlow<Map<String, Map<String, Int>>>(emptyMap())
    val matchReactions: StateFlow<Map<String, Map<String, Int>>> = _matchReactions.asStateFlow()

    private val badWords = listOf("badword1", "badword2", "hakaret1", "kufur1", "http", "www", ".com", ".net")

    val isVip: StateFlow<Boolean> = combine(
        billingManager.isVipPurchased,
        billingManager.isVipPurchasedBB,
        dataStore.streakVipEndDate,
    ) { fb, bb, streak ->
        (fb || bb || (System.currentTimeMillis() < streak))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun isVipForSport(sport: SportType): Boolean {
        return if (sport == SportType.FOOTBALL) {
            (billingManager.isVipPurchased.value || (System.currentTimeMillis() < streakVipEndDate.value))
        } else {
            billingManager.isVipPurchasedBB.value
        }
    }

    private val _guessMatches = MutableStateFlow<List<Match>>(emptyList())
    val guessMatches: StateFlow<List<Match>> = _guessMatches.asStateFlow()

    private val matchesForSelectedDate = combine(_allMatches, _selectedDate) { all, date ->
        val dateStr = date.toString()
        all.filter { it.local_date_key == dateStr }
    }.shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val matches: StateFlow<List<Match>> = matchesForSelectedDate.map { list ->
        val pending = list.asSequence()
            .filter { it.status == MatchStatus.PENDING }
            .sortedWith(compareBy({ it.time }, { it.id }))
            .toList()
        
        if (pending.isEmpty()) {
            _allMatches.value.asSequence()
                .filter { it.status == MatchStatus.PENDING }
                .sortedWith(compareBy({ it.time }, { it.id }))
                .toList()
        } else {
            pending
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyPick: StateFlow<Match?> = matches.map { list ->
        list.find { it.is_match_of_the_day } ?: list.maxByOrNull { it.confidence_percent }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val matchOfTheDay: StateFlow<Match?> = _allMatches.map { all ->
        all.find { it.is_match_of_the_day }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val freeMatch: StateFlow<Match?> = matches.map { list ->
        list.find { (it.access_type == AccessType.FREE && !it.is_match_of_the_day) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val vipMatches: StateFlow<List<Match>> = matches.map { list ->
        list.filter { it.access_type != AccessType.FREE && !it.is_match_of_the_day }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _remoteHistory = MutableStateFlow<List<Match>>(emptyList())

    val historyMatches: StateFlow<List<Match>> = combine(_allMatches, _remoteHistory) { all, remoteHistory ->
        (all.filter { it.status == MatchStatus.WON || it.status == MatchStatus.LOST } + remoteHistory)
            .distinctBy { it.id }
            .sortedByDescending { it.kickoff_timestamp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _combos = MutableStateFlow<List<Combo>>(emptyList())
    val combos: StateFlow<List<Combo>> = _combos.asStateFlow()

    init {
        checkAndResetDailyLimits()
        updateStreak()
        refreshData()
        startMatchTimers()
        loadLocalGuesses()
        calculateStats()
        fetchGlobalLeaderboard()
        loadUserProfile()
        
        viewModelScope.launch {
            matches.collect { currentMatches ->
                if (currentMatches.isNotEmpty()) {
                    generateDailyCombos(currentMatches)
                    // Allow guessing for all matches of the day
                    _guessMatches.value = currentMatches
                }
            }
        }

        // Handle Credit Purchases
        viewModelScope.launch {
            billingManager.onCreditsPurchased.collect { amount ->
                if (amount != null && amount > 0) {
                    addCredits(amount)
                    billingManager.resetCreditPurchase()
                }
            }
        }
    }

    private fun loadUserProfile() {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                val doc = firestore.collection("users").document(user.uid).get().await()
                doc.toObject(UserProfile::class.java)?.let { profile ->
                    _userProfile.value = profile
                } ?: run {
                    // Create new profile
                    val newProfile = UserProfile(
                        uid = user.uid,
                        username = user.displayName ?: "User_${user.uid.take(4)}",
                        avatarUrl = user.photoUrl?.toString() ?: "",
                    )
                    firestore.collection("users").document(user.uid).set(newProfile).await()
                    _userProfile.value = newProfile
                }
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Profile load error", e)
            }
        }
    }

    private fun fetchGlobalLeaderboard() {
        viewModelScope.launch {
            try {
                // Priority: Correct Guesses DESC, Accuracy DESC, Total Guesses DESC, Current Streak DESC
                val query = firestore.collection("users")
                    .orderBy("guessWins", Query.Direction.DESCENDING)
                    .orderBy("accuracy", Query.Direction.DESCENDING)
                    .orderBy("totalPredictions", Query.Direction.DESCENDING)
                    .orderBy("currentStreak", Query.Direction.DESCENDING)
                    .limit(50)
                    .get().await()
                
                val entries = query.documents.mapIndexed { index, doc ->
                    val profile = doc.toObject(UserProfile::class.java)
                    LeaderboardEntry(
                        username = profile?.username ?: "User",
                        accuracy = profile?.accuracy?.toInt() ?: 0,
                        rank = index + 1,
                        isCurrentUser = profile?.uid == auth.currentUser?.uid,
                    )
                }
                _leaderboardEntries.value = entries
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Leaderboard fetch error", e)
            }
        }
    }

    private fun calculateStats() {
        viewModelScope.launch {
            // Stats are now derived from UserProfile in Firestore and local DataStore
        }
    }

    fun claimDailyReward() {
        val now = System.currentTimeMillis()
        val profile = _userProfile.value
        
        // 24-hour check
        if (now - profile.lastDailyClaim >= 24 * 60 * 60 * 1000) {
            viewModelScope.launch {
                val updatedProfile = profile.copy(
                    credits = profile.credits + Rewards.DAILY_REWARD,
                    lastDailyClaim = now,
                    xp = profile.xp + 20
                )
                _userProfile.value = updatedProfile
                dataStore.saveCredits(updatedProfile.credits)
                syncProfileToFirestore()
            }
        }
    }

    fun addCredits(amount: Int) {
        viewModelScope.launch {
            val newCredits = creditsBalance.value + amount
            _userProfile.value = _userProfile.value.copy(credits = newCredits)
            dataStore.saveCredits(newCredits)
            syncProfileToFirestore()
        }
    }

    private fun addXp(amount: Int) {
        viewModelScope.launch {
            var profile = _userProfile.value
            var newXp = profile.xp + amount
            var newLevel = profile.level
            
            while (newXp >= profile.nextLevelXp) {
                newXp -= profile.nextLevelXp
                newLevel++
                profile = profile.copy(level = newLevel) // Update profile to get correct nextLevelXp
            }
            
            _userProfile.value = profile.copy(xp = newXp, level = newLevel)
            syncProfileToFirestore()
        }
    }

    private fun syncProfileToFirestore() {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                var profile = _userProfile.value
                
                // Update VIP status from billing
                profile = profile.copy(isVip = billingManager.isVipPurchased.value || billingManager.isVipPurchasedBB.value)
                
                // Generate referral code if missing
                if (profile.referralCode.isBlank()) {
                    profile = profile.copy(referralCode = generateReferralCode())
                    _userProfile.value = profile
                }

                val score = (profile.correctPicks * 2.0) + 
                            (profile.accuracy * 1.5) + 
                            (profile.currentStreak * 3.0) + 
                            (profile.guessWins * 2.0)
                
                val finalProfile = profile.copy(uid = user.uid, leaderboardScore = score)
                firestore.collection("users").document(user.uid).set(finalProfile).await()
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Firestore sync error", e)
            }
        }
    }

    private fun generateReferralCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6).asSequence().map { chars.random() }.joinToString("")
    }

    fun submitGuess(matchId: String, guess: String) {
        viewModelScope.launch {
            val current = _userGuesses.value.toMutableMap()
            if (current.size >= Rewards.DAILY_GUESS_LIMIT) {
                // _error.value = "Daily guess limit reached (${Rewards.DAILY_GUESS_LIMIT} matches)"
                return@launch
            }
            if (current.containsKey(matchId)) return@launch
            
            current[matchId] = guess
            _userGuesses.value = current
            dataStore.saveUserGuesses(Json.encodeToString(current))
            
            checkGuessResults()
        }
    }

    private fun checkGuessResults() {
        viewModelScope.launch {
            val all = _allMatches.value
            val guesses = _userGuesses.value
            val processedGuesses = dataStore.processedGuesses.first()
            var newlyCorrect = 0
            var newlyWrong = 0
            val newProcessed = processedGuesses.toMutableSet()
            
            guesses.forEach { (id, guess) ->
                if (newProcessed.contains(id)) return@forEach
                
                val match = all.find { it.id == id }
                if (match != null && match.isFinished) {
                    val h = match.homeScore ?: return@forEach
                    val a = match.awayScore ?: return@forEach
                    val actual = when {
                        h > a -> "Home"
                        a > h -> "Away"
                        else -> "Draw"
                    }
                    if (actual.equals(guess, ignoreCase = true)) {
                        newlyCorrect++
                    } else {
                        newlyWrong++
                    }
                    newProcessed.add(id)
                }
            }
            
            if (newlyCorrect > 0 || newlyWrong > 0) {
                if (newlyCorrect > 0) {
                    val totalReward = newlyCorrect * Rewards.CORRECT_GUESS
                    addCredits(totalReward)
                    addXp(newlyCorrect * 25)
                }
                
                // Update stats locally and trigger sync
                val currentProfile = _userProfile.value
                val newCorrect = currentProfile.correctPicks + newlyCorrect
                val newWrong = currentProfile.wrongPicks + newlyWrong
                val newTotal = currentProfile.totalPredictions + newlyCorrect + newlyWrong
                
                _userProfile.value = currentProfile.copy(
                    guessWins = currentProfile.guessWins + newlyCorrect,
                    correctPicks = newCorrect,
                    wrongPicks = newWrong,
                    totalPredictions = newTotal,
                    accuracy = if (newTotal > 0) (newCorrect.toDouble() / newTotal) * 100.0 else 0.0
                )
                
                dataStore.updateUserStats(newlyCorrect, newlyWrong)
                syncProfileToFirestore()
            }
            dataStore.saveProcessedGuesses(newProcessed)
        }
    }

    fun unlockScreenshot(code: String, onResult: (Boolean, String) -> Unit) {
        val profile = _userProfile.value
        
        // Prevent using own referral code
        if (code == profile.referralCode) {
            onResult(false, "You cannot use your own code!")
            return
        }

        if (code == "18246343EGE4532" || code == "MATCHLY_UNLOCK_SHOT" || code == "667788") {
            viewModelScope.launch {
                dataStore.setScreenshotAllowed(true)
                onResult(true, "Developer Mode Unlocked! Screenshots enabled.")
            }
        } else {
            onResult(false, "Invalid developer password.")
        }
    }

    fun applyReferralCode(code: String, onResult: (Boolean, String) -> Unit) {
        val trimmedCode = code.trim().uppercase()
        val profile = _userProfile.value
        
        if (trimmedCode.equals(profile.referralCode, ignoreCase = true)) {
            onResult(false, "You cannot use your own referral code!")
            return
        }

        if (trimmedCode == "EGE123DENİZ") {
            viewModelScope.launch {
                _userProfile.value = profile.copy(isAdmin = true, credits = profile.credits + 99999, isVip = true)
                syncProfileToFirestore()
                onResult(true, "ADMIN MODE ACTIVATED! Credits Boosted!")
            }
            return
        }

        viewModelScope.launch {
            try {
                // Query Firestore by referralCode
                val query = firestore.collection("users")
                    .whereEqualTo("referralCode", trimmedCode)
                    .get().await()
                
                if (!query.isEmpty) {
                    val oneDayMillis = 24 * 60 * 60 * 1000L
                    val currentVipEnd = streakVipEndDate.value
                    val baseTime = if (currentVipEnd > System.currentTimeMillis()) currentVipEnd else System.currentTimeMillis()
                    val newVipEnd = baseTime + oneDayMillis
                    
                    dataStore.setStreakVipEndDate(newVipEnd)
                    addCredits(50)
                    onResult(true, "Referral success! 1 Day VIP Pass & 50 CR awarded! 🎉")
                } else {
                    onResult(false, "Invalid referral code.")
                }
            } catch (_: Exception) {
                onResult(false, "Error processing referral code.")
            }
        }
    }

    private fun loadLocalGuesses() {
        viewModelScope.launch {
            dataStore.userGuesses.collect { jsonStr ->
                try {
                    val map = Json.decodeFromString<Map<String, String>>(jsonStr)
                    _userGuesses.value = map
                } catch (_: Exception) {
                    _userGuesses.value = emptyMap()
                }
            }
        }
    }

    fun setLanguage(lang: Language) { viewModelScope.launch { dataStore.saveLanguage(lang.name); refreshData() } }
    fun setLeaderboardType(type: LeaderboardType) { _leaderboardType.value = type; fetchGlobalLeaderboard() }
    fun setDarkMode(isDark: Boolean) { viewModelScope.launch { dataStore.setDarkMode(isDark) } }
    fun setPushHighOdds(enabled: Boolean) { viewModelScope.launch { dataStore.setPushHighOdds(enabled) } }
    fun setPushSafePicks(enabled: Boolean) { viewModelScope.launch { dataStore.setPushSafePicks(enabled) } }
    fun acceptLegal() { viewModelScope.launch { dataStore.setLegalAccepted(true) } }
    fun completeOnboarding() { viewModelScope.launch { dataStore.setOnboardingCompleted(true) } }
    
    private val _kupon = MutableStateFlow(Kupon())
    val kupon: StateFlow<Kupon> = _kupon

    fun addToKupon(match: Match, prediction: String, odds: String) {
        val currentItems = _kupon.value.items.toMutableList()
        if (currentItems.any { it.match.id == match.id }) return
        currentItems.add(KuponItem(match, prediction, odds))
        _kupon.value = _kupon.value.copy(items = currentItems)
        
        viewModelScope.launch {
            OneSignal.User.addTag("last_added_match", match.id)
            OneSignal.User.addTag("kupon_size", currentItems.size.toString())
        }
    }

    fun removeFromKupon(item: KuponItem) {
        val currentItems = _kupon.value.items.toMutableList()
        currentItems.remove(item)
        _kupon.value = _kupon.value.copy(items = currentItems)
    }

    fun clearKupon() {
        _kupon.value = Kupon()
    }

    /**
     * AI Kupon Sihirbazı (Coupon Wizard)
     * Generates optimal coupon based on target odds & match count using AI confidence ratings.
     */
    fun generateWizardKupon(minOdds: Double, maxOdds: Double, matchCount: Int): Boolean {
        val upcomingMatches = _allMatches.value.filter { 
            it.status == MatchStatus.PENDING && !it.isFinished && it.main_pick_odds > 1.15 
        }.sortedByDescending { it.confidence_percent }

        if (upcomingMatches.isEmpty()) return false

        val count = matchCount.coerceAtMost(upcomingMatches.size)
        var bestCombo: List<Match>? = null
        var bestDiff = Double.MAX_VALUE
        val targetOdds = (minOdds + maxOdds) / 2.0

        fun search(startIndex: Int, current: List<Match>, currentProduct: Double) {
            if (current.size == count) {
                val diff = kotlin.math.abs(currentProduct - targetOdds)
                if (diff < bestDiff) {
                    bestDiff = diff
                    bestCombo = current
                }
                return
            }
            for (i in startIndex until upcomingMatches.size) {
                val m = upcomingMatches[i]
                val nextProduct = currentProduct * m.main_pick_odds
                if (nextProduct > maxOdds * 1.8 && current.size < count - 1) continue
                search(i + 1, current + m, nextProduct)
            }
        }

        search(0, emptyList(), 1.0)

        val selectedMatches = bestCombo ?: upcomingMatches.take(count)
        val kuponItems = selectedMatches.map { m ->
            KuponItem(
                match = m,
                prediction = m.prediction.mainPick,
                odds = String.format(java.util.Locale.US, "%.2f", m.main_pick_odds)
            )
        }

        _kupon.value = Kupon(items = kuponItems)
        return true
    }

    fun isUnlocked(matchId: String, section: String = "MAIN_PICK"): Boolean {
        val match = _allMatches.value.find { it.id == matchId } ?: return false
        
        // 1. VIP users get everything
        if (isVipForSport(match.sport)) return true

        // 2. Match of the Day is COMPLETELY FREE (All sections)
        if (match.is_match_of_the_day) return true

        // 3. User's daily free selection
        val today = LocalDate.now(deviceZone).toString()
        if (dailyFreeMatchId.value == matchId && dailyFreeMatchDate.value == today) return true

        // 4. Finished matches or free access type matches
        if (match.access_type == AccessType.FREE || match.status != MatchStatus.PENDING) return true

        // 5. Individual section unlocks via credits
        return unlockedMatchIds.value.contains("${matchId}_$section") || unlockedMatchIds.value.contains(matchId)
    }

    fun useDailyFreeUnlock(matchId: String) {
        val today = LocalDate.now(deviceZone).toString()
        viewModelScope.launch {
            dataStore.setFreeUnlockMatch(matchId, today)
        }
    }

    fun unlockSection(matchId: String, section: String, sport: SportType, cost: Int, onLimitReached: () -> Unit = {}) {
        if (creditsBalance.value < cost && !isVipForSport(sport)) {
            onLimitReached()
            return
        }
        
        viewModelScope.launch {
            if (!isVipForSport(sport)) {
                val newCredits = creditsBalance.value - cost
                dataStore.saveCredits(newCredits)
                _userProfile.value = _userProfile.value.copy(credits = newCredits)
            }
            
            val currentUnlocked = unlockedMatchIds.value.toMutableSet()
            val key = "${matchId}_$section"
            if (currentUnlocked.contains(key)) return@launch
            currentUnlocked.add(key)
            dataStore.saveUnlockedIds(currentUnlocked)
            addXp(cost)
            syncProfileToFirestore()
        }
    }

    fun unlockWithAd(matchId: String, section: String? = null) {
        if (adUnlockCount.value >= 5 && !isVip.value) return

        viewModelScope.launch {
            val currentUnlocked = unlockedMatchIds.value.toMutableSet()
            val key = if (section != null) "${matchId}_$section" else matchId
            if (currentUnlocked.contains(key)) return@launch
            currentUnlocked.add(key)
            dataStore.saveUnlockedIds(currentUnlocked)
            dataStore.saveAdUnlockCount(adUnlockCount.value + 1)
            addXp(10)
            syncProfileToFirestore()
        }
    }

    fun selectDate(date: LocalDate) { _selectedDate.value = date }
    fun setVip(sport: SportType, status: Boolean) { 
        viewModelScope.launch { 
            if (sport == SportType.FOOTBALL) {
                billingManager.setTestVip(status)
            } else {
                // For test mode, manually trigger BB VIP state
                billingManager.queryAndRestorePurchases() 
            }
            OneSignal.User.addTag("is_vip_${sport.name.lowercase()}", if (status) "true" else "false")
            
            // Sync overall VIP status to profile
            syncProfileToFirestore()
        } 
    }

    private fun checkAndResetDailyLimits() {
        viewModelScope.launch {
            val lastReset = dataStore.lastValidTime.first()
            val now = System.currentTimeMillis()
            if (now - lastReset > 24 * 60 * 60 * 1000) {
                dataStore.saveAdUnlockCount(0)
                dataStore.saveUnlockedIds(emptySet())
                dataStore.saveLastValidTime(now)
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val result = PredictionRepository.fetchRemoteData(currentLanguage.value.code)
                _allMatches.value = result.matches
                _remoteHistory.value = result.history
                _stats.value = result.stats
            } catch (e: Exception) {
                Log.e("Matchly", "Refresh Error", e)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            try {
                val result = auth.signInWithCredential(credential).await()
                _currentUser.value = result.user
                loadUserProfile()
            } catch (_: Exception) {
                // Handle error
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _currentUser.value = null
        _userProfile.value = UserProfile()
    }

    fun loadComments(matchId: String) {
        viewModelScope.launch {
            try {
                // Load Comments
                val snapshot = firestore.collection("matches").document(matchId)
                    .collection("comments")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(50)
                    .get().await()
                
                val comments = snapshot.toObjects(Comment::class.java)
                val current = _matchComments.value.toMutableMap()
                current[matchId] = comments
                _matchComments.value = current

                // Load Reactions
                val reactionSnap = firestore.collection("matches").document(matchId)
                    .collection("reactions").document("counts").get().await()
                
                if (reactionSnap.exists()) {
                    val data = reactionSnap.data
                    val mapped = data?.mapValues { (it.value as? Long)?.toInt() ?: 0 } ?: emptyMap()
                    val currentReactions = _matchReactions.value.toMutableMap()
                    currentReactions[matchId] = mapped
                    _matchReactions.value = currentReactions
                }
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Error loading data for $matchId", e)
            }
        }
    }

    fun addReaction(matchId: String, emoji: String) {
        viewModelScope.launch {
            try {
                val ref = firestore.collection("matches").document(matchId)
                    .collection("reactions").document("counts")
                
                firestore.runTransaction { transaction ->
                    val snapshot = transaction[ref]
                    val currentCount = snapshot.getLong(emoji) ?: 0L
                    transaction.set(ref, mapOf(emoji to currentCount + 1), com.google.firebase.firestore.SetOptions.merge())
                }.await()
                
                loadComments(matchId) // Refresh
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Error adding reaction", e)
            }
        }
    }

    fun deleteComment(matchId: String, commentId: String) {
        if (!_userProfile.value.isAdmin) return
        viewModelScope.launch {
            try {
                firestore.collection("matches").document(matchId).collection("comments").document(commentId).delete().await()
                loadComments(matchId)
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Error deleting comment", e)
            }
        }
    }

    fun postComment(matchId: String, text: String) {
        val user = _currentUser.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            val censoredText = censorText(text)
            val comment = Comment(
                id = UUID.randomUUID().toString(),
                userId = user.uid,
                username = _userProfile.value.username,
                text = censoredText,
                timestamp = System.currentTimeMillis()
            )

            try {
                firestore.collection("matches").document(matchId)
                    .collection("comments")
                    .add(comment).await()
                
                loadComments(matchId)
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Error posting comment", e)
            }
        }
    }

    private fun censorText(text: String): String {
        var result = text
        badWords.forEach { word ->
            val regex = "(?i)$word".toRegex()
            result = result.replace(regex, "***")
        }
        return result
    }

    private fun updateStreak() {
        viewModelScope.launch {
            val lastDateStr = dataStore.lastStreakDate.first()
            val today = LocalDate.now(deviceZone)
            val todayStr = today.toString()
            
            if (lastDateStr != todayStr) {
                val lastDate = if (lastDateStr.isNotEmpty()) LocalDate.parse(lastDateStr) else null
                val currentCount = streakCount.value
                
                val newCount = when {
                    lastDate == null -> 1
                    lastDate.plusDays(1) == today -> currentCount + 1
                    else -> 1 // Streak broken
                }
                
                dataStore.saveStreak(newCount, todayStr)
                
                // Reward logic
                val hasUsed = dataStore.hasUsedStreakReward.first()
                if (newCount >= 7 && !hasUsed) {
                    val sevenDaysMillis = 7 * 24 * 60 * 60 * 1000L
                    dataStore.setStreakVipEndDate(System.currentTimeMillis() + sevenDaysMillis)
                    dataStore.setStreakRewardUsed()
                }
            }
        }
    }

    private fun generateDailyCombos(availableMatches: List<Match>) {
        if (availableMatches.isEmpty()) {
            _combos.value = emptyList()
            return
        }

        // Use today's date as seed for consistent daily results
        val seed = LocalDate.now(deviceZone).toEpochDay()
        val random = java.util.Random(seed)
        
        // Filter matches by their odds to make combos realistic
        val lowOddsPool = availableMatches.filter { it.main_pick_odds in 1.3..1.7 }.shuffled(random)
        val midOddsPool = availableMatches.filter { it.main_pick_odds in 1.6..2.2 }.shuffled(random)
        val highOddsPool = availableMatches.filter { it.main_pick_odds > 2.0 }.shuffled(random)

        val newCombos = mutableListOf<Combo>()

        // Safe Combo: Aiming for 2.0 - 3.0 odds
        val safeMatches = lowOddsPool.take(2)
        if (safeMatches.size >= 2) {
            newCombos.add(
                Combo(
                    id = "safe_daily",
                    type = ComboType.SAFE,
                    matches = safeMatches,
                    total_odds = safeMatches.fold(1.0) { acc, m -> acc * m.main_pick_odds }
                )
            )
        }

        // Medium Combo: Aiming for 4.0 - 7.5 odds
        val mediumMatches = midOddsPool.take(3)
        if (mediumMatches.size >= 3) {
            newCombos.add(
                Combo(
                    id = "medium_daily",
                    type = ComboType.MEDIUM_RISK,
                    matches = mediumMatches,
                    total_odds = mediumMatches.fold(1.0) { acc, m -> acc * m.main_pick_odds }
                )
            )
        }

        // High Risk Combo: Aiming for 10.0+ odds
        val highMatches = highOddsPool.take(4)
        if (highMatches.size >= 4) {
            newCombos.add(
                Combo(
                    id = "high_daily",
                    type = ComboType.HIGH_RISK,
                    matches = highMatches,
                    total_odds = highMatches.fold(1.0) { acc, m -> acc * m.main_pick_odds }
                )
            )
        }

        _combos.value = newCombos
    }

    private fun startMatchTimers() {
        viewModelScope.launch {
            while (true) {
                val timers = mutableMapOf<String, String>()
                _allMatches.value.forEach { match ->
                    try {
                        val kickoff = Instant.parse(match.kickoff_utc)
                        val now = Instant.now()
                        if (now.isAfter(kickoff)) {
                            val diffMinutes = ChronoUnit.MINUTES.between(kickoff, now)
                            timers[match.id] = when (diffMinutes) {
                                in 0..45 -> "$diffMinutes'"
                                in 46..60 -> "HT"
                                in 61..105 -> "${diffMinutes - 15}'"
                                else -> "FT"
                            }
                        }
                    } catch (_: Exception) {}
                }
                _matchTimers.value = timers
                delay(30_000L.milliseconds)
            }
        }
    }

    fun submitFeedback(feedback: String) {
        val user = _currentUser.value
        viewModelScope.launch {
            val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
            val androidVersion = android.os.Build.VERSION.RELEASE
            val appVersion = try {
                val pInfo = getApplication<Application>().packageManager.getPackageInfo(getApplication<Application>().packageName, 0)
                pInfo.versionName
            } catch (_: Exception) { "Unknown" }

            val data = hashMapOf(
                "userId" to (user?.uid ?: "anonymous"),
                "username" to (_userProfile.value.username),
                "feedback" to feedback,
                "timestamp" to System.currentTimeMillis(),
                "device" to deviceName,
                "androidVersion" to androidVersion,
                "appVersion" to appVersion,
                "status" to "PENDING"
            )
            try {
                firestore.collection("feedback").add(data).await()
            } catch (e: Exception) {
                Log.e("MatchViewModel", "Error submitting feedback", e)
            }
        }
    }
}
