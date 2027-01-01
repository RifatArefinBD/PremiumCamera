package com.example.premiumcamera.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun TimerOverlay(
    timerSeconds: Int,
    onTimerComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val countdown by remember { mutableStateOf(timerSeconds) }
    val isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerSeconds) {
        if (timerSeconds > 0 && !isRunning) {
            isRunning = true
            for (i in timerSeconds downTo 1) {
                countdown = i
                Thread.sleep(1000)
            }
            countdown = 0
            isRunning = false
            onTimerComplete()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (timerSeconds > 0) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color(0xAA000000.copy(alpha = 0.7f)))
            ) {
                Text(
                    text = countdown.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
            }
        }
    }
}

enum class TimerState {
    OFF, THREE_SEC, TEN_SEC
}
