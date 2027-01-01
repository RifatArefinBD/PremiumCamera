package com.example.premiumcamera.core

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.SystemClock
import androidx.camera.core.ImageCapture
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NightModeViewModel(private val context: Context) : ViewModel() {

    var exposureTimeMs: Long = 1000

    enum class NightStrength { WEAK, NORMAL, STRONG }

    var strength: NightStrength = NightStrength.NORMAL

    var hdrCount: Int = 3

    fun captureNightMode(
        imageCapture: ImageCapture,
        onSaved: (uri: Uri) -> Unit
    ) {
        viewModelScope.launch {
            val targetMs = when (strength) {
                NightStrength.WEAK -> 500L
                NightStrength.NORMAL -> 1000L
                NightStrength.STRONG -> 2000L
            }

            val file = ImageCapture.OutputFileOptions.Builder(
                ContentUris.withAppendedId(
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    SystemClock.elapsedRealtime()
                )
            ).build()

            imageCapture.takePicture(
                file,
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                        onSaved(result.savedUri)
                    }

                    override fun onError(exc: ImageCaptureException) {
                        onSaved(Uri.EMPTY)
                    }
                }
            )

            delay(targetMs + 200)
        }
    }

    fun captureHDR(
        imageCapture: ImageCapture,
        onMerge: (uri: Uri) -> Unit
    ) {
        viewModelScope.launch {
            val count = hdrCount
            val uris = mutableListOf<Uri>()
            for (i in 0 until count) {
                imageCapture.takePicture(
                    ImageCapture.OutputFileOptions.Builder(
                        ContentUris.withAppendedId(
                            android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            SystemClock.elapsedRealtime() + i
                        )
                    ).build(),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                            uris.add(result.savedUri)
                        }

                        override fun onError(exc: ImageCaptureException) {}
                    }
                )
                delay(200)
            }

            if (uris.isNotEmpty()) {
                onMerge(uris.first())
            } else {
                onMerge(Uri.EMPTY)
            }
        }
    }

    fun nextHDRCount() {
        hdrCount = if (hdrCount == 3) 5 else 3
    }
}
