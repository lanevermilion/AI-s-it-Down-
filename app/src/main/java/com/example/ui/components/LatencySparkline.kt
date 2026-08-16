package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CapacityHistoryPoint
import kotlin.math.max

@Composable
fun LatencySparkline(
    history: List<CapacityHistoryPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp
) {
    if (history.size < 2) return

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val width = size.width
        val h = size.height

        val maxCap = max(100f, history.maxOfOrNull { it.capacityPercent.toFloat() } ?: 100f)
        val minCap = 0f

        val stepX = width / (history.size - 1)

        val path = Path()
        val fillPath = Path()

        history.forEachIndexed { index, point ->
            val x = index * stepX
            val normalizedY = 1f - ((point.capacityPercent - minCap) / (maxCap - minCap))
            val y = normalizedY * (h - 8f) + 4f

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (index - 1) * stepX
                val prevNormY = 1f - ((history[index - 1].capacityPercent - minCap) / (maxCap - minCap))
                val prevY = prevNormY * (h - 8f) + 4f
                val controlX = (prevX + x) / 2f
                path.cubicTo(controlX, prevY, controlX, y, x, y)
                fillPath.cubicTo(controlX, prevY, controlX, y, x, y)
            }

            if (index == history.size - 1) {
                fillPath.lineTo(x, h)
                fillPath.close()
            }
        }

        // Draw gradient fill
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.25f),
                    lineColor.copy(alpha = 0.0f)
                ),
                startY = 0f,
                endY = h
            )
        )

        // Draw line
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw current head point
        val lastPoint = history.last()
        val lastNormY = 1f - ((lastPoint.capacityPercent - minCap) / (maxCap - minCap))
        val lastY = lastNormY * (h - 8f) + 4f
        drawCircle(
            color = Color.White,
            radius = 3.5.dp.toPx(),
            center = Offset(width, lastY)
        )
        drawCircle(
            color = lineColor,
            radius = 2.dp.toPx(),
            center = Offset(width, lastY)
        )
    }
}
