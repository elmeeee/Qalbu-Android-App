package app.kamy.saatApp.features.personaljourney

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class RamadanWindow(
    val hijriYear: Int,
    val start: LocalDate,
    val end: LocalDate
) {
    fun contains(day: LocalDate): Boolean = !day.isBefore(start) && !day.isAfter(end)
}

data class QadhaDebtSummary(
    val fromPeriodDays: Int,
    val fromPostpartumDays: Int,
    val fromPregnancyManualDays: Int,
    val legacyManualDays: Int,
    val paidDays: Int
) {
    val totalOwed: Int
        get() = fromPeriodDays + fromPostpartumDays + fromPregnancyManualDays + legacyManualDays

    val remainingDays: Int
        get() = (totalOwed - paidDays).coerceAtLeast(0)

    val isPaidOff: Boolean
        get() = totalOwed > 0 && remainingDays == 0

    val progressFraction: Float
        get() = if (totalOwed <= 0) 0f
        else (paidDays.toFloat() / totalOwed.toFloat()).coerceIn(0f, 1f)
}

data class PregnancyProgress(
    val weeks: Int,
    val extraDays: Int,
    val trimester: Int,
    val daysToDue: Long?,
    val progressFraction: Float
)

data class PostpartumStatus(
    val dayNumber: Int,
    val typicalDays: Int = 40,
    val maxFiqhDays: Int = 60
) {
    val isPastTypical: Boolean get() = dayNumber > typicalDays
    val isPastMax: Boolean get() = dayNumber > maxFiqhDays
    val progressFraction: Float
        get() = (dayNumber.toFloat() / typicalDays.toFloat()).coerceIn(0f, 1f)
}

data class MergeResult(
    val record: JourneyRecord,
    val mergedCount: Int
)

/**
 * Pure domain calculations for Haid, Hamil (Pregnancy), and Nifas (Postpartum).
 * Zero Android dependencies so every fiqh/health edge case is unit-testable.
 */
object PersonalJourneyEngine {

    /**
     * Counts logged Haid & Nifas days falling inside known Ramadan windows (up to [today]).
     */
    fun calculateQadhaDebt(
        records: List<JourneyRecord>,
        ramadanWindows: List<RamadanWindow>,
        legacyManualDays: Int,
        pregnancyManualDays: Int,
        paidDates: Set<LocalDate>,
        today: LocalDate = LocalDate.now()
    ): QadhaDebtSummary {
        val periodDays = mutableSetOf<LocalDate>()
        val postpartumDays = mutableSetOf<LocalDate>()

        for (window in ramadanWindows) {
            val effectiveEnd = if (window.end.isAfter(today)) today else window.end
            if (effectiveEnd.isBefore(window.start)) continue

            var day = window.start
            while (!day.isAfter(effectiveEnd)) {
                val matching = records.firstOrNull { r ->
                    (r.kind == JourneyKind.PERIOD || r.kind == JourneyKind.POSTPARTUM) &&
                        !day.isBefore(r.start) &&
                        !day.isAfter(r.end ?: today)
                }
                if (matching != null) {
                    if (matching.kind == JourneyKind.PERIOD) periodDays.add(day)
                    else postpartumDays.add(day)
                }
                day = day.plusDays(1)
            }
        }

        return QadhaDebtSummary(
            fromPeriodDays = periodDays.size,
            fromPostpartumDays = postpartumDays.size,
            fromPregnancyManualDays = pregnancyManualDays.coerceAtLeast(0),
            legacyManualDays = legacyManualDays.coerceAtLeast(0),
            paidDays = paidDates.size
        )
    }

