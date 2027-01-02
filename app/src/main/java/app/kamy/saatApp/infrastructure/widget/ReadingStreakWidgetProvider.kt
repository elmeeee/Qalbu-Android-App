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
import app.kamy.saatApp.infrastructure.preferences.LocalReadingProgressStore
import app.kamy.saatApp.infrastructure.preferences.PrayerTrackerStore

class ReadingStreakWidgetProvider : AppWidgetProvider() {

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
            val ids = manager.getAppWidgetIds(ComponentName(app, ReadingStreakWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val progress = LocalReadingProgressStore.load(app)
            val streak = PrayerTrackerStore.currentStreak(app)
            val title = if (progress != null) {
                "Surah ${progress.chapterNumber} · Ayat ${progress.verseNumber}"
            } else {
                "Mulai baca Al-Qur'an"
            }
            val openQuran = PendingIntent.getActivity(
                app,
                403,
                Intent(app, MainActivity::class.java).apply {
                    data = Uri.parse("saat://quran")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(app.packageName, R.layout.widget_reading_streak).apply {
                setTextViewText(R.id.widget_reading_title, title)
                setTextViewText(R.id.widget_reading_streak, "Streak $streak hari")
                setOnClickPendingIntent(R.id.widget_reading_streak_root, openQuran)
            }
            ids.forEach { manager.updateAppWidget(it, views) }
        }
    }
}
