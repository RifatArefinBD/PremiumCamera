package com.example.premiumcamera

import android.hardware.camera2.*
import android.hardware.camera2.params.*
import java.util.concurrent.*

object Camera2Interop {

    fun setIso(
        cameraManager: CameraManager,
        cameraId: String,
        iso: Int,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val sensitivities = caps.get(CameraCharacteristics.SENSOR_INFO_MAX_FRAME_DURATION)?.let { 3200 } ?: 3200

            val request = CameraCharacteristics.TEMPLATE_PREVIEW.let { CameraCaptureRequest(caps, it) }
            request.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
            request.set(CaptureRequest.SENSOR_SENSITIVITY, sensitivities.toFloat())
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    fun setShutterSpeed(
        cameraManager: CameraManager,
        cameraId: String,
        exposureTimeNs: Long,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val request = CameraCharacteristics.TEMPLATE_PREVIEW.let { CameraCaptureRequest(caps, it) }
            request.set(CaptureRequest.EXPOSURE_TIME, exposureTimeNs)
            request.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    fun setWhiteBalance(
        cameraManager: CameraManager,
        cameraId: String,
        wbPreset: Int,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val request = CameraCharacteristics.TEMPLATE_PREVIEW.let { CameraCaptureRequest(caps, it) }
            request.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO)
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    fun setFocusDistance(
        cameraManager: CameraManager,
        cameraId: String,
        distanceMm: Float,
        executor: Executor,
        result: (CaptureRequest) -> Unit
    ) {
        try {
            val caps = cameraManager.getCameraCharacteristics(cameraId)
            val request = CameraCharacteristics.TEMPLATE_STILL_CAPTURE.let { CameraCaptureRequest(caps, it) }
            request.set(CaptureRequest.LENS_FOCUS_DISTANCE, distanceMm)
            result(request)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    private class CameraCaptureRequest(template: Int, characteristics: CameraCharacteristics) : CaptureRequest.Builder(template, characteristics)
}
