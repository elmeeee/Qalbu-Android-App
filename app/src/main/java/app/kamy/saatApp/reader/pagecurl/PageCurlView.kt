package app.kamy.saatApp.reader.pagecurl

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.widget.Scroller
import kotlin.math.abs

/** Draws cached pages only. The Compose host forwards gestures so page controls remain usable. */
class PageCurlView(context: Context) : View(context) {
    private val renderer = PageCurlRenderer()
    private val scroller = Scroller(context, DecelerateInterpolator())
    private val pages = mutableMapOf<Int, Bitmap>()
    private val retired = ArrayList<Bitmap>()
    private val recycleRetired = Runnable {
        retired.forEach { if (!it.isRecycled) it.recycle() }
        retired.clear()
    }
    private var currentBitmap: Bitmap? = null
    private var targetBitmap: Bitmap? = null
    private val slop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val minFling = ViewConfiguration.get(context).scaledMinimumFlingVelocity
    private var tracker: VelocityTracker? = null
    private var state = PageCurlState(0, 0)
    private var origin = PageCorner.TOP_RIGHT
    private var edge = PageEdge.LEFT
    private var geometry: CurlGeometry? = null
    private var target: Int? = null
    private var downX = 0f
    private var downY = 0f
    private var touchY = 0f
    private var progress = 0f
    private var horizontal = false
    private var dragging = false
    private var moved = false
    private var turning = false
    private var finishTurn = false
    private var reducedMotion = false
    private var textTapHandled = false
    // Drive the scroller independently of View.draw(). Compose may cover this View
    // while the live page is visible, so a draw pass is not a reliable clock.
    private val animateTurn = object : Runnable {
        override fun run() {
            if (scroller.computeScrollOffset()) {
                updateProgress(scroller.currX / 1000f)
                postOnAnimation(this)
            } else if (turning && !dragging) {
                val destination = if (finishTurn) target else null
                if (destination != null) onPageTurn(destination)
                resetGesture()
            }
        }
    }
    private val motionObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) { readMotionSetting() }
    }
    private var cacheKey: Any? = null
    var onPageTurn: (Int) -> Unit = {}
    var onToggleToolbar: () -> Unit = {}
    var onTurningChanged: (Boolean) -> Unit = {}

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        isClickable = false
    }

    fun configure(value: PageCurlState) {
        if (value != state) {
            if (value.pageIndex != state.pageIndex || value.pageCount != state.pageCount ||
                value.isRtl != state.isRtl || value.isTwoPageMode != state.isTwoPageMode) {
                scroller.forceFinished(true)
                resetGesture()
            }
            state = value
            refreshBitmaps()
        }
        invalidate()
    }

    private fun readMotionSetting() {
        reducedMotion = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
        if (reducedMotion && turning) {
            val destination = if (!dragging && finishTurn) target else null
            scroller.forceFinished(true)
            if (destination != null) onPageTurn(destination)
            resetGesture()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        readMotionSetting()
        runCatching {
            context.contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, motionObserver)
        }
    }

    /** Transfers ownership of the bitmap to this view. Called on the main thread. */
    fun putPage(index: Int, bitmap: Bitmap) {
        if (bitmap.isRecycled) return
        val old = pages.put(index, bitmap)
        if (old !== bitmap && old != null) retire(old)
        refreshBitmaps()
        invalidate()
    }

    fun hasPage(index: Int) = pages[index]?.isRecycled == false

    fun discardPage(index: Int) {
        pages.remove(index)?.let(::retire)
        refreshBitmaps()
        invalidate()
    }

    fun handleTextTap() {
        textTapHandled = true
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(now, now, MotionEvent.ACTION_UP, downX, downY, 0)
        try { onTouchEvent(event) } finally { event.recycle() }
    }

    fun takeTextTapHandled(): Boolean = textTapHandled.also { textTapHandled = false }

    fun setCacheKey(key: Any) {
        if (cacheKey == key) return
        cacheKey = key
        if (turning) { scroller.forceFinished(true); resetGesture() }
        pages.values.forEach(::retire)
        pages.clear()
        refreshBitmaps()
        invalidate()
    }

    private fun refreshBitmaps() {
        currentBitmap = pages[state.pageIndex]
        targetBitmap = target?.let { pages[it] }
    }

    fun retainPages(indices: Set<Int>) {
        val iterator = pages.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key !in indices) {
                retire(entry.value)
                iterator.remove()
            }
        }
    }

    private fun retire(bitmap: Bitmap) {
        if (bitmap.isRecycled) return
        if (!isAttachedToWindow) { bitmap.recycle(); return }
        // Let the hardware display list release the previous frame first.
        retired.add(bitmap)
        removeCallbacks(recycleRetired)
        postDelayed(recycleRetired, 100)
    }

    private fun setTurning(value: Boolean) {
        if (turning != value) {
            turning = value
            onTurningChanged(value)
        }
    }

    private fun resetGesture() {
        removeCallbacks(animateTurn)
        dragging = false
        target = null
        targetBitmap = null
        progress = 0f
        geometry = null
        tracker?.recycle()
        tracker = null
        setTurning(false)
        invalidate()
    }

    private fun updateProgress(value: Float) {
        progress = value.coerceIn(0f, 1f)
        val leaf = width * if (state.isTwoPageMode) .5f else 1f
        val backwards = (target ?: state.pageIndex) < state.pageIndex
        val foldProgress = if (backwards) 1f - progress else progress
        val x = width - leaf * 2 * foldProgress
        geometry = state.geometry(width.toFloat(), height.toFloat(), origin, x, touchY, horizontal)
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                textTapHandled = false
                moved = false
                scroller.forceFinished(true)
                resetGesture()
                downX = event.x
                downY = event.y
                touchY = downY
                tracker = VelocityTracker.obtain().also { it.addMovement(event) }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                tracker?.addMovement(event)
                val dx = event.x - downX
                val dy = event.y - downY
                if (abs(dx) > slop || abs(dy) > slop) moved = true
                if (!dragging && abs(dx) > slop && abs(dx) > abs(dy)) {
                    edge = if (dx > 0) PageEdge.LEFT else PageEdge.RIGHT
                    // Allow a horizontal swipe anywhere on the paper. Direction
                    // determines the turning edge, including center-start swipes.
                    target = state.target(edge)
                    if (target == null) return true
                    refreshBitmaps()
                    origin = state.corner(PageEdge.RIGHT, downY, height.toFloat())
                    horizontal = downY >= height / 3f && downY <= height * 2f / 3f
                    dragging = true
                    if (!reducedMotion &&
                        hasPage(state.pageIndex) && hasPage(target!!)) setTurning(true)
                }
                if (dragging) {
                    touchY = event.y
                    val leaf = width * if (state.isTwoPageMode) .5f else 1f
                    val distance = if (edge == PageEdge.LEFT) dx else -dx
                    updateProgress(distance / leaf.coerceAtLeast(1f))
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                tracker?.addMovement(event)
                if (dragging) {
                    tracker?.computeCurrentVelocity(1000)
                    val velocity = (tracker?.xVelocity ?: 0f) * if (edge == PageEdge.LEFT) 1 else -1
                    finishTurn = velocity > minFling || (velocity >= -minFling && progress >= .35f)
                    settle(finishTurn)
                } else {
                    if (moved) { resetGesture(); return true }
                    edge = when {
                        downX < width * .25f -> PageEdge.LEFT
                        downX > width * .75f -> PageEdge.RIGHT
                        else -> { onToggleToolbar(); resetGesture(); return true }
                    }
                    target = state.target(edge)
                    if (target != null) {
                        refreshBitmaps()
                        origin = state.corner(PageEdge.RIGHT, downY, height.toFloat())
                        horizontal = downY >= height / 3f && downY <= height * 2f / 3f
                        touchY = downY
                        finishTurn = true
                        if (!reducedMotion && hasPage(state.pageIndex) && hasPage(target!!))
                            setTurning(true)
                        settle(true)
                    } else resetGesture()
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (dragging && turning) settle(false) else resetGesture()
                return true
            }
        }
        return true
    }

    fun jump(edge: PageEdge) {
        val destination = state.target(edge) ?: return
        scroller.forceFinished(true)
        resetGesture()
        onPageTurn(destination)
    }

    private fun settle(complete: Boolean) {
        dragging = false
        if (!turning || reducedMotion) {
            val destination = if (complete) target else null
            if (destination != null) onPageTurn(destination)
            resetGesture()
            return
        }
        val end = if (complete) 1000 else 0
        val start = (progress * 1000).toInt()
        finishTurn = complete
        scroller.startScroll(start, 0, end - start, 0, (120 + abs(end - start) * .22f).toInt())
        removeCallbacks(animateTurn)
        postOnAnimation(animateTurn)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (turning) {
            val backwards = (target ?: state.pageIndex) < state.pageIndex
            if (backwards) {
                // Reverse the same right-hand fold when returning to the previous page.
                renderer.draw(canvas, targetBitmap, currentBitmap, width.toFloat(), height.toFloat(),
                    geometry, 1f - progress)
            } else {
                renderer.draw(canvas, currentBitmap, targetBitmap, width.toFloat(), height.toFloat(),
                    geometry, progress)
            }
        }
    }

    override fun onDetachedFromWindow() {
        runCatching { context.contentResolver.unregisterContentObserver(motionObserver) }
        removeCallbacks(recycleRetired)
        recycleRetired.run()
        scroller.forceFinished(true)
        resetGesture()
        pages.values.forEach { if (!it.isRecycled) it.recycle() }
        pages.clear()
        super.onDetachedFromWindow()
    }
}
