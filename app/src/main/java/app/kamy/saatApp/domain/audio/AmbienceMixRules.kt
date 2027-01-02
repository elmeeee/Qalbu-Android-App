package app.kamy.saatApp.domain.audio

/**
 * Pure state, presets, and mixing rules for the Murottal Lo-fi ambience mixer.
 * Zero Android dependencies so mixing math and presets are unit-testable.
 */
enum class LofiAmbienceLayer(val id: String, val displayName: String, val description: String) {
    RAIN("rain", "Hujan & Guntur", "Rintik hujan lembut & guntur jauh"),
    RIVER("river", "Aliran Sungai", "Desir air sungai tenang"),
    FIRE("fire", "Api Unggun", "Gemericik kayu hangat"),
    NIGHT("night", "Jangkrik Malam", "Suara malam pedesaan"),
    LOFI_PAD("lofi_pad", "Pad Lo-fi Hangat", "Harmoni tenang tanpa vokal & perkusi")
}

data class LofiMoodPreset(
    val id: String,
    val title: String,
    val volumes: Map<LofiAmbienceLayer, Float>
)

data class LofiAmbienceState(
    val volumes: Map<LofiAmbienceLayer, Float> = emptyMap(),
    val activePresetId: String? = null
) {
    val activeLayerCount: Int
        get() = volumes.values.count { it > 0.01f }

    val hasActiveLayers: Boolean
        get() = activeLayerCount > 0

    fun volumeOf(layer: LofiAmbienceLayer): Float =
        MurottalSleepTimerPolicy.clampLayerVolume(volumes[layer] ?: 0f)
}

object AmbienceMixRules {

    val presets: List<LofiMoodPreset> = listOf(
        LofiMoodPreset(
            id = "hujan_malam",
            title = "Hujan Malam",
            volumes = mapOf(
                LofiAmbienceLayer.RAIN to 0.55f,
                LofiAmbienceLayer.NIGHT to 0.22f
            )
        ),
        LofiMoodPreset(
            id = "tepi_sungai",
            title = "Tepi Sungai",
            volumes = mapOf(
                LofiAmbienceLayer.RIVER to 0.60f,
                LofiAmbienceLayer.LOFI_PAD to 0.20f
            )
        ),
        LofiMoodPreset(
            id = "unggun_tenang",
            title = "Unggun Tenang",
            volumes = mapOf(
                LofiAmbienceLayer.FIRE to 0.55f,
                LofiAmbienceLayer.NIGHT to 0.25f
            )
        ),
        LofiMoodPreset(
            id = "fokus_penuh",
            title = "Fokus Penuh",
            volumes = mapOf(
                LofiAmbienceLayer.RAIN to 0.30f,
                LofiAmbienceLayer.LOFI_PAD to 0.30f
            )
        )
    )

    fun withLayerVolume(
        state: LofiAmbienceState,
        layer: LofiAmbienceLayer,
        rawVolume: Float
    ): LofiAmbienceState {
        val clamped = MurottalSleepTimerPolicy.clampLayerVolume(rawVolume)
        val next = state.volumes.toMutableMap()
        if (clamped <= 0.01f) {
            next.remove(layer)
        } else {
            next[layer] = clamped
        }
        return state.copy(volumes = next, activePresetId = null)
    }

    fun applyPreset(preset: LofiMoodPreset): LofiAmbienceState {
        val cleaned = preset.volumes
            .mapValues { MurottalSleepTimerPolicy.clampLayerVolume(it.value) }
            .filterValues { it > 0.01f }
        return LofiAmbienceState(volumes = cleaned, activePresetId = preset.id)
    }

    fun clearAll(): LofiAmbienceState = LofiAmbienceState()

    fun shouldRunAudio(
        state: LofiAmbienceState,
        isMurottalPlaying: Boolean,
        masterFade: Float
    ): Boolean = isMurottalPlaying && state.hasActiveLayers && masterFade > 0.005f

    /**
     * Soft limiter (`tanh`-like rational curve) so summing 5 simultaneous layers never clips.
     */
    fun softClip(sample: Double): Double {
        val x = sample
        return x / (1.0 + kotlin.math.abs(x) * 0.45)
    }
}
