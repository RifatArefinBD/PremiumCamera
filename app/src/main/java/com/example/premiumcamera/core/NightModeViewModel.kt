package com.example.premiumcamera.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.premiumcamera.core.observable.ObservableState
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import androidx.camera.core.ImageCapture.OutputFileResults
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NightModeViewModel : ViewModel() {

    private val _exposureTimeMs = ObservableState(1000L)
    val exposureTimeMs: ObservableState<Long> = _exposureTimeMs

    enum class NightStrength { WEAK, NORMAL, STRONG }

    private val _strength = ObservableState(NightStrength.NORMAL)
    val strength: ObservableState<NightStrength> = _strength

    private val _hdrCount = ObservableState(3)
    val hdrCount: ObservableState<Int> = _hdrCount

    private val _hdrResultUri = ObservableState<Uri?>(null)
    val hdrResultUri: ObservableState<Uri?> = _hdrResultUri

    private fun applyMedianFilter(bitmap: Bitmap, radius: Int = 3): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val pixIn = IntArray(w * h)
        val pixOut = IntArray(w * h)
        bitmap.getPixels(pixIn, 0, w, 0, 0, w, h)
        for (y in until h) {
            for (x in until w) {
                var r = 0; var g = 0; var b = 0; var a = 0
                var count = 0
                for (dy in -radius..radius) {
                    for (dx in -radius..radius) {
                        val nx = x + dx
                        val ny = y + dy
                        if (nx >= 0 && nx < w && ny >= 0 && ny < h) {
                            val c = pixIn[nx + ny * w]
                            r += Color.red(c); g += Color.green(c)
                            b += Color.blue(c); a += Color.alpha(c)
                            count++
                        }
                    }
                }
                if (count > 0) {
                    val idx = y * w + x
                    pixOut[idx] = Color.argb(a / count, r / count, g / count, b / count)
                }
            }
        }
        out.setPixels(pixOut, 0, w, 0, 0, w, h)
        return out
    }

    fun captureNightMode(
        imageCapture: androidx.camera.core.ImageCapture,
        onSaved: (uri: Uri) -> Unit
    ) {
        viewModelScope.launch {
            val targetMs = when (strength.value) {
                NightStrength.WEAK -> 500L
                NightStrength.NORMAL -> 1000L
                NightStrength.STRONG -> 2000L
            }
            val file = androidx.camera.core.ImageCapture.OutputFileOptions.Builder(
                androidx.core.content.ContentUris.withAppendedId(
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    System.currentTimeMillis()
                )
            ).build()
            imageCapture.takePicture(
                file,
                object : androidx.camera.core.ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(result: OutputFileResults) {
                        val rawUri = result.savedUri
                        val cur = context.contentResolver.query(rawUri, null, null, null, null)
                        if (cur != null && cur.moveToFirst()) {
                            val dataIdx = cur.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                            val path = cur.getString(dataIdx)
                            cur.close()
                            val orig = android.graphics.BitmapFactory.decodeFile(path)
                            if (orig != null) {
                                val filtered = applyMedianFilter(orig)
                                val outUri = android.provider.MediaStore.Images.Media.insertImage(
                                    context.contentResolver, filtered, "Night_${System.currentTimeMillis()}", null
                                )
                                onSaved(outUri)
                            } else {
                                onSaved(result.savedUri)
                            }
                        } else {
                            onSaved(result.savedUri)
                        }
                    }
                    override fun onError(exc: androidx.camera.core.ImageCaptureException) {
                        onSaved(android.net.Uri.EMPTY)
                    }
                }
            )
            delay(targetMs + 200)
        }
    }

    fun captureHDR(
        imageCapture: androidx.camera.core.ImageCapture,
        onMerge: (uri: Uri) -> Unit
    ) {
        viewModelScope.launch {
            val count = hdrCount.value
            val uris = mutableListOf<Uri>()
            for (i in 0 until count) {
                imageCapture.takePicture(
                    androidx.camera.core.ImageCapture.OutputFileOptions.Builder(
                        androidx.core.content.ContentUris.withAppendedId(
                            android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            System.currentTimeMillis() + i
                        )
                    ).build(),
                    object : androidx.camera.core.ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(result: OutputFileResults) {
                            uris.add(result.savedUri)
                        }
                        override fun onError(exc: androidx.camera.core.ImageCaptureException) {}
                    }
                )
                delay(200)
            }
            if (uris.size >= 2) {
                val bitmaps = uris.take(2).mapNotNull { uri ->
                    try {
                        val cursor = context.contentResolver.query(uri, null, null, null, null)
                        if (cursor != null && cursor.moveToFirst()) {
                            val dataIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                            val path = cursor.getString(dataIdx)
                            cursor.close()
                            android.graphics.BitmapFactory.decodeFile(path)
                        } else null
                    } catch (e: Exception) null
                }
                if (bitmaps.size >= 2 && bitmaps[0] != null && bitmaps[1] != null) {
                    val w = bitmaps[0]!!.width
                    val h = bitmaps[0]!!.height
                    val out = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                    val pixA = bitmaps[0]!!.copy(android.graphics.Bitmap.Config.ARGB_8888).getPixels(IntArray(w * h), true, 0, 0, w, h)
                    val pixB = bitmaps[1]!!.copy(android.graphics.Bitmap.Config.ARGB_8888).getPixels(IntArray(w * h), true, 0, 0, w, h)
                    val outPix = IntArray(w * h)
                    for (i in pixA.indices) {
                        outPix[i] = android.graphics.Color.argb(
                            (android.graphics.Color.alpha(pixA[i]) + android.graphics.Color.alpha(pixB[i])) / 2,
                            (android.graphics.Color.red(pixA[i]) + android.graphics.Color.red(pixB[i])) / 2,
                            (android.graphics.Color.green(pixA[i]) + android.graphics.Color.green(pixB[i])) / 2,
                            (android.graphics.Color.blue(pixA[i]) + android.graphics.Color.blue(pixB[i])) / 2
                        )
                    }
                    out.setPixels(outPix, 0, w, 0, 0, w, h)
                    val outUri = android.provider.MediaStore.Images.Media.insertImage(
                        context.contentResolver, out, "HDR_${System.currentTimeMillis()}", null
                    )
                    onMerge(outUri)
                } else {
                    onMerge(uris.firstOrNull() ?: android.net.Uri.EMPTY)
                }
            } else {
                onMerge(uris.firstOrNull() ?: android.net.Uri.EMPTY)
            }
        }
    }

    fun nextHDRCount() {
        when (hdrCount.value) {
            3 -> _hdrCount.value = 5
            5 -> _hdrCount.value = 3
        }
    }
}
