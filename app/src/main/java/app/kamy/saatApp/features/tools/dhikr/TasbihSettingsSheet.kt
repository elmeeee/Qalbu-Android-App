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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.tasbih.TasbihAmbientMode
import app.kamy.saatApp.domain.tasbih.TasbihCustomRules
import app.kamy.saatApp.domain.tasbih.TasbihTheme
import kotlin.math.roundToInt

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
                text = "Pengaturan Tasbih",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // 1. Themes
            Text(
                text = "Tema Visual",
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
                            Text(theme.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(theme.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                text = "Target Siklus",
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
                                contentDescription = "Hapus target $t",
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
                    label = { Text("+ Target") }
                )
            }

            HorizontalDivider()

            // 3. Ambient Zen Pad (zero-KB procedural audio)
            Text(
                text = "Musik Latar Meditasi (Tanpa Vokal & Perkusi)",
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
                        label = { Text(mode.displayName) },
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
                        text = "${ambientMode.description} · ${(ambientVolume * 100).roundToInt()}%",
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
                    Text("Suara butir", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Bunyi klik lembut tiap butir bergeser", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = soundEnabled, onCheckedChange = onToggleSound)
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Getaran halus", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Umpan balik haptik saat tap & selesai siklus", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Text("Tambah Zikir Pribadi")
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
