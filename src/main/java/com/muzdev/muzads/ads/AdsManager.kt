package com.muzdev.muzads.ads

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import com.muzdev.muzads.utill.Companions
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig

object AdsManager {

    @RequiresPermission(Manifest.permission.INTERNET)
    fun initialize(applicationId: String, context: Context, onDone: () -> Unit = {}) {
        MobileAds.initialize(
            context,
            InitializationConfig.Builder(applicationId).build()
        ) { onDone() }
    }

    fun canLoadAds(): Boolean =
//        Companions.adsReady &&
//                ConsentManager.canRequestAds() &&
                Companions.adsEnabled &&
                !Companions.isBillingPurchased

}