package com.example.sos.ui.countdown

import android.content.Context
import android.content.Intent
import java.util.concurrent.atomic.AtomicBoolean

object CountdownCoordinator {
    private val active = AtomicBoolean(false)

    fun requestLaunch(context: Context) {
        if (!active.compareAndSet(false, true)) return
        val intent = Intent(context, CountdownActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        context.startActivity(intent)
    }

    fun reset() {
        active.set(false)
    }
}
