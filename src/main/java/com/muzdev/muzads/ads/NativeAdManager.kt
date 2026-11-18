package com.muzdev.muzads.ads

import android.app.Activity
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import com.muzdev.muzads.extensions.showAdErrorToast
import com.muzdev.muzads.utill.Companions
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.muzdev.muzads.databinding.FullScreenNativeBinding
import com.muzdev.muzads.databinding.LayoutLargeNativeBinding
import com.muzdev.muzads.databinding.LayoutSmallNativeAdBinding


object NativeAdManager {

    private const val TAG = "NativeAdManager"
    private var totalRequests = 0
    private var successfulLoads = 0
    private var failedLoads = 0
    private var adsShown = 0
    private var cacheHits = 0

    private fun logStats() {
        Log.d(
            TAG,
            """
        Native Ad Stats:
        Requests = $totalRequests
        Successful Loads = $successfulLoads
        Failed Loads = $failedLoads
        Ads Shown = $adsShown
        Cache Hits = $cacheHits
        """.trimIndent()
        )
    }
    private var smallNativeAd: NativeAd? = null
    private var largeNativeAd: NativeAd? = null
    private var fullScreenNativeAd: NativeAd? = null
    private var isLoadingSmall = false
    private var isLoadingLarge = false
    private var isLoadingFullScreen = false
    private var smallLoadStartedAt = 0L
    private const val LOAD_TIMEOUT_MS = 15_000L


    fun loadAndShowSmallNative(
        activity: Activity,
        adId: String,
        container: FrameLayout,
        onLoaded: (() -> Unit)? = null,
        onFailed: (() -> Unit)? = null
    ) {

        if (Companions.isBillingPurchased || !Companions.adsEnabled) {
            Log.e(
                TAG,
                "isBillingPurchased ${Companions.isBillingPurchased} || adsEnabled ${Companions.adsEnabled}",
            )
            onFailed?.invoke()
            return
        }
        if (isLoadingSmall) return

        isLoadingSmall = true

        val adRequest = NativeAdRequest
            .Builder(adId, listOf(NativeAd.NativeAdType.NATIVE))
            .build()


        val adCallback = object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                activity.runOnUiThread {
                    if (activity.isFinishing || activity.isDestroyed) {
                        nativeAd.destroy()
                        isLoadingSmall = false
                        onFailed?.invoke()
                        return@runOnUiThread
                    }

                    try {
                        val binding = LayoutSmallNativeAdBinding.inflate(
                            activity.layoutInflater,
                            container,
                            false
                        )

                        populateSmallNativeAd(nativeAd, binding)

                        container.removeAllViews()
                        container.addView(binding.root)

                        smallNativeAd?.destroy()
                        smallNativeAd = nativeAd

                        Log.d(TAG, "Native ad loaded and displayed")
                        onLoaded?.invoke()

                    } catch (e: Exception) {
                        nativeAd.destroy()
                        Log.e(TAG, "Failed to display native ad", e)
                        onFailed?.invoke()
                    } finally {
                        isLoadingSmall = false
                    }
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.d(TAG, "onAdFailedToLoad")
                Log.e(TAG, adError.message)

                isLoadingSmall = false
                onFailed?.invoke()

            }
        }


