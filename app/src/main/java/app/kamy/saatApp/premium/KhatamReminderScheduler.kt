package app.kamy.saatApp.premium

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.kamy.saatApp.MainActivity
import app.kamy.saatApp.R
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Schedules a gentle daily local reminder (19:30) while the user has an active
 * Khatam Planner goal with remaining juz due today.
 * Cancelled automatically when the plan is canceled or completed.
 */
object KhatamReminderScheduler {
    private const val CHANNEL = "khatam_planner_reminders_v1"
    private const val REQUEST_CODE = 19041
    private const val NOTIFICATION_ID = 19042
    private const val PREFS = "khatam_reminder_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_LAST_DAY = "last_sent_day"
    const val REMINDER_HOUR = 19
    const val REMINDER_MINUTE = 30

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
        schedule(context)
    }

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, KhatamReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun cancel(context: Context) {
        val app = context.applicationContext
        val alarms = app.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching {
            alarms.cancel(pendingIntent(app))
            (app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)
                ?.cancel(NOTIFICATION_ID)
        }
    }

    fun schedule(context: Context) {
        val app = context.applicationContext
        val plan = PremiumLearningStore.read(app).plan
        if (plan == null || !isEnabled(app) || plan.completedJuz.size >= 30 || !PremiumAccess.isActive()) {
            cancel(app)
            return
        }
        val alarms = app.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val targetTime = LocalTime.of(REMINDER_HOUR, REMINDER_MINUTE)
        val todayAt = today.atTime(targetTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val trigger = if (todayAt > now + 60_000L) {
            todayAt
        } else {
            today.plusDays(1).atTime(targetTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= 23) {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pendingIntent(app))
            } else {
                alarms.set(AlarmManager.RTC_WAKEUP, trigger, pendingIntent(app))
            }
        }
    }

    fun deliver(context: Context) {
        val app = context.applicationContext
        val plan = PremiumLearningStore.read(app).plan
        if (plan == null || !isEnabled(app) || plan.completedJuz.size >= 30 || !PremiumAccess.isActive()) {
            cancel(app)
            return
        }
        val todayEpoch = LearningSchedule.todayDay()
        val due = LearningSchedule.today(plan, todayEpoch)
        if (due.isEmpty()) {
            schedule(app)
            return
        }
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(KEY_LAST_DAY, -1L) == todayEpoch) {
            schedule(app)
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            schedule(app)
            return
        }
        if (!NotificationManagerCompat.from(app).areNotificationsEnabled()) {
            schedule(app)
            return
        }
        val lang = AppLanguageStore.from(app).current()
        fun loc(id: String, ms: String, en: String) = when (lang) {
            AppLanguage.INDONESIAN -> id
            AppLanguage.MALAY -> ms
            else -> en
        }
        val firstJuz = due.first()
        val title = loc(
            "Waktunya Target Khatam ✨",
            "Masa Sasaran Khatam ✨",
            "Time for Your Khatam Goal ✨"
        )
        val body = loc(
            "Target hari ini: Juz $firstJuz (${due.size} juz terjadwal). Progresmu: ${plan.completedJuz.size}/30 juz. Yuk lanjutkan perlahan.",
            "Sasaran hari ini: Juz $firstJuz (${due.size} juz). Kemajuan: ${plan.completedJuz.size}/30 juz. Jom teruskan dengan tenang.",
            "Today's goal: Juz $firstJuz (${due.size} scheduled). Progress: ${plan.completedJuz.size}/30 juz. Keep going gently."
        )
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL,
                    loc("Pengingat Perencana Khatam", "Peringatan Perancang Khatam", "Khatam Planner Reminders"),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
        val openIntent = PendingIntent.getActivity(
            app,
            REQUEST_CODE,
            Intent(app, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse("saat://today")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.saat_status_icon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()
        runCatching {
            manager.notify(NOTIFICATION_ID, notification)
            prefs.edit().putLong(KEY_LAST_DAY, todayEpoch).apply()
        }
        schedule(app)
    }
}

class KhatamReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        KhatamReminderScheduler.deliver(context)
    }
}
