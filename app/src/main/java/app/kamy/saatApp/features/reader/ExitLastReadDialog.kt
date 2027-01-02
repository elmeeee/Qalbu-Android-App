package app.kamy.saatApp.features.reader

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import app.kamy.saatApp.design.theme.SaatColors

fun shouldPromptLastReadOnExit(
    askEnabled: Boolean,
    chapterNumber: Int,
    verseNumber: Int,
    alreadyMarkedSameVerse: Boolean
): Boolean = askEnabled && chapterNumber > 0 && verseNumber > 0 && !alreadyMarkedSameVerse

@Composable
fun ExitLastReadDialog(
    surahTitle: String,
    verseNumber: Int,
    onMarkAndExit: () -> Unit,
    onSkipAndExit: () -> Unit,
    onNeverAskAgain: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tandai terakhir dibaca?",
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text("Kamu sedang di $surahTitle ayat $verseNumber. Tandai supaya nanti mudah dilanjutkan.")
        },
        confirmButton = {
            TextButton(onClick = onMarkAndExit) {
                Text("Tandai ayat $verseNumber", color = SaatColors.DeepEmerald, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onNeverAskAgain) {
                Text("Jangan tanya lagi")
            }
            TextButton(onClick = onSkipAndExit) {
                Text("Tidak usah")
            }
        }
    )
}
