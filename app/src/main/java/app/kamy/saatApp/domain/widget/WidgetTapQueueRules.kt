package app.kamy.saatApp.domain.widget

/**
 * Pure monotonic delta-queue rules for home screen widget interactions.
 * Keeps prayer check-ins and dhikr taps idempotent across process restarts and concurrent updates.
 */
data class PendingPrayerTap(
    val prayerKey: String,
    val dayKey: String
)

data class WidgetTapQueueState(
    val dhikrTotals: Map<String, Int> = emptyMap(),
    val dhikrApplied: Map<String, Int> = emptyMap(),
    val selectedDhikrId: String? = null,
    val pendingPrayers: List<PendingPrayerTap> = emptyList()
) {
    fun pendingDhikrDeltas(): Map<String, Int> = buildMap {
        dhikrTotals.forEach { (id, total) ->
            val applied = dhikrApplied[id] ?: 0
            val delta = total - applied
            if (delta > 0) put(id, delta)
        }
    }

    fun pendingPrayersForDay(dayKey: String): Set<String> =
        pendingPrayers.filter { it.dayKey == dayKey }.mapTo(linkedSetOf()) { it.prayerKey }
}

object WidgetTapQueueRules {

    fun addDhikrTap(state: WidgetTapQueueState, presetId: String, amount: Int = 1): WidgetTapQueueState {
        if (presetId.isBlank() || amount <= 0) return state
        val nextTotals = state.dhikrTotals.toMutableMap()
        nextTotals[presetId] = (nextTotals[presetId] ?: 0) + amount
        return state.copy(dhikrTotals = nextTotals, selectedDhikrId = presetId)
    }

    fun selectDhikr(state: WidgetTapQueueState, presetId: String): WidgetTapQueueState =
        if (presetId.isBlank()) state else state.copy(selectedDhikrId = presetId)

    fun addPrayerTap(
        state: WidgetTapQueueState,
        prayerKey: String,
        dayKey: String
    ): WidgetTapQueueState {
        if (prayerKey.isBlank() || dayKey.isBlank()) return state
        val tap = PendingPrayerTap(prayerKey = prayerKey, dayKey = dayKey)
        if (state.pendingPrayers.contains(tap)) return state
        return state.copy(pendingPrayers = state.pendingPrayers + tap)
    }

    fun markReconciled(state: WidgetTapQueueState): WidgetTapQueueState {
        return state.copy(
            dhikrApplied = state.dhikrTotals.toMap(),
            pendingPrayers = emptyList()
        )
    }
}
