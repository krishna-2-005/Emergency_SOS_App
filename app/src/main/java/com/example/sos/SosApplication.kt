package com.example.sos

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.example.sos.data.contact.EmergencyContactRepository
import com.example.sos.data.contact.SosDatabase
import com.example.sos.data.settings.EmergencySettingsRepository
import com.example.sos.feature.power.PowerButtonReceiver

class SosApplication : Application() {
    val database by lazy { SosDatabase.build(this) }
    val contactRepository by lazy { EmergencyContactRepository(database.emergencyContactDao()) }
    val settingsRepository by lazy { EmergencySettingsRepository(this) }

    private val powerButtonReceiver = PowerButtonReceiver()
    private var receiverRegistered = false

    override fun onCreate() {
        super.onCreate()
        registerPowerButtonReceiver()
    }

    private fun registerPowerButtonReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(powerButtonReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(powerButtonReceiver, filter)
        }
        receiverRegistered = true
    }

    override fun onTerminate() {
        super.onTerminate()
        if (receiverRegistered) {
            unregisterReceiver(powerButtonReceiver)
            receiverRegistered = false
        }
    }
}
