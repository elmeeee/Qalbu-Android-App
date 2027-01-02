@file:Suppress("SpellCheckingInspection")

package app.kamy.saatApp.features.quran

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.Image
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.SaatErrorState
import app.kamy.saatApp.design.components.SaatPullToRefresh
import app.kamy.saatApp.design.components.ChapterRowSkeleton
import app.kamy.saatApp.design.components.SaatRevelationChip
import app.kamy.saatApp.design.components.saatGlassPanel
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.design.theme.SaatSpacing
import app.kamy.saatApp.domain.model.QuranChapter
import app.kamy.saatApp.domain.model.QuranJuz
import app.kamy.saatApp.domain.model.ReadingSession
import app.kamy.saatApp.domain.model.SearchVerseResult
import app.kamy.saatApp.ui.common.rememberErrorDisplay
import app.kamy.saatApp.ui.layout.floatingNavBottomPadding
import app.kamy.saatApp.ui.layout.tabContentStatusBarInset
import kotlinx.coroutines.launch

import app.kamy.saatApp.infrastructure.preferences.OnboardingStore
import app.kamy.saatApp.ui.components.CoachMarkOverlay
import app.kamy.saatApp.ui.components.coachMarkTarget
import app.kamy.saatApp.ui.components.rememberCoachMarkState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChaptersScreen(
    onOpenChapter: (chapter: QuranChapter, initialVerse: Int?) -> Unit,
    onOpenJuz: (juzNumber: Int, verseKey: String?) -> Unit,
    onOpenBookmarks: () -> Unit = {},
    onOpenPremium: () -> Unit = {}
) {
    val vm: ChaptersViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val searchFocusRequester = remember { FocusRequester() }
    var isPullRefreshing by remember { mutableStateOf(false) }
    val listBottomPadding = floatingNavBottomPadding()
    val errorDisplay = state.error.rememberErrorDisplay(R.string.chapters_load_failed)
    val snackbarHostState = remember { SnackbarHostState() }
    val chaptersRefreshFailed = stringResource(R.string.chapters_refresh_failed)
    val isSearching = state.isSearchActive && state.searchQuery.isNotBlank()
    val activeQuery = state.searchQuery.normalizedSearchQuery()
    val hasSearchResults = state.verseRef != null ||
        state.juzRef != null ||
        state.localSearchChapters.isNotEmpty() ||
        state.remoteVerses.isNotEmpty()

    fun openVerse(chapterNumber: Int, ayah: Int) {
        vm.chapterForNumber(chapterNumber)?.let { chapter ->
            onOpenChapter(chapter, ayah)
            vm.clearSearch()
        }
    }

    fun openVerseResult(result: SearchVerseResult) {
        openVerse(result.chapterNumber, result.ayahNumber)
    }

    // Use LifecycleResumeEffect so this fires every time the user returns to this screen
    // (e.g. after reading a surah), not just the first time the composable enters composition.
    LifecycleResumeEffect(vm) {
        vm.onScreenVisible()
        onPauseOrDispose { }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val onboardingStore = remember(context) { OnboardingStore.from(context) }
    val coachMarkState = rememberCoachMarkState()

    LaunchedEffect(Unit) {
        if (!onboardingStore.hasShownChaptersCoachMark()) {
            kotlinx.coroutines.delay(500)
            onboardingStore.markChaptersCoachMarkShown()
            coachMarkState.show()
        }
    }

    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        vm.onScreenVisible()
        onPauseOrDispose {}
    }
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = state.isSearchActive || state.searchQuery.isNotEmpty()) {
        focusManager.clearFocus()
        vm.onSearchActiveChange(false)
    }

    LaunchedEffect(Unit) {
        vm.reviewFlow.collect {
            val act = context as? android.app.Activity
            if (act != null) {
                app.kamy.saatApp.infrastructure.review.AppReviewManager.launchReviewFlow(act)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SaatColors.ScreenBackground)
            .pointerInput(state.isSearchActive, state.searchQuery) {
                if (state.isSearchActive || state.searchQuery.isNotEmpty()) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                        vm.onSearchActiveChange(false)
                    })
                }
            }
    ) {
        when {
            state.isLoading && state.chapters.isEmpty() && !isPullRefreshing ->
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    QuranListHeader(
                        searchQuery = "",
                        onSearchQueryChange = {},
                        onClearSearch = {},
                        searchEnabled = false,
                        isSearching = false,
                        browseMode = state.browseMode,
                        onBrowseModeChange = vm::setBrowseMode,
                        showBrowseTabs = false,
                        showSuggestions = false,
                        onSuggestionClick = {},
                        resultCount = null,
                        searchFocusRequester = searchFocusRequester,
                        onSearchFocusChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SaatColors.ScreenBackground)
                    )
                    repeat(10) { index ->
                        ChapterRowSkeleton(
                            modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal)
                        )
                        if (index < 9) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            state.error != null && state.chapters.isEmpty() && errorDisplay != null ->
                SaatErrorState(
                    display = errorDisplay,
                    onRetry = { vm.loadAll(force = true) },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = SaatSpacing.screenHorizontal)
                )
            else -> SaatPullToRefresh(
                isRefreshing = isPullRefreshing,
                onRefresh = {
                    scope.launch {
                        isPullRefreshing = true
                        val startTime = System.currentTimeMillis()
                        runCatching { vm.refresh(force = true) }
                            .onFailure { t ->
                                val msg = state.error?.apiMessage
                                    ?: t.message
                                    ?: chaptersRefreshFailed
                                snackbarHostState.showSnackbar(msg)
                            }
                        val elapsed = System.currentTimeMillis() - startTime
                        val remaining = 600L - elapsed
                        if (remaining > 0) kotlinx.coroutines.delay(remaining)
                        isPullRefreshing = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                Column(Modifier.fillMaxSize()) {
                    QuranListHeader(
                        searchQuery = state.searchQuery,
                        onSearchQueryChange = vm::onSearchQueryChange,
                        onClearSearch = {
                            focusManager.clearFocus()
                            vm.onSearchActiveChange(false)
                        },
                        searchEnabled = true,
                        isSearching = isSearching,
                        browseMode = state.browseMode,
                        onBrowseModeChange = vm::setBrowseMode,
                        showBrowseTabs = !isSearching,
                        showSuggestions = state.isSearchActive && activeQuery.isEmpty(),
                        onSuggestionClick = { suggestion ->
                            vm.onSearchQueryChange(suggestion)
                            vm.onSearchActiveChange(true)
                            searchFocusRequester.requestFocus()
                        },
                        resultCount = if (isSearching) {
                            state.localSearchChapters.size +
                                state.remoteVerses.size +
                                (if (state.verseRef != null) 1 else 0) +
                                (if (state.juzRef != null) 1 else 0)
                        } else null,
                        searchFocusRequester = searchFocusRequester,
                        onSearchFocusChange = vm::onSearchActiveChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SaatColors.ScreenBackground)
                            .coachMarkTarget(
                                coachMarkState,
                                0,
                                R.string.coach_mark_chapters_title,
                                R.string.coach_mark_chapters_desc
                            )
                    )
                    key(state.browseMode) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = listBottomPadding)
                    ) {
                        if (!isSearching && state.browseMode == QuranBrowseMode.SURAH) {
                            item(key = "premium_link") {
                                QuranLearningCard(
                                    onClick = onOpenPremium,
                                    modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal, vertical = 6.dp)
                                )
                            }
                            if (state.hasBookmarks) {
                                item(key = "bookmarks_link") {
                                    MyQuranLibraryCard(
                                        onClick = onOpenBookmarks,
                                        modifier = Modifier.padding(
                                            horizontal = SaatSpacing.screenHorizontal,
                                            vertical = SaatSpacing.sm
                                        )
                                    )
                                }
                            }
                            state.continueReading?.let { session ->
                                item(key = "continue_reading") {
                                    ContinueReadingCard(
                                        session = session,
                                        chapter = state.chapters.firstOrNull { it.id == session.chapterNumber },
                                        onTap = {
                                            vm.continueReadingTarget()?.let { (c, v) -> onOpenChapter(c, v) }
                                        },
                                        modifier = Modifier.padding(
                                            horizontal = SaatSpacing.screenHorizontal,
                                            vertical = SaatSpacing.sm
                                        )
                                    )
                                }
                            }
                        }

                        if (isSearching) {
                            state.verseRef?.let { ref ->
                                item(key = "verse_ref_${ref.chapter}_${ref.ayah}") {
                                    VerseReferenceResultRow(
                                        reference = ref,
                                        chapter = vm.chapterForNumber(ref.chapter),
                                        onOpen = { chapter, ayah -> openVerse(chapter.id, ayah) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    QuranSearchResultDivider()
                                }
                            }

                            state.juzRef?.let { juzNumber ->
                                item(key = "juz_ref_$juzNumber") {
                                    JuzReferenceResultRow(
                                        juzNumber = juzNumber,
                                        onOpen = { vm.openJuz(juzNumber, onOpenJuz) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    QuranSearchResultDivider()
                                }
                            }

                            if (state.localSearchChapters.isNotEmpty()) {
                                item(key = "label_local_surahs") {
                                    QuranSearchSectionLabel(stringResource(R.string.search_section_surahs))
                                }
                                items(state.localSearchChapters, key = { "local_${it.id}" }) { chapter ->
                                    ChapterRow(
                                        chapter = chapter,
                                        onClick = {
                                            val ayah = state.verseRef
                                                ?.takeIf { it.chapter == chapter.id }
                                                ?.ayah
                                            onOpenChapter(chapter, ayah)
                                            vm.clearSearch()
                                        },
                                        modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal)
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )
                                }
                            }

                            if (state.remoteVerses.isNotEmpty()) {
                                item(key = "label_remote_verses") {
                                    QuranSearchSectionLabel(stringResource(R.string.search_section_verses))
                                }
                                items(state.remoteVerses, key = { "verse_${it.verseKey}" }) { result ->
                                    SearchVerseResultRow(
                                        result = result,
                                        chapter = vm.chapterForNumber(result.chapterNumber),
                                        enabled = vm.chapterForNumber(result.chapterNumber) != null,
                                        onClick = { openVerseResult(result) }
                                    )
                                }
                            }

                            if (state.searchLoading) {
                                item(key = "search_loading") {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        QuranSearchLoadingRow()
                                    }
                                }
                            }

                            state.searchError?.let { error ->
                                item(key = "search_error") {
                                    QuranSearchErrorRow(
                                        error = error,
                                        onRetry = { vm.onSearchQueryChange(state.searchQuery) }
                                    )
                                }
                            }

                            if (!state.searchLoading && !hasSearchResults && state.searchError == null) {
                                item(key = "search_empty") {
                                    QuranSearchEmptyState(query = activeQuery)
                                }
                            }
                        } else {
                            when (state.browseMode) {
                                QuranBrowseMode.SURAH -> {
                                    if (isPullRefreshing) {
                                        items(10, key = { "surah_refresh_skeleton_$it" }) {
                                            ChapterRowSkeleton(
                                                modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal)
                                            )
                                        }
                                    } else {
                                        items(state.chapters, key = { "surah_${it.id}" }) { chapter ->
                                            ChapterRow(
                                                chapter = chapter,
                                                isRead = chapter.id in state.readChapters,
                                                onClick = { onOpenChapter(chapter, null) },
                                                modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal)
                                            )
                                        }
                                    }
                                }
                                QuranBrowseMode.JUZ -> {
                                    item(key = "khatam_header") {
                                        val readCount = state.readJuzs.size
                                        val totalJuzs = 30
                                        val progressFraction = (readCount.toFloat() / totalJuzs.toFloat()).coerceIn(0f, 1f)
                                        val percentage = (progressFraction * 100).toInt()
                                        val cardShape = RoundedCornerShape(24.dp)

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = SaatSpacing.screenHorizontal, vertical = 8.dp)
                                                .clip(cardShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF063A29), Color(0xFF0E5E42), Color(0xFF167353))
                                                    )
                                                )
                                                .border(1.dp, Color(0xFFFFD88A).copy(alpha = 0.4f), cardShape)
                                                .clickable {
                                                    val targetJuz = state.lastReadJuz ?: 1
                                                    val targetKey = state.lastReadVerseKey
                                                    onOpenJuz(targetJuz, targetKey)
                                                }
                                        ) {
                                            androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                                                val center = androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 0.14f)
                                                for (i in 1..3) {
                                                    drawCircle(
                                                        color = Color(0xFFFFD88A).copy(alpha = 0.10f),
                                                        radius = size.minDimension * (0.24f + i * 0.22f),
                                                        center = center,
                                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(18.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                app.kamy.saatApp.premium.PremiumProgressRing(
                                                    progress = progressFraction,
                                                    centerLabel = "$percentage%",
                                                    subLabel = "$readCount/30",
                                                    size = 66.dp,
                                                    strokeWidth = 6.dp
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.khatam_progress_title).uppercase(),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 0.8.sp,
                                                        color = Color(0xFFFFD88A)
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.khatam_progress, readCount),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                    state.lastReadJuz?.let { lastJuz ->
                                                        val ayahNum = state.lastReadVerseKey?.substringAfter(":")?.toIntOrNull() ?: 1
                                                        Row(
                                                            modifier = Modifier
                                                                .padding(top = 2.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(Color.White.copy(alpha = 0.14f))
                                                                .padding(horizontal = 9.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = androidx.compose.material.icons.Icons.Default.Bookmark,
                                                                contentDescription = null,
                                                                tint = Color(0xFFFFD88A),
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Text(
                                                                text = stringResource(R.string.khatam_last_read, lastJuz, ayahNum),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(Color.White.copy(alpha = 0.14f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowForward,
                                                        contentDescription = null,
                                                        tint = Color(0xFFFFD88A),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    when {
                                        isPullRefreshing || (state.juzsLoading && state.juzs.isEmpty()) -> {
                                            items(10, key = { "juz_skeleton_$it" }) { index ->
                                                ChapterRowSkeleton(
                                                    modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal)
                                                )
                                                if (index < 9) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                                    )
                                                }
                                            }
                                        }
                                        state.juzsError != null && state.juzs.isEmpty() -> {
                                            item(key = "juz_error") {
                                                val juzErrorDisplay = state.juzsError.rememberErrorDisplay(R.string.juz_load_failed)
                                                if (juzErrorDisplay != null) {
                                                    SaatErrorState(
                                                        display = juzErrorDisplay,
                                                        onRetry = { vm.reloadJuzs() },
                                                        modifier = Modifier.padding(
                                                            horizontal = SaatSpacing.screenHorizontal,
                                                            vertical = 24.dp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        else -> {
                                            items(state.juzs, key = { "juz_${it.juzNumber}" }) { juz ->
                                                JuzRow(
                                                    juz = juz,
                                                    chapter = juz.firstChapterNumber()?.let { vm.chapterForNumber(it) },
                                                    isRead = juz.juzNumber in state.readJuzs,
                                                    onClick = { onOpenJuz(juz.juzNumber, null) },
                                                    modifier = Modifier.padding(horizontal = SaatSpacing.screenHorizontal)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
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
                .padding(horizontal = 16.dp, vertical = 16.dp)
        )

        CoachMarkOverlay(state = coachMarkState, onDismiss = { coachMarkState.skip() })
    }
}

private val QuranHeaderTextColor = Color(0xFF124C31)

@Composable
private fun QuranListHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    searchEnabled: Boolean,
    isSearching: Boolean,
    browseMode: QuranBrowseMode,
    onBrowseModeChange: (QuranBrowseMode) -> Unit,
    showBrowseTabs: Boolean,
    showSuggestions: Boolean,
    onSuggestionClick: (String) -> Unit,
    resultCount: Int?,
    searchFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    onSearchFocusChange: (Boolean) -> Unit = {}
) {
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // Full width header background image matching original proportions (synchronously loaded)
        Image(
            painter = painterResource(R.drawable.bg_quran_header),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp)
        )

        // Gradient overlay for smooth transition into ScreenBackground
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            SaatColors.ScreenBackground.copy(alpha = 0.5f),
                            SaatColors.ScreenBackground
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tabContentStatusBarInset()
                .padding(
                    start = SaatSpacing.screenHorizontal,
                    end = SaatSpacing.screenHorizontal,
                    top = 8.dp,
                    bottom = SaatSpacing.sm
                )
        ) {
            // Header Title & Subtitle (Centered, matching SpiritualToolsScreen font)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quran_title),
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = QuranHeaderTextColor
                        ),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                val defaultSubtitle = when (browseMode) {
                    QuranBrowseMode.SURAH -> stringResource(R.string.quran_subtitle)
                    QuranBrowseMode.JUZ -> stringResource(R.string.quran_subtitle_juz)
                }
                val noMatchesSubtitle = stringResource(R.string.no_matches)
                val oneSurahSubtitle = stringResource(R.string.one_surah_found)
                val subtitle = when (resultCount) {
                    null -> defaultSubtitle
                    0 -> noMatchesSubtitle
                    1 -> oneSurahSubtitle
                    else -> stringResource(R.string.search_results_found, resultCount)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Light,
                        color = QuranHeaderTextColor
                    ),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuranChapterSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onClear = onClearSearch,
                    onFocusChange = onSearchFocusChange,
                    onDismiss = onClearSearch,
                    enabled = searchEnabled,
                    focusRequester = searchFocusRequester,
                    placeholder = stringResource(R.string.search_quran_placeholder),
                    modifier = Modifier.weight(1f)
                )
                if (isSearching && searchEnabled) {
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = onClearSearch,
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            style = MaterialTheme.typography.labelLarge,
                            color = SaatColors.DeepEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            if (showSuggestions && searchEnabled) {
                Spacer(Modifier.height(SaatSpacing.sm))
                QuranSearchSuggestionChips(onSuggestionClick = onSuggestionClick)
            }
            if (showBrowseTabs) {
                Spacer(Modifier.height(12.dp))
                QuranBrowseTabs(
                    browseMode = browseMode,
                    onBrowseModeChange = onBrowseModeChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun QuranBrowseTabs(
    browseMode: QuranBrowseMode,
    onBrowseModeChange: (QuranBrowseMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val surahLabel = stringResource(R.string.quran_tab_surah)
    val juzLabel = stringResource(R.string.quran_tab_juz)

    Surface(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.04f)
            ),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            QuranBrowseTab(
                label = surahLabel,
                selected = browseMode == QuranBrowseMode.SURAH,
                drawableResId = R.drawable.ic_quran_on,
                onClick = { onBrowseModeChange(QuranBrowseMode.SURAH) },
                modifier = Modifier.weight(1f)
            )
            QuranBrowseTab(
                label = juzLabel,
                selected = browseMode == QuranBrowseMode.JUZ,
                drawableResId = R.drawable.ic_tafsir,
                onClick = { onBrowseModeChange(QuranBrowseMode.JUZ) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuranBrowseTab(
    label: String,
    selected: Boolean,
    drawableResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp)
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) SaatColors.DeepEmerald else Color.Transparent,
        animationSpec = tween(200),
        label = "tabBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else SaatColors.Slate700,
        animationSpec = tween(200),
        label = "tabText"
    )

    Surface(
        onClick = onClick,
        modifier = modifier.clip(shape),
        shape = shape,
        color = bgColor,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(drawableResId),
                contentDescription = null,
                tint = if (selected) Color.White else SaatColors.DeepEmerald,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}

@Composable
private fun ContinueReadingCard(
    session: ReadingSession,
    chapter: QuranChapter?,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalVerses = chapter?.versesCount
    val percentInt = remember(session.verseNumber, totalVerses) {
        if (totalVerses != null && totalVerses > 0) {
            ((session.verseNumber.toFloat() / totalVerses.toFloat()) * 100).toInt().coerceIn(1, 100)
        } else 50
    }
    val fillFraction = (percentInt / 100f).coerceIn(0.05f, 1f)

    Surface(
        onClick = onTap,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.04f)
            ),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.95f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            SaatColors.LastReadBg.copy(alpha = 0.95f),
                            SaatColors.LastReadBg.copy(alpha = 0.70f)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.today_continue_reading_title),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SaatColors.HomeDarkGreen.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                val surahTitle = chapter?.displayComplexName ?: stringResource(R.string.surah_number, session.chapterNumber)
                val verseTitle = stringResource(R.string.today_continue_reading_verse, session.verseNumber)
                Text(
                    text = "$surahTitle • $verseTitle",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SaatColors.HomeDarkGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$percentInt%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.HomeDarkGreen
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(SaatColors.TimelineGreen.copy(alpha = 0.5f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fillFraction)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(SaatColors.HomeDarkGreen)
                        )
                    }
                }
            }

            AsyncImage(
                model = R.drawable.last_read,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(80.dp, 56.dp)
                    .padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun ChapterRow(
    chapter: QuranChapter,
    isRead: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val meanings = stringArrayResource(R.array.chapter_meanings)
    val meaning = remember(meanings, chapter.id) {
        meanings.getOrNull(chapter.id - 1) ?: chapter.displayTranslatedName
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (isRead) Color(0xFFF0F6EE) else SaatColors.LastReadBg,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = if (isRead) 1.2.dp else 1.dp,
            color = if (isRead) Color(0xFF0E5E42).copy(alpha = 0.34f) else SaatColors.SoftGrey
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .saatGlassPanel()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChapterNumberBadge(number = chapter.id)
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = chapter.displayComplexName,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.Slate900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isRead) {
                        KhatamDoneBadge(label = stringResource(R.string.khatam_completed))
                    }
                }
                if (meaning.isNotEmpty()) {
                    Text(
                        text = meaning,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = SaatColors.Slate500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (chapter.revelationLabel.isNotEmpty()) {
                        SaatRevelationChip(
                            label = chapter.revelationLabel,
                            isMeccan = chapter.isMeccan
                        )
                    }
                    chapter.versesCount?.let { count ->
                        Text(
                            text = pluralStringResource(R.plurals.chapter_verse_count, count, count),
                            style = MaterialTheme.typography.labelMedium,
                            color = SaatColors.Slate500
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = if (chapter.isMeccan) R.drawable.mecca else R.drawable.medina,
                    contentDescription = null,
                    modifier = Modifier.size(42.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}


@Composable
private fun JuzRow(
    juz: QuranJuz,
    chapter: QuranChapter?,
    isRead: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val start = juz.startChapterAndAyah()
    val startLabel = start?.let { (chapterNumber, ayah) ->
        val surahName = chapter?.displayComplexName
            ?: stringResource(R.string.surah_number, chapterNumber)
        "$surahName · ${stringResource(R.string.verse_number, ayah)}"
    }
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (isRead) Color(0xFFF0F6EE) else SaatColors.LastReadBg,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = if (isRead) 1.2.dp else 1.dp,
            color = if (isRead) Color(0xFF0E5E42).copy(alpha = 0.34f) else SaatColors.SoftGrey
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .saatGlassPanel()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChapterNumberBadge(number = juz.juzNumber)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.juz_number, juz.juzNumber),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.Slate900
                    )
                    if (isRead) {
                        KhatamDoneBadge(label = stringResource(R.string.khatam_completed))
                    }
                }
                startLabel?.let { label ->
                    Text(
                        text = stringResource(R.string.juz_starts_at, label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SaatColors.Slate500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                juz.versesCount?.let { count ->
                    Text(
                        text = pluralStringResource(R.plurals.juz_verse_count, count, count),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isRead) Color(0xFF0E5E42) else SaatColors.Teal,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isRead) Color(0xFF0E5E42) else SaatColors.Teal.copy(alpha = 0.10f))
                    .border(
                        width = if (isRead) 1.dp else 0.dp,
                        color = if (isRead) Color(0xFFFFD88A).copy(alpha = 0.7f) else Color.Transparent,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRead) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = if (isRead) stringResource(R.string.khatam_completed) else null,
                    tint = if (isRead) Color.White else SaatColors.Teal,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun KhatamDoneBadge(label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF073E2C), Color(0xFF146B4C))
                )
            )
            .border(1.dp, Color(0xFFFFD88A).copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(start = 4.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFD88A)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color(0xFF073E2C),
                modifier = Modifier.size(10.dp)
            )
        }
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun ChapterNumberBadge(number: Int) {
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
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (number >= 100) 11.sp else 12.sp,
                fontWeight = FontWeight.Bold
            ),
            color = SaatColors.Slate900
        )
    }
}
