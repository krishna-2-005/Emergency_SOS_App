package com.example.sos.feature.shake

import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import com.example.sos.feature.notification.SosNotificationManager
import com.example.sos.feature.sos.SosActionReceiver
import kotlin.math.sqrt

class ShakeDetectionService : Service(), SensorEventListener {
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var lastShakeTimestamp = 0L

    override fun onCreate() {
        super.onCreate()
        SosNotificationManager.ensureChannels(this)
        val notification = SosNotificationManager.buildServiceNotification(
            this,
            getString(com.example.sos.R.string.shake_detection_running)
        )
        startForeground(201, notification)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.also { sensor ->
            sensorManager?.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)
        val now = System.currentTimeMillis()
        if (gForce > SHAKE_THRESHOLD && now - lastShakeTimestamp > SHAKE_INTERVAL_MS) {
            lastShakeTimestamp = now
            val intent = Intent(this, SosActionReceiver::class.java).apply {
                action = SosActionReceiver.ACTION_TRIGGER_SOS
            }
            sendBroadcast(intent)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val SHAKE_THRESHOLD = 2.7f
        private const val SHAKE_INTERVAL_MS = 1500L
    }
}
