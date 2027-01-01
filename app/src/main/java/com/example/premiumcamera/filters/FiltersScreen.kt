package com.example.premiumcamera.filters

import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
import com.example.premiumcamera.ui.Icons

class FiltersActivity : AppCompatActivity() {

    private val pickLutLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val uri: Uri = result.data?.data ?: return
                FilterRepository(applicationContext).addImportedLut(uri)
                recreate()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PremiumFiltersTheme {
                FiltersComposeScreen(
                    onFilterSelected = { filter ->
                        android.widget.Toast.makeText(this, "Filter: ${filter.nameRes}", android.widget.Toast.LENGTH_SHORT).show()
                    },
                    onIntensityChanged = { intensity ->
                        // update intensity
                    },
                    onImportLut = {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/x-cube"))
                        }
                        pickLutLauncher.launch(intent)
                    },
                    onFavoriteToggled = { filterId ->
                        FilterRepository(applicationContext).toggleFavorite(filterId)
                    }
                )
            }
        }
    }
}

@Composable
fun FiltersComposeScreen(
    onFilterSelected: (FilterEntry) -> Unit,
    onIntensityChanged: (Float) -> Unit,
    onImportLut: () -> Unit,
    onFavoriteToggled: (String) -> Unit
) {
    val repository = FilterRepository(LocalContext.current)
    val filters = repository.getAllFilters()

    var selected by remember { mutableStateOf<FilterEntry?>(null) }
    var intensity by remember { mutableStateOf(1f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filters") },
                actions = {
                    Icons.HapticIconButton(
                        onClick = onImportLut,
                        icon = { Icons.FilterIcon(tint = Color.White) },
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
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
                content = {
                    items(filters, key = { it.id }) { filter ->
                        FilterCard(
                            filter = filter,
                            isSelected = selected?.id == filter.id,
                            onToggleFavorite = { onFavoriteToggled(filter.id) },
                            onSelect = { selected = filter; onFilterSelected(filter) }
                        )
                    }
                }
            )
            if (selected != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icons.FilterIcon(tint = Color.White)
                    Slider(
                        value = intensity,
                        onValueChange = { onIntensityChanged(it) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun FilterCard(
    filter: FilterEntry,
    isSelected: Boolean,
    onToggleFavorite: () -> Unit,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.size(120.dp).padding(4.dp).clickable { onSelect() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(100.dp).background(
                    if (filter.isFavorite) Color(0xFFFFD700) else Color(0xFF6750A4)
                )
            ) {
                val resName = LocalContext.current.resources.getIdentifier(
                    "filter_${filter.id.removePrefix("filter_")}",
                    "string",
                    LocalContext.current.packageName
                )
                Text(
                    text = if (resName != 0) LocalContext.current.getString(resName) else "Filter",
                    style = MaterialTheme.typography.body2,
                    color = Color.White,
                    alignment = Alignment.Center
                )
            }
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icons.HapticIconButton(
                    onClick = onToggleFavorite,
                    icon = {
                        if (filter.isFavorite) Icons.StarIcon(filled = true, tint = Color.Yellow)
                        else Icons.StarIcon(filled = false, tint = Color.White)
                    },
                    modifier = Modifier.size(40.dp)
                )
                Icons.HapticIconButton(
                    onClick = onSelect,
                    icon = { Icons.SaveIcon(tint = Color.White) },
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

@Composable
fun PremiumFiltersTheme(content: @Composable () -> Unit) {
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
