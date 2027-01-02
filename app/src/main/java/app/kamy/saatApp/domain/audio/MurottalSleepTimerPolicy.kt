package app.kamy.saatApp.domain.audio

enum class SleepTimerMode {
    OFF,
    DURATION,
    END_OF_SURAH
}

enum class AmbienceLayer(val displayName: String) {
    RAIN("Hujan & Guntur"),
    FIRE("Api Unggun"),
    NIGHT("Jangkrik Malam"),
    RIVER("Aliran Sungai")
}

/**
 * Pure sleep-timer and ambience mixing rules for murottal playback.
 * Supports smooth fade-out during the final [DEFAULT_FADE_WINDOW_MS] and stop-at-end-of-surah.
 */
object MurottalSleepTimerPolicy {
    const val DEFAULT_FADE_WINDOW_MS = 30_000L

    val presetMinutes: List<Int> = listOf(10, 15, 30, 45, 60)

    fun remainingMs(
        mode: SleepTimerMode,
        targetEndMs: Long?,
        nowMs: Long
    ): Long {
        if (mode != SleepTimerMode.DURATION || targetEndMs == null) return 0L
        return (targetEndMs - nowMs).coerceAtLeast(0L)
    }

    fun fadeMultiplier(
        remainingMs: Long,
        fadeWindowMs: Long = DEFAULT_FADE_WINDOW_MS
    ): Float {
        if (fadeWindowMs <= 0L) return if (remainingMs > 0L) 1f else 0f
        if (remainingMs >= fadeWindowMs) return 1f
        if (remainingMs <= 0L) return 0f
        val linear = remainingMs.toFloat() / fadeWindowMs.toFloat()
        return (linear * linear).coerceIn(0f, 1f)
    }

    fun shouldStop(
        mode: SleepTimerMode,
        targetEndMs: Long?,
        nowMs: Long,
        surahEnded: Boolean
    ): Boolean = when (mode) {
        SleepTimerMode.OFF -> false
        SleepTimerMode.DURATION -> targetEndMs != null && nowMs >= targetEndMs
        SleepTimerMode.END_OF_SURAH -> surahEnded
    }

    fun clampLayerVolume(volume: Float): Float =
        if (volume.isNaN()) 0f else volume.coerceIn(0f, 1f)
}
