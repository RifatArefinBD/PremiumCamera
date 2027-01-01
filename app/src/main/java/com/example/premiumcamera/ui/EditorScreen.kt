package com.example.premiumcamera.ui

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.premiumcamera.R
import com.example.premiumcamera.core.EditorViewModel

class EditorActivity : AppCompatActivity() {

    private val pickImageLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val uri: android.net.Uri = result.data?.data ?: return
                showEditor(uri)
            }
        }

    private fun showEditor(imageUri: android.net.Uri) {
        setContent {
            PremiumEditorTheme {
                EditorComposeScreen(
                    imageUri = imageUri,
                    onSave = { savedUri ->
                        Toast.makeText(this, "Saved to ${savedUri}", Toast.LENGTH_SHORT).show()
                    },
                    onUndo = { }
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = Intent(Intent.ACTION_PICK).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_LOCAL_ONLY, true)
        }
        pickImageLauncher.launch(intent)
    }
}

@Composable
fun EditorComposeScreen(
    imageUri: android.net.Uri,
    onSave: (uri: android.net.Uri) -> Unit,
    onUndo: () -> Unit
) {
    val viewModel: EditorViewModel = EditorViewModel()
    var crop by remember { mutableStateOf(viewModel.crop.value) }
    var rotation by remember { mutableStateOf(0) }
    var brightness by remember { mutableStateOf(0f) }
    var contrast by remember { mutableStateOf(0f) }
    var saturation by remember { mutableStateOf(0f) }
    var highlights by remember { mutableStateOf(0f) }
    var shadows by remember { mutableStateOf(0f) }
    var warmth by remember { mutableStateOf(0f) }
    var sharpness by remember { mutableStateOf(0f) }
    var grain by remember { mutableStateOf(0f) }
    var vignette by remember { mutableStateOf(0f) }
    var selectedFilter by remember { mutableStateOf(0) }
    var trimStart by remember { mutableStateOf(0f) }
    var trimEnd by remember { mutableStateOf(0f) }
    var curvePoints by remember { mutableStateOf(listOf(0f, 0f, 128f, 128f, 255f, 255f)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editor") },
                actions = {
                    Icons.HapticIconButton(
                        onClick = ::onSave,
                        icon = { Icons.SaveIcon(tint = Color.White) },
                        modifier = Modifier.size(48.dp)
                    )
                    Icons.HapticIconButton(
                        onClick = ::onUndo,
                        icon = { Icons.UndoIcon(tint = Color.White) },
                        modifier = Modifier.size(48.dp)
                    )
                }
            )
        }
    ) {
        ScrollableColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("Crop", style = MaterialTheme.typography.h6)
            CropControls(crop = { crop = it }, rotation = { rotation = it })

            Text("Light", style = MaterialTheme.typography.h6)
            LightControls(
                brightness = { brightness = it },
                contrast = { contrast = it },
                saturation = { saturation = it },
                highlights = { highlights = it },
                shadows = { shadows = it },
                warmth = { warmth = it }
            )

            Text("Curve", style = MaterialTheme.typography.h6)
            CurveEditor(points = { curvePoints = it })

            Text("Detail", style = MaterialTheme.typography.h6)
            DetailControls(
                sharpness = { sharpness = it },
                grain = { grain = it },
                vignette = { vignette = it }
            )

            Text("Filter", style = MaterialTheme.typography.h6)
            FilterSelector(selectedFilter = { selectedFilter = it }, count = 50)

            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Icons.HapticIconButton(
                    onClick = { trimStart = 0f; trimEnd = 0f; brightness = 0f; contrast = 0f; saturation = 0f },
                    icon = { Icons.ResetIcon(tint = Color.White) },
                    modifier = Modifier.size(48.dp)
                )
                Icons.HapticIconButton(
                    onClick = { /* Apply and save */ },
                    icon = { Icons.SaveIcon(tint = Color.White) },
                    modifier = Modifier.size(48.dp)
                }
            }

            if (true) {
                Text("Trim", style = MaterialTheme.typography.h6)
                TrimControls(trimStart = { trimStart = it }, trimEnd = { trimEnd = it })
            }
        }
    }
}

