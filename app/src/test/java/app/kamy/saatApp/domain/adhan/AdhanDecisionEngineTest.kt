package app.kamy.saatApp.domain.adhan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdhanDecisionEngineTest {

    @Test
    fun decideDelivery_returnsStale_whenAlarmDelayedBeyondThreshold() {
        val scheduledAt = 1_000_000L
        val now = scheduledAt + AdhanDecisionEngine.STALE_AFTER_MS + 1L

        val decision = AdhanDecisionEngine.decideDelivery(
            scheduledAtMs = scheduledAt,
            nowMs = now,
            notificationsEnabled = true,
            playAdhanRequested = true,
            ringChannelBlocked = false
        )

        assertEquals(AdhanDecisionEngine.DeliveryDecision.STALE, decision)
    }

    @Test
    fun decideDelivery_returnsMuted_whenNotificationsDisabled() {
        val now = 1_000_000L
        val decision = AdhanDecisionEngine.decideDelivery(
            scheduledAtMs = now,
            nowMs = now,
            notificationsEnabled = false,
            playAdhanRequested = true,
            ringChannelBlocked = false
        )

        assertEquals(AdhanDecisionEngine.DeliveryDecision.MUTED, decision)
    }

    @Test
    fun decideDelivery_returnsNotify_whenRingChannelBlocked() {
        val now = 1_000_000L
        val decision = AdhanDecisionEngine.decideDelivery(
            scheduledAtMs = now,
            nowMs = now,
            notificationsEnabled = true,
            playAdhanRequested = true,
            ringChannelBlocked = true
        )

        assertEquals(AdhanDecisionEngine.DeliveryDecision.NOTIFY, decision)
    }

    @Test
    fun decideDelivery_returnsNotify_whenQuietOnFridayJumuahEnabled() {
        val now = 1_000_000L
        val decision = AdhanDecisionEngine.decideDelivery(
            scheduledAtMs = now,
            nowMs = now,
            notificationsEnabled = true,
            playAdhanRequested = true,
            ringChannelBlocked = false,
            isFridayDhuhr = true,
            quietOnFridayJumuah = true
        )

        assertEquals(AdhanDecisionEngine.DeliveryDecision.NOTIFY, decision)
    }

    @Test
    fun decideDelivery_returnsRing_whenAllConditionsAllow() {
        val now = 1_000_000L
        val decision = AdhanDecisionEngine.decideDelivery(
            scheduledAtMs = now,
            nowMs = now + 5_000L,
            notificationsEnabled = true,
            playAdhanRequested = true,
            ringChannelBlocked = false,
            isFridayDhuhr = true,
            quietOnFridayJumuah = false
        )

        assertEquals(AdhanDecisionEngine.DeliveryDecision.RING, decision)
    }

    @Test
    fun outputFor_respectsSilentAndVibrate_whenQuietOnSilentEnabled() {
        assertEquals(
            AdhanDecisionEngine.RingOutput.PLAY,
            AdhanDecisionEngine.outputFor(quietOnSilent = true, ringerMode = AdhanDecisionEngine.RingerMode.NORMAL)
        )
        assertEquals(
            AdhanDecisionEngine.RingOutput.VIBRATE,
            AdhanDecisionEngine.outputFor(quietOnSilent = true, ringerMode = AdhanDecisionEngine.RingerMode.VIBRATE)
        )
        assertEquals(
            AdhanDecisionEngine.RingOutput.NONE,
            AdhanDecisionEngine.outputFor(quietOnSilent = true, ringerMode = AdhanDecisionEngine.RingerMode.SILENT)
        )
    }

    @Test
    fun outputFor_playsAudio_whenQuietOnSilentDisabled() {
        assertEquals(
            AdhanDecisionEngine.RingOutput.PLAY,
            AdhanDecisionEngine.outputFor(quietOnSilent = false, ringerMode = AdhanDecisionEngine.RingerMode.SILENT)
        )
        assertEquals(
            AdhanDecisionEngine.RingOutput.PLAY,
            AdhanDecisionEngine.outputFor(quietOnSilent = false, ringerMode = AdhanDecisionEngine.RingerMode.VIBRATE)
        )
    }

    @Test
    fun shouldStop_stopsForInCallOrPermanentFocusLossOnly() {
        assertTrue(AdhanDecisionEngine.shouldStop(inCall = true, focusLoss = AdhanDecisionEngine.FocusLoss.NONE))
        assertTrue(AdhanDecisionEngine.shouldStop(inCall = false, focusLoss = AdhanDecisionEngine.FocusLoss.PERMANENT))
        assertFalse(AdhanDecisionEngine.shouldStop(inCall = false, focusLoss = AdhanDecisionEngine.FocusLoss.TRANSIENT))
        assertFalse(AdhanDecisionEngine.shouldStop(inCall = false, focusLoss = AdhanDecisionEngine.FocusLoss.NONE))
    }

    @Test
    fun alarmStreamIndex_returnsNullForFollowDevice_andClampsCustomValues() {
        assertNull(AdhanDecisionEngine.alarmStreamIndex(null, minVolume = 1, maxVolume = 15))
        assertEquals(2, AdhanDecisionEngine.alarmStreamIndex(0.01f, minVolume = 1, maxVolume = 15))
        assertEquals(15, AdhanDecisionEngine.alarmStreamIndex(1.5f, minVolume = 1, maxVolume = 15))
        assertEquals(11, AdhanDecisionEngine.alarmStreamIndex(0.70f, minVolume = 1, maxVolume = 15))
    }

    @Test
    fun isLateNoticeDue_enforcesGapAndAdhanFlag() {
        val last = 10_000L
        assertFalse(AdhanDecisionEngine.isLateNoticeDue(false, last, last + AdhanDecisionEngine.LATE_NOTICE_GAP_MS))
        assertFalse(AdhanDecisionEngine.isLateNoticeDue(true, last, last + AdhanDecisionEngine.LATE_NOTICE_GAP_MS - 1L))
        assertTrue(AdhanDecisionEngine.isLateNoticeDue(true, last, last + AdhanDecisionEngine.LATE_NOTICE_GAP_MS))
    }

    @Test
    fun pruneDelivered_dropsEntriesOlderThanKeepWindow() {
        val now = 10_000_000L
        val entries = mapOf(
            "fresh" to now - 1_000L,
            "old" to now - AdhanDecisionEngine.DELIVERED_KEEP_MS - 1L
        )
        val kept = AdhanDecisionEngine.pruneDelivered(entries, now)
        assertEquals(setOf("fresh"), kept.keys)
    }

    @Test
    fun deliveredKey_combinesNotificationIdAndTimestamp() {
        assertEquals("8001@123456", AdhanDecisionEngine.deliveredKey(8001, 123456L))
    }
}
