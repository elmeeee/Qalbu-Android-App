package app.kamy.saatApp.reader.pagecurl

import kotlin.math.abs
import kotlin.math.sqrt

enum class PageEdge { LEFT, RIGHT }
enum class PageCorner(val edge: PageEdge, val top: Boolean) {
    TOP_LEFT(PageEdge.LEFT, true), BOTTOM_LEFT(PageEdge.LEFT, false),
    TOP_RIGHT(PageEdge.RIGHT, true), BOTTOM_RIGHT(PageEdge.RIGHT, false)
}

data class CurlPoint(val x: Float, val y: Float)

/** All coordinates are in pixels. No platform types are used in the geometry. */
data class CurlGeometry(
    val corner: CurlPoint,
    val touch: CurlPoint,
    val horizontalStart: CurlPoint,
    val horizontalControl: CurlPoint,
    val horizontalEnd: CurlPoint,
    val verticalStart: CurlPoint,
    val verticalControl: CurlPoint,
    val verticalEnd: CurlPoint,
    val spine: Float
)

data class PageCurlState(
    val pageIndex: Int,
    val pageCount: Int,
    val isRtl: Boolean = true,
    val isTwoPageMode: Boolean = false
) {
    fun direction(edge: PageEdge): Int = when {
        (edge == PageEdge.RIGHT) == isRtl -> 1
        else -> -1
    }

    fun target(edge: PageEdge): Int? = (pageIndex + direction(edge)).takeIf { it in 0 until pageCount }

    fun corner(edge: PageEdge, y: Float, height: Float): PageCorner = when {
        edge == PageEdge.LEFT && y < height / 2 -> PageCorner.TOP_LEFT
        edge == PageEdge.LEFT -> PageCorner.BOTTOM_LEFT
        y < height / 2 -> PageCorner.TOP_RIGHT
        else -> PageCorner.BOTTOM_RIGHT
    }

    fun geometry(width: Float, height: Float, origin: PageCorner, touchX: Float, touchY: Float,
                 horizontal: Boolean): CurlGeometry {
        val w = width.coerceAtLeast(1f)
        val h = height.coerceAtLeast(1f)
        val leaf = if (isTwoPageMode) w / 2 else w
        val left = origin.edge == PageEdge.LEFT
        fun point(x: Float, y: Float) = CurlPoint(if (left) x else w - x, if (origin.top) y else h - y)
        val x = (if (left) touchX else w - touchX).coerceIn(0.01f, leaf * 2)
        // Keep the bisector's intersection with the top edge on the leaf.
        val maxY = sqrt((2 * x * leaf - x * x).coerceAtLeast(0f)).coerceAtMost(h)
        val y = if (horizontal) 0f else (if (origin.top) touchY else h - touchY).coerceIn(0f, maxY)
        val half = (x * x + y * y) / 2
        val ax = (half / x).coerceIn(0f, leaf)
        val by = if (y < 0.001f) h else (half / y).coerceIn(0f, h)
        val bx = ((half - y * by) / x).coerceIn(0f, leaf)
        val mx = (ax + bx) / 2
        val my = by / 2
        val bend = if (horizontal) 0f else (abs(ax - bx) * .06f).coerceAtMost(leaf * .025f)
        return CurlGeometry(
            point(0f, 0f), point(x, y),
            point(ax, 0f), point(((ax + mx) / 2 - bend).coerceIn(0f, leaf), my / 2),
            point(mx, my), point(mx, my),
            point(((mx + bx) / 2 - bend).coerceIn(0f, leaf), (my + by) / 2),
            point(bx, by), if (left) leaf else w - leaf
        )
    }
}
