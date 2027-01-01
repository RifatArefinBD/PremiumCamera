package com.example.premiumcamera.filters

import android.content.Context
import android.graphics.SurfaceTexture
import android.opengl.GLES30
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
    private lateinit var texId: Int
    private var gl30Available = false

    init {
        lutArray = FloatArray(256 * 4)
    }

    @SuppressLint("MissingPermission")
    fun setupPreview() {
        setSurfaceTextureListener(object : TextureView.SurfaceTextureListener {
            override fun onSurfaceAvailable(texture: SurfaceTexture) {
                initGl()
                gl30Available = true
            }
            override fun onSurfaceSizeChanged(width: Int, height: Int, oneGlId: Int, format: Int) {
                GLES30.glViewport(0, 0, width, height)
            }
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                initGl()
                gl30Available = true
            }
            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                GLES30.glDeleteTextures(1, intArrayOf(texId), 0)
                gl30Available = false
                return true
            }
            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
                GLES30.glViewport(0, 0, width, height)
            }
            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                if (gl30Available) drawFrameWithFilter()
            }
        })
    }

    private fun initGl() {
        texId = GLES30.glGenTextures()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
    }

    private fun drawFrameWithFilter() {
        if (!gl30Available) return
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        // Shader program setup omitted for brevity; actual program would be compiled from FilterShader
        GLES30.glUseProgram(0)
    }

    fun applyFilter(entry: FilterEntry?, intensity: Float) {
        this.activeFilter = entry
        this.intensity = intensity
        loadIdentityLut()
        requestLayout()
        invalidate()
    }

    private fun loadIdentityLut() {
        for (i in lutArray.indices) {
            lutArray[i] = when (i % 4) { 0 -> 0f; 1 -> 0f; 2 -> 0f; else -> 1f }
        }
    }
}
