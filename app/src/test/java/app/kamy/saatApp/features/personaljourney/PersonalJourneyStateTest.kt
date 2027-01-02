package app.kamy.saatApp.features.personaljourney

import java.time.LocalDate
import app.kamy.saatApp.infrastructure.notifications.JourneyReminderScheduler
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

    @Test fun switchingFromPeriodToPregnancyOnTheSameDayCanSave() {
        val period = JourneyRecord(kind = JourneyKind.PERIOD, start = today)
        val pregnancy = JourneyRecord(kind = JourneyKind.PREGNANCY, start = today, due = day(200))
        val updated = state(period).transitionTo(pregnancy)
        assertNotNull(updated)
        assertEquals(pregnancy, updated!!.active())
        assertFalse(updated.records.any { it.id == period.id })
    }

    @Test fun switchingLaterKeepsPriorHistoryAndRejectsOtherOverlaps() {
        val period = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-3))
        val pregnancy = JourneyRecord(kind = JourneyKind.PREGNANCY, start = today, due = day(200))
        val updated = state(period).transitionTo(pregnancy)!!
        assertEquals(day(-1), updated.records.first { it.id == period.id }.end)
        assertEquals(pregnancy, updated.active())
        val older = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-10), end = day(-5))
        assertNull(state(older, period).transitionTo(pregnancy.copy(start = day(-7))))
    }

    @Test fun firstCycleUsesConfiguredLengthAndHistoryOverridesIt() {
        val first = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-25), end = day(-21))
        val single = state(first).copy(cycleLength = 30)
        assertEquals(day(5), single.predictedPeriod())
        assertEquals(day(3), JourneyReminderScheduler.next(single, today)?.notifyOn)
        val older = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-54), end = day(-50))
        assertEquals(day(4), state(older, first).copy(cycleLength = 30).predictedPeriod())
    }

    @Test fun remindersDoNotChangeConditionsOrUseCyclesBeforePregnancy() {
        val period = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-56), end = day(-52))
        val pregnancy = JourneyRecord(kind = JourneyKind.PREGNANCY, start = day(-20), due = day(5))
        val pregnant = state(period, pregnancy)
        assertNull(pregnant.predictedPeriod())
        assertEquals(day(-2), JourneyReminderScheduler.next(pregnant, today)?.notifyOn)
        assertEquals(pregnancy, pregnant.active())
        val postpartum = JourneyRecord(kind = JourneyKind.POSTPARTUM, start = day(-3))
        val after = state(period, pregnancy.copy(end = day(-4)), postpartum)
        assertEquals(day(4), JourneyReminderScheduler.next(after, today)?.notifyOn)
        assertNull(after.copy(records = after.records.map { if (it.id == postpartum.id) it.copy(end = today) else it }).predictedPeriod())
        assertNull(JourneyReminderScheduler.next(pregnant.copy(journeyReminders = false), today))
        assertNull(JourneyReminderScheduler.next(pregnant.copy(gender = JourneyGender.MALE), today))
    }

    @Test fun overdueEstimateDoesNotStartAPeriod() {
        val period = JourneyRecord(kind = JourneyKind.PERIOD, start = day(-30), end = day(-26))
        val s = state(period)
        assertEquals(day(26), s.predictedPeriod())
        assertNull(s.active())
    }

    @Test fun dailySpiritualNotificationsOnlyShowForActiveHaidHamilNifas() {
        assertNull(JourneyReminderScheduler.dailySpiritualMessage(state(), today))
        assertNull(JourneyReminderScheduler.dailySpiritualMessage(
            state(JourneyRecord(kind = JourneyKind.PERIOD, start = day(-10), end = day(-5))), today))
        assertNull(JourneyReminderScheduler.dailySpiritualMessage(
            state(JourneyRecord(kind = JourneyKind.PREGNANCY, start = day(-10))).copy(gender = JourneyGender.MALE), today))
        assertNotNull(JourneyReminderScheduler.dailySpiritualMessage(
            state(JourneyRecord(kind = JourneyKind.PERIOD, start = day(-1))), today))
        assertNotNull(JourneyReminderScheduler.dailySpiritualMessage(
            state(JourneyRecord(kind = JourneyKind.PREGNANCY, start = day(-40), due = day(200))), today))
        assertNotNull(JourneyReminderScheduler.dailySpiritualMessage(
            state(JourneyRecord(kind = JourneyKind.POSTPARTUM, start = day(-3))), today))
    }
}
