package app.kamy.saatApp.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.pressScale
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.audio.LofiAmbienceLayer
import app.kamy.saatApp.domain.audio.LofiAmbienceState
import app.kamy.saatApp.domain.audio.LofiMoodPreset
import app.kamy.saatApp.domain.audio.MurottalSleepTimerPolicy
import app.kamy.saatApp.domain.audio.SleepTimerMode
import app.kamy.saatApp.ui.feedback.rememberTapHaptic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(
    currentMode: SleepTimerMode,
    remainingMs: Long,
    ambienceState: LofiAmbienceState,
    onSelectLayerVolume: (LofiAmbienceLayer, Float) -> Unit,
    onSelectPreset: (LofiMoodPreset) -> Unit,
    onClearAmbience: () -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onSelectEndOfSurah: () -> Unit,
    onTurnOff: () -> Unit,
    onDismiss: () -> Unit
) {
    val tapHaptic = rememberTapHaptic()
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Suara Alam, 1 = Timer Tidur

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFFF6F3EB),
        scrimColor = Color.Black.copy(alpha = 0.42f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFC9C4B6))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 4.dp, bottom = 14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Compact segmented tab pill (keeps sheet ~half-screen instead of full-screen)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFECE8DC),
                border = BorderStroke(1.dp, Color(0xFFE0DACB))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val soundBadge = if (ambienceState.hasActiveLayers) " (${ambienceState.activeLayerCount})" else ""
                    val timerBadge = if (currentMode != SleepTimerMode.OFF) " •" else ""
                    SheetSegmentTab(
                        label = stringResource(R.string.sleep_tab_ambience) + soundBadge,
                        icon = Icons.Rounded.GraphicEq,
                        selected = selectedTab == 0,
                        onClick = {
                            tapHaptic()
                            selectedTab = 0
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SheetSegmentTab(
                        label = stringResource(R.string.sleep_tab_timer) + timerBadge,
                        icon = Icons.Rounded.Bedtime,
                        selected = selectedTab == 1,
                        onClick = {
                            tapHaptic()
                            selectedTab = 1
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(tween(170, easing = FastOutSlowInEasing))
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "sleep_sheet_tab"
            ) { tab ->
                if (tab == 0) {
                    LofiAmbienceMixerSection(
                        ambienceState = ambienceState,
                        onSelectLayerVolume = onSelectLayerVolume,
                        onSelectPreset = onSelectPreset,
                        onClearAmbience = onClearAmbience
                    )
                } else {
                    SleepTimerTabContent(
                        currentMode = currentMode,
                        remainingMs = remainingMs,
                        onSelectMinutes = { mins ->
                            tapHaptic()
                            onSelectMinutes(mins)
                            onDismiss()
                        },
                        onSelectEndOfSurah = {
                            tapHaptic()
                            onSelectEndOfSurah()
                            onDismiss()
                        },
                        onTurnOff = {
                            tapHaptic()
                            onTurnOff()
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetSegmentTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) SaatColors.DeepEmerald else Color.Transparent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "seg_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color(0xFFFFFBF2) else SaatColors.Slate700,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "seg_fg"
    )

    Row(
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 9.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) SaatColors.Gold else SaatColors.Slate500,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SleepTimerTabContent(
    currentMode: SleepTimerMode,
    remainingMs: Long,
    onSelectMinutes: (Int) -> Unit,
    onSelectEndOfSurah: () -> Unit,
    onTurnOff: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF28375A), Color(0xFF1A243C))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bedtime,
                    contentDescription = null,
                    tint = SaatColors.Gold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sleep_timer_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = (-0.2).sp
                    ),
                    color = SaatColors.Slate900
                )
                Text(
                    text = when (currentMode) {
                        SleepTimerMode.DURATION -> {
                            val secs = (remainingMs / 1000L).coerceAtLeast(0L)
                            stringResource(R.string.sleep_timer_desc_duration, secs / 60, secs % 60)
                        }
                        SleepTimerMode.END_OF_SURAH -> stringResource(R.string.sleep_timer_desc_end_of_surah)
                        SleepTimerMode.OFF -> stringResource(R.string.sleep_timer_desc_off)
                    },
                    fontSize = 11.5.sp,
                    color = if (currentMode != SleepTimerMode.OFF) SaatColors.DeepEmerald else SaatColors.Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (currentMode != SleepTimerMode.OFF) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SaatColors.DeepEmerald,
                border = BorderStroke(1.dp, SaatColors.Gold.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Icon(
                        imageVector = if (currentMode == SleepTimerMode.END_OF_SURAH) {
                            Icons.Rounded.AutoStories
                        } else {
                            Icons.Rounded.Schedule
                        },
                        contentDescription = null,
                        tint = SaatColors.Gold,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = when (currentMode) {
                            SleepTimerMode.DURATION -> {
                                val secs = (remainingMs / 1000L).coerceAtLeast(0L)
                                val mm = secs / 60
                                val ss = secs % 60
                                val formatted = "${mm.toString().padStart(2, '0')}:${ss.toString().padStart(2, '0')}"
                                stringResource(R.string.sleep_timer_active_duration, formatted)
                            }
                            SleepTimerMode.END_OF_SURAH -> stringResource(R.string.sleep_timer_active_end_of_surah)
                            SleepTimerMode.OFF -> ""
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFFBF2),
                        modifier = Modifier.weight(1f)
                    )
                    val offInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .pressScale(offInteraction, pressedScale = 0.94f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(
                                interactionSource = offInteraction,
                                indication = null,
                                onClick = onTurnOff
                            )
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.sleep_timer_turn_off),
                            tint = Color(0xFFFFFBF2),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.lofi_turn_off),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFFFBF2)
                        )
                    }
                }
            }
        }

        val oneHourLabel = stringResource(R.string.sleep_timer_one_hour)
        val endOfSurahLabel = stringResource(R.string.sleep_timer_end_of_surah)
        val timerOptions = buildList<TimerOptionItem> {
            MurottalSleepTimerPolicy.presetMinutes.forEach { minutes ->
                add(
                    TimerOptionItem(
                        label = if (minutes == 60) oneHourLabel else stringResource(R.string.sleep_timer_minutes, minutes),
                        icon = Icons.Rounded.Schedule,
                        selected = false,
                        onClick = { onSelectMinutes(minutes) }
                    )
                )
            }
            add(
                TimerOptionItem(
                    label = endOfSurahLabel,
                    icon = Icons.Rounded.AutoStories,
                    selected = currentMode == SleepTimerMode.END_OF_SURAH,
                    onClick = onSelectEndOfSurah
                )
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            timerOptions.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        TimerOptionTile(
                            item = item,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class TimerOptionItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit
)

@Composable
private fun TimerOptionTile(
    item: TimerOptionItem,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (item.selected) SaatColors.DeepEmerald else Color.White,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "timer_tile_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (item.selected) SaatColors.Gold.copy(alpha = 0.72f) else Color(0xFFE5E0D4),
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "timer_tile_border"
    )
    val contentColor by animateColorAsState(
        targetValue = if (item.selected) Color(0xFFFFFBF2) else SaatColors.Slate900,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "timer_tile_fg"
    )

    Surface(
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.96f)
            .clip(RoundedCornerShape(15.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = item.onClick
            ),
        shape = RoundedCornerShape(15.dp),
        color = bgColor,
        border = BorderStroke(if (item.selected) 1.25.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.selected) Color.White.copy(alpha = 0.14f) else Color(0xFFF0EFE8)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.selected) Icons.Rounded.Check else item.icon,
                    contentDescription = null,
                    tint = if (item.selected) SaatColors.Gold else Color(0xFF28375A),
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = item.label,
                fontSize = 12.5.sp,
                fontWeight = if (item.selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
