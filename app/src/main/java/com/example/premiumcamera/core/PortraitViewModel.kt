package com.example.premiumcamera.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.premiumcamera.core.observable.ObservableState
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ThumbnailUtils
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.launch

class PortraitViewModel : ViewModel() {

    private val _blurLevel = ObservableState<Int>(0)
    val blurLevel: ObservableState<Int> = _blurLevel

    enum class LightingPreset { NONE, STUDIO_Rembrandt, STUDIO_Butterfly, STUDIO_Clamshell }

    private val _lighting = ObservableState(LightingPreset.NONE)
    val lighting: ObservableState<LightingPreset> = _lighting

    fun applyPortraitEffects(
        imageUri: Uri,
        onProcessed: (uri: Uri) -> Unit
    ) {
        viewModelScope.launch {
            val cursor = context.contentResolver.query(imageUri, null, null, null, null)
            var bitmap: Bitmap? = null
            if (cursor != null && cursor.moveToFirst()) {
                val dataIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                val path = cursor.getString(dataIdx)
                cursor.close()
                bitmap = android.graphics.BitmapFactory.decodeFile(path)
            }
            if (bitmap == null) {
                onProcessed(imageUri)
                return
            }

            val blurred = blurBitmap(bitmap, blurLevel.value)
            val result = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
            val resultCanvas = Canvas(result)
            val paint = Paint()
            resultCanvas.drawBitmap(blurred, 0f, 0f, paint)
            resultCanvas.drawBitmap(bitmap, 0f, 0f, paint)

            when (lighting.value) {
                LightingPreset.STUDIO_Rembrandt -> applyRembrandtTint(result)
                LightingPreset.STUDIO_Butterfly -> applyButterflyTint(result)
                LightingPreset.STUDIO_Clamshell -> applyClamshellTint(result)
            }

            val outUri = MediaStore.Images.Media.insertImage(
                context.contentResolver, result, "Portrait_${System.currentTimeMillis()}", null
            )
            onProcessed(outUri)
        }
    }

    private fun computeSkinMask(bitmap: Bitmap): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val mask = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8)
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val maskPixels = IntArray(w * h)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
            val isSkin = (r > 95 && g > 40 && b > 20 && maxOf(maxOf(r, g), b) - minOf(minOf(r, g), b) > 15)
            maskPixels[i] = if (isSkin) 0xFF else 0x00
        }
        mask.setPixels(maskPixels, 0, w, 0, 0, w, h)
        return mask
    }

    private fun blurBitmap(bitmap: Bitmap, strength: Int): Bitmap {
        val size = Math.max(1, 64 / maxOf(1, strength))
        val small = ThumbnailUtils.extractThumbnail(bitmap, size, size)
        return Bitmap.createScaledBitmap(small, bitmap.width, bitmap.height, true)
    }

    private fun applyRembrandtTint(bitmap: Bitmap) { /* placeholder */ }
    private fun applyButterflyTint(bitmap: Bitmap) { /* placeholder */ }
    private fun applyClamshellTint(bitmap: Bitmap) { /* placeholder */ }

    fun cycleLighting() {
        when (lighting.value) {
            LightingPreset.NONE -> _lighting.value = LightingPreset.STUDIO_Rembrandt
            LightingPreset.STUDIO_Rembrandt -> _lighting.value = LightingPreset.STUDIO_Butterfly
            LightingPreset.STUDIO_Butterfly -> _lighting.value = LightingPreset.STUDIO_Clamshell
            LightingPreset.STUDIO_Clamshell -> _lighting.value = LightingPreset.NONE
        }
    }
}
