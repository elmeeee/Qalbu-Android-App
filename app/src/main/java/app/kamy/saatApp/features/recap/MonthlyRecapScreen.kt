package app.kamy.saatApp.features.recap

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.model.OptionalWorshipHabit
import app.kamy.saatApp.domain.recap.DailyRecapRecord
import app.kamy.saatApp.domain.recap.MonthlyRecap
import app.kamy.saatApp.domain.recap.MonthlyRecapCalculator
import app.kamy.saatApp.features.personaljourney.PersonalJourneyStore
import app.kamy.saatApp.infrastructure.preferences.PrayerTrackerStore
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyRecapScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID")) }
    val monthLabel = selectedMonth.format(monthFormatter)

    val recap = remember(selectedMonth, context) {
        loadMonthlyRecap(context, selectedMonth)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Rekap Bulanan", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { shareRecap(context, recap, monthLabel) }
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Bagikan rekap")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedMonth = selectedMonth.minusMonths(1) }) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Bulan sebelumnya")
                }
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { selectedMonth = selectedMonth.plusMonths(1) },
                    enabled = selectedMonth.isBefore(YearMonth.now())
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Bulan berikutnya")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SaatColors.DeepEmerald)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = recap.praiseHeadline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF3D697)
                )
                Text(
                    text = "${recap.activeDays} dari ${recap.countableDays} hari aktif ibadah",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                recap.activeDaysDeltaVsPrev?.let { delta ->
                    val label = when {
                        delta > 0 -> "+$delta hari dibanding bulan lalu"
                        delta < 0 -> "$delta hari dibanding bulan lalu"
                        else -> "Konsisten sama dengan bulan lalu"
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                if (recap.pausedDays > 0) {
                    Text(
                        text = "Hari haid/nifas tidak dihitung (${recap.pausedDays} hari)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF3D697).copy(alpha = 0.9f)
                    )
                }
            }

            RecapStatCard(
                title = "Salat Wajib",
                value = "${recap.completedMandatoryPrayers} / ${recap.expectedMandatoryPrayers} waktu",
                progress = recap.prayerCompletionRate
            )
            RecapStatCard(
                title = "Tilawah Al-Qur'an",
                value = "${recap.quranDays} hari aktif",
                progress = safeFraction(recap.quranDays, recap.totalDays)
            )
            RecapStatCard(
                title = "Dzikir",
                value = "${recap.dhikrDays} hari aktif",
                progress = safeFraction(recap.dhikrDays, recap.totalDays)
            )
            RecapStatCard(
                title = "Amalan Sunnah",
                value = "${recap.sunnahDays} hari aktif",
                progress = safeFraction(recap.sunnahDays, recap.totalDays)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(14.dp)
            ) {
                Text(
                    text = "“Amalan yang paling dicintai Allah adalah yang rutin walau sedikit.” (HR. Bukhari dan Muslim)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { shareRecap(context, recap, monthLabel) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SaatColors.DeepEmerald)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Bagikan Rekap Gratis")
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RecapStatCard(
    title: String,
    value: String,
    progress: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = SaatColors.DeepEmerald, fontWeight = FontWeight.Medium)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = SaatColors.DeepEmerald
        )
    }
}

private fun safeFraction(part: Int, total: Int): Float =
    if (total <= 0) 0f else (part.toFloat() / total.toFloat()).coerceIn(0f, 1f)

private fun loadMonthlyRecap(context: Context, month: YearMonth): MonthlyRecap {
    val journey = PersonalJourneyStore.from(context).state.value
    val prevMonth = month.minusMonths(1)
    val prevRecords = buildRecordsForMonth(context, prevMonth, journey::isTrackingPausedOn)
    val prevActive = prevRecords.filterNot { it.isTrackingPaused }.count { it.isActiveDay }
    val currentRecords = buildRecordsForMonth(context, month, journey::isTrackingPausedOn)
    return MonthlyRecapCalculator.calculate(
        month = month,
        records = currentRecords,
        previousMonthActiveDays = prevActive.takeIf { prevActive > 0 }
    )
}

private fun buildRecordsForMonth(
    context: Context,
    month: YearMonth,
    isPaused: (LocalDate) -> Boolean
): List<DailyRecapRecord> {
    val maxDay = if (month == YearMonth.now()) LocalDate.now().dayOfMonth else month.lengthOfMonth()
    return (1..maxDay).map { day ->
        val date = month.atDay(day)
        val dayKey = date.toString()
        DailyRecapRecord(
            dayKey = dayKey,
            isTrackingPaused = isPaused(date),
            mandatoryPrayersCompleted = PrayerTrackerStore.completedCount(context, dayKey),
            mandatoryPrayersTotal = PrayerTrackerStore.TRACKED_PRAYERS.size,
            isQuranDone = PrayerTrackerStore.isOptionalCompleted(context, OptionalWorshipHabit.READ_QURAN, dayKey),
            isSunnahDone = PrayerTrackerStore.isOptionalCompleted(context, OptionalWorshipHabit.DHUHA, dayKey) ||
                PrayerTrackerStore.isOptionalCompleted(context, OptionalWorshipHabit.RAWATIB, dayKey),
            isDhikrDone = PrayerTrackerStore.isOptionalCompleted(context, OptionalWorshipHabit.DHIKR_MORNING, dayKey) ||
                PrayerTrackerStore.isOptionalCompleted(context, OptionalWorshipHabit.DHIKR_EVENING, dayKey)
        )
    }
}

private fun shareRecap(context: Context, recap: MonthlyRecap, monthLabel: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, recap.toShareText(monthLabel))
    }
    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Rekap Ibadah"))
}
