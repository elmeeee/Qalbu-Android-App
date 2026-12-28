package app.kamy.saatApp.design.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

/** A quiet geometric detail for the edge of a dark editorial surface. */
fun Modifier.saatEditorialPattern(): Modifier = drawBehind {
    val center = Offset(size.width * .94f, size.height * .42f)
    val unit = size.height.coerceAtMost(size.width) * .22f
    if (unit > 0f) {
        val ink = Color.White.copy(alpha = .12f)
        for (index in 1..4) {
            val radius = unit * index * .62f
            drawCircle(ink, radius, center, style = Stroke(width = 1.dp.toPx()))
            rotate(45f, center) {
                drawRect(ink, topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(width = 1.dp.toPx()))
            }
        }
    }
}
