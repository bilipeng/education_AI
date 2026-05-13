package com.example.education_ai.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class LineChartData(
    val label: String,
    val value: Float,
)

@Composable
fun LineChart(
    data: List<LineChartData>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF004AC6),
    pointColor: Color = Color(0xFF004AC6),
    gridColor: Color = Color(0xFFE0E0E0),
) {
    if (data.isEmpty()) return

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        val maxValue = data.maxOf { it.value }.coerceAtLeast(1f)
        val minValue = 0f
        val range = maxValue - minValue

        val stepX = size.width / (data.size - 1).coerceAtLeast(1)
        val padding = 40f

        // Draw grid lines
        for (i in 0..4) {
            val y = padding + (size.height - 2 * padding) * (1 - i / 4f)
            drawLine(
                color = gridColor,
                start = Offset(padding, y),
                end = Offset(size.width - padding, y),
                strokeWidth = 1f,
            )
        }

        // Draw line path
        val path = Path()
        data.forEachIndexed { index, item ->
            val x = padding + stepX * index
            val y = padding + (size.height - 2 * padding) * (1 - (item.value - minValue) / range)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, lineColor, style = Stroke(width = 3f, cap = StrokeCap.Round))

        // Draw points
        data.forEachIndexed { index, item ->
            val x = padding + stepX * index
            val y = padding + (size.height - 2 * padding) * (1 - (item.value - minValue) / range)
            drawCircle(pointColor, radius = 5f, center = Offset(x, y))
        }
    }
}
