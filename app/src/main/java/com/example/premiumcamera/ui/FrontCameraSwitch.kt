package com.example.premiumcamera.ui

import androidx.camera.core.CameraSelector
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.premiumcamera.core.DeviceCapabilities

@Composable
fun FrontCameraSwitch(
    deviceCapabilities: DeviceCapabilities,
    onCameraSwitched: (isFront: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasFront = deviceCapabilities.hasFrontCamera()
    var isFront by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Surface(
            color = Color.Transparent,
            modifier = Modifier.align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = androidx.compose.foundation.layout.RowScope Modifier,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                Icons.HapticIconButton(
                    onClick = {
                        isFront = !isFront
                        onCameraSwitched(isFront)
                    },
                    icon = { Icons.SwitchCameraIcon(tint = Color.White) },
                    modifier = Modifier.size(44.dp),
                    enabled = hasFront
                )
            }
        }
    }
}
