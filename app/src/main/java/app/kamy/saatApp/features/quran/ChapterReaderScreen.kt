@file:Suppress("SpellCheckingInspection", "UNUSED_VALUE", "AssignedButNeverAccessedVariable", "UnusedAssignment")

package app.kamy.saatApp.features.quran

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import app.kamy.saatApp.domain.model.QuranReadingStyle
import app.kamy.saatApp.infrastructure.preferences.QuranPersonalStore
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.flow.distinctUntilChanged
import app.kamy.saatApp.reader.pagecurl.PageCurlState
import app.kamy.saatApp.reader.pagecurl.QuranPageCurlContainer
import app.kamy.saatApp.reader.pagecurl.LocalPageTextTap
import app.kamy.saatApp.features.quran.components.QuranReaderHeader
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import kotlinx.coroutines.launch
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.SaatPartialBottomSheet
import androidx.hilt.navigation.compose.hiltViewModel
import app.kamy.saatApp.features.share.AiShareSheet
import app.kamy.saatApp.design.components.SaatErrorState
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.ui.common.rememberErrorDisplay
import app.kamy.saatApp.domain.model.RandomAyahPayload
import app.kamy.saatApp.domain.model.QuranChapter
import app.kamy.saatApp.domain.model.displayTransliteration
import app.kamy.saatApp.domain.model.transliterationUsesHtml
import app.kamy.saatApp.domain.model.ArabicTextType
import app.kamy.saatApp.domain.model.RecitationPayload
import app.kamy.saatApp.features.today.components.TafsirSheet
import app.kamy.saatApp.ui.common.TajweedHtmlView
import app.kamy.saatApp.features.quran.tajweed.TajweedType
import app.kamy.saatApp.features.quran.tajweed.TajweedDetailProvider
import app.kamy.saatApp.design.theme.TajweedFontFamily
import androidx.compose.ui.text.font.FontStyle
import app.kamy.saatApp.ui.common.TajweedTextAlign
import app.kamy.saatApp.ui.common.TransliterationView
import app.kamy.saatApp.ui.common.toVerseTranslationPlainText
import app.kamy.saatApp.infrastructure.preferences.ReaderOnboardingStore
import app.kamy.saatApp.ui.components.CoachMarkGesture
import app.kamy.saatApp.ui.components.CoachMarkOverlay
import app.kamy.saatApp.ui.components.coachMarkTarget
import app.kamy.saatApp.ui.components.rememberCoachMarkState
import app.kamy.saatApp.ui.components.FloatingAudioBarMetrics
import app.kamy.saatApp.infrastructure.audio.AudioPlaybackState
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Snapshot of the pager position plus the paging bounds it must be interpreted against.
 * Bundling them means the flow re-emits when verses finish loading, not only when the user
 * swipes, so the ayah the reader opens on is recorded as last read too.
 */
