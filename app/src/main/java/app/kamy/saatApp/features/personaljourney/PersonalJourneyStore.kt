package app.kamy.saatApp.features.personaljourney

import android.content.Context
import app.kamy.saatApp.infrastructure.notifications.PrayerNotificationCoordinator
import app.kamy.saatApp.infrastructure.notifications.JourneyReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

enum class JourneyGender { UNSPECIFIED, MALE, FEMALE }
enum class JourneyKind { PERIOD, PREGNANCY, POSTPARTUM }

data class JourneyRecord(
    val id: String = UUID.randomUUID().toString(),
    val kind: JourneyKind,
    val start: LocalDate,
    val end: LocalDate? = null,
    val due: LocalDate? = null,
    val note: String = "",
    val symptoms: List<String> = emptyList()
) {
    fun includes(day: LocalDate) = !day.isBefore(start) && !day.isAfter(end ?: LocalDate.now())
    fun dayNumber(today: LocalDate) = ChronoUnit.DAYS.between(start, today).toInt() + 1
}

data class JourneyState(
    val gender: JourneyGender = JourneyGender.UNSPECIFIED,
    val records: List<JourneyRecord> = emptyList(),
    val pauseTracker: Boolean = true,
    val pauseReminders: Boolean = true,
    val displayDay: LocalDate = LocalDate.now(),
    val profilePromptCompleted: Boolean = false,
    val cycleLength: Int = 28,
    val journeyReminders: Boolean = true,
    val legacyQadhaDebt: Int = 0,
    val pregnancyQadhaDebt: Int = 0,
    val paidQadhaDates: Set<LocalDate> = emptySet()
) {
    fun active(today: LocalDate = displayDay) = if (gender != JourneyGender.FEMALE) null else
        records.firstOrNull { it.end == null && !it.start.isAfter(today) }

    fun predictedPeriod(today: LocalDate = displayDay): LocalDate? {
        val starts = records.filter { it.kind == JourneyKind.PERIOD }.map { it.start }.distinct().sorted()
        if (gender != JourneyGender.FEMALE || starts.isEmpty() ||
            active(today)?.kind in setOf(JourneyKind.PREGNANCY, JourneyKind.POSTPARTUM)) return null
        if (records.any { it.kind != JourneyKind.PERIOD && it.start >= starts.last() }) return null
        val intervals = starts.zipWithNext { a, b -> ChronoUnit.DAYS.between(a, b) }.filter { it in 15..60 }
        val length = intervals.takeLast(6).takeIf { it.isNotEmpty() }?.average()?.toLong()
            ?: cycleLength.coerceIn(15, 60).toLong()
        val first = starts.last().plusDays(length)
        if (!first.isBefore(today)) return first
        val elapsed = ChronoUnit.DAYS.between(first, today)
        return first.plusDays(((elapsed + length - 1) / length) * length)
    }
    fun estimatedPeriodDuration(): Long {
        val lengths = records.filter { it.kind == JourneyKind.PERIOD && it.end != null }
            .sortedBy { it.start }.takeLast(3)
            .map { ChronoUnit.DAYS.between(it.start, it.end!!) + 1 }.filter { it in 1..15 }
        return lengths.takeIf { it.isNotEmpty() }?.average()?.toLong() ?: 5
    }
    fun canSave(record: JourneyRecord, today: LocalDate = displayDay): Boolean {
        if (gender != JourneyGender.FEMALE || record.start.isAfter(today) ||
            record.end?.let { it.isBefore(record.start) || it.isAfter(today) } == true ||
            (record.kind == JourneyKind.PREGNANCY && record.due?.isBefore(record.start.minusDays(30)) == true)) return false
        return records.filterNot { it.id == record.id }.none {
            !it.start.isAfter(record.end ?: LocalDate.MAX) && !(it.end ?: LocalDate.MAX).isBefore(record.start)
        }
    }

    /** Replace the active entry if the new condition starts on or before its start. */
    fun transitionTo(record: JourneyRecord, today: LocalDate = displayDay): JourneyState? {
        val current = active(today) ?: return null
        if (record.kind == current.kind) return null
        val remaining = records.filterNot { it.id == current.id }.let { others ->
            if (record.start > current.start) others + current.copy(end = record.start.minusDays(1))
            else others
        }
        val updated = copy(records = remaining)
        return if (updated.canSave(record, today)) updated.copy(records = remaining + record) else null
    }

    fun isTrackingPausedOn(day: LocalDate): Boolean = pauseTracker && gender == JourneyGender.FEMALE &&
        records.any { it.kind in setOf(JourneyKind.PERIOD, JourneyKind.POSTPARTUM) && it.includes(day) }
    val trackingPaused get() = pauseTracker && active()?.kind in setOf(JourneyKind.PERIOD, JourneyKind.POSTPARTUM)
    val remindersPaused get() = pauseReminders && active()?.kind in setOf(JourneyKind.PERIOD, JourneyKind.POSTPARTUM)
}

