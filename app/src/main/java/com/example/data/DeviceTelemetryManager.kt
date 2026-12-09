package com.example.data

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.PowerManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class DeviceTelemetryManager(context: Context) {
    private val appContext = context.applicationContext
    private val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
    private val cameraManager = appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val torchCameraId: String? by lazy {
        runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun readSnapshot(torchOn: Boolean = false): DeviceTelemetry {
        val batteryIntent = appContext.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        return buildTelemetry(batteryIntent, torchOn)
    }

    fun observeTelemetry(isTorchOnProvider: () -> Boolean): Flow<DeviceTelemetry> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val batteryIntent = if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                    intent
                } else {
                    appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                }
                trySend(buildTelemetry(batteryIntent, isTorchOnProvider()))
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        ContextCompat.registerReceiver(
            appContext,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        // Initial emission
        trySend(readSnapshot(isTorchOnProvider()))

        awaitClose {
            runCatching { appContext.unregisterReceiver(receiver) }
        }
    }

    fun toggleTorch(enable: Boolean): Boolean {
        val id = torchCameraId ?: return false
        return runCatching {
            cameraManager?.setTorchMode(id, enable)
            true
        }.getOrDefault(false)
    }

    fun trimMemorySnapshot(): DeviceTelemetry {
        System.gc()
        return readSnapshot()
    }

    private fun buildTelemetry(batteryIntent: Intent?, torchOn: Boolean): DeviceTelemetry {
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).toInt().coerceIn(0, 100)
        } else {
            85
        }

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 310) ?: 310
        val tempC = rawTemp / 10f

        val systemSaver = powerManager?.isPowerSaveMode == true

        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val availMb = (memInfo.availMem / (1024L * 1024L)).toInt().coerceAtLeast(0)
        val totalMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1)
        val isLowRam = activityManager?.isLowRamDevice == true || totalMb <= 2300

        return DeviceTelemetry(
            batteryPercent = percent,
            isCharging = isCharging,
            batteryTempC = tempC,
            systemPowerSaveActive = systemSaver,
            availRamMb = availMb,
            totalRamMb = totalMb,
            lowRamDevice = isLowRam,
            torchAvailable = torchCameraId != null,
            torchOn = torchOn
        )
    }
}