private data class ReaderPageSnapshot(
    val page: Int,
    val isScrolling: Boolean,
    val verseCount: Int,
    val pageOffset: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterReaderScreen(
    initialVerseNumber: Int? = null,
    initialVerseKey: String? = null,
    audioBarVisible: Boolean = false,
    onBack: () -> Unit,
    onSelectSurah: (Int) -> Unit = {},
    onSelectJuz: (Int) -> Unit = {}
) {
    val vm: ChapterReaderViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val audioPlaybackState by vm.audioPlaybackState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current
    DisposableEffect(view) {
        val activity = context as? android.app.Activity
        activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val onboardingStore = remember { ReaderOnboardingStore.from(context) }
    var showScrollHint by remember { mutableStateOf(!onboardingStore.hasShownScrollHint()) }
    val coachMarkState = rememberCoachMarkState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (!onboardingStore.hasShownQuranCoachMark()) {
            kotlinx.coroutines.delay(1000)
            coachMarkState.show()
            onboardingStore.markQuranCoachMarkShown()
        }
    }

    fun dismissScrollHint() {
        if (!showScrollHint) return
        showScrollHint = false
        onboardingStore.markScrollHintShown()
    }
    val settingsVisible = remember { mutableStateOf(false) }
    var readerChromeVisible by rememberSaveable { mutableStateOf(true) }
    val verseMenuExpanded = remember { mutableStateOf(false) }
    val activeTajweedType = remember { mutableStateOf<TajweedType?>(null) }
    val showImageShareSheet = remember { mutableStateOf(false) }
    val showReaderIndexSheet = remember { mutableStateOf(false) }
    val showExitLastReadDialog = remember { mutableStateOf(false) }
    val initialSavedProgress = remember {
        app.kamy.saatApp.infrastructure.preferences.LocalReadingProgressStore.load(context)
    }
    var manuallyMarkedThisSession by remember { mutableStateOf(false) }

    // Let Android handle back unless a reader overlay needs to be dismissed first.
    val hasDismissibleOverlay = showImageShareSheet.value ||
        activeTajweedType.value != null ||
        verseMenuExpanded.value ||
        settingsVisible.value ||
        showReaderIndexSheet.value ||
        showExitLastReadDialog.value
    BackHandler(enabled = hasDismissibleOverlay) {
        when {
            showExitLastReadDialog.value -> showExitLastReadDialog.value = false
            showImageShareSheet.value -> showImageShareSheet.value = false
            activeTajweedType.value != null -> activeTajweedType.value = null
            verseMenuExpanded.value -> verseMenuExpanded.value = false
            settingsVisible.value -> settingsVisible.value = false
            showReaderIndexSheet.value -> showReaderIndexSheet.value = false
        }
    }

    val s = state
    val verseCount = s.verses.size
    val showPreviousTransition = (
        (s.juzNumber != null && s.juzNumber > 1) ||
        (s.juzNumber == null && s.chapterNumber > 1)
    )
    val showNextTransition = !s.hasMore && verseCount > 0 && (
        (s.juzNumber != null && s.juzNumber < 30) ||
        (s.juzNumber == null && s.chapterNumber < 114)
    )
    val pageOffset = if (showPreviousTransition) 1 else 0
    val totalPageCount = verseCount + pageOffset + (if (showNextTransition) 1 else 0)

    val currentChapterKey = "${s.chapterNumber}_${s.juzNumber}"
    val originChapterNumber = remember { s.chapterNumber }
    val originJuzNumber = remember { s.juzNumber }
    val isOriginChapter = s.chapterNumber == originChapterNumber && s.juzNumber == originJuzNumber

    val defaultInitialVerseIdx = remember(currentChapterKey) {
        if (!isOriginChapter) {
            0
        } else {
            when {
                !initialVerseKey.isNullOrBlank() -> {
                    val verseNum = initialVerseKey.substringAfterLast(':').toIntOrNull()
                    if (verseNum != null && verseNum > 0) verseNum - 1 else 0
                }
                initialVerseNumber != null && initialVerseNumber > 0 -> initialVerseNumber - 1
                else -> 0
            }
        }
    }
    val calculatedInitialPage = pageOffset + defaultInitialVerseIdx

    var pagerPage by remember { mutableIntStateOf(calculatedInitialPage) }
    var pendingChapterTransition by remember { mutableIntStateOf(0) }

    val currentVerseIndex = if (s.readingStyle == QuranReadingStyle.SCROLL) s.currentVerseIndex.coerceIn(0, (verseCount - 1).coerceAtLeast(0))
        else (pagerPage - pageOffset).coerceIn(0, (verseCount - 1).coerceAtLeast(0))
    val currentVerse = s.verses.getOrNull(currentVerseIndex)
    val scrollListState = rememberLazyListState()
    // Scroll mode: the header follows the ayah that is most visible, not the pager page.
    val scrollVerseIdx by remember(s.verses.size) {
        derivedStateOf { scrollListState.dominantVerseIndex(s.verses.size) }
    }
    val titleVerse = if (s.readingStyle == QuranReadingStyle.SCROLL) {
        scrollVerseIdx?.let { s.verses.getOrNull(it) } ?: currentVerse
    } else currentVerse
    val surahTitle = when {
        state.juzNumber != null -> {
            val chapterNum = titleVerse?.chapterNumber
            state.chapterLookup[chapterNum]
                ?: chapterNum?.let { stringResource(R.string.surah_number, it) }
                ?: state.chapterDisplayName.orEmpty()
        }
        else -> state.chapterDisplayName ?: stringResource(R.string.surah_number, state.chapterNumber)
    }
    val loadErrorDisplay = state.error.rememberErrorDisplay(R.string.verses_load_failed)
    val latestVerseCount by rememberUpdatedState(verseCount)
    val latestPageOffset by rememberUpdatedState(pageOffset)
    val latestTotalPageCount by rememberUpdatedState(totalPageCount)

    LaunchedEffect(
        pendingChapterTransition,
        state.chapterNumber,
        state.juzNumber,
        state.isLoading,
        verseCount,
        pageOffset
    ) {
        if (pendingChapterTransition == 0 || state.isLoading || state.verses.isEmpty()) {
            return@LaunchedEffect
        }
        val targetPage = if (pendingChapterTransition > 0) {
            pageOffset
        } else {
            pageOffset + state.verses.lastIndex
        }
        pagerPage = targetPage.coerceIn(0, (totalPageCount - 1).coerceAtLeast(0))
        pendingChapterTransition = 0
    }

    LaunchedEffect(s.readingStyle, s.chapterNumber, s.juzNumber, s.verses.firstOrNull()?.verseKey) {
        if (s.readingStyle == QuranReadingStyle.PAGER && s.verses.isNotEmpty()) {
            pagerPage = (s.currentVerseIndex + pageOffset).coerceIn(0, (totalPageCount - 1).coerceAtLeast(0))
        }
    }
    var pendingAudioAdvanceIndex by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(pagerPage, verseCount, pageOffset, s.readingStyle) {
        if (s.readingStyle != QuranReadingStyle.PAGER) return@LaunchedEffect
        val index = pagerPage - pageOffset
        if (index in 0 until verseCount) {
            val fromAudio = pendingAudioAdvanceIndex == index
            if (fromAudio) pendingAudioAdvanceIndex = null
            vm.onPageSettled(index)
            vm.onPageChanged(index, fromAudio = fromAudio)
            vm.loadMoreIfNeeded(index)
        }
    }

    LaunchedEffect(showScrollHint) {
        if (showScrollHint) {
            kotlinx.coroutines.delay(6500)
            dismissScrollHint()
        }
    }

    LaunchedEffect(verseCount, pageOffset) {
        if (verseCount == 0) return@LaunchedEffect
        val lastIndex = verseCount - 1 + pageOffset
        if (pagerPage > lastIndex) {
            pagerPage = lastIndex
        }
    }

    LaunchedEffect(pagerPage) {
        verseMenuExpanded.value = false
    }

    LaunchedEffect(vm) {
        vm.events.collect { event ->
            when (event) {
                is ReaderEvent.AnimateToPage -> {
                    val verses = vm.state.value.verses
                    val target = event.index + latestPageOffset
                    if (event.index in verses.indices && target in 0 until latestTotalPageCount) {
                        scope.launch {
                            runCatching { run { pagerPage = target } }
                        }
                    }
                }
                is ReaderEvent.AutoAdvanceToPage -> {
                    val verses = vm.state.value.verses
                    val target = event.nextIndex + latestPageOffset
                    if (event.nextIndex in verses.indices && target in 0 until latestTotalPageCount) {
                        // Follow the audio only while the pager is still near the ayah that just
                        // finished, so a user who has browsed elsewhere is not yanked away.
                        val previousPage = event.previousIndex + latestPageOffset
                        if (kotlin.math.abs(pagerPage - previousPage) <= 1) {
                            scope.launch {
                                runCatching {
                                    pendingAudioAdvanceIndex = event.nextIndex
                                    pagerPage = target
                                }
                            }
                        }
                    }
                }
                is ReaderEvent.ShowToast -> {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = androidx.compose.material3.SnackbarDuration.Short
                        )
                    }
                }
            }
        }
    }

    val scrollAnchor = remember { ScrollTapTracker() }
    var lastSyncedVerseIndex by remember { mutableStateOf<Int?>(null) }

    // Reset scroll to the top (header, then ayat 1) once a NEW surah/juz list has actually been
    // loaded. Keyed on the first verse key so it fires after the list is composed again,
    // not while the previous list is being cleared (which made the reset get lost).
    val firstLoadedVerseKey = state.verses.firstOrNull()?.verseKey
    LaunchedEffect(firstLoadedVerseKey) {
        if (state.readingStyle == QuranReadingStyle.SCROLL && firstLoadedVerseKey != null) {
            scrollAnchor.reported = null
            lastSyncedVerseIndex = if (state.currentVerseIndex == 0) 0 else null
            scrollListState.scrollToItem(0)
        }
    }

    // Re-sync scroll position when switching into SCROLL mode.
    LaunchedEffect(state.readingStyle) {
        if (state.readingStyle == QuranReadingStyle.SCROLL) {
            lastSyncedVerseIndex = null
        }
    }

    // Sync scroll list only when target verse index actually changes (e.g. from bookmark, last read,
    // or switching mode), NOT when pagination appends more verses to the list.
    LaunchedEffect(state.currentVerseIndex, state.verses.size, state.readingStyle) {
        if (state.readingStyle != QuranReadingStyle.SCROLL || state.verses.isEmpty()) return@LaunchedEffect
        val targetVerseIdx = state.currentVerseIndex
        // Index that came from the user's own scrolling/tap must not pull the list back.
        if (targetVerseIdx == scrollAnchor.reported) {
            lastSyncedVerseIndex = targetVerseIdx
            return@LaunchedEffect
        }
        // Already synced for this verse index; pagination (verses.size growing) must not reset scroll.
        if (lastSyncedVerseIndex == targetVerseIdx) return@LaunchedEffect
        if (targetVerseIdx !in state.verses.indices) return@LaunchedEffect

        lastSyncedVerseIndex = targetVerseIdx
        val targetIndex = (targetVerseIdx + 1).coerceIn(0, state.verses.size)
        if (kotlin.math.abs(scrollListState.firstVisibleItemIndex - targetIndex) > 1) {
            scrollListState.scrollToItem(targetIndex)
        }
    }

    // Auto-scroll in scroll mode when audio plays and advances
    val playingVerseKey = state.currentlyPlayingVerseKey
    LaunchedEffect(playingVerseKey) {
        if (state.readingStyle == QuranReadingStyle.SCROLL && !playingVerseKey.isNullOrBlank() && state.verses.isNotEmpty()) {
            val idx = state.verses.indexOfFirst { it.verseKey == playingVerseKey }
            if (idx >= 0) {
                val targetIndex = idx + 1
                if (kotlin.math.abs(scrollListState.firstVisibleItemIndex - targetIndex) > 1) {
                    runCatching { scrollListState.animateScrollToItem(targetIndex) }
                }
            }
        }
    }

    // Scroll mode: keep fetching the next page of verses as the user nears the end of the list.
    // Without this, a juz/surah stops at the first 50 verses (the pager calls this separately).
    LaunchedEffect(scrollListState, state.readingStyle) {
        if (state.readingStyle != QuranReadingStyle.SCROLL) return@LaunchedEffect
        snapshotFlow { scrollListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .distinctUntilChanged()
            .collect { lastIdx ->
                if (lastIdx != null) vm.loadMoreIfNeeded(lastIdx - 1)
            }
    }


    LaunchedEffect(playingVerseKey, verseCount, s.readingStyle) {
        if (s.readingStyle != QuranReadingStyle.PAGER) return@LaunchedEffect
        if (playingVerseKey.isNullOrBlank() || verseCount == 0) return@LaunchedEffect
        val idx = state.verses.indexOfFirst { it.verseKey == playingVerseKey }
        if (idx < 0) return@LaunchedEffect
        val target = idx + pageOffset
        if (target !in 0 until totalPageCount || pagerPage == target) return@LaunchedEffect
        // Only pull the view along if the user has not deliberately browsed away.
        if (kotlin.math.abs(pagerPage - target) > 1) return@LaunchedEffect
        runCatching { run { pagerPage = target } }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SaatColors.ScreenBackground)
    ) {
        if (state.isLoading && state.verses.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = SaatColors.DeepEmerald
                )
            }
        } else if (state.error != null && state.verses.isEmpty() && loadErrorDisplay != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                SaatErrorState(
                    display = loadErrorDisplay,
                    onRetry = { vm.loadInitial() }
                )
            }
        } else if (state.verses.isNotEmpty()) {
            if (state.readingStyle == QuranReadingStyle.SCROLL) {
                ContinuousScrollReader(
                    state = state,
                    listState = scrollListState,
                    audioBarVisible = audioBarVisible,
                    audioPlaybackState = audioPlaybackState,
                    onPlay = vm::onTapAyah,
                    onBookmark = vm::toggleBookmark,
                    onTafsir = vm::openTafsir,
                    onAiShare = vm::openAiShare,
                    onSetLastRead = { idx ->
                        scrollAnchor.reported = idx
                        vm.markLastReadFromTap(idx)
                    },
                    onTajweedClick = { activeTajweedType.value = it },
                    onLoadPrevious = vm::loadPreviousSurahOrJuz,
                    onLoadNext = vm::loadNextSurahOrJuz
                )
            } else {
                QuranPageCurlContainer(
                    state = PageCurlState(pagerPage.coerceIn(0, (totalPageCount - 1).coerceAtLeast(0)),
                        totalPageCount.coerceAtLeast(1), isRtl = true),
                    renderKey = listOf(state.chapterNumber, state.juzNumber, state.verses, state.fontScale,
                        state.showTranslation, state.showTransliteration, state.selectedTranslationId,
                        state.isTajweedEnabled, state.arabicTextType, state.personalDataRevision),
                    modifier = Modifier.fillMaxSize(),
                    onPageTurn = { pagerPage = it },
                    onToggleToolbar = { readerChromeVisible = !readerChromeVisible }
                ) { pageIndex ->
                    when {
                        showPreviousTransition && pageIndex == 0 -> {
                            val prevChapterNum = (state.chapterNumber - 1).coerceAtLeast(1)
                            val prevSurahName = state.chapterLookup[prevChapterNum]
                            PreviousSurahTransitionPage(
                                currentSurahName = state.chapterDisplayName,
                                prevSurahName = prevSurahName,
                                isJuz = state.juzNumber != null,
                                currentJuzNumber = state.juzNumber,
                                onTriggerTransition = {
                                    pendingChapterTransition = -1
                                    vm.loadPreviousSurahOrJuz()
                                }
                            )
                        }
                        showNextTransition && pageIndex == (verseCount + pageOffset) -> {
                            val nextChapterNum = state.chapterNumber + 1
                            val nextSurahName = state.chapterLookup[nextChapterNum]
                            NextSurahTransitionPage(
                                currentSurahName = state.chapterDisplayName,
                                nextSurahName = nextSurahName,
                                isJuz = state.juzNumber != null,
                                currentJuzNumber = state.juzNumber,
                                onTriggerTransition = {
                                    pendingChapterTransition = 1
                                    vm.loadNextSurahOrJuz()
                                }
                            )
                        }
                        else -> {
                            val verseIdx = pageIndex - pageOffset
                            val verse = state.verses.getOrNull(verseIdx) ?: return@QuranPageCurlContainer
                            SaatAyahPage(
                                verse = verse,
                                fontScale = state.fontScale,
                                showTranslation = state.showTranslation,
                                showTransliteration = state.showTransliteration,
                                translationId = state.selectedTranslationId,
                                isTajweedEnabled = state.isTajweedEnabled,
                                arabicTextType = state.arabicTextType,
                                audioBarVisible = audioBarVisible,
                                personalDataRevision = state.personalDataRevision,
                                showBismillahPre = verseIdx == 0 && state.bismillahPre,
                                audioPlaybackState = audioPlaybackState,
                                onContentScroll = if (verseIdx == 0) ::dismissScrollHint else null,
                                onTajweedClick = { activeTajweedType.value = it },
                                modifier = if (verseIdx == 0) {
                                    Modifier.coachMarkTarget(
                                        state = coachMarkState,
                                        step = 3,
                                        titleRes = R.string.coach_mark_quran_swipe_title,
                                        descriptionRes = R.string.coach_mark_quran_swipe_desc,
                                        gesture = CoachMarkGesture.SWIPE_HORIZONTAL
                                    )
                                } else Modifier
                            )
                        }
                    }
                }
            }
        }

        val ayahLabel = if (state.juzNumber != null) {
            val verseLabel = titleVerse?.displayVerseReference?.let { ref ->
                stringResource(R.string.verse_key_label, ref)
            } ?: titleVerse?.resolvedVerseNumber?.let { num ->
                stringResource(R.string.verse_number, num)
            } ?: stringResource(R.string.verse_label, "—")
            listOfNotNull(
                verseLabel,
                state.juzNumber?.let { stringResource(R.string.juz_number, it) }
            ).joinToString(" · ")
        } else {
            titleVerse?.resolvedVerseNumber?.let { num ->
                stringResource(R.string.verse_number, num)
            } ?: titleVerse?.displayVerseReference?.let { ref ->
                stringResource(R.string.verse_key_label, ref)
            } ?: stringResource(R.string.verse_label, "—")
        }
        val requestExit: () -> Unit = {
            val verseNum = titleVerse?.resolvedVerseNumber
                ?: (currentVerseIndex + 1).takeIf { state.verses.isNotEmpty() }
                ?: 0
            val sameAsInitial = initialSavedProgress != null &&
                initialSavedProgress.chapterNumber == state.chapterNumber &&
                initialSavedProgress.verseNumber == verseNum
            val alreadyMarked = manuallyMarkedThisSession || sameAsInitial
            if (app.kamy.saatApp.features.reader.shouldPromptLastReadOnExit(
                    askEnabled = onboardingStore.shouldAskLastReadOnExit(),
                    chapterNumber = state.chapterNumber,
                    verseNumber = verseNum,
                    alreadyMarkedSameVerse = alreadyMarked
                )
            ) {
                showExitLastReadDialog.value = true
            } else {
                onBack()
            }
        }
        BackHandler(enabled = !hasDismissibleOverlay) {
            requestExit()
        }
        if (showExitLastReadDialog.value) {
            val verseNum = titleVerse?.resolvedVerseNumber
                ?: (currentVerseIndex + 1).coerceAtLeast(1)
            app.kamy.saatApp.features.reader.ExitLastReadDialog(
                surahTitle = surahTitle,
                verseNumber = verseNum,
                onMarkAndExit = {
                    manuallyMarkedThisSession = true
                    app.kamy.saatApp.infrastructure.preferences.LocalReadingProgressStore.save(
                        context,
                        state.chapterNumber,
                        verseNum
                    )
                    app.kamy.saatApp.infrastructure.widget.ReadingStreakWidgetProvider.update(context)
                    showExitLastReadDialog.value = false
                    onBack()
                },
                onSkipAndExit = {
                    showExitLastReadDialog.value = false
                    onBack()
                },
                onNeverAskAgain = {
                    onboardingStore.setAskLastReadOnExit(false)
                    showExitLastReadDialog.value = false
                    onBack()
                },
                onDismiss = { showExitLastReadDialog.value = false }
            )
        }
        if (readerChromeVisible || state.readingStyle == QuranReadingStyle.SCROLL) QuranReaderHeader(
            title = surahTitle,
            subtitle = ayahLabel,
            onBack = requestExit,
            modifier = Modifier.align(Alignment.TopCenter),
            onTitleClick = { showReaderIndexSheet.value = true },
            titleActionDescription = stringResource(
                if (state.juzNumber != null) R.string.reader_select_juz else R.string.reader_select_surah
            )
        ) {
            if (state.readingStyle == QuranReadingStyle.SCROLL) {
                IconButton(onClick = { settingsVisible.value = true }) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SaatColors.DeepEmerald.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aa",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaatColors.DeepEmerald
                        )
                    }
                }
            } else {
                IconButton(
                    onClick = { vm.toggleBookmark(currentVerseIndex) },
                    modifier = Modifier.coachMarkTarget(
                        state = coachMarkState,
                        step = 2,
                        titleRes = R.string.coach_mark_quran_bookmark_title,
                        descriptionRes = R.string.coach_mark_quran_bookmark_desc,
                        gesture = CoachMarkGesture.TAP
                    )
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_bookmark_custom),
                        contentDescription = stringResource(
                            if (state.currentVerseBookmarked) R.string.remove_bookmark else R.string.bookmark
                        ),
                        tint = if (state.currentVerseBookmarked) SaatColors.DeepEmerald else SaatColors.Slate900,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        val showBottomFloatingBar = (readerChromeVisible || state.readingStyle == QuranReadingStyle.SCROLL) &&
            (state.readingStyle != QuranReadingStyle.SCROLL || audioPlaybackState.currentUrl != null)
        if (showBottomFloatingBar) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                SaatColors.ScreenBackground.copy(alpha = 0.35f),
                                SaatColors.ScreenBackground.copy(alpha = 0.85f),
                                SaatColors.ScreenBackground.copy(alpha = 0.96f),
                                SaatColors.ScreenBackground
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 28.dp,
                        bottom = 24.dp
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = if (state.readingStyle == QuranReadingStyle.SCROLL) Arrangement.Center else Arrangement.SpaceBetween
                ) {
                    if (state.readingStyle != QuranReadingStyle.SCROLL) {
                        // Left Action: Menu Book / Actions popup
                        Column(
                            horizontalAlignment = Alignment.Start
                ) {
                    if (state.verses.isNotEmpty()) {
                        ReaderVerseActionsMenu(
                            expanded = verseMenuExpanded.value,
                            onToggle = { verseMenuExpanded.value = !verseMenuExpanded.value },
                            bookmarked = state.currentVerseBookmarked,
                            onListen = {
                                verseMenuExpanded.value = false
                                vm.onTapAyah(currentVerseIndex)
                            },
                            showTafsir = LocalQuranConfig.supportsTafsir(state.selectedTranslationId),
                            onBookmark = {
                                verseMenuExpanded.value = false
                                vm.toggleBookmark(currentVerseIndex)
                            },
                            onAiShare = {
                                verseMenuExpanded.value = false
                                vm.openAiShare(currentVerseIndex)
                            },
                            onShareImage = {
                                verseMenuExpanded.value = false
                                showImageShareSheet.value = true
                            },
                            onTafsir = {
                                verseMenuExpanded.value = false
                                currentVerse?.verseKey?.let(vm::openTafsir)
                            }
                        )
                    }

                    Surface(
                        onClick = { verseMenuExpanded.value = !verseMenuExpanded.value },
                        shape = CircleShape,
                        color = SaatColors.LastReadBg.copy(alpha = .65f),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(48.dp)
                            .coachMarkTarget(
                                state = coachMarkState,
                                step = 0,
                                titleRes = R.string.coach_mark_quran_menu_title,
                                descriptionRes = R.string.coach_mark_quran_menu_desc,
                                gesture = CoachMarkGesture.TAP
                            )
                            .shadow(
                                elevation = 6.dp,
                                shape = CircleShape,
                                ambientColor = Color.Black.copy(alpha = 0.08f),
                                spotColor = Color.Black.copy(alpha = 0.06f)
                            )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_tafsir),
                                contentDescription = stringResource(R.string.coach_mark_quran_menu_title),
                                tint = if (verseMenuExpanded.value) SaatColors.DeepEmerald else SaatColors.Slate800,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

                if (state.readingStyle != QuranReadingStyle.SCROLL &&
                    audioPlaybackState.currentUrl == null && currentVerse != null) {
                    Surface(
                        onClick = {
                            verseMenuExpanded.value = false
                            vm.onTapAyah(currentVerseIndex)
                        },
                        shape = RoundedCornerShape(50),
                        color = SaatColors.DeepEmerald,
                        shadowElevation = 4.dp,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(21.dp))
                            Text(stringResource(R.string.reader_play_verse), color = Color.White,
                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }

                // Center Action: Audio Playback Capsule
                AnimatedVisibility(
                    visible = audioPlaybackState.currentUrl != null,
                    enter = fadeIn() + expandHorizontally() + scaleIn(),
                    exit = fadeOut() + shrinkHorizontally() + scaleOut(),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        shadowElevation = 0.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .height(48.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(50),
                                ambientColor = Color.Black.copy(alpha = 0.15f),
                                spotColor = Color.Black.copy(alpha = 0.12f)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 5.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            // Custom Play / Pause Circle
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SaatColors.DeepEmerald)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { vm.toggleAudioPlay(currentVerseIndex) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(
                                        if (audioPlaybackState.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                                    ),
                                    contentDescription = if (audioPlaybackState.isPlaying) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Audio Info (Surah, Ayah, Reciter) & Progress
                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(end = 2.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                val surahTitle = audioPlaybackState.trackTitle.ifBlank {
                                    state.chapterDisplayName ?: "Surah ${state.chapterNumber}"
                                }
                                val ayahNum = audioPlaybackState.ayahNumber ?: currentVerse?.resolvedVerseNumber
                                val ayahLabel = if (ayahNum != null && ayahNum > 0) "Ayat $ayahNum" else audioPlaybackState.trackSubtitle
                                val reciterName = audioPlaybackState.reciterName.ifBlank {
                                    state.recitations.firstOrNull { it.identifiableId == state.selectedRecitationId }?.displayName ?: ""
                                }

                                val juzLabel = audioPlaybackState.juzNumber?.let { stringResource(R.string.juz_number, it) }
                                Text(
                                    text = listOfNotNull(juzLabel, surahTitle, ayahLabel).joinToString(" · "),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SaatColors.Slate900,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                if (reciterName.isNotBlank()) {
                                    Text(
                                        text = reciterName,
                                        fontSize = 10.sp,
                                        color = SaatColors.Slate500,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { audioPlaybackState.progress.coerceIn(0f, 1f) },
                                    color = SaatColors.DeepEmerald,
                                    trackColor = SaatColors.SoftGrey.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .width(60.dp)
                                        .height(2.dp)
                                        .clip(CircleShape)
                                    )
                            }

                            // Close / Stop Button
                            IconButton(
                                onClick = { vm.stopAudio() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Stop",
                                    tint = SaatColors.Slate500,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                if (state.readingStyle != QuranReadingStyle.SCROLL) {
                    // Right Action: "Aa" (Reading Settings Liquid Glass)
                    Surface(
                        onClick = { settingsVisible.value = true },
                        shape = CircleShape,
                        color = SaatColors.LastReadBg.copy(alpha = .65f),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(48.dp)
                            .coachMarkTarget(
                                state = coachMarkState,
                                step = 1,
                                titleRes = R.string.coach_mark_quran_settings_title,
                                descriptionRes = R.string.coach_mark_quran_settings_desc,
                                gesture = CoachMarkGesture.TAP
                            )
                            .shadow(
                                elevation = 6.dp,
                                shape = CircleShape,
                                ambientColor = Color.Black.copy(alpha = 0.08f),
                                spotColor = Color.Black.copy(alpha = 0.06f)
                            )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Aa",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SaatColors.Slate800
                            )
                        }
                    }
                }
            }
        }
    }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (audioBarVisible) 110.dp else 68.dp, start = 20.dp, end = 20.dp)
        ) { snackbarData ->
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 0.dp,
                tonalElevation = 0.dp,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.95f)),
                modifier = Modifier
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = Color.Black.copy(alpha = 0.08f),
                        spotColor = Color.Black.copy(alpha = 0.06f)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    SaatColors.DeepEmerald.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.92f)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(SaatColors.DeepEmerald.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bookmark_custom),
                            contentDescription = null,
                            tint = SaatColors.Accent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = snackbarData.visuals.message,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = SaatColors.Slate900
                    )
                }
            }
        }

        if (showScrollHint && state.verses.isNotEmpty()) {
            ReaderScrollHint(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (audioBarVisible) 132.dp else 96.dp),
                onDismiss = ::dismissScrollHint
            )
        }
    }

    if (showReaderIndexSheet.value) {
        ReaderIndexBottomSheet(
            isJuzMode = state.juzNumber != null,
            chapters = state.availableChapters,
            currentSurahNumber = titleVerse?.chapterNumber ?: state.chapterNumber,
            currentJuzNumber = state.juzNumber,
            onSelectSurah = { chapter ->
                showReaderIndexSheet.value = false
                onSelectSurah(chapter)
            },
            onSelectJuz = { juz ->
                showReaderIndexSheet.value = false
                onSelectJuz(juz)
            },
            onDismiss = { showReaderIndexSheet.value = false }
        )
    }

    if (settingsVisible.value) {
        ReaderSettingsSheet(
            state = state,
            ambienceState = audioPlaybackState.ambienceState,
            onDismiss = { settingsVisible.value = false },
            onFontScaleChange = vm::setFontScale,
            onToggleTranslation = vm::toggleTranslation,
            onToggleTransliteration = vm::toggleTransliteration,
            onToggleTajweed = vm::toggleTajweed,
            onSelectRecitation = vm::selectRecitation,
            onSetPlaybackMode = vm::setPlaybackMode,
            onArabicTextTypeChange = vm::setArabicTextType,
            onReadingStyleChange = vm::setReadingStyle,
            onSelectAmbienceLayerVolume = vm::setAmbienceLayerVolume,
            onSelectAmbiencePreset = vm::applyAmbiencePreset,
            onClearAmbience = vm::clearAmbience
        )
    }

    activeTajweedType.value?.let { type ->
        TajweedInfoSheet(
            type = type,
            onDismiss = { activeTajweedType.value = null }
        )
    }

    val activeVerseReference = remember(state.activeAyahKey, state.verses, state.chapterDisplayName) {
        state.activeAyahKey?.let { key ->
            state.verses.find { it.verseKey == key }?.referenceLabel(state.chapterDisplayName)
        }.orEmpty().ifEmpty { state.activeAyahKey.orEmpty() }
    }

    TafsirSheet(
        isVisible = state.tafsirVisible,
        isLoading = state.tafsirLoading,
        tafsir = state.tafsir,
        verseReference = activeVerseReference,
        selectedSource = state.selectedTafsirSource,
        error = state.tafsirError,
        onDismiss = { vm.dismissTafsir() },
        onReload = { vm.reloadTafsir() },
        onSelectSource = { vm.selectTafsirSource(it) }
    )

    AiShareSheet(
        visible = state.aiShareVisible,
        loading = state.aiShareLoading,
        draft = state.aiShareDraft,
        error = state.aiShareError,
        onDismiss = { vm.dismissAiShare() },
        onDraftChange = vm::updateAiShareDraft,
        onRegenerate = vm::regenerateAiShare,
        onShare = { draft: String ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, draft)
            }
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_reflection)))
        }
    )

    if (showImageShareSheet.value) {
        currentVerse?.let { verse ->
            app.kamy.saatApp.features.share.AyahImageShareSheet(
                verse = verse,
                surahName = surahTitle,
                onDismiss = { showImageShareSheet.value = false },
                onShare = { template ->
                    app.kamy.saatApp.features.share.AyahImageShare.shareAyahAsImage(
                        context = context,
                        verse = verse,
                        surahName = surahTitle,
                        template = template
                    )
                    showImageShareSheet.value = false
                }
            )
        }
    }
    CoachMarkOverlay(state = coachMarkState, onDismiss = { coachMarkState.skip() })
}

