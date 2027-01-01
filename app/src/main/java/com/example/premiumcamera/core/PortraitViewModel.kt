package com.example.premiumcamera.core

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import androidx.camera.core.ImageCapture
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PortraitViewModel(private val context: Context) : ViewModel() {

    var blurLevel: Int = 0

    enum class LightingPreset { NONE, STUDIO_Rembrandt, STUDIO_Butterfly, STUDIO_Clamshell }

    var lighting: LightingPreset = LightingPreset.NONE

    fun applyPortraitEffects(
        imageUri: Uri,
        onProcessed: (uri: Uri) -> Unit
    ) {
        viewModelScope.launch {
            // Simulate processing - just return the same URI
            delay(500)
            onProcessed(imageUri)
        }
    }

    fun cycleLighting() {
        lighting = when (lighting) {
            LightingPreset.NONE -> LightingPreset.STUDIO_Rembrandt
            LightingPreset.STUDIO_Rembrandt -> LightingPreset.STUDIO_Butterfly
            LightingPreset.STUDIO_Butterfly -> LightingPreset.STUDIO_Clamshell
            LightingPreset.STUDIO_Clamshell -> LightingPreset.NONE
        }
    }
}
