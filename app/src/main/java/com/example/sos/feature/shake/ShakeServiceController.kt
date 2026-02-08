package com.example.sos.feature.shake

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

object ShakeServiceController {
    fun update(context: Context, enabled: Boolean) {
        val intent = Intent(context, ShakeDetectionService::class.java)
        if (enabled) {
            ContextCompat.startForegroundService(context, intent)
        } else {
            context.stopService(intent)
        }
    }
}
