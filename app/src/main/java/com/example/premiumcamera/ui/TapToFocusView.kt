package com.example.premiumcamera.ui

import androidx.camera.core.CameraControl
import androidx.camera.core.FocusMeteringAction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawArc
import androidx.compose.ui.graphics.drawscope.drawCircle
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.coerceIn

/**
 * Tap-to-focus and tap-to-expose overlay.
 * User taps anywhere on the preview to set focus/exposure point.
 * Shows a focus ring animation at the tap location.
 */
@Composable
fun TapToFocusView(
    onFocusExposure: (x: Float, y: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var focusPoint by remember { mutableStateOf<FocusPoint?>(null) }
    var animationProgress by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitFirstDown { offset ->
                    val x = (offset.x / size.width).coerceIn(0f, 1f)
                    val y = (offset.y / size.height).coerceIn(0f, 1f)
                    focusPoint = FocusPoint(x, y)
                    animationProgress = 0f
                    onFocusExposure(x, y)
                }
            }
    ) {
        focusPoint?.let { point ->
            FocusRing(
                centerX = point.x,
                centerY = point.y,
                progress = animationProgress
            )
        }
    }
}

/**
 * Focus point data class.
 */
data class FocusPoint(val x: Float, val y: Float)

/**
 * Animated focus ring drawn at tap location.
 */
@Composable
private fun FocusRing(centerX: Float, centerY: Float, progress: Float) {
    val size = 80.dp
    Box(
        modifier = Modifier
            .size(size)
            .wrapContentSize(Alignment.Center)
            .graphicsLayer {
                translationX = centerX * this.size.width - size.toPx() / 2f
                translationY = centerY * this.size.height - size.toPx() / 2f
                alpha = (1f - progress).coerceIn(0f, 1f)
                scaleX = 1f + progress
                scaleY = 1f + progress
            }
    ) {
        Surface(
            color = Color.Transparent,
            modifier = Modifier.fillMaxSize()
        ) {
            val radius = size.toPx() / 2f * 0.8f
            drawArc(
                color = Color(0xFF00C853),
                startAngle = 0f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(-radius, -radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 4f)
            )
            drawCircle(
                color = Color(0xFF00C853),
                radius = 4f,
                center = Offset(0f, 0f)
            )
            drawLine(
                color = Color(0xFF00C853),
                start = Offset(-12f, 0f),
                end = Offset(12f, 0f),
                strokeWidth = 2f
            )
            drawLine(
                color = Color(0xFF00C853),
                start = Offset(0f, -12f),
                end = Offset(0f, 12f),
                strokeWidth = 2f
            )
        }
    }
}

/**
 * Composable that binds tap-to-focus/exposure to CameraX CameraControl.
 * Pass your CameraControl instance; taps trigger AF+AE on the metering point.
 */
@Composable
fun FocusExposureController(
    cameraControl: CameraControl?,
    onFocusExposure: (x: Float, y: Float) -> Unit
) {
    TapToFocusView(onFocusExposure = { x, y ->
        // Build metering point at normalized coordinates (0-1)
        val meteringAction = FocusMeteringAction.Builder(
            x, y, 1.0f
        ).apply {
            addFlag(FocusMeteringAction.FLAG_AF)
            addFlag(FocusMeteringAction.FLAG_AE)
        }.build()
        cameraControl?.startFocusAndMetering(meteringAction)
        onFocusExposure(x, y)
    })
}
