package app.kamy.saatApp.domain.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetTapQueueRulesTest {

    @Test
    fun addDhikrTap_accumulatesDeltaAndSelectsPreset() {
        var state = WidgetTapQueueState()
        state = WidgetTapQueueRules.addDhikrTap(state, "subhanallah")
        state = WidgetTapQueueRules.addDhikrTap(state, "subhanallah")
        state = WidgetTapQueueRules.addDhikrTap(state, "istighfar", 3)

        assertEquals("istighfar", state.selectedDhikrId)
        assertEquals(mapOf("subhanallah" to 2, "istighfar" to 3), state.pendingDhikrDeltas())
    }

    @Test
    fun markReconciled_preservesTotalsAndClearsPendingDeltas() {
        var state = WidgetTapQueueRules.addDhikrTap(WidgetTapQueueState(), "subhanallah", 4)
        state = WidgetTapQueueRules.addPrayerTap(state, "FAJR", "2027-01-02")

        val reconciled = WidgetTapQueueRules.markReconciled(state)
        assertTrue(reconciled.pendingDhikrDeltas().isEmpty())
        assertTrue(reconciled.pendingPrayers.isEmpty())

        val afterAnotherTap = WidgetTapQueueRules.addDhikrTap(reconciled, "subhanallah", 2)
        assertEquals(mapOf("subhanallah" to 2), afterAnotherTap.pendingDhikrDeltas())
    }

    @Test
    fun addPrayerTap_deduplicatesSamePrayerAndDay() {
        var state = WidgetTapQueueState()
        state = WidgetTapQueueRules.addPrayerTap(state, "DHUHR", "2027-01-02")
        state = WidgetTapQueueRules.addPrayerTap(state, "DHUHR", "2027-01-02")
        state = WidgetTapQueueRules.addPrayerTap(state, "ASR", "2027-01-02")

        assertEquals(2, state.pendingPrayers.size)
        assertEquals(setOf("DHUHR", "ASR"), state.pendingPrayersForDay("2027-01-02"))
    }
}
