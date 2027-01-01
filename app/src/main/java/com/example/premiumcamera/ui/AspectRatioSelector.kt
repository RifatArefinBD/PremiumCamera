package com.example.premiumcamera.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Aspect ratio selector: 1:1, 4:3, 16:9, 3:2.
 * Returns the currently selected ratio as a Float (width/height).
 */
@Composable
fun AspectRatioSelector(
    selectedRatio: Float,
    onRatioChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val ratios = listOf(
        Pair("1:1", 1f),
        Pair("4:3", 4f / 3f),
        Pair("16:9", 16f / 9f),
        Pair("3:2", 3f / 2f)
    )

    var selected by remember { mutableStateOf(selectedRatio) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
    ) {
        ratios.forEach { (label, ratio) ->
            val isSelected = (selected - ratio).absoluteValue < 0.001f
            Button(
                onClick = {
                    selected = ratio
                    onRatioChanged(ratio)
                },
                enabled = true,
                modifier = Modifier.size(64.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = label,
                    color = if (isSelected) Color.White else Color(0xB3FFFFFF),
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
