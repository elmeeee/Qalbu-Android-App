package app.kamy.saatApp.infrastructure.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import app.kamy.saatApp.infrastructure.cache.PrayerDayCache
import app.kamy.saatApp.infrastructure.notifications.PrayerScheduleCache
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object WidgetRefreshScheduler {

    private const val REQUEST_CODE = 88021

    fun schedule(context: Context) {
        if (!WidgetCoordinator.hasAnyWidgets(context)) return
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntent(appContext)
        val now = System.currentTimeMillis()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        val bundle = PrayerScheduleCache.load(appContext)?.takeIf { it.dayKey == today }
        val times = bundle?.adzanPrayers?.map { it.fireAtMillis }
            ?: PrayerDayCache.load(appContext, requireToday = true)?.timings
                ?.filter { it.type != app.kamy.saatApp.domain.model.PrayerType.SUNRISE }?.map { it.date.time }
            ?: emptyList()
        if (times.isEmpty()) {
            cancel(appContext)
            return
        }
        val midnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val next = PrayerWidgetRefreshPolicy.nextBoundary(now, times, midnight) ?: return
        // Inexact, non-wakeup refresh at a visible state boundary.
        alarmManager.set(AlarmManager.RTC, next, pendingIntent)
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(appContext))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WidgetRefreshReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
