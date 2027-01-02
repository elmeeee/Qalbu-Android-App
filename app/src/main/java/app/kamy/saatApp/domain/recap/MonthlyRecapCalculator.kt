package app.kamy.saatApp.domain.recap

import java.time.YearMonth

data class DailyRecapRecord(
    val dayKey: String,
    val isTrackingPaused: Boolean,
    val mandatoryPrayersCompleted: Int,
    val mandatoryPrayersTotal: Int = 5,
    val isQuranDone: Boolean,
    val isSunnahDone: Boolean,
    val isDhikrDone: Boolean
) {
    val isActiveDay: Boolean
        get() = mandatoryPrayersCompleted > 0 || isQuranDone || isSunnahDone || isDhikrDone
}

data class MonthlyRecap(
    val month: YearMonth,
    val totalDays: Int,
    val pausedDays: Int,
    val countableDays: Int,
    val activeDays: Int,
    val completedMandatoryPrayers: Int,
    val expectedMandatoryPrayers: Int,
    val quranDays: Int,
    val sunnahDays: Int,
    val dhikrDays: Int,
    val activeDaysDeltaVsPrev: Int?
) {
    val prayerCompletionRate: Float
        get() = if (expectedMandatoryPrayers <= 0) 0f
        else (completedMandatoryPrayers.toFloat() / expectedMandatoryPrayers.toFloat()).coerceIn(0f, 1f)

    val praiseHeadline: String
        get() = when {
            countableDays > 0 && activeDays.toFloat() / countableDays >= 0.8f ->
                "MasyaAllah, bulan yang istiqamah!"
            countableDays > 0 && activeDays.toFloat() / countableDays >= 0.4f ->
                "Alhamdulillah, langkahmu makin konsisten"
            activeDays > 0 ->
                "Awal yang baik, lanjutkan pelan-pelan"
            else ->
                "Belum ada catatan bulan ini"
        }

    fun toShareText(monthLabel: String): String = buildString {
        appendLine("Rekap Ibadahku — $monthLabel")
        appendLine("$activeDays dari $countableDays hari aktif ibadah")
        appendLine("• Salat wajib: $completedMandatoryPrayers / $expectedMandatoryPrayers waktu")
        if (pausedDays > 0) {
            appendLine("  (Hari haid/nifas tidak dihitung: $pausedDays hari)")
        }
        appendLine("• Tilawah Al-Qur'an: $quranDays hari")
        appendLine("• Dzikir: $dhikrDays hari")
        appendLine("• Amalan sunnah: $sunnahDays hari")
        append("Amalan yang paling dicintai Allah adalah yang rutin walau sedikit (HR. Bukhari & Muslim).")
    }
}

object MonthlyRecapCalculator {

    fun calculate(
        month: YearMonth,
        records: List<DailyRecapRecord>,
        previousMonthActiveDays: Int? = null
    ): MonthlyRecap {
        val pausedDays = records.count { it.isTrackingPaused }
        val countableRecords = records.filterNot { it.isTrackingPaused }
        val countableDays = countableRecords.size
        val activeDays = countableRecords.count { it.isActiveDay }
        val completedPrayers = countableRecords.sumOf { it.mandatoryPrayersCompleted.coerceAtLeast(0) }
        val expectedPrayers = countableRecords.sumOf { it.mandatoryPrayersTotal.coerceAtLeast(0) }
        val quranDays = records.count { it.isQuranDone }
        val sunnahDays = records.count { it.isSunnahDone }
        val dhikrDays = records.count { it.isDhikrDone }
        val delta = previousMonthActiveDays?.let { activeDays - it }

        return MonthlyRecap(
            month = month,
            totalDays = records.size,
            pausedDays = pausedDays,
            countableDays = countableDays,
            activeDays = activeDays,
            completedMandatoryPrayers = completedPrayers,
            expectedMandatoryPrayers = expectedPrayers,
            quranDays = quranDays,
            sunnahDays = sunnahDays,
            dhikrDays = dhikrDays,
            activeDaysDeltaVsPrev = delta
        )
    }
}
