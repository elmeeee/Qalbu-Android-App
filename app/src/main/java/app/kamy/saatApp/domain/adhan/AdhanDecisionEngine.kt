package app.kamy.saatApp.domain.adhan

import kotlin.math.roundToInt

/**
 * Pure decision engine for adhan alarm delivery, audio output, and interruption rules.
 * Kept free of Android framework dependencies so every branch is unit-testable.
 */
object AdhanDecisionEngine {
    const val STALE_AFTER_MS = 10 * 60 * 1_000L
    const val MAX_RING_MS = 12 * 60 * 1_000L
    const val TAHAJUD_MAX_RING_MS = 3 * 60 * 1_000L
    const val LATE_NOTICE_GAP_MS = 20 * 60 * 60 * 1_000L
    const val HELD_BACK_WINDOW_MS = 7 * 24 * 60 * 60 * 1_000L
    const val DELIVERED_KEEP_MS = 3 * 24 * 60 * 60 * 1_000L
    const val MIN_CUSTOM_VOLUME = 0.10f
    const val DEFAULT_CUSTOM_VOLUME = 0.70f

    enum class DeliveryDecision {
        STALE,
        MUTED,
        NOTIFY,
        RING
    }

    enum class RingerMode {
        NORMAL,
        VIBRATE,
        SILENT
    }

    enum class RingOutput {
        PLAY,
        VIBRATE,
        NONE
    }

    enum class FocusLoss {
        NONE,
        TRANSIENT,
        PERMANENT
    }

    fun isStale(scheduledAtMs: Long, nowMs: Long): Boolean =
        nowMs - scheduledAtMs > STALE_AFTER_MS

    fun decideDelivery(
        scheduledAtMs: Long,
        nowMs: Long,
        notificationsEnabled: Boolean,
        playAdhanRequested: Boolean,
        ringChannelBlocked: Boolean,
        isFridayDhuhr: Boolean = false,
        quietOnFridayJumuah: Boolean = false
    ): DeliveryDecision {
        if (isStale(scheduledAtMs, nowMs)) return DeliveryDecision.STALE
        if (!notificationsEnabled) return DeliveryDecision.MUTED
        if (!playAdhanRequested) return DeliveryDecision.NOTIFY
        if (ringChannelBlocked) return DeliveryDecision.NOTIFY
        if (isFridayDhuhr && quietOnFridayJumuah) return DeliveryDecision.NOTIFY
        return DeliveryDecision.RING
    }

    fun outputFor(quietOnSilent: Boolean, ringerMode: RingerMode): RingOutput {
        if (!quietOnSilent) return RingOutput.PLAY
        return when (ringerMode) {
            RingerMode.NORMAL -> RingOutput.PLAY
            RingerMode.VIBRATE -> RingOutput.VIBRATE
            RingerMode.SILENT -> RingOutput.NONE
        }
    }

    fun shouldStop(inCall: Boolean, focusLoss: FocusLoss): Boolean =
        inCall || focusLoss == FocusLoss.PERMANENT

    fun clampCustomVolume(volumeFraction: Float?): Float? {
        if (volumeFraction == null || volumeFraction.isNaN()) return null
        return volumeFraction.coerceIn(MIN_CUSTOM_VOLUME, 1.0f)
    }

    fun alarmStreamIndex(
        customVolumeFraction: Float?,
        minVolume: Int,
        maxVolume: Int
    ): Int? {
        val clamped = clampCustomVolume(customVolumeFraction) ?: return null
        if (maxVolume <= 0) return null
        val safeMin = minVolume.coerceIn(1, maxVolume)
        return (clamped * maxVolume).roundToInt().coerceIn(safeMin, maxVolume)
    }

    fun isLateNoticeDue(
        playAdhanRequested: Boolean,
        lastNoticeAtMs: Long,
        nowMs: Long
    ): Boolean = playAdhanRequested && (nowMs - lastNoticeAtMs >= LATE_NOTICE_GAP_MS)

    fun isRecentlyHeldBack(lastHeldBackAtMs: Long, nowMs: Long): Boolean =
        lastHeldBackAtMs > 0L && (nowMs - lastHeldBackAtMs <= HELD_BACK_WINDOW_MS)

    fun maxRingDurationMs(isTahajud: Boolean): Long =
        if (isTahajud) TAHAJUD_MAX_RING_MS else MAX_RING_MS

    fun deliveredKey(notificationId: Int, scheduledAtMs: Long): String =
        "$notificationId@$scheduledAtMs"

    fun pruneDelivered(entries: Map<String, Long>, nowMs: Long): Map<String, Long> =
        entries.filterValues { nowMs - it <= DELIVERED_KEEP_MS }
}
