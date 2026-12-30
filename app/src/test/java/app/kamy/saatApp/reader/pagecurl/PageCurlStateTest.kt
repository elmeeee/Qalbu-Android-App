package app.kamy.saatApp.reader.pagecurl

import org.junit.Assert.*
import org.junit.Test

class PageCurlStateTest {
    private val rtl = PageCurlState(pageIndex = 2, pageCount = 5)

    @Test fun rtlAndLtrTargetsAndCorners() {
        assertEquals(1, rtl.target(PageEdge.LEFT))
        assertEquals(3, rtl.target(PageEdge.RIGHT))
        val ltr = rtl.copy(isRtl = false)
        assertEquals(3, ltr.target(PageEdge.LEFT))
        assertEquals(1, ltr.target(PageEdge.RIGHT))
        assertEquals(PageCorner.TOP_LEFT, rtl.corner(PageEdge.LEFT, 20f, 200f))
        assertEquals(PageCorner.BOTTOM_RIGHT, rtl.corner(PageEdge.RIGHT, 180f, 200f))
        assertNull(rtl.copy(pageIndex = 0).target(PageEdge.LEFT))
        assertNull(rtl.copy(pageIndex = 4).target(PageEdge.RIGHT))
    }

    @Test fun quadraticSegmentsMeetAndMirror() {
        val left = rtl.geometry(400f, 800f, PageCorner.TOP_LEFT, 120f, 90f, false)
        val right = rtl.geometry(400f, 800f, PageCorner.TOP_RIGHT, 280f, 90f, false)
        assertEquals(left.horizontalEnd, left.verticalStart)
        assertEquals(400f - left.horizontalStart.x, right.horizontalStart.x, .01f)
        assertEquals(left.verticalControl.y, right.verticalControl.y, .01f)
        val bottom = rtl.geometry(400f, 800f, PageCorner.BOTTOM_LEFT, 120f, 710f, false)
        assertEquals(800f - left.verticalEnd.y, bottom.verticalEnd.y, .01f)
        assertTrue(left.horizontalControl.x.isFinite())
    }

    @Test fun horizontalDragHasStraightFold() {
        val g = rtl.geometry(400f, 800f, PageCorner.TOP_LEFT, 200f, 400f, true)
        assertEquals(g.horizontalStart.x, g.verticalEnd.x, .01f)
        assertEquals(0f, g.horizontalStart.y, .01f)
        assertEquals(800f, g.verticalEnd.y, .01f)
    }

    @Test fun spreadClampsFoldToSpineForExtremeTouches() {
        val spread = rtl.copy(isTwoPageMode = true)
        for (x in listOf(-100f, 0f, 20f, 200f, 400f, 900f)) {
            val left = spread.geometry(400f, 800f, PageCorner.TOP_LEFT, x, 790f, false)
            assertTrue(left.horizontalStart.x in 0f..200f)
            assertTrue(left.verticalEnd.x in 0f..200f)
            assertEquals(200f, left.spine, .01f)
            val right = spread.geometry(400f, 800f, PageCorner.BOTTOM_RIGHT, x, 10f, false)
            assertTrue(right.horizontalStart.x in 200f..400f)
            assertTrue(right.verticalEnd.x in 200f..400f)
        }
    }
}
