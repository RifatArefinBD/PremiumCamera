package com.example.premiumcamera

import android.hardware.camera2.*
import android.hardware.camera2.params.*
import androidx.camera.core.ImageCapture
import androidx.camera.core.CameraControl
import java.util.concurrent.*

object Camera2Interop {

    @Throws::class
    fun setIso(
        cameraManager: CameraManager,
        cameraId: String,
        iso: Int,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val sensitivities = caps.getIntegerArray(CameraCharacteristics.SENSOR_INFO_SUPPORTED_H3A_SENSITIVITIES) ?: intArrayOf(100, 200, 400, 800, 1600, 3200)
            val selectedIso = sensitivities.find { it <= iso && it >= 100 } ?: 100

            val request = newCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            request.set(CaptureRequest.CONTROL_AE_MODE, Control.MODE_ON)
            request.set(CaptureRequest.SENSOR_SENSITIVITY, selectedIso.toFloat())
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    @Throws::class
    fun setShutterSpeed(
        cameraManager: CameraManager,
        cameraId: String,
        exposureTimeNs: Long,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val request = newCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            request.set(CaptureRequest.EXPOSURE_TIME, exposureTimeNs)
            request.set(CaptureRequest.CONTROL_AE_MODE, Control.MODE_ON)
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    @Throws::class
    fun setWhiteBalance(
        cameraManager: CameraManager,
        cameraId: String,
        wbPreset: Int,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val request = newCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            request.set(CaptureRequest.CONTROL_AWB_MODE, when (wbPreset) {
                0 -> Control.MODE_OFF
                1 -> Control.MODE_AUTO
                2 -> Control.MODE_DAYLIGHT
                3 -> Control.MODE_CLOUDY_FLUORESCENT
                4 -> Control.MODE_SHADE
                5 -> Control.MODE_TUNGSTEN
                6 -> Control.MODE_FLUORESCENT
                else -> Control.MODE_AUTO
            })
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    @Throws::class
    fun setFocusDistance(
        cameraManager: CameraManager,
        cameraId: String,
        distanceMm: Float,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val request = newCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE)
            request.set(CaptureRequest.LENS_FOCUS_DISTANCE, distanceMm)
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    @Throws::class
    fun newCaptureRequestBuilder(
        cameraManager: CameraManager,
        cameraId: String,
        template: Int
    ): CaptureRequest.Builder {
        throw UnsupportedOperationException("CameraDevice not provided; interop needs CameraX Camera2 bridge.")
    }
}
