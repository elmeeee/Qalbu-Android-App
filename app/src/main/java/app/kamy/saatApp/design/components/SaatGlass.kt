package app.kamy.saatApp.design.components

import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** A light edge and a soft tint for surfaces that sit above app content. */
fun Modifier.saatGlassPanel(): Modifier = composed {
    this.drawWithContent {
        drawRect(Brush.verticalGradient(
            listOf(Color.White.copy(alpha = .24f), Color.Transparent),
            startY = 0f, endY = size.height * .65f
        ))
        drawContent()
    }
}

/** Draw a blurred copy of the content behind a floating surface on Android 12+. */
fun Modifier.saatGlassBackdrop(backdrop: GraphicsLayer): Modifier = composed {
    val density = LocalDensity.current
    val blurred = rememberGraphicsLayer()
    val effect = remember(density) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) with(density) {
            BlurEffect(14.dp.toPx(), 14.dp.toPx(), TileMode.Clamp)
        } else null
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    this.onGloballyPositioned { origin = it.positionInRoot() }
        .drawWithContent {
            if (effect != null) {
                blurred.renderEffect = effect
                blurred.record { drawLayer(backdrop) }
                translate(-origin.x, -origin.y) { drawLayer(blurred) }
            }
                    val tint = Color(0xFFF8F7ED)
            drawRect(Brush.verticalGradient(listOf(
                tint.copy(alpha = if (effect == null) .97f else .73f),
                tint.copy(alpha = if (effect == null) .97f else .86f)
            )))
            drawContent()
        }
}
