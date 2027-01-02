package app.kamy.saatApp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.pressScale
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.audio.AmbienceMixRules
import app.kamy.saatApp.domain.audio.LofiAmbienceLayer
import app.kamy.saatApp.domain.audio.LofiAmbienceState
import app.kamy.saatApp.domain.audio.LofiMoodPreset
import app.kamy.saatApp.ui.feedback.rememberTapHaptic
import kotlin.math.roundToInt

private data class LayerVisualStyle(
    val icon: ImageVector,
    val accent: Color,
    val softBg: Color
)

private fun LofiAmbienceLayer.visualStyle(): LayerVisualStyle = when (this) {
    LofiAmbienceLayer.RAIN -> LayerVisualStyle(
        icon = Icons.Rounded.WaterDrop,
        accent = Color(0xFF2B6F82),
        softBg = Color(0xFFE7F2F5)
    )
    LofiAmbienceLayer.RIVER -> LayerVisualStyle(
        icon = Icons.Rounded.Waves,
        accent = Color(0xFF1D6F5B),
        softBg = Color(0xFFE4F2EE)
    )
    LofiAmbienceLayer.FIRE -> LayerVisualStyle(
        icon = Icons.Rounded.LocalFireDepartment,
        accent = Color(0xFFB96828),
        softBg = Color(0xFFFBF0E4)
    )
    LofiAmbienceLayer.NIGHT -> LayerVisualStyle(
        icon = Icons.Rounded.NightsStay,
        accent = Color(0xFF4B5685),
        softBg = Color(0xFFECEEF6)
    )
    LofiAmbienceLayer.LOFI_PAD -> LayerVisualStyle(
        icon = Icons.Rounded.GraphicEq,
        accent = Color(0xFF8C6B23),
        softBg = Color(0xFFF8F2E2)
    )
}

private fun LofiMoodPreset.visualStyle(): LayerVisualStyle = when (id) {
    "hujan_malam" -> LayerVisualStyle(
        icon = Icons.Rounded.WaterDrop,
        accent = Color(0xFF2B6F82),
        softBg = Color(0xFFE7F2F5)
    )
    "tepi_sungai" -> LayerVisualStyle(
        icon = Icons.Rounded.Waves,
        accent = Color(0xFF1D6F5B),
        softBg = Color(0xFFE4F2EE)
    )
    "unggun_tenang" -> LayerVisualStyle(
        icon = Icons.Rounded.LocalFireDepartment,
        accent = Color(0xFFB96828),
        softBg = Color(0xFFFBF0E4)
    )
    else -> LayerVisualStyle(
        icon = Icons.Rounded.AutoAwesome,
        accent = SaatColors.DeepEmerald,
        softBg = Color(0xFFE6EFEA)
    )
}

private fun LofiAmbienceLayer.localizedNameRes(): Int = when (this) {
    LofiAmbienceLayer.RAIN -> R.string.lofi_layer_rain_name
    LofiAmbienceLayer.RIVER -> R.string.lofi_layer_river_name
    LofiAmbienceLayer.FIRE -> R.string.lofi_layer_fire_name
    LofiAmbienceLayer.NIGHT -> R.string.lofi_layer_night_name
    LofiAmbienceLayer.LOFI_PAD -> R.string.lofi_layer_pad_name
}

private fun LofiMoodPreset.localizedTitleRes(): Int = when (id) {
    "hujan_malam" -> R.string.lofi_preset_hujan_malam
    "tepi_sungai" -> R.string.lofi_preset_tepi_sungai
    "unggun_tenang" -> R.string.lofi_preset_unggun_tenang
    else -> R.string.lofi_preset_fokus_penuh
}

/**
 * Reusable inline Lo-fi & nature ambience mixer used in both
 * the Audio & Tilawah bottom sheet and the floating player SleepTimerSheet.
 */
