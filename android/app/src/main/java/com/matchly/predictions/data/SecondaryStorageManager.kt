package com.matchly.predictions.data

import android.content.Context
import java.io.File

/**
 * Reinstall (Sil-Yükle) manipülasyonunu engellemek için 
 * DataStore dışındaki fiziksel dosyada veri saklar.
 */
class SecondaryStorageManager(context: Context) {
    private val storageFile = File(context.filesDir, "sys_config_secure.bin")

    fun saveLastFreeUnlockDate(date: String) {
        try {
            storageFile.writeText(date)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getLastFreeUnlockDate(): String {
        return if (storageFile.exists()) {
            storageFile.readText()
        } else ""
    }
}
