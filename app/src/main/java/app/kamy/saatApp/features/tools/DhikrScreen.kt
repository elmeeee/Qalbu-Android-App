package app.kamy.saatApp.features.tools

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.MusicOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.pressScale
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.design.theme.SaatSpacing
import app.kamy.saatApp.domain.tasbih.CustomDhikr
import app.kamy.saatApp.domain.tasbih.TasbihAmbientMode
import app.kamy.saatApp.domain.tasbih.TasbihGeometry
import app.kamy.saatApp.domain.tasbih.TasbihTheme
import app.kamy.saatApp.features.tools.dhikr.AddCustomTargetDialog
import app.kamy.saatApp.features.tools.dhikr.CurvedTasbihView
import app.kamy.saatApp.features.tools.dhikr.CustomDhikrEditorDialog
import app.kamy.saatApp.features.tools.dhikr.TasbihSettingsSheet
import app.kamy.saatApp.features.tools.dhikr.rememberAmbientZenPlayer
import app.kamy.saatApp.infrastructure.preferences.DhikrPreset
import app.kamy.saatApp.infrastructure.preferences.DhikrStore
import app.kamy.saatApp.infrastructure.preferences.OnboardingStore
import java.util.Calendar
import app.kamy.saatApp.ui.components.CoachMarkOverlay
import app.kamy.saatApp.ui.components.coachMarkTarget
import app.kamy.saatApp.ui.components.rememberCoachMarkState
import app.kamy.saatApp.ui.feedback.rememberConfirmHaptic
import app.kamy.saatApp.ui.feedback.rememberTapHaptic
import app.kamy.saatApp.ui.feedback.rememberTasbihSoundPlayer
import app.kamy.saatApp.ui.layout.tabContentStatusBarInset
import kotlinx.coroutines.launch

