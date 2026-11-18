package com.muzdev.muzads.ads

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.doOnLayout
import com.muzdev.muzads.extensions.showAdErrorToast
import com.muzdev.muzads.utill.Companions
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize

object BannerAdManager {

    val TAG = "BannerAdManager"

    fun loadBanner(
        activity: Activity,
        container: FrameLayout,
        adId: String,
        onAddLoadOrFailed: (() -> Unit)? = null
    ) {
        Log.d(TAG, "loadBanner called")
        Log.d(TAG, "adsEnabled = ${Companions.adsEnabled}")
        Log.d(TAG, "adId = '$adId'")
        if (!AdsManager.canLoadAds()) return

        if (!Companions.adsEnabled || Companions.isBillingPurchased) {
            container.visibility = View.GONE
            onAddLoadOrFailed?.invoke()
            return
        }

        container.visibility = View.VISIBLE

        container.doOnLayout {
            val density = activity.resources.displayMetrics.density
            val adWidth = (container.width / density).toInt()

            if (adWidth <= 0) {
                Log.e(TAG, "Invalid banner width: $adWidth")
                onAddLoadOrFailed?.invoke()
                return@doOnLayout
            }

            Log.d(TAG, "Banner width dp = $adWidth")

            val adView = AdView(activity)

            val adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(
                activity,
                adWidth
            )

            val adRequest = BannerAdRequest.Builder(
                adId,
                adSize
            ).build()

            container.removeAllViews()
            container.addView(adView)

            adView.loadAd(
                adRequest,
                object : AdLoadCallback<BannerAd> {

                    override fun onAdLoaded(ad: BannerAd) {
                        Log.d(TAG, "Banner loaded successfully")
                        onAddLoadOrFailed?.invoke()
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.e(TAG, "Banner failed to load: $adError")
                        activity.showAdErrorToast(
                            "Banner preload failed: ${adError.message}"
                        )
                        onAddLoadOrFailed?.invoke()
                    }
                }
            )
        }
    }

    fun loadCollapsableBanner(
        activity: Activity,
        container: FrameLayout,
        adId: String,
        placement: String = "bottom",
        onAddLoaded: (() -> Unit)? = null,
        onAddFailed: (() -> Unit)? = null
    ) {
        Log.d(TAG, "loadBanner called")
        Log.d(TAG, "adsEnabled = ${Companions.adsEnabled}")
        Log.d(TAG, "adId = '$adId'")
        if (!AdsManager.canLoadAds()) return
        if (!Companions.adsEnabled || Companions.isBillingPurchased) {
            container.visibility = View.GONE
            onAddFailed?.invoke()
            return
        }

        container.visibility = View.VISIBLE

        container.doOnLayout {
            val density = activity.resources.displayMetrics.density
            val adWidth = (container.width / density).toInt()

            if (adWidth <= 0) {
                Log.e(TAG, "Invalid banner width: $adWidth")
                onAddLoaded?.invoke()
                return@doOnLayout
            }

            Log.d(TAG, "Banner width dp = $adWidth")

            val adView = AdView(activity)

            val adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(
                activity,
                adWidth
            )
            val extras = Bundle()
            extras.putString("collapsible", "bottom")

            val adRequest = BannerAdRequest.Builder(adId, adSize)
                .setGoogleExtrasBundle(extras)
                .build()

            container.removeAllViews()
            container.addView(adView)

            adView.loadAd(
                adRequest,
                object : AdLoadCallback<BannerAd> {

                    override fun onAdLoaded(ad: BannerAd) {
                        Log.d(TAG, "Banner loaded successfully")
                        Log.d(TAG, "Is collapsible: ${ad.isCollapsible()}")
                        onAddLoaded?.invoke()
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.e(TAG, "Banner failed to load: $adError")
                        activity.showAdErrorToast(
                            "CBanner failed: ${adError.message}"
                        )
                        onAddFailed?.invoke()
                    }
                }
            )
        }
    }




}