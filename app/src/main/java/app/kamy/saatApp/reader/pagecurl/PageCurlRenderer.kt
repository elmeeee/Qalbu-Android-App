package app.kamy.saatApp.reader.pagecurl

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Region
import android.graphics.drawable.GradientDrawable
import android.os.Build
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.PI


/** Reuses all drawing objects. Bitmaps are owned by the view. */
class PageCurlRenderer {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val backPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val fold = Path()
    private val reflected = Path()
    private val reflection = Matrix()
    private val matrixValues = FloatArray(9)
    private val bounds = RectF()
    private val shadow = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(0, 0x44000000))
    private val lip = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(0x55FFFFFF, 0))
    init {
        backPaint.colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            .92f, 0f, 0f, 0f, 0f, 0f, .88f, 0f, 0f, 0f, 0f, 0f, .80f, 0f, 0f, 0f, 0f, 0f, 1f, 0f
        )))
    }

    fun drawPage(canvas: Canvas, page: Bitmap?, width: Float, height: Float) {
        if (page == null || page.isRecycled || width <= 0 || height <= 0) return
        bounds.set(0f, 0f, width, height)
        canvas.drawBitmap(page, null, bounds, paint)
    }

    fun draw(canvas: Canvas, current: Bitmap?, next: Bitmap?, width: Float, height: Float,
             geometry: CurlGeometry?, progress: Float) {
        if (width <= 0 || height <= 0 || current == null || current.isRecycled) return
        bounds.set(0f, 0f, width, height)
        if (next == null || next.isRecycled || progress <= 0f) {
            canvas.drawBitmap(current, null, bounds, paint)
            return
        }
        val g = geometry ?: return
        fold.rewind()
        fold.moveTo(g.corner.x, g.corner.y)
        fold.lineTo(g.horizontalStart.x, g.horizontalStart.y)
        fold.quadTo(g.horizontalControl.x, g.horizontalControl.y, g.horizontalEnd.x, g.horizontalEnd.y)
        fold.quadTo(g.verticalControl.x, g.verticalControl.y, g.verticalEnd.x, g.verticalEnd.y)
        fold.lineTo(g.corner.x, g.verticalEnd.y)
        fold.close()

        val front = canvas.save()
        if (Build.VERSION.SDK_INT >= 26) canvas.clipOutPath(fold)
        else @Suppress("DEPRECATION") canvas.clipPath(fold, Region.Op.DIFFERENCE)
        canvas.drawBitmap(current, null, bounds, paint)
        canvas.restoreToCount(front)

        val under = canvas.save()
        canvas.clipPath(fold)
        canvas.drawBitmap(next, null, bounds, paint)
        canvas.restoreToCount(under)

        val ax = g.horizontalStart.x
        val ay = g.horizontalStart.y
        val dx = g.verticalEnd.x - ax
        val dy = g.verticalEnd.y - ay
        val length = hypot(dx, dy)
        if (length < .01f) return
        val nx = -dy / length
        val ny = dx / length
        val dot = nx * ax + ny * ay
        matrixValues[0] = 1 - 2 * nx * nx
        matrixValues[1] = -2 * nx * ny
        matrixValues[2] = 2 * nx * dot
        matrixValues[3] = -2 * nx * ny
        matrixValues[4] = 1 - 2 * ny * ny
        matrixValues[5] = 2 * ny * dot
        matrixValues[6] = 0f
        matrixValues[7] = 0f
        matrixValues[8] = 1f
        reflection.setValues(matrixValues)
        reflected.set(fold)
        reflected.transform(reflection)
        val back = canvas.save()
        canvas.clipPath(reflected)
        canvas.concat(reflection)
        canvas.drawBitmap(current, null, bounds, backPaint)
        canvas.restoreToCount(back)

        val strength = sin(progress.coerceIn(0f, 1f) * PI).toFloat()
        val shadowWidth = (width * .075f * strength).toInt().coerceAtLeast(1)
        val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
        val rotated = canvas.save()
        canvas.translate(ax, ay)
        canvas.rotate(angle)
        val extent = (width + height).toInt()
        shadow.setBounds(-shadowWidth, -extent, 0, extent)
        shadow.draw(canvas)
        lip.setBounds(0, -extent, (shadowWidth / 3).coerceAtLeast(1), extent)
        lip.draw(canvas)
        canvas.restoreToCount(rotated)
    }
}
