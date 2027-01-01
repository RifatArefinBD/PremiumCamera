package com.example.premiumcamera.core

import android.hardware.camera2.*

object Camera2Interop {

    fun setIso(
        cameraManager: CameraManager,
        cameraId: String,
        iso: Int,
        executor: java.util.concurrent.Executor,
        result: (CaptureRequest.Builder) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val request = CameraCharacteristics.TEMPLATE_PREVIEW.let {
                CameraManager::class.java.getDeclaredMethod("createCaptureRequest", Int::class.java)
                    .invoke(cameraManager, it) as CaptureRequest.Builder
            }
            request.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
            request.set(CaptureRequest.SENSOR_SENSITIVITY, iso.toFloat())
            result(request)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setShutterSpeed(
        cameraManager: CameraManager,
        cameraId: String,
        exposureTimeNs: Long,
        executor: java.util.concurrent.Executor,
        result: (CaptureRequest.Builder) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val request = CameraCharacteristics.TEMPLATE_PREVIEW.let {
                CameraManager::class.java.getDeclaredMethod("createCaptureRequest", Int::class.java)
                    .invoke(cameraManager, it) as CaptureRequest.Builder
            }
            request.set(CaptureRequest.EXPOSURE_TIME, exposureTimeNs)
            request.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
            result(request)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setWhiteBalance(
        cameraManager: CameraManager,
        cameraId: String,
        wbPreset: Int,
        executor: java.util.concurrent.Executor,
        result: (CaptureRequest.Builder) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val request = CameraCharacteristics.TEMPLATE_PREVIEW.let {
                CameraManager::class.java.getDeclaredMethod("createCaptureRequest", Int::class.java)
                    .invoke(cameraManager, it) as CaptureRequest.Builder
            }
            request.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO)
            result(request)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setFocusDistance(
        cameraManager: CameraManager,
        cameraId: String,
        distanceMm: Float,
        executor: java.util.concurrent.Executor,
        result: (CaptureRequest.Builder) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val request = CameraCharacteristics.TEMPLATE_STILL_CAPTURE.let {
                CameraManager::class.java.getDeclaredMethod("createCaptureRequest", Int::class.java)
                    .invoke(cameraManager, it) as CaptureRequest.Builder
            }
            request.set(CaptureRequest.LENS_FOCUS_DISTANCE, distanceMm)
            result(request)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
