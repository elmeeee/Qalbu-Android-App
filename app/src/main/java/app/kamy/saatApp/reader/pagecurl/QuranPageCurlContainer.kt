package app.kamy.saatApp.reader.pagecurl

import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import app.kamy.saatApp.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.collect
import kotlin.math.abs

val LocalPageTextTap = staticCompositionLocalOf<() -> Unit> { {} }

/**
 * The visible page remains real Compose content. Neighbours are recorded once for the turn
 * animation; controls and text on the visible page retain their normal semantics and input.
 */
@OptIn(FlowPreview::class)
@Composable
fun QuranPageCurlContainer(
    state: PageCurlState,
    renderKey: Any,
    onPageTurn: (Int) -> Unit,
    onToggleToolbar: () -> Unit,
    modifier: Modifier = Modifier,
    pageContent: @Composable (Int) -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalViewConfiguration.current
    val view = remember(context) { PageCurlView(context) }
    var turning by remember(view) { mutableStateOf(false) }
    var scrollRevision by remember(view) { mutableStateOf(0) }
    val scrollEvents = remember(view) { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }
    val scrolling = remember(view) { booleanArrayOf(false) }
    val latestPage by androidx.compose.runtime.rememberUpdatedState(state.pageIndex)
    val scrollConnection = remember(view) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y != 0f) {
                    scrolling[0] = true
                    if (view.hasPage(latestPage)) view.discardPage(latestPage)
                    scrollEvents.tryEmit(Unit)
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(scrollEvents) {
        scrollEvents.debounce(200).collect { scrolling[0] = false; scrollRevision++ }
    }
    var containerSize by remember(view) { mutableStateOf(IntSize.Zero) }
    val cacheKey = remember(renderKey, containerSize) { renderKey to containerSize }
    val indices = remember(state.pageIndex, state.pageCount) {
        ((state.pageIndex - 1)..(state.pageIndex + 1)).filter { it in 0 until state.pageCount }
    }
    val nextLabel = stringResource(R.string.pagecurl_next)
    val previousLabel = stringResource(R.string.pagecurl_previous)
    val pageLabel = stringResource(R.string.pagecurl_position, state.pageIndex + 1, state.pageCount)
    SideEffect {
        view.onPageTurn = onPageTurn
        view.onToggleToolbar = onToggleToolbar
        view.onTurningChanged = { turning = it }
        view.configure(state)
        view.setCacheKey(cacheKey)
        view.retainPages(indices.toSet())
    }

    Box(modifier.fillMaxSize().onSizeChanged { containerSize = it }.systemGestureExclusion().nestedScroll(scrollConnection)
        .semantics {
            contentDescription = pageLabel
            customActions = buildList {
                if (state.pageIndex + 1 < state.pageCount) add(CustomAccessibilityAction(nextLabel) {
                    onPageTurn(state.pageIndex + 1); true
                })
                if (state.pageIndex > 0) add(CustomAccessibilityAction(previousLabel) {
                    onPageTurn(state.pageIndex - 1); true
                })
            }
        }
        .pointerInput(view, configuration) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val start = down.position
                val downTime = SystemClock.uptimeMillis()
                fun send(action: Int, x: Float, y: Float) {
                    val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0)
                    try { view.onTouchEvent(event) } finally { event.recycle() }
                }
                send(MotionEvent.ACTION_DOWN, start.x, start.y)
                var horizontal = false
                var cancelled = false
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    val dx = change.position.x - start.x
                    val dy = change.position.y - start.y
                    if (!horizontal && !cancelled && abs(dy) > configuration.touchSlop && abs(dy) > abs(dx)) {
                        cancelled = true
                        send(MotionEvent.ACTION_CANCEL, change.position.x, change.position.y)
                    }
                    if (!cancelled && !horizontal && abs(dx) > configuration.touchSlop && abs(dx) > abs(dy)) {
                        horizontal = true
                    }
                    if (horizontal) {
                        change.consume()
                        send(if (change.pressed) MotionEvent.ACTION_MOVE else MotionEvent.ACTION_UP,
                            change.position.x, change.position.y)
                    } else if (!change.pressed && !cancelled) {
                        val final = awaitPointerEvent(PointerEventPass.Final)
                        val consumed = final.changes.any { it.id == down.id && it.isConsumed }
                        if (!view.takeTextTapHandled()) {
                            send(if (consumed) MotionEvent.ACTION_CANCEL else MotionEvent.ACTION_UP,
                                change.position.x, change.position.y)
                        }
                    }
                } while (event.changes.any { it.id == down.id && it.pressed })
            }
        }) {
        AndroidView(factory = { view }, modifier = Modifier.matchParentSize())
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (turning) 0f else 1f }) {
            // Draw the current page last so neighbours are available for recording behind it.
            for (index in indices.filter { it != state.pageIndex } + listOf(state.pageIndex).filter { it in indices }) {
                key(index, renderKey) {
                    val layer = rememberGraphicsLayer()
                    val firstDraw = remember(layer) { CompletableDeferred<Unit>() }
                    Box(Modifier.fillMaxSize()
                        .then(if (index == state.pageIndex) Modifier else Modifier.clearAndSetSemantics {})
                        .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
                        .drawWithContent {
                            layer.record { this@drawWithContent.drawContent() }
                            if (!firstDraw.isCompleted) firstDraw.complete(Unit)
                            drawLayer(layer)
                        }) {
                        CompositionLocalProvider(LocalPageTextTap provides view::handleTextTap) {
                            pageContent(index)
                        }
                    }
                    LaunchedEffect(view, layer, index, cacheKey, if (index == state.pageIndex) scrollRevision else 0) {
                        if (containerSize != IntSize.Zero && !view.hasPage(index) &&
                            (index != state.pageIndex || !scrolling[0])) {
                            // Capture only after this specific layer has actually been recorded.
                            if (withTimeoutOrNull(1500) { firstDraw.await() } == null) return@LaunchedEffect
                            withFrameNanos { }
                            try {
                                val bitmap = layer.toImageBitmap().asAndroidBitmap()
                                if (!(index == state.pageIndex && scrolling[0])) {
                                    view.putPage(index, bitmap, cacheKey)
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                // A surface that cannot be captured still supports immediate turns.
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 720)
@Composable
private fun QuranPageCurlPreview() {
    var page by remember { mutableStateOf(0) }
    QuranPageCurlContainer(
        state = PageCurlState(page, 3), renderKey = "preview",
        onPageTurn = { page = it }, onToggleToolbar = {}
    ) { index ->
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
            contentAlignment = androidx.compose.ui.Alignment.Center) {
            Column(Modifier.padding(24.dp)) {
                Text("Mushaf · ${index + 1}", style = MaterialTheme.typography.titleLarge)
                Text("Halaman contoh", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
