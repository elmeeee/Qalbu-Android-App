package app.kamy.saatApp.infrastructure.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import app.kamy.saatApp.domain.adhan.AdhanDecisionEngine
import app.kamy.saatApp.domain.adhan.AdhanVoiceCatalog
import app.kamy.saatApp.infrastructure.audio.AdhanPlaybackLauncher
import app.kamy.saatApp.infrastructure.preferences.AdhanPreferencesStore
import app.kamy.saatApp.infrastructure.preferences.PrayerNotificationPreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        val nowMs = System.currentTimeMillis()

        val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: NotificationChannels.PRAYER
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        val playAdhan = intent.getBooleanExtra(EXTRA_PLAY_ADHAN, false)
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME)
        val kind = intent.getStringExtra(EXTRA_KIND)
        val fireAt = intent.getLongExtra(EXTRA_FIRE_AT, nowMs)
        val delayMs = nowMs - fireAt

        val title = AppNotificationCopy.resolveTitle(appContext, kind, prayerName, fireAt)
            .ifBlank { intent.getStringExtra(EXTRA_TITLE).orEmpty() }
        val body = AppNotificationCopy.resolveBody(appContext, kind, prayerName)
            .ifBlank { intent.getStringExtra(EXTRA_BODY).orEmpty() }

        val adhanPrefs = AdhanPreferencesStore.from(appContext)
        val globalAdhanSoundEnabled = PrayerNotificationPreferencesStore.from(appContext).isAdhanSoundEnabled()
        val isTahajud = kind?.contains("LAST_THIRD") == true ||
            kind?.contains("tahajud") == true ||
            prayerName?.equals("tahajud", ignoreCase = true) == true
        val shouldPlayAdhan = (playAdhan && globalAdhanSoundEnabled) || (playAdhan && isTahajud)

        val notificationsEnabled = NotificationManagerCompat.from(appContext).areNotificationsEnabled()
        val ringChannelBlocked = AdhanReliabilityChecker.isRingChannelBlocked(appContext)
        val isFridayDhuhr = prayerName?.equals("Dhuhr", ignoreCase = true) == true &&
            Calendar.getInstance().apply { timeInMillis = fireAt }.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

        val decision = AdhanDecisionEngine.decideDelivery(
            scheduledAtMs = fireAt,
            nowMs = nowMs,
            notificationsEnabled = notificationsEnabled,
            playAdhanRequested = shouldPlayAdhan,
            ringChannelBlocked = ringChannelBlocked,
            isFridayDhuhr = isFridayDhuhr,
            quietOnFridayJumuah = adhanPrefs.isQuietOnFridayJumuah()
        )

        AdhanAlarmLog.record(
            context = appContext,
            stage = "fired",
            prayer = prayerName.orEmpty(),
            detail = decision.name.lowercase(Locale.ROOT),
            delayMs = delayMs,
            nowMs = nowMs
        )

        when (decision) {
            AdhanDecisionEngine.DeliveryDecision.STALE -> {
                AdhanAlarmLog.markHeldBack(appContext, nowMs)
                AdhanAlarmLog.record(
                    context = appContext,
                    stage = "stale_held_back",
                    prayer = prayerName.orEmpty(),
                    detail = kind.orEmpty(),
                    delayMs = delayMs,
                    nowMs = nowMs
                )
                if (AdhanAlarmLog.takeLateNotice(appContext, shouldPlayAdhan, nowMs) && title.isNotEmpty()) {
                    PrayerNotificationScheduler.showNotification(
                        context = appContext,
                        notificationId = notificationId,
                        channelId = NotificationChannels.PRAYER,
                        title = title,
                        body = body,
                        silent = true,
                        showStopAdhan = false,
                        kind = kind
                    )
                }
            }

            AdhanDecisionEngine.DeliveryDecision.MUTED -> {
                // Notifications disabled globally by the user; reschedule still runs below.
            }

            AdhanDecisionEngine.DeliveryDecision.NOTIFY -> {
                if (title.isNotEmpty()) {
                    val alertChannel = when {
                        kind?.startsWith("prayer_") == true || kind == "imsak" -> NotificationChannels.PRAYER_ALERT
                        else -> channelId
                    }
                    PrayerNotificationScheduler.showNotification(
                        context = appContext,
                        notificationId = notificationId,
                        channelId = alertChannel,
                        title = title,
                        body = body,
                        silent = false,
                        showStopAdhan = false,
                        adhanSoundRes = null,
                        kind = kind,
                        useFullScreenIntent = isTahajud
                    )
                }
            }

            AdhanDecisionEngine.DeliveryDecision.RING -> {
                val adhanRawRes = if (isTahajud) {
                    app.kamy.saatApp.R.raw.tahajud_alarm
                } else if (!prayerName.isNullOrBlank()) {
                    AdhanVoiceCatalog.rawResForPrayer(
                        prayerName,
                        adhanPrefs.currentVoice(),
                        adhanPrefs.currentFajrVoice()
                    )
                } else {
                    null
                }

                val isPlaybackStarted = if (adhanRawRes != null) {
                    AdhanPlaybackLauncher.startAdhanPlayback(
                        context = appContext,
                        rawRes = adhanRawRes,
                        title = title,
                        body = body,
                        notificationId = notificationId,
                        prayerName = if (isTahajud) "tahajud" else prayerName
                    )
                } else {
                    false
                }

                if (!isPlaybackStarted) {
                    AdhanAlarmLog.record(
                        context = appContext,
                        stage = "fgs_denied",
                        prayer = prayerName.orEmpty(),
                        detail = if (adhanRawRes == null) "no_raw_res" else "launcher_returned_false",
                        delayMs = delayMs,
                        nowMs = nowMs
                    )
                    if (title.isNotEmpty()) {
                        PrayerNotificationScheduler.showNotification(
                            context = appContext,
                            notificationId = notificationId,
                            channelId = NotificationChannels.PRAYER_ALERT,
                            title = title,
                            body = body,
                            silent = false,
                            showStopAdhan = shouldPlayAdhan,
                            adhanSoundRes = if (shouldPlayAdhan) adhanRawRes else null,
                            kind = kind,
                            useFullScreenIntent = isTahajud
                        )
                    }
                }
            }
        }

        // Roll alarms forward in background while holding goAsync() so OS does not kill the process early.
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                PrayerNotificationCoordinator.rescheduleFromCache(appContext)
                LivePrayerCountdownManager.update(appContext)
            } catch (_: Throwable) {
                // Reschedule failure is non-critical; next app launch or reschedule receiver repairs alarms.
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_CHANNEL_ID = "channel_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_BODY = "body"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val EXTRA_KIND = "kind"
        const val EXTRA_PLAY_ADHAN = "play_adhan"
        const val EXTRA_PRAYER_NAME = "prayer_name"
        const val EXTRA_FIRE_AT = "fire_at"
    }
}
