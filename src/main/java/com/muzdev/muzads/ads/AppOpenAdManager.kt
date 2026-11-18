package com.muzdev.muzads.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.muzdev.muzads.extensions.showAdErrorToast
import com.muzdev.muzads.utill.Companions
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdPreloader
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.PreloadCallback
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.common.ResponseInfo


object AppOpenAdManager {
    private const val TAG = "AppOpenAdManager"
    private var isLoading = false
    private var isShowingAd = false

    fun startPreloading(
        adUnitId: String,
        context : Context,
        onLoaded: (() -> Unit)? = null,
        onFailed: (() -> Unit)? = null
    ) {
        Log.d(TAG, "startPreloading: in")

        if (adUnitId.isBlank()) {
            Log.e(TAG, "Empty App Open Ad Unit ID")
            return
        }

        // Already loading
        if (isLoading) {
            Log.d(TAG, "Preloading already in progress")
            return
        }

        // Already have an ad
        if (AppOpenAdPreloader.isAdAvailable(adUnitId)) {
            Log.d(TAG, "App Open Ad already available. Skipping preload.")
            return
        }

        isLoading = true

        val adRequest = AdRequest.Builder(adUnitId).build()
        val preloadConfig = PreloadConfiguration(adRequest)

        val callback = object : PreloadCallback {

            override fun onAdFailedToPreload(
                preloadId: String,
                adError: LoadAdError
            ) {
                super.onAdFailedToPreload(preloadId, adError)

                isLoading = false

                Log.e(TAG, "App open preload failed: ${adError.message}")
                Log.e(TAG, "Error code: ${adError.code}")
                context.showAdErrorToast(
                    "AppOpen preload failed: ${adError.message}"
                )
                onFailed?.invoke()
            }

            override fun onAdPreloaded(
                preloadId: String,
                responseInfo: ResponseInfo
            ) {
                super.onAdPreloaded(preloadId, responseInfo)

                isLoading = false

                Log.d(TAG, "App open ad preloaded successfully")
//                Log.d(TAG, "Response info: $responseInfo")

                onLoaded?.invoke()
            }
        }

        val started = AppOpenAdPreloader.start(
            adUnitId,
            preloadConfig,
            callback
        )

        Log.d(TAG, "Preloader start returned: $started")

        if (!started) {
            isLoading = false
            Log.d(TAG, "Preloader was not started; it may already be active")
        }
    }

    fun pollAndShowAd(
        activity: Activity,
        adUnitId: String,
        onFinished: () -> Unit
    ) {
        if (!Companions.adsEnabled || Companions.isBillingPurchased) {
            Log.d(TAG, "Ads disabled or user is premium; skipping App Open Ad")
            onFinished()
            return
        }
        if (
            activity.isFinishing ||
            activity.isDestroyed ||
            isShowingAd
        ) {
            if (!isShowingAd) onFinished()
            return
        }

        val ad = AppOpenAdPreloader.pollAd(adUnitId)

        if (ad == null) {
            Log.e(TAG, "App open ad is not available")
            onFinished()
            return
        }

        Log.d(TAG, "App open ad response: ${ad.getResponseInfo()}")

        isShowingAd = true
        var finished = false

        fun finishAdFlow() {
            if (finished) return
            finished = true
            isShowingAd = false
            onFinished()
        }

        ad.adEventCallback = object : AppOpenAdEventCallback {

            override fun onAdImpression() {
                Log.d(TAG, "App open ad impression recorded")
            }

            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "App open ad shown")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "App open ad dismissed")
                finishAdFlow()
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError
            ) {
                Log.e(TAG, "App open ad failed to show: $fullScreenContentError")
                finishAdFlow()
            }
        }

        try {
            ad.show(activity)
        } catch (exception: Exception) {
            Log.e(TAG, "Exception while showing app open ad", exception)
            finishAdFlow()
        }
    }

    fun clear() {
        if (isShowingAd) {
            Log.d(TAG, "Cannot clear state while an ad is showing")
            return
        }

        isLoading = false
    }
}
