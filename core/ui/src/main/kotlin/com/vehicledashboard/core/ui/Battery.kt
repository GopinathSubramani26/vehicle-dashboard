package com.vehicledashboard.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private const val LOW_BATTERY_PERCENT = 20
private const val GAUGE_START_ANGLE = 135f
private const val GAUGE_SWEEP_ANGLE = 270f

@Composable
fun BatteryBar(percent: Int?, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
    ) {
        Box(
            Modifier
                .fillMaxWidth(batteryFraction(percent))
                .fillMaxHeight()
                .background(batteryColor(percent), CircleShape),
        )
    }
}

/**
 * An open ring that fills up with the battery level, with [content] in the middle.
 */
@Composable
fun BatteryGauge(
    percent: Int?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val fraction by animateFloatAsState(batteryFraction(percent), label = "battery")
    val color = batteryColor(percent)
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .matchParentSize()
                .padding(8.dp),
        ) {
            val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            drawArc(trackColor, GAUGE_START_ANGLE, GAUGE_SWEEP_ANGLE, useCenter = false, style = stroke)
            if (fraction > 0f) {
                drawArc(
                    color = color,
                    startAngle = GAUGE_START_ANGLE,
                    sweepAngle = GAUGE_SWEEP_ANGLE * fraction,
                    useCenter = false,
                    style = stroke,
                )
            }
        }
        content()
    }
}

@Composable
private fun batteryColor(percent: Int?): Color =
    if (percent != null && percent <= LOW_BATTERY_PERCENT) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

private fun batteryFraction(percent: Int?): Float = (percent ?: 0) / 100f
