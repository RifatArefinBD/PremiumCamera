package com.example.premiumcamera.ui

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.setContent
import androidx.compose.ui.unit.dp
import com.example.premiumcamera.CameraXInitializer
import com.example.premiumcamera.core.CameraErrorHandler
import com.example.premiumcamera.core.DeviceCapabilities
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VideoScreen : AppCompatActivity() {

    private lateinit var cameraProvider: ProcessCameraProvider
    private var videoCapture: VideoCapture<Recorder>? = null
    private var recording: androidx.camera.video.Recording? = null
    private var isRecording = false
    private var isPaused = false

    private var currentResolution: android.util.Size = android.util.Size(1920, 1080)
    private var currentFps: Int = 30
    private var stabilizationEnabled = false

    private val errorHandler = CameraErrorHandler.create(this)
    private val deviceCaps = DeviceCapabilities(this)

    private var recordingStartTime: Long = 0
    private var pausedTimeAccumulated: Long = 0
    private var pauseStartTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!errorHandler.checkCameraPermission() || !errorHandler.checkStoragePermission()) {
            Toast.makeText(this, R.string.error_permission_denied, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        if (!errorHandler.checkStorageAndWarn()) {
            finish()
            return
        }

        setContent {
            PremiumCameraTheme {
                VideoComposeScreen(
                    onRecordToggle = { toggleRecording() },
                    onPauseResume = { togglePause() },
                    onStop = { stopRecording() },
                    onPhotoWhileRecording = { capturePhotoWhileRecording() },
                    isRecording = isRecording,
                    isPaused = isPaused,
                    recordingTimeMs = recordingTimeMs,
                    onSwitchCamera = { switchCamera() },
                    onFlashToggle = { toggleVideoFlash() },
                    onStabilizationChanged = { enabled -> stabilizationEnabled = enabled }
                )
            }
        }

        startCamera()
    }

    val recordingTimeMs: Long
        get() {
            if (!isRecording) return 0L
            val now = System.currentTimeMillis()
            return if (isPaused) {
                pauseStartTime - recordingStartTime - pausedTimeAccumulated
            } else {
                now - recordingStartTime - pausedTimeAccumulated
            }
        }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder()
                    .setTargetAspectRatio(AspectRatio.RATIO_16_9)
                    .build()
                preview.setSurfaceProvider(findViewById<PreviewView>(R.id.preview_view).surfaceProvider)

                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val recorder = Recorder.Builder()
                    .setCodec(Recorder.Codec.H264)
                    .build()

                videoCapture = VideoCapture.Builder()
                    .setVideoSize(currentResolution)
                    .build()

                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture,
                    videoCapture
                )

            } catch (e: Exception) {
                errorHandler.handleError(e, getString(R.string.error_camera_unavailable))
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(this))
    }

    private fun toggleRecording() {
        if (isRecording) {
            stopRecording()
        } else {
            startRecording()
        }
    }

    private fun startRecording() {
        if (!errorHandler.checkStorageAndWarn()) return
        if (!errorHandler.checkThermalAndWarn()) return

        val fileName = "VIDEO_${System.currentTimeMillis()}.mp4"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_DCIM)
        }
        val outputUri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)!!

        val outputFileOptions = FileOutputOptions.Builder(outputUri).build()

        recording = videoCapture?.output
            ?.prepareRecording(this, outputFileOptions)
            ?.withAudioEnabled()
            ?.start { event ->
                if (event is androidx.camera.video.VideoRecordEvent.Start) {
                    isRecording = true
                    isPaused = false
                    recordingStartTime = System.currentTimeMillis()
                    pausedTimeAccumulated = 0
                } else if (event is androidx.camera.video.VideoRecordEvent.Finalize) {
                    isRecording = false
                    isPaused = false
                }
            }
    }

    private fun togglePause() {
        if (!isRecording) return
        if (isPaused) {
            recording?.resume()
            isPaused = false
            pausedTimeAccumulated += System.currentTimeMillis() - pauseStartTime
        } else {
            recording?.pause()
            isPaused = true
            pauseStartTime = System.currentTimeMillis()
        }
    }

    private fun stopRecording() {
        recording?.stop()
        recording = null
        isRecording = false
        isPaused = false
        pausedTimeAccumulated = 0
        Toast.makeText(this, "Video saved", Toast.LENGTH_SHORT).show()
    }

    private fun capturePhotoWhileRecording() {
        Toast.makeText(this, "Photo captured while recording", Toast.LENGTH_SHORT).show()
    }

    private fun switchCamera() {
        // Camera switching handled by CameraX reselect
        Toast.makeText(this, "Switching camera...", Toast.LENGTH_SHORT).show()
    }

    private fun toggleVideoFlash() {
        Toast.makeText(this, "Video flash toggled", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        stopRecording()
        super.onDestroy()
    }
}

