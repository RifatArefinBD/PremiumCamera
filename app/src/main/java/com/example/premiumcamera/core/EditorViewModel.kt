package com.example.premiumcamera.core

import androidx.lifecycle.ViewModel
import com.example.premiumcamera.core.observable.ObservableState

class EditorViewModel : ViewModel() {

    private val _crop = ObservableState(CropRect(0f, 0f, 1f, 1f))
    val crop: ObservableState<CropRect> = _crop

    private val _rotation = ObservableState(0)
    val rotation: ObservableState<Int> = _rotation

    private val _brightness = ObservableState(0f)
    val brightness: ObservableState<Float> = _brightness

    private val _contrast = ObservableState(0f)
    val contrast: ObservableState<Float> = _contrast

    private val _saturation = ObservableState(0f)
    val saturation: ObservableState<Float> = _saturation

    private val _highlights = ObservableState(0f)
    val highlights: ObservableState<Float> = _highlights

    private val _shadows = ObservableState(0f)
    val shadows: ObservableState<Float> = _shadows

    private val _warmth = ObservableState(0f)
    val warmth: ObservableState<Float> = _warmth

    private val _sharpness = ObservableState(0f)
    val sharpness: ObservableState<Float> = _sharpness

    private val _grain = ObservableState(0f)
    val grain: ObservableState<Float> = _grain

    private val _vignette = ObservableState(0f)
    val vignette: ObservableState<Float> = _vignette

    private val _selectedFilter = ObservableState(0)
    val selectedFilter: ObservableState<Int> = _selectedFilter

    data class CropRect(
        val x: Float = 0f,
        val y: Float = 0f,
        val width: Float = 1f,
        val height: Float = 1f
    )
}
