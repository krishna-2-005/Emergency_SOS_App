package com.example.sos.feature.flashlight

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object FlashlightBlinker {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null
    private var cachedCameraId: String? = null
    private val mutex = Mutex()
    private val _isBlinking = MutableStateFlow(false)
    val isBlinking: StateFlow<Boolean> = _isBlinking

    fun start(context: Context, blinkIntervalMillis: Long = 400L) {
        if (_isBlinking.value) return
        if (!hasPermission(context)) return
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cachedCameraId ?: findFlashCameraId(cameraManager)
        if (cameraId == null) {
            stop(context)
            return
        }
        cachedCameraId = cameraId
        job = scope.launch {
            _isBlinking.value = true
            try {
                while (isActive) {
                    mutex.withLock { cameraManager.setTorchMode(cameraId, true) }
                    delay(blinkIntervalMillis)
                    mutex.withLock { cameraManager.setTorchMode(cameraId, false) }
                    delay(blinkIntervalMillis)
                }
            } finally {
                mutex.withLock { cameraManager.setTorchMode(cameraId, false) }
                _isBlinking.value = false
            }
        }
    }

    fun stop(context: Context) {
        job?.cancel()
        job = null
        if (!hasPermission(context)) {
            _isBlinking.value = false
            return
        }
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cachedCameraId?.let { id ->
            scope.launch {
                try {
                    mutex.withLock { cameraManager.setTorchMode(id, false) }
                } catch (_: Exception) {
                } finally {
                    _isBlinking.value = false
                }
            }
        } ?: run {
            _isBlinking.value = false
        }
    }

    private fun findFlashCameraId(cameraManager: CameraManager): String? = cameraManager.cameraIdList.firstOrNull { id ->
        try {
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } catch (_: Exception) {
            false
        }
    }

    private fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}
