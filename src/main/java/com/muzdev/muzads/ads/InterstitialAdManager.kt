package com.muzdev.muzads.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.muzdev.muzads.extensions.showAdErrorToast
import com.muzdev.muzads.utill.Companions
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.PreloadCallback
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.common.ResponseInfo
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
object InterstitialAdManager {
    private const val TAG = "InterstitialAdManager"
    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false

    fun startPreloading(
        adUnitId: String,
        context: Context,
        onLoaded: (() -> Unit)? = null,
        onFailed: (() -> Unit)? = null
    ) {
        Log.d(TAG, "Starting interstitial ad preload...")
        Log.d(TAG, "Ad Unit ID: $adUnitId")

        if (!AdsManager.canLoadAds()) return

        var delivered = false
        fun deliver(success: Boolean) {
            Log.d(TAG, "deliver: in")
            if (delivered) return
            delivered = true
            isLoading = false
            destroyPreloader(adUnitId)
            if (success) onLoaded?.invoke() else onFailed?.invoke()
        }

        try {
            isLoading = true

            val adRequest = AdRequest.Builder(adUnitId).build()
            val preloadConfig = PreloadConfiguration(adRequest)

            val callback = object : PreloadCallback {

                override fun onAdPreloaded(preloadId: String, responseInfo: ResponseInfo) {
                    super.onAdPreloaded(preloadId, responseInfo)

                    if (delivered) return
                    Log.d(TAG, "interstitial ad preloaded: $preloadId")

                    val ad = InterstitialAdPreloader.pollAd(preloadId)
                    interstitialAd = ad

                    if (ad != null) {
                        Log.d(TAG, "interstitialAd cached successfully")
                    } else {
                        Log.e(TAG, "Preload callback fired but pollAd returned null")
                    }

                    deliver(success = ad != null)
                }

                override fun onAdFailedToPreload(
                    preloadId: String,
                    adError: LoadAdError
                ) {
                    super.onAdFailedToPreload(preloadId, adError)

                    interstitialAd = null

                    Log.e(TAG, "Interstitial preload failed")
                    Log.e(TAG, "Code: ${adError.code}")
                    Log.e(TAG, "Message: ${adError.message}")

                    context.showAdErrorToast(
                        "Inter preload failed: ${adError.message}"
                    )

                    deliver(success = false)
                }
            }

            val started = InterstitialAdPreloader.start(
                adUnitId,
                preloadConfig,
                callback
            )

            Log.d(TAG, "Preloaded start() returned: $started")

            if (!started) deliver(success = false)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to start ad preloading", e)
            deliver(success = false)
        }
    }

    fun pollAndShowAd(
        activity: Activity,
        adUnitId: String,
        onFinished: () -> Unit
    ) {
        if (!AdsManager.canLoadAds()) return

        if (activity.isFinishing || activity.isDestroyed) {
            onFinished()
            return
        }

        val ad = interstitialAd ?: InterstitialAdPreloader.pollAd(adUnitId)
        interstitialAd = null

        if (ad == null) {
            Log.w(TAG, "No preloaded ad available")
            onFinished()
            return
        }

        ad.adEventCallback = object : InterstitialAdEventCallback {

            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Ad displayed successfully")
                Companions.isFullScreenAdShowing = true
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Ad dismissed")
                Companions.isFullScreenAdShowing = false
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError
            ) {
                Log.e(TAG, "Ad failed: ${fullScreenContentError.message}")
                Companions.isFullScreenAdShowing = false
                onFinished()
            }

        }

        Log.d(TAG, "Calling ad.show()")
        ad.show(activity)
    }

    fun destroyPreloader(adUnitId: String) {
        try {
            InterstitialAdPreloader.destroy(adUnitId)
        } catch (e: Exception) {
            Log.w(TAG, "destroyPreloader failed", e)
        }
    }

    fun clear() {
        interstitialAd = null
        isLoading = false
    }

    fun isAdAvailable(adUnitId: String): Boolean {
        val isAdAvailable = InterstitialAdPreloader.isAdAvailable(adUnitId)
        Log.d(TAG, "isAdAvailable: $isAdAvailable")
        return isAdAvailable
    }

}

