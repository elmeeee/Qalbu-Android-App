package app.kamy.saatApp.infrastructure.preferences

import app.kamy.saatApp.features.personaljourney.PersonalJourneyStore
import java.time.LocalDate
import android.content.Context
import app.kamy.saatApp.domain.model.OptionalWorshipHabit
import app.kamy.saatApp.domain.model.PrayerType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PrayerDayProgress(
    val dayKey: String,
    val completedCount: Int,
    val totalCount: Int = 4,
    val isPrayerDone: Boolean = false,
    val isQuranDone: Boolean = false,
    val isSunnahDone: Boolean = false,
    val isDhikrDone: Boolean = false
) {
    val fraction: Float get() = completedCount.toFloat() / totalCount.coerceAtLeast(1)
    val isPerfectDay: Boolean get() = completedCount >= totalCount || (isPrayerDone && isQuranDone && isSunnahDone && isDhikrDone)
}

object PrayerTrackerStore {
    private const val PREFS = "saat_prayer_tracker"
    private const val KEY_BEST_STREAK = "best_streak"
    private val dayKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    val TRACKED_PRAYERS = PrayerType.ADZAN_NOTIFICATION_PRAYERS

    fun todayKey(): String = dayKeyFormat.format(Date())

    fun dayKeyFor(calendar: Calendar): String = dayKeyFormat.format(calendar.time)

    fun isCompleted(context: Context, prayer: PrayerType, dayKey: String = todayKey()): Boolean {
        val key = prefKey(prayer, dayKey)
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(key, false)
    }

    fun setCompleted(
        context: Context,
        prayer: PrayerType,
        completed: Boolean,
        dayKey: String = todayKey()
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(prefKey(prayer, dayKey), completed)
            .apply()
        updateBestStreakIfNeeded(context)
    }

    fun toggle(context: Context, prayer: PrayerType, dayKey: String = todayKey()): Boolean {
        val next = !isCompleted(context, prayer, dayKey)
        setCompleted(context, prayer, next, dayKey)
        return next
    }

    fun isOptionalCompleted(
        context: Context,
        habit: OptionalWorshipHabit,
        dayKey: String = todayKey()
    ): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(optionalPrefKey(habit, dayKey), false)
    }

    fun setOptionalCompleted(
        context: Context,
        habit: OptionalWorshipHabit,
        completed: Boolean,
        dayKey: String = todayKey()
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(optionalPrefKey(habit, dayKey), completed)
            .apply()
        updateBestStreakIfNeeded(context)
    }

    fun toggleOptional(
        context: Context,
        habit: OptionalWorshipHabit,
        dayKey: String = todayKey()
    ): Boolean {
        val next = !isOptionalCompleted(context, habit, dayKey)
        setOptionalCompleted(context, habit, next, dayKey)
        return next
    }

    fun completedCount(context: Context, dayKey: String = todayKey()): Int =
        TRACKED_PRAYERS.count { isCompleted(context, it, dayKey) }

    fun isDailyPrayerCompleted(context: Context, dayKey: String = todayKey()): Boolean {
        return isOptionalCompleted(context, OptionalWorshipHabit.QIYAMUL_LAIL, dayKey) ||
            completedCount(context, dayKey) >= TRACKED_PRAYERS.size
    }

    fun setDailyPrayerCompleted(
        context: Context,
        completed: Boolean,
        dayKey: String = todayKey()
    ) {
        setOptionalCompleted(context, OptionalWorshipHabit.QIYAMUL_LAIL, completed, dayKey)
        TRACKED_PRAYERS.forEach { prayer ->
            setCompleted(context, prayer, completed, dayKey)
        }
    }

    fun dayProgress(context: Context, dayKey: String = todayKey()): PrayerDayProgress {
        val isPrayerDone = isDailyPrayerCompleted(context, dayKey)
        val isQuranDone = isOptionalCompleted(context, OptionalWorshipHabit.READ_QURAN, dayKey)
        val isSunnahDone = isOptionalCompleted(context, OptionalWorshipHabit.DHUHA, dayKey) || isOptionalCompleted(context, OptionalWorshipHabit.RAWATIB, dayKey)
        val isDhikrDone = isOptionalCompleted(context, OptionalWorshipHabit.DHIKR_MORNING, dayKey) || isOptionalCompleted(context, OptionalWorshipHabit.DHIKR_EVENING, dayKey)

        val journeyCount = listOf(isPrayerDone, isQuranDone, isSunnahDone, isDhikrDone).count { it }

        return PrayerDayProgress(
            dayKey = dayKey,
            completedCount = journeyCount,
            totalCount = 4,
            isPrayerDone = isPrayerDone,
            isQuranDone = isQuranDone,
            isSunnahDone = isSunnahDone,
            isDhikrDone = isDhikrDone
        )
    }

    fun weekProgress(context: Context): List<PrayerDayProgress> {
        val cal = Calendar.getInstance()
        return (6 downTo 0).map { offset ->
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            dayProgress(context, dayKeyFormat.format(cal.time))
        }
    }

    fun monthProgress(context: Context, year: Int, month: Int): List<PrayerDayProgress> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..daysInMonth).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            dayProgress(context, dayKeyFormat.format(cal.time))
        }
    }

    fun currentStreak(context: Context): Int {
        val cal = Calendar.getInstance()
        var streak = 0
        val journey = PersonalJourneyStore.from(context).state.value
        repeat(400) {
            val key = dayKeyFormat.format(cal.time)
            if (journey.isTrackingPausedOn(LocalDate.parse(key))) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                return@repeat
            }
            val progress = dayProgress(context, key)
            if (progress.isPerfectDay) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else if (streak == 0 && key == todayKey() && progress.completedCount > 0) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                return streak
            }
        }
        return streak
    }

    fun bestStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_BEST_STREAK, 0).coerceAtLeast(currentStreak(context))
    }

    fun challengeTargetDays(streak: Int): Int = when {
        streak < 7 -> 7
        streak < 30 -> 30
        streak < 40 -> 40
        else -> ((streak / 10) + 1) * 10
    }

    private fun updateBestStreakIfNeeded(context: Context) {
        val current = currentStreak(context)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val best = prefs.getInt(KEY_BEST_STREAK, 0)
        if (current > best) {
            prefs.edit().putInt(KEY_BEST_STREAK, current).apply()
        }
    }

    fun getAllRecords(context: Context): Map<String, Boolean> {
        val all = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).all
        val result = mutableMapOf<String, Boolean>()
        for ((key, value) in all) {
            if (value is Boolean) {
                result[key] = value
            }
        }
        return result
    }

    fun restoreRecords(context: Context, cloudRecords: Map<String, Boolean>, cloudBestStreak: Int = 0) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for ((key, cloudValue) in cloudRecords) {
            val localValue = prefs.getBoolean(key, false)
            editor.putBoolean(key, localValue || cloudValue)
        }
        val currentBest = prefs.getInt(KEY_BEST_STREAK, 0)
        if (cloudBestStreak > currentBest) {
            editor.putInt(KEY_BEST_STREAK, cloudBestStreak)
        }
        editor.apply()
        updateBestStreakIfNeeded(context)
    }

    fun clearAll(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    private fun prefKey(prayer: PrayerType, dayKey: String): String =
        "${dayKey}_${prayer.name.lowercase()}"

    private fun optionalPrefKey(habit: OptionalWorshipHabit, dayKey: String): String =
        "${dayKey}_opt_${habit.prefKey}"
}
