package app.kamy.saatApp.infrastructure.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context

object WidgetCoordinator {

    fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        PrayerWidgetUpdater.updateAll(appContext)
        QuickAttendWidgetProvider.update(appContext)
        TasbihWidgetProvider.update(appContext)
        ReadingStreakWidgetProvider.update(appContext)
        NextPrayerClearWidgetProvider.update(appContext)
        WidgetRefreshScheduler.schedule(appContext)
    }

    fun hasAnyWidgets(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context.applicationContext)
        return widgetProviders().any { provider ->
            manager.getAppWidgetIds(ComponentName(context.applicationContext, provider)).isNotEmpty()
        }
    }

    fun onWidgetsEnabled(context: Context) {
        refreshAll(context)
        WidgetRefreshScheduler.schedule(context)
    }

    fun onWidgetsDisabled(context: Context) {
        if (!hasAnyWidgets(context)) {
            WidgetRefreshScheduler.cancel(context)
        }
    }

    private fun widgetProviders(): List<Class<*>> = listOf(
        PrayerWidgetProvider::class.java,
        PrayerWidgetSmallProvider::class.java,
        PrayerWidgetMediumProvider::class.java,
        PrayerWidgetTimesProvider::class.java,
        QuickAttendWidgetProvider::class.java,
        TasbihWidgetProvider::class.java,
        ReadingStreakWidgetProvider::class.java,
        NextPrayerClearWidgetProvider::class.java
    )
}
