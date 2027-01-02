package app.kamy.saatApp.infrastructure.audio

import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import app.kamy.saatApp.core.config.AppConfig
import app.kamy.saatApp.domain.audio.AmbienceMixRules
import app.kamy.saatApp.domain.audio.LofiAmbienceLayer
import app.kamy.saatApp.domain.audio.LofiAmbienceState
import app.kamy.saatApp.domain.audio.LofiMoodPreset
import app.kamy.saatApp.domain.audio.MurottalSleepTimerPolicy
import app.kamy.saatApp.domain.audio.SleepTimerMode
import app.kamy.saatApp.infrastructure.airplane.AirplaneModeReceiver
import app.kamy.saatApp.infrastructure.util.BootContextChecker
import app.kamy.saatApp.premium.QuranDownloads
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class AudioQueueItem(
    val verseKey: String,
    val ayahNumber: Int,
    val url: String,
    val label: String,
    /** Each ayah carries its own surah/juz so the player info follows the audio that is playing. */
    val chapterName: String? = null,
    val chapterNumber: Int? = null,
    val juzNumber: Int? = null
)

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val currentUrl: String? = null,
    val progress: Float = 0f,
    val durationMs: Long = 0L,
    val trackTitle: String = "",
    val trackSubtitle: String = "",
    val reciterName: String = "",
    val activeIndex: Int? = null,
    val queue: List<AudioQueueItem> = emptyList(),
    val chapterNumber: Int? = null,
    val juzNumber: Int? = null,
    val ayahNumber: Int? = null,
    val currentPositionMs: Long = 0L,
    val lastError: String? = null,
    val sleepTimerMode: SleepTimerMode = SleepTimerMode.OFF,
    val sleepTimerRemainingMs: Long = 0L,
    val ambienceState: LofiAmbienceState = LofiAmbienceState()
) {
    val hasReaderNavigation: Boolean = chapterNumber != null && chapterNumber > 0
}

fun parseVerseKey(verseKey: String?): Pair<Int, Int>? {
    if (verseKey.isNullOrBlank()) return null
    val parts = verseKey.split(":")
    if (parts.size != 2) return null
    val chapter = parts[0].trim().toIntOrNull() ?: return null
    val ayah = parts[1].trim().toIntOrNull() ?: return null
    return chapter to ayah
}

