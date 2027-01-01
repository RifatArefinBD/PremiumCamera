package com.example.premiumcamera.ui

import androidx.compose.animation.Animatable
import androidx.compose.animation.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlin.math.roundToInt

/**
 * Self-timer overlay with countdown (Off / 3s / 10s).
 * When active, shows a large countdown number and disables capture until done.
 */
@Composable
fun TimerOverlay(
    timerSeconds: Int, // 0 = off, 3 or 10
    onTimerComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val countdown = remember { Animatable(timerSeconds.toFloat()) }
    val isRunning = remember { mutableStateOf(false) }
    val owner = LocalLifecycleOwner.current

    // Start countdown when timer is set and not already running
    LaunchedEffect(timerSeconds, isRunning.value) {
        if (timerSeconds > 0 && !isRunning.value) {
            isRunning.value = true
            countdown.animateTo(
                targetValue = 0f,
                animationSpec = androidx.compose.animation.tween(
                    durationMillis = timerSeconds * 1000
                )
            ) { fraction ->
                timerSeconds - (timerSeconds * fraction).roundToInt()
            }
            isRunning.value = false
            onTimerComplete()
        }
    }

    // Cleanup on lifecycle destroy
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) {
                countdown.cancelAnimations()
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (timerSeconds > 0 && isRunning.value) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color(0xAA000000.copy(alpha = 0.7f)))
                    .clip(MaterialTheme.shapes.medium)
            ) {
                Text(
                    text = "${countdown.value.roundToInt()}",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Timer button state enum.
 */
enum class TimerState {
    OFF, THREE_SEC, TEN_SEC
}
