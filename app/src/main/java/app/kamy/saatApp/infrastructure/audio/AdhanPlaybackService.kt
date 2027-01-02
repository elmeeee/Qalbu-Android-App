package app.kamy.saatApp.infrastructure.audio

import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes as PlatformAudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RawRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import app.kamy.saatApp.AdhanAlarmActivity
import app.kamy.saatApp.MainActivity
import app.kamy.saatApp.R
import app.kamy.saatApp.core.locale.AppLocale
import app.kamy.saatApp.domain.adhan.AdhanDecisionEngine
import app.kamy.saatApp.infrastructure.airplane.AirplaneModeReceiver
import app.kamy.saatApp.infrastructure.notifications.AdhanAlarmLog
import app.kamy.saatApp.infrastructure.notifications.NotificationChannels
import app.kamy.saatApp.infrastructure.preferences.AdhanPreferencesStore
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import app.kamy.saatApp.infrastructure.util.BootContextChecker

private const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
private const val EXTRA_VOLUME_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
private const val EXTRA_VOLUME_STREAM_VALUE = "android.media.EXTRA_VOLUME_STREAM_VALUE"
private const val EXTRA_PREV_VOLUME_STREAM_VALUE = "android.media.EXTRA_PREV_VOLUME_STREAM_VALUE"

/**
 * Foreground alarm playback for adhan. Uses a plain [Service] (not MediaSessionService) so
 * scheduled alarms can start playback reliably from a [BroadcastReceiver] in the background.
 */

class AdhanPlaybackService : Service() {

    override fun attachBaseContext(newBase: Context) {
        val language = AppLanguageStore.from(newBase).current()
        super.attachBaseContext(AppLocale.wrap(newBase, language))
    }

