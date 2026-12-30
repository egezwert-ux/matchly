package com.matchly.predictions.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.first

/**
 * Uygulamanın gelir modelini ve kilit açma kurallarını yönetir.
 * Sunucusuz (Serverless) anti-exploit sistemini içerir.
 */
class MonetizationManager(
    private val context: Context,
    private val dataStore: DataStoreManager
) {
    private val secondaryStorage = SecondaryStorageManager(context)
    private val TAG = "MonetizationManager"

    /**
     * Kullanıcının bir maçı ücretsiz açıp açamayacağına karar verir.
     */
    suspend fun canUnlockForFree(): Boolean {
        // 1. Zaman manipülasyonu kontrolü
        val lastValidTime = dataStore.lastValidTime.first()
        if (TimeValidationService.isTimeTampered(lastValidTime)) {
            Log.w(TAG, "Free pick rejected: Time tampering detected.")
            return false
        }

        // 2. Bugünün tarihi
        val currentUtcDate = TimeValidationService.getCurrentUtcDate()

        // 3. Reinstall Koruması: Hem DataStore hem fiziksel dosyadan kontrol et
        val lastDateDS = dataStore.freeUnlockDate.first()
        val lastDateFile = secondaryStorage.getLastFreeUnlockDate()

        // Eğer iki kayıt uyuşmuyorsa veya bugün zaten kullanılmışsa reddet
        if (lastDateDS == currentUtcDate || lastDateFile == currentUtcDate) {
            return false
        }

        return true
    }

    /**
     * Ücretsiz kilit açma işlemini gerçekleştirir ve tarihleri kaydeder.
     */
    suspend fun useDailyFreeUnlock(matchId: String) {
        val currentUtcDate = TimeValidationService.getCurrentUtcDate()
        val currentTimestamp = TimeValidationService.getCurrentUtcTimestamp()

        // 1. Kilitli ID listesine ekle
        val currentIds = dataStore.unlockedIds.first()
        dataStore.saveUnlockedIds(currentIds + matchId)

        // 2. Kullanılan tarihi her iki depolama birimine de yaz
        dataStore.setFreeUnlockMatch(matchId, currentUtcDate)
        secondaryStorage.saveLastFreeUnlockDate(currentUtcDate)

        // 3. Mevcut zamanı "En Son Geçerli Zaman" olarak güncelle
        dataStore.saveLastValidTime(currentTimestamp)
        
        Log.i(TAG, "Daily free pick used for: $matchId on $currentUtcDate")
    }

    /**
     * Zamanı günceller (Anti-date-manipulation için referans noktası)
     */
    suspend fun updateLastValidTime() {
        val currentTimestamp = TimeValidationService.getCurrentUtcTimestamp()
        dataStore.saveLastValidTime(currentTimestamp)
    }
}
