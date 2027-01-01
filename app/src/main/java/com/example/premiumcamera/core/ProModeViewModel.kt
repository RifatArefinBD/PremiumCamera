package com.example.premiumcamera.core

import androidx.lifecycle.ViewModel
import com.example.premiumcamera.core.observable.ObservableState
import androidx.camera.core.ImageCapture
import androidx.camera.camera2.CameraControl

class ProModeViewModel(
    private val imageCapture: ImageCapture,
    private val cameraControl: CameraControl
) : ViewModel() {

    private val _isoIndex = ObservableState(1)
    val isoIndex: ObservableState<Int> = _isoIndex

    private val isoValues = intArrayOf(100, 200, 400, 800, 1600, 3200)

    fun setIso(index: Int) {
        _isoIndex.value = index
        // TODO: implement Camera2 interop to set SENSOR_SENSITIVITY
    }

    fun getCurrentIso(): Int = isoValues[_isoIndex.value]

    private val _shutterSpeedIndex = ObservableState(5)
    val shutterSpeedIndex: ObservableState<Int> = _shutterSpeedIndex

    private val shutterValues = intArrayOf(8000, 4000, 2000, 1000, 500, 250, 125, 60, 30, 15, 8, 4, 2, 1)

    fun setShutterSpeed(index: Int) {
        _shutterSpeedIndex.value = index
        // TODO: interop to Camera2 to set EXPOSURE_TIME
    }

    fun getCurrentShutterSpeed(): Int = shutterValues[_shutterSpeedIndex.value]

    private val _wbIndex = ObservableState(2)
    val wbIndex: ObservableState<Int> = _wbIndex

    private val wbValues = intArrayOf(0, 1, 2, 3, 4, 5, 6)

    fun setWbIndex(index: Int) {
        _wbIndex.value = index
        // TODO: apply via Camera2 WB preset
    }

    fun getCurrentWb(): Int = wbValues[_wbIndex.value]

    private val _focusDistance = ObservableState(5f)
    val focusDistance: ObservableState<Float> = _focusDistance

    fun setFocusDistance(distance: Float) {
        _focusDistance.value = distance
        // TODO: send focus distance to Camera2 via LENS_FOCUS_DISTANCE
    }

    private val _histogram = ObservableState(IntArray(256))
    val histogram: ObservableState<IntArray> = _histogram

    fun updateHistogram(pixels: IntArray) {
        val hist = IntArray(256)
        pixels.forEach { pixel ->
            val r = (pixel and 0x00FF0000) shr 16
            val g = (pixel and 0x0000FF00) shr 8
            val b = pixel and 0x000000FF
            val lum = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
            hist[lum]++
        }
        _histogram.value = hist
    }

    fun startBurst(count: Int = 3, onPhotoTaken: ((uri: android.net.Uri) -> Unit)? = null) {
        // Burst logic handled in CameraPreviewScreen
    }
}