@Composable
fun LofiAmbienceMixerSection(
    ambienceState: LofiAmbienceState,
    onSelectLayerVolume: (LofiAmbienceLayer, Float) -> Unit,
    onSelectPreset: (LofiMoodPreset) -> Unit,
    onClearAmbience: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tapHaptic = rememberTapHaptic()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header with tactile icon badge and animated clear pill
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
                            colors = listOf(Color(0xFF114B3C), Color(0xFF0A2E25))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = SaatColors.Gold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = stringResource(R.string.lofi_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = (-0.2).sp
                    ),
                    color = SaatColors.Slate900
                )
                Text(
                    text = if (ambienceState.hasActiveLayers) {
                        stringResource(R.string.lofi_subtitle_active, ambienceState.activeLayerCount)
                    } else {
                        stringResource(R.string.lofi_subtitle_idle)
                    },
                    fontSize = 11.5.sp,
                    color = if (ambienceState.hasActiveLayers) SaatColors.DeepEmerald else SaatColors.Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AnimatedVisibility(
                visible = ambienceState.hasActiveLayers,
                enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.92f, animationSpec = tween(180, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.92f, animationSpec = tween(140))
            ) {
                val clearInteraction = remember { MutableInteractionSource() }
                Surface(
                    modifier = Modifier
                        .pressScale(clearInteraction, pressedScale = 0.95f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = null
                        ) {
                            tapHaptic()
                            onClearAmbience()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF9ECEA),
                    border = BorderStroke(1.dp, Color(0xFFEAC8C2))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.lofi_turn_off_all_cd),
                            tint = Color(0xFF9F3A2B),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.lofi_turn_off),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF9F3A2B)
                        )
                    }
                }
            }
        }

        // Balanced 2x2 Mood Preset Cards
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AmbienceMixRules.presets.chunked(2).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPresets.forEach { preset ->
                        MoodPresetCard(
                            preset = preset,
                            selected = ambienceState.activePresetId == preset.id,
                            onClick = {
                                tapHaptic()
                                onSelectPreset(preset)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPresets.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Grouped Layer Mixer Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE7E2D6)),
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                LofiAmbienceLayer.entries.forEachIndexed { index, layer ->
                    AmbienceLayerRow(
                        layer = layer,
                        volume = ambienceState.volumeOf(layer),
                        onVolumeChange = { onSelectLayerVolume(layer, it) },
                        onQuickToggle = { newVol ->
                            tapHaptic()
                            onSelectLayerVolume(layer, newVol)
                        }
                    )
                    if (index < LofiAmbienceLayer.entries.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(1.dp)
                                .background(Color(0xFFF1EDE3))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodPresetCard(
    preset: LofiMoodPreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = preset.visualStyle()
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) SaatColors.DeepEmerald else Color.White,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "preset_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SaatColors.Gold.copy(alpha = 0.72f) else Color(0xFFE5E0D4),
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "preset_border"
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) Color(0xFFFFFBF2) else SaatColors.Slate900,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "preset_title"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.14f) else style.softBg,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "preset_badge"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) SaatColors.Gold else style.accent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "preset_icon"
    )

    Surface(
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.96f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.25.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(preset.localizedTitleRes()),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.lofi_preset_sound_count, preset.volumes.size),
                    fontSize = 10.sp,
                    color = if (selected) Color(0xFFD7E4DF) else SaatColors.Slate500,
                    maxLines = 1
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(SaatColors.Gold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.lofi_preset_active_cd),
                        tint = SaatColors.DeepEmerald,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AmbienceLayerRow(
    layer: LofiAmbienceLayer,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    onQuickToggle: (Float) -> Unit
) {
    val style = layer.visualStyle()
    val active = volume > 0.01f
    var lastNonZeroVolume by remember { mutableFloatStateOf(0.45f) }
    if (volume > 0.05f) {
        lastNonZeroVolume = volume
    }

    val badgeBg by animateColorAsState(
        targetValue = if (active) style.accent else style.softBg,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "layer_badge_bg"
    )
    val badgeIconTint by animateColorAsState(
        targetValue = if (active) Color.White else style.accent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "layer_badge_tint"
    )
    val pillBg by animateColorAsState(
        targetValue = if (active) style.softBg else Color(0xFFF3F1EB),
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "layer_pill_bg"
    )
    val pillText by animateColorAsState(
        targetValue = if (active) style.accent else SaatColors.Slate500,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "layer_pill_text"
    )
    val iconInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tapping the icon toggles mute <-> restore previous volume immediately
        Box(
            modifier = Modifier
                .size(34.dp)
                .pressScale(iconInteraction, pressedScale = 0.90f)
                .clip(CircleShape)
                .background(badgeBg)
                .clickable(
                    interactionSource = iconInteraction,
                    indication = null
                ) {
                    onQuickToggle(if (active) 0f else lastNonZeroVolume)
                },
            contentAlignment = Alignment.Center
        ) {
            val layerLabel = stringResource(layer.localizedNameRes())
            Icon(
                imageVector = if (active) style.icon else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = stringResource(
                    if (active) R.string.lofi_mute_cd else R.string.lofi_unmute_cd,
                    layerLabel
                ),
                tint = badgeIconTint,
                modifier = Modifier.size(17.dp)
            )
        }

        val layerName = stringResource(layer.localizedNameRes())
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = layerName,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (active) SaatColors.Slate900 else SaatColors.Slate700,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(pillBg)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (!active) stringResource(R.string.lofi_off_label) else "${(volume * 100).roundToInt()}%",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = pillText
                    )
                }
            }

            TactileVolumeBar(
                value = volume,
                accent = style.accent,
                label = layerName,
                onValueChange = onVolumeChange
            )
        }
    }
}

