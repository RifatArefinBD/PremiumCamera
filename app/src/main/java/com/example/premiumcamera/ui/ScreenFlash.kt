package com.example.premiumcamera.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun ScreenFlash(
    enabled: Boolean = false,
    durationMs: Long = 100,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        if (enabled) {
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
