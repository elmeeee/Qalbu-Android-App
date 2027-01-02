package app.kamy.saatApp.infrastructure.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer

/** Owns one looping asset. Late prepare callbacks cannot restart a stopped player. */
internal class AssetLoopPlayer(private val context: Context) {
    private var player: MediaPlayer? = null
    private var asset: String? = null
    private var ready = false
    private var volume = 0f

    @Synchronized fun update(path: String?, level: Float) {
        volume = level.coerceIn(0f, 1f)
        if (path == null || volume <= 0.005f) {
            stop()
            return
        }
        if (asset == path && player != null) {
            if (ready) player?.setVolume(volume, volume)
            return
        }
        stop()
        val next = MediaPlayer()
        player = next
        asset = path
        try {
            next.setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            context.assets.openFd(path).use { next.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            next.isLooping = true
            next.setOnPreparedListener { prepared ->
                synchronized(this) {
                    if (player === prepared) {
                        ready = true
                        prepared.setVolume(volume, volume)
                        prepared.start()
                    }
                }
            }
            next.setOnErrorListener { failed, _, _ ->
                synchronized(this) { if (player === failed) stop() }
                true
            }
            next.prepareAsync()
        } catch (_: Exception) {
            stop()
        }
    }

    @Synchronized fun stop() {
        val old = player
        player = null
        asset = null
        ready = false
        old?.release()
    }
}
