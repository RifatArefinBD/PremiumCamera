package com.example.premiumcamera.ui

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.camera2.CameraCharacteristics
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.preference.PreferenceManager
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.setContent
import androidx.compose.ui.unit.dp
import com.example.premiumcamera.CameraXInitializer
import com.example.premiumcamera.PermissionHandler
import com.example.premiumcamera.core.CameraErrorHandler
import com.example.premiumcamera.core.DeviceCapabilities
import com.example.premiumcamera.core.NightModeViewModel
import com.example.premiumcamera.core.PortraitViewModel
import com.example.premiumcamera.core.ProModeViewModel
import com.example.premiumcamera.core.observable.ObservableState
import com.example.premiumcamera.filters.FilterRepository
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CameraPreviewScreen : AppCompatActivity() {

    // -----------------------------------------------------------------
    // Permissions
    // -----------------------------------------------------------------
    private var cameraGranted = false
    private var storageGranted = false

    private val cameraLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            cameraGranted = granted
            if (granted) {
                PermissionHandler.requestStoragePermission(this) { storageGranted = it }
            } else {
                Toast.makeText(LocalContext.current,
                    R.string.permission_camera_denied,
                    Toast.LENGTH_LONG).show()
                finish()
            }
        }

    // -----------------------------------------------------------------
    // Settings
    // -----------------------------------------------------------------
    private var useVolumeShutter = false
    private var hapticEnabled = true
    private var locationEnabled = false
    private var zoom100xEnabled = false
    private var defaultMaxZoom: Float = 5f
    private var gridEnabled = false
    private var levelEnabled = false
    private var timerState: TimerState = TimerState.OFF
    private var aspectRatio: Float = 16f / 9f

    // -----------------------------------------------------------------
    // Camera state
    // -----------------------------------------------------------------
    private var flashMode: Int = ImageCapture.FLASH_MODE_AUTO
    private var aeLock = false
    private var afLock = false
    private var exposureCompensation: Float = 0f
    private var zoomRatio: Float = 1f
    private var maxOpticalZoom: Float = 5f
    private var isFrontCamera = false
    private var mirrorFront = false
    private var screenFlashEnabled = false

    // ViewModels
    private var proModeViewModel: ProModeViewModel? = null
    private var nightViewModel: NightModeViewModel? = null
    private var portraitViewModel: PortraitViewModel? = null

    // UI state
    private var showNight = false
    private var showHDR = false
    private var showPortrait = false
    private var showFilters = false
    private var showSettings = false

    // Haptics
    private lateinit var vibrator: Vibrator

    // Error handler & device caps
    private lateinit var errorHandler: CameraErrorHandler
    private lateinit var deviceCapabilities: DeviceCapabilities

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        errorHandler = CameraErrorHandler.create(this)
        deviceCapabilities = DeviceCapabilities(this)
        loadSettings()

        cameraLauncher.launch(android.Manifest.permission.CAMERA)

        setContent {
            PremiumCameraTheme {
                var showPreview by remember { mutableStateOf(false) }
                val canShowPreview = derivedStateOf {
                    showPreview && cameraGranted && storageGranted
                }

                LaunchedEffect(cameraGranted, storageGranted) {
                    if (cameraGranted && storageGranted) {
                        showPreview = true
                    }
                }

                if (!canShowPreview.value) {
                    MaterialTheme {
                        Scaffold(
                            topBar = {
                                TopAppBar(
                                    title = { Text("Premium Camera") },
                                    navigationIcon = {
                                        Icons.BackIcon()
                                    }
                                )
                            }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Initializing camera…",
                                    style = MaterialTheme.typography.h6,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                                Spacer(Modifier.height(64.dp))
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                            }
                        }
                    }
                } else {
                    CameraPreviewHost(
                        onFlashToggle = { toggleFlash() },
                        onAELock = { toggleAELock() },
                        onAFLock = { toggleAFLock() },
                        onExposureChanged = { exposureCompensation = it },
                        onZoomChanged = { zoomRatio = it },
                        onNightToggled = { showNight = it },
                        onHDRToggled = { showHDR = it },
                        onPortraitToggled = { showPortrait = it },
                        onFiltersToggled = { showFilters = it },
                        onSettingsToggled = { showSettings = it },
                        onSwitchCamera = { switchCamera() },
                        onScreenFlash = { toggleScreenFlash() },
                        onTimerChanged = { timerState = it },
                        onAspectRatioChanged = { aspectRatio = it },
                        onGridChanged = { gridEnabled = it },
                        onLevelChanged = { levelEnabled = it }
                    )
                }
            }
        }

        OnBackPressedCallback(true) { finish() }
    }

    private fun loadSettings() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        useVolumeShutter = prefs.getBoolean("volume_key_shutter", false)
        hapticEnabled = prefs.getBoolean("haptic_feedback", true)
        locationEnabled = prefs.getBoolean("location_tagging", false)
        zoom100xEnabled = prefs.getBoolean("zoom_100x_enabled", false)
        defaultMaxZoom = prefs.getString("default_max_zoom", "5").toFloatOrNull() ?: 5f
        gridEnabled = prefs.getBoolean("grid_enabled", false)
        levelEnabled = prefs.getBoolean("level_enabled", false)
    }

    private fun hapticClick() {
        if (hapticEnabled && ::vibrator.isInitialized) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        }
    }

    private fun switchCamera() {
        isFrontCamera = !isFrontCamera
        hapticClick()
        Toast.makeText(this, if (isFrontCamera) "Front Camera" else "Rear Camera", Toast.LENGTH_SHORT).show()
    }

    private fun toggleScreenFlash() {
        screenFlashEnabled = !screenFlashEnabled
        hapticClick()
        Toast.makeText(this, if (screenFlashEnabled) "Screen Flash On" else "Screen Flash Off", Toast.LENGTH_SHORT).show()
    }

    @Composable
    private fun CameraPreviewHost(
        onFlashToggle: () -> Unit,
        onAELock: () -> Unit,
        onAFLock: () -> Unit,
        onExposureChanged: (Float) -> Unit,
        onZoomChanged: (Float) -> Unit,
        onNightToggled: (Boolean) -> Unit,
        onHDRToggled: (Boolean) -> Unit,
        onPortraitToggled: (Boolean) -> Unit,
        onFiltersToggled: () -> Unit,
        onSettingsToggled: () -> Unit,
        onSwitchCamera: () -> Unit,
        onScreenFlash: () -> Unit,
        onTimerChanged: (TimerState) -> Unit,
        onAspectRatioChanged: (Float) -> Unit,
        onGridChanged: (Boolean) -> Unit,
        onLevelChanged: (Boolean) -> Unit
    ) {
        val context = LocalContext.current

        var previewView by remember { mutableStateOf<PreviewView?>(null) }
        val imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
        val cameraControl by remember { mutableStateOf<CameraControl?>(null) }

        val zoomText = derivedStateOf {
            "Zoom: ${"%.1fx".format(zoomRatio)}"
        }

        LaunchedEffect(Unit) {
            CameraXInitializer.bindPreviewAndImageCapture(
                context,
                previewView!!.lifecycleOwner,
                previewView
            ) { ic, cc ->
                imageCapture.value = ic
                cameraControl.value = cc
                maxOpticalZoom = if (zoom100xEnabled) 100f else defaultMaxZoom
                cc.setZoomRatio(1f)
            }
        }

        fun setZoom(ratio: Float) {
            val clamped = ratio.coerceIn(1f, maxOpticalZoom)
            zoomRatio = clamped
            cameraControl.value?.setZoomRatio(clamped) ?: run { }
            hapticClick()
            onZoomChanged(clamped)
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Premium Camera") },
                    actions = {
                        Icons.HapticIconButton(
                            onClick = { /* Pro mode */ },
                            icon = { Icons.SettingsIcon(tint = Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = onFlashToggle,
                            icon = {
                                when (flashMode) {
                                    ImageCapture.FLASH_MODE_ON -> Icons.FlashOnIcon(tint = Color.White)
                                    ImageCapture.FLASH_MODE_OFF -> Icons.FlashOffIcon(tint = Color.White)
                                    else -> Icons.FlashAutoIcon(tint = Color.White)
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = { onSwitchCamera() },
                            icon = { Icons.SwitchCameraIcon(tint = Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = onScreenFlash,
                            icon = { Icons.FlashlightIcon(tint = if (screenFlashEnabled) Color(0xFF00C853) else Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = { onNightToggled(!showNight) },
                            icon = { Icons.NightLightIcon(tint = Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = { onHDRToggled(!showHDR) },
                            icon = { Icons.HdrIcon(tint = Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = { onPortraitToggled(!showPortrait) },
                            icon = { Icons.PortraitIcon(tint = Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = onFiltersToggled,
                            icon = { Icons.FilterIcon(tint = Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                        Icons.HapticIconButton(
                            onClick = onSettingsToggled,
                            icon = { Icons.SettingsIcon(tint = Color.White) },
                            modifier = Modifier.size(48.dp)
                        )
                    }
                )
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Preview with tap-to-focus overlay
                Box(modifier = Modifier.fillMaxSize()) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                setAspectRatio(PreviewView.ASPECT_RATIO_16_9)
                            }
                        },
                        update = { view ->
                            previewView = view
                            CameraXInitializer.bindPreview(
                                context,
                                view.lifecycleOwner,
                                view
                            ) { ic, cc ->
                                imageCapture.value = ic
                                cameraControl.value = cc
                            }
                        },
                        key = previewView
                    ) { }

                    // Tap to focus/exposure overlay
                    FocusExposureController(
                        cameraControl = cameraControl.value,
                        onFocusExposure = { x, y ->
                            Toast.makeText(context, "Focus & Exposure set", Toast.LENGTH_SHORT).show()
                        }
                    )

                    // Grid overlay
                    GridOverlay(enabled = gridEnabled)

                    // Level overlay
                    LevelOverlay(enabled = levelEnabled)

                    // Screen flash overlay
                    if (screenFlashEnabled) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            background = Color.White
                        )
                    }
                }

                // Timer overlay
                TimerOverlay(
                    timerSeconds = when (timerState) {
                        TimerState.OFF -> 0
                        TimerState.THREE_SEC -> 3
                        TimerState.TEN_SEC -> 10
                    },
                    onTimerComplete = {
                        capturePhoto(imageCapture)
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Capture button
                Button(
                    onClick = {
                        if (timerState == TimerState.OFF) {
                            capturePhoto(imageCapture)
                        } else {
                            // Timer will auto-capture
                            hapticClick()
                        }
                    },
                    modifier = Modifier.size(84.dp).background(MaterialTheme.colorScheme.primary),
                    shape = MaterialTheme.shapes.large
                ) {
                    Icons.CameraIcon(modifier = Modifier.size(32.dp), tint = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Zoom row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ZoomIconButton("0.5x", 0.5f) { setZoom(0.5f) }
                    ZoomIconButton("1x", 1f) { setZoom(1f) }
                    ZoomIconButton("2x", 2f) { setZoom(2f) }
                    ZoomIconButton("5x", 5f) { setZoom(5f) }
                    if (zoom100xEnabled) {
                        ZoomIconButton("100x", 100f) { setZoom(100f) }
                    }
                }

                Slider(
                    value = zoomRatio,
                    onValueChange = { setZoom(it) },
                    valueRange = 1f..maxOpticalZoom,
                    modifier = Modifier.width(220.dp).padding(horizontal = 16.dp)
                )
                Text(
                    text = zoomText.value,
                    style = MaterialTheme.typography.body2,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // AE / AF lock
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LockIconButton("AE", aeLock) { toggleAELock() }
                    LockIconButton("AF", afLock) { toggleAFLock() }
                }

                // Exposure compensation
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icons.ExposureIcon(tint = Color.White)
                    Slider(
                        value = exposureCompensation,
                        onValueChange = { newVal ->
                            exposureCompensation = newVal
                            cameraControl.value?.setExposureCompensation(newVal) ?: run { }
                        },
                        valueRange = -2f..2f,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "EV: ${"%.1f".format(exposureCompensation)}",
                    style = MaterialTheme.typography.body2,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Timer selector
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TimerButton("Off", TimerState.OFF) { onTimerChanged(TimerState.OFF) }
                    TimerButton("3s", TimerState.THREE_SEC) { onTimerChanged(TimerState.THREE_SEC) }
                    TimerButton("10s", TimerState.TEN_SEC) { onTimerChanged(TimerState.TEN_SEC) }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Burst button
                Button(
                    onClick = { burstPhoto(imageCapture); hapticClick() },
                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icons.CameraIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Burst (3)")
                    }
                }

                // Video button
                Button(
                    onClick = {
                        // Navigate to VideoScreen
                        val intent = android.content.Intent(this@CameraPreviewScreen, com.example.premiumcamera.ui.VideoScreen::class.java)
                        startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icons.VideoCameraIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Video")
                    }
                }
            }
        }

        // Overlays
        if (showNight) {
            NightOverlay(
                onCapture = {
                    nightViewModel?.captureNightMode(imageCapture) { uri ->
                        Toast.makeText(LocalContext.current, "Night photo saved", Toast.LENGTH_SHORT).show()
                    }
                },
                onClose = { showNight = false }
            )
        } else if (showHDR) {
            HDROverlay(
                onCapture = { },
                onClose = { showHDR = false }
            )
        } else if (showPortrait) {
            PortraitOverlay(
                onCapture = { },
                onClose = { showPortrait = false }
            )
        } else if (showFilters) {
            FilterOverlay(
                onFilterSelected = { },
                onClose = { showFilters = false }
            )
        } else if (showSettings) {
            SettingsOverlay(
                onClose = { showSettings = false }
            )
        }
    }

    // Zoom button with icon
    @Composable
    private fun ZoomIconButton(label: String, ratio: Float, onClick: () -> Unit) {
        Column(
            modifier = Modifier.size(72.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icons.HapticIconButton(
                onClick = { onClick() },
                icon = {
                    if (ratio >= 100f) Icons.ZoomInIcon(tint = Color.White)
                    else if (ratio <= 1f) Icons.ZoomOutIcon(tint = Color.White)
                    else Icons.ZoomInIcon(tint = Color.White)
                },
                modifier = Modifier.size(40.dp)
            )
            Text(text = label, style = MaterialTheme.typography.caption, color = Color.White)
        }
    }

    // Lock button with icon
    @Composable
    private fun LockIconButton(label: String, locked: Boolean, onClick: () -> Unit) {
        Column(
            modifier = Modifier.size(72.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icons.HapticIconButton(
                onClick = { onClick() },
                icon = { if (locked) Icons.LockOpenIcon(tint = Color.White) else Icons.LockIcon(tint = Color.White) },
                modifier = Modifier.size(40.dp)
            )
            Text(text = label, style = MaterialTheme.typography.caption, color = Color.White)
        }
    }

    // Timer button
    @Composable
    private fun TimerButton(label: String, state: TimerState, onClick: (TimerState) -> Unit) {
        val isSelected = timerState == state
        Column(
            modifier = Modifier.size(64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icons.HapticIconButton(
                onClick = { onClick(state) },
                icon = {
                    if (isSelected) Icons.StarIcon(filled = true, tint = Color(0xFF00C853))
                    else Icons.StarIcon(filled = false, tint = Color.White)
                },
                modifier = Modifier.size(40.dp)
            )
            Text(text = label, style = MaterialTheme.typography.caption, color = Color.White)
        }
    }

    private fun capturePhoto(imageCapture: ImageCapture?) {
        if (!errorHandler.checkStorageAndWarn()) return
        if (!errorHandler.checkThermalAndWarn()) return

        imageCapture?.takePicture(
            androidx.camera.core.ImageCapture.OutputFileOptions.Builder(
                androidx.core.content.ContentUris.withAppendedId(
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    System.currentTimeMillis()
                )
            ).build()
        ) { imageResult ->
            when (imageResult) {
                is androidx.camera.core.ImageCapture.OutputFileResults -> {
                    Toast.makeText(LocalContext.current, "Photo saved to gallery", Toast.LENGTH_SHORT).show()
                }
                is androidx.camera.core.ImageCaptureException -> {
                    Toast.makeText(LocalContext.current, "Photo capture failed: ${imageResult.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun burstPhoto(imageCapture: ImageCapture?) {
        if (imageCapture == null) return
        kotlinx.coroutines.launch {
            for (i in 1..3) {
                val file = androidx.camera.core.ImageCapture.OutputFileOptions.Builder(
                    androidx.core.content.ContentUris.withAppendedId(
                        android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        System.currentTimeMillis() + i
                    )
                ).build()
                imageCapture.takePicture(
                    file,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(result: ImageCapture.OutputFileResults) { }
                        override fun onError(e: ImageCaptureException) { }
                    }
                ).await(mainExecutor)
                delay(400)
            }
            Toast.makeText(LocalContext.current, "Burst completed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleFlash() {
        flashMode = when (flashMode) {
            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_OFF
            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_AUTO
            else -> ImageCapture.FLASH_MODE_ON
        }
        imageCapture.value?.setFlashMode(flashMode) ?: run { }
        hapticClick()
    }

    private fun toggleAELock() {
        aeLock = !aeLock
        cameraControl.value?.setAELocked(aeLock) ?: run { }
        hapticClick()
    }

    private fun toggleAFLock() {
        afLock = !afLock
        cameraControl.value?.setAFLocked(afLock) ?: run { }
        hapticClick()
    }

    @Composable
    private fun NightOverlay(onCapture: () -> Unit, onClose: () -> Unit) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Night Mode", style = MaterialTheme.typography.h6, color = Color.White)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onCapture(); onClose() }, modifier = Modifier.width(200.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Icons.NightLightIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Capture Night")
                    }
                }
                Button(onClick = onClose) {
                    Icons.CloseIcon(tint = Color.White)
                }
            }
        }
    }

    @Composable
    private fun HDROverlay(onCapture: () -> Unit, onClose: () -> Unit) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("HDR Mode", style = MaterialTheme.typography.h6, color = Color.White)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onCapture(); onClose() }, modifier = Modifier.width(200.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Icons.HdrIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Capture HDR")
                    }
                }
                Button(onClick = onClose) {
                    Icons.CloseIcon(tint = Color.White)
                }
            }
        }
    }

    @Composable
    private fun PortraitOverlay(onCapture: () -> Unit, onClose: () -> Unit) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Portrait Mode", style = MaterialTheme.typography.h6, color = Color.White)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onCapture(); onClose() }, modifier = Modifier.width(200.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Icons.PortraitIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Capture Portrait")
                    }
                }
                Button(onClick = onClose) {
                    Icons.CloseIcon(tint = Color.White)
                }
            }
        }
    }

    @Composable
    private fun FilterOverlay(onFilterSelected: (String) -> Unit, onClose: () -> Unit) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Filters", style = MaterialTheme.typography.h6, color = Color.White)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onClose, modifier = Modifier.width(200.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Icons.FilterIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Filters")
                    }
                }
                Button(onClick = onClose) {
                    Icons.CloseIcon(tint = Color.White)
                }
            }
        }
    }

    @Composable
    private fun SettingsOverlay(onClose: () -> Unit) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Settings", style = MaterialTheme.typography.h6, color = Color.White)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val intent = android.content.Intent(this@CameraPreviewScreen, com.example.premiumcamera.ui.SettingsActivity::class.java)
                        startActivity(intent)
                    },
                    modifier = Modifier.width(200.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Icons.SettingsIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Settings")
                    }
                }
                Button(onClick = onClose) {
                    Icons.CloseIcon(tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun PremiumCameraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme(
            brightness = Brightness.Dark,
            primary = Color(0xFF6750A4),
            secondary = Color(0xFFEFCF47),
            tertiary = Color(0xFF00C853),
            surface = Color(0xFF1E1E1E),
            onSurface = Color(0xFFFFFFFF),
            error = Color(0xFFFF0000),
            onError = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF3F2B6D),
            onPrimaryContainer = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFF2F3D4E),
            onSecondaryContainer = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFF0A1F25),
            onTertiaryContainer = Color(0xFFFFFFFF),
            surfaceContainerHighest = Color(0xFF1E1E1E),
            onSurfaceVariant = Color(0xB3FFFFFF),
            inverseSurface = Color(0xFFFFFFFF),
            inversePrimary = Color(0xFFB388FF),
            inverseSurfaceVariant = Color(0xB3FFFFFF)
        ),
        content = content
    )
}
