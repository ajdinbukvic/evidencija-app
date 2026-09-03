package ba.evidencija.app.utils

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.os.Looper
import kotlin.system.exitProcess

object AppRestartHelper {

    fun restart(
        activity: Activity
    ) {

        val intent =
            activity
                .packageManager
                .getLaunchIntentForPackage(
                    activity.packageName
                )
                ?: run {
                    activity.finishAffinity()
                    return
                }

        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        )


        activity.startActivity(intent)


        activity.finishAffinity()

        Handler(
            Looper.getMainLooper()
        ).postDelayed({

            exitProcess(0)

        }, 300)
    }
}