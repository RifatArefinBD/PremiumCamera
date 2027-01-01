package com.example.premiumcamera.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.setContent
import androidx.compose.ui.unit.dp
import com.example.premiumcamera.R
import com.example.premiumcamera.ui.Icons

class CreditsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PremiumCreditsTheme { CreditsComposeScreen() }
        }
    }
}

@Composable
fun CreditsComposeScreen() {
    val ctx = LocalContext.current
    var selected by remember { mutableStateOf(0) }
    val images = 6

    val desc = arrayOf(
        "Image 1 – Rifat Arefin Chowdhury",
        "Image 2 – Rifat Arefin Chowdhury",
        "Image 3 – Rifat Arefin Chowdhury",
        "Image 4 – Rifat Arefin Chowdhury",
        "Image 5 – Rifat Arefin Chowdhury",
        "Image 6 – Rifat Arefin Chowdhury"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Credits") },
                navigationIcon = {
                    Icons.HapticIconButton(
                        onClick = { finish() },
                        icon = { Icons.BackIcon(tint = Color.White) },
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
            Text(
                text = "Premium Camera\n\n",
                style = MaterialTheme.typography.h5,
                alignment = Alignment.Center
            )
            Text(
                text = "Images and UI illustrations by:\nRifat Arefin Chowdhury\n\n",
                style = MaterialTheme.typography.body2,
                alignment = Alignment.Center
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
                content = {
                    items(images, key = { it }) { i ->
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .background(
                                        if (selected == i) Color(0xFF6750A4) else Color.Transparent
                                    )
                                    .clickable { selected = i }
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = ctx.resources.getIdentifier(
                                            "credit_image_${i + 1}",
                                            "drawable",
                                            ctx.packageName
                                        )
                                    ),
                                    contentDescription = desc[i],
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(120.dp)
                                )
                            }
                            Text(
                                text = "Image ${i + 1}",
                                style = MaterialTheme.typography.body1,
                                color = Color.Gray,
                                alignment = Alignment.BottomCenter
                            )
                        }
                    }
                }
            )
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = { finish() },
                modifier = Modifier.width(200.dp).background(MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icons.CloseIcon(tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("OK")
                }
            }
        }
    }
}

@Composable
fun PremiumCreditsTheme(content: @Composable () -> Unit) {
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
