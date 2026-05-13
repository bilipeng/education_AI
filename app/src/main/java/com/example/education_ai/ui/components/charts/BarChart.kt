package com.example.education_ai.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class BarChartData(
    val label: String,
    val value: Float,
)

@Composable
fun BarChart(
    data: List<BarChartData>,
    modifier: Modifier = Modifier,
    barColor: Color = Color(0xFF004AC6),
    gridColor: Color = Color(0xFFE0E0E0),
) {
    if (data.isEmpty()) return

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        val maxValue = data.maxOf { it.value }.coerceAtLeast(1f)
        val padding = 40f
        val barWidth = (size.width - 2 * padding) / data.size * 0.6f
        val gap = (size.width - 2 * padding) / data.size * 0.4f

        // Draw grid
        for (i in 0..4) {
            val y = padding + (size.height - 2 * padding) * (1 - i / 4f)
            drawLine(gridColor, Offset(padding, y), Offset(size.width - padding, y), strokeWidth = 1f)
        }

        // Draw bars
        data.forEachIndexed { index, item ->
            val x = padding + (barWidth + gap) * index + gap / 2
            val barHeight = (size.height - 2 * padding) * (item.value / maxValue)
            val y = size.height - padding - barHeight

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4f, 4f),
            )
        }
    }
}
