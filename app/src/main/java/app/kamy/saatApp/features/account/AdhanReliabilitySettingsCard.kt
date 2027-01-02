package app.kamy.saatApp.features.account

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.infrastructure.notifications.AdhanAlarmLog
import app.kamy.saatApp.infrastructure.notifications.AdhanReliabilityChecker
import app.kamy.saatApp.infrastructure.preferences.AdhanPreferencesStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AdhanReliabilitySettingsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val adhanPrefs = remember(context) { AdhanPreferencesStore(context.applicationContext) }

    val followDeviceVolume by adhanPrefs.followDeviceVolume.collectAsStateWithLifecycle()
    val customVolumeFraction by adhanPrefs.customVolumeFraction.collectAsStateWithLifecycle()
    val quietOnSilent by adhanPrefs.quietOnSilentRinger.collectAsStateWithLifecycle()
    val quietOnFriday by adhanPrefs.quietOnFridayJumuah.collectAsStateWithLifecycle()

    var status by remember { mutableStateOf(AdhanReliabilityChecker.check(context)) }
    var recentLogs by remember { mutableStateOf(AdhanAlarmLog.read(context).takeLast(5).reversed()) }
    var showChecklist by remember { mutableStateOf(status.hasIssues) }
    var showLogs by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = AdhanReliabilityChecker.check(context)
                recentLogs = AdhanAlarmLog.read(context).takeLast(5).reversed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val statusColor = if (status.hasIssues) Color(0xFFB45309) else SaatColors.DeepEmerald
    val statusBg = if (status.hasIssues) Color(0xFFFFF7ED) else SaatColors.DeepEmerald.copy(alpha = 0.08f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(statusBg)
                .clickable { showChecklist = !showChecklist }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (status.hasIssues) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (status.hasIssues) {
                        "${status.issueCount} pengaturan adzan perlu diperiksa"
                    } else {
                        "Izin & baterai untuk adzan siap"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor
                )
                Text(
                    text = if (status.recentlyHeldBack) {
                        "Adzan baru-baru ini sempat tertahan sistem"
                    } else {
                        "Ketuk untuk membuka checklist reliabilitas OEM"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor.copy(alpha = 0.85f)
                )
            }
            Icon(
                imageVector = if (showChecklist) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = statusColor
            )
        }

        AnimatedVisibility(visible = showChecklist) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PermissionRow(
                    title = "Notifikasi aktif",
                    granted = status.notificationsEnabled,
                    onFix = { runCatching { context.startActivity(AdhanReliabilityChecker.appNotificationSettingsIntent(context)) } }
                )
                PermissionRow(
                    title = "Channel suara adzan aktif",
                    granted = !status.ringChannelBlocked,
                    onFix = { runCatching { context.startActivity(AdhanReliabilityChecker.adhanChannelSettingsIntent(context)) } }
                )
                PermissionRow(
                    title = "Alarm akurat (exact alarm)",
                    granted = status.canScheduleExactAlarms,
                    onFix = { runCatching { context.startActivity(AdhanReliabilityChecker.exactAlarmSettingsIntent(context)) } }
                )
                PermissionRow(
                    title = "Layar penuh saat terkunci",
                    granted = status.canUseFullScreenIntent,
                    onFix = { runCatching { context.startActivity(AdhanReliabilityChecker.fullScreenIntentSettingsIntent(context)) } }
                )
                PermissionRow(
                    title = "Tanpa batasan baterai",
                    granted = status.ignoringBatteryOptimizations,
                    onFix = { runCatching { context.startActivity(AdhanReliabilityChecker.batteryOptimizationIntent(context)) } }
                )
                TextButton(
                    onClick = { runCatching { context.startActivity(AdhanReliabilityChecker.oemAutoStartIntent(context)) } },
                    colors = ButtonDefaults.textButtonColors(contentColor = SaatColors.DeepEmerald)
                ) {
                    Text("Buka pengaturan mulai otomatis OEM")
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        SwitchSettingRow(
            title = "Ikut volume alarm HP",
            subtitle = if (followDeviceVolume) "Memakai level volume alarm perangkat" else "Volume khusus saat adzan berkumandang",
            checked = followDeviceVolume,
            onCheckedChange = { adhanPrefs.setFollowDeviceVolume(it) }
        )

        AnimatedVisibility(visible = !followDeviceVolume) {
            Column {
                Text(
                    text = "Volume adzan khusus: ${(customVolumeFraction * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = customVolumeFraction,
                    onValueChange = { adhanPrefs.setCustomVolumeFraction(it) },
                    valueRange = 0.1f..1.0f
                )
            }
        }

        SwitchSettingRow(
            title = "Hormati mode senyap & getar",
            subtitle = "Getar saat mode getar, diam saat mode senyap",
            checked = quietOnSilent,
            onCheckedChange = { adhanPrefs.setQuietOnSilentRinger(it) }
        )

        SwitchSettingRow(
            title = "Mode tenang Salat Jumat",
            subtitle = "Ubah adzan Dzuhur hari Jumat menjadi notifikasi",
            checked = quietOnFriday,
            onCheckedChange = { adhanPrefs.setQuietOnFridayJumuah(it) }
        )

        if (recentLogs.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogs = !showLogs }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Diagnostik alarm terbaru (${recentLogs.size})",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (showLogs) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null
                )
            }
            AnimatedVisibility(visible = showLogs) {
                val fmt = remember { SimpleDateFormat("dd/MM HH:mm:ss", Locale.US) }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    recentLogs.forEach { entry ->
                        val delaySuffix = entry.delayMs?.let { " · ${it}ms" }.orEmpty()
                        Text(
                            text = "${fmt.format(Date(entry.timestampMs))} [${entry.stage}] ${entry.prayer} ${entry.detail}$delaySuffix",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (granted) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
            contentDescription = null,
            tint = if (granted) SaatColors.DeepEmerald else Color(0xFFB45309),
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        if (!granted) {
            TextButton(onClick = onFix) {
                Text("Atur")
            }
        }
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
