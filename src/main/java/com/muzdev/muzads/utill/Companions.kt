package com.muzdev.muzads.utill

object Companions {

    const val PRODUCT_WEEKLY = "weekly_id"
    const val PRODUCT_YEARLY = "yearly_id"
    const val PRODUCT_MONTHLY = "monthly_id"
    const val EMAIL_SUBJECT = "Universal Remote - App Feedback"
    const val SUPPORT_EMAIL = "info@dzinemedia.com"
    const val IS_RATE_US_DONE = "isRateUsDone"
    const val JUST_RATED = "JUST_RATED"

    const val IS_BILLING_PURCHASED = "isBillingPurchased"
    const val SHOW_SUBSCRIPTION = "showSubscription"
    const val COMING_FROM_SPLASH = "COMING_FROM_SPLASH"
    const val COMING_FROM_ONBOARDING = "COMING_FROM_ONBOARDING"
    const val SHOW_CONNECTING_SCREEN = "SHOW_CONNECTING_SCREEN"

    var isBillingPurchased = false
    var showSubscription = false
    var isFullScreenAdShowing = false

     const val KEY_LANG = "lang"


    var adsEnabled : Boolean = true
    var NATIVE_SPLASH : String? = ""
    var BANNER_HOME : String? = ""
    var NATIVE_HOME : String? = ""
    var LARGE_NATIVE_LANGUAGE : String? = ""
    var LARGE_NATIVE_OB1 : String? = ""
    var LARGE_NATIVE_OB2 : String? = ""
    var LARGE_NATIVE_OB3 : String? = ""
    var LARGE_NATIVE_OB4 : String? = ""
    var LARGE_NATIVE_OB5 : String? = ""
    var FULL_SCREEN_NATIVE : String? = ""

//    var SMALL_NATIVE_LANGUAGE : String? = ""
//    var SMALL_NATIVE_OB1 : String? = ""
//    var SMALL_NATIVE_OB3 : String? = ""
    var INTERSTITIAL_SPLASH : String? = ""
    var INTERSTITIAL_HOME : String? = ""

    var  FIRST_REWARDED_AD_FOR_CUT : String? = ""
    var  SECOND_REWARDED_AD_FOR_CUT : String? = ""
    var  FIRST_REWARDED_AD_FOR_MERGE : String? = ""
    var  SECOND_REWARDED_AD_FOR_MERGE : String? = ""
    var  FIRST_REWARDED_AD_FOR_CONVERTER : String? = ""
    var  SECOND_REWARDED_AD_FOR_CONVERTER : String? = ""
    var  APP_OPEN_AD: String? = ""

    var  SHOW_FIRST_REWARDED_AD_FOR_CUT : String? = ""
    var  SHOW_SECOND_REWARDED_AD_FOR_CUT : String? = ""
    var  SHOW_FIRST_REWARDED_AD_FOR_MERGE : String? = ""
    var  SHOW_SECOND_REWARDED_AD_FOR_MERGE : String? = ""
    var  SHOW_FIRST_REWARDED_AD_FOR_CONVERTER : String? = ""
    var  SHOW_SECOND_REWARDED_AD_FOR_CONVERTER : String? = ""
    var  RESULT_NATIVE_AD : String? = ""

    var SHOW_NATIVE_SPLASH: Boolean? = null
    var SHOW_BANNER_HOME: Boolean? = null

    var SHOW_LARGE_NATIVE_LANGUAGE: Boolean? = null
    var SHOW_LARGE_NATIVE_OB1: Boolean? = null
    var SHOW_LARGE_NATIVE_OB3: Boolean? = null

    var SHOW_SMALL_NATIVE_LANGUAGE: Boolean? = null
    var SHOW_SMALL_NATIVE_OB1: Boolean? = null
    var SHOW_SMALL_NATIVE_OB3: Boolean? = null

    var SHOW_INTERSTITIAL_SPLASH: Boolean? = null
    var SHOW_INTERSTITIAL_HOME: Boolean? = null

    var SHOW_REWARDED_AD: Boolean? = null
    var SHOW_APP_OPEN_AD: Boolean? = null
    var SHOW_RESULT_NATIVE_AD: Boolean? = null

    @Volatile var adsReady = false


    fun String?.remoteOrDefault(default: String): String {
        return if (this.isNullOrBlank()) default else this
    }


}