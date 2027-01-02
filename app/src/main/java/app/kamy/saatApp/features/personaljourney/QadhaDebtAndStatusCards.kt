package app.kamy.saatApp.features.personaljourney

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.design.theme.SaatColors
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.util.zip.GZIPInputStream

/**
 * Loads known Ramadan Gregorian date windows from bundled KHGT calendar assets (1447–1449 H).
 */
fun loadKhgtRamadanWindows(context: Context): List<RamadanWindow> {
    val formatter = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH)
    val years = listOf(1447, 1448, 1449)
    return years.mapNotNull { year ->
        runCatching {
            val raw = context.assets.open("hijri/khgt_$year.json.gz").use { stream ->
                GZIPInputStream(stream).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
            val months = JSONObject(raw).optJSONArray("data") ?: return@runCatching null
            for (i in 0 until months.length()) {
                val month = months.optJSONObject(i) ?: continue
                if (!month.optString("name").equals("Ramadan", ignoreCase = true)) continue
                val days = month.optJSONArray("days") ?: continue
                if (days.length() == 0) continue
                val firstStr = days.getJSONObject(0).optString("masehi")
                val lastStr = days.getJSONObject(days.length() - 1).optString("masehi")
                val start = formatter.parse(firstStr)?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
                val end = formatter.parse(lastStr)?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
                if (start != null && end != null) {
                    return@runCatching RamadanWindow(month.optInt("year", year), start, end)
                }
            }
            null
        }.getOrNull()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanQadhaDebtCard(
    state: JourneyState,
    store: PersonalJourneyStore,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val windows = remember(context) { loadKhgtRamadanWindows(context) }
    val summary = remember(state.records, state.legacyQadhaDebt, state.pregnancyQadhaDebt, state.paidQadhaDates, windows) {
        PersonalJourneyEngine.calculateQadhaDebt(
            records = state.records,
            ramadanWindows = windows,
            legacyManualDays = state.legacyQadhaDebt,
            pregnancyManualDays = state.pregnancyQadhaDebt,
            paidDates = state.paidQadhaDates
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SaatColors.panel(Color(0xFFFCF6ED)),
        border = BorderStroke(1.dp, SaatColors.panel(Color(0xFFE5D9CA)))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Utang Puasa Ramadan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SaatColors.ink(Color(0xFF173728))
                )
                Text(
                    text = when {
                        summary.totalOwed == 0 -> "Tidak ada utang"
                        summary.isPaidOff -> "Lunas, alhamdulillah"
                        summary.remainingDays == 1 -> "Sisa 1 hari"
                        else -> "Sisa ${summary.remainingDays} hari"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.isPaidOff || summary.totalOwed == 0) SaatColors.DeepEmerald else Color(0xFFB45309)
                )
            }

            if (summary.totalOwed > 0) {
                LinearProgressIndicator(
                    progress = { summary.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SaatColors.DeepEmerald
                )
                Text(
                    text = "${summary.paidDays} dari ${summary.totalOwed} hari sudah diganti · " +
                        "Haid ${summary.fromPeriodDays}, Nifas ${summary.fromPostpartumDays}, " +
                        "Hamil ${summary.fromPregnancyManualDays}, Lama ${summary.legacyManualDays}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Dihitung otomatis dari hari haid & nifas selama Ramadan (KHGT), plus utang lama atau hamil/menyusui.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StepperRow(
                label = "Utang Ramadan sebelumnya",
                value = state.legacyQadhaDebt,
                onChange = { store.setLegacyQadhaDebt(it) }
            )
            StepperRow(
                label = "Terlewat karena hamil/menyusui",
                value = state.pregnancyQadhaDebt,
                onChange = { store.setPregnancyQadhaDebt(it) }
            )

            OutlinedButton(
                onClick = {
                    val today = LocalDate.now()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            store.togglePaidQadhaDate(LocalDate.of(year, month + 1, day))
                        },
                        today.year,
                        today.monthValue - 1,
                        today.dayOfMonth
                    ).apply {
                        datePicker.maxDate = Instant.now().toEpochMilli()
                    }.show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Catat / Hapus Tanggal Puasa Qadha")
            }

            if (state.paidQadhaDates.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.paidQadhaDates.sortedDescending().take(8).forEach { date ->
                        FilterChip(
                            selected = true,
                            onClick = { store.togglePaidQadhaDate(date) },
                            label = { Text(date.toString()) },
                            trailingIcon = {
                                Icon(Icons.Outlined.Close, contentDescription = "Hapus $date")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onChange((value - 1).coerceAtLeast(0)) }) {
            Icon(Icons.Outlined.Remove, contentDescription = "Kurangi")
        }
        Text(
            text = "$value",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = { onChange(value + 1) }) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah")
        }
    }
}

@Composable
fun PregnancyStatusCard(record: JourneyRecord, modifier: Modifier = Modifier) {
    val progress = PersonalJourneyEngine.pregnancyProgress(record) ?: return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SaatColors.panel(Color(0xFFEFF6EE)),
        border = BorderStroke(1.dp, SaatColors.panel(Color(0xFFCDE0CB)))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Kehamilan · Trimester ${progress.trimester}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SaatColors.DeepEmerald
            )
            Text(
                text = "Minggu ke-${progress.weeks} + ${progress.extraDays} hari" +
                    (progress.daysToDue?.let { d -> if (d >= 0) " · $d hari menuju HPL" else " · Lewat ${-d} hari dari HPL" } ?: ""),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            LinearProgressIndicator(
                progress = { progress.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = SaatColors.DeepEmerald
            )
        }
    }
}

@Composable
fun PostpartumStatusCard(
    record: JourneyRecord,
    onOpenGhusl: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = PersonalJourneyEngine.postpartumStatus(record) ?: return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SaatColors.panel(Color(0xFFFFF4EE)),
        border = BorderStroke(1.dp, SaatColors.panel(Color(0xFFF0D4C6)))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Masa Nifas · Hari ke-${status.dayNumber}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9A3412)
            )
            Text(
                text = when {
                    status.isPastMax -> "Sudah melewati batas maksimal 60 hari nifas (mazhab Syafi'i). Pertimbangkan konsultasi dokter & ustadzah."
                    status.isPastTypical -> "Sudah melewati umumnya 40 hari nifas. Pantau kondisi kesehatan dan rujuk panduan fikih istihadhah bila perlu."
                    else -> "Umumnya berlangsung sekitar 40 hari. Salat wajib gugur & streak tetap aman."
                },
                style = MaterialTheme.typography.bodySmall
            )
            LinearProgressIndicator(
                progress = { status.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFFC2410C)
            )
            OutlinedButton(onClick = onOpenGhusl) {
                Text("Lihat Panduan Mandi Wajib Nifas")
            }
        }
    }
}

