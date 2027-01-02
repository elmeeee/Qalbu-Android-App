package app.kamy.saatApp.features.quran

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kamy.saatApp.R
import app.kamy.saatApp.core.config.AppConfig
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.core.error.AppError
import app.kamy.saatApp.core.error.toAppError
import app.kamy.saatApp.domain.model.HadithReference
import app.kamy.saatApp.domain.model.RandomAyahPayload
import app.kamy.saatApp.domain.model.QuranChapter
import app.kamy.saatApp.domain.model.RecitationPayload
import app.kamy.saatApp.domain.model.TafsirPayload
import app.kamy.saatApp.domain.model.AudioPayload
import app.kamy.saatApp.domain.model.ArabicTextType
import app.kamy.saatApp.domain.model.QuranReadingStyle
import app.kamy.saatApp.domain.share.VerseShareTextComposer
import app.kamy.saatApp.infrastructure.audio.AudioQueueItem
import app.kamy.saatApp.infrastructure.audio.AudioPlayerController
import app.kamy.saatApp.infrastructure.audio.AudioPlaybackState
import app.kamy.saatApp.infrastructure.preferences.QuranPersonalStore
import app.kamy.saatApp.infrastructure.preferences.TranslationPreferencesStore
import app.kamy.saatApp.infrastructure.repository.QuranRepository
import app.kamy.saatApp.infrastructure.repository.ReadingSessionRepository
import app.kamy.saatApp.infrastructure.preferences.LocalReadingProgressStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChapterReaderUiState(
    val chapterNumber: Int = 1,
    val juzNumber: Int? = null,
    val chapterDisplayName: String? = null,
    val chapterArabicName: String? = null,
    val chapterTranslatedName: String? = null,
    val chapterRevelationPlace: String? = null,
    val availableChapters: List<QuranChapter> = emptyList(),
    val chapterLookup: Map<Int, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val verses: List<RandomAyahPayload> = emptyList(),
    val recitations: List<RecitationPayload> = emptyList(),
    val selectedRecitationId: Int = TranslationPreferencesStore.DEFAULT_RECITATION_ID,
    val playbackMode: AyahPlaybackMode = AyahPlaybackMode.CONTINUOUS,
    val readingStyle: QuranReadingStyle = QuranReadingStyle.PAGER,
    val fontScale: Float = 1.0f,
    val showTranslation: Boolean = true,
    val showTransliteration: Boolean = false,
    val isTajweedEnabled: Boolean = true,
    val arabicTextType: ArabicTextType = ArabicTextType.MADANI,
    val selectedTranslationId: Int = LocalQuranConfig.DEFAULT_TRANSLATION_ID,
    val currentVerseIndex: Int = 0,
    val loadedApiPage: Int = 0,
    val hasMore: Boolean = true,
    val error: AppError? = null,
    val tafsirVisible: Boolean = false,
    val tafsirLoading: Boolean = false,
    val selectedTafsirSource: String = LocalQuranConfig.TAFSIR_WAJIZ_ID,
    val tafsir: TafsirPayload? = null,
    val tafsirError: AppError? = null,
    val hadithVisible: Boolean = false,
    val hadithLoading: Boolean = false,
    val hadithLoadingMore: Boolean = false,
    val hadithHasMore: Boolean = false,
    val hadithPage: Int = 0,
    val hadithError: AppError? = null,
    val hadiths: List<HadithReference> = emptyList(),
    val activeAyahKey: String? = null,

    // When audio is paused/playing, keep current verse key so the UI can reflect it if needed.
    val currentlyPlayingVerseKey: String? = null,
    val aiShareVisible: Boolean = false,
    val aiShareLoading: Boolean = false,
    val aiShareDraft: String = "",
    val aiShareError: AppError? = null,
    val aiShareVerseIndex: Int? = null,
    val isPublishing: Boolean = false,
    val publishMessage: String? = null,
    val currentVerseBookmarked: Boolean = false,
    val personalDataRevision: Int = 0,
    val bismillahPre: Boolean = false,
    val totalVerses: Int? = null,
    val chapterVersesCountLookup: Map<Int, Int> = emptyMap()
)

enum class AyahPlaybackMode {
    SINGLE,
    CONTINUOUS
}

private const val HADITH_PAGE_LIMIT = 4
private const val END_PAGE_SIZE = 50

