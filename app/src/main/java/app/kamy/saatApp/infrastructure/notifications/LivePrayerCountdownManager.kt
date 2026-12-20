package app.kamy.saatApp.infrastructure.notifications

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.kamy.saatApp.MainActivity
import app.kamy.saatApp.R
import app.kamy.saatApp.core.locale.AppLocale
import app.kamy.saatApp.domain.model.PrayerType
import app.kamy.saatApp.infrastructure.cache.PrayerDayCache
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import app.kamy.saatApp.infrastructure.preferences.PrayerNotificationPreferencesStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The optional ongoing prayer status. Azan alarms and full-screen alerts are managed separately. */
object LivePrayerCountdownManager {
    const val NOTIFICATION_ID = 9101
    private const val REFRESH_REQUEST_CODE = 9102

    fun update(context: Context) {
        val app = context.applicationContext
        if (!PrayerNotificationPreferencesStore.from(app).isLiveCountdownEnabled()) {
            cancel(app)
            return
        }
        val bundle = PrayerScheduleCache.load(app)?.takeUnless { PrayerScheduleCache.isStale(app) }
        val prayers = bundle?.adzanPrayers?.takeIf { it.isNotEmpty() }
            ?: PrayerDayCache.load(app, requireToday = true)?.timings
                ?.filter { it.type != PrayerType.SUNRISE }
                ?.map { PrayerNotificationItem(it.type.aladhanKey, it.date.time) }
            ?: emptyList()
        val now = System.currentTimeMillis()
        val status = LivePrayerStatusPolicy.resolve(PrayerSurfaceSchedule.includeNextFajr(app, prayers, now), now)
        val current = status.current
        val next = status.next
        val arrived = status.phase == LivePrayerStatusPolicy.Phase.ARRIVED
        val finished = status.phase == LivePrayerStatusPolicy.Phase.FINISHED
        if (status.phase == LivePrayerStatusPolicy.Phase.UNAVAILABLE) {
            cancel(app)
            return
        }
        if (!NotificationManagerCompat.from(app).areNotificationsEnabled()) {
            cancel(app)
            return
        }

        val language = AppLanguageStore.from(app).current()
        val resources = AppLocale.resourcesFor(app, language)
        val locale = Locale.forLanguageTag(language.tag)
        val format = SimpleDateFormat("HH:mm", locale)
        val isMaghribNext = status.phase == LivePrayerStatusPolicy.Phase.UPCOMING &&
            next?.let { PrayerType.fromAladhanKey(it.name) } == PrayerType.MAGHRIB
        val towardsIftar = isMaghribNext && PrayerSurfaceSchedule.isRamadan()
        fun name(item: PrayerNotificationItem): String = resources.getString(when (PrayerType.fromAladhanKey(item.name)) {
            PrayerType.FAJR -> R.string.prayer_fajr
            PrayerType.DHUHR -> R.string.prayer_dhuhr
            PrayerType.ASR -> R.string.prayer_asr
            PrayerType.MAGHRIB -> R.string.prayer_maghrib
            PrayerType.ISHA -> R.string.prayer_isha
            PrayerType.SUNRISE -> R.string.prayer_sunrise
            null -> R.string.prayer_schedule
        })

        val label: String
        val title: String
        val time: String
        val target: Long?
        val transition: Long
        when {
            arrived && current != null -> {
                label = resources.getString(R.string.live_countdown_prayer_time_arrived)
                title = name(current)
                time = format.format(Date(current.fireAtMillis))
                target = null
                transition = current.fireAtMillis + LivePrayerStatusPolicy.ARRIVED_WINDOW
            }
            finished && current != null -> {
                label = if (PrayerSurfaceSchedule.isRamadan() &&
                    PrayerType.fromAladhanKey(current.name) == PrayerType.MAGHRIB
                ) {
                    resources.getString(R.string.live_countdown_iftar_finished)
                } else {
                    resources.getString(R.string.live_countdown_prayer_finished_format, name(current))
                }
                title = next?.let(::name) ?: name(current)
                time = next?.let { format.format(Date(it.fireAtMillis)) }.orEmpty()
                target = next?.fireAtMillis
                transition = current.fireAtMillis + LivePrayerStatusPolicy.FINISHED_WINDOW
            }
            else -> {
                val upcoming = next ?: return
                label = resources.getString(
                    if (towardsIftar) R.string.live_countdown_towards_iftar else R.string.live_countdown_next_prayer_title
                )
                title = name(upcoming)
                time = format.format(Date(upcoming.fireAtMillis))
                target = upcoming.fireAtMillis
                transition = upcoming.fireAtMillis
            }
        }
        val base = SystemClock.elapsedRealtime() + ((target ?: now) - now).coerceAtLeast(0L)
        val expanded = RemoteViews(app.packageName, R.layout.notification_prayer_live_countdown)
        val collapsed = RemoteViews(app.packageName, R.layout.notification_prayer_live_countdown_collapsed)
        for (view in listOf(expanded, collapsed)) {
            view.setTextViewText(R.id.saat_live_label, label)
            view.setTextViewText(R.id.saat_live_name, title)
            view.setTextViewText(R.id.saat_live_time, time)
            view.setViewVisibility(R.id.saat_live_clock, if (target != null) View.VISIBLE else View.GONE)
            view.setViewVisibility(R.id.saat_live_time, if (time.isNotEmpty() && target == null) View.VISIBLE else View.GONE)
            if (target != null) {
                view.setChronometer(R.id.saat_live_clock, base, null, true)
                view.setChronometerCountDown(R.id.saat_live_clock, true)
            }
        }
        val imsak = bundle?.imsak
        val iftarDetail = if (towardsIftar && imsak != null) {
            resources.getString(R.string.live_countdown_iftar_imsak_format, time,
                format.format(Date(imsak.fireAtMillis)))
        } else if (towardsIftar) time else ""
        expanded.setTextViewText(R.id.saat_live_detail, iftarDetail)
        expanded.setViewVisibility(R.id.saat_live_detail, if (iftarDetail.isEmpty()) View.GONE else View.VISIBLE)
        val hasProgress = target != null && current != null
        expanded.setViewVisibility(R.id.saat_live_progress, if (hasProgress) View.VISIBLE else View.GONE)
        if (hasProgress) {
            val span = (target - current.fireAtMillis).coerceAtLeast(1L)
            val progress = (((now - current.fireAtMillis).coerceIn(0L, span) * 100) / span).toInt()
            expanded.setProgressBar(R.id.saat_live_progress, 100, progress, false)
        }
        expanded.setViewVisibility(R.id.btn_open_app, if (arrived) View.VISIBLE else View.GONE)
        expanded.setTextViewText(R.id.btn_open_app, resources.getString(R.string.live_countdown_open_app))
        val intent = Intent(app, MainActivity::class.java).apply {
            data = android.net.Uri.parse("saat://today")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val open = PendingIntent.getActivity(app, NOTIFICATION_ID, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        expanded.setOnClickPendingIntent(R.id.btn_open_app, open)
        NotificationChannels.ensureAll(app)
        val notification = NotificationCompat.Builder(app, NotificationChannels.LIVE_PRAYER_COUNTDOWN)
            .setSmallIcon(R.drawable.saat_status_icon)
            .setContentTitle(title)
            .setContentText(label)
            .setCustomContentView(collapsed)
            .setCustomBigContentView(expanded)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setContentIntent(open)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        try {
            (app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .notify(NOTIFICATION_ID, notification)
            scheduleTransition(app, transition + 500L)
        } catch (_: SecurityException) {
            cancel(app)
        }
    }

    fun cancel(context: Context) {
        val app = context.applicationContext
        (app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTIFICATION_ID)
        val pending = PendingIntent.getBroadcast(app, REFRESH_REQUEST_CODE,
            Intent(app, LivePrayerCountdownReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE) ?: return
        (app.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        pending.cancel()
    }

    private fun scheduleTransition(context: Context, time: Long) {
        if (time <= System.currentTimeMillis()) return
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(context, REFRESH_REQUEST_CODE,
            Intent(context, LivePrayerCountdownReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pending)
            } else {
                alarms.setExact(AlarmManager.RTC_WAKEUP, time, pending)
            }
        } catch (_: SecurityException) {
            alarms.set(AlarmManager.RTC_WAKEUP, time, pending)
        }
    }
}