/**
 * Custom 1:1 tactile horizontal volume bar replacing Material 3's vertical-bar Slider.
 * Supports instant tap-to-set, continuous drag tracking, and TalkBack progress actions.
 */
@Composable
private fun TactileVolumeBar(
    value: Float,
    accent: Color,
    label: String,
    onValueChange: (Float) -> Unit
) {
    val density = LocalDensity.current
    val thumbSize = 18.dp
    val trackHeight = 6.dp
    val clamped = value.coerceIn(0f, 1f)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    val thumbScale by animateFloatAsState(
        targetValue = if (clamped > 0.01f) 1.0f else 0.90f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "thumb_scale"
    )

    val volumeA11y = stringResource(R.string.lofi_volume_cd, label)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .semantics {
                contentDescription = volumeA11y
                progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f)
                setProgress { target ->
                    latestOnValueChange(target.coerceIn(0f, 1f))
                    true
                }
            }
            .pointerInput(label) {
                detectTapGestures { offset ->
                    val usableWidth = (size.width - with(density) { thumbSize.toPx() }).coerceAtLeast(1f)
                    val halfThumb = with(density) { thumbSize.toPx() / 2f }
                    val fraction = ((offset.x - halfThumb) / usableWidth).coerceIn(0f, 1f)
                    latestOnValueChange(fraction)
                }
            }
            .pointerInput(label) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val usableWidth = (size.width - with(density) { thumbSize.toPx() }).coerceAtLeast(1f)
                    val halfThumb = with(density) { thumbSize.toPx() / 2f }
                    val fraction = ((change.position.x - halfThumb) / usableWidth).coerceIn(0f, 1f)
                    latestOnValueChange(fraction)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val totalPx = with(density) { maxWidth.toPx() }
        val thumbPx = with(density) { thumbSize.toPx() }
        val usablePx = (totalPx - thumbPx).coerceAtLeast(0f)
        val thumbOffsetX = (usablePx * clamped).roundToInt()

        // Track background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(RoundedCornerShape(trackHeight / 2))
                .background(Color(0xFFECE9E0))
        ) {
            if (clamped > 0.005f) {
                val fillFraction = ((thumbOffsetX + thumbPx * 0.5f) / totalPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(trackHeight / 2))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(accent.copy(alpha = 0.72f), accent)
                            )
                        )
                )
            }
        }

        // Tactile circular thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffsetX, 0) }
                .size(thumbSize * thumbScale)
                .shadow(
                    elevation = if (clamped > 0.01f) 3.dp else 1.5.dp,
                    shape = CircleShape,
                    ambientColor = accent.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.14f)
                )
                .clip(CircleShape)
                .background(Color.White)
                .border(
                    width = if (clamped > 0.01f) 2.5.dp else 1.5.dp,
                    color = if (clamped > 0.01f) accent else Color(0xFFC5C0B4),
                    shape = CircleShape
                )
        )
    }
}
