package app.kamy.saatApp.infrastructure.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import app.kamy.saatApp.MainActivity
import app.kamy.saatApp.R
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import java.util.Locale

object PrayerWidgetUpdater {
    private val slotIds = intArrayOf(R.id.saat_slot_1, R.id.saat_slot_2, R.id.saat_slot_3,
        R.id.saat_slot_4, R.id.saat_slot_5, R.id.saat_slot_6)
    private val nameIds = intArrayOf(R.id.saat_slot_name_1, R.id.saat_slot_name_2, R.id.saat_slot_name_3,
        R.id.saat_slot_name_4, R.id.saat_slot_name_5, R.id.saat_slot_name_6)
    private val timeIds = intArrayOf(R.id.saat_slot_time_1, R.id.saat_slot_time_2, R.id.saat_slot_time_3,
        R.id.saat_slot_time_4, R.id.saat_slot_time_5, R.id.saat_slot_time_6)

    fun updateAll(context: Context) = update(context, null)
    fun updateSmall(context: Context) = update(context, PrayerWidgetSmallProvider::class.java)
    fun updateMedium(context: Context) = update(context, PrayerWidgetMediumProvider::class.java)
    fun updateLarge(context: Context) = update(context, PrayerWidgetProvider::class.java)
    fun updateTimes(context: Context) = update(context, PrayerWidgetTimesProvider::class.java)

    private fun update(context: Context, only: Class<*>?) {
        val app = context.applicationContext
        val manager = AppWidgetManager.getInstance(app)
        val layouts = listOf(
            PrayerWidgetSmallProvider::class.java to R.layout.prayer_widget_small,
            PrayerWidgetMediumProvider::class.java to R.layout.prayer_widget_medium,
            PrayerWidgetProvider::class.java to R.layout.prayer_widget_large,
            PrayerWidgetTimesProvider::class.java to R.layout.prayer_widget_times
        ).filter { only == null || it.first == only }
        val installed = layouts.map { (provider, layout) ->
            manager.getAppWidgetIds(ComponentName(app, provider)) to layout
        }.filter { it.first.isNotEmpty() }
        if (installed.isEmpty()) return

        val snapshot = PrayerWidgetRenderer.snapshot(app)
        val locale = Locale.forLanguageTag(AppLanguageStore.from(app).current().tag)
        val config = Configuration(app.resources.configuration).apply { setLocale(locale) }
        val localized = app.createConfigurationContext(config)
        val intent = Intent(app, MainActivity::class.java).apply {
            data = Uri.parse("saat://today")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val open = PendingIntent.getActivity(app, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        for ((ids, layout) in installed) {
            val views = if (!snapshot.isAvailable) {
                RemoteViews(app.packageName, R.layout.prayer_widget_unavailable).apply {
                    setTextViewText(R.id.widget_unavailable_title, snapshot.stateTitle)
                    setOnClickPendingIntent(R.id.widget_unavailable_root, open)
                }
            } else {
                RemoteViews(app.packageName, layout).apply {
                    val root = when (layout) {
                        R.layout.prayer_widget_small -> R.id.prayer_widget_small_root
                        R.layout.prayer_widget_medium -> R.id.prayer_widget_medium_root
                        R.layout.prayer_widget_times -> R.id.prayer_widget_times_root
                        else -> R.id.prayer_widget_root
                    }
                    setOnClickPendingIntent(root, open)
                    if (layout == R.layout.prayer_widget_small) {
                        val mark = when {
                            snapshot.isRamadan -> R.drawable.ic_live_ramadan
                            snapshot.streakCount > 0 -> R.drawable.ic_widget_water_drop
                            else -> R.drawable.worship_ui_salat
                        }
                        setImageViewResource(R.id.saat_widget_mark, mark)
                        val showStreak = !snapshot.isRamadan && snapshot.streakCount > 0
                        setViewVisibility(R.id.saat_widget_streak, if (showStreak) View.VISIBLE else View.GONE)
                        if (showStreak) setTextViewText(R.id.saat_widget_streak, snapshot.streakCount.toString())
                    }
                    if (layout != R.layout.prayer_widget_times) {
                        val title = when {
                            snapshot.isArrived -> snapshot.statePrayerName
                            snapshot.isFinished -> snapshot.stateTitle
                            snapshot.hasNextPrayer -> snapshot.nextPrayerName
                            else -> snapshot.stateTitle
                        }
                        val time = when {
                            snapshot.isArrived -> snapshot.stateTimeStr
                            snapshot.hasNextPrayer -> snapshot.nextPrayerTimeStr
                            else -> ""
                        }
                        setTextViewText(R.id.saat_widget_name, title)
                        setTextViewText(R.id.saat_widget_time, time)
                        setViewVisibility(R.id.saat_widget_time, if (time.isEmpty()) View.GONE else View.VISIBLE)
                        if (layout != R.layout.prayer_widget_small) {
                            val label = when {
                                snapshot.isArrived -> localized.getString(R.string.live_countdown_prayer_time_arrived)
                                snapshot.isFinished -> localized.getString(R.string.live_countdown_next_label)
                                snapshot.isIftarNext -> localized.getString(R.string.live_countdown_towards_iftar)
                                else -> localized.getString(R.string.prayer_widget_next_label)
                            }
                            setTextViewText(R.id.saat_widget_kicker, label)
                        }
                    } else {
                        setTextViewText(R.id.saat_widget_kicker, localized.getString(R.string.prayer_schedule))
                    }
                    if (layout == R.layout.prayer_widget_large || layout == R.layout.prayer_widget_times) {
                        snapshot.slots.forEachIndexed { index, slot ->
                            if (index < slotIds.size) {
                                setTextViewText(nameIds[index], slot.label)
                                setTextViewText(timeIds[index], slot.time)
                                setInt(slotIds[index], "setBackgroundResource",
                                    if (slot.isActive) R.drawable.saat_active_cell else android.R.color.transparent)
                            }
                        }
                    }
                    if (layout == R.layout.prayer_widget_large) {
                        val countdown = snapshot.hasNextPrayer && !snapshot.isArrived
                        setViewVisibility(R.id.saat_widget_countdown, if (countdown) View.VISIBLE else View.GONE)
                        if (countdown) {
                            setChronometer(R.id.saat_widget_countdown, snapshot.chronometerBase, null, true)
                            setChronometerCountDown(R.id.saat_widget_countdown, true)
                        }
                    }
                }
            }
            ids.forEach { manager.updateAppWidget(it, views) }
        }
    }
}
