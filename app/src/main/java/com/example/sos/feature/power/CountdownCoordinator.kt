package com.example.sos.feature.power

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.example.sos.ui.countdown.CountdownActivity
import java.util.concurrent.atomic.AtomicBoolean

object CountdownCoordinator {
    private val isLaunching = AtomicBoolean(false)

    fun requestLaunch(context: Context) {
        if (!isLaunching.compareAndSet(false, true)) {
            return
        }

        val appContext = context.applicationContext
        Handler(Looper.getMainLooper()).post {
            val intent = Intent(appContext, CountdownActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            appContext.startActivity(intent)
        }
    }

    fun reset() {
        isLaunching.set(false)
    }
}
