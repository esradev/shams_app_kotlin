package ir.wpstorm.shams.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicPattern(
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color,
    alpha: Float = 0.12f
) {
    Canvas(modifier = modifier) {
        val spacing = 76.dp.toPx()
        val outerRadius = 17.dp.toPx()
        val innerRadius = 8.dp.toPx()
        val strokeWidth = 1.dp.toPx()

        var centerY = spacing / 2f
        while (centerY < size.height + spacing) {
            var centerX = spacing / 2f
            while (centerX < size.width + spacing) {
                val star = Path()
                repeat(16) { index ->
                    val angle = -PI / 2 + index * PI / 8
                    val radius = if (index % 2 == 0) outerRadius else innerRadius
                    val point = Offset(
                        x = centerX + cos(angle).toFloat() * radius,
                        y = centerY + sin(angle).toFloat() * radius
                    )
                    if (index == 0) star.moveTo(point.x, point.y) else star.lineTo(point.x, point.y)
                }
                star.close()
                drawPath(star, color.copy(alpha = alpha), style = Stroke(strokeWidth))
                centerX += spacing
            }
            centerY += spacing
        }
    }
}