@Singleton
class AudioPlayerController @OptIn(UnstableApi::class) @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playbackEngine: PlaybackEngine
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val player get() = playbackEngine.player

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val ambiencePlayer = AmbienceMixPlayer(context)
    private var sleepTimerTargetEndMs: Long? = null
    private var currentFadeMultiplier: Float = 1f

    /**
     * Called when the current single-track playback ends and the queue has no more items.
     * ViewModel subscribes to this to implement continuous playback / auto-advance logic.
     */
    var onTrackEnded: (() -> Unit)? = null

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
                ambiencePlayer.sync(_state.value.ambienceState, isPlaying, currentFadeMultiplier)
                if (isPlaying) {
                    ensurePlaybackService()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    advanceQueueOrStop()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (mediaItem == null || player.playbackState == Player.STATE_IDLE) return
                val current = _state.value
                if (current.currentUrl == null || current.queue.isEmpty()) return
                val newIndex = player.currentMediaItemIndex
                if (newIndex < 0 || newIndex >= current.queue.size) return
                val item = current.queue.getOrNull(newIndex)
                if (item != null) {
                    val parsed = parseVerseKey(item.verseKey)
                    _state.value = current.copy(
                        currentUrl = item.url,
                        trackTitle = item.chapterName ?: current.trackTitle,
                        trackSubtitle = item.label,
                        activeIndex = newIndex,
                        chapterNumber = item.chapterNumber ?: parsed?.first ?: current.chapterNumber,
                        juzNumber = item.juzNumber ?: current.juzNumber,
                        ayahNumber = parsed?.second ?: item.ayahNumber.takeIf { it > 0 }
                    )
                }
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                android.util.Log.e("AudioPlayerController", "Playback error", error)
                val errorMsg = error.localizedMessage ?: "Gagal memutar audio"
                ambiencePlayer.stop()
                _state.value = _state.value.copy(isPlaying = false, lastError = errorMsg)
                runCatching { player.stop() }
                runCatching { player.clearMediaItems() }
                runCatching {
                    context.stopService(Intent(context, RecitationPlaybackService::class.java))
                }
            }
        })

        scope.launch {
            while (true) {
                val current = _state.value
                if (current.sleepTimerMode == SleepTimerMode.DURATION) {
                    val now = System.currentTimeMillis()
                    val remaining = MurottalSleepTimerPolicy.remainingMs(
                        mode = current.sleepTimerMode,
                        targetEndMs = sleepTimerTargetEndMs,
                        nowMs = now
                    )
                    if (MurottalSleepTimerPolicy.shouldStop(current.sleepTimerMode, sleepTimerTargetEndMs, now, false)) {
                        cancelSleepTimer()
                        pause()
                        ambiencePlayer.stop()
                    } else {
                        val fade = MurottalSleepTimerPolicy.fadeMultiplier(remaining)
                        currentFadeMultiplier = fade
                        player.volume = fade
                        ambiencePlayer.sync(_state.value.ambienceState, player.isPlaying, fade)
                        _state.value = _state.value.copy(sleepTimerRemainingMs = remaining)
                    }
                } else {
                    currentFadeMultiplier = 1f
                }
                if (player.isPlaying) {
                    val dur = player.duration.coerceAtLeast(0L)
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    val progress = if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
                    _state.value = _state.value.copy(progress = progress, durationMs = dur, currentPositionMs = pos)
                }
                delay(300L)
            }
        }
    }

    fun playVerse(
        url: String,
        surahTitle: String,
        ayahLabel: String,
        reciterName: String,
        chapterNumber: Int? = null,
        ayahNumber: Int? = null,
        juzNumber: Int? = null
    ) {
        val absolute = AppConfig.formatAudioUrl(url)
        if (AirplaneModeReceiver.isAirplaneModeOn(context) && QuranDownloads.localUri(context, absolute) == null) return
        val parsed = parseVerseKey(ayahLabel)
        val chapter = chapterNumber ?: parsed?.first
        val ayah = ayahNumber ?: parsed?.second
        val queueItem = AudioQueueItem(
            verseKey = ayahLabel,
            ayahNumber = ayah ?: 0,
            url = absolute,
            label = ayahLabel
        )
        val mediaItem = buildMediaItem(absolute, surahTitle, ayahLabel, reciterName)
        _state.value = AudioPlaybackState(
            isPlaying = true,
            currentUrl = absolute,
            trackTitle = surahTitle,
            trackSubtitle = ayahLabel,
            reciterName = reciterName,
            queue = listOf(queueItem),
            activeIndex = 0,
            chapterNumber = chapter,
            juzNumber = juzNumber,
            ayahNumber = ayah,
            lastError = null
        )
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
        ensurePlaybackService()
    }

    fun playRadioStation(
        stationName: String,
        countryName: String,
        url: String
    ) {
        if (AirplaneModeReceiver.isAirplaneModeOn(context)) return
        runCatching {
            val mediaItem = buildMediaItem(url, stationName, "$countryName ✦ Live Radio", "Radio Quran", mediaType = "RADIO")
            _state.value = AudioPlaybackState(
                isPlaying = true,
                currentUrl = url,
                trackTitle = stationName,
                trackSubtitle = "$countryName ✦ Live",
                reciterName = "Radio Quran",
                queue = emptyList(),
                activeIndex = null,
                chapterNumber = null,
                ayahNumber = null,
                lastError = null
            )
            player.stop()
            player.clearMediaItems()
            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true
            ensurePlaybackService()
        }.onFailure { error ->
            android.util.Log.e("AudioPlayerController", "Failed to start radio playback: $stationName", error)
            _state.value = _state.value.copy(
                isPlaying = false,
                lastError = "Gagal memutar radio $stationName"
            )
        }
    }

    fun playSequence(
        items: List<AudioQueueItem>,
        surahTitle: String,
        reciterName: String,
        startIndex: Int = 0,
        chapterNumber: Int? = null,
        juzNumber: Int? = null
    ) {
        if (items.isEmpty()) return
        val resolved = items.map { it.copy(url = AppConfig.formatAudioUrl(it.url)) }
        if (AirplaneModeReceiver.isAirplaneModeOn(context) &&
            resolved.any { QuranDownloads.localUri(context, it.url) == null }) return
        val mediaItems = resolved.map { item ->
            buildMediaItem(item.url, surahTitle, item.label, reciterName)
        }
        player.setMediaItems(mediaItems, startIndex, 0L)
        player.prepare()
        player.playWhenReady = true
        val starting = resolved.getOrNull(startIndex)
        val parsed = parseVerseKey(starting?.verseKey)
        _state.value = AudioPlaybackState(
            isPlaying = true,
            currentUrl = starting?.url,
            trackTitle = surahTitle,
            trackSubtitle = starting?.label.orEmpty(),
            reciterName = reciterName,
            queue = resolved,
            activeIndex = startIndex,
            chapterNumber = starting?.chapterNumber ?: chapterNumber ?: parsed?.first,
            juzNumber = starting?.juzNumber ?: juzNumber,
            ayahNumber = parsed?.second ?: starting?.ayahNumber?.takeIf { it > 0 },
            lastError = null
        )
        ensurePlaybackService()
    }

    fun toggle() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun pause() = player.pause()

    fun setSleepTimerMinutes(minutes: Int) {
        if (minutes <= 0) {
            cancelSleepTimer()
            return
        }
        val durationMs = minutes * 60_000L
        sleepTimerTargetEndMs = System.currentTimeMillis() + durationMs
        player.volume = 1f
        _state.value = _state.value.copy(
            sleepTimerMode = SleepTimerMode.DURATION,
            sleepTimerRemainingMs = durationMs
        )
    }

    fun setSleepTimerEndOfSurah() {
        sleepTimerTargetEndMs = null
        player.volume = 1f
        _state.value = _state.value.copy(
            sleepTimerMode = SleepTimerMode.END_OF_SURAH,
            sleepTimerRemainingMs = 0L
        )
    }

    fun cancelSleepTimer() {
        sleepTimerTargetEndMs = null
        currentFadeMultiplier = 1f
        runCatching { player.volume = 1f }
        _state.value = _state.value.copy(
            sleepTimerMode = SleepTimerMode.OFF,
            sleepTimerRemainingMs = 0L
        )
        ambiencePlayer.sync(_state.value.ambienceState, player.isPlaying, 1f)
    }

    fun setAmbienceLayerVolume(layer: LofiAmbienceLayer, volume: Float) {
        val updated = AmbienceMixRules.withLayerVolume(_state.value.ambienceState, layer, volume)
        _state.value = _state.value.copy(ambienceState = updated)
        ambiencePlayer.sync(updated, player.isPlaying, currentFadeMultiplier)
    }

    fun applyAmbiencePreset(preset: LofiMoodPreset) {
        val updated = AmbienceMixRules.applyPreset(preset)
        _state.value = _state.value.copy(ambienceState = updated)
        ambiencePlayer.sync(updated, player.isPlaying, currentFadeMultiplier)
    }

    fun clearAmbience() {
        val cleared = AmbienceMixRules.clearAll()
        _state.value = _state.value.copy(ambienceState = cleared)
        ambiencePlayer.stop()
    }

    fun stop() {
        cancelSleepTimer()
        ambiencePlayer.stop()
        _state.value = AudioPlaybackState(
            lastError = _state.value.lastError,
            ambienceState = _state.value.ambienceState
        )
        runCatching { player.stop() }
        runCatching { player.clearMediaItems() }
        runCatching {
            context.stopService(Intent(context, RecitationPlaybackService::class.java))
        }
    }

    fun seekTo(progress: Float) {
        val dur = player.duration.coerceAtLeast(0L)
        if (dur > 0L) {
            player.seekTo((dur * progress.coerceIn(0f, 1f)).toLong())
        }
    }

    fun isPlayingUrl(url: String?): Boolean {
        if (url == null) return false
        val absolute = AppConfig.formatAudioUrl(url)
        return _state.value.currentUrl == absolute && _state.value.isPlaying
    }

    private fun buildMediaItem(
        url: String,
        surahTitle: String,
        ayahLabel: String,
        reciterName: String,
        mediaType: String = "RECITATION"
    ): MediaItem {
        val builder = MediaItem.Builder()
            .setUri(QuranDownloads.localUri(context, url) ?: android.net.Uri.parse(url))
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(surahTitle)
                    .setArtist(reciterName)
                    .setAlbumTitle(ayahLabel)
                    .setDescription(mediaType)
                    .build()
            )

        if (url.contains(".m3u8", ignoreCase = true)) {
            builder.setMimeType(androidx.media3.common.MimeTypes.APPLICATION_M3U8)
        }

        return builder.build()
    }

    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    private fun ensurePlaybackService() {
        val serviceIntent = Intent(context, RecitationPlaybackService::class.java)
        runCatching {
            context.startService(serviceIntent)
        }
    }

    private fun advanceQueueOrStop() {
        val current = _state.value
        val next = (current.activeIndex ?: 0) + 1
        if (next < current.queue.size) {
            player.seekToNext()
            player.play()
        } else {
            if (MurottalSleepTimerPolicy.shouldStop(current.sleepTimerMode, sleepTimerTargetEndMs, System.currentTimeMillis(), surahEnded = true)) {
                cancelSleepTimer()
                stop()
                return
            }
            // Notify ViewModel first so it can handle continuous-play advance.
            // If no listener is registered, stop immediately.
            val listener = onTrackEnded
            if (listener != null) {
                listener()
            } else {
                stop()
            }
        }
    }
}
