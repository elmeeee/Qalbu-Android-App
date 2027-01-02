package app.kamy.saatApp.features.personaljourney

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.design.theme.SaatColors

private data class GhuslStep(
    val number: Int,
    val title: String,
    val isObligatory: Boolean
)

/**
 * Interactive 7-step Ghusl (Mandi Wajib) guide for both Haid and Nifas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GhuslGuideSheet(
    kind: JourneyKind = JourneyKind.PERIOD,
    onDismiss: () -> Unit
) {
    val isPostpartum = kind == JourneyKind.POSTPARTUM
    val niatArabic = if (isPostpartum) {
        "نَوَيْتُ الْغُسْلَ لِرَفْعِ حَدَثِ النِّفَاسِ لِلّٰهِ تَعَالَى"
    } else {
        "نَوَيْتُ الْغُسْلَ لِرَفْعِ حَدَثِ الْحَيْضِ لِلّٰهِ تَعَالَى"
    }
    val niatLatin = if (isPostpartum) {
        "Nawaitul ghusla liraf'i hadatsin nifasi lillahi ta'ala"
    } else {
        "Nawaitul ghusla liraf'i hadatsil haidhi lillahi ta'ala"
    }
    val niatMeaning = if (isPostpartum) {
        "Aku berniat mandi untuk menghilangkan hadas nifas karena Allah Ta'ala."
    } else {
        "Aku berniat mandi untuk menghilangkan hadas haid karena Allah Ta'ala."
    }
    val introText = if (isPostpartum) {
        "Alhamdulillah, masa nifas selesai. Sucikan diri dengan mandi wajib sebelum kembali salat."
    } else {
        "Alhamdulillah, masa haid selesai. Sucikan diri dengan mandi wajib sebelum kembali salat."
    }

    val steps = remember {
        listOf(
            GhuslStep(1, "Niat di dalam hati karena Allah Ta'ala.", isObligatory = true),
            GhuslStep(2, "Cuci kedua telapak tangan hingga bersih.", isObligatory = false),
            GhuslStep(3, "Bersihkan kemaluan dan sekitarnya dari sisa darah.", isObligatory = false),
            GhuslStep(4, "Berwudu seperti wudu untuk salat.", isObligatory = false),
            GhuslStep(5, "Siram kepala 3 kali sambil menyela pangkal rambut hingga kulit kepala basah.", isObligatory = true),
            GhuslStep(6, "Siram seluruh tubuh mulai sisi kanan lalu kiri, pastikan air merata sampai lipatan kulit.", isObligatory = true),
            GhuslStep(7, "Dianjurkan memakai wewangian pada bekas darah (sunnah).", isObligatory = false)
        )
    }
    val checked = remember { mutableStateListOf<Int>() }
    val progress = checked.size.toFloat() / steps.size.toFloat()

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
                text = if (isPostpartum) "Panduan Mandi Wajib Nifas" else "Panduan Mandi Wajib Haid",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SaatColors.DeepEmerald
            )
            Text(
                text = introText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFAF6EC),
                border = BorderStroke(1.dp, Color(0xFFE7DEC9))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Niat cukup di dalam hati; lafaz ini membantu:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF6B5A38)
                    )
                    Text(
                        text = niatArabic,
                        fontSize = 21.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SaatColors.DeepEmerald,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = niatLatin,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = SaatColors.Slate800
                    )
                    Text(
                        text = niatMeaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Checklist Langkah",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${checked.size} / ${steps.size} selesai",
                    style = MaterialTheme.typography.labelMedium,
                    color = SaatColors.DeepEmerald
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = SaatColors.DeepEmerald
            )

            steps.forEach { step ->
                val done = step.number in checked
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (done) SaatColors.DeepEmerald.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface)
                        .clickable {
                            if (done) checked.remove(step.number) else checked.add(step.number)
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (done) SaatColors.DeepEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${step.number}. ${step.title}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = if (step.isObligatory) "Rukun wajib" else "Sunnah",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (step.isObligatory) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Text(
                text = "Yang wajib adalah niat dan meratakan air ke seluruh tubuh; selebihnya sunnah. Sumber: HR. Bukhari no. 248, HR. Muslim no. 316, HR. Bukhari no. 314.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SaatColors.DeepEmerald)
            ) {
                Text("Mengerti & Tutup")
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
