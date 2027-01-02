package app.kamy.saatApp.features.tools.dhikr

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.kamy.saatApp.domain.tasbih.TasbihAmbientMode
import app.kamy.saatApp.domain.tasbih.TasbihCustomRules
import app.kamy.saatApp.infrastructure.audio.AssetLoopPlayer

class AmbientZenPlayer(context: Context) {
    private val player = AssetLoopPlayer(context.applicationContext)

    fun update(mode: TasbihAmbientMode, targetVolume: Float) {
        val path = when (mode) {
            TasbihAmbientMode.NONE -> null
            TasbihAmbientMode.TENANG -> "tasbih/musik_tenang.mp3"
            TasbihAmbientMode.TEDUH -> "tasbih/musik_teduh.mp3"
            TasbihAmbientMode.SYAHDU -> "tasbih/musik_syahdu.mp3"
        }
        player.update(path, TasbihCustomRules.clampAmbientVolume(targetVolume))
    }

    fun stop() = player.stop()
}

@Composable
fun rememberAmbientZenPlayer(mode: TasbihAmbientMode, volume: Float): AmbientZenPlayer {
    val context = LocalContext.current.applicationContext
    val player = remember(context) { AmbientZenPlayer(context) }
    LaunchedEffect(mode, volume) { player.update(mode, volume) }
    DisposableEffect(player) { onDispose { player.stop() } }
    return player
}