        NativeAdLoader.load(adRequest, adCallback)

    }

    fun preloadSmallNative(
        activity: Activity,
        adId: String,
        onLoaded: (() -> Unit)? = null,
        onFailed: (() -> Unit)? = null
    ) {
        Log.d(TAG, "adsEnabled :  = ${Companions.adsEnabled}")
        Log.d(TAG, "preloadSmallNative:isBillingPurchased = ${Companions.isBillingPurchased} ")
        if (!AdsManager.canLoadAds()) return
        if (!Companions.adsEnabled || Companions.isBillingPurchased) {
            onFailed?.invoke()
            return
        }

        if (isLoadingSmall || smallNativeAd != null) {
            Log.d(TAG, "preloadSmallNative: already loading or ad already cached")
            return
        }

        isLoadingSmall = true

        val request = NativeAdRequest.Builder(
            adId,
            listOf(NativeAd.NativeAdType.NATIVE)
        ).build()

        val callback = object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                activity.runOnUiThread {
                    isLoadingSmall = false

                    smallNativeAd?.destroy()
                    smallNativeAd = nativeAd

                    Log.d(TAG, "Native ad preloaded successfully")
                    onLoaded?.invoke()
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                activity.runOnUiThread {
                    isLoadingSmall = false
                    Log.e(TAG, "Native ad preload failed: ${adError.message}")

                    activity.showAdErrorToast(
                        "SNative preload failed: ${adError.message}"
                    )
                    onFailed?.invoke()
                }
            }
        }

        NativeAdLoader.load(request, callback)

    }

    fun showPreloadSmallNative(
        activity: Activity,
        container: FrameLayout,
        onAdShown: (() -> Unit)? = null,
        onAdFailed: (() -> Unit)? = null
    ) {

        if (!AdsManager.canLoadAds()) return

        if (!Companions.adsEnabled || Companions.isBillingPurchased) {
            onAdFailed?.invoke()
            return
        }

        val ad = smallNativeAd

        if (ad == null) {
            Log.d(TAG, "No preloaded native ad")
            onAdFailed?.invoke()
            return
        }

        smallNativeAd = null
        logNativeAdAssets(ad)

        val binding = LayoutSmallNativeAdBinding.inflate(activity.layoutInflater)

        populateSmallNativeAd(ad, binding)

        container.removeAllViews()
        container.addView(binding.root)

        onAdShown?.invoke()
    }

    private fun populateSmallNativeAd(
        ad: NativeAd,
        binding: LayoutSmallNativeAdBinding
    ) {

        val adView = binding.nativeAdView
        adView.headlineView = binding.adHeadline
        adView.bodyView = binding.adBody
        adView.callToActionView = binding.adCallToAction
        adView.iconView = binding.adAppIcon

        binding.adHeadline.text = ad.headline

        if (ad.body == null) {
            binding.adBody.visibility = View.GONE
        } else {
            binding.adBody.visibility = View.VISIBLE
            binding.adBody.text = ad.body
        }

        if (ad.callToAction == null) {
            binding.adCallToAction.visibility = View.GONE
        } else {
            binding.adCallToAction.visibility = View.VISIBLE
            binding.adCallToAction.text = ad.callToAction
        }

        if (ad.icon == null) {
            binding.adAppIcon.visibility = View.INVISIBLE
        } else {
            binding.adAppIcon.visibility = View.VISIBLE
            binding.adAppIcon.setImageDrawable(ad.icon!!.drawable)
        }

        adView.mediaView?.mediaContent = ad.mediaContent

        adView.registerNativeAd(ad, null)
    }


    //                                        ############################## Large Native ############################

    fun preloadLargeNative(
        activity: Activity,
        adId: String,
        fromWhere: String = "",
        onLoaded: (() -> Unit)? = null,
        onFailed: (() -> Unit)? = null
    ) {

        Log.d(TAG, "preloadLargeNative: in")
        if (!AdsManager.canLoadAds()) return

        if (Companions.isBillingPurchased || !Companions.adsEnabled){
            Log.e(TAG, "isBillingPurchased ${Companions.isBillingPurchased} || adsEnabled ${Companions.adsEnabled}", )
            onFailed?.invoke()
            return
        }

        if (largeNativeAd != null) {
            Log.d(TAG, "Large native already cached: $fromWhere")
            onLoaded?.invoke()
            return
        }

        if (isLoadingLarge) {
            Log.d(TAG, "Large native already loading: $fromWhere")
            return
        }

        isLoadingLarge = true

        val request = NativeAdRequest.Builder(
            adId,
            listOf(NativeAd.NativeAdType.NATIVE)
        ).build()

        val callback = object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                activity.runOnUiThread {
                    isLoadingLarge = false

                    largeNativeAd?.destroy()
                    largeNativeAd = nativeAd

                    Log.d(TAG, "Native ad large preloaded successfully")
                    onLoaded?.invoke()
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                activity.runOnUiThread {
                    isLoadingLarge = false
                    Log.e(TAG, "Native ad large preload failed: ${adError.message}")
                    activity.showAdErrorToast(
                        "LNative preload failed: ${adError.message}"
                    )
                    onFailed?.invoke()
                }
            }
        }

        NativeAdLoader.load(request, callback)

    }

    fun showPreloadLargeNative(
        activity: Activity,
        container: FrameLayout,
        onAdShown: (() -> Unit)? = null,
        onAdFailed: (() -> Unit)? = null,
    ) {
        if (!AdsManager.canLoadAds()) return

        if (Companions.isBillingPurchased || !Companions.adsEnabled){
            Log.e(TAG, "isBillingPurchased ${Companions.isBillingPurchased} || adsEnabled ${Companions.adsEnabled}", )
            onAdFailed?.invoke()
            return
        }

        val ad = largeNativeAd

        if (ad == null) {
            Log.d(TAG, "No preloaded native ad")
            onAdFailed?.invoke()
            return
        }

        largeNativeAd = null

        val binding = LayoutLargeNativeBinding.inflate(activity.layoutInflater)

        populateLargeNativeAd(ad, binding)

        container.removeAllViews()
        container.addView(binding.root)

        onAdShown?.invoke()
    }

    private fun populateLargeNativeAd(
        ad: NativeAd,
        binding: LayoutLargeNativeBinding,
    ) {

        val adView = binding.nativeAdView

        adView.headlineView = binding.adHeadline
        adView.bodyView = binding.adBody
        adView.callToActionView = binding.adCallToAction
        adView.iconView = binding.adAppIcon


        binding.adHeadline.text = ad.headline

        if (ad.body == null) {
            binding.adBody.visibility = View.GONE
        } else {
            binding.adBody.visibility = View.VISIBLE
            binding.adBody.text = ad.body
        }

        if (ad.callToAction == null) {
            binding.adCallToAction.visibility = View.GONE
        } else {
            binding.adCallToAction.visibility = View.VISIBLE
            binding.adCallToAction.text = ad.callToAction
        }

        adView.mediaView?.mediaContent = ad.mediaContent

        adView.registerNativeAd(ad,binding.adMedia)
    }

