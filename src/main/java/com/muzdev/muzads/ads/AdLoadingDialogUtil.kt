package com.muzdev.muzads.ads
import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.view.Window
import android.view.WindowManager
import androidx.core.graphics.drawable.toDrawable
import com.muzdev.muzads.R

object AdLoadingDialogUtil {
    private var dialog: Dialog? = null

    fun showAdLoadingDialog(activity: Activity) {
        if (!activity.isFinishing && !activity.isDestroyed && dialog == null) {
            dialog = Dialog(activity).apply {
                requestWindowFeature(Window.FEATURE_NO_TITLE)
                setContentView(R.layout.ad_loading_dialog)
                window?.apply {
                    setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
                    setLayout(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT
                    )
                }
                setCanceledOnTouchOutside(false)
                setCancelable(false)
                show()
            }
        }
    }

    fun closeLoadingDialog() {
        try {
            dialog?.dismiss()
        } catch (e: Exception) {
        }
        dialog = null
    }
}