private data class DhikrDisplayItem(
    val id: String,
    val chipLabel: String,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val defaultTarget: Int,
    val customSource: CustomDhikr? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DhikrScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onboardingStore = remember(context) { OnboardingStore.from(context) }
    val coachMarkState = rememberCoachMarkState()
    val tapHaptic = rememberTapHaptic()
    val confirmHaptic = rememberConfirmHaptic()
    val soundPlayer = rememberTasbihSoundPlayer()
    val scope = rememberCoroutineScope()

    var customDhikrList by remember { mutableStateOf(DhikrStore.customDhikrList(context)) }
    var customTargets by remember { mutableStateOf(DhikrStore.customTargets(context)) }
    var targetVersion by remember { mutableIntStateOf(0) }
    var sessionVersion by remember { mutableIntStateOf(0) }
    var pulseKey by remember { mutableIntStateOf(0) }
    val chipListState = rememberLazyListState()

    val customFallbackMeaning = stringResource(R.string.tasbih_custom_meaning_fallback)
    val allItems = remember(customDhikrList, context, customFallbackMeaning) {
        val builtIn = DhikrStore.presets.map { preset ->
            DhikrDisplayItem(
                id = preset.id,
                chipLabel = dhikrLabel(context, preset),
                arabic = preset.arabic,
                transliteration = dhikrString(context, preset.transliterationResKey),
                meaning = dhikrString(context, preset.meaningResKey),
                defaultTarget = preset.target
            )
        }
        val custom = customDhikrList.map { item ->
            DhikrDisplayItem(
                id = item.id,
                chipLabel = item.latin,
                arabic = item.arabic,
                transliteration = item.latin,
                meaning = item.meaning.ifBlank { customFallbackMeaning },
                defaultTarget = item.target,
                customSource = item
            )
        }
        builtIn + custom
    }

    val pagerState = rememberPagerState(initialPage = 0) { allItems.size.coerceAtLeast(1) }
    val selectedIndex = pagerState.currentPage.coerceIn(0, (allItems.size - 1).coerceAtLeast(0))
    val activeItem = allItems[selectedIndex]
    val activeTarget = remember(activeItem.id, activeItem.defaultTarget, targetVersion) {
        DhikrStore.targetFor(context, activeItem.id, activeItem.defaultTarget)
    }
    val currentPresetCount = remember(activeItem.id, sessionVersion) {
        DhikrStore.sessionCount(context, activeItem.id)
    }

    var showResetBottomSheet by remember { mutableStateOf(false) }
    var showEndBottomSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAddTargetDialog by remember { mutableStateOf(false) }
    var editingCustomDhikr by remember { mutableStateOf<CustomDhikr?>(null) }
    var showAddCustomDhikrDialog by remember { mutableStateOf(false) }

    var selectedTheme by remember { mutableStateOf(DhikrStore.selectedTheme(context)) }
    var soundEnabled by remember { mutableStateOf(DhikrStore.isSoundEnabled(context)) }
    var hapticsEnabled by remember { mutableStateOf(DhikrStore.isHapticsEnabled(context)) }
    var ambientMode by remember { mutableStateOf(DhikrStore.ambientMode(context)) }
    var ambientVolume by remember { mutableStateOf(DhikrStore.ambientVolume(context)) }
    val skyMood = remember { TasbihGeometry.skyMoodForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Zero-KB procedural ambient meditation pad (auto-released when leaving screen)
    rememberAmbientZenPlayer(mode = ambientMode, volume = ambientVolume)

    LaunchedEffect(Unit) {
        if (!onboardingStore.hasShownDhikrCoachMark()) {
            kotlinx.coroutines.delay(500)
            onboardingStore.markDhikrCoachMarkShown()
            coachMarkState.show()
        }
    }

    LaunchedEffect(selectedIndex) {
        chipListState.animateScrollToItem(selectedIndex)
    }

    LaunchedEffect(pulseKey) {
        if (pulseKey > 0) {
            kotlinx.coroutines.delay(120)
            pulseKey = 0
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SaatColors.HomeBg)
                .navigationBarsPadding()
        ) {
            // Unified Top Bar with quick Ambient Music toggle & Tasbih Settings trigger
            val themeLabel = stringResource(
                when (selectedTheme) {
                    TasbihTheme.NEBULA_GLASS -> R.string.tasbih_theme_nebula_name
                    TasbihTheme.EMERALD_GOLD -> R.string.tasbih_theme_emerald_name
                    TasbihTheme.PASTEL_2D -> R.string.tasbih_theme_pastel_name
                }
            )
            val ambientLabel = stringResource(
                when (ambientMode) {
                    TasbihAmbientMode.NONE -> R.string.tasbih_ambient_none_name
                    TasbihAmbientMode.TENANG -> R.string.tasbih_ambient_tenang_name
                    TasbihAmbientMode.TEDUH -> R.string.tasbih_ambient_teduh_name
                    TasbihAmbientMode.SYAHDU -> R.string.tasbih_ambient_syahdu_name
                }
            )
            val moodLabel = stringResource(
                when (skyMood) {
                    app.kamy.saatApp.domain.tasbih.TasbihSkyMood.SUBUH -> R.string.tasbih_mood_subuh
                    app.kamy.saatApp.domain.tasbih.TasbihSkyMood.DZUHUR -> R.string.tasbih_mood_dzuhur
                    app.kamy.saatApp.domain.tasbih.TasbihSkyMood.ASHAR -> R.string.tasbih_mood_ashar
                    app.kamy.saatApp.domain.tasbih.TasbihSkyMood.MAGHRIB -> R.string.tasbih_mood_maghrib
                    app.kamy.saatApp.domain.tasbih.TasbihSkyMood.ISYA -> R.string.tasbih_mood_isya
                }
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                app.kamy.saatApp.features.tools.components.SpiritualToolTopBar(
                    title = stringResource(R.string.dhikr_title),
                    subtitle = if (ambientMode != TasbihAmbientMode.NONE) {
                        "$themeLabel · $ambientLabel"
                    } else {
                        "$themeLabel · $moodLabel"
                    },
                    onBack = onBack
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val modes = TasbihAmbientMode.entries
                            val next = modes[(modes.indexOf(ambientMode) + 1) % modes.size]
                            ambientMode = next
                            DhikrStore.setAmbientMode(context, next)
                        }
                    ) {
                        Icon(
                            imageVector = if (ambientMode == TasbihAmbientMode.NONE) Icons.Outlined.MusicOff else Icons.Outlined.MusicNote,
                            contentDescription = stringResource(R.string.tasbih_ambient_toggle_cd),
                            tint = if (ambientMode == TasbihAmbientMode.NONE) SaatColors.Slate500 else SaatColors.DeepEmerald
                        )
                    }
                    IconButton(onClick = { showSettingsSheet = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.tasbih_settings_cd),
                            tint = SaatColors.DeepEmerald
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Top Category Chips for Built-in + Custom Dhikr
            LazyRow(
                state = chipListState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(allItems, key = { _, it -> it.id }) { index, item ->
                    FilterChip(
                        selected = index == selectedIndex,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        label = { Text(item.chipLabel, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaatColors.DeepEmerald,
                            selectedLabelColor = SaatColors.PureWhite
                        )
                    )
                }
                item(key = "add_custom") {
                    FilterChip(
                        selected = false,
                        onClick = { showAddCustomDhikrDialog = true },
                        label = { Text(stringResource(R.string.tasbih_add_dhikr_chip)) },
                        leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Main Content Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val item = allItems.getOrNull(pageIndex) ?: return@HorizontalPager
                val pageTarget = remember(item.id, item.defaultTarget, targetVersion) {
                    DhikrStore.targetFor(context, item.id, item.defaultTarget)
                }
                val pageCount = remember(item.id, sessionVersion) {
                    DhikrStore.sessionCount(context, item.id)
                }
                val todayCount = remember(item.id, sessionVersion) {
                    DhikrStore.todayCount(context, item.id)
                }
                val totalCount = remember(item.id, sessionVersion) {
                    DhikrStore.totalCount(context, item.id)
                }
                val cycle = TasbihGeometry.cycleNumber(pageCount, pageTarget)
                val leftCount = (pageTarget - (pageCount % pageTarget).let { if (pageCount > 0 && it == 0) pageTarget else it }).coerceAtLeast(0)
                val progress = TasbihGeometry.cycleProgress(pageCount, pageTarget)
                val animatedBarProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    label = "dhikr_bar_progress"
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Header content keeps comfortable horizontal margin
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Arabic (if present)
                        if (item.arabic.isNotBlank()) {
                            Text(
                                text = item.arabic,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 29.sp, lineHeight = 44.sp),
                                color = SaatColors.DeepEmerald,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                        }

                        // 2. Transliteration & Meaning (+ edit button for custom dhikr)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = item.transliteration,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SaatColors.Teal,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            item.customSource?.let { custom ->
                                Spacer(Modifier.width(4.dp))
                                IconButton(
                                    onClick = { editingCustomDhikr = custom },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = stringResource(R.string.tasbih_edit_custom_cd),
                                        tint = SaatColors.Slate500,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.meaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = SaatColors.Slate500,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(12.dp))

                        // 3. Target, Stats & Page Nav
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (pageIndex > 0) {
                                IconButton(
                                    onClick = { scope.launch { pagerState.animateScrollToPage(pageIndex - 1) } },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Previous",
                                        tint = SaatColors.Slate500,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                            }

                            Text(
                                text = stringResource(R.string.tasbih_target_remaining, pageTarget, leftCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = SaatColors.Slate700,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.clickable { showSettingsSheet = true }
                            )

                            if (pageIndex < allItems.size - 1) {
                                Spacer(Modifier.width(6.dp))
                                IconButton(
                                    onClick = { scope.launch { pagerState.animateScrollToPage(pageIndex + 1) } },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Next",
                                        tint = SaatColors.Slate500,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.tasbih_stats_summary, cycle, todayCount, totalCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = SaatColors.Slate500.copy(alpha = 0.88f)
                        )

                        Spacer(Modifier.height(8.dp))

                        // 4. Smooth gapless progress bar (no M3 stop dot)
                        LinearProgressIndicator(
                            progress = { animatedBarProgress },
                            modifier = Modifier
                                .fillMaxWidth(0.66f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = SaatColors.Teal,
                            trackColor = SaatColors.DeepEmerald.copy(alpha = 0.10f),
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // 5. Full-bleed edge-to-edge frameless Curved Tasbih (zero horizontal padding)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(292.dp)
                            .coachMarkTarget(
                                coachMarkState,
                                0,
                                R.string.coach_mark_dhikr_title,
                                R.string.coach_mark_dhikr_desc
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CurvedTasbihView(
                            count = pageCount,
                            target = pageTarget,
                            theme = selectedTheme,
                            skyMood = skyMood,
                            pulseKey = if (pageIndex == selectedIndex) pulseKey else 0,
                            modifier = Modifier.fillMaxSize(),
                            onTap = {
                                val newCount = DhikrStore.increment(context, item.id)
                                sessionVersion++
                                pulseKey++
                                if (hapticsEnabled) tapHaptic()
                                if (soundEnabled) soundPlayer.playClick()

                                if (newCount > 0 && newCount % pageTarget == 0) {
                                    if (hapticsEnabled) confirmHaptic()
                                    if (soundEnabled) soundPlayer.playStop()
                                    app.kamy.saatApp.infrastructure.widget.TasbihWidgetProvider.update(context)
                                }
                            },
                            onDecrement = {
                                if (pageCount > 0) {
                                    DhikrStore.decrement(context, item.id)
                                    sessionVersion++
                                    if (hapticsEnabled) tapHaptic()
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Action Buttons (-1, Reset & Finish)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val minusInteraction = remember { MutableInteractionSource() }
                    Surface(
                        modifier = Modifier
                            .width(68.dp)
                            .height(52.dp)
                            .pressScale(minusInteraction, pressedScale = 0.95f)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = minusInteraction,
                                indication = null,
                                enabled = currentPresetCount > 0
                            ) {
                                DhikrStore.decrement(context, activeItem.id)
                                sessionVersion++
                                if (hapticsEnabled) tapHaptic()
                                app.kamy.saatApp.infrastructure.widget.TasbihWidgetProvider.update(context)
                            },
                        shape = RoundedCornerShape(26.dp),
                        color = SaatColors.PureWhite,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "-1",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (currentPresetCount > 0) SaatColors.DeepEmerald else SaatColors.Slate500.copy(alpha = 0.4f)
                            )
                        }
                    }

                    val resetInteraction = remember { MutableInteractionSource() }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .pressScale(resetInteraction, pressedScale = 0.96f)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = resetInteraction,
                                indication = null
                            ) { showResetBottomSheet = true },
                        shape = RoundedCornerShape(26.dp),
                        color = SaatColors.PureWhite,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.tasbih_reset_button),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = SaatColors.DeepEmerald
                            )
                        }
                    }

                    val endInteraction = remember { MutableInteractionSource() }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .pressScale(endInteraction, pressedScale = 0.96f)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = endInteraction,
                                indication = null
                            ) { showEndBottomSheet = true },
                        shape = RoundedCornerShape(26.dp),
                        color = SaatColors.DeepEmerald,
                        shadowElevation = 3.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.tasbih_end_button),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFFBF2)
                            )
                        }
                    }
                }
            }
        }

        CoachMarkOverlay(state = coachMarkState, onDismiss = { coachMarkState.skip() })

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 72.dp)
        )

        if (showSettingsSheet) {
            TasbihSettingsSheet(
                selectedTheme = selectedTheme,
                currentTarget = activeTarget,
                customTargets = customTargets,
                ambientMode = ambientMode,
                ambientVolume = ambientVolume,
                soundEnabled = soundEnabled,
                hapticsEnabled = hapticsEnabled,
                onSelectTheme = { theme ->
                    selectedTheme = theme
                    DhikrStore.setSelectedTheme(context, theme)
                },
                onSelectTarget = { newTarget ->
                    DhikrStore.setTargetFor(context, activeItem.id, newTarget)
                    targetVersion++
                },
                onRequestAddTarget = { showAddTargetDialog = true },
                onRemoveCustomTarget = { targetToRemove ->
                    customTargets = DhikrStore.removeCustomTarget(context, targetToRemove)
                },
                onSelectAmbientMode = { mode ->
                    ambientMode = mode
                    DhikrStore.setAmbientMode(context, mode)
                },
                onAmbientVolumeChange = { vol ->
                    ambientVolume = vol
                    DhikrStore.setAmbientVolume(context, vol)
                },
                onToggleSound = { enabled ->
                    soundEnabled = enabled
                    DhikrStore.setSoundEnabled(context, enabled)
                },
                onToggleHaptics = { enabled ->
                    hapticsEnabled = enabled
                    DhikrStore.setHapticsEnabled(context, enabled)
                },
                onRequestAddCustomDhikr = { showAddCustomDhikrDialog = true },
                onDismiss = { showSettingsSheet = false }
            )
        }

        if (showAddTargetDialog) {
            AddCustomTargetDialog(
                onAdd = { value ->
                    customTargets = DhikrStore.addCustomTarget(context, value)
                    DhikrStore.setTargetFor(context, activeItem.id, value)
                    targetVersion++
                },
                onDismiss = { showAddTargetDialog = false }
            )
        }

        if (showAddCustomDhikrDialog || editingCustomDhikr != null) {
            CustomDhikrEditorDialog(
                existing = editingCustomDhikr,
                onSave = { saved ->
                    customDhikrList = DhikrStore.saveCustomDhikr(context, saved)
                    DhikrStore.setTargetFor(context, saved.id, saved.target)
                    targetVersion++
                },
                onDelete = { deleteId ->
                    customDhikrList = DhikrStore.deleteCustomDhikr(context, deleteId)
                    sessionVersion++
                },
                onDismiss = {
                    showAddCustomDhikrDialog = false
                    editingCustomDhikr = null
                }
            )
        }

        // Bottom Sheets for Reset and End
        val resetMessage = stringResource(R.string.tasbih_reset_snackbar)
        val undoLabel = stringResource(R.string.tasbih_undo)
        if (showResetBottomSheet) {
            TasbihResetBottomSheet(
                count = currentPresetCount,
                onDismiss = { showResetBottomSheet = false },
                onConfirmReset = {
                    val previousCount = currentPresetCount
                    val targetItemId = activeItem.id
                    DhikrStore.resetSession(context, targetItemId)
                    sessionVersion++
                    showResetBottomSheet = false
                    app.kamy.saatApp.infrastructure.widget.TasbihWidgetProvider.update(context)
                    if (previousCount > 0) {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar(
                                message = resetMessage,
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                DhikrStore.setSessionCount(context, targetItemId, previousCount)
                                sessionVersion++
                                app.kamy.saatApp.infrastructure.widget.TasbihWidgetProvider.update(context)
                            }
                        }
                    }
                }
            )
        }

        if (showEndBottomSheet) {
            TasbihEndBottomSheet(
                count = currentPresetCount,
                onDismiss = { showEndBottomSheet = false },
                onConfirmEnd = {
                    DhikrStore.resetSession(context, activeItem.id)
                    sessionVersion++
                    showEndBottomSheet = false
                    onBack()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasbihResetBottomSheet(
    count: Int,
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SaatColors.PureWhite,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.tasbih_reset_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SaatColors.Slate900,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFAF7F2),
                border = BorderStroke(1.dp, Color(0xFFF3EFE6))
            ) {
                Text(
                    text = stringResource(R.string.tasbih_reset_dialog_desc, count),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SaatColors.Slate700,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onConfirmReset,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaatColors.DeepEmerald,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = stringResource(R.string.tasbih_reset_dialog_confirm),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = SaatColors.Slate700
                    )
                ) {
                    Text(
                        text = stringResource(R.string.tasbih_reset_dialog_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasbihEndBottomSheet(
    count: Int,
    onDismiss: () -> Unit,
    onConfirmEnd: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SaatColors.PureWhite,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.tasbih_end_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SaatColors.Slate900,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFAF7F2),
                border = BorderStroke(1.dp, Color(0xFFF3EFE6))
            ) {
                Text(
                    text = stringResource(R.string.tasbih_end_dialog_desc, count),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SaatColors.Slate700,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onConfirmEnd,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaatColors.DeepEmerald,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = stringResource(R.string.tasbih_end_dialog_confirm),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = SaatColors.Slate700
                    )
                ) {
                    Text(
                        text = stringResource(R.string.tasbih_end_dialog_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun dhikrLabel(context: android.content.Context, preset: DhikrPreset): String =
    dhikrString(context, preset.labelResKey)

private fun dhikrString(context: android.content.Context, key: String): String =
    when (key) {
        "dhikr_subhanallah" -> context.getString(R.string.dhikr_subhanallah)
        "dhikr_alhamdulillah" -> context.getString(R.string.dhikr_alhamdulillah)
        "dhikr_allahuakbar" -> context.getString(R.string.dhikr_allahuakbar)
        "dhikr_istighfar" -> context.getString(R.string.dhikr_istighfar)
        "dhikr_salawat" -> context.getString(R.string.dhikr_salawat)
        "dhikr_translit_subhanallah" -> context.getString(R.string.dhikr_translit_subhanallah)
        "dhikr_translit_alhamdulillah" -> context.getString(R.string.dhikr_translit_alhamdulillah)
        "dhikr_translit_allahuakbar" -> context.getString(R.string.dhikr_translit_allahuakbar)
        "dhikr_translit_istighfar" -> context.getString(R.string.dhikr_translit_istighfar)
        "dhikr_translit_salawat" -> context.getString(R.string.dhikr_translit_salawat)
        "dhikr_meaning_subhanallah" -> context.getString(R.string.dhikr_meaning_subhanallah)
        "dhikr_meaning_alhamdulillah" -> context.getString(R.string.dhikr_meaning_alhamdulillah)
        "dhikr_meaning_allahuakbar" -> context.getString(R.string.dhikr_meaning_allahuakbar)
        "dhikr_meaning_istighfar" -> context.getString(R.string.dhikr_meaning_istighfar)
        "dhikr_meaning_salawat" -> context.getString(R.string.dhikr_meaning_salawat)
        else -> key
    }
