package app.kamy.saatApp.features.personaljourney

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PersonalJourneyEngineTest {

    @Test
    fun calculateQadhaDebt_sumsPeriodPostpartumPregnancyAndLegacy_minusPaid() {
        val ramadan = listOf(
            RamadanWindow(1447, LocalDate.of(2026, 2, 18), LocalDate.of(2026, 3, 19))
        )
        val records = listOf(
            JourneyRecord(
                kind = JourneyKind.PERIOD,
                start = LocalDate.of(2026, 2, 20),
                end = LocalDate.of(2026, 2, 24) // 5 days in Ramadan
            ),
            JourneyRecord(
                kind = JourneyKind.POSTPARTUM,
                start = LocalDate.of(2026, 3, 17),
                end = LocalDate.of(2026, 3, 25) // 3 days in Ramadan (17, 18, 19)
            )
        )
        val summary = PersonalJourneyEngine.calculateQadhaDebt(
            records = records,
            ramadanWindows = ramadan,
            legacyManualDays = 2,
            pregnancyManualDays = 1,
            paidDates = setOf(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 2)),
            today = LocalDate.of(2026, 5, 1)
        )

        assertEquals(5, summary.fromPeriodDays)
        assertEquals(3, summary.fromPostpartumDays)
        assertEquals(1, summary.fromPregnancyManualDays)
        assertEquals(2, summary.legacyManualDays)
        assertEquals(11, summary.totalOwed)
        assertEquals(2, summary.paidDays)
        assertEquals(9, summary.remainingDays)
        assertFalse(summary.isPaidOff)
    }

    @Test
    fun pregnancyProgress_computesWeeksTrimesterAndDaysToDue() {
        val record = JourneyRecord(
            kind = JourneyKind.PREGNANCY,
            start = LocalDate.of(2026, 10, 1),
            due = LocalDate.of(2027, 7, 8)
        )
        val progress = PersonalJourneyEngine.pregnancyProgress(record, today = LocalDate.of(2027, 1, 2))
        assertNotNull(progress)
        assertEquals(13, progress?.weeks)
        assertEquals(2, progress?.trimester)
        assertTrue((progress?.daysToDue ?: 0L) > 100L)
    }

    @Test
    fun postpartumStatus_flagsTypicalAndMaxBoundaries() {
        val record = JourneyRecord(kind = JourneyKind.POSTPARTUM, start = LocalDate.of(2026, 11, 20))
        val day44 = PersonalJourneyEngine.postpartumStatus(record, today = LocalDate.of(2027, 1, 2))
        assertNotNull(day44)
        assertEquals(44, day44?.dayNumber)
        assertTrue(day44?.isPastTypical == true)
        assertFalse(day44?.isPastMax == true)
    }

    @Test
    fun stillOnPeriodAndLapsedChecks_workCorrectly() {
        val record = JourneyRecord(kind = JourneyKind.PERIOD, start = LocalDate.of(2026, 12, 15))
        assertTrue(PersonalJourneyEngine.shouldAskStillOnPeriod(record, 5, today = LocalDate.of(2026, 12, 21)))
        assertFalse(PersonalJourneyEngine.shouldAskStillOnPeriod(record, 10, today = LocalDate.of(2026, 12, 21)))
        assertTrue(PersonalJourneyEngine.isLikelyLapsedPeriod(record, today = LocalDate.of(2027, 1, 2)))
    }

    @Test
    fun mergeAdjacentPeriodRecords_mergesOneDayGapAndCombinesSymptoms() {
        val existing = listOf(
            JourneyRecord(
                id = "r1",
                kind = JourneyKind.PERIOD,
                start = LocalDate.of(2026, 12, 1),
                end = LocalDate.of(2026, 12, 4),
                symptoms = listOf("Kram")
            )
        )
        val candidate = JourneyRecord(
            id = "r2",
            kind = JourneyKind.PERIOD,
            start = LocalDate.of(2026, 12, 5),
            end = LocalDate.of(2026, 12, 7),
            symptoms = listOf("Lelah")
        )
        val (updated, result) = PersonalJourneyEngine.mergeAdjacentPeriodRecords(existing, candidate)
        assertEquals(1, updated.size)
        assertEquals(1, result.mergedCount)
        assertEquals(LocalDate.of(2026, 12, 1), result.record.start)
        assertEquals(LocalDate.of(2026, 12, 7), result.record.end)
        assertEquals(listOf("Kram", "Lelah"), result.record.symptoms)
        assertNull(PersonalJourneyEngine.pregnancyProgress(result.record))
    }
}