@Composable
fun StillOnPeriodBanner(
    record: JourneyRecord,
    estimatedDays: Long,
    onMarkFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!PersonalJourneyEngine.shouldAskStillOnPeriod(record, estimatedDays)) return
    val dayNum = record.dayNumber(LocalDate.now())
    val lapsed = PersonalJourneyEngine.isLikelyLapsedPeriod(record)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFFF7ED),
        border = BorderStroke(1.dp, Color(0xFFFED7AA))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (lapsed) "Catatan haid sudah $dayNum hari" else "Masih haid hari ke-$dayNum?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309)
            )
            Text(
                text = if (lapsed) {
                    "Sepertinya aplikasi lama belum diperbarui. Tandai selesai agar jadwal & qadha tetap akurat."
                } else {
                    "Biasanya sekitar $estimatedDays hari. Ketuk tombol di bawah bila sudah suci."
                },
                style = MaterialTheme.typography.bodySmall
            )
            Button(
                onClick = onMarkFinished,
                colors = ButtonDefaults.buttonColors(containerColor = SaatColors.DeepEmerald)
            ) {
                Text("Sudah suci & Mandi wajib")
            }
        }
    }
}

@Composable
fun ShareJourneyFeatureRow(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SaatColors.DeepEmerald.copy(alpha = 0.08f))
            .clickable {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Di aplikasi Sāat ada fitur lengkap Jadwal Haid, Kehamilan, & Nifas: " +
                            "catatan privat di HP, prediksi siklus, pelindung streak, panduan ibadah, " +
                            "mandi wajib 7 langkah, & hitung otomatis utang puasa Ramadan. Gratis!"
                    )
                }
                context.startActivity(Intent.createChooser(share, "Bagikan fitur ke istri, saudari, atau teman"))
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Share, contentDescription = null, tint = SaatColors.DeepEmerald)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Bagikan fitur ini",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = SaatColors.DeepEmerald
            )
            Text(
                text = "Untuk istri, saudari, atau teman (tanpa data pribadimu)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(Modifier.height(4.dp))
}
