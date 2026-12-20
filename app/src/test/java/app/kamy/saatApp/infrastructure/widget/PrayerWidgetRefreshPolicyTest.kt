package app.kamy.saatApp.infrastructure.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrayerWidgetRefreshPolicyTest {
    @Test fun schedulesOnlyRealBoundaries() {
        assertEquals(1_000L, PrayerWidgetRefreshPolicy.nextBoundary(0, listOf(1_000L), 9_000_000L))
        assertEquals(901_000L, PrayerWidgetRefreshPolicy.nextBoundary(1_000L, listOf(1_000L), 9_000_000L))
        assertEquals(2_701_000L, PrayerWidgetRefreshPolicy.nextBoundary(901_000L, listOf(1_000L), 9_000_000L))
        assertEquals(9_000_000L, PrayerWidgetRefreshPolicy.nextBoundary(2_701_000L, listOf(1_000L), 9_000_000L))
    }

    @Test fun noScheduleDoesNotPoll() {
        assertNull(PrayerWidgetRefreshPolicy.nextBoundary(0, emptyList(), 9_000_000L))
    }
}
