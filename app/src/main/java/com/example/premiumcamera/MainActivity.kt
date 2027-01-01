package com.example.premiumcamera

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.common.util.concurrent.ListenableFuture
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var cameraProvider: ProcessCameraProvider
    private lateinit var imageCapture: ImageCapture
    private var isCameraReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val previewView = findViewById<PreviewView>(R.id.preview_view)
        val captureButton = findViewById<android.widget.Button>(R.id.capture_button)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
        }

        val cameraProviderFuture: ListenableFuture<ProcessCameraProvider> = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
                isCameraReady = true
                captureButton.isEnabled = true
            } catch (exc: Exception) {
                Toast.makeText(this, "Camera error: ${exc.message}", Toast.LENGTH_LONG).show()
            }
        }, java.util.concurrent.Executors.newSingleThreadExecutor())

        captureButton.setOnClickListener {
            if (!isCameraReady) {
                Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val outputFile = File(externalCacheDir, "IMG_${System.currentTimeMillis()}.jpg")
            val outputFileOptions = androidx.camera.core.ImageCapture.OutputFileOptions.Builder(outputFile).build()
            imageCapture.takePicture(
                ContextCompat.getMainExecutor(this),
                object : androidx.camera.core.ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(result: androidx.camera.core.ImageCapture.OutputFileResults) {
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "Photo saved to cache!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onError(exc: androidx.camera.core.ImageCaptureException) {
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "Capture failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show()
        }
    }
}
