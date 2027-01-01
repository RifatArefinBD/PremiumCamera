package com.example.premiumcamera.core

import androidx.lifecycle.ViewModel

class EditorViewModel : ViewModel() {

    var cropX: Float = 0f
    var cropY: Float = 0f
    var cropWidth: Float = 1f
    var cropHeight: Float = 1f

    var rotation: Int = 0

    var brightness: Float = 0f
    var contrast: Float = 0f
    var saturation: Float = 0f
    var highlights: Float = 0f
    var shadows: Float = 0f
    var warmth: Float = 0f

    var sharpness: Float = 0f
    var grain: Float = 0f
    var vignette: Float = 0f

    var selectedFilter: Int = 0

    var trimStart: Float = 0f
    var trimEnd: Float = 0f
}
