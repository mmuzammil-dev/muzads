package com.muzdev.muzads.ads

import android.app.Activity
import android.util.Log
import com.muzdev.muzads.utill.Companions
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdPreloader


object RewardedAdManager {
    private const val TAG = "RewardedAdManager"
    private val started = mutableSetOf<String>()

    private fun adsOff() = !Companions.adsEnabled || Companions.isBillingPurchased

    fun preload(adUnitId: String?) {
        if (!AdsManager.canLoadAds() || adUnitId.isNullOrBlank()|| adsOff()) return
        if (!started.add(adUnitId)) return
        Log.d(TAG, "Starting preloader, unit=$adUnitId")
        RewardedAdPreloader.start(
            adUnitId,
            PreloadConfiguration(AdRequest.Builder(adUnitId).build())
        )
    }

    fun isReady(adUnitId: String): Boolean =
        !adsOff() && RewardedAdPreloader.isAdAvailable(adUnitId)

    fun show(
        activity: Activity,
        adUnitId: String,
        onRewardEarned: () -> Unit,
        onDismissed: () -> Unit,
        onFailed: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) return
        if (adsOff()) { onFailed(); return }

        val ad = RewardedAdPreloader.pollAd(adUnitId)
        if (ad == null) {
            Log.d(TAG, "No ad available for $adUnitId")
            onFailed()
            return
        }

        ad.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Shown: $adUnitId")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Dismissed: $adUnitId")
                activity.runOnUiThread { onDismissed() }
            }

            override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                Log.e(TAG, "Show failed: ${error.message}")
                activity.runOnUiThread { onFailed() }
            }
        }

        ad.show(activity) {
            Log.d(TAG, "Reward earned: $adUnitId")
            activity.runOnUiThread { onRewardEarned() }
        }
    }
}