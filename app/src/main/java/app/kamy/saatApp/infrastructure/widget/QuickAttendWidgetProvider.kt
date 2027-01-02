package app.kamy.saatApp.infrastructure.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import app.kamy.saatApp.MainActivity
import app.kamy.saatApp.R
import app.kamy.saatApp.domain.model.PrayerType
import app.kamy.saatApp.infrastructure.notifications.PrayerScheduleCache
import app.kamy.saatApp.infrastructure.preferences.PrayerTrackerStore

class QuickAttendWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        update(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_MARK_PRAYER) {
            val prayerName = intent.getStringExtra(EXTRA_PRAYER) ?: return
            val prayer = runCatching { PrayerType.valueOf(prayerName) }.getOrNull() ?: return
            val today = PrayerTrackerStore.todayKey()
            WidgetTapQueue.enqueuePrayerTap(context, prayer, today)
            PrayerTrackerStore.setCompleted(context, prayer, true, today)
            update(context)
            PrayerWidgetUpdater.updateAll(context)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetCoordinator.onWidgetsEnabled(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetCoordinator.onWidgetsDisabled(context)
    }

    companion object {
        const val ACTION_MARK_PRAYER = "app.kamy.saatApp.widget.ACTION_MARK_PRAYER"
        const val EXTRA_PRAYER = "prayer_name"

        fun update(context: Context) {
            val app = context.applicationContext
            val manager = AppWidgetManager.getInstance(app)
            val ids = manager.getAppWidgetIds(ComponentName(app, QuickAttendWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val now = System.currentTimeMillis()
            val today = PrayerTrackerStore.todayKey()
            val currentPrayer = resolveActivePrayer(app, now)
            val pendingToday = WidgetTapQueue.read(app).pendingPrayersForDay(today)
            val isDone = PrayerTrackerStore.isCompleted(app, currentPrayer, today) ||
                pendingToday.contains(currentPrayer.name)

            val label = prayerDisplayLabel(app, currentPrayer)
            val openApp = PendingIntent.getActivity(
                app,
                401,
                Intent(app, MainActivity::class.java).apply {
                    data = Uri.parse("saat://today")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            ids.forEach { widgetId ->
                val markIntent = Intent(app, QuickAttendWidgetProvider::class.java).apply {
                    action = ACTION_MARK_PRAYER
                    putExtra(EXTRA_PRAYER, currentPrayer.name)
                    data = Uri.parse("saat://widget-attend/$widgetId/${currentPrayer.name}")
                }
                val markPending = PendingIntent.getBroadcast(
                    app,
                    widgetId,
                    markIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val views = RemoteViews(app.packageName, R.layout.widget_quick_attend).apply {
                    setTextViewText(R.id.widget_attend_prayer, label)
                    setTextViewText(
                        R.id.widget_attend_status,
                        if (isDone) "Sudah tercatat hari ini" else "Ketuk untuk mencatat salat"
                    )
                    setTextViewText(R.id.widget_attend_button, if (isDone) "✓ Selesai" else "Catat")
                    setOnClickPendingIntent(R.id.widget_quick_attend_root, openApp)
                    setOnClickPendingIntent(R.id.widget_attend_button, markPending)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }

        private fun resolveActivePrayer(context: Context, nowMs: Long): PrayerType {
            val today = PrayerTrackerStore.todayKey()
            val bundle = PrayerScheduleCache.load(context)?.takeIf { it.dayKey == today }
            val pastPrayer = bundle?.adzanPrayers
                ?.filter { it.fireAtMillis <= nowMs }
                ?.maxByOrNull { it.fireAtMillis }
            return pastPrayer?.let { PrayerType.fromAladhanKey(it.name) } ?: PrayerType.FAJR
        }

        private fun prayerDisplayLabel(context: Context, prayer: PrayerType): String = when (prayer) {
            PrayerType.FAJR -> context.getString(R.string.prayer_fajr)
            PrayerType.DHUHR -> context.getString(R.string.prayer_dhuhr)
            PrayerType.ASR -> context.getString(R.string.prayer_asr)
            PrayerType.MAGHRIB -> context.getString(R.string.prayer_maghrib)
            PrayerType.ISHA -> context.getString(R.string.prayer_isha)
            else -> prayer.name
        }
    }
}
