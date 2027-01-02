package app.kamy.saatApp.domain.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MurottalSleepTimerPolicyTest {

    @Test
    fun fadeMultiplier_isFullOutsideWindow_andFadesSmoothlyToZero() {
        assertEquals(1f, MurottalSleepTimerPolicy.fadeMultiplier(60_000L), 0.0001f)
        assertEquals(1f, MurottalSleepTimerPolicy.fadeMultiplier(30_000L), 0.0001f)
        assertEquals(0.25f, MurottalSleepTimerPolicy.fadeMultiplier(15_000L), 0.0001f)
        assertEquals(0f, MurottalSleepTimerPolicy.fadeMultiplier(0L), 0.0001f)
    }

    @Test
    fun shouldStop_handlesOffDurationAndEndOfSurahModes() {
        assertFalse(MurottalSleepTimerPolicy.shouldStop(SleepTimerMode.OFF, 1_000L, 2_000L, surahEnded = true))
        assertFalse(MurottalSleepTimerPolicy.shouldStop(SleepTimerMode.DURATION, 2_000L, 1_999L, surahEnded = false))
        assertTrue(MurottalSleepTimerPolicy.shouldStop(SleepTimerMode.DURATION, 2_000L, 2_000L, surahEnded = false))
        assertFalse(MurottalSleepTimerPolicy.shouldStop(SleepTimerMode.END_OF_SURAH, null, 1_000L, surahEnded = false))
        assertTrue(MurottalSleepTimerPolicy.shouldStop(SleepTimerMode.END_OF_SURAH, null, 1_000L, surahEnded = true))
    }

    @Test
    fun clampLayerVolume_handlesNaNAndOutOfBounds() {
        assertEquals(0f, MurottalSleepTimerPolicy.clampLayerVolume(Float.NaN), 0.0001f)
        assertEquals(0f, MurottalSleepTimerPolicy.clampLayerVolume(-0.2f), 0.0001f)
        assertEquals(1f, MurottalSleepTimerPolicy.clampLayerVolume(1.5f), 0.0001f)
        assertEquals(0.4f, MurottalSleepTimerPolicy.clampLayerVolume(0.4f), 0.0001f)
    }
}
