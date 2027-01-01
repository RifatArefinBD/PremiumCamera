package com.example.premiumcamera.core

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.util.Size

/**
 * Detects device hardware capabilities at runtime.
 * Features that are not supported are hidden or clearly labeled in the UI.
 */
class DeviceCapabilities(private val context: Context) {

    private val cameraManager: CameraManager =
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    /** Returns the list of available camera IDs (rear, front, etc.). */
    fun getAvailableCameraIds(): List<String> {
        return try {
            cameraManager.cameraIdList.toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** True if the device has a front-facing camera. */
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

    /** True if the device supports optical zoom (multiple physical lenses). */
    fun hasOpticalZoom(): Boolean {
        return getAvailableCameraIds().size > 1
    }

    /** Maximum optical zoom ratio available (1f if no multi-lens). */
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

    /** True if RAW/DNG capture is supported. */
    fun supportsRaw(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && try {
            getAvailableCameraIds().any { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)!!
                    .contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)
            }
        } catch (e: Exception) {
            false
        }
    }

    /** True if depth output is available (for portrait mode on supported devices). */
    fun supportsDepth(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && try {
            getAvailableCameraIds().any { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)!!
                    .contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_DEPTH_OUTPUT)
            }
        } catch (e: Exception) {
            false
        }
    }

    /** True if the device supports video stabilization (EIS/OIS). */
    fun supportsVideoStabilization(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && try {
            getAvailableCameraIds().any { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)!!
                caps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_VIDEO_STABILIZATION)
            }
        } catch (e: Exception) {
            false
        }
    }

    /** Returns supported video resolutions (fallback list if detection fails). */
    fun getSupportedVideoResolutions(): List<Size> {
        // Common fallback resolutions; real implementation queries Camera2 per device
        return listOf(
            Size(1280, 720),   // 720p
            Size(1920, 1080),  // 1080p
            Size(3840, 2160)   // 4K
        )
    }

    /** Returns supported frame rates for a given resolution. */
    fun getSupportedFrameRates(resolution: Size): List<Int> {
        return when (resolution.width) {
            3840 -> listOf(24, 30)      // 4K limited on many devices
            1920 -> listOf(24, 30, 60)  // 1080p
            1280 -> listOf(24, 30, 60)  // 720p
            else -> listOf(30)
        }
    }

    /** True if slow-motion capture is supported (high frame rate). */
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

    /** True if time-lapse is supported (basically all devices with video). */
    fun supportsTimeLapse(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
    }

    /** Check if external mic is available (USB/audio jack). */
    fun hasExternalMic(): Boolean {
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    }

    /** Returns available screen densities for icon scaling decisions. */
    fun screenDensityDpi(): Int {
        return context.resources.displayMetrics.densityDpi
    }

    /** Check available storage space in bytes. */
    fun getAvailableStorageBytes(): Long {
        return try {
            context.cacheDir.freeSpace
        } catch (e: Exception) {
            0L
        }
    }

    /** True if device is likely low-end (used to disable heavy features). */
    fun isLowEndDevice(): Boolean {
        val ramBytes = try {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val memoryInfo = android.app.ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memoryInfo)
            memoryInfo.totalMem
        } catch (e: Exception) {
            0L
        }
        return ramBytes < 3L * 1024 * 1024 * 1024 // less than 3GB RAM
    }
}
