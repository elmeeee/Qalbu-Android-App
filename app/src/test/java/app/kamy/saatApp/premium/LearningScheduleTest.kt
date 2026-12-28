package app.kamy.saatApp.premium

import org.junit.Assert.assertEquals
import org.junit.Test

class LearningScheduleTest {
    @Test fun allocatesRemainingJuzAcrossRemainingDays() {
        val plan = KhatamPlan(100, 109, setOf(1, 2, 3))
        assertEquals(listOf(4, 5, 6), LearningSchedule.today(plan, 100))
        assertEquals((4..30).toList(), LearningSchedule.today(plan, 109))
        assertEquals(emptyList<Int>(), LearningSchedule.today(plan, 99))
    }

    @Test fun completedPlanHasNoAssignments() {
        assertEquals(emptyList<Int>(), LearningSchedule.today(KhatamPlan(1, 2, (1..30).toSet()), 2))
    }

    @Test fun reviewIntervalsAndRetry() {
        val card = ReviewCard("2:255")
        val first = LearningSchedule.review(card, true, 100)
        assertEquals(101L, first.dueDay)
        val next = LearningSchedule.review(first, true, 101)
        assertEquals(104L, next.dueDay)
        assertEquals(104L, LearningSchedule.review(next, false, 104).dueDay)
    }

    @Test fun targetDurationIsBounded() {
        assertEquals(100L, LearningSchedule.endDay(100, 0))
        assertEquals(464L, LearningSchedule.endDay(100, 999))
    }
}
