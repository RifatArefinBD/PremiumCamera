package com.example.premiumcamera.filters

import android.content.Context
import android.util.AttributeSet
import android.view.TextureView
import androidx.annotation.SuppressLint

class FilterPreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : TextureView(context, attrs, defStyle) {

    private var activeFilter: FilterEntry? = null
    private var intensity: Float = 0f
    private lateinit var lutArray: FloatArray

    init {
        lutArray = FloatArray(256 * 4)
    }

    @SuppressLint("MissingPermission")
    fun setupPreview() {
        // Preview setup handled by CameraX
    }

    fun applyFilter(entry: FilterEntry?, intensity: Float) {
        this.activeFilter = entry
        this.intensity = intensity
    }
}