//                                           ############################# Full Screen Native ############################


    fun preloadFullScreenNative(
        activity: Activity,
        adId: String,
        onLoaded: (() -> Unit)? = null,
        onFailed: (() -> Unit)? = null
    ) {
        if (!AdsManager.canLoadAds()) return

        if (Companions.isBillingPurchased || !Companions.adsEnabled){
            Log.e(TAG, "isBillingPurchased ${Companions.isBillingPurchased} || adsEnabled ${Companions.adsEnabled}", )
            onFailed?.invoke()
            return
        }

        if (isLoadingFullScreen || fullScreenNativeAd != null) {
            Log.d(TAG, "preloadFullScreenNative: already loading or ad already cached")
            return
        }

        isLoadingFullScreen = true

        val request = NativeAdRequest.Builder(
            adId,
            listOf(NativeAd.NativeAdType.NATIVE)
        ).build()

        val callback = object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                activity.runOnUiThread {
                    isLoadingFullScreen = false

                    fullScreenNativeAd?.destroy()
                    fullScreenNativeAd = nativeAd

                    Log.d(TAG, "Native ad fullScreen preloaded successfully")
                    onLoaded?.invoke()
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                activity.runOnUiThread {
                    isLoadingFullScreen = false
                    Log.e(TAG, "Native ad fullScreen preload failed: ${adError.message}")
                    activity.showAdErrorToast(
                        "FSNative preload failed: ${adError.message}"
                    )
                    onFailed?.invoke()
                }
            }
        }

        NativeAdLoader.load(request, callback)

    }

    fun showPreloadFullScreenNative(
        activity: Activity,
        container: FrameLayout,
        onAdShown: (() -> Unit)? = null,
        onAdFailed: (() -> Unit)? = null,
        btnClosedClicked : (()-> Unit)? = null
    ) {
        if (!AdsManager.canLoadAds()) return

        if (Companions.isBillingPurchased || !Companions.adsEnabled){
            Log.e(TAG, "isBillingPurchased ${Companions.isBillingPurchased} || adsEnabled ${Companions.adsEnabled}", )
            onAdFailed?.invoke()
            return
        }

        val ad = fullScreenNativeAd

        if (ad == null) {
            Log.d(TAG, "No preloaded native ad")
            onAdFailed?.invoke()
            return
        }
        fullScreenNativeAd  = null

        val binding = FullScreenNativeBinding.inflate(activity.layoutInflater)

        populateFullScreenNativeAd(ad, binding){
            btnClosedClicked?.invoke()
        }

        container.removeAllViews()
        container.addView(binding.root)

        onAdShown?.invoke()
    }



    private fun populateFullScreenNativeAd(
        ad: NativeAd,
        binding: FullScreenNativeBinding,
        btnClosedClicked : (()-> Unit)? = null
    ) {

        val adView = binding.nativeAdView

        adView.headlineView = binding.adHeadline
        adView.bodyView = binding.adBody
        adView.callToActionView = binding.adCallToAction


        binding.adHeadline.text = ad.headline

        if (ad.body == null) {
            binding.adBody.visibility = View.GONE
        } else {
            binding.adBody.visibility = View.VISIBLE
            binding.adBody.text = ad.body
        }

        if (ad.callToAction == null) {
            binding.adCallToAction.visibility = View.GONE
        } else {
            binding.adCallToAction.visibility = View.VISIBLE
            binding.adCallToAction.text = ad.callToAction
        }

        binding.adClose.setOnClickListener {
            btnClosedClicked?.invoke()
        }
        adView.mediaView?.mediaContent = ad.mediaContent

        adView.registerNativeAd(ad,binding.adMedia)
    }


    private fun logNativeAdAssets(ad: NativeAd) {
        Log.d(TAG, "===== Native Ad Assets =====")
        Log.d(TAG, "Headline: ${ad.headline}")
        Log.d(TAG, "Body: ${ad.body}")
        Log.d(TAG, "Call To Action: ${ad.callToAction}")
        Log.d(TAG, "Advertiser: ${ad.advertiser}")
        Log.d(TAG, "Store: ${ad.store}")
        Log.d(TAG, "Price: ${ad.price}")
        Log.d(TAG, "Rating: ${ad.starRating}")
        Log.d(TAG, "Icon available: ${ad.icon != null}")
        Log.d(TAG, "Images count: ${ad.image}")
        Log.d(TAG, "Media content available: ${ad.mediaContent != null}")
        Log.d(TAG, "Has video content: ${ad.mediaContent.hasVideoContent}")
        Log.d(TAG, "============================")
    }

    fun destroy() {
        smallNativeAd?.destroy()
        smallNativeAd = null
        largeNativeAd?.destroy()
        fullScreenNativeAd?.destroy()
        largeNativeAd = null
        isLoadingLarge = false
        isLoadingSmall = false
        isLoadingFullScreen = false
    }

    fun isLoadingLarge() = isLoadingLarge
    fun isLoadingSmall() = isLoadingSmall
    fun isLoadingFullScreen() = isLoadingFullScreen

    fun hasAd() = smallNativeAd != null
}