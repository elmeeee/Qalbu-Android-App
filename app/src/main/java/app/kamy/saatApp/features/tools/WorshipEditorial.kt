package app.kamy.saatApp.features.tools

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.R
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import app.kamy.saatApp.features.personaljourney.JourneyKind
import app.kamy.saatApp.features.personaljourney.journeyText
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.json.JSONObject

private data class Reading(
    val id: String, val contexts: List<String>, val route: String, val icon: Int,
    val source: String, val reference: String, val locales: JSONObject
) {
    fun text(language: String, field: String) =
        locales.getJSONObject(language).getString(field)
}

private fun readCatalog(context: android.content.Context): List<Reading> = runCatching {
    val json = context.assets.open("worship/worship_content.json").bufferedReader().use { JSONObject(it.readText()) }
    val cards = json.getJSONArray("cards")
    val icons = mapOf(
        "compass" to R.drawable.worship_ui_compass, "doa" to R.drawable.worship_ui_doa,
        "manzil" to R.drawable.worship_ui_manzil, "sunnah" to R.drawable.worship_ui_sunnah,
        "fidyah" to R.drawable.worship_ui_fidyah, "zakat" to R.drawable.worship_ui_zakat
    )
    (0 until cards.length()).map { i ->
        val c = cards.getJSONObject(i)
        val contexts = c.getJSONArray("contexts")
        Reading(c.getString("id"), (0 until contexts.length()).map { contexts.getString(it) },
            c.getString("route"), icons.getValue(c.getString("icon")), c.getString("source"),
            c.getString("ref"), c.getJSONObject("locales"))
    }
}.getOrDefault(emptyList())

@Composable
fun WorshipEditorial(kind: JourneyKind?, onOpenTool: (String) -> Unit) {
    val context = LocalContext.current
    val cards = remember(context) { readCatalog(context) }
    val language by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    val code = when (language) {
        AppLanguage.INDONESIAN -> "id"
        AppLanguage.ENGLISH -> "en"
        AppLanguage.MALAY -> "ms"
    }
    val group = when (kind) {
        JourneyKind.PERIOD -> "period"
        JourneyKind.PREGNANCY -> "pregnancy"
        JourneyKind.POSTPARTUM -> "postpartum"
        null -> "general"
    }
    val featured = cards.firstOrNull { group in it.contexts } ?: return
    var library by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Reading?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(journeyText("readingTitle"), Modifier.weight(1f), color = Color(0xFF183E2C),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = { library = true }) { Text(journeyText("readAll")) }
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFFFAEF), Color(0xFFE1EBD6))))
            .border(1.dp, Color.White, RoundedCornerShape(24.dp))
            .clickable { selected = featured }.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(52.dp).background(Color.White.copy(alpha = .65f), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center) {
                Image(painterResource(featured.icon), null, Modifier.size(32.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(featured.text(code, "title"), color = Color(0xFF173D2B),
                    fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(featured.reference, color = Color(0xFF46634F), style = MaterialTheme.typography.labelMedium)
            }
            Text("›", color = Color(0xFF28553A), style = MaterialTheme.typography.headlineSmall)
        }
    }
    if (library && selected == null) {
        AlertDialog(onDismissRequest = { library = false }, title = { Text(journeyText("readingTitle")) },
            text = {
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cards.forEach { card ->
                        Row(Modifier.fillMaxWidth().clickable { selected = card }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(card.icon), null, Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(card.text(code, "title"), Modifier.weight(1f))
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { library = false }) { Text(journeyText("close")) } })
    }
    selected?.let { card ->
        AlertDialog(onDismissRequest = { selected = null; library = false },
            title = { Text(card.text(code, "title")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(card.text(code, "body"))
                    TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(card.source))) }
                    }) { Text(card.reference) }
                }
            },
            confirmButton = { TextButton(onClick = {
                selected = null; library = false; onOpenTool(card.route)
            }) { Text(card.text(code, "action")) } },
            dismissButton = { TextButton(onClick = { selected = null; library = false }) { Text(journeyText("close")) } })
    }
}
