package app.kamy.saatApp.features.tools.dhikr

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.R
import app.kamy.saatApp.domain.tasbih.TasbihGeometry
import app.kamy.saatApp.domain.tasbih.TasbihSkyMood
import app.kamy.saatApp.domain.tasbih.TasbihTheme
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class TasbihAccentPalette(
    val ringStart: Color,
    val ringEnd: Color,
    val ringTrack: Color,
    val cord: Color,
    val cordHighlight: Color,
    val primaryText: Color,
    val mutedText: Color,
    val cycleLabel: Color,
    val glow: Color
)

private fun TasbihTheme.accentPalette(): TasbihAccentPalette = when (this) {
    TasbihTheme.EMERALD_GOLD -> TasbihAccentPalette(
        ringStart = Color(0xFF0E6249),
        ringEnd = Color(0xFFD9A441),
        ringTrack = Color(0xFF0E4F3C).copy(alpha = 0.10f),
        cord = Color(0xFFBFA062).copy(alpha = 0.72f),
        cordHighlight = Color(0xFFF6E0A6).copy(alpha = 0.65f),
        primaryText = Color(0xFF14241E),
        mutedText = Color(0xFF5D6B65),
        cycleLabel = Color(0xFF9E7423),
        glow = Color(0xFFD9A441)
    )
    TasbihTheme.NEBULA_GLASS -> TasbihAccentPalette(
        ringStart = Color(0xFF3A4EA8),
        ringEnd = Color(0xFF8B5CF6),
        ringTrack = Color(0xFF3A4EA8).copy(alpha = 0.11f),
        cord = Color(0xFF8B93C4).copy(alpha = 0.68f),
        cordHighlight = Color(0xFFE0E5FF).copy(alpha = 0.65f),
        primaryText = Color(0xFF1A1D2E),
        mutedText = Color(0xFF5F647B),
        cycleLabel = Color(0xFF5A45B5),
        glow = Color(0xFF8B5CF6)
    )
    TasbihTheme.PASTEL_2D -> TasbihAccentPalette(
        ringStart = Color(0xFFC97822),
        ringEnd = Color(0xFFEAAC4B),
        ringTrack = Color(0xFF8F5A20).copy(alpha = 0.11f),
        cord = Color(0xFF6B5542).copy(alpha = 0.65f),
        cordHighlight = Color(0xFFF5D8A9).copy(alpha = 0.55f),
        primaryText = Color(0xFF2B2219),
        mutedText = Color(0xFF706153),
        cycleLabel = Color(0xFFB0681C),
        glow = Color(0xFFEAAC4B)
    )
}