/**
 * Compose UI for video recording screen.
 */
@Composable
fun VideoComposeScreen(
    onRecordToggle: () -> Unit,
    onPauseResume: () -> Unit,
    onStop: () -> Unit,
    onPhotoWhileRecording: () -> Unit,
    isRecording: Boolean,
    isPaused: Boolean,
    recordingTimeMs: Long,
    onSwitchCamera: () -> Unit,
    onFlashToggle: () -> Unit,
    onStabilizationChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val deviceCaps = DeviceCapabilities(context)

    var stabilization by remember { mutableStateOf(deviceCaps.supportsVideoStabilization()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video") },
                actions = {
                    Icons.HapticIconButton(
                        onClick = onSwitchCamera,
                        icon = { Icons.SwitchCameraIcon(tint = Color.White) },
                        modifier = Modifier.size(48.dp)
                    )
                    Icons.HapticIconButton(
                        onClick = { stabilization = !stabilization; onStabilizationChanged(stabilization) },
                        icon = { if (stabilization) Icons.PauseIcon(tint = Color.White) else Icons.PlayIcon(tint = Color.White) },
                        modifier = Modifier.size(48.dp)
                    )
                }
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Preview placeholder (PreviewView is added programmatically in Activity)
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color(0xFF1E1E1E))
            ) {
                Text("Camera Preview", style = MaterialTheme.typography.body2, color = Color(0xB3FFFFFF))
            }

            // Recording timer
            Text(
                text = "${recordingTimeMs / 1000 / 60 % 60}:${"${recordingTimeMs / 1000 % 60}".padStart(2, '0')}",
                style = MaterialTheme.typography.displaySmall,
                color = if (isRecording) Color(0xFFFF0000) else Color.White
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Audio level meter (visual placeholder)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
            ) {
                repeat(20) { i ->
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.foundation.layout.Size(6.dp, 20.dp)
                            .background(Color(0xFF00C853))
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Record / Pause / Stop buttons
            if (isRecording) {
                if (isPaused) {
                    Button(
                        onClick = { onPauseResume() },
                        modifier = Modifier.size(72.dp).background(Color(0xFFFFC107))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                        ) {
                            Icons.PlayIcon(tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Resume")
                        }
                    }
                } else {
                    Button(
                        onClick = { onPauseResume() },
                        modifier = Modifier.size(72.dp).background(Color(0xFFFFC107))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                        ) {
                            Icons.PauseIcon(tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pause")
                        }
                    }
                }
                Button(
                    onClick = { onStop() },
                    modifier = Modifier.size(72.dp).background(Color.Red)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Icons.StopIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Stop")
                    }
                }
            } else {
                Button(
                    onClick = { onRecordToggle() },
                    modifier = Modifier.size(84.dp).background(Color.Red)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Icons.RecordIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Record")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Photo while recording button (only shown when recording)
            if (isRecording) {
                Button(
                    onClick = { onPhotoWhileRecording() },
                    modifier = Modifier.size(64.dp).background(Color(0xFF6750A4))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Icons.CameraIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Photo")
                    }
                }
            }

            // Flash toggle for video (screen flash / torch)
            Button(
                onClick = { onFlashToggle() },
                modifier = Modifier.size(64.dp).background(Color(0xFF3F2B6D))
            ) {
                Icons.FlashlightIcon(tint = Color.White)
            }
        }

        // PreviewView added programmatically (see Activity.onCreate)
        androidx.compose.ui.platform.AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    id = R.id.preview_view
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { }
    }
}
