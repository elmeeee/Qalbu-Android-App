package app.kamy.saatApp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            LofiAmbienceMixerSection(
                ambienceState = ambienceState,
                onSelectLayerVolume = onSelectLayerVolume,
                onSelectPreset = onSelectPreset,
                onClearAmbience = onClearAmbience
            )

            // Sleep Timer Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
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
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Timer Tidur Murottal",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.2).sp
                            ),
                            color = SaatColors.Slate900
                        )
                        Text(
                            text = when (currentMode) {
                                SleepTimerMode.DURATION -> {
                                    val secs = (remainingMs / 1000L).coerceAtLeast(0L)
                                    "Mengecil perlahan · sisa ${secs / 60}m ${secs % 60}d"
                                }
                                SleepTimerMode.END_OF_SURAH -> "Berhenti otomatis saat surah selesai"
                                SleepTimerMode.OFF -> "Suara mengecil perlahan 30 detik sebelum berhenti"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (currentMode != SleepTimerMode.OFF) SaatColors.DeepEmerald else SaatColors.Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Active timer banner
                if (currentMode != SleepTimerMode.OFF) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SaatColors.DeepEmerald,
                        border = BorderStroke(1.dp, SaatColors.Gold.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (currentMode == SleepTimerMode.END_OF_SURAH) {
                                    Icons.Rounded.AutoStories
                                } else {
                                    Icons.Rounded.Schedule
                                },
                                contentDescription = null,
                                tint = SaatColors.Gold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (currentMode) {
                                    SleepTimerMode.DURATION -> {
                                        val secs = (remainingMs / 1000L).coerceAtLeast(0L)
                                        val mm = secs / 60
                                        val ss = secs % 60
                                        "Timer aktif · ${mm.toString().padStart(2, '0')}:${ss.toString().padStart(2, '0')}"
                                    }
                                    SleepTimerMode.END_OF_SURAH -> "Berhenti di akhir surah"
                                    SleepTimerMode.OFF -> ""
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFFBF2),
                                modifier = Modifier.weight(1f)
                            )
                            val offInteraction = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .pressScale(offInteraction, pressedScale = 0.94f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .clickable(
                                        interactionSource = offInteraction,
                                        indication = null
                                    ) {
                                        tapHaptic()
                                        onTurnOff()
                                        onDismiss()
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Matikan timer",
                                    tint = Color(0xFFFFFBF2),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Matikan",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFFFBF2)
                                )
                            }
                        }
                    }
                }

                // Balanced 3x2 Timer Option Grid
                val timerOptions = buildList<TimerOptionItem> {
                    MurottalSleepTimerPolicy.presetMinutes.forEach { minutes ->
                        val label = if (minutes == 60) "1 jam" else "$minutes mnt"
                        add(
                            TimerOptionItem(
                                label = label,
                                icon = Icons.Rounded.Schedule,
                                selected = false,
                                onClick = {
                                    tapHaptic()
                                    onSelectMinutes(minutes)
                                    onDismiss()
                                }
                            )
                        )
                    }
                    add(
                        TimerOptionItem(
                            label = "Akhir surah",
                            icon = Icons.Rounded.AutoStories,
                            selected = currentMode == SleepTimerMode.END_OF_SURAH,
                            onClick = {
                                tapHaptic()
                                onSelectEndOfSurah()
                                onDismiss()
                            }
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

            Spacer(Modifier.height(8.dp))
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
