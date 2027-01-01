package com.example.premiumcamera.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Level overlay using the device's accelerometer.
 * Shows a bubble that centers when the device is level.
 */
@Composable
fun LevelOverlay(
    enabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val context = LocalContext.current
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as android.hardware.SensorManager
    val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    var roll by remember { mutableStateOf(0f) }
    var pitch by remember { mutableStateOf(0f) }

    DisposableEffect(sensorManager, accelerometer) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                // Calculate roll and pitch in degrees
                roll = (atan2(y, z) * 180 / PI).toFloat()
                pitch = (atan2(-x, sqrt(y * y + z * z)) * 180 / PI).toFloat()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height / 2f

            // Draw level circle outline
            drawCircle(
                color = Color(0x80FFFFFF),
                radius = 60.dp.toPx(),
                center = Offset(centerX, centerY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
            )

            // Calculate bubble offset based on roll/pitch
            val maxOffset = 40f
            val bubbleX = centerX + (roll / 45f).coerceIn(-1f, 1f) * maxOffset
            val bubbleY = centerY + (pitch / 45f).coerceIn(-1f, 1f) * maxOffset

            // Color changes when level
            val isLevel = abs(roll) < 2f && abs(pitch) < 2f
            val bubbleColor = if (isLevel) Color(0xFF00C853) else Color(0x80FFFFFF)

            drawCircle(
                color = bubbleColor,
                radius = 12.dp.toPx(),
                center = Offset(bubbleX, bubbleY)
            )
        }
    }
}

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt
import androidx.compose.ui.geometry.Offset
