package app.kamy.saatApp.features.tools.dhikr

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import app.kamy.saatApp.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.domain.tasbih.TasbihGeometry
import app.kamy.saatApp.domain.tasbih.TasbihSkyMood
import app.kamy.saatApp.domain.tasbih.TasbihTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val NebulaPalettes = listOf(
    listOf(Color(0xFF0E1B4D), Color(0xFF2E5BFF), Color(0xFF7BE3FF)),
    listOf(Color(0xFF2E1047), Color(0xFF9333EA), Color(0xFFF9A8D4)),
    listOf(Color(0xFF06322B), Color(0xFF0D9488), Color(0xFF6EE7B7)),
    listOf(Color(0xFF3E190C), Color(0xFFEA580C), Color(0xFFFCD34D)),
    listOf(Color(0xFF1E1B4B), Color(0xFF6366F1), Color(0xFFC4B5FD)),
    listOf(Color(0xFF3F1228), Color(0xFFDB2777), Color(0xFFFBCFE8)),
    listOf(Color(0xFF0A2A3B), Color(0xFF0284C7), Color(0xFFBAE6FD))
)

private val PastelColors = listOf(
    Color(0xFF86EFAC),
    Color(0xFFC4B5FD),
    Color(0xFFFDBA74),
    Color(0xFF7DD3FC),
    Color(0xFFFEF3C7)
)

