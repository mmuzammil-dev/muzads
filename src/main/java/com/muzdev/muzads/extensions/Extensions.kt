package com.muzdev.muzads.extensions

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.content.edit

private const val DEV_MODE_PREF = "dev_mode"
private const val SHOW_AD_ERROR = "show_ad_error"


fun Context.setShowAdError(enabled: Boolean) {
    getSharedPreferences(DEV_MODE_PREF, Context.MODE_PRIVATE)
        .edit {
            putBoolean(SHOW_AD_ERROR, enabled)
        }
}

fun Context.shouldShowAdError(): Boolean {
    val value = getSharedPreferences(DEV_MODE_PREF, Context.MODE_PRIVATE)
        .getBoolean(SHOW_AD_ERROR, false)

    Log.d("DevMode", "Show Ad Error Enabled: $value")
    return value
}


fun Context.showAdErrorToast(message: String) {
    if (shouldShowAdError()) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(
                applicationContext,
                message,
                Toast.LENGTH_LONG
            ).show()
        }
    }
}