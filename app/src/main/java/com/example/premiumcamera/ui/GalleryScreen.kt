package com.example.premiumcamera.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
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

class GalleryActivity : AppCompatActivity() {

    private val pickMediaLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val uri: Uri = result.data?.data ?: return
                Toast.makeText(this, "Selected: ${uri.path}", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PremiumGalleryTheme {
                GalleryComposeScreen(
                    onMediaSelected = { uri ->
                        val intent = Intent(this, EditorActivity::class.java).apply {
                            putExtra("image_uri", uri.toString())
                        }
                        startActivity(intent)
                    },
                    onShare = { uri ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_TEXT, "Check out this photo!")
                            setType("image/*")
                        }
                        if (shareIntent.resolveActivity(packageManager) != null) {
                            startActivity(shareIntent)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun GalleryComposeScreen(
    onMediaSelected: (uri: android.net.Uri) -> Unit,
    onShare: (uri: android.net.Uri) -> Unit
) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<android.net.Uri>>(emptyList()) }

    // Load MediaStore items once on composition
    val loadEffect = rememberEffectWhenChanged(Unit) {
        val resolver = context.contentResolver
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.MIME_TYPE
        )
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val cursor = resolver.query(uri, projection, null, null, MediaStore.Images.Media.DATE_ADDED + " DESC LIMIT 50")
        val result = mutableListOf<android.net.Uri>()
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID))
                    val itemUri = android.net.Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "$id")
                    result.add(itemUri)
                }
            } finally {
                cursor.close()
            }
        }
        items = result
    }

    DisposableEffect(Unit) {
        loadEffect.invoke()
        onDispose {}
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gallery") },
                actions = {
                    Icons.HapticIconButton(
                        onClick = { /* share last selected */ },
                        icon = { Icons.ShareIcon(tint = Color.White) },
                        modifier = Modifier.size(48.dp)
                    )
                }
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(items, key = { it }) { uri ->
                Card(
                    modifier = Modifier
                        .size(120.dp)
                        .padding(4.dp)
                        .clickable { onMediaSelected(uri) }
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize()
                            .background(Color(0xFF6750A4))
                    ) {
                        // Placeholder – replace with Glide/Picasso thumbnail loader
                    }
                    Text(
                        text = "IMG",
                        style = MaterialTheme.typography.body2,
                        color = Color.White,
                        alignment = Alignment.BottomEnd
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumGalleryTheme(content: @Composable () -> Unit) {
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