/** Private device storage. Records are only changed by explicit user actions. */
class PersonalJourneyStore private constructor(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("personal_journey_private", Context.MODE_PRIVATE)
    private val mutable = MutableStateFlow(load())
    val state = mutable.asStateFlow()

    private fun load(): JourneyState = runCatching {
        val obj = JSONObject(prefs.getString("state", "{}") ?: "{}")
        val array = obj.optJSONArray("records") ?: JSONArray()
        val records = (0 until array.length()).mapNotNull { i ->
            runCatching {
                val r = array.getJSONObject(i)
                JourneyRecord(r.getString("id"), JourneyKind.valueOf(r.getString("kind")),
                    LocalDate.parse(r.getString("start")),
                    r.optString("end").takeIf { it.isNotBlank() }?.let(LocalDate::parse),
                    r.optString("due").takeIf { it.isNotBlank() }?.let(LocalDate::parse), r.optString("note"),
                    r.optJSONArray("symptoms")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList())
            }.getOrNull()
        }
        val paidArray = obj.optJSONArray("paidQadhaDates") ?: JSONArray()
        val paidDates = (0 until paidArray.length()).mapNotNull { i ->
            runCatching { LocalDate.parse(paidArray.optString(i)) }.getOrNull()
        }.toSet()
        JourneyState(JourneyGender.valueOf(obj.optString("gender", "UNSPECIFIED")), records,
            obj.optBoolean("pauseTracker", true), obj.optBoolean("pauseReminders", true),
            profilePromptCompleted = obj.optBoolean("profilePromptCompleted",
                obj.optString("gender", "UNSPECIFIED") != "UNSPECIFIED" || records.isNotEmpty()),
            cycleLength = obj.optInt("cycleLength", 28).coerceIn(15, 60),
            journeyReminders = obj.optBoolean("journeyReminders", true),
            legacyQadhaDebt = obj.optInt("legacyQadhaDebt", 0).coerceAtLeast(0),
            pregnancyQadhaDebt = obj.optInt("pregnancyQadhaDebt", 0).coerceAtLeast(0),
            paidQadhaDates = paidDates)
    }.getOrDefault(JourneyState())

    @Synchronized private fun save(value: JourneyState) {
        val array = JSONArray()
        value.records.forEach { r ->
            array.put(JSONObject().put("id", r.id).put("kind", r.kind.name)
                .put("start", r.start.toString()).put("end", r.end?.toString() ?: "")
                .put("due", r.due?.toString() ?: "").put("note", r.note)
                .put("symptoms", JSONArray(r.symptoms)))
        }
        val obj = JSONObject().put("gender", value.gender.name).put("records", array)
            .put("pauseTracker", value.pauseTracker).put("pauseReminders", value.pauseReminders)
            .put("profilePromptCompleted", value.profilePromptCompleted)
            .put("cycleLength", value.cycleLength).put("journeyReminders", value.journeyReminders)
            .put("legacyQadhaDebt", value.legacyQadhaDebt)
            .put("pregnancyQadhaDebt", value.pregnancyQadhaDebt)
            .put("paidQadhaDates", JSONArray(value.paidQadhaDates.map { it.toString() }.sorted()))
        prefs.edit().putString("state", obj.toString()).apply()
        mutable.value = value
        PrayerNotificationCoordinator.rescheduleFromCache(app, force = true)
        JourneyReminderScheduler.schedule(app, value)
    }

    fun setGender(gender: JourneyGender, completePrompt: Boolean = true) {
        // Retain private history when switching profiles. It remains available after switching back.
        save(state.value.copy(gender = gender, profilePromptCompleted = completePrompt))
    }
    fun setPreferences(tracker: Boolean, reminders: Boolean) =
        save(state.value.copy(pauseTracker = tracker, pauseReminders = reminders))
    fun setCycleLength(days: Int) = save(state.value.copy(cycleLength = days.coerceIn(15, 60)))
    fun setJourneyReminders(enabled: Boolean) = save(state.value.copy(journeyReminders = enabled))
    fun setLegacyQadhaDebt(days: Int) = save(state.value.copy(legacyQadhaDebt = days.coerceAtLeast(0)))
    fun setPregnancyQadhaDebt(days: Int) = save(state.value.copy(pregnancyQadhaDebt = days.coerceAtLeast(0)))
    fun togglePaidQadhaDate(date: LocalDate) {
        val next = state.value.paidQadhaDates.toMutableSet()
        if (!next.add(date)) next.remove(date)
        save(state.value.copy(paidQadhaDates = next))
    }

    fun putWithAutoMerge(record: JourneyRecord): MergeResult? {
        val today = LocalDate.now()
        if (state.value.gender != JourneyGender.FEMALE || record.start.isAfter(today)) return null
        if (record.end?.let { it.isBefore(record.start) || it.isAfter(today) } == true) return null
        val (updatedList, mergeResult) = PersonalJourneyEngine.mergeAdjacentPeriodRecords(state.value.records, record)
        save(state.value.copy(records = updatedList))
        return mergeResult
    }
    fun hasOfferedReminderPermission() = prefs.getBoolean("reminderPermissionOffered", false)
    fun markReminderPermissionOffered() { prefs.edit().putBoolean("reminderPermissionOffered", true).apply() }

    fun put(record: JourneyRecord): Boolean {
        if (!state.value.canSave(record, LocalDate.now())) return false
        val others = state.value.records.filterNot { it.id == record.id }
        save(state.value.copy(records = others + record))
        return true
    }

    fun transition(record: JourneyRecord): Boolean {
        val updated = state.value.transitionTo(record, LocalDate.now()) ?: return false
        save(updated)
        return true
    }

    fun finish(id: String) {
        val today = LocalDate.now()
        val records = state.value.records.map { if (it.id == id && it.end == null) it.copy(end = today) else it }
        save(state.value.copy(records = records))
    }

    fun recordBirth(id: String, day: LocalDate): Boolean {
        val pregnancy = state.value.records.firstOrNull { it.id == id && it.kind == JourneyKind.PREGNANCY && it.end == null } ?: return false
        if (day.isBefore(pregnancy.start) || day.isAfter(LocalDate.now())) return false
        val others = state.value.records.filterNot { it.id == id }
        if (others.any { (it.end ?: LocalDate.MAX) >= day }) return false
        val closed = if (day == pregnancy.start) emptyList() else listOf(pregnancy.copy(end = day.minusDays(1)))
        save(state.value.copy(records = others + closed + JourneyRecord(kind = JourneyKind.POSTPARTUM, start = day)))
        return true
    }
    fun remove(id: String) = save(state.value.copy(records = state.value.records.filterNot { it.id == id }))
    fun clear() = save(state.value.copy(records = emptyList()))

    /** Refresh the in-memory view after an account switch or a cloud restore. */
    @Synchronized fun reloadFromStorage() {
        val value = load()
        mutable.value = value
        PrayerNotificationCoordinator.rescheduleFromCache(app, force = true)
        JourneyReminderScheduler.schedule(app, value)
    }

    companion object {
        @Volatile private var instance: PersonalJourneyStore? = null
        fun from(context: Context) = instance ?: synchronized(this) {
            instance ?: PersonalJourneyStore(context).also { instance = it }
        }
    }
}
