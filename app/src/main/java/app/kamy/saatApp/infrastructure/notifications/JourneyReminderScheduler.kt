package app.kamy.saatApp.infrastructure.notifications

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
import app.kamy.saatApp.features.personaljourney.JourneyGender
import app.kamy.saatApp.features.personaljourney.JourneyKind
import app.kamy.saatApp.features.personaljourney.JourneyState
import app.kamy.saatApp.features.personaljourney.PersonalJourneyStore
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Inexact, device-local reminders. An estimate never changes the recorded condition. */
object JourneyReminderScheduler {
    private const val CHANNEL = "personal_journey_reminders_v1"
    private const val REQUEST = 18041
    private const val NOTIFICATION = 18042
    private const val PREFS = "journey_reminder_delivery"

    data class Reminder(val kind: JourneyKind, val date: LocalDate, val notifyOn: LocalDate) {
        val key get() = "$kind:$date"
    }

    fun next(state: JourneyState, today: LocalDate = LocalDate.now()): Reminder? {
        if (state.gender != JourneyGender.FEMALE || !state.journeyReminders) return null
        val active = state.active(today)
        return when (active?.kind) {
            JourneyKind.PREGNANCY -> active.due?.takeUnless { it < today }?.let {
                Reminder(JourneyKind.PREGNANCY, it, it.minusDays(7))
            }
            JourneyKind.POSTPARTUM -> active.start.plusDays(7).takeIf { it >= today }?.let {
                Reminder(JourneyKind.POSTPARTUM, it, it)
            }
            JourneyKind.PERIOD -> null // Wait for the user to record the end of the current period.
            null -> state.predictedPeriod(today)?.takeUnless { it < today }?.let {
                Reminder(JourneyKind.PERIOD, it, it.minusDays(2))
            }
        }
    }

    private fun pending(context: Context) = PendingIntent.getBroadcast(
        context, REQUEST, Intent(context, JourneyReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun schedule(context: Context, state: JourneyState = PersonalJourneyStore.from(context).state.value) {
        val app = context.applicationContext
        val alarms = app.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = pending(app)
        runCatching {
            alarms.cancel(intent)
            if (!state.journeyReminders || state.gender != JourneyGender.FEMALE) {
                (app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.cancel(NOTIFICATION)
            }
            var reminder = next(state) ?: return@runCatching
            val last = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("last", null)
            if (last == reminder.key) {
                if (reminder.kind != JourneyKind.PERIOD) return@runCatching
                reminder = next(state, reminder.date.plusDays(1)) ?: return@runCatching
            }
            val at = reminder.notifyOn.atTime(LocalTime.of(9, 0)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val trigger = maxOf(at, System.currentTimeMillis() + 60_000L)
            // No exact-alarm permission is needed for a day-level reminder.
            if (Build.VERSION.SDK_INT >= 23) alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, intent)
            else alarms.set(AlarmManager.RTC_WAKEUP, trigger, intent)
        }
    }

    fun deliver(context: Context) {
        val app = context.applicationContext
        val reminder = next(PersonalJourneyStore.from(app).state.value) ?: return
        val today = LocalDate.now()
        if (today < reminder.notifyOn || today > reminder.date) {
            schedule(app)
            return
        }
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString("last", null) == reminder.key) return
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        if (!NotificationManagerCompat.from(app).areNotificationsEnabled()) return
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = AppLanguageStore.from(app).current()
        fun localized(id: String, en: String, ms: String) = when (lang) {
            AppLanguage.INDONESIAN -> id
            AppLanguage.ENGLISH -> en
            AppLanguage.MALAY -> ms
        }
        val title = localized("Pengingat pribadi", "Personal reminder", "Peringatan peribadi")
        val body = when (reminder.kind) {
            JourneyKind.PERIOD -> localized("Perkiraan haidmu sudah dekat. Buka Sāat untuk melihat kalender.", "Your estimated period is approaching. Open Sāat to view your calendar.", "Anggaran haid anda semakin dekat. Buka Sāat untuk melihat kalendar.")
            JourneyKind.PREGNANCY -> localized("Perkiraan persalinanmu sudah dekat. Buka panduan kehamilan.", "Your estimated due date is approaching. Open your pregnancy guide.", "Anggaran bersalin semakin dekat. Buka panduan kehamilan.")
            JourneyKind.POSTPARTUM -> localized("Sudah seminggu sejak tanggal nifas yang dicatat. Tinjau catatanmu di Sāat.", "It has been a week since your logged postpartum start. Review your entry in Sāat.", "Sudah seminggu sejak tarikh mula nifas yang dicatat. Semak catatan di Sāat.")
        }
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL,
                localized("Pengingat pribadi", "Personal reminders", "Peringatan peribadi"),
                NotificationManager.IMPORTANCE_DEFAULT))
        }
        val open = PendingIntent.getActivity(app, REQUEST,
            Intent(app, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse("saat://today")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val publicVersion = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.saat_status_icon).setContentTitle(title)
            .setContentText(localized("Buka Sāat untuk melihat pengingat.", "Open Sāat to view your reminder.", "Buka Sāat untuk melihat peringatan."))
            .build()
        val notification = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.saat_status_icon).setContentTitle(title).setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE).setPublicVersion(publicVersion)
            .setContentIntent(open).setAutoCancel(true).build()
        runCatching {
            manager.notify(NOTIFICATION, notification)
            prefs.edit().putString("last", reminder.key).apply()
            if (reminder.kind == JourneyKind.PERIOD) schedule(app)
        }
    }
}

class JourneyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        JourneyReminderScheduler.deliver(context)
    }
}
