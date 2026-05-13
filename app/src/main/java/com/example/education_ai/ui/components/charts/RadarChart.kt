package com.example.education_ai.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

data class RadarChartData(
    val label: String,
    val value: Float, // 0f - 1f
)

@Composable
fun RadarChart(
    data: List<RadarChartData>,
    modifier: Modifier = Modifier,
    fillColor: Color = Color(0x33004AC6),
    strokeColor: Color = Color(0xFF004AC6),
    gridColor: Color = Color(0xFFE0E0E0),
) {
    if (data.size < 3) return

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = minOf(centerX, centerY) * 0.7f
        val sides = data.size
        val angleStep = 2 * Math.PI / sides

        // Draw grid (3 levels)
        for (level in 1..3) {
            val r = radius * level / 3
            val gridPath = Path()
            for (i in 0 until sides) {
                val angle = angleStep * i - Math.PI / 2
                val x = centerX + r * cos(angle).toFloat()
                val y = centerY + r * sin(angle).toFloat()
                if (i == 0) gridPath.moveTo(x, y) else gridPath.lineTo(x, y)
            }
            gridPath.close()
            drawPath(gridPath, gridColor, style = Stroke(width = 1f))
        }

        // Draw axis lines
        for (i in 0 until sides) {
            val angle = angleStep * i - Math.PI / 2
            val x = centerX + radius * cos(angle).toFloat()
            val y = centerY + radius * sin(angle).toFloat()
            drawLine(gridColor, Offset(centerX, centerY), Offset(x, y), strokeWidth = 1f)
        }

        // Draw data polygon
        val dataPath = Path()
        data.forEachIndexed { index, item ->
            val angle = angleStep * index - Math.PI / 2
            val r = radius * item.value.coerceIn(0f, 1f)
            val x = centerX + r * cos(angle).toFloat()
            val y = centerY + r * sin(angle).toFloat()
            if (index == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
        }
        dataPath.close()
        drawPath(dataPath, fillColor)
        drawPath(dataPath, strokeColor, style = Stroke(width = 2f))

        // Draw data points
        data.forEachIndexed { index, item ->
            val angle = angleStep * index - Math.PI / 2
            val r = radius * item.value.coerceIn(0f, 1f)
            val x = centerX + r * cos(angle).toFloat()
            val y = centerY + r * sin(angle).toFloat()
            drawCircle(strokeColor, radius = 4f, center = Offset(x, y))
        }
    }
}