@Composable
fun CropControls(
    crop: (EditorViewModel.CropRect) -> Unit,
    rotation: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.CropIcon(tint = Color.White)
            Slider(
                value = crop.value.x,
                onValueChange = { x -> crop(EditorViewModel.CropRect(x, crop.value.y, crop.value.width, crop.value.height)) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.CropIcon(tint = Color.White)
            Slider(
                value = crop.value.y,
                onValueChange = { y -> crop(EditorViewModel.CropRect(crop.value.x, y, crop.value.width, crop.value.height)) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.CropIcon(tint = Color.White)
            Slider(
                value = crop.value.width,
                onValueChange = { w -> crop(EditorViewModel.CropRect(crop.value.x, crop.value.y, w, crop.value.height)) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.CropIcon(tint = Color.White)
            Slider(
                value = crop.value.height,
                onValueChange = { h -> crop(EditorViewModel.CropRect(crop.value.x, crop.value.y, crop.value.width, h)) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Icons.HapticIconButton(
                onClick = { rotation(it) },
                icon = { Icons.RotateIcon(tint = Color.White) },
                modifier = Modifier.size(48.dp)
            )
            Icons.HapticIconButton(
                onClick = { rotation(it) },
                icon = { Icons.RotateIcon(tint = Color.White) },
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
fun LightControls(
    brightness: (Float) -> Unit,
    contrast: (Float) -> Unit,
    saturation: (Float) -> Unit,
    highlights: (Float) -> Unit,
    shadows: (Float) -> Unit,
    warmth: (Float) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.BrightnessIcon(tint = Color.White)
            Slider(value = brightness, onValueChange = ::brightness, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.ContrastIcon(tint = Color.White)
            Slider(value = contrast, onValueChange = ::contrast, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.SaturationIcon(tint = Color.White)
            Slider(value = saturation, onValueChange = ::saturation, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.BrightnessIcon(tint = Color.White)
            Slider(value = highlights, onValueChange = ::highlights, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.BrightnessIcon(tint = Color.White)
            Slider(value = shadows, onValueChange = ::shadows, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.SaturationIcon(tint = Color.White)
            Slider(value = warmth, onValueChange = ::warmth, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CurveEditor(points: (List<Float>) -> Unit) {
    var pts by remember { mutableStateOf(listOf(0f, 0f, 128f, 128f, 255f, 255f)) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.CurveIcon(tint = Color.White)
            Text("Adjust curves (placeholder)", style = MaterialTheme.typography.body2)
        }
        Slider(
            value = 0.5f,
            onValueChange = { },
            modifier = Modifier.width(200.dp).padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun DetailControls(
    sharpness: (Float) -> Unit,
    grain: (Float) -> Unit,
    vignette: (Float) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.SharpenIcon(tint = Color.White)
            Slider(value = sharpness, onValueChange = ::sharpness, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.GrainIcon(tint = Color.White)
            Slider(value = grain, onValueChange = ::grain, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.VignetteIcon(tint = Color.White)
            Slider(value = vignette, onValueChange = ::vignette, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun FilterSelector(selectedFilter: (Int) -> Unit, count: Int) {
    var selected by remember { mutableStateOf(selectedFilter) }
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(8.dp),
        content = {
            items(count, key = { it }) { idx ->
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            if (selected == idx) Color(0xFFFFD700) else Color.Transparent
                        )
                        .clickable { selected = idx; selectedFilter(idx) }
                ) {
                    Text(
                        text = "Filter $idx",
                        style = MaterialTheme.typography.body2,
                        color = Color.White,
                        alignment = Alignment.Center
                    )
                }
            }
        }
    )
}

@Composable
fun TrimControls(trimStart: (Float) -> Unit, trimEnd: (Float) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.TrimIcon(tint = Color.White)
            Slider(value = trimStart, onValueChange = ::trimStart, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icons.TrimIcon(tint = Color.White)
            Slider(value = trimEnd, onValueChange = ::trimEnd, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun PremiumEditorTheme(content: @Composable () -> Unit) {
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
