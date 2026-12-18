package com.example.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class AdaptiveMetrics(
    val isLandscape: Boolean,
    val isCompactHeight: Boolean,
    val uiScale: Float
) {
    companion object {
        fun calculate(maxWidth: Dp, maxHeight: Dp, autoScaleEnabled: Boolean): AdaptiveMetrics {
            val isLandscape = maxWidth > maxHeight
            val shortest = minOf(maxWidth.value, maxHeight.value)
            val isCompactHeight = maxHeight < 480.dp
            val computedScale = if (autoScaleEnabled) {
                (shortest / 400f).coerceIn(0.78f, 1.38f)
            } else {
                1.0f
            }
            return AdaptiveMetrics(
                isLandscape = isLandscape,
                isCompactHeight = isCompactHeight,
                uiScale = computedScale
            )
        }
    }
}
