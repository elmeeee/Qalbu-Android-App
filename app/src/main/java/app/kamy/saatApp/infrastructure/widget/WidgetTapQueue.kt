package app.kamy.saatApp.infrastructure.widget

import android.content.Context
import app.kamy.saatApp.domain.model.PrayerType
import app.kamy.saatApp.domain.widget.PendingPrayerTap
import app.kamy.saatApp.domain.widget.WidgetTapQueueRules
import app.kamy.saatApp.domain.widget.WidgetTapQueueState
import app.kamy.saatApp.infrastructure.preferences.DhikrStore
import app.kamy.saatApp.infrastructure.preferences.PrayerTrackerStore
import org.json.JSONArray
import org.json.JSONObject

object WidgetTapQueue {
    private const val PREFS = "saat_widget_tap_queue"
    private const val KEY_STATE = "pending_v1"
    private val lock = Any()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun read(context: Context): WidgetTapQueueState = synchronized(lock) {
        val raw = prefs(context).getString(KEY_STATE, null) ?: return WidgetTapQueueState()
        runCatching { parse(JSONObject(raw)) }.getOrDefault(WidgetTapQueueState())
    }

    private fun write(context: Context, state: WidgetTapQueueState) {
        prefs(context).edit().putString(KEY_STATE, toJson(state).toString()).commit()
    }

    fun enqueueDhikrTap(context: Context, presetId: String) = synchronized(lock) {
        val updated = WidgetTapQueueRules.addDhikrTap(read(context), presetId)
        write(context, updated)
    }

    fun selectDhikr(context: Context, presetId: String) = synchronized(lock) {
        val updated = WidgetTapQueueRules.selectDhikr(read(context), presetId)
        write(context, updated)
    }

    fun enqueuePrayerTap(context: Context, prayer: PrayerType, dayKey: String = PrayerTrackerStore.todayKey()) =
        synchronized(lock) {
            val updated = WidgetTapQueueRules.addPrayerTap(read(context), prayer.name, dayKey)
            write(context, updated)
        }

    /**
     * Merges queued widget taps into PrayerTrackerStore & DhikrStore safely and idempotently.
     */
    fun reconcileIntoStores(context: Context) {
        val appContext = context.applicationContext
        val snapshot = synchronized(lock) {
            val current = read(appContext)
            if (current.pendingDhikrDeltas().isEmpty() && current.pendingPrayers.isEmpty()) {
                return
            }
            write(appContext, WidgetTapQueueRules.markReconciled(current))
            current
        }

        snapshot.pendingDhikrDeltas().forEach { (presetId, delta) ->
            repeat(delta) {
                DhikrStore.increment(appContext, presetId)
            }
        }

        snapshot.pendingPrayers.forEach { tap ->
            val prayer = runCatching { PrayerType.valueOf(tap.prayerKey) }.getOrNull() ?: return@forEach
            PrayerTrackerStore.setCompleted(appContext, prayer, true, tap.dayKey)
        }
    }

    private fun parse(obj: JSONObject): WidgetTapQueueState {
        val totals = mutableMapOf<String, Int>()
        obj.optJSONObject("totals")?.let { j ->
            j.keys().forEach { k -> totals[k] = j.optInt(k, 0) }
        }
        val applied = mutableMapOf<String, Int>()
        obj.optJSONObject("applied")?.let { j ->
            j.keys().forEach { k -> applied[k] = j.optInt(k, 0) }
        }
        val prayers = mutableListOf<PendingPrayerTap>()
        obj.optJSONArray("prayers")?.let { arr ->
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                val key = p.optString("p")
                val day = p.optString("d")
                if (key.isNotBlank() && day.isNotBlank()) {
                    prayers.add(PendingPrayerTap(key, day))
                }
            }
        }
        val selected = obj.optString("selected").takeIf { it.isNotBlank() }
        return WidgetTapQueueState(
            dhikrTotals = totals,
            dhikrApplied = applied,
            selectedDhikrId = selected,
            pendingPrayers = prayers
        )
    }

    private fun toJson(state: WidgetTapQueueState): JSONObject {
        val totals = JSONObject().apply { state.dhikrTotals.forEach { (k, v) -> put(k, v) } }
        val applied = JSONObject().apply { state.dhikrApplied.forEach { (k, v) -> put(k, v) } }
        val prayers = JSONArray().apply {
            state.pendingPrayers.forEach { tap ->
                put(JSONObject().put("p", tap.prayerKey).put("d", tap.dayKey))
            }
        }
        return JSONObject()
            .put("totals", totals)
            .put("applied", applied)
            .put("selected", state.selectedDhikrId ?: "")
            .put("prayers", prayers)
    }
}
