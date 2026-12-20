package app.kamy.saatApp.infrastructure.notifications

import android.content.Context
import app.kamy.saatApp.di.PrayerRefreshEntryPoint
import app.kamy.saatApp.domain.model.PrayerType
import app.kamy.saatApp.domain.prayer.LocalPrayerCalculator
import dagger.hilt.android.EntryPointAccessors
import java.util.Calendar
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/** Adds tomorrow's Fajr using the same local calculator and saved settings as the app. */
object PrayerSurfaceSchedule {
    /** Match the Hijrah calendar used by LocalPrayerCalculator without comparing translated month names. */
    fun isRamadan(): Boolean = runCatching {
        HijrahDate.now().get(ChronoField.MONTH_OF_YEAR) == 9
    }.getOrDefault(false)

    fun includeNextFajr(context: Context, prayers: List<PrayerNotificationItem>, now: Long): List<PrayerNotificationItem> {
        if (prayers.isEmpty() || prayers.any { it.fireAtMillis > now }) return prayers
        val coords = PrayerScheduleCache.loadCoordinates(context) ?: return prayers
        val next = runCatching {
            val settings = EntryPointAccessors.fromApplication(
                context.applicationContext, PrayerRefreshEntryPoint::class.java
            ).prayerCalculationStore()
            val tomorrow = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_MONTH, 1)
            }
            LocalPrayerCalculator.fetchTimings(
                latitude = coords.first,
                longitude = coords.second,
                method = settings.current(),
                madhab = settings.currentMadhab(),
                timestamp = tomorrow.timeInMillis / 1000L
            ).timings.firstOrNull { it.type == PrayerType.FAJR }
        }.getOrNull() ?: return prayers
        if (next.date.time <= now) return prayers
        return prayers + PrayerNotificationItem(PrayerType.FAJR.aladhanKey, next.date.time)
    }
}