    private var player: ExoPlayer? = null
    private var playbackStarted = false
    private var volumeStopEnabled = false
    private var linkedNotificationId = -1
    private var currentPrayerName: String? = null
    private var volumeReceiver: BroadcastReceiver? = null
    private var savedAlarmVolume: Int? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var focusLoss: AdhanDecisionEngine.FocusLoss = AdhanDecisionEngine.FocusLoss.NONE
    private var wakeLock: PowerManager.WakeLock? = null
    private val audioManager: AudioManager by lazy {
        getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val enableVolumeStopRunnable = Runnable { volumeStopEnabled = true }
    private val maxRingStopRunnable = Runnable {
        AdhanAlarmLog.record(this, "ring_stopped", currentPrayerName.orEmpty(), "max_duration")
        releaseAndStop()
    }
    private val callWatchRunnable = object : Runnable {
        override fun run() {
            if (shouldStopNow()) {
                val reason = if (isDeviceInCall()) "in_call" else "focus_lost"
                AdhanAlarmLog.record(this@AdhanPlaybackService, "ring_stopped", currentPrayerName.orEmpty(), reason)
                releaseAndStop()
                return
            }
            mainHandler.postDelayed(this, CALL_CHECK_INTERVAL_MS)
        }
    }
    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { change ->
        focusLoss = when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> AdhanDecisionEngine.FocusLoss.PERMANENT
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> AdhanDecisionEngine.FocusLoss.TRANSIENT
            AudioManager.AUDIOFOCUS_GAIN -> AdhanDecisionEngine.FocusLoss.NONE
            else -> focusLoss
        }
        if (AdhanDecisionEngine.shouldStop(isDeviceInCall(), focusLoss)) {
            AdhanAlarmLog.record(this, "ring_stopped", currentPrayerName.orEmpty(), "focus_lost")
            releaseAndStop()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotificationChannels.ensureAll(this)

        if (intent == null) {
            safePromoteToForegroundAndStop()
            return START_NOT_STICKY
        }

        when {
            intent.action == ACTION_STOP -> {
                linkedNotificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, linkedNotificationId)
                safePromoteToForegroundAndStop()
                return START_NOT_STICKY
            }
            intent.hasExtra(EXTRA_RAW_RES) || intent.hasExtra(EXTRA_SOUND_URI) || intent.getBooleanExtra(EXTRA_USE_SYSTEM_ALARM, false) -> {
                linkedNotificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
                val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
                val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME)
                currentPrayerName = prayerName
                val rawRes = intent.getIntExtra(EXTRA_RAW_RES, 0)
                val soundUriStr = intent.getStringExtra(EXTRA_SOUND_URI)
                val useSystemAlarm = intent.getBooleanExtra(EXTRA_USE_SYSTEM_ALARM, false)

                val fgSuccess = promoteToForeground(title, body, prayerName)
                if (!fgSuccess) {
                    AdhanAlarmLog.record(this, "boot_grace_fallback", prayerName.orEmpty(), "promote_failed")
                    android.util.Log.w("AdhanPlaybackService", "promoteToForeground failed; proceeding with fallback")
                }

                acquireWakeLock()
                if (AirplaneModeReceiver.isAirplaneModeOn(this)) {
                    AdhanAlarmLog.record(this, "ring_muted", prayerName.orEmpty(), "airplane_mode")
                } else {
                    startPlayback(rawRes, soundUriStr, useSystemAlarm, title, body, prayerName)
                }
                runCatching {
                    startActivity(
                        AdhanAlarmActivity.intent(
                            context = this,
                            title = title.ifBlank { getString(R.string.adhan_playback_title) },
                            body = body.ifBlank { getString(R.string.adhan_playback_body) },
                            prayerName = prayerName
                        )
                    )
                }
            }
            else -> {
                safePromoteToForegroundAndStop()
                return START_NOT_STICKY
            }
        }
        return START_NOT_STICKY
    }

    private fun promoteToForeground(title: String, body: String, prayerName: String?): Boolean {
        if (Build.VERSION.SDK_INT >= 35 && BootContextChecker.isRecentlyBooted()) {
            android.util.Log.w("AdhanPlaybackService", "Skipping promoteToForeground on Android 15+ during boot period")
            return false
        }
        return runCatching {
            val notification = buildForegroundNotification(title, body, prayerName)
            val fgId = if (linkedNotificationId >= 0) linkedNotificationId else NOTIFICATION_ID
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    fgId,
                    notification,
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(fgId, notification)
            }
            true
        }.getOrElse { e ->
            android.util.Log.w("AdhanPlaybackService", "promoteToForeground failed: ${e.message}")
            false
        }
    }

    private fun safePromoteToForegroundAndStop() {
        promoteToForeground("", "", null)
        releaseAndStop()
    }

    override fun onDestroy() {
        runCatching { sendBroadcast(Intent(ACTION_ADHAN_STOPPED).setPackage(packageName)) }
        releasePlayer()
        releaseWakeLock()
        cancelLinkedNotifications()
        super.onDestroy()
    }

    private fun startPlayback(
        @RawRes rawRes: Int,
        soundUriStr: String?,
        useSystemAlarm: Boolean,
        title: String,
        body: String,
        prayerName: String? = null
    ) {
        val isTahajudAlarm = prayerName?.equals("tahajud", ignoreCase = true) == true ||
            rawRes == R.raw.tahajud_alarm
        val adhanPrefs = AdhanPreferencesStore.from(this)
        val ringerMode = currentRingerMode()
        val output = AdhanDecisionEngine.outputFor(
            quietOnSilent = adhanPrefs.isQuietOnSilentRinger(),
            ringerMode = ringerMode
        )

        when (output) {
            AdhanDecisionEngine.RingOutput.NONE -> {
                AdhanAlarmLog.record(this, "ring_muted", prayerName.orEmpty(), "ringer_silent")
                return
            }
            AdhanDecisionEngine.RingOutput.VIBRATE -> {
                AdhanAlarmLog.record(this, "ring_vibrate", prayerName.orEmpty(), "ringer_vibrate")
                vibrateAlarm()
                mainHandler.postDelayed(maxRingStopRunnable, VIBRATE_AUTO_STOP_MS)
                return
            }
            AdhanDecisionEngine.RingOutput.PLAY -> Unit
        }

        if (isDeviceInCall()) {
            AdhanAlarmLog.record(this, "ring_stopped", prayerName.orEmpty(), "in_call_before_start")
            return
        }

        val fallbackRawUri = Uri.parse("android.resource://$packageName/raw/tahajud_alarm")
        val primaryUri: Uri? = when {
            rawRes != 0 -> {
                val resName = runCatching { resources.getResourceEntryName(rawRes) }.getOrNull()
                if (resName != null) Uri.parse("android.resource://$packageName/raw/$resName")
                else Uri.parse("android.resource://$packageName/$rawRes")
            }
            !soundUriStr.isNullOrBlank() -> Uri.parse(soundUriStr)
            useSystemAlarm -> fallbackRawUri
            else -> fallbackRawUri
        }
        val mediaUri = primaryUri ?: fallbackRawUri
        releasePlayer()
        focusLoss = AdhanDecisionEngine.FocusLoss.NONE
        requestAlarmAudioFocus()

        val exo = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_ALARM)
                    .setContentType(C.AUDIO_CONTENT_TYPE_SONIFICATION)
                    .build(),
                // Managed explicitly via AudioFocusRequest + in-call polling below.
                /* handleAudioFocus= */ false
            )
            .setHandleAudioBecomingNoisy(false)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        if (isTahajudAlarm) {
            exo.repeatMode = Player.REPEAT_MODE_ONE
        }

        var triedFallback = false
        exo.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_ENDED -> releaseAndStop()
                    Player.STATE_IDLE -> if (playbackStarted) releaseAndStop()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    playbackStarted = true
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                if (!triedFallback) {
                    triedFallback = true
                    runCatching {
                        exo.setMediaItem(MediaItem.fromUri(fallbackRawUri))
                        exo.prepare()
                        exo.play()
                    }.onFailure {
                        releaseAndStop()
                    }
                } else {
                    releaseAndStop()
                }
            }
        })

        exo.setMediaItem(MediaItem.fromUri(mediaUri))
        exo.volume = 1f
        applyAlarmVolumeIfCustom(adhanPrefs.customVolumeFraction())
        exo.prepare()
        exo.play()

        player = exo
        AdhanAlarmLog.record(this, "ring_started", prayerName.orEmpty(), if (isTahajudAlarm) "tahajud" else "adhan")
        mainHandler.removeCallbacks(callWatchRunnable)
        mainHandler.postDelayed(callWatchRunnable, CALL_CHECK_INTERVAL_MS)
        mainHandler.removeCallbacks(maxRingStopRunnable)
        mainHandler.postDelayed(maxRingStopRunnable, AdhanDecisionEngine.maxRingDurationMs(isTahajudAlarm))
        // Volume keys adjust STREAM_ALARM loudness instead of stopping playback.
    }

    private fun currentRingerMode(): AdhanDecisionEngine.RingerMode = when (audioManager.ringerMode) {
        AudioManager.RINGER_MODE_SILENT -> AdhanDecisionEngine.RingerMode.SILENT
        AudioManager.RINGER_MODE_VIBRATE -> AdhanDecisionEngine.RingerMode.VIBRATE
        else -> AdhanDecisionEngine.RingerMode.NORMAL
    }

    private fun isDeviceInCall(): Boolean = when (audioManager.mode) {
        AudioManager.MODE_IN_CALL,
        AudioManager.MODE_IN_COMMUNICATION,
        AudioManager.MODE_RINGTONE -> true
        else -> false
    }

    private fun shouldStopNow(): Boolean =
        AdhanDecisionEngine.shouldStop(isDeviceInCall(), focusLoss)

    private fun requestAlarmAudioFocus() {
        runCatching {
            val attrs = PlatformAudioAttributes.Builder()
                .setUsage(PlatformAudioAttributes.USAGE_ALARM)
                .setContentType(PlatformAudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .setOnAudioFocusChangeListener(audioFocusListener, mainHandler)
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req)
        }
    }

    private fun abandonAlarmAudioFocus() {
        val req = audioFocusRequest ?: return
        audioFocusRequest = null
        runCatching { audioManager.abandonAudioFocusRequest(req) }
    }

    private fun vibrateAlarm() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return@runCatching
            if (!vibrator.hasVibrator()) return@runCatching
            val effect = VibrationEffect.createWaveform(VIBRATE_PATTERN, -1)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
            } else {
                vibrator.vibrate(effect)
            }
        }
    }

    private fun acquireWakeLock() {
        releaseWakeLock()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Saat:AdhanPlayback").apply {
            setReferenceCounted(false)
            acquire(10 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { lock ->
            runCatching { if (lock.isHeld) lock.release() }
        }
        wakeLock = null
    }

    private fun applyAlarmVolumeIfCustom(customVolumeFraction: Float?) {
        if (customVolumeFraction == null) return
        if (audioManager.isVolumeFixed) return
        runCatching {
            val minVolume = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                audioManager.getStreamMinVolume(AudioManager.STREAM_ALARM)
            } else {
                1
            }
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val targetVolume = AdhanDecisionEngine.alarmStreamIndex(
                customVolumeFraction = customVolumeFraction,
                minVolume = minVolume,
                maxVolume = maxVolume
            ) ?: return@runCatching
            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
            if (currentVolume == targetVolume) return@runCatching
            savedAlarmVolume = currentVolume
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, targetVolume, /* flags= */ 0)
        }.onFailure { e ->
            AdhanAlarmLog.record(this, "volume_denied", currentPrayerName.orEmpty(), e.javaClass.simpleName)
        }
    }

    private fun restoreAlarmVolume() {
        val previousVolume = savedAlarmVolume ?: return
        savedAlarmVolume = null
        runCatching {
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            if (maxVolume <= 0) return@runCatching
            audioManager.setStreamVolume(
                AudioManager.STREAM_ALARM,
                previousVolume.coerceIn(0, maxVolume),
                /* flags= */ 0
            )
        }.onFailure { e ->
            AdhanAlarmLog.record(this, "volume_denied", currentPrayerName.orEmpty(), "restore:${e.javaClass.simpleName}")
        }
    }

    private fun scheduleVolumeStopListener() {
        unregisterVolumeStopListener()
        volumeStopEnabled = false
        mainHandler.removeCallbacks(enableVolumeStopRunnable)
        registerVolumeStopListener()
        mainHandler.postDelayed(enableVolumeStopRunnable, VOLUME_STOP_GRACE_MS)
    }

    private fun registerVolumeStopListener() {
        val filter = IntentFilter(VOLUME_CHANGED_ACTION)
        volumeReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (!playbackStarted || !volumeStopEnabled) return
                val streamType = intent.getIntExtra(EXTRA_VOLUME_STREAM_TYPE, -1)
                if (streamType != AudioManager.STREAM_ALARM && streamType != AudioManager.STREAM_MUSIC) {
                    return
                }
                val newVolume = intent.getIntExtra(EXTRA_VOLUME_STREAM_VALUE, -1)
                val oldVolume = intent.getIntExtra(EXTRA_PREV_VOLUME_STREAM_VALUE, -1)
                if (newVolume >= 0 && oldVolume >= 0 && newVolume < oldVolume) {
                    releaseAndStop()
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(volumeReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(volumeReceiver, filter)
        }
    }

    private fun unregisterVolumeStopListener() {
        mainHandler.removeCallbacks(enableVolumeStopRunnable)
        volumeStopEnabled = false
        volumeReceiver?.let { receiver ->
            runCatching { unregisterReceiver(receiver) }
        }
        volumeReceiver = null
    }

    private fun releaseAndStop() {
        runCatching { sendBroadcast(Intent(ACTION_ADHAN_STOPPED).setPackage(packageName)) }
        cancelLinkedNotifications()
        releasePlayer()
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun cancelLinkedNotifications() {
        if (linkedNotificationId >= 0) {
            runCatching { NotificationManagerCompat.from(this).cancel(linkedNotificationId) }
        }
        runCatching { NotificationManagerCompat.from(this).cancel(NOTIFICATION_ID) }
        linkedNotificationId = -1
    }

    private fun buildForegroundNotification(title: String, body: String, prayerName: String? = null) =
        NotificationCompat.Builder(this, NotificationChannels.ADHAN_PLAYBACK)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title.ifBlank { getString(R.string.adhan_playback_title) })
            .setContentText(body.ifBlank { getString(R.string.adhan_playback_body) })
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .apply {
                // Use AdhanAlarmActivity — a lightweight dedicated alarm screen.
                // Request code must differ from the contentIntent above (which uses 0)
                // to prevent Android from deduplicating the PendingIntents and stripping extras.
                val fullScreenPendingIntent = PendingIntent.getActivity(
                    this@AdhanPlaybackService,
                    NOTIFICATION_ID + 1_000, // unique request code — NEVER 0
                    AdhanAlarmActivity.intent(
                        context = this@AdhanPlaybackService,
                        title = title.ifBlank { getString(R.string.adhan_playback_title) },
                        body = body.ifBlank { getString(R.string.adhan_playback_body) },
                        prayerName = prayerName
                    ),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setFullScreenIntent(fullScreenPendingIntent, true)

                val stopPending = PendingIntent.getBroadcast(
                    this@AdhanPlaybackService,
                    NOTIFICATION_ID,
                    AdhanStopReceiver.intent(
                        this@AdhanPlaybackService,
                        linkedNotificationId.takeIf { it >= 0 }
                    ),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setDeleteIntent(stopPending)
                addAction(
                    android.R.drawable.ic_media_pause,
                    getString(R.string.adhan_stop),
                    stopPending
                )
            }
            .build()

    private fun releasePlayer() {
        mainHandler.removeCallbacks(callWatchRunnable)
        mainHandler.removeCallbacks(maxRingStopRunnable)
        unregisterVolumeStopListener()
        abandonAlarmAudioFocus()
        restoreAlarmVolume()
        focusLoss = AdhanDecisionEngine.FocusLoss.NONE
        playbackStarted = false
        player?.release()
        player = null
    }

    companion object {
        private const val NOTIFICATION_ID = 12_001
        private const val VOLUME_STOP_GRACE_MS = 1_500L
        private const val CALL_CHECK_INTERVAL_MS = 500L
        private const val VIBRATE_AUTO_STOP_MS = 4_000L
        private val VIBRATE_PATTERN = longArrayOf(0, 600, 400, 600, 400, 600)
        private const val BOOT_GRACE_PERIOD_MS = 60_000L
        private const val EXTRA_RAW_RES = "raw_res"
        private const val EXTRA_SOUND_URI = "sound_uri"
        private const val EXTRA_USE_SYSTEM_ALARM = "use_system_alarm"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_BODY = "body"
        private const val EXTRA_PRAYER_NAME = "prayer_name"
        private const val EXTRA_NOTIFICATION_ID = AdhanStopReceiver.EXTRA_NOTIFICATION_ID
        const val ACTION_STOP = AdhanStopReceiver.ACTION_STOP
        const val ACTION_ADHAN_STOPPED = "app.kamy.saatApp.action.ADHAN_STOPPED"

        @JvmStatic
        fun start(
            context: Context,
            @RawRes rawRes: Int = 0,
            soundUri: Uri? = null,
            useSystemAlarm: Boolean = false,
            title: String,
            body: String,
            notificationId: Int = -1,
            prayerName: String? = null
        ): Boolean {
            if (Build.VERSION.SDK_INT >= 35 && BootContextChecker.isRecentlyBooted()) {
                android.util.Log.w("AdhanPlaybackService", "Device recently booted on Android 15+; avoiding foreground service start.")
                return false
            }
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                putExtra(EXTRA_RAW_RES, rawRes)
                if (soundUri != null) {
                    putExtra(EXTRA_SOUND_URI, soundUri.toString())
                }
                putExtra(EXTRA_USE_SYSTEM_ALARM, useSystemAlarm)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                if (!prayerName.isNullOrBlank()) {
                    putExtra(EXTRA_PRAYER_NAME, prayerName)
                }
                if (notificationId >= 0) {
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                }
            }
            val appContext = context.applicationContext
            return runCatching {
                androidx.core.content.ContextCompat.startForegroundService(appContext, intent)
                true
            }.getOrElse { e ->
                android.util.Log.w("AdhanPlaybackService", "startForegroundService failed: ${e.message}")
                false
            }
        }

        fun stop(context: Context, notificationId: Int = -1) {
            val appContext = context.applicationContext
            if (notificationId >= 0) {
                runCatching { NotificationManagerCompat.from(appContext).cancel(notificationId) }
            }
            runCatching { NotificationManagerCompat.from(appContext).cancel(NOTIFICATION_ID) }
            val intent = Intent(appContext, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP
                if (notificationId >= 0) {
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                }
            }
            runCatching { appContext.stopService(intent) }
        }
    }
}
