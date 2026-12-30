package app.kamy.saatApp.ui.launch

import android.animation.ValueAnimator
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.kamy.saatApp.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private const val LaunchDurationMillis = 1800
private const val LaunchWidth = 540f
private const val LaunchHeight = 1200f

/**
 * Plays once when the main activity starts. Coordinates follow the motion study
 * and are scaled uniformly to the available screen width.
 */
@Composable
fun SaatLaunchAnimation(onFinished: () -> Unit) {
    val context = LocalContext.current
    val mascot = remember(context) {
        BitmapFactory.decodeResource(context.resources, R.drawable.saat_splash_mascot)
    }
    val progress = remember { Animatable(0f) }
    val finish by rememberUpdatedState(onFinished)
    val imagePaint = remember { Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG) }
    val detailPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }
    val titlePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xff14402f.toInt()
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textSize = 54f
            textAlign = Paint.Align.CENTER
        }
    }
    val shadowShader = remember {
        RadialGradient(
            0f, 0f, 112f,
            intArrayOf(0x33263d29, 0x14263d29, 0x00263d29),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    LaunchedEffect(Unit) {
        if (ValueAnimator.areAnimatorsEnabled()) {
            progress.animateTo(1f, tween(LaunchDurationMillis, easing = LinearEasing))
        }
        finish()
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = (1f - smoothStep((progress.value - 0.92f) / 0.08f))
            }
            .background(Color(0xFFFAF7EF))
            .semantics { contentDescription = "Saat" }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        val canvas = drawContext.canvas.nativeCanvas
        val t = progress.value * LaunchDurationMillis / 1000f
        val unit = min(size.width / LaunchWidth, size.height / 800f)
        val save = canvas.save()
        canvas.translate(
            (size.width - LaunchWidth * unit) / 2f,
            size.height * (505f / LaunchHeight) - 505f * unit
        )
        canvas.scale(unit, unit)

        val impact = 0.72f
        val dt = t - impact
        var x = 270f
        var y: Float
        var angle: Float
        var squash: Float
        if (dt < 0f) {
            val u = (t / impact).coerceIn(0f, 1f)
            val p = u.pow(1.55f)
            val q = 1f - p
            x = q*q*q*425f + 3f*q*q*p*490f + 3f*q*p*p*270f + p*p*p*270f
            y = q*q*q*(-65f) + 3f*q*q*p*95f + 3f*q*p*p*370f + p*p*p*505f
            angle = (0.66f + 0.26f * sin(u * PI.toFloat() * 2f)) *
                (1f - smoothStep((u - 0.78f) / 0.22f))
            squash = 1f + 0.055f * sin(u * PI.toFloat())
        } else {
            val bounce = abs(sin(PI.toFloat() * min(dt / 0.43f, 1f))) * exp(-1.4f * dt)
            val bounce2 = if (dt > 0.43f) {
                abs(sin(PI.toFloat() * min((dt - 0.43f) / 0.24f, 1f))) * exp(-3.2f * dt) * 25f
            } else 0f
            y = 505f - 108f * bounce - bounce2
            angle = 0.19f * exp(-7f * dt) * sin(21f * dt)
            squash = 1f - 0.23f * exp(-9f * dt) * sin(min(1f, dt / 0.045f) * PI.toFloat() / 2f)
        }

        // A soft shadow follows the lantern's height above its landing point.
        val shadowSave = canvas.save()
        canvas.translate(270f, 667f)
        canvas.scale(1f, 0.19f)
        val radius = 112f + max(0f, 505f - y) * 0.10f
        canvas.scale(radius / 112f, radius / 112f)
        detailPaint.shader = shadowShader
        detailPaint.style = Paint.Style.FILL
        detailPaint.color = -1
        canvas.drawCircle(0f, 0f, 112f, detailPaint)
        detailPaint.shader = null
        canvas.restoreToCount(shadowSave)

        if (dt >= 0f && dt < 0.55f) {
            val phase = dt / 0.55f
            val r = 35f + dt * 200f
            detailPaint.color = withAlpha(0xffbf872b.toInt(), (1f - phase) * 0.25f)
            detailPaint.style = Paint.Style.STROKE
            detailPaint.strokeWidth = 1.8f
            canvas.drawOval(RectF(270f-r, 663f-r*0.16f, 270f+r, 663f+r*0.16f), detailPaint)
            detailPaint.style = Paint.Style.FILL
            for (j in 0..3) {
                val side = if (j % 2 == 0) -1f else 1f
                drawSparkle(canvas, detailPaint, 270f + side*(100f+j*9f+65f*phase),
                    550f+j*29f-32f*phase, 7f*(1f-phase), 0.8f*(1f-phase))
            }
        }

        if (t > 0.22f && t < impact) {
            val alpha = min(1f, (t-0.22f)*6f) * min(1f, (impact-t)*8f) * 0.46f
            detailPaint.color = withAlpha(0xffdca33b.toInt(), alpha)
            detailPaint.style = Paint.Style.STROKE
            detailPaint.strokeCap = Paint.Cap.ROUND
            for (j in 0..2) {
                val xx = x + 75f + j*16f
                val yy = y - 110f - j*14f
                detailPaint.strokeWidth = 2.2f - j*0.4f
                canvas.drawLine(xx, yy, xx+12f, yy-25f-j*7f, detailPaint)
            }
            detailPaint.style = Paint.Style.FILL
        }

        val lanternSave = canvas.save()
        canvas.translate(x, y - 130f*(1f-squash))
        canvas.rotate(-angle * 180f / PI.toFloat())
        canvas.scale(1f + (1f-squash)*0.42f, squash)
        canvas.drawBitmap(mascot, null, RectF(-215f,-215f,215f,215f), imagePaint)
        canvas.restoreToCount(lanternSave)

        val titleProgress = smoothStep((t - 0.90f) / 0.38f)
        if (titleProgress > 0f) {
            val titleSave = canvas.save()
            canvas.translate(270f, 746f + 18f*(1f-titleProgress))
            val scale = 0.93f + 0.07f*titleProgress
            canvas.scale(scale, scale)
            titlePaint.alpha = (255f*titleProgress).toInt()
            canvas.drawText("Saat", 0f, 0f, titlePaint)
            canvas.restoreToCount(titleSave)
        }
        if (t > 1.28f && t < 1.67f) {
            val v = (t-1.28f)/0.39f
            drawSparkle(canvas, detailPaint, 326f, 406f, 10f*sin(v*PI.toFloat()), sin(v*PI.toFloat()))
        }
        canvas.restoreToCount(save)
    }
}

private fun smoothStep(value: Float): Float {
    val v = value.coerceIn(0f, 1f)
    return v*v*(3f-2f*v)
}

private fun withAlpha(color: Int, alpha: Float): Int =
    (color and 0x00ffffff) or ((alpha.coerceIn(0f, 1f)*255f).toInt() shl 24)

private fun drawSparkle(canvas: android.graphics.Canvas, paint: Paint, x: Float, y: Float, r: Float, alpha: Float) {
    val path = android.graphics.Path()
    path.moveTo(x, y-r)
    path.quadTo(x+r*0.12f, y-r*0.12f, x+r*0.72f, y)
    path.quadTo(x+r*0.12f, y+r*0.12f, x, y+r)
    path.quadTo(x-r*0.12f, y+r*0.12f, x-r*0.72f, y)
    path.quadTo(x-r*0.12f, y-r*0.12f, x, y-r)
    path.close()
    paint.style = Paint.Style.FILL
    paint.color = withAlpha(0xffe09a24.toInt(), alpha)
    canvas.drawPath(path, paint)
}
