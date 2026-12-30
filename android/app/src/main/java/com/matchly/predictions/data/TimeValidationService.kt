package com.matchly.predictions.data

import android.util.Log
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

object TimeValidationService {
    private const val TAG = "TimeValidation"

    /**
     * Kullanıcının cihaz saatini geri alıp almadığını kontrol eder.
     * @param lastValidUtcTime En son kaydedilen geçerli zaman (Unix Epoch)
     * @return true eğer saat manipülasyonu tespit edildiyse
     */
    fun isTimeTampered(lastValidUtcTime: Long): Boolean {
        val currentUtc = Instant.now().epochSecond
        
        if (currentUtc < lastValidUtcTime) {
            Log.e(TAG, "TIME TAMPER DETECTED: Current time ($currentUtc) is behind last saved time ($lastValidUtcTime)")
            return true
        }
        return false
    }

    fun getCurrentUtcDate(): String {
        return LocalDate.now(ZoneOffset.UTC).toString() // Format: yyyy-MM-dd
    }

    fun getCurrentUtcTimestamp(): Long {
        return Instant.now().epochSecond
    }
}