    fun pregnancyProgress(record: JourneyRecord, today: LocalDate = LocalDate.now()): PregnancyProgress? {
        if (record.kind != JourneyKind.PREGNANCY) return null
        val totalDays = ChronoUnit.DAYS.between(record.start, today).toInt().coerceAtLeast(0)
        val weeks = (totalDays / 7).coerceIn(0, 44)
        val extraDays = totalDays % 7
        val trimester = when {
            weeks < 13 -> 1
            weeks < 27 -> 2
            else -> 3
        }
        val daysToDue = record.due?.let { ChronoUnit.DAYS.between(today, it) }
        val fraction = (totalDays.toFloat() / 280f).coerceIn(0f, 1f)
        return PregnancyProgress(
            weeks = weeks,
            extraDays = extraDays,
            trimester = trimester,
            daysToDue = daysToDue,
            progressFraction = fraction
        )
    }

    fun postpartumStatus(record: JourneyRecord, today: LocalDate = LocalDate.now()): PostpartumStatus? {
        if (record.kind != JourneyKind.POSTPARTUM) return null
        val dayNum = ChronoUnit.DAYS.between(record.start, today).toInt().coerceAtLeast(0) + 1
        return PostpartumStatus(dayNumber = dayNum)
    }

    fun shouldAskStillOnPeriod(
        record: JourneyRecord,
        estimatedDurationDays: Long,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        if (record.kind != JourneyKind.PERIOD || record.end != null) return false
        val dayNum = ChronoUnit.DAYS.between(record.start, today) + 1
        return dayNum > estimatedDurationDays.coerceAtLeast(1L)
    }

    fun isLikelyLapsedPeriod(
        record: JourneyRecord,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        if (record.kind != JourneyKind.PERIOD || record.end != null) return false
        val dayNum = ChronoUnit.DAYS.between(record.start, today) + 1
        return dayNum > 15
    }

    /**
     * Merges overlapping or adjacent (<= 1 day gap) PERIOD records so editing a cycle
     * never frustrates the user with a hard validation error.
     */
    fun mergeAdjacentPeriodRecords(
        existing: List<JourneyRecord>,
        candidate: JourneyRecord
    ): Pair<List<JourneyRecord>, MergeResult> {
        if (candidate.kind != JourneyKind.PERIOD) {
            val others = existing.filterNot { it.id == candidate.id }
            return (others + candidate) to MergeResult(candidate, mergedCount = 0)
        }

        val cStart = candidate.start
        val cEnd = candidate.end ?: LocalDate.MAX
        val toMerge = mutableListOf<JourneyRecord>()
        val untouched = mutableListOf<JourneyRecord>()

        for (r in existing) {
            if (r.id == candidate.id) continue
            if (r.kind != JourneyKind.PERIOD) {
                untouched.add(r)
                continue
            }
            val rEnd = r.end ?: LocalDate.MAX
            val adjacentOrOverlap =
                !r.start.isAfter(if (cEnd == LocalDate.MAX) LocalDate.MAX else cEnd.plusDays(1)) &&
                    !cStart.isAfter(if (rEnd == LocalDate.MAX) LocalDate.MAX else rEnd.plusDays(1))
            if (adjacentOrOverlap) toMerge.add(r) else untouched.add(r)
        }

        if (toMerge.isEmpty()) {
            return (untouched + candidate) to MergeResult(candidate, mergedCount = 0)
        }

        val allStarts = toMerge.map { it.start } + cStart
        val allEnds = toMerge.map { it.end } + candidate.end
        val mergedStart = allStarts.min()
        val mergedEnd = if (allEnds.any { it == null }) null else allEnds.filterNotNull().max()
        val mergedSymptoms = (toMerge.flatMap { it.symptoms } + candidate.symptoms).distinct()
        val mergedNote = (toMerge.map { it.note } + candidate.note).filter { it.isNotBlank() }.distinct().joinToString(" · ")

        val merged = candidate.copy(
            start = mergedStart,
            end = mergedEnd,
            symptoms = mergedSymptoms,
            note = mergedNote
        )
        return (untouched + merged) to MergeResult(merged, mergedCount = toMerge.size)
    }
}
