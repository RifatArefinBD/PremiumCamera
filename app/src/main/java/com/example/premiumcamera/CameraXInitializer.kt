package com.example.premiumcamera

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.lifecycle.LifecycleOwner
import androidx.camera.view.PreviewView
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Utility to initialize CameraX Preview (and optionally ImageCapture/VideoCapture)
 * and bind them to a PreviewView and LifecycleOwner.
 * Call this from a Compose AndroidView factory or after the view is created.
 */
object CameraXInitializer {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    /**
     * Binds a Preview use-case to the given PreviewView and LifecycleOwner.
     * After calling, the preview will start streaming.
     *
     * @param context        app context
     * @param lifecycleOwner lifecycle owner (usually an Activity or Compose LifecycleOwner)
     * @param previewView    PreviewView instance where the preview will be displayed
     * @param onReady        callback invoked after binding succeeds (on the main thread)
     */
    fun bindPreview(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onReady: () -> Unit = {}
    ) {
        val preview = Preview.Builder()
            .setTargetAspectRatio(Preview.ASPECT_RATIO_16_9) // will be overridden if user selects another ratio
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
                // Log; in a production app show an error UI
                exc.printStackTrace()
            }
        }, executor)
    }

    /**
     * Convenience: binds Preview + ImageCapture to a PreviewView.
     * The ImageCapture is returned so the caller can take photos.
     * The callback is invoked on the main thread after binding.
     *
     * @param context  app context
     * @param owner    lifecycle owner
     * @param previewView PreviewView instance
     * @return ImageCapture instance
     */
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