@Composable
fun CurvedTasbihView(
    count: Int,
    target: Int,
    theme: TasbihTheme,
    skyMood: TasbihSkyMood,
    pulseKey: Int,
    onTap: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val beadImage = ImageBitmap.imageResource(theme.beadDrawable())
    val scope = rememberCoroutineScope()
    val slideOffset = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(0f) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val cycle = TasbihGeometry.cycleNumber(count, target)
    val rawProgress = TasbihGeometry.cycleProgress(count, target)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "tasbih_ring_progress"
    )

    val isDarkSky = theme == TasbihTheme.NEBULA_GLASS ||
        (theme == TasbihTheme.EMERALD_GOLD && TasbihGeometry.isDarkBackdrop(skyMood))
    val primaryTextColor = if (isDarkSky) Color(0xFFFFF8EB) else Color(0xFF1E293B)
    val mutedTextColor = if (isDarkSky) Color(0xFFF3D697).copy(alpha = 0.88f) else Color(0xFF64748B)
    val ringTrackColor = if (isDarkSky) Color.White.copy(alpha = 0.16f) else Color(0xFF124C31).copy(alpha = 0.12f)
    val ringFillColor = when (theme) {
        TasbihTheme.NEBULA_GLASS -> Color(0xFFF3D697)
        TasbihTheme.EMERALD_GOLD -> Color(0xFFF3D697)
        TasbihTheme.PASTEL_2D -> Color(0xFFD97706)
    }

    LaunchedEffect(pulseKey) {
        if (pulseKey > 0) {
            scope.launch {
                slideOffset.snapTo(1f)
                slideOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.68f,
                        stiffness = 320f
                    )
                )
            }
            scope.launch {
                rippleProgress.snapTo(0f)
                rippleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .semantics {
                contentDescription = "Hitung zikir, $count dari $target"
            }
            .pointerInput(Unit) {
                detectTapGestures { onTap() }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                        val preview = (-dragAccum / 140f).coerceIn(-0.85f, 0.85f)
                        scope.launch { slideOffset.snapTo(preview) }
                    },
                    onDragEnd = {
                        val shouldAdvance = dragAccum < -55f
                        val shouldUndo = dragAccum > 85f
                        dragAccum = 0f
                        when {
                            shouldAdvance -> onTap()
                            shouldUndo -> onDecrement()
                        }
                        scope.launch {
                            slideOffset.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    },
                    onDragCancel = {
                        dragAccum = 0f
                        scope.launch { slideOffset.animateTo(0f) }
                    }
                )
            }
    ) {
        val ringCenterYDp = maxHeight * 0.34f
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 1. Dynamic sky mood backdrop
            drawTasbihBackdrop(theme = theme, skyMood = skyMood)

            val width = size.width
            val height = size.height

            // 2. Center circular progress ring
            val ringCenter = Offset(width / 2f, height * 0.34f)
            val ringRadius = (minOf(width, height) * 0.21f).coerceIn(58.dp.toPx(), 84.dp.toPx())
            val ringStroke = 7.dp.toPx()

            drawCircle(
                color = if (isDarkSky) Color.Black.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.72f),
                radius = ringRadius,
                center = ringCenter
            )
            drawCircle(
                color = ringTrackColor,
                radius = ringRadius,
                center = ringCenter,
                style = Stroke(width = ringStroke)
            )
            drawArc(
                color = ringFillColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(ringCenter.x - ringRadius, ringCenter.y - ringRadius),
                size = Size(ringRadius * 2f, ringRadius * 2f),
                style = Stroke(width = ringStroke, cap = StrokeCap.Round)
            )

            // 3. Curved bead track geometry
            val arcCenterY = height * 0.78f
            val arcLift = height * 0.24f
            val horizontalSpread = width * 0.54f
            val baseBeadRadius = (minOf(width, height) * 0.115f).coerceIn(28.dp.toPx(), 44.dp.toPx())

            // Cord / Rope behind beads
            val cordPath = Path()
            val cordSteps = 28
            for (i in 0..cordSteps) {
                val u = -1.15f + (2.30f * i / cordSteps)
                val x = width / 2f + u * horizontalSpread
                val y = arcCenterY - (u * u) * arcLift
                if (i == 0) cordPath.moveTo(x, y) else cordPath.lineTo(x, y)
            }
            val cordColor = when (theme) {
                TasbihTheme.NEBULA_GLASS -> Color(0xFFD9B675).copy(alpha = 0.65f)
                TasbihTheme.EMERALD_GOLD -> Color(0xFFD6A84F).copy(alpha = 0.80f)
                TasbihTheme.PASTEL_2D -> Color(0xFF3E352B).copy(alpha = 0.85f)
            }
            drawPath(
                path = cordPath,
                color = cordColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Center tap ripple halo
            val ripple = rippleProgress.value
            if (ripple in 0.01f..0.99f) {
                val rippleAlpha = (1f - ripple) * 0.45f
                drawCircle(
                    color = ringFillColor.copy(alpha = rippleAlpha),
                    radius = baseBeadRadius * (1.15f + ripple * 1.15f),
                    center = Offset(width / 2f, arcCenterY),
                    style = Stroke(width = (3f * (1f - ripple) + 0.5f).dp.toPx())
                )
            }

            // 4. Draw miniature spacer beads between main beads
            val phase = slideOffset.value
            for (slot in -TasbihGeometry.HALF_VISIBLE_SLOTS - 1..TasbihGeometry.HALF_VISIBLE_SLOTS) {
                val midOffset = slot + 0.5f + phase
                val metrics = TasbihGeometry.beadMetrics(midOffset)
                if (metrics.alpha <= 0.02f) continue
                val cx = width / 2f + metrics.normalizedX * horizontalSpread
                val cy = arcCenterY + metrics.normalizedY * arcLift
                val spacerRadius = baseBeadRadius * 0.22f * metrics.scale
                drawSpacerBead(
                    center = Offset(cx, cy),
                    radius = spacerRadius,
                    alpha = metrics.alpha,
                    theme = theme
                )
            }

            // 5. Draw main beads (outer first so center bead always overlaps cleanly)
            val slots = (-TasbihGeometry.HALF_VISIBLE_SLOTS - 1..TasbihGeometry.HALF_VISIBLE_SLOTS + 1)
                .sortedByDescending { abs(it + phase) }

            for (slot in slots) {
                val animatedSlot = slot + phase
                val metrics = TasbihGeometry.beadMetrics(animatedSlot)
                if (metrics.alpha <= 0.02f) continue

                val globalBeadIndex = (count + slot).coerceAtLeast(0)
                val cx = width / 2f + metrics.normalizedX * horizontalSpread
                val cy = arcCenterY + metrics.normalizedY * arcLift
                val radius = baseBeadRadius * metrics.scale
                val isImam = TasbihGeometry.isImamBead(globalBeadIndex, target)

                // Soft grounding shadow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.28f * metrics.alpha),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy + radius * 0.55f),
                        radius = radius * 1.15f
                    ),
                    radius = radius * 1.15f,
                    center = Offset(cx, cy + radius * 0.55f)
                )

                drawBead(
                    beadImage = beadImage,
                    theme = theme,
                    center = Offset(cx, cy),
                    radius = radius,
                    beadIndex = globalBeadIndex,
                    rotationDegrees = metrics.rotationDegrees,
                    alpha = metrics.alpha,
                    isImam = isImam,
                    isCenter = metrics.isCenter
                )
            }
        }

        // Crisp typographic readout mathematically dead-centered inside progress ring
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = ringCenterYDp - 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (cycle > 1) {
                Text(
                    text = "Siklus $cycle",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ringFillColor
                )
            } else {
                Spacer(Modifier.height(14.dp))
            }
            Text(
                text = count.toString(),
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = primaryTextColor
            )
            Text(
                text = "dari $target",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = mutedTextColor
            )
        }

        // Subtle gesture hint at bottom edge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = "Ketuk atau geser butir · geser kanan untuk -1",
                fontSize = 11.sp,
                color = mutedTextColor.copy(alpha = 0.78f),
                modifier = Modifier.offset(y = 0.dp)
            )
        }
    }
}

