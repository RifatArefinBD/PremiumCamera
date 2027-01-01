package com.example.premiumcamera.ui

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp

/**
 * Performance utilities to prevent lag on older devices.
 */

/**
 * Creates a stable key for LazyList items to prevent unnecessary recomposition.
 */
fun <T> stableKey(item: T): Any = item as Any

/**
 * Debounce helper for slider changes – avoids excessive camera updates while dragging.
 */
class DebounceState<T>(
    private val initialValue: T,
    private val delayMs: Long = 150
) {
    private var value = initialValue
    private var lastUpdate = 0L

    fun set(newValue: T, onChange: (T) -> Unit, currentTime: Long = System.currentTimeMillis()) {
        value = newValue
        if (currentTime - lastUpdate >= delayMs) {
            lastUpdate = currentTime
            onChange(newValue)
        }
    }

    fun get(): T = value
}

/**
 * Zoom state that only recomposes when the value actually changes significantly.
 */
class ZoomState(
    private var currentZoom: Float = 1f,
    private val maxZoom: Float = 5f,
    private val minZoom: Float = 1f,
    private val step: Float = 0.1f
) {
    fun set(zoom: Float) {
        currentZoom = zoom.coerceIn(minZoom, maxZoom)
    }

    fun get(): Float = currentZoom

    fun increase() {
        currentZoom = (currentZoom + step).coerceIn(minZoom, maxZoom)
    }

    fun decrease() {
        currentZoom = (currentZoom - step).coerceIn(minZoom, maxZoom)
    }

    fun isAtMax(): Boolean = currentZoom >= maxZoom - 0.01f
    fun isAtMin(): Boolean = currentZoom <= minZoom + 0.01f
}

/**
 * Remember wrapper that only updates when the value changes (prevents unnecessary recomposition).
 */
fun <T> rememberStable(value: T): T = remember(value) { value }

/**
 * Derived state helper for expensive calculations (e.g., zoom percentage text).
 */
fun derivedText(block: () -> String): State<String> = derivedStateOf { block() }
