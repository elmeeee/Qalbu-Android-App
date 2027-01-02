package app.kamy.saatApp.infrastructure.audio

import android.content.Context
import app.kamy.saatApp.domain.audio.LofiAmbienceLayer
import app.kamy.saatApp.domain.audio.LofiAmbienceState

/** Loops bundled ambience only while recitation is playing. */
class AmbienceMixPlayer(context: Context) {
    private val layers = LofiAmbienceLayer.entries.associateWith { AssetLoopPlayer(context) }
    private val thunder = AssetLoopPlayer(context)
    private val thunderPaths = listOf("ambience/thunder-1.mp3", "ambience/thunder-2.mp3", "ambience/thunder-3.mp3")
    private var rainActive = false
    private var thunderIndex = -1
    private val paths = mapOf(
        LofiAmbienceLayer.RAIN to "ambience/rain.mp3",
        LofiAmbienceLayer.RIVER to "ambience/river.mp3",
        LofiAmbienceLayer.FIRE to "ambience/fire.mp3",
        LofiAmbienceLayer.NIGHT to "ambience/night.mp3",
        LofiAmbienceLayer.LOFI_PAD to "tasbih/musik_tenang.mp3"
    )

    fun sync(newState: LofiAmbienceState, isMurottalPlaying: Boolean, fadeMultiplier: Float) {
        val active = isMurottalPlaying && fadeMultiplier > 0.005f
        layers.forEach { (layer, player) ->
            val volume = if (active) newState.volumeOf(layer) * fadeMultiplier else 0f
            player.update(paths[layer], volume)
        }
        val rainVolume = if (active) newState.volumeOf(LofiAmbienceLayer.RAIN) * fadeMultiplier else 0f
        if (rainVolume > 0.005f && !rainActive) thunderIndex = (thunderIndex + 1) % thunderPaths.size
        rainActive = rainVolume > 0.005f
        thunder.update(thunderPaths[thunderIndex.coerceAtLeast(0)], rainVolume * 0.2f)
    }

    fun stop() {
        layers.values.forEach { it.stop() }
        thunder.stop()
        rainActive = false
    }
}
