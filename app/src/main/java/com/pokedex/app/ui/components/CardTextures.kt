package com.pokedex.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun DotGridTexture(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.30f),
    rows: Int = 3,
    cols: Int = 5
) {
    Canvas(modifier = modifier) {
        val stepX = size.width / (cols.coerceAtLeast(1))
        val stepY = size.height / (rows.coerceAtLeast(1))
        val radius = (minOf(stepX, stepY) * 0.16f).coerceIn(1.5f, 4f)
        for (r in 0 until rows) {
            val alphaFactor = 1f - (r.toFloat() / (rows + 1))
            for (c in 0 until cols) {
                drawCircle(
                    color = color.copy(alpha = color.alpha * alphaFactor),
                    radius = radius,
                    center = Offset(
                        x = (c + 0.5f) * stepX,
                        y = (r + 0.5f) * stepY
                    )
                )
            }
        }
    }
}

@Composable
fun PokeballWatermark(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.18f)
) {
    Canvas(modifier = modifier) {
        val diameter = minOf(size.width, size.height)
        val strokeWidth = diameter * 0.16f
        val radius = (diameter - strokeWidth) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer ring
        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth)
        )

        // Center dot
        drawCircle(
            color = color,
            radius = diameter * 0.13f,
            center = center
        )

        // Left & right horizontal bars
        val gap = diameter * 0.22f
        val barH = strokeWidth * 0.72f
        drawRect(
            color = color,
            topLeft = Offset(center.x - radius, center.y - barH / 2f),
            size = Size(radius - gap, barH)
        )
        drawRect(
            color = color,
            topLeft = Offset(center.x + gap, center.y - barH / 2f),
            size = Size(radius - gap, barH)
        )
    }
}