/**
 * Full-bleed, frameless curved 2.5D tasbih track designed to sit directly on the
 * screen surface with zero enclosing card background and edge-to-edge cord travel.
 */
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
    val palette = remember(theme) { theme.accentPalette() }
    val scope = rememberCoroutineScope()

    val slideOffset = remember { Animatable(0f) }
    val pressScale = remember { Animatable(1f) }
    val rippleProgress = remember { Animatable(1f) }
    val celebrationProgress = remember { Animatable(1f) }
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var prevCount by remember { mutableIntStateOf(count) }
    val isCountingUp = count >= prevCount

    val cycle = TasbihGeometry.cycleNumber(count, target)
    val rawProgress = TasbihGeometry.cycleProgress(count, target)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 380f
        ),
        label = "tasbih_ring_progress"
    )

    LaunchedEffect(count) {
        if (count > 0 && count != prevCount && count % target.coerceAtLeast(1) == 0) {
            celebrationProgress.snapTo(0f)
            celebrationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
        }
        prevCount = count
    }

    LaunchedEffect(pulseKey) {
        if (pulseKey > 0) {
            launch {
                slideOffset.snapTo(0.92f)
                slideOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = 440f
                    )
                )
            }
            launch {
                rippleProgress.snapTo(0f)
                rippleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val countA11y = stringResource(R.string.tasbih_count_cd, count, target)
    BoxWithConstraints(
        modifier = modifier
            .semantics {
                contentDescription = countA11y
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        scope.launch {
                            pressScale.animateTo(
                                targetValue = 0.93f,
                                animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                            )
                        }
                        tryAwaitRelease()
                        scope.launch {
                            pressScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.65f,
                                    stiffness = 520f
                                )
                            )
                        }
                    },
                    onTap = { onTap() }
                )
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        scope.launch {
                            pressScale.animateTo(0.96f, tween(90, easing = FastOutSlowInEasing))
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                        val preview = (-dragAccum / 120f).coerceIn(-0.95f, 0.95f)
                        scope.launch { slideOffset.snapTo(preview) }
                    },
                    onDragEnd = {
                        val shouldAdvance = dragAccum < -48f
                        val shouldUndo = dragAccum > 72f
                        dragAccum = 0f
                        scope.launch {
                            pressScale.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 480f))
                        }
                        when {
                            shouldAdvance -> onTap()
                            shouldUndo -> onDecrement()
                        }
                        scope.launch {
                            slideOffset.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.78f,
                                    stiffness = 440f
                                )
                            )
                        }
                    },
                    onDragCancel = {
                        dragAccum = 0f
                        scope.launch {
                            pressScale.animateTo(1f, tween(140))
                            slideOffset.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f))
                        }
                    }
                )
            }
    ) {
        val ringCenterYDp = maxHeight * 0.30f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Minimal floating circular progress dial (no enclosing card background)
            val ringCenter = Offset(width / 2f, height * 0.30f)
            val ringRadius = (minOf(width, height) * 0.21f).coerceIn(54.dp.toPx(), 70.dp.toPx())
            val ringStroke = 6.dp.toPx()

            // Soft floating shadow halo beneath the dial
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0E3328).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(ringCenter.x, ringCenter.y + 4.dp.toPx()),
                    radius = ringRadius * 1.32f
                ),
                radius = ringRadius * 1.32f,
                center = Offset(ringCenter.x, ringCenter.y + 4.dp.toPx())
            )

            // Crisp soft-white inner dial disc
            drawCircle(
                color = Color.White.copy(alpha = 0.90f),
                radius = ringRadius,
                center = ringCenter
            )

            // Cycle completion expanding golden halo
            val celebration = celebrationProgress.value
            if (celebration in 0.01f..0.99f) {
                val cAlpha = (1f - celebration) * 0.55f
                drawCircle(
                    color = palette.glow.copy(alpha = cAlpha),
                    radius = ringRadius * (1.0f + celebration * 0.38f),
                    center = ringCenter,
                    style = Stroke(width = (3.5f * (1f - celebration) + 0.5f).dp.toPx())
                )
            }

            // Progress ring track
            drawCircle(
                color = palette.ringTrack,
                radius = ringRadius,
                center = ringCenter,
                style = Stroke(width = ringStroke)
            )

            // Active gradient progress arc
            if (animatedProgress > 0.002f) {
                val sweep = 360f * animatedProgress
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.ringStart, palette.ringEnd),
                        start = Offset(ringCenter.x - ringRadius, ringCenter.y - ringRadius),
                        end = Offset(ringCenter.x + ringRadius, ringCenter.y + ringRadius)
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(ringCenter.x - ringRadius, ringCenter.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = ringStroke, cap = StrokeCap.Round)
                )

                // Leading-edge luminous dot
                val endRad = ((-90f + sweep) * PI / 180.0)
                val dotCenter = Offset(
                    ringCenter.x + (cos(endRad) * ringRadius).toFloat(),
                    ringCenter.y + (sin(endRad) * ringRadius).toFloat()
                )
                drawCircle(
                    color = palette.ringEnd.copy(alpha = 0.28f),
                    radius = ringStroke * 1.15f,
                    center = dotCenter
                )
                drawCircle(
                    color = Color.White,
                    radius = ringStroke * 0.42f,
                    center = dotCenter
                )
            }

            // 2. Full-bleed edge-to-edge curved cord & refined smaller beads
            val arcCenterY = height * 0.75f
            val arcLift = height * 0.14f
            val horizontalSpread = width * 0.50f
            val baseBeadRadius = (minOf(width, height) * 0.088f).coerceIn(20.dp.toPx(), 27.dp.toPx())

            // Full-bleed cord stretching strictly past both screen edges (-1.10 .. +1.10)
            val cordPath = Path()
            val cordSteps = 32
            for (i in 0..cordSteps) {
                val u = -1.10f + (2.20f * i / cordSteps)
                val x = width / 2f + u * horizontalSpread
                val y = arcCenterY - (u * u) * arcLift
                if (i == 0) cordPath.moveTo(x, y) else cordPath.lineTo(x, y)
            }
            drawPath(
                path = cordPath,
                color = palette.cord,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = cordPath,
                color = palette.cordHighlight,
                style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
            )

            // Center bead subtle focus halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glow.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(width / 2f, arcCenterY),
                    radius = baseBeadRadius * 1.85f
                ),
                radius = baseBeadRadius * 1.85f,
                center = Offset(width / 2f, arcCenterY)
            )

            // Center tap ripple ring (never starts at scale 0)
            val ripple = rippleProgress.value
            if (ripple in 0.01f..0.99f) {
                val rippleAlpha = (1f - ripple) * 0.50f
                drawCircle(
                    color = palette.glow.copy(alpha = rippleAlpha),
                    radius = baseBeadRadius * (0.95f + ripple * 0.95f),
                    center = Offset(width / 2f, arcCenterY),
                    style = Stroke(width = (2.6f * (1f - ripple) + 0.5f).dp.toPx())
                )
            }

            // 3. Proportional spacer beads placed smoothly edge-to-edge
            val phase = slideOffset.value
            val slotSpacing = width / 5.4f
            for (slot in -4..4) {
                val midOffset = slot + 0.5f + phase
                val x = width / 2f + midOffset * slotSpacing
                val u = ((x - width / 2f) / horizontalSpread).coerceIn(-1.2f, 1.2f)
                val y = arcCenterY - (u * u) * arcLift
                val absDist = abs(midOffset)
                val scale = (1.0f - 0.08f * absDist).coerceIn(0.72f, 1.0f)
                val spacerRadius = baseBeadRadius * 0.17f * scale
                if (x < -spacerRadius * 2 || x > width + spacerRadius * 2) continue
                drawSpacerBead(
                    center = Offset(x, y),
                    radius = spacerRadius,
                    alpha = 1f,
                    theme = theme
                )
            }

            // 4. Main beads spanning edge-to-edge (outer first so center bead always sits in front)
            val press = pressScale.value
            val slots = (-4..4).sortedByDescending { abs(it + phase) }

            for (slot in slots) {
                val animatedSlot = slot + phase
                val cx = width / 2f + animatedSlot * slotSpacing
                val u = ((cx - width / 2f) / horizontalSpread).coerceIn(-1.25f, 1.25f)
                val cy = arcCenterY - (u * u) * arcLift
                val absSlot = abs(animatedSlot)
                val isCenter = absSlot < 0.38f

                // Refined smooth depth falloff: center bead slightly larger & proud, never huge
                val depthScale = (1.08f - 0.105f * absSlot).coerceIn(0.68f, 1.08f)
                val centerPressFactor = if (isCenter) press else (1f - (1f - press) * 0.35f)
                val radius = baseBeadRadius * depthScale * centerPressFactor
                if (cx < -radius * 1.6f || cx > width + radius * 1.6f) continue

                val globalBeadIndex = (count + slot).coerceAtLeast(0)
                val isImam = TasbihGeometry.isImamBead(globalBeadIndex, target)
                val rotationDegrees = animatedSlot * 16f

                // Soft grounded shadow onto the cream surface
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0E2B21).copy(alpha = if (isCenter) 0.24f else 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy + radius * 0.48f),
                        radius = radius * 1.12f
                    ),
                    radius = radius * 1.12f,
                    center = Offset(cx, cy + radius * 0.48f)
                )

                drawBead(
                    beadImage = beadImage,
                    center = Offset(cx, cy),
                    radius = radius,
                    rotationDegrees = rotationDegrees,
                    alpha = 1f,
                    isImam = isImam,
                    isCenter = isCenter,
                    imamRingColor = palette.glow
                )
            }
        }

        // Crisp typographic readout dead-centered inside floating progress ring
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = ringCenterYDp - 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (cycle > 1) {
                Text(
                    text = stringResource(R.string.tasbih_cycle_label, cycle),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.cycleLabel,
                    letterSpacing = 0.2.sp
                )
            } else {
                Spacer(Modifier.height(13.dp))
            }

            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    val dir = if (isCountingUp) 1 else -1
                    (slideInVertically(tween(170, easing = FastOutSlowInEasing)) { height -> dir * height / 2 } +
                        fadeIn(tween(140)))
                        .togetherWith(
                            slideOutVertically(tween(140, easing = FastOutSlowInEasing)) { height -> -dir * height / 2 } +
                                fadeOut(tween(110))
                        )
                },
                label = "tasbih_count_roll"
            ) { displayCount ->
                Text(
                    text = displayCount.toString(),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText,
                    letterSpacing = (-1.0).sp
                )
            }

            Text(
                text = stringResource(R.string.tasbih_of_target, target),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = palette.mutedText
            )
        }

        // Subtle gesture hint along bottom edge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = stringResource(R.string.tasbih_gesture_hint),
                fontSize = 11.sp,
                color = palette.mutedText.copy(alpha = 0.78f),
                letterSpacing = 0.1.sp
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
            drawCircle(Color(0xFF4C3C2E).copy(alpha = alpha * 0.75f), radius, center, style = Stroke(1.4.dp.toPx()))
        }
        else -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF4CC).copy(alpha = alpha),
                        Color(0xFFD6A043).copy(alpha = alpha),
                        Color(0xFF835B1A).copy(alpha = alpha)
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
    center: Offset,
    radius: Float,
    rotationDegrees: Float,
    alpha: Float,
    isImam: Boolean,
    isCenter: Boolean,
    imamRingColor: Color
) {
    val diameter = (radius * 2f).roundToInt().coerceAtLeast(1)
    rotate(degrees = (rotationDegrees * 0.22f).coerceIn(-16f, 16f), pivot = center) {
        drawImage(
            image = beadImage,
            dstOffset = IntOffset(
                (center.x - diameter / 2f).roundToInt(),
                (center.y - diameter / 2f).roundToInt()
            ),
            dstSize = IntSize(diameter, diameter),
            alpha = alpha
        )
    }
    if (isImam) {
        drawCircle(
            color = imamRingColor.copy(alpha = alpha * 0.92f),
            radius = radius * 0.98f,
            center = center,
            style = Stroke(width = if (isCenter) 2.dp.toPx() else 1.2.dp.toPx())
        )
    }
}
