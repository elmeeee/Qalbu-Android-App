package app.kamy.saatApp.features.personaljourney

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PersonalJourneyStateTest {
    private val today = LocalDate.of(2026, 12, 28)
    private fun day(offset: Long) = today.plusDays(offset)
    private fun state(vararg records: JourneyRecord) =
        JourneyState(gender = JourneyGender.FEMALE, records = records.toList(), displayDay = today)

    @Test fun onlyConfirmedOpenEntriesChangeHome() {
        val first = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-56), end = day(-52))
        val second = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-28), end = day(-24))
        val current = state(first, second)
        assertNull(current.active())
        assertEquals(today, current.predictedPeriod())
        assertFalse(current.trackingPaused)
        assertNull(current.copy(gender = JourneyGender.MALE).active())
        val active = JourneyRecord(kind = JourneyKind.PERIOD, start = today)
        assertEquals(active, state(first, second, active).active())
        assertFalse(active.includes(LocalDate.now().plusDays(1)))
        assertTrue(state(first, second, active).trackingPaused)
        assertFalse(state(active).copy(pauseTracker = false).trackingPaused)
        assertTrue(state(active).copy(pauseReminders = true).remindersPaused)
    }

    @Test fun overlappingAndFutureEntriesAreRejected() {
        val active = JourneyRecord(kind = JourneyKind.PREGNANCY, start = day(-10))
        val s = state(active)
        assertFalse(s.canSave(JourneyRecord(kind = JourneyKind.PERIOD, start = today)))
        assertFalse(state().canSave(JourneyRecord(kind = JourneyKind.PERIOD, start = day(1))))
        assertFalse(s.canSave(active.copy(end = day(-11))))
        assertTrue(s.canSave(active.copy(note = "private")))
        assertFalse(s.copy(gender = JourneyGender.MALE).canSave(active))
    }

    @Test fun pausedDatesDoNotRewriteHistory() {
        val period = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-4), end = day(-1))
        val s = state(period)
        assertTrue(s.isTrackingPausedOn(day(-2)))
        assertFalse(s.isTrackingPausedOn(today))
        assertFalse(s.copy(pauseTracker = false).isTrackingPausedOn(day(-2)))
        assertNull(s.active())
    }

    @Test fun pregnancyDoesNotPausePrayer() {
        val s = state(JourneyRecord(kind = JourneyKind.PREGNANCY, start = day(-10)))
            .copy(pauseReminders = true)
        assertFalse(s.trackingPaused)
        assertFalse(s.remindersPaused)
    }
}