private fun DrawScope.drawTasbihBackdrop(
    theme: TasbihTheme,
    skyMood: TasbihSkyMood
) {
    val gradientColors = when (theme) {
        TasbihTheme.PASTEL_2D -> listOf(Color(0xFFFFF8EC), Color(0xFFF6EBD5))
        TasbihTheme.NEBULA_GLASS -> when (skyMood) {
            TasbihSkyMood.SUBUH -> listOf(Color(0xFF0B1530), Color(0xFF1E3A5F), Color(0xFF6B4C6A))
            TasbihSkyMood.DZUHUR -> listOf(Color(0xFF0C2233), Color(0xFF16435C), Color(0xFF286073))
            TasbihSkyMood.ASHAR -> listOf(Color(0xFF1A2538), Color(0xFF47374F), Color(0xFF9E5A3C))
            TasbihSkyMood.MAGHRIB -> listOf(Color(0xFF151430), Color(0xFF4A2545), Color(0xFFB4533C))
            TasbihSkyMood.ISYA -> listOf(Color(0xFF060E1F), Color(0xFF0F223A), Color(0xFF133B36))
        }
        TasbihTheme.EMERALD_GOLD -> when (skyMood) {
            TasbihSkyMood.DZUHUR, TasbihSkyMood.ASHAR -> listOf(Color(0xFFF2F7F4), Color(0xFFE0EFE8))
            else -> listOf(Color(0xFF0B2A22), Color(0xFF123F33), Color(0xFF1C5343))
        }
    }
    drawRect(brush = Brush.verticalGradient(gradientColors))

    // Ambient twinkling micro-stars for cosmic/night mood
    if (theme == TasbihTheme.NEBULA_GLASS || (theme == TasbihTheme.EMERALD_GOLD && TasbihGeometry.isDarkBackdrop(skyMood))) {
        val starCount = 26
        for (i in 0 until starCount) {
            val sx = ((i * 73 + 19) % 100) / 100f * size.width
            val sy = ((i * 41 + 11) % 62) / 100f * size.height
            val sr = if (i % 4 == 0) 2.2f else 1.2f
            drawCircle(
                color = Color(0xFFFFF4D6).copy(alpha = 0.16f + (i % 5) * 0.08f),
                radius = sr.dp.toPx(),
                center = Offset(sx, sy)
            )
        }
    }
}

private fun DrawScope.drawSpacerBead(
    center: Offset,
    radius: Float,
    alpha: Float,
    theme: TasbihTheme
) {
    when (theme) {
        TasbihTheme.PASTEL_2D -> {
            drawCircle(Color(0xFFF6C667).copy(alpha = alpha), radius, center)
            drawCircle(Color(0xFF3E352B).copy(alpha = alpha), radius, center, style = Stroke(2.dp.toPx()))
        }
        else -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF2C2).copy(alpha = alpha),
                        Color(0xFFD6A043).copy(alpha = alpha),
                        Color(0xFF7B5416).copy(alpha = alpha)
                    ),
                    center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                    radius = radius * 1.4f
                ),
                radius = radius,
                center = center
            )
        }
    }
}

internal fun TasbihTheme.beadDrawable(): Int = when (this) {
    TasbihTheme.NEBULA_GLASS -> R.drawable.saat_bead_nebula
    TasbihTheme.EMERALD_GOLD -> R.drawable.saat_bead_emerald
    TasbihTheme.PASTEL_2D -> R.drawable.saat_bead_pastel
}

private fun DrawScope.drawBead(
    beadImage: ImageBitmap,
    theme: TasbihTheme,
    center: Offset,
    radius: Float,
    beadIndex: Int,
    rotationDegrees: Float,
    alpha: Float,
    isImam: Boolean,
    isCenter: Boolean
) {
    val diameter = (radius * 2f).roundToInt().coerceAtLeast(1)
    rotate(degrees = (rotationDegrees * 0.12f).coerceIn(-12f, 12f), pivot = center) {
        drawImage(
            image = beadImage,
            dstOffset = IntOffset((center.x - diameter / 2f).roundToInt(), (center.y - diameter / 2f).roundToInt()),
            dstSize = IntSize(diameter, diameter),
            alpha = alpha
        )
    }
    if (isImam) {
        drawCircle(
            color = Color(0xFFF3D697).copy(alpha = alpha),
            radius = radius * 0.97f,
            center = center,
            style = Stroke(width = if (isCenter) 2.2.dp.toPx() else 1.4.dp.toPx())
        )
    }
}
