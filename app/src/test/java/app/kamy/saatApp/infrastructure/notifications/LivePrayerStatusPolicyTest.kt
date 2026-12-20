package app.kamy.saatApp.infrastructure.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LivePrayerStatusPolicyTest {
    private val prayers = listOf(
        PrayerNotificationItem("Dhuhr", 10_000_000L),
        PrayerNotificationItem("Asr", 20_000_000L)
    )

    @Test fun upcomingUsesTheNextRealPrayer() {
        val status = LivePrayerStatusPolicy.resolve(prayers.reversed(), 9_000_000L)
        assertEquals(LivePrayerStatusPolicy.Phase.UPCOMING, status.phase)
        assertEquals("Dhuhr", status.next?.name)
        assertNull(status.current)
    }

    @Test fun phaseChangesAtWindowBoundaries() {
        val start = prayers.first().fireAtMillis
        assertEquals(LivePrayerStatusPolicy.Phase.ARRIVED, LivePrayerStatusPolicy.resolve(prayers, start).phase)
        assertEquals(LivePrayerStatusPolicy.Phase.FINISHED,
            LivePrayerStatusPolicy.resolve(prayers, start + LivePrayerStatusPolicy.ARRIVED_WINDOW).phase)
        assertEquals(LivePrayerStatusPolicy.Phase.UPCOMING,
            LivePrayerStatusPolicy.resolve(prayers, start + LivePrayerStatusPolicy.FINISHED_WINDOW).phase)
    }

    @Test fun lastPrayerDoesNotInventTomorrow() {
        val end = prayers.last().fireAtMillis + LivePrayerStatusPolicy.FINISHED_WINDOW
        val status = LivePrayerStatusPolicy.resolve(prayers, end)
        assertEquals(LivePrayerStatusPolicy.Phase.UNAVAILABLE, status.phase)
        assertNull(status.next)
        assertEquals(LivePrayerStatusPolicy.Phase.UNAVAILABLE,
            LivePrayerStatusPolicy.resolve(emptyList(), end).phase)
    }
}
