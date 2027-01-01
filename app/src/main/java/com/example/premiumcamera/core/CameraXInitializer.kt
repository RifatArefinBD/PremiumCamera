package com.example.premiumcamera

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraControl
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.lifecycle.LifecycleOwner
import androidx.camera.view.PreviewView
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

object CameraXInitializer {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    fun bindPreview(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onReady: () -> Unit = {}
    ) {
        val preview = Preview.Builder()
            .setTargetAspectRatio(Preview.ASPECT_RATIO_16_9)
            .build()
        preview.setSurfaceProvider(previewView.surfaceProvider)

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview
                )
                onReady()
            } catch (exc: Exception) {
                exc.printStackTrace()
            }
        }, executor)
    }

    fun bindPreviewAndImageCapture(
        context: Context,
        owner: LifecycleOwner,
        previewView: PreviewView
    ): ImageCapture {
        val preview = Preview.Builder()
            .setTargetAspectRatio(Preview.ASPECT_RATIO_16_9)
            .build()
        preview.setSurfaceProvider(previewView.surfaceProvider)

        val imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.bindToLifecycle(
                    owner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (exc: Exception) {
                exc.printStackTrace()
            }
        }, executor)

        return imageCapture
    }
}
