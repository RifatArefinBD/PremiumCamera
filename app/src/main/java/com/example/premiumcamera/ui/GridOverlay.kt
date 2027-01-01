package com.example.premiumcamera.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

/**
 * Rule-of-thirds grid overlay (3x3 lines).
 * Shown when grid is enabled in settings.
 */
@Composable
fun GridOverlay(
    enabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val width = size.width
            val height = size.height

            // Vertical lines at 1/3 and 2/3
            drawLine(
                color = Color(0x80FFFFFF),
                startX = width / 3f,
                startY = 0f,
                endX = width / 3f,
                endY = height,
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = Color(0x80FFFFFF),
                startX = 2f * width / 3f,
                startY = 0f,
                endX = 2f * width / 3f,
                endY = height,
                strokeWidth = 2.dp.toPx()
            )

            // Horizontal lines at 1/3 and 2/3
            drawLine(
                color = Color(0x80FFFFFF),
                startX = 0f,
                startY = height / 3f,
                endX = width,
                endY = height / 3f,
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = Color(0x80FFFFFF),
                startX = 0f,
                startY = 2f * height / 3f,
                endX = width,
                endY = 2f * height / 3f,
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}
