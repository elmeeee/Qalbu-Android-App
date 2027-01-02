package app.kamy.saatApp.features.tools.dhikr

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.R
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.tasbih.TasbihAmbientMode
import app.kamy.saatApp.domain.tasbih.TasbihCustomRules
import app.kamy.saatApp.domain.tasbih.TasbihTheme
import kotlin.math.roundToInt

private fun TasbihTheme.nameRes(): Int = when (this) {
    TasbihTheme.NEBULA_GLASS -> R.string.tasbih_theme_nebula_name
    TasbihTheme.EMERALD_GOLD -> R.string.tasbih_theme_emerald_name
    TasbihTheme.PASTEL_2D -> R.string.tasbih_theme_pastel_name
}

private fun TasbihTheme.descRes(): Int = when (this) {
    TasbihTheme.NEBULA_GLASS -> R.string.tasbih_theme_nebula_desc
    TasbihTheme.EMERALD_GOLD -> R.string.tasbih_theme_emerald_desc
    TasbihTheme.PASTEL_2D -> R.string.tasbih_theme_pastel_desc
}

private fun TasbihAmbientMode.nameRes(): Int = when (this) {
    TasbihAmbientMode.NONE -> R.string.tasbih_ambient_none_name
    TasbihAmbientMode.TENANG -> R.string.tasbih_ambient_tenang_name
    TasbihAmbientMode.TEDUH -> R.string.tasbih_ambient_teduh_name
    TasbihAmbientMode.SYAHDU -> R.string.tasbih_ambient_syahdu_name
}

private fun TasbihAmbientMode.descRes(): Int = when (this) {
    TasbihAmbientMode.NONE -> R.string.tasbih_ambient_none_desc
    TasbihAmbientMode.TENANG -> R.string.tasbih_ambient_tenang_desc
    TasbihAmbientMode.TEDUH -> R.string.tasbih_ambient_teduh_desc
    TasbihAmbientMode.SYAHDU -> R.string.tasbih_ambient_syahdu_desc
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TasbihSettingsSheet(
    selectedTheme: TasbihTheme,
    currentTarget: Int,
    customTargets: List<Int>,
    ambientMode: TasbihAmbientMode,
    ambientVolume: Float,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onSelectTheme: (TasbihTheme) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onRequestAddTarget: () -> Unit,
    onRemoveCustomTarget: (Int) -> Unit,
    onSelectAmbientMode: (TasbihAmbientMode) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onRequestAddCustomDhikr: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.tasbih_settings_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // 1. Themes
            Text(
                text = stringResource(R.string.tasbih_theme_section),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TasbihTheme.entries.forEach { theme ->
                val selected = theme == selectedTheme
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTheme(theme) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) SaatColors.DeepEmerald.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) SaatColors.DeepEmerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThemeSwatch(theme = theme)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(theme.nameRes()), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(theme.descRes()), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (selected) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = SaatColors.DeepEmerald)
                        }
                    }
                }
            }

            HorizontalDivider()

            // 2. Cycle targets
            Text(
                text = stringResource(R.string.tasbih_target_section),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TasbihCustomRules.defaultTargets.forEach { t ->
                    FilterChip(
                        selected = t == currentTarget,
                        onClick = { onSelectTarget(t) },
                        label = { Text("$t×") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaatColors.DeepEmerald,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                customTargets.forEach { t ->
                    FilterChip(
                        selected = t == currentTarget,
                        onClick = { onSelectTarget(t) },
                        label = { Text("$t×") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.tasbih_remove_target_cd, t),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onRemoveCustomTarget(t) }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaatColors.DeepEmerald,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = onRequestAddTarget,
                    label = { Text(stringResource(R.string.tasbih_add_target_chip)) }
                )
            }

            HorizontalDivider()

            // 3. Ambient Zen Pad (zero-KB procedural audio)
            Text(
                text = stringResource(R.string.tasbih_ambient_section),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TasbihAmbientMode.entries.forEach { mode ->
                    FilterChip(
                        selected = mode == ambientMode,
                        onClick = { onSelectAmbientMode(mode) },
                        label = { Text(stringResource(mode.nameRes())) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaatColors.DeepEmerald,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            AnimatedVisibility(visible = ambientMode != TasbihAmbientMode.NONE) {
                Column {
                    Text(
                        text = "${stringResource(ambientMode.descRes())} · ${(ambientVolume * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = ambientVolume,
                        onValueChange = onAmbientVolumeChange,
                        valueRange = 0.05f..1.0f
                    )
                }
            }

            HorizontalDivider()

            // 4. Haptics & bead sound
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.tasbih_bead_sound_title), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(stringResource(R.string.tasbih_bead_sound_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = soundEnabled, onCheckedChange = onToggleSound)
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.tasbih_haptics_title), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(stringResource(R.string.tasbih_haptics_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = hapticsEnabled, onCheckedChange = onToggleHaptics)
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onRequestAddCustomDhikr()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.tasbih_add_custom_btn))
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ThemeSwatch(theme: TasbihTheme) {
    Image(
        painter = painterResource(theme.beadDrawable()),
        contentDescription = null,
        modifier = Modifier.size(38.dp),
        contentScale = ContentScale.Fit
    )
}