@Composable
private fun SaatAyahPage(
    verse: RandomAyahPayload,
    fontScale: Float,
    showTranslation: Boolean,
    showTransliteration: Boolean,
    translationId: Int,
    isTajweedEnabled: Boolean,
    arabicTextType: ArabicTextType,
    audioBarVisible: Boolean,
    personalDataRevision: Int,
    showBismillahPre: Boolean,
    audioPlaybackState: AudioPlaybackState? = null,
    onContentScroll: (() -> Unit)? = null,
    onTajweedClick: (TajweedType) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val contentTopPadding = statusBarTop + 68.dp
    val contentBottomPadding = if (audioBarVisible) 160.dp else 110.dp
    val scrollState = rememberScrollState()

    LaunchedEffect(scrollState, onContentScroll) {
        if (onContentScroll == null) return@LaunchedEffect
        snapshotFlow { scrollState.value }
            .collect { offset ->
                if (offset > 12) onContentScroll()
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SaatColors.ReaderPage),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(modifier)
                .verticalScroll(state = scrollState)
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = contentTopPadding,
                    bottom = contentBottomPadding
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    VersePersonalBadges(verseKey = verse.verseKey, personalDataRevision = personalDataRevision,
                        modifier = Modifier.padding(bottom = 2.dp))
                }
            }
            if (showBismillahPre) {
                Text(
                    text = "﷽",
                    fontSize = (38 * fontScale).sp,
                    color = SaatColors.ReaderInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                )
            }
            val textToRender = if (arabicTextType == ArabicTextType.INDOPAK) (verse.textIndopak ?: verse.textUthmani) else verse.textUthmani
                    val isPlayingThisVerse = audioPlaybackState != null && audioPlaybackState.trackSubtitle == verse.verseKey && audioPlaybackState.currentUrl != null
                    val (words, weights, totalWeight) = remember(textToRender) {
                        val parsedWords = textToRender?.split("\\s+".toRegex())
                            ?.filter { it.isNotBlank() }
                            ?.map { word ->
                                word.replace("""^[﴿\(]?\d+[﴾\)]?""".toRegex(), "").trim()
                            }
                            ?.filter { it.isNotBlank() } ?: emptyList()

                        val parsedWeights = parsedWords.mapIndexed { index, word ->
                            var weight = word.length.toFloat().coerceAtLeast(1f)
                            // Madd (long vowels) & Tajweed extensions
                            if (word.contains('ٓ') || word.contains('ۤ') || word.contains('ۧ') || word.contains('ۨ') || word.contains('\u0653') || word.contains('\u06E4')) {
                                weight += 8.0f
                            }
                            // Shaddah & Ghunnah
                            if (word.contains('ّ') || word.contains('\u0651')) {
                                if (word.contains('ن') || word.contains('م')) {
                                    weight += 4.0f
                                } else {
                                    weight += 2.0f
                                }
                            }
                            // Pause / Waqf signs (ۘ, ۚ, ۖ, ۗ, ۬, ۥ, ۙ)
                            if (word.contains('ۘ') || word.contains('ۚ') || word.contains('ۖ') || word.contains('ۗ') || word.contains('۬') || word.contains('ۥ') || word.contains('ۙ')) {
                                weight += 6.0f
                            }
                            if (index == parsedWords.lastIndex && parsedWords.size > 1) {
                                weight *= 1.25f
                            }
                            weight
                        }
                        Triple(parsedWords, parsedWeights, parsedWeights.sum().coerceAtLeast(1f))
                    }

                    val activeWordIndex by remember(
                        isPlayingThisVerse,
                        audioPlaybackState?.currentPositionMs,
                        audioPlaybackState?.durationMs,
                        audioPlaybackState?.progress,
                        words,
                        weights,
                        totalWeight
                    ) {
                        derivedStateOf {
                            if (!isPlayingThisVerse || words.isEmpty()) {
                                null
                            } else {
                                val dur = audioPlaybackState?.durationMs ?: 0L
                                val pos = audioPlaybackState?.currentPositionMs ?: 0L
                                val rawProg = if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else (audioPlaybackState?.progress ?: 0f).coerceIn(0f, 1f)

                                // Normalize progress to trim leading (~3%) and trailing (~5%) audio padding/silence
                                val leadPaddingRatio = 0.03f
                                val trailPaddingRatio = 0.05f
                                val prog = ((rawProg - leadPaddingRatio) / (1f - leadPaddingRatio - trailPaddingRatio)).coerceIn(0f, 1f)

                                val targetWeight = prog * totalWeight
                                var accum = 0f
                                var foundIndex = 0
                                for (i in words.indices) {
                                    accum += weights[i]
                                    if (targetWeight <= accum) {
                                        foundIndex = i
                                        break
                                    }
                                    foundIndex = i
                                }
                                foundIndex
                            }
                        }
                    }
                    TajweedHtmlView(
                        textUthmani = textToRender ?: "",
                        textColor = SaatColors.ReaderInk,
                        onTextTap = LocalPageTextTap.current,
                        ayahNumber = verse.resolvedVerseNumber,
                        fontSizeSp = (30 * fontScale).toInt(),
                        compact = true,
                        textAlign = TajweedTextAlign.Justify,
                        isTajweedEnabled = isTajweedEnabled,
                        activeWordIndex = activeWordIndex,
                        onTajweedClick = onTajweedClick,
                        modifier = Modifier.fillMaxWidth()
                    )
            if (showTransliteration) {
                verse.displayTransliteration(translationId)?.let { transliteration ->
                    Text(
                        text = transliteration,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = (22 * fontScale).sp,
                            fontSize = (15 * fontScale).sp
                        ),
                        color = SaatColors.ReaderInk,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )
                }
            }
            if (showTranslation) {
                verse.translations?.firstOrNull()?.text?.let { translation ->
                    val clean = translation.toVerseTranslationPlainText()
                    if (clean.isNotEmpty()) {
                        Text(
                            text = clean,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = (24 * fontScale).sp,
                                fontSize = (15 * fontScale).sp
                            ),
                            color = SaatColors.ReaderInk,
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderVerseActionsMenu(
    expanded: Boolean,
    onToggle: () -> Unit,
    bookmarked: Boolean,
    modifier: Modifier = Modifier,
    showTafsir: Boolean = true,
    onListen: () -> Unit,
    onBookmark: () -> Unit,
    onAiShare: () -> Unit,
    onShareImage: () -> Unit,
    onTafsir: () -> Unit
) {
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            ReaderActionPill(
                icon = { Icon(Icons.Default.PlayArrow, null, tint = SaatColors.Accent, modifier = Modifier.size(17.dp)) },
                label = stringResource(R.string.play),
                accent = SaatColors.DeepEmerald,
                onClick = onListen
            )
            if (showTafsir) {
                ReaderActionPill(
                    icon = {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(R.drawable.ic_tafsir),
                            contentDescription = null,
                            tint = SaatColors.Accent,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    label = stringResource(R.string.tafsir),
                    accent = SaatColors.DeepEmerald,
                    onClick = onTafsir
                )
            }
            ReaderActionPill(
                icon = {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_ai),
                        contentDescription = null,
                        tint = SaatColors.GoldDeep,
                        modifier = Modifier.size(17.dp)
                    )
                },
                label = stringResource(R.string.ai_label),
                accent = SaatColors.GoldDeep,
                onClick = onAiShare
            )
            ReaderActionPill(
                icon = {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_share_custom),
                        contentDescription = null,
                        tint = SaatColors.Slate700,
                        modifier = Modifier.size(17.dp)
                    )
                },
                label = "Bagikan",
                accent = SaatColors.Slate700,
                onClick = onShareImage
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderActionPill(
    icon: @Composable () -> Unit,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = SaatColors.LastReadBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, SaatColors.SoftGrey),
        modifier = Modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(50),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.06f)
            )
    ) {
        Row(
            modifier = Modifier.padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = SaatColors.Slate800,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderSettingsSheet(
    state: ChapterReaderUiState,
    ambienceState: app.kamy.saatApp.domain.audio.LofiAmbienceState,
    onDismiss: () -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onToggleTransliteration: (Boolean) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onSelectRecitation: (Int) -> Unit,
    onSetPlaybackMode: (AyahPlaybackMode) -> Unit,
    onArabicTextTypeChange: (ArabicTextType) -> Unit,
    onReadingStyleChange: (QuranReadingStyle) -> Unit,
    onSelectAmbienceLayerVolume: (app.kamy.saatApp.domain.audio.LofiAmbienceLayer, Float) -> Unit,
    onSelectAmbiencePreset: (app.kamy.saatApp.domain.audio.LofiMoodPreset) -> Unit,
    onClearAmbience: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SaatColors.ScreenBackground,
        scrimColor = Color.Black.copy(alpha = 0.35f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(SaatColors.Slate500.copy(alpha = 0.3f))
            )
        }
    ) {
        val maxSheetHeight = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * 0.82f
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SaatColors.DeepEmerald.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aa",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.DeepEmerald
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.reading_settings),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.Slate900
                    )
                    Text(
                        text = stringResource(R.string.font_size_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = SaatColors.Slate500
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SaatColors.PureWhite)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = SaatColors.Slate700,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Section 0: Quran Reading Style (Gaya Membaca Qur'an)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SaatColors.PureWhite,
                border = BorderStroke(1.dp, SaatColors.SoftGrey),
                shadowElevation = 0.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.reading_style_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.Slate900
                    )
                    Text(
                        text = stringResource(R.string.reading_style_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = SaatColors.Slate500
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReadingStyleCard(
                            title = stringResource(R.string.reading_style_pager),
                            desc = stringResource(R.string.reading_style_pager_desc),
                            iconRes = R.drawable.ic_quran_on,
                            selected = state.readingStyle == QuranReadingStyle.PAGER,
                            onClick = { onReadingStyleChange(QuranReadingStyle.PAGER) },
                            modifier = Modifier.weight(1f)
                        )
                        ReadingStyleCard(
                            title = stringResource(R.string.reading_style_scroll),
                            desc = stringResource(R.string.reading_style_scroll_desc),
                            iconRes = R.drawable.ic_tafsir,
                            selected = state.readingStyle == QuranReadingStyle.SCROLL,
                            onClick = { onReadingStyleChange(QuranReadingStyle.SCROLL) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Section 1: Font Size & Live Arabic Preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SaatColors.PureWhite,
                border = BorderStroke(1.dp, SaatColors.SoftGrey),
                shadowElevation = 0.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.text_size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.Slate900
                    )

                    // Live Preview Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SaatColors.ScreenBackground)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontSize = (24 * state.fontScale).sp,
                            fontWeight = FontWeight.Normal,
                            color = SaatColors.Slate900,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Slider with Small/Large A labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "A",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = SaatColors.Slate500
                        )
                        Slider(
                            value = state.fontScale,
                            onValueChange = onFontScaleChange,
                            valueRange = 0.85f..2.0f,
                            steps = 11,
                            colors = androidx.compose.material3.SliderDefaults.colors(
                                thumbColor = SaatColors.DeepEmerald,
                                activeTrackColor = SaatColors.DeepEmerald,
                                inactiveTrackColor = SaatColors.SoftGrey
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "A",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaatColors.Slate900
                        )
                    }
                }
            }

            // Section 2: Display & Content Toggles
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SaatColors.PureWhite,
                border = BorderStroke(1.dp, SaatColors.SoftGrey),
                shadowElevation = 0.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    ReaderSettingToggleItem(
                        title = stringResource(R.string.show_translation),
                        subtitle = stringResource(R.string.reader_show_translation_subtitle),
                        checked = state.showTranslation,
                        onCheckedChange = onToggleTranslation
                    )
                    Box(Modifier.fillMaxWidth().height(1.dp).background(SaatColors.SoftGrey))
                    ReaderSettingToggleItem(
                        title = stringResource(R.string.show_transliteration),
                        subtitle = stringResource(R.string.reader_show_transliteration_subtitle),
                        checked = state.showTransliteration,
                        onCheckedChange = onToggleTransliteration
                    )
                    Box(Modifier.fillMaxWidth().height(1.dp).background(SaatColors.SoftGrey))
                    ReaderSettingToggleItem(
                        title = stringResource(R.string.reader_tajweed_colors),
                        subtitle = stringResource(R.string.reader_tajweed_colors_subtitle),
                        checked = state.isTajweedEnabled,
                        onCheckedChange = onToggleTajweed
                    )
                }
            }

            // Section 3: Audio Playback & Reciter
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SaatColors.PureWhite,
                border = BorderStroke(1.dp, SaatColors.SoftGrey),
                shadowElevation = 0.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.reader_audio_tilawah),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.Slate900
                    )

                    ReaderSettingToggleItem(
                        title = stringResource(R.string.continuous_play),
                        subtitle = stringResource(R.string.reader_continuous_play_subtitle),
                        checked = state.playbackMode == AyahPlaybackMode.CONTINUOUS,
                        onCheckedChange = { enabled ->
                            onSetPlaybackMode(
                                if (enabled) AyahPlaybackMode.CONTINUOUS else AyahPlaybackMode.SINGLE
                            )
                        }
                    )

                    Box(Modifier.fillMaxWidth().height(1.dp).background(SaatColors.SoftGrey))

                    app.kamy.saatApp.ui.components.LofiAmbienceMixerSection(
                        ambienceState = ambienceState,
                        onSelectLayerVolume = onSelectAmbienceLayerVolume,
                        onSelectPreset = onSelectAmbiencePreset,
                        onClearAmbience = onClearAmbience
                    )

                    Box(Modifier.fillMaxWidth().height(1.dp).background(SaatColors.SoftGrey))

                    Text(
                        text = stringResource(R.string.reciter),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SaatColors.Slate800
                    )

                    if (state.recitations.isEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(vertical = 8.dp),
                            color = SaatColors.DeepEmerald
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.recitations.forEach { recitation ->
                                ReciterRow(
                                    recitation = recitation,
                                    selected = recitation.identifiableId == state.selectedRecitationId,
                                    onClick = { onSelectRecitation(recitation.identifiableId) }
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderIndexBottomSheet(
    isJuzMode: Boolean,
    chapters: List<QuranChapter>,
    currentSurahNumber: Int,
    currentJuzNumber: Int?,
    onSelectSurah: (Int) -> Unit,
    onSelectJuz: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember(isJuzMode) { mutableStateOf("") }
    val juzOptions = (1..30).map { number ->
        number to stringResource(R.string.juz_number, number)
    }
    val filteredChapters = chapters.filter { chapter ->
        query.isBlank() ||
            chapter.displayComplexName.contains(query, ignoreCase = true) ||
            chapter.displayTranslatedName.contains(query, ignoreCase = true) ||
            chapter.id.toString().contains(query)
    }
    val filteredJuz = juzOptions.filter { (number, title) ->
        query.isBlank() || title.contains(query, ignoreCase = true) || number.toString().contains(query)
    }
    val sheetTitle = stringResource(
        if (isJuzMode) R.string.reader_juz_list_title else R.string.reader_surah_list_title
    )
    val searchHint = stringResource(
        if (isJuzMode) R.string.reader_search_juz else R.string.reader_search_surah
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 8.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(SaatColors.Slate500.copy(alpha = 0.3f))
            )
        }
    ) {
        val maxSheetHeight =
            LocalConfiguration.current.screenHeightDp.dp * 0.82f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sheetTitle,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SaatColors.Slate900
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = SaatColors.Slate700
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(searchHint) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = SaatColors.Slate500
                    )
                },
                trailingIcon = if (query.isNotBlank()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.close)
                            )
                        }
                    }
                } else {
                    null
                },
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(12.dp))
            if (isJuzMode && filteredJuz.isEmpty() || !isJuzMode && filteredChapters.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.reader_no_results),
                        color = SaatColors.Slate500
                    )
                }
            } else if (isJuzMode) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredJuz, key = { it.first }) { (number, title) ->
                        ReaderIndexRow(
                            indexLabel = number.toString(),
                            title = title,
                            subtitle = null,
                            selected = number == currentJuzNumber,
                            onClick = { onSelectJuz(number) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredChapters, key = { it.id }) { chapter ->
                        ReaderIndexRow(
                            indexLabel = chapter.id.toString(),
                            title = chapter.displayComplexName,
                            subtitle = chapter.displayTranslatedName
                                .takeIf { it.isNotBlank() && it != chapter.displayComplexName },
                            selected = chapter.id == currentSurahNumber,
                            onClick = { onSelectSurah(chapter.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderIndexRow(
    indexLabel: String,
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
        ),
        tonalElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.frame_number_icon),
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else SaatColors.Teal,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = indexLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (indexLabel.length >= 3) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ReaderSettingToggleItem(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = SaatColors.Slate900,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SaatColors.Slate500,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                if (checked) R.drawable.ic_toggle_on_custom else R.drawable.ic_toggle_off_custom
            ),
            contentDescription = if (checked) "On" else "Off",
            modifier = Modifier.size(width = 48.dp, height = 26.dp)
        )
    }
}

@Composable
private fun ReciterRow(
    recitation: RecitationPayload,
    selected: Boolean,
    onClick: () -> Unit
) {
    val avatarRes = app.kamy.saatApp.core.config.LocalQuranConfig.reciterAvatar(recitation.identifiableId)
    val subtitleRes = app.kamy.saatApp.core.config.LocalQuranConfig.reciterSubtitleRes(recitation.identifiableId)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SaatColors.DeepEmerald.copy(alpha = 0.07f) else SaatColors.LastReadBg,
        border = BorderStroke(
            1.2.dp,
            if (selected) SaatColors.DeepEmerald else Color(0xFFE2E8F0)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(SaatColors.panel(Color(0xFFF8F4F7))),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(avatarRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recitation.displayName,
                    color = if (selected) SaatColors.DeepEmerald else SaatColors.Slate900,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (subtitleRes != null) {
                    Text(
                        text = stringResource(subtitleRes),
                        color = if (selected) SaatColors.DeepEmerald.copy(alpha = 0.8f) else SaatColors.Slate500,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            if (selected) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(SaatColors.DeepEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_custom),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color(0xFFCBD5E1), CircleShape)
                )
            }
        }
    }
}

@Composable
private fun ReaderScrollHint(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "swipeHint")
    val swipeOffset by transition.animateFloat(
        initialValue = 16f,
        targetValue = -16f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "swipeOffset"
    )
    val handAlpha by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "handAlpha"
    )

    Surface(
        onClick = onDismiss,
        modifier = modifier
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 14.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFF085E43),
                            Color(0xFF15AA7C)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .border(
                    BorderStroke(1.2.dp, Color(0xFFE8D39A).copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 16.dp, vertical = 11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Animated Horizontal Swipe Visual Track
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(28.dp)
                        .background(Color.Black.copy(alpha = 0.20f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(11.dp)
                        )
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier
                                .size(11.dp)
                                .graphicsLayer { rotationZ = 180f }
                        )
                    }
                    // Animated glowing touch dot
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer {
                                translationX = swipeOffset
                                alpha = handAlpha
                            }
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFFDF7A), Color(0xFFC9972E))
                                ),
                                CircleShape
                            )
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }

                Text(
                    text = stringResource(R.string.reader_scroll_hint),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TajweedInfoSheet(
    type: TajweedType,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val languageCode = context.resources.configuration.locales[0].language
    val detail = remember(type, languageCode) {
        TajweedDetailProvider.getDetail(type, languageCode)
    }

    SaatPartialBottomSheet(
        onDismiss = onDismiss,
        maxHeightFraction = 0.85f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(detail.color.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = detail.color
                    )
                }
                Column {
                    Text(
                        text = detail.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = SaatColors.DeepEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (languageCode == "in" || languageCode == "id" || languageCode == "ms") "Hukum Tajwid" else "Tajweed Rule",
                        style = MaterialTheme.typography.bodySmall,
                        color = SaatColors.Slate500
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (languageCode == "in" || languageCode == "id" || languageCode == "ms") "Huruf Tajwid" else "Letters",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SaatColors.Slate800
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SaatColors.LightGrey,
                border = androidx.compose.foundation.BorderStroke(1.dp, SaatColors.SoftGrey)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = detail.letters,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = TajweedFontFamily,
                            textAlign = TextAlign.Center,
                            color = detail.color
                        ),
                        letterSpacing = 4.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (languageCode == "in" || languageCode == "id" || languageCode == "ms") "Pengertian" else "Definition",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SaatColors.Slate800
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = detail.description,
                style = MaterialTheme.typography.bodyMedium,
                color = SaatColors.Slate700,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (languageCode == "in" || languageCode == "id" || languageCode == "ms") "Cara Membaca" else "How to Read",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SaatColors.Slate800
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = detail.howToRead,
                style = MaterialTheme.typography.bodyMedium,
                color = SaatColors.Slate700,
                lineHeight = 22.sp
            )

            if (detail.examples.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (languageCode == "in" || languageCode == "id" || languageCode == "ms") "Contoh Bacaan" else "Examples",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SaatColors.Slate800
                )
                Spacer(modifier = Modifier.height(10.dp))

                detail.examples.forEach { example ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SaatColors.PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SaatColors.SoftGrey)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.runtime.CompositionLocalProvider(
                                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
                                ) {
                                    Text(
                                        text = example.arabic,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = TajweedFontFamily,
                                            fontSize = 28.sp,
                                            color = SaatColors.Slate900
                                        )
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = example.transliteration,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium,
                                    color = SaatColors.DeepEmerald
                                )
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = example.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = SaatColors.Slate500,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReaderTransitionCard(
    titleText: String,
    targetText: String,
    icon: ImageVector,
    onTrigger: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SaatColors.ScreenBackground)
            .clickable(
                role = androidx.compose.ui.semantics.Role.Button,
                onClick = onTrigger
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = SaatColors.DeepEmerald.copy(alpha = 0.1f),
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = SaatColors.Accent,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium,
                color = SaatColors.Slate500,
                textAlign = TextAlign.Center
            )
            Text(
                text = targetText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = SaatColors.Slate900,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NextSurahTransitionPage(
    currentSurahName: String?,
    nextSurahName: String?,
    isJuz: Boolean,
    currentJuzNumber: Int?,
    onTriggerTransition: () -> Unit
) {
    val titleText = if (isJuz) {
        currentJuzNumber?.let { stringResource(R.string.transition_finished_juz, it) }
            ?: stringResource(R.string.transition_finished_surah, currentSurahName.orEmpty())
    } else {
        stringResource(R.string.transition_finished_surah, currentSurahName.orEmpty())
    }

    val targetText = if (isJuz) {
        val nextJuz = (currentJuzNumber ?: 1) + 1
        stringResource(R.string.transition_next_juz, nextJuz)
    } else {
        val targetSurah = nextSurahName ?: stringResource(R.string.transition_next_surah_default)
        stringResource(R.string.transition_next_surah, targetSurah)
    }

    ReaderTransitionCard(
        titleText = titleText,
        targetText = targetText,
        icon = Icons.Filled.AutoStories,
        onTrigger = onTriggerTransition
    )
}

@Composable
private fun PreviousSurahTransitionPage(
    currentSurahName: String?,
    prevSurahName: String?,
    isJuz: Boolean,
    currentJuzNumber: Int?,
    onTriggerTransition: () -> Unit
) {
    val titleText = if (isJuz) {
        currentJuzNumber?.let { stringResource(R.string.juz_number, it) }
            ?: currentSurahName.orEmpty()
    } else {
        currentSurahName.orEmpty()
    }

    val targetText = if (isJuz) {
        val prevJuz = (currentJuzNumber ?: 1) - 1
        stringResource(R.string.transition_prev_juz, prevJuz)
    } else {
        val targetSurah = prevSurahName ?: stringResource(R.string.transition_prev_surah_default)
        stringResource(R.string.transition_prev_surah, targetSurah)
    }

    ReaderTransitionCard(
        titleText = titleText,
        targetText = targetText,
        icon = Icons.AutoMirrored.Filled.MenuBook,
        onTrigger = onTriggerTransition
    )
}

@Composable
private fun ContinuousScrollReader(
    state: ChapterReaderUiState,
    listState: LazyListState,
    audioBarVisible: Boolean,
    audioPlaybackState: AudioPlaybackState?,
    onPlay: (Int) -> Unit,
    onBookmark: (Int) -> Unit,
    onTafsir: (String) -> Unit,
    onAiShare: (Int) -> Unit,
    onSetLastRead: (Int) -> Unit,
    onTajweedClick: (TajweedType) -> Unit,
    onLoadPrevious: () -> Unit,
    onLoadNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val contentTopPadding = statusBarTop + 68.dp
    val contentBottomPadding = if (audioBarVisible) 160.dp else 110.dp

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(top = contentTopPadding, bottom = contentBottomPadding),
        modifier = modifier
            .fillMaxSize()
            .background(SaatColors.ScreenBackground)
            .padding(horizontal = 16.dp)
    ) {
        // Header: Previous Surah/Juz button + Surah Title Banner + Bismillah
        item(key = "header") {
            Spacer(Modifier.height(8.dp))
            val prevChapterNum = (state.chapterNumber - 1).coerceAtLeast(1)
            val prevSurahName = state.chapterLookup[prevChapterNum]
            if (state.chapterNumber > 1 || (state.juzNumber != null && state.juzNumber > 1)) {
                val prevLabel = if (state.juzNumber != null) {
                    val prevJuz = (state.juzNumber - 1).coerceAtLeast(1)
                    stringResource(R.string.transition_prev_juz, prevJuz)
                } else {
                    val targetSurah = prevSurahName ?: stringResource(R.string.transition_prev_surah_default)
                    stringResource(R.string.transition_prev_surah, targetSurah)
                }
                NavigationPillButton(
                    label = prevLabel,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    iconAtStart = true,
                    onClick = onLoadPrevious
                )
            }

            // Slim surah meta line (name & meaning already live in the top bar)
            val surahMetaLabel = if (state.juzNumber != null) {
                stringResource(R.string.juz_number, state.juzNumber)
            } else {
                stringResource(R.string.surah_number, state.chapterNumber)
            }
            val revelationPlace = state.chapterRevelationPlace?.takeIf { it.isNotBlank() } ?: "Makkah"
            val totalAyahCount = state.totalVerses ?: state.verses.size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$surahMetaLabel  ·  $revelationPlace  ·  $totalAyahCount ${stringResource(R.string.verses)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = SaatColors.Slate500,
                    textAlign = TextAlign.Center
                )
            }

            // Bismillah: same ﷽ glyph and emerald colour as the pager, framed by gold ornament
            // lines. Not shown for Al-Fatihah (its bismillah is already verse 1) nor At-Tawbah.
            if (state.chapterNumber != 1 && state.chapterNumber != 9) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OrnamentLine(modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .rotate(45f)
                                .background(SaatColors.GoldDeep)
                        )
                        Spacer(Modifier.width(10.dp))
                        OrnamentLine(modifier = Modifier.weight(1f))
                    }

                    Text(
                        text = "﷽",
                        fontSize = (44 * state.fontScale).sp,
                        color = SaatColors.DeepEmerald,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OrnamentLine(modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .rotate(45f)
                                .background(SaatColors.GoldDeep)
                        )
                        Spacer(Modifier.width(10.dp))
                        OrnamentLine(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Verse Items
        itemsIndexed(
            items = state.verses,
            key = { _, verse -> verse.verseKey.orEmpty() }
        ) { index, verse ->
            // In juz mode, the first ayah of each surah gets a surah divider above it.
            // The divider lives inside the same item so list indices (used for scroll sync) stay unchanged.
            val prevChapter = if (index > 0) state.verses[index - 1].chapterNumber else null
            val isNewSurah = state.juzNumber != null &&
                verse.chapterNumber != null &&
                verse.chapterNumber != prevChapter
            Column {
                if (isNewSurah) {
                    SurahDivider(
                        chapterNumber = verse.chapterNumber!!,
                        surahName = state.chapterLookup[verse.chapterNumber],
                        verseCount = state.chapterVersesCountLookup[verse.chapterNumber]
                            ?: state.verses.count { it.chapterNumber == verse.chapterNumber },
                        isFirstInJuz = index == 0
                    )
                }
                ContinuousVerseRow(
                    verse = verse,
                    index = index,
                    fontScale = state.fontScale,
                    showTranslation = state.showTranslation,
                    showTransliteration = state.showTransliteration,
                    translationId = state.selectedTranslationId,
                    isTajweedEnabled = state.isTajweedEnabled,
                    arabicTextType = state.arabicTextType,
                    personalDataRevision = state.personalDataRevision,
                    audioPlaybackState = audioPlaybackState,
                    onPlay = { onPlay(index) },
                    onBookmark = { onBookmark(index) },
                    onTafsir = { onTafsir(verse.verseKey.orEmpty()) },
                    onAiShare = { onAiShare(index) },
                    onSetLastRead = { onSetLastRead(index) },
                    onTajweedClick = onTajweedClick
                )
            }
        }

        // Footer: Next Surah/Juz button
        item(key = "footer") {
            val nextChapterNum = state.chapterNumber + 1
            val nextSurahName = state.chapterLookup[nextChapterNum]
            if (state.chapterNumber < 114 || (state.juzNumber != null && state.juzNumber < 30)) {
                val nextLabel = if (state.juzNumber != null) {
                    val nextJuz = (state.juzNumber + 1).coerceAtMost(30)
                    stringResource(R.string.transition_next_juz, nextJuz)
                } else {
                    val targetSurah = nextSurahName ?: stringResource(R.string.transition_next_surah_default)
                    stringResource(R.string.transition_next_surah, targetSurah)
                }
                Spacer(Modifier.height(16.dp))
                NavigationPillButton(
                    label = nextLabel,
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    iconAtStart = false,
                    onClick = onLoadNext,
                    filled = true
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ContinuousVerseRow(
    verse: RandomAyahPayload,
    index: Int,
    fontScale: Float,
    showTranslation: Boolean,
    showTransliteration: Boolean,
    translationId: Int,
    isTajweedEnabled: Boolean,
    arabicTextType: ArabicTextType,
    personalDataRevision: Int,
    audioPlaybackState: AudioPlaybackState?,
    onPlay: () -> Unit,
    onBookmark: () -> Unit,
    onTafsir: () -> Unit,
    onAiShare: () -> Unit,
    onSetLastRead: () -> Unit,
    onTajweedClick: (TajweedType) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isBookmarked = remember(verse.verseKey, personalDataRevision) {
        val key = verse.verseKey
        if (key != null) QuranPersonalStore.isBookmarked(context, key) else false
    }
    val isPlayingThisVerse = audioPlaybackState != null &&
        audioPlaybackState.trackSubtitle == verse.verseKey &&
        audioPlaybackState.currentUrl != null

    val backgroundColor = if (isPlayingThisVerse) {
        SaatColors.DeepEmerald.copy(alpha = 0.06f)
    } else {
        Color.Transparent
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable(onClick = onSetLastRead)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Toolbar: Ayah Number Badge + Badges + Actions (Play, Bookmark, Tafsir, Share)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VerseNumberFrame(label = verse.resolvedVerseNumber.toString())

                VersePersonalBadges(
                    verseKey = verse.verseKey,
                    personalDataRevision = personalDataRevision,
                    compact = true,
                    fillWidth = false
                )
            }

            // Action pill: play, bookmark, tafsir, AI — all always visible
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SaatColors.PureWhite)
                    .border(1.dp, SaatColors.SoftGrey, RoundedCornerShape(50))
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isPlayingNow = isPlayingThisVerse && audioPlaybackState?.isPlaying == true
                VerseActionButton(
                    onClick = onPlay,
                    contentDescription = stringResource(if (isPlayingNow) R.string.pause else R.string.play),
                    active = isPlayingThisVerse
                ) {
                    Icon(
                        imageVector = if (isPlayingNow) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = if (isPlayingThisVerse) SaatColors.DeepEmerald else SaatColors.Slate500,
                        modifier = Modifier.size(20.dp)
                    )
                }

                VerseActionButton(
                    onClick = onBookmark,
                    contentDescription = stringResource(
                        if (isBookmarked) R.string.remove_bookmark else R.string.bookmark
                    ),
                    active = isBookmarked
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bookmark_custom),
                        contentDescription = null,
                        tint = if (isBookmarked) SaatColors.DeepEmerald else SaatColors.Slate500,
                        modifier = Modifier.size(19.dp)
                    )
                }

                VerseActionButton(
                    onClick = onTafsir,
                    contentDescription = stringResource(R.string.tafsir),
                    active = false
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tafsir),
                        contentDescription = null,
                        tint = SaatColors.Slate500,
                        modifier = Modifier.size(18.dp)
                    )
                }

                VerseActionButton(
                    onClick = onAiShare,
                    contentDescription = stringResource(R.string.share_ayah),
                    active = false
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = SaatColors.Slate500,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Arabic text with Tajweed and word sync
        val textToRender = if (arabicTextType == ArabicTextType.INDOPAK) {
            verse.textIndopak ?: verse.textUthmani
        } else {
            verse.textUthmani
        }

        val (words, weights, totalWeight) = remember(textToRender) {
            val parsedWords = textToRender?.split("\\s+".toRegex())
                ?.filter { it.isNotBlank() }
                ?.map { word ->
                    word.replace("""^[﴿\(]?\d+[﴾\)]?""".toRegex(), "").trim()
                }
                ?.filter { it.isNotBlank() } ?: emptyList()

            val parsedWeights = parsedWords.mapIndexed { wIdx, word ->
                var weight = word.length.toFloat().coerceAtLeast(1f)
                if (word.contains('ٓ') || word.contains('ۤ') || word.contains('ۧ') || word.contains('ۨ') || word.contains('\u0653') || word.contains('\u06E4')) {
                    weight += 8.0f
                }
                if (word.contains('ّ') || word.contains('\u0651')) {
                    if (word.contains('ن') || word.contains('م')) {
                        weight += 4.0f
                    } else {
                        weight += 2.0f
                    }
                }
                if (word.contains('ۘ') || word.contains('ۚ') || word.contains('ۖ') || word.contains('ۗ') || word.contains('۬') || word.contains('ۥ') || word.contains('ۙ')) {
                    weight += 6.0f
                }
                if (wIdx == parsedWords.lastIndex && parsedWords.size > 1) {
                    weight *= 1.25f
                }
                weight
            }
            Triple(parsedWords, parsedWeights, parsedWeights.sum().coerceAtLeast(1f))
        }

        val activeWordIndex by remember(
            isPlayingThisVerse,
            audioPlaybackState?.currentPositionMs,
            audioPlaybackState?.durationMs,
            audioPlaybackState?.progress,
            words,
            weights,
            totalWeight
        ) {
            derivedStateOf {
                if (!isPlayingThisVerse || words.isEmpty()) {
                    null
                } else {
                    val dur = audioPlaybackState?.durationMs ?: 0L
                    val pos = audioPlaybackState?.currentPositionMs ?: 0L
                    val rawProg = if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    else (audioPlaybackState?.progress ?: 0f).coerceIn(0f, 1f)
                    val leadPaddingRatio = 0.03f
                    val trailPaddingRatio = 0.05f
                    val prog = ((rawProg - leadPaddingRatio) / (1f - leadPaddingRatio - trailPaddingRatio)).coerceIn(0f, 1f)
                    val targetWeight = prog * totalWeight
                    var accum = 0f
                    var foundIndex = 0
                    for (i in words.indices) {
                        accum += weights[i]
                        if (targetWeight <= accum) {
                            foundIndex = i
                            break
                        }
                        foundIndex = i
                    }
                    foundIndex
                }
            }
        }

        TajweedHtmlView(
            textUthmani = textToRender ?: "",
            ayahNumber = verse.resolvedVerseNumber,
            fontSizeSp = (30 * fontScale).toInt(),
            compact = true,
            textAlign = TajweedTextAlign.Justify,
            isTajweedEnabled = isTajweedEnabled,
            activeWordIndex = activeWordIndex,
            onTajweedClick = onTajweedClick,
            onTextTap = onSetLastRead,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )

        // Transliteration
        if (showTransliteration) {
            verse.displayTransliteration(translationId)?.let { transliteration ->
                Text(
                    text = transliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = (22 * fontScale).sp,
                        fontSize = (15 * fontScale).sp
                    ),
                    color = SaatColors.DeepEmerald,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }

        // Translation
        if (showTranslation) {
            verse.translations?.firstOrNull()?.text?.let { translation ->
                val clean = translation.toVerseTranslationPlainText()
                if (clean.isNotEmpty()) {
                    Text(
                        text = clean,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = (24 * fontScale).sp,
                            fontSize = (15 * fontScale).sp
                        ),
                        color = SaatColors.Slate900,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(SaatColors.SoftGrey.copy(alpha = 0.7f))
        )
    }
}

@Composable
private fun NavigationPillButton(
    label: String,
    icon: ImageVector,
    iconAtStart: Boolean,
    onClick: () -> Unit,
    filled: Boolean = false
) {
    val container = if (filled) SaatColors.DeepEmerald else SaatColors.PureWhite
    val content = if (filled) SaatColors.PureWhite else SaatColors.DeepEmerald
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = container,
        border = if (filled) null else BorderStroke(1.dp, SaatColors.SoftGrey),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (iconAtStart) {
                Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = content
            )
            if (!iconAtStart) {
                Spacer(Modifier.width(8.dp))
                Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** Remembers the ayah last tapped in scroll mode so the list does not pull back to it. */
private class ScrollTapTracker {
    var reported: Int? = null
}

/** Verse index (0-based) under the upper third of the viewport; null while the header dominates. */
private fun LazyListState.dominantVerseIndex(verseCount: Int): Int? {
    val info = layoutInfo
    val items = info.visibleItemsInfo
    if (items.isEmpty() || verseCount == 0) return null
    val anchorY = info.viewportStartOffset + (info.viewportEndOffset - info.viewportStartOffset) / 3
    val hit = items.firstOrNull { it.offset <= anchorY && anchorY < it.offset + it.size } ?: items.first()
    return (hit.index - 1).takeIf { it in 0 until verseCount }
}

@Composable
private fun OrnamentLine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        SaatColors.GoldDeep.copy(alpha = 0.55f)
                    )
                )
            )
    )
}

/**
 * Surah header shown above the first ayah of a surah inside a juz (scroll mode).
 * Gold frame and cream card so it reads apart from the teal ayah badges.
 */
@Composable
private fun SurahDivider(
    chapterNumber: Int,
    surahName: String?,
    verseCount: Int,
    isFirstInJuz: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (isFirstInJuz) 4.dp else 22.dp, bottom = 14.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, SaatColors.GoldDeep.copy(alpha = 0.45f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFFBF3DC), Color(0xFFFFFCF4))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.frame_number_icon),
                    contentDescription = null,
                    tint = SaatColors.GoldDeep,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = chapterNumber.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SaatColors.DeepEmerald
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surahName ?: stringResource(R.string.surah_number, chapterNumber),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SaatColors.DeepEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$verseCount ${stringResource(R.string.verses)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SaatColors.Slate500
                )
            }
            Icon(
                imageVector = Icons.Filled.AutoStories,
                contentDescription = null,
                tint = SaatColors.GoldDeep.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Ayah number inside the same frame ornament used by the Quran chapter list. */
@Composable
private fun VerseNumberFrame(label: String) {
    Box(
        modifier = Modifier.size(38.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.frame_number_icon),
            contentDescription = null,
            tint = SaatColors.Teal,
            modifier = Modifier.fillMaxSize()
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (label.length >= 3) 11.sp else 12.sp,
                fontWeight = FontWeight.Bold
            ),
            color = SaatColors.Slate900
        )
    }
}

@Composable
private fun VerseActionButton(
    onClick: () -> Unit,
    contentDescription: String,
    active: Boolean,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (active) SaatColors.DeepEmerald.copy(alpha = 0.10f) else Color.Transparent)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun ReadingStyleCard(
    title: String,
    desc: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SaatColors.DeepEmerald.copy(alpha = 0.08f) else SaatColors.ScreenBackground,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SaatColors.DeepEmerald else SaatColors.SoftGrey
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (selected) SaatColors.DeepEmerald else SaatColors.Slate500,
                    modifier = Modifier.size(22.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = SaatColors.Accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) SaatColors.DeepEmerald else SaatColors.Slate900
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = SaatColors.Slate500,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
    }
}