@HiltViewModel
class ChapterReaderViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val audioPlayer: AudioPlayerController,
    private val quranRepository: QuranRepository,
    private val readingSessions: ReadingSessionRepository,
    private val shareComposer: VerseShareTextComposer,
    private val translationStore: TranslationPreferencesStore,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val juzNumber: Int? = savedStateHandle.get<Any>("juzNumber")?.toString()?.toIntOrNull()
    private val parsedChapter: Int = savedStateHandle.get<Any>("chapter")?.toString()?.toIntOrNull() ?: 1

    private val _state = MutableStateFlow(
        ChapterReaderUiState(
            chapterNumber = parsedChapter,
            juzNumber = juzNumber
        )
    )
    val state: StateFlow<ChapterReaderUiState> = _state.asStateFlow()
    val audioPlaybackState: StateFlow<AudioPlaybackState> = audioPlayer.state

    private val _events = MutableSharedFlow<ReaderEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    private val initialSavedKhatamJuz: Int? = QuranPersonalStore.lastReadJuz(appContext)
    private val preserveProgress: Boolean =
        savedStateHandle.get<Boolean>("peek") ?: false

    private var lastStartedVerseKey: String? = null
    private var lastLoggedReadingKey: String? = null
    private var pendingScrollVerseKey: String? =
        savedStateHandle.get<String>("verseKey")?.takeIf { it.isNotBlank() }
            ?: run {
                val ayahVal = savedStateHandle.get<Any>("ayah")?.toString()?.toIntOrNull()?.takeIf { it > 0 }
                if (ayahVal != null && juzNumber == null) {
                    "$parsedChapter:$ayahVal"
                } else null
            }
    private var initialScrollPending: Boolean = pendingScrollVerseKey != null

    init {
        val isJuzMode = juzNumber != null
        _state.update {
            it.copy(
                showTranslation = if (isJuzMode) false else translationStore.showTranslation.value,
                showTransliteration = if (isJuzMode) false else translationStore.showTransliteration.value,
                selectedRecitationId = translationStore.currentRecitationId(),
                isTajweedEnabled = translationStore.isTajweedEnabled.value,
                arabicTextType = translationStore.arabicTextType.value,
                selectedTranslationId = LocalQuranConfig.normalizeTranslationId(
                    translationStore.currentTranslationId()
                ),
                selectedTafsirSource = translationStore.currentTafsirSource(),
                fontScale = translationStore.fontScale.value
            )
        }
        loadChapterMeta()
        loadInitial()
        loadRecitations()
        app.kamy.saatApp.infrastructure.review.AppReviewManager.recordReadSession(appContext)
        viewModelScope.launch {
            translationStore.translationId.drop(1).collect { id ->
                _state.update {
                    it.copy(selectedTranslationId = LocalQuranConfig.normalizeTranslationId(id))
                }
                loadInitial()
                if (_state.value.tafsirVisible) {
                    reloadTafsir()
                }
            }
        }
        viewModelScope.launch {
            translationStore.showTranslation.collect { enabled ->
                if (juzNumber == null) {
                    _state.update { it.copy(showTranslation = enabled) }
                }
            }
        }
        viewModelScope.launch {
            translationStore.showTransliteration.collect { enabled ->
                if (juzNumber == null) {
                    _state.update { it.copy(showTransliteration = enabled) }
                }
            }
        }
        viewModelScope.launch {
            translationStore.isTajweedEnabled.collect { enabled ->
                _state.update { it.copy(isTajweedEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            translationStore.arabicTextType.collect { type ->
                _state.update { it.copy(arabicTextType = type) }
            }
        }
        viewModelScope.launch {
            translationStore.fontScale.collect { scale ->
                _state.update { it.copy(fontScale = scale) }
            }
        }
        viewModelScope.launch {
            translationStore.readingStyle.collect { style ->
                _state.update { it.copy(readingStyle = style) }
            }
        }
        // Sync ViewModel with player state to update currently playing verse key UI and auto-advance page.
        viewModelScope.launch {
            audioPlayer.state.collect { audio ->
                if (audio.currentUrl == null) {
                    _state.update { it.copy(currentlyPlayingVerseKey = null) }
                    return@collect
                }
                val activeIdx = audio.activeIndex
                val nextPlayingVerseKey = if (activeIdx != null && activeIdx in audio.queue.indices) {
                    audio.queue[activeIdx].verseKey
                } else {
                    val ch = audio.chapterNumber
                    val ay = audio.ayahNumber
                    if (ch != null && ay != null && ay > 0) "$ch:$ay" else null
                }
                val currentIndex = _state.value.currentVerseIndex
                val nextIndex = if (nextPlayingVerseKey != null) {
                    _state.value.verses.indexOfFirst { it.verseKey == nextPlayingVerseKey }
                } else -1

                if (nextIndex >= 0 && nextIndex != currentIndex) {
                    _state.update { it.copy(currentlyPlayingVerseKey = nextPlayingVerseKey, currentVerseIndex = nextIndex) }
                    _events.tryEmit(ReaderEvent.AutoAdvanceToPage(currentIndex, nextIndex))
                } else {
                    _state.update { it.copy(currentlyPlayingVerseKey = nextPlayingVerseKey) }
                }
            }
        }

        // Subscribe to track-ended callback for reliable auto-advance (no race condition).
        audioPlayer.onTrackEnded = {
            viewModelScope.launch { maybeAutoAdvanceAfterCompletion() }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Keep background audio and queue playing smoothly across navigation
    }

    private fun maybeAutoAdvanceAfterCompletion() {
        val s = _state.value
        if (s.playbackMode != AyahPlaybackMode.CONTINUOUS) {
            // Single mode: just stop the player cleanly.
            audioPlayer.stop()
            return
        }
        val lastKey = lastStartedVerseKey ?: run {
            audioPlayer.stop()
            return
        }

        val verses = s.verses
        val lastIndex = verses.indexOfFirst { it.verseKey == lastKey }
        if (lastIndex < 0) {
            audioPlayer.stop()
            return
        }

        val nextIndex = lastIndex + 1
        if (nextIndex in verses.indices) {
            val nextPage = verses[nextIndex]
            playAyahAtIndex(nextIndex, nextPage)
            _events.tryEmit(ReaderEvent.AutoAdvanceToPage(lastIndex, nextIndex))
        } else {
            // End of loaded verses — stop player cleanly.
            audioPlayer.stop()
        }
    }

    private fun loadChapterMeta() {
        viewModelScope.launch {
            runCatching {
                val chapters = quranRepository.getChapters()
                val lookup = chapters.associate { it.id to it.displayComplexName }
                val countLookup = chapters.associate { it.id to (it.versesCount ?: 0) }
                val currentJuz = _state.value.juzNumber
                if (currentJuz != null) {
                    val juz = quranRepository.getJuz(currentJuz)
                    _state.update {
                        it.copy(
                            availableChapters = chapters,
                            chapterLookup = lookup,
                            chapterVersesCountLookup = countLookup,
                            totalVerses = juz?.versesCount,
                            chapterDisplayName = appContext.getString(R.string.juz_number, currentJuz)
                        )
                    }
                } else {
                    val chapter = chapters.find { it.id == _state.value.chapterNumber }
                    val name = chapter?.displayComplexName
                    _state.update { 
                        it.copy(
                            availableChapters = chapters,
                            chapterDisplayName = name, 
                            chapterArabicName = chapter?.nameArabic,
                            chapterTranslatedName = chapter?.displayTranslatedName,
                            chapterRevelationPlace = chapter?.revelationLabel,
                            totalVerses = chapter?.versesCount,
                            chapterLookup = lookup,
                            chapterVersesCountLookup = countLookup,
                            bismillahPre = chapter?.bismillahPre ?: false
                        ) 
                    }
                }
            }
        }
    }

    fun loadInitial(
        targetVerseKey: String? = null,
        targetVerseIndex: Int = 0,
        autoPlayAfterLoad: Boolean = false
    ) {
        val targetKey = targetVerseKey ?: pendingScrollVerseKey
        val targetAyahNum = targetKey?.substringAfterLast(':')?.toIntOrNull() ?: (targetVerseIndex + 1)
        val initialPerPage = if (targetAyahNum > 50) {
            (((targetAyahNum - 1) / 50) + 1) * 50
        } else {
            50
        }

        _state.update {
            it.copy(
                isLoading = true,
                error = null,
                verses = emptyList(),
                currentVerseIndex = targetVerseIndex,
                loadedApiPage = 0,
                hasMore = true
            )
        }
        viewModelScope.launch {
            runCatching {
                fetchVersePage(page = 1, perPage = initialPerPage)
            }.onSuccess { resp ->
                val trans = translationStore.showTranslation.value
                val translit = translationStore.showTransliteration.value
                val tajweed = translationStore.isTajweedEnabled.value
                val arabicType = translationStore.arabicTextType.value
                val rec = translationStore.currentRecitationId()
                val tid = LocalQuranConfig.normalizeTranslationId(translationStore.currentTranslationId())

                val restoredIndex = if (targetKey != null) {
                    resp.verses.indexOfFirst { it.verseKey == targetKey }.takeIf { it >= 0 } ?: targetVerseIndex
                } else {
                    targetVerseIndex
                }.coerceIn(0, (resp.verses.size - 1).coerceAtLeast(0))

                val equivalentPage = (initialPerPage / 50)

                _state.update { 
                    it.copy(
                        isLoading = false,
                        verses = resp.verses,
                        currentVerseIndex = restoredIndex,
                        loadedApiPage = maxOf(resp.pagination?.currentPage ?: 1, equivalentPage),
                        hasMore = resp.pagination?.hasNextPage ?: false,
                        selectedTranslationId = tid,
                        showTranslation = trans,
                        showTransliteration = translit,
                        isTajweedEnabled = tajweed,
                        arabicTextType = arabicType,
                        selectedRecitationId = rec
                    ) 
                }
                tryScrollToPendingVerse()
                refreshPersonalVerseState(restoredIndex)
                if (_state.value.juzNumber != null && _state.value.hasMore) loadRemainingJuzPages()

                if (autoPlayAfterLoad) {
                    val page = resp.verses.getOrNull(restoredIndex)
                    if (page != null) {
                        playAyahAtIndex(restoredIndex, page)
                    }
                }
            }.onFailure { t ->
                _state.update { it.copy(isLoading = false, error = t.toAppError()) }
                abandonPendingScroll()
            }
        }
    }

    fun loadMoreIfNeeded(currentIndex: Int) {
        val s = _state.value
        if (s.isLoadingMore || !s.hasMore || s.verses.isEmpty()) return
        if (pendingScrollVerseKey == null && currentIndex < s.verses.size - 3) return
        loadNextPage()
    }

    /**
     * A juz is shown as one continuous list (scroll mode needs surah dividers and true counts),
     * so pull the remaining pages in order. Appended at the end, so current indices stay valid.
     */
    private fun loadRemainingJuzPages() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            while (true) {
                val s = _state.value
                if (!s.hasMore || s.juzNumber == null) break
                val page = s.loadedApiPage + 1
                val resp = runCatching { fetchVersePage(page = page) }.getOrNull() ?: break
                if (resp.verses.isEmpty()) {
                    _state.update { it.copy(hasMore = false) }
                    break
                }
                _state.update {
                    it.copy(
                        verses = (it.verses + resp.verses).distinctBy { v -> v.listIdentity },
                        loadedApiPage = page,
                        hasMore = resp.pagination?.hasNextPage ?: false
                    )
                }
            }
            _state.update { it.copy(isLoadingMore = false) }
        }
    }

    private fun loadNextPage() {
        val s = _state.value
        if (s.isLoadingMore || !s.hasMore || s.verses.isEmpty()) return
        val nextApiPage = s.loadedApiPage + 1
        _state.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            runCatching {
                fetchVersePage(page = nextApiPage)
            }.onSuccess { resp ->
                if (resp.verses.isEmpty()) {
                    _state.update { it.copy(isLoadingMore = false, hasMore = false) }
                    return@onSuccess
                }
                _state.update {
                    val merged = (it.verses + resp.verses).distinctBy { verse -> verse.listIdentity }
                    it.copy(
                        isLoadingMore = false,
                        verses = merged,
                        loadedApiPage = resp.pagination?.currentPage ?: nextApiPage,
                        hasMore = resp.pagination?.hasNextPage ?: false
                    )
                }
                tryScrollToPendingVerse()
            }.onFailure { t ->
                _state.update {
                    it.copy(
                        isLoadingMore = false,
                        publishMessage = t.toAppError().apiMessage
                            ?: appContext.getString(R.string.error_generic_body)
                    )
                }
                // Give up on the pending deep-link scroll: the page holding the target verse
                // failed to load. Leaving initialScrollPending set would suppress every
                // reading-progress write for the rest of this reader session.
                abandonPendingScroll()
            }
        }
    }

    /**
     * Releases the deep-link scroll suppression without scrolling, so reading progress starts
     * being recorded again from wherever the reader actually is.
     */
    private fun abandonPendingScroll() {
        if (pendingScrollVerseKey == null && !initialScrollPending) return
        pendingScrollVerseKey = null
        initialScrollPending = false
        logCurrentVerseReading(force = true)
    }

    private suspend fun fetchVersePage(page: Int, perPage: Int = 50) =
        _state.value.juzNumber?.let { juzNum ->
            quranRepository.getVersesByJuz(
                juzNumber = juzNum,
                page = page,
                perPage = perPage,
                audioRecitationId = _state.value.selectedRecitationId
            )
        } ?: quranRepository.getVersesByChapter(
            chapterNumber = _state.value.chapterNumber,
            page = page,
            perPage = perPage,
            audioRecitationId = _state.value.selectedRecitationId
        )

    private fun tryScrollToPendingVerse() {
        val key = pendingScrollVerseKey ?: return
        val s = _state.value
        val idx = s.verses.indexOfFirst { it.verseKey == key }
        if (idx >= 0) {
            pendingScrollVerseKey = null
            initialScrollPending = false
            _state.update { it.copy(currentVerseIndex = idx) }
            _events.tryEmit(ReaderEvent.AnimateToPage(idx))
            logCurrentVerseReading(force = true)
            refreshPersonalVerseState(idx)
            return
        }
        if (s.hasMore && !s.isLoadingMore) {
            loadNextPage()
        } else if (!s.hasMore) {
            pendingScrollVerseKey = null
            initialScrollPending = false
            logCurrentVerseReading(force = true)
        }
    }

    private fun chapterDisplayNameFor(verse: RandomAyahPayload): String? {
        val chapterNum = verse.chapterNumber ?: return _state.value.chapterDisplayName
        return _state.value.chapterLookup[chapterNum]
            ?: _state.value.chapterDisplayName
    }

    private fun loadRecitations() {
        viewModelScope.launch {
            runCatching { quranRepository.getRecitations() }
                .onSuccess { rs -> _state.update { it.copy(recitations = rs) } }
        }
    }

    fun selectRecitation(id: Int) {
        if (id <= 0 || id == _state.value.selectedRecitationId) return
        val currentVerse = _state.value.verses.getOrNull(_state.value.currentVerseIndex)
        val activeIndex = _state.value.currentVerseIndex
        val wasPlaying = audioPlayer.state.value.isPlaying || audioPlayer.state.value.currentUrl != null

        translationStore.setRecitation(id)

        _state.update { s ->
            val updatedVerses = s.verses.map { verse ->
                val gAyah = verse.globalAyah ?: verse.id
                val newAudioUrl = if (gAyah != null && gAyah > 0) {
                    LocalQuranConfig.murottalUrl(id, gAyah)
                } else {
                    verse.audio?.url
                }
                verse.copy(audio = AudioPayload(url = newAudioUrl))
            }
            s.copy(
                selectedRecitationId = id,
                verses = updatedVerses
            )
        }

        if (wasPlaying && currentVerse != null) {
            val updatedVerse = _state.value.verses.getOrNull(activeIndex) ?: currentVerse
            playAyahAtIndex(activeIndex, updatedVerse)
        }
    }

    fun setFontScale(scale: Float) {
        translationStore.setFontScale(scale)
    }

    fun setReadingStyle(style: QuranReadingStyle) {
        translationStore.setReadingStyle(style)
        _state.update { it.copy(readingStyle = style) }
    }

    fun setPlaybackMode(mode: AyahPlaybackMode) {
        _state.update { it.copy(playbackMode = mode) }
    }

    fun toggleTranslation(enabled: Boolean) {
        translationStore.setShowTranslation(enabled)
    }

    fun toggleTransliteration(enabled: Boolean) {
        translationStore.setShowTransliteration(enabled)
    }

    fun toggleTajweed(enabled: Boolean) {
        translationStore.setTajweedEnabled(enabled)
        _state.update { it.copy(isTajweedEnabled = enabled) }
    }

    fun setArabicTextType(type: ArabicTextType) {
        translationStore.setArabicTextType(type)
        _state.update { it.copy(arabicTextType = type) }
    }

    fun onPageChanged(index: Int, fromAudio: Boolean = false) {
        val s = _state.value
        if (index !in s.verses.indices) return
        val page = s.verses[index]
        _state.update { it.copy(currentVerseIndex = index) }
        refreshPersonalVerseState(index)

        // Suppress logging while the initial scroll to the target verse is still pending.
        // Without this guard, opening a reader with a deep-link (e.g. search → ayat kursi)
        // would immediately log verse 1 as the reading position before the pager scrolls
        // to the actual target verse.
        if (initialScrollPending) return

        val chapterNum = page.chapterNumber ?: s.chapterNumber
        val ayah = page.resolvedVerseNumber ?: return

        // Book-style flexible reading:
        // 1. When opened in peek/reference mode (e.g. from Haid/Hamil/Nifas guide, Study, Hifz,
        //    Encyclopedia, Faraidh), never overwrite Continue Reading or Khatam bookmark.
        // 2. When reading a different Juz than the user's saved Khatam Juz, keep the Khatam
        //    bookmark anchored unless the user explicitly marks last read (onTapAyah / markAsLastRead).
        val activeJuz = s.juzNumber
        val isPeekingDifferentJuz = activeJuz != null &&
            initialSavedKhatamJuz != null &&
            activeJuz != initialSavedKhatamJuz

        if (!preserveProgress && !isPeekingDifferentJuz) {
            LocalReadingProgressStore.save(appContext, chapterNum, ayah)
            logScrollPosition(chapterNum, ayah)
            val vKey = page.verseKey
            if (vKey != null) {
                val jNum = page.juzNumber ?: activeJuz ?: deriveJuzFromChapter(chapterNum)
                QuranPersonalStore.updateLastReadJuz(appContext, jNum, vKey)
            }
        }

        // Only mark chapter or juz as read when the user actually reads/scrolls to the last verse,
        // NOT when audio playback auto-advances the page.
        val isLastVerse = !s.hasMore && index == s.verses.size - 1
        if (isLastVerse && !fromAudio) {
            if (s.juzNumber != null) {
                QuranPersonalStore.markJuzRead(appContext, s.juzNumber)
            } else {
                QuranPersonalStore.markChapterRead(appContext, chapterNum)
            }
        }
    }

    fun onPageSettled(index: Int) {
        val s = _state.value
        if (index !in s.verses.indices) return
        val previousIndex = s.currentVerseIndex
        _state.update { it.copy(currentVerseIndex = index) }
        logCurrentVerseReading()
        refreshPersonalVerseState(index)

        // If audio is currently playing and user manually swiped to a different ayah,
        // immediately switch audio playback to the newly displayed ayah.
        val isAudioActive = s.currentlyPlayingVerseKey != null && audioPlayer.state.value.currentUrl != null
        if (isAudioActive && previousIndex != index) {
            val newVerse = s.verses.getOrNull(index)
            if (newVerse?.verseKey != null && newVerse.verseKey != s.currentlyPlayingVerseKey) {
                val audioUrl = newVerse.audio?.url
                if (!audioUrl.isNullOrBlank()) {
                    playAyahAtIndex(index, newVerse)
                }
            }
        }
    }

    private fun logCurrentVerseReading(force: Boolean = false) {
        if (preserveProgress) return
        val s = _state.value
        val activeJuz = s.juzNumber
        if (activeJuz != null && initialSavedKhatamJuz != null && activeJuz != initialSavedKhatamJuz) {
            return
        }
        val index = s.currentVerseIndex.coerceIn(0, (s.verses.size - 1).coerceAtLeast(0))
        val page = s.verses.getOrNull(index) ?: return
        val chapterNum = page.chapterNumber ?: s.chapterNumber
        val ayah = page.resolvedVerseNumber ?: return
        // Persist locally as well: logScrollPosition only queues the (deduped, network) call,
        // and the local store is what "Continue Reading" actually reads.
        LocalReadingProgressStore.save(appContext, chapterNum, ayah)
        logScrollPosition(chapterNum, ayah, force = force)
    }

    /**
     * Scroll mode: tapping an ayah marks it as the last read position (local progress,
     * Khatam last-read, and the reading log), then confirms with the reader toast.
     */
    fun markLastReadFromTap(index: Int) {
        val s = _state.value
        val page = s.verses.getOrNull(index) ?: return
        val chapterNum = page.chapterNumber ?: s.chapterNumber
        val ayah = page.resolvedVerseNumber ?: return
        _state.update { it.copy(currentVerseIndex = index) }
        refreshPersonalVerseState(index)
        LocalReadingProgressStore.save(appContext, chapterNum, ayah)
        logScrollPosition(chapterNum, ayah, force = true)
        page.verseKey?.let { vKey ->
            val jNum = page.juzNumber ?: s.juzNumber ?: deriveJuzFromChapter(chapterNum)
            QuranPersonalStore.updateLastReadJuz(appContext, jNum, vKey)
        }
        _events.tryEmit(ReaderEvent.ShowToast(appContext.getString(R.string.last_read_marked), true))
    }

    fun onTapAyah(index: Int) {
        val s = _state.value
        if (index !in s.verses.indices) return

        val page = s.verses[index]
        val url = page.audio?.url
        if (url.isNullOrBlank()) {
            android.widget.Toast.makeText(appContext, R.string.reader_audio_unavailable, android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val localAudio = page.audio?.url?.let {
            app.kamy.saatApp.premium.QuranDownloads.localUri(appContext, AppConfig.formatAudioUrl(it))
        }
        val online = app.kamy.saatApp.infrastructure.network.NetworkMonitor.isOnline(appContext)
        if (!online && localAudio == null) {
            android.widget.Toast.makeText(
                appContext,
                appContext.getString(R.string.error_no_internet_title),
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }

        val verseKey = page.verseKey
        val isSamePlaying = s.currentlyPlayingVerseKey != null && verseKey != null && verseKey == s.currentlyPlayingVerseKey

        if (isSamePlaying) {
            audioPlayer.toggle()
        } else {
            playAyahAtIndex(index, page)
        }
    }

    fun toggleAudioPlay(index: Int = _state.value.currentVerseIndex) {
        onTapAyah(index)
    }

    fun stopAudio() {
        audioPlayer.stop()
        _state.update { it.copy(currentlyPlayingVerseKey = null) }
    }

    fun setAmbienceLayerVolume(layer: app.kamy.saatApp.domain.audio.LofiAmbienceLayer, volume: Float) {
        audioPlayer.setAmbienceLayerVolume(layer, volume)
    }

    fun applyAmbiencePreset(preset: app.kamy.saatApp.domain.audio.LofiMoodPreset) {
        audioPlayer.applyAmbiencePreset(preset)
    }

    fun clearAmbience() {
        audioPlayer.clearAmbience()
    }

    private fun playAyahAtIndex(index: Int, page: RandomAyahPayload) {
        val s = _state.value
        val chapterNum = page.chapterNumber ?: s.chapterNumber
        val surahTitle = chapterDisplayNameFor(page)
            ?: appContext.getString(R.string.surah_number, chapterNum)
        val reciterName = s.recitations
            .firstOrNull { it.id == s.selectedRecitationId }
            ?.displayName.orEmpty()

        val url = page.audio?.url ?: return
        lastStartedVerseKey = page.verseKey
        _state.update { it.copy(currentVerseIndex = index, currentlyPlayingVerseKey = page.verseKey) }

        if (s.playbackMode == AyahPlaybackMode.CONTINUOUS && s.verses.isNotEmpty()) {
            val online = app.kamy.saatApp.infrastructure.network.NetworkMonitor.isOnline(appContext)
            val queueItems = s.verses.mapNotNull { v ->
                val audioUrl = v.audio?.url?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                if (!online &&
                    app.kamy.saatApp.premium.QuranDownloads.localUri(appContext, AppConfig.formatAudioUrl(audioUrl)) == null
                ) return@mapNotNull null
                AudioQueueItem(
                    verseKey = v.verseKey.orEmpty(),
                    ayahNumber = v.resolvedVerseNumber ?: 0,
                    url = audioUrl,
                    label = v.verseKey.orEmpty(),
                    chapterName = v.chapterNumber?.let { s.chapterLookup[it] },
                    chapterNumber = v.chapterNumber,
                    juzNumber = v.juzNumber ?: s.juzNumber
                )
            }
            val queueStartIndex = queueItems.indexOfFirst { it.verseKey == page.verseKey }.coerceAtLeast(0)
            if (queueItems.isNotEmpty()) {
                audioPlayer.playSequence(
                    items = queueItems,
                    surahTitle = surahTitle,
                    reciterName = reciterName,
                    startIndex = queueStartIndex,
                    chapterNumber = chapterNum,
                    juzNumber = page.juzNumber ?: s.juzNumber
                )
                return
            }
        }

        audioPlayer.playVerse(
            url = url,
            surahTitle = surahTitle,
            ayahLabel = page.verseKey.orEmpty(),
            reciterName = reciterName,
            chapterNumber = chapterNum,
            ayahNumber = page.resolvedVerseNumber,
            juzNumber = page.juzNumber ?: s.juzNumber
        )
    }

    fun openTafsir(ayahKey: String) {
        _state.update {
            it.copy(
                tafsirVisible = true,
                tafsirLoading = true,
                tafsir = null,
                tafsirError = null,
                activeAyahKey = ayahKey
            )
        }
        viewModelScope.launch {
            loadTafsir(ayahKey)
        }
    }

    fun reloadTafsir() {
        val key = _state.value.activeAyahKey ?: return
        _state.update { it.copy(tafsirLoading = true, tafsirError = null) }
        viewModelScope.launch { loadTafsir(key) }
    }

    fun selectTafsirSource(sourceId: String) {
        translationStore.setTafsirSource(sourceId)
        _state.update {
            it.copy(
                selectedTafsirSource = sourceId,
                tafsirLoading = true,
                tafsirError = null
            )
        }
        val key = _state.value.activeAyahKey ?: return
        viewModelScope.launch { loadTafsir(key) }
    }

    private suspend fun loadTafsir(ayahKey: String) {
        val sourceId = translationStore.currentTafsirSource()
        _state.update { it.copy(selectedTafsirSource = sourceId) }
        try {
            val t = quranRepository.getTafsirByAyah(ayahKey, sourceId)
            _state.update { it.copy(tafsir = t, tafsirLoading = false, tafsirError = null) }
        } catch (e: Throwable) {
            _state.update {
                it.copy(tafsirLoading = false, tafsirError = e.toAppError())
            }
        }
    }

    fun dismissTafsir() {
        _state.update { it.copy(tafsirVisible = false, tafsirError = null) }
    }

    fun openHadith(ayahKey: String) {
        _state.update {
            it.copy(
                hadithVisible = true,
                hadithLoading = true,
                hadithLoadingMore = false,
                hadiths = emptyList(),
                hadithError = null,
                hadithHasMore = false,
                activeAyahKey = ayahKey
            )
        }
        viewModelScope.launch { loadHadith(ayahKey, page = 1, append = false) }
    }

    fun reloadHadith() {
        val key = _state.value.activeAyahKey ?: return
        _state.update { it.copy(hadithLoading = true, hadithError = null) }
        viewModelScope.launch { loadHadith(key, page = 1, append = false) }
    }

    fun loadMoreHadith() {
        val key = _state.value.activeAyahKey ?: return
        val s = _state.value
        if (s.hadithLoadingMore || !s.hadithHasMore) return
        viewModelScope.launch { loadHadith(key, page = s.hadithPage + 1, append = true) }
    }

    private suspend fun loadHadith(ayahKey: String, page: Int, append: Boolean) {
        if (append) {
            _state.update { it.copy(hadithLoadingMore = true) }
        }
        try {
            val resp = quranRepository.getHadithsByAyah(ayahKey, page = page, limit = HADITH_PAGE_LIMIT)
            val batch = resp.hadiths.orEmpty()
            _state.update { s ->
                s.copy(
                    hadiths = if (append) s.hadiths + batch else batch,
                    hadithLoading = false,
                    hadithLoadingMore = false,
                    hadithHasMore = resp.hasMore == true,
                    hadithPage = resp.page ?: page,
                    hadithError = null
                )
            }
        } catch (e: Throwable) {
            _state.update {
                it.copy(
                    hadithLoading = false,
                    hadithLoadingMore = false,
                    hadithError = e.toAppError()
                )
            }
        }
    }

    fun dismissHadith() {
        _state.update {
            it.copy(hadithVisible = false, hadithError = null, hadithLoadingMore = false)
        }
    }

    fun openAiShare(verseIndex: Int) {
        if (verseIndex !in _state.value.verses.indices) return
        _state.update {
            it.copy(
                aiShareVisible = true,
                aiShareLoading = true,
                aiShareDraft = "",
                aiShareError = null,
                aiShareVerseIndex = verseIndex
            )
        }
        loadAiShareDraft(forceRefresh = false)
    }

    fun dismissAiShare() {
        _state.update {
            it.copy(
                aiShareVisible = false,
                aiShareLoading = false,
                aiShareError = null,
                aiShareVerseIndex = null
            )
        }
    }

    fun updateAiShareDraft(text: String) {
        _state.update { it.copy(aiShareDraft = text) }
    }

    fun regenerateAiShare() = loadAiShareDraft(forceRefresh = true)

    private fun loadAiShareDraft(forceRefresh: Boolean) {
        val index = _state.value.aiShareVerseIndex ?: return
        val verse = _state.value.verses.getOrNull(index) ?: return
        val reference = verse.referenceLabel(chapterDisplayNameFor(verse))
        viewModelScope.launch {
            _state.update { it.copy(aiShareLoading = true, aiShareError = null) }
            runCatching {
                shareComposer.prepareShareText(verse, reference, forceRefresh = forceRefresh)
            }.onSuccess { text ->
                _state.update { it.copy(aiShareLoading = false, aiShareDraft = text) }
            }.onFailure { t ->
                _state.update {
                    it.copy(
                        aiShareLoading = false,
                        aiShareError = t.toAppError()
                    )
                }
            }
        }
    }



    fun audioQueueItems(): List<AudioQueueItem> = _state.value.verses.mapNotNull { v ->
        val url = v.audio?.url ?: return@mapNotNull null
        AudioQueueItem(
            verseKey = v.verseKey.orEmpty(),
            ayahNumber = v.resolvedVerseNumber ?: 0,
            url = url,
            label = v.verseKey.orEmpty()
        )
    }

    fun logScrollPosition(chapterNumber: Int, verseNumber: Int, force: Boolean = false) {
        if (chapterNumber <= 0 || verseNumber <= 0) return
        val key = "$chapterNumber:$verseNumber"
        if (!force && key == lastLoggedReadingKey) return
        lastLoggedReadingKey = key
        viewModelScope.launch {
            runCatching { readingSessions.logReadingSession(chapterNumber, verseNumber) }
        }
    }

    fun refreshPersonalVerseState(index: Int = _state.value.currentVerseIndex) {
        val verse = _state.value.verses.getOrNull(index) ?: return
        val key = versePersonalKey(verse, _state.value.chapterNumber) ?: return
        _state.update {
            it.copy(
                currentVerseBookmarked = QuranPersonalStore.isBookmarked(appContext, key),
                personalDataRevision = it.personalDataRevision + 1
            )
        }
    }

    fun toggleBookmark(index: Int = _state.value.currentVerseIndex) {
        val verse = _state.value.verses.getOrNull(index) ?: return
        val key = versePersonalKey(verse, _state.value.chapterNumber) ?: return
        val chapter = verse.chapterNumber ?: _state.value.chapterNumber
        val ayah = verse.resolvedVerseNumber ?: return
        val surah = _state.value.chapterDisplayName
        val isNowBookmarked = QuranPersonalStore.toggleBookmark(appContext, key, chapter, ayah, surah)
        refreshPersonalVerseState(index)
        val msg = if (isNowBookmarked) {
            appContext.getString(R.string.bookmark_added)
        } else {
            appContext.getString(R.string.bookmark_removed)
        }
        _events.tryEmit(ReaderEvent.ShowToast(msg, isNowBookmarked))
    }

    private fun versePersonalKey(verse: RandomAyahPayload, chapterFallback: Int): String? =
        verse.verseKey?.takeIf { it.isNotBlank() }
            ?: verse.displayVerseReference
            ?: verse.resolvedVerseNumber?.let { ayah ->
                val chapter = verse.chapterNumber ?: chapterFallback
                "$chapter:$ayah"
            }

    /**
     * Rough chapter-to-juz mapping for use when the verse payload does not include juzNumber.
     * Based on the standard 30-juz Quran division boundaries.
     */
    private fun deriveJuzFromChapter(chapterNumber: Int): Int {
        // Juz boundary chapters (start of each juz 1-30)
        val juzStarts = intArrayOf(
            1, 2, 2, 3, 4, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 15, 18, 21, 23, 25, 27,
            29, 33, 36, 39, 41, 46, 51, 58, 67, 78
        )
        for (juz in 29 downTo 0) {
            if (chapterNumber >= juzStarts[juz]) return juz + 1
        }
        return 1
    }

    fun loadNextSurahOrJuz() {
        val s = _state.value
        // Moving to another surah/juz must not carry over a pending deep-link target
        // from the previous position; the new list always starts at ayat 1.
        clearPendingScrollForNavigation()
        if (s.juzNumber != null) {
            val nextJuz = s.juzNumber + 1
            if (nextJuz <= 30) {
                savedStateHandle.set("juzNumber", nextJuz)
                _state.update {
                    it.copy(
                        juzNumber = nextJuz,
                        verses = emptyList(),
                        currentVerseIndex = 0,
                        loadedApiPage = 0,
                        hasMore = true,
                        isLoading = true,
                        error = null
                    )
                }
                loadChapterMeta()
                loadInitial()
            }
        } else {
            val nextChapter = s.chapterNumber + 1
            if (nextChapter <= 114) {
                savedStateHandle.set("chapter", nextChapter)
                _state.update {
                    it.copy(
                        chapterNumber = nextChapter,
                        verses = emptyList(),
                        currentVerseIndex = 0,
                        loadedApiPage = 0,
                        hasMore = true,
                        isLoading = true,
                        error = null
                    )
                }
                loadChapterMeta()
                loadInitial()
            }
        }
    }

    fun loadPreviousSurahOrJuz() {
        val s = _state.value
        clearPendingScrollForNavigation()
        if (s.juzNumber != null) {
            val prevJuz = s.juzNumber - 1
            if (prevJuz >= 1) {
                savedStateHandle.set("juzNumber", prevJuz)
                _state.update {
                    it.copy(
                        juzNumber = prevJuz,
                        verses = emptyList(),
                        currentVerseIndex = 0,
                        loadedApiPage = 0,
                        hasMore = true,
                        isLoading = true,
                        error = null
                    )
                }
                loadChapterMeta()
                loadInitialForEnd()
            }
        } else {
            val prevChapter = s.chapterNumber - 1
            if (prevChapter >= 1) {
                savedStateHandle.set("chapter", prevChapter)
                _state.update {
                    it.copy(
                        chapterNumber = prevChapter,
                        verses = emptyList(),
                        currentVerseIndex = 0,
                        loadedApiPage = 0,
                        hasMore = true,
                        isLoading = true,
                        error = null
                    )
                }
                loadChapterMeta()
                loadInitialForEnd()
            }
        }
    }

    private fun clearPendingScrollForNavigation() {
        pendingScrollVerseKey = null
        initialScrollPending = false
    }

    private fun loadInitialForEnd() {
        _state.update {
            it.copy(
                isLoading = true,
                error = null,
                verses = emptyList(),
                currentVerseIndex = 0,
                loadedApiPage = 0,
                hasMore = true
            )
        }
        viewModelScope.launch {
            runCatching {
                // Load every page from 1..N so the reader has the full surah/juz in order,
                // then land on the true final ayah (not just the first 50).
                val first = fetchVersePage(page = 1, perPage = END_PAGE_SIZE)
                val totalPages = first.pagination?.totalPages ?: 1
                val all = first.verses.toMutableList()
                for (p in 2..totalPages) {
                    all += fetchVersePage(page = p, perPage = END_PAGE_SIZE).verses
                }
                all.distinctBy { it.listIdentity } to totalPages
            }.onSuccess { (allVerses, totalPages) ->
                val trans = translationStore.showTranslation.value
                val translit = translationStore.showTransliteration.value
                val tajweed = translationStore.isTajweedEnabled.value
                val arabicType = translationStore.arabicTextType.value
                val rec = translationStore.currentRecitationId()
                val tid = LocalQuranConfig.normalizeTranslationId(translationStore.currentTranslationId())
                val firstIdx = 0

                _state.update { 
                    it.copy(
                        isLoading = false,
                        verses = allVerses,
                        currentVerseIndex = firstIdx,
                        loadedApiPage = totalPages,
                        hasMore = false,
                        selectedTranslationId = tid,
                        showTranslation = trans,
                        showTransliteration = translit,
                        isTajweedEnabled = tajweed,
                        arabicTextType = arabicType,
                        selectedRecitationId = rec
                    ) 
                }
                _events.tryEmit(ReaderEvent.AnimateToPage(firstIdx))
                refreshPersonalVerseState(firstIdx)
            }.onFailure { t ->
                _state.update { it.copy(isLoading = false, error = t.toAppError()) }
            }
        }
    }
}

sealed interface ReaderEvent {
    data class AnimateToPage(val index: Int) : ReaderEvent
    data class AutoAdvanceToPage(val previousIndex: Int, val nextIndex: Int) : ReaderEvent
    data class ShowToast(val message: String, val isBookmarked: Boolean) : ReaderEvent
}
