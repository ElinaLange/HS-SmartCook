// time/Ring.kt
package hsflensburg.smartcook.home.recipes.time

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.material.MaterialTheme
import androidx.compose.foundation.layout.size

@Composable
fun Ring(progress: Float, alpha: Float, size: Dp, stroke: Dp) {
    val color = MaterialTheme.colors.primary.copy(alpha = alpha)
    Canvas(modifier = Modifier.size(size)) {
        val strokePx = stroke.toPx()
        val diameter = size.toPx()
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
            size = Size(diameter, diameter)
        )
    }
}
