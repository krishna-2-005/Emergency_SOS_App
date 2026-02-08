package com.example.sos.feature.power

import android.content.Context
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

object PowerButtonWatcher {
    private const val TRIGGER_THRESHOLD = 4
    private const val WINDOW_MS = 1_500L

    private val toggleCount = AtomicInteger(0)
    private val firstToggleAt = AtomicLong(0L)

    fun onScreenToggle(context: Context) {
        val now = SystemClock.elapsedRealtime()
        val first = firstToggleAt.get()
        if (first == 0L || now - first > WINDOW_MS) {
            firstToggleAt.set(now)
            toggleCount.set(1)
            return
        }

        val count = toggleCount.incrementAndGet()
        if (count >= TRIGGER_THRESHOLD) {
            reset()
            CountdownCoordinator.requestLaunch(context)
        }
    }

    fun reset() {
        toggleCount.set(0)
        firstToggleAt.set(0L)
    }
}
