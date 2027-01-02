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

class NextPrayerClearWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        update(context)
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
        fun update(context: Context) {
            val app = context.applicationContext
            val manager = AppWidgetManager.getInstance(app)
            val ids = manager.getAppWidgetIds(ComponentName(app, NextPrayerClearWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val snapshot = PrayerWidgetRenderer.snapshot(app)
            val openToday = PendingIntent.getActivity(
                app,
                404,
                Intent(app, MainActivity::class.java).apply {
                    data = Uri.parse("saat://today")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val title = when {
                !snapshot.isAvailable -> snapshot.stateTitle
                snapshot.isArrived -> snapshot.statePrayerName
                snapshot.hasNextPrayer -> snapshot.nextPrayerName
                else -> snapshot.stateTitle
            }
            val time = when {
                !snapshot.isAvailable -> ""
                snapshot.isArrived -> snapshot.stateTimeStr
                snapshot.hasNextPrayer -> snapshot.nextPrayerTimeStr
                else -> ""
            }
            val views = RemoteViews(app.packageName, R.layout.widget_next_prayer_clear).apply {
                setTextViewText(R.id.widget_next_clear_name, title)
                setTextViewText(R.id.widget_next_clear_time, time)
                setOnClickPendingIntent(R.id.widget_next_clear_root, openToday)
            }
            ids.forEach { manager.updateAppWidget(it, views) }
        }
    }
}
