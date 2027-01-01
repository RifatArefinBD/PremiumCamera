package com.example.premiumcamera.core

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.util.Size

class DeviceCapabilities(private val context: Context) {

    private val cameraManager: CameraManager =
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    fun getAvailableCameraIds(): List<String> {
        return try {
            cameraManager.cameraIdList.toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun hasFrontCamera(): Boolean {
        return getAvailableCameraIds().any { id ->
            try {
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                facing == CameraCharacteristics.LENS_FACING_FRONT
            } catch (e: Exception) {
                false
            }
        }
    }

    fun hasOpticalZoom(): Boolean {
        return getAvailableCameraIds().size > 1
    }

    fun getMaxOpticalZoom(): Float {
        var maxZoom = 1f
        for (id in getAvailableCameraIds()) {
            try {
                val chars = cameraManager.getCameraCharacteristics(id)
                val focalLengths = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                if (focalLengths != null && focalLengths.isNotEmpty()) {
                    val maxFocal = focalLengths.maxOrNull() ?: 1f
                    val minFocal = focalLengths.minOrNull() ?: 1f
                    maxZoom = maxOf(maxZoom, maxFocal / minFocal)
                }
            } catch (e: Exception) {
                // ignore
            }
        }
        return maxZoom.coerceAtLeast(1f)
    }

    fun supportsRaw(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && try {
            getAvailableCameraIds().any { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
                caps?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW) == true
            }
        } catch (e: Exception) {
            false
        }
    }

    fun supportsDepth(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && try {
            getAvailableCameraIds().any { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
                caps?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_DEPTH_OUTPUT) == true
            }
        } catch (e: Exception) {
            false
        }
    }

    fun supportsVideoStabilization(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && try {
            getAvailableCameraIds().any { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
                caps?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_VIDEO_STABILIZATION) == true
            }
        } catch (e: Exception) {
            false
        }
    }

    fun getSupportedVideoResolutions(): List<Size> {
        return listOf(
            Size(1280, 720),
            Size(1920, 1080),
            Size(3840, 2160)
        )
    }

    fun getSupportedFrameRates(resolution: Size): List<Int> {
        return when (resolution.width) {
            3840 -> listOf(24, 30)
            1920 -> listOf(24, 30, 60)
            1280 -> listOf(24, 30, 60)
            else -> listOf(30)
        }
    }

    fun supportsSlowMotion(): Boolean {
        return getAvailableCameraIds().any { id ->
            try {
                val chars = cameraManager.getCameraCharacteristics(id)
                val fpsRanges = chars.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES)
                fpsRanges?.any { it.upper >= 120 } == true
            } catch (e: Exception) {
                false
            }
        }
    }

    fun supportsTimeLapse(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
    }

    fun hasExternalMic(): Boolean {
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    }

    fun screenDensityDpi(): Int {
        return context.resources.displayMetrics.densityDpi
    }

    fun getAvailableStorageBytes(): Long {
        return try {
            context.cacheDir.freeSpace
        } catch (e: Exception) {
            0L
        }
    }

    fun isLowEndDevice(): Boolean {
        val ramBytes = try {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val memoryInfo = android.app.ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memoryInfo)
            memoryInfo.totalMem
        } catch (e: Exception) {
            0L
        }
        return ramBytes < 3L * 1024 * 1024 * 1024
    }
}
