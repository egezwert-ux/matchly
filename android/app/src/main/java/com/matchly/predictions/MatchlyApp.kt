package com.matchly.predictions

import android.app.Application
import com.matchly.predictions.data.PredictionRepository
import com.onesignal.OneSignal
import com.onesignal.debug.LogLevel

class MatchlyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PredictionRepository.initialize(this)
        
        // OneSignal Initialization
        OneSignal.Debug.logLevel = LogLevel.VERBOSE
        OneSignal.initWithContext(this, "09a76635-b5ee-42bf-9c6a-1c05641217a4")
    }
}
