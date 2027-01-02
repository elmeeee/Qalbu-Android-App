package app.kamy.saatApp.infrastructure.notifications

import android.content.Context
import android.content.SharedPreferences
import app.kamy.saatApp.domain.adhan.AdhanDecisionEngine
import org.json.JSONArray
import org.json.JSONObject

data class AdhanAlarmLogEntry(
    val seq: Long,
    val timestampMs: Long,
    val stage: String,
    val prayer: String,
    val detail: String,
    val delayMs: Long?
)

/**
 * Bounded local ring-buffer log for adhan alarm reliability diagnostics.
 * Helps detect OEM battery throttling or delayed alarms without transmitting sensitive data.
 */
object AdhanAlarmLog {
    const val PREFS_NAME = "saat_adhan_alarm_log"
    private const val KEY_EVENTS = "events"
    private const val KEY_SEQ = "seq"
    private const val KEY_LAST_HELD_BACK_MS = "last_held_back_ms"
    private const val KEY_LAST_LATE_NOTICE_MS = "last_late_notice_ms"
    private const val MAX_EVENTS = 200

    private val lock = Any()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun record(
        context: Context,
        stage: String,
        prayer: String = "",
        detail: String = "",
        delayMs: Long? = null,
        nowMs: Long = System.currentTimeMillis()
    ) {
        synchronized(lock) {
            runCatching {
                val p = prefs(context)
                val nextSeq = p.getLong(KEY_SEQ, 0L) + 1L
                val existing = JSONArray(p.getString(KEY_EVENTS, "[]"))
                val trimmed = JSONArray()
                val startIndex = (existing.length() - (MAX_EVENTS - 1)).coerceAtLeast(0)
                for (i in startIndex until existing.length()) {
                    trimmed.put(existing.get(i))
                }
                val entry = JSONObject()
                    .put("seq", nextSeq)
                    .put("t", nowMs)
                    .put("stage", stage)
                    .put("prayer", prayer)
                    .put("detail", detail)
                    .put("delayMs", delayMs ?: JSONObject.NULL)
                trimmed.put(entry)
                p.edit()
                    .putLong(KEY_SEQ, nextSeq)
                    .putString(KEY_EVENTS, trimmed.toString())
                    .apply()
            }
        }
    }

    fun read(context: Context): List<AdhanAlarmLogEntry> {
        synchronized(lock) {
            return runCatching {
                val arr = JSONArray(prefs(context).getString(KEY_EVENTS, "[]"))
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(
                            AdhanAlarmLogEntry(
                                seq = obj.optLong("seq"),
                                timestampMs = obj.optLong("t"),
                                stage = obj.optString("stage"),
                                prayer = obj.optString("prayer"),
                                detail = obj.optString("detail"),
                                delayMs = if (obj.isNull("delayMs")) null else obj.optLong("delayMs")
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }

    fun markHeldBack(context: Context, nowMs: Long = System.currentTimeMillis()) {
        synchronized(lock) {
            prefs(context).edit().putLong(KEY_LAST_HELD_BACK_MS, nowMs).apply()
        }
    }

    fun isRecentlyHeldBack(context: Context, nowMs: Long = System.currentTimeMillis()): Boolean {
        val last = prefs(context).getLong(KEY_LAST_HELD_BACK_MS, 0L)
        return AdhanDecisionEngine.isRecentlyHeldBack(last, nowMs)
    }

    fun takeLateNotice(
        context: Context,
        playAdhanRequested: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        synchronized(lock) {
            val p = prefs(context)
            val last = p.getLong(KEY_LAST_LATE_NOTICE_MS, 0L)
            if (!AdhanDecisionEngine.isLateNoticeDue(playAdhanRequested, last, nowMs)) {
                return false
            }
            p.edit().putLong(KEY_LAST_LATE_NOTICE_MS, nowMs).apply()
            return true
        }
    }
}
