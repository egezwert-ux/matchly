package com.matchly.predictions.ads

import android.app.Activity
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.startapp.sdk.ads.banner.Banner
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.StartAppSDK
import com.startapp.sdk.adsbase.adlisteners.AdDisplayListener
import com.startapp.sdk.adsbase.adlisteners.AdEventListener
import com.startapp.sdk.adsbase.adlisteners.VideoListener

class AdManager(private val activity: Activity) {

    private val tag = "AdManager"
    private val startAppId = "203298867"
    private val admobRewardedId = "ca-app-pub-3940256099942544/5224354917" // Sample ID
    
    private var rewardedAd: RewardedAd? = null
    private var isLoading = false

    init {
        initializeSDK()
    }

    private fun initializeSDK() {
        Log.d(tag, "### SDK INITIALIZATION... ###")
        
        StartAppSDK.init(activity, startAppId, false)
        StartAppSDK.setTestAdsEnabled(false)
        StartAppAd.disableSplash()

        loadRewardedAd()
    }

    fun loadRewardedAd() {
        if (isLoading || rewardedAd != null) return
        
        isLoading = true
        Log.d(tag, "### ADMOB LOADING REWARDED... ###")
        
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(activity, admobRewardedId, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.e(tag, "### ADMOB LOAD FAILED: ${adError.message} ###")
                rewardedAd = null
                isLoading = false
            }

            override fun onAdLoaded(ad: RewardedAd) {
                Log.d(tag, "### ADMOB REWARDED LOADED ###")
                rewardedAd = ad
                isLoading = false
            }
        })
    }

    fun showRewardedAd(onRewardEarned: () -> Unit) {
        val ad = rewardedAd
        if (ad != null) {
            ad.show(activity) { rewardItem ->
                Log.d(tag, "### REWARD EARNED: ${rewardItem.amount} ${rewardItem.type} ###")
                onRewardEarned()
            }
            rewardedAd = null // Reset after showing
            loadRewardedAd() // Preload next
        } else {
            Log.e(tag, "### AD NOT READY ###")
            loadRewardedAd()
            // Do NOT give reward if ad is not ready, as per instructions
        }
    }

    fun showRewardedAdIfAllowed(isVip: Boolean, onRewardEarned: () -> Unit) {
        if (isVip) {
            onRewardEarned()
            return
        }
        showRewardedAd(onRewardEarned)
    }

    fun getBannerView(): View {
        val banner = Banner(activity)
        banner.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        banner.loadAd()
        return banner
    }
}
