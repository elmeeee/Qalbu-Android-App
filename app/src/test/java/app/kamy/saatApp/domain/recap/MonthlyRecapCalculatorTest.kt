package app.kamy.saatApp.domain.recap

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class MonthlyRecapCalculatorTest {

    @Test
    fun calculate_excludesPausedDaysFromExpectedPrayersAndActiveCount() {
        val records = listOf(
            DailyRecapRecord("2027-01-01", isTrackingPaused = false, mandatoryPrayersCompleted = 5, isQuranDone = true, isSunnahDone = true, isDhikrDone = true),
            DailyRecapRecord("2027-01-02", isTrackingPaused = true, mandatoryPrayersCompleted = 0, isQuranDone = false, isSunnahDone = false, isDhikrDone = true),
            DailyRecapRecord("2027-01-03", isTrackingPaused = false, mandatoryPrayersCompleted = 3, isQuranDone = false, isSunnahDone = false, isDhikrDone = false)
        )

        val recap = MonthlyRecapCalculator.calculate(
            month = YearMonth.of(2027, 1),
            records = records,
            previousMonthActiveDays = 1
        )

        assertEquals(3, recap.totalDays)
        assertEquals(1, recap.pausedDays)
        assertEquals(2, recap.countableDays)
        assertEquals(2, recap.activeDays)
        assertEquals(8, recap.completedMandatoryPrayers)
        assertEquals(10, recap.expectedMandatoryPrayers)
        assertEquals(1, recap.quranDays)
        assertEquals(2, recap.dhikrDays)
        assertEquals(1, recap.activeDaysDeltaVsPrev)
        assertTrue(recap.toShareText("Januari 2027").contains("tidak dihitung: 1 hari"))
    }
}
