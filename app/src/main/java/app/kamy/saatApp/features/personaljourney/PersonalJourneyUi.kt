package app.kamy.saatApp.features.personaljourney

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.R
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

private val Forest = Color(0xFF154528)
private val Ink = Color(0xFF142333)
private val Paper = Color(0xFFFFF7EB)

@Composable
fun rememberJourneyState(): JourneyState {
    val context = LocalContext.current
    val state by PersonalJourneyStore.from(context).state.collectAsStateWithLifecycle()
    // Re-evaluate date-dependent content at the next local midnight.
    var day by remember { mutableStateOf(LocalDate.now()) }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        day = LocalDate.now()
        onPauseOrDispose {}
    }
    LaunchedEffect(day) {
        val millis = java.time.Duration.between(java.time.LocalDateTime.now(), day.plusDays(1).atStartOfDay()).toMillis()
        delay(millis.coerceAtLeast(1000))
        day = LocalDate.now()
    }
    return state.copy(displayDay = day)
}

private fun JourneyGender.symbol() = when (this) {
    JourneyGender.MALE -> "♂"
    JourneyGender.FEMALE -> "♀"
    JourneyGender.UNSPECIFIED -> "⊖"
}

fun JourneyKind.labelKey() = when (this) {
    JourneyKind.PERIOD -> "periodGuide"
    JourneyKind.PREGNANCY -> "pregnancy"
    JourneyKind.POSTPARTUM -> "postpartumGuide"
}
private fun JourneyKind.art() = when (this) {
    JourneyKind.PERIOD -> R.drawable.journey_haid
    JourneyKind.PREGNANCY -> R.drawable.journey_pregnancy
    JourneyKind.POSTPARTUM -> R.drawable.journey_postpartum
}
private fun JourneyKind.colors() = when (this) {
    JourneyKind.PERIOD -> listOf(Color(0xFFFCEDE5), Color(0xFFF8D1C7))
    JourneyKind.PREGNANCY -> listOf(Color(0xFFF5F0DD), Color(0xFFE1E6BF))
    JourneyKind.POSTPARTUM -> listOf(Color(0xFFF7E8ED), Color(0xFFEAD1DF))
}
private fun JourneyRecord.subtitle(): Pair<String, Long>? = if (kind == JourneyKind.PREGNANCY)
    due?.let { "week" to (ChronoUnit.DAYS.between(it.minusDays(280), LocalDate.now()).coerceAtLeast(0) / 7 + 1) }
else "day" to dayNumber(LocalDate.now()).toLong()

@Composable
fun JourneyBanner(record: JourneyRecord, onClick: () -> Unit, modifier: Modifier = Modifier, compactGuide: Boolean = false) {
    val subtitle = record.subtitle()
    Box(modifier.fillMaxWidth().height(144.dp).clip(RoundedCornerShape(24.dp))
        .background(Brush.horizontalGradient(record.kind.colors())).clickable(onClick = onClick)) {
        Image(painterResource(record.kind.art()), null,
            Modifier.align(Alignment.BottomEnd).padding(end = 22.dp).size(139.dp))
        Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.66f).padding(start = 18.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            if (!compactGuide) Text(journeyText("todayJourney") + ":", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(journeyText(record.kind.labelKey()), color = Ink, fontSize = 22.sp,
                lineHeight = 25.sp, fontWeight = FontWeight.Bold)
            if (compactGuide) Text(journeyText("guideSubtitle"), color = Ink, fontSize = 14.sp)
            else subtitle?.let { (unit, count) -> Text(journeyText(unit) + " " + count, color = Ink, fontSize = 14.sp) }
        }
        Icon(Icons.Default.ChevronRight, null, Modifier.align(Alignment.CenterEnd).padding(end = 5.dp), tint = Ink)
    }
}

@Composable
fun JourneyPausedCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Paper)
        .clickable(onClick = onClick).padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(journeyText("paused"), color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(journeyText("pausedInfo"), color = Ink, fontSize = 14.sp)
    }
}

@Composable
private fun JourneyPage(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding().navigationBarsPadding()
        .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, journeyText("back"), tint = Forest) }
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Forest)
        }
        content()
    }
}

@Composable
private fun JourneyChoice(label: String, selected: Boolean, symbol: String? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
        .background(if (selected) Color(0xFFE2ECD9) else Color.White)
        .clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        if (symbol != null) {
            Text(symbol, color = Forest, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(12.dp))
        }
        Text(label, Modifier.weight(1f), color = Ink, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        RadioButton(selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = Forest))
    }
}

@Composable
private fun JourneyGenderChoices(onChanged: () -> Unit = {}) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    val state by store.state.collectAsStateWithLifecycle()
    JourneyGender.entries.forEach { gender ->
        val key = when (gender) {
            JourneyGender.UNSPECIFIED -> "noAnswer"
            JourneyGender.MALE -> "male"
            JourneyGender.FEMALE -> "female"
        }
        JourneyChoice(journeyText(key), state.gender == gender, gender.symbol()) { store.setGender(gender); onChanged() }
    }
}

@Composable
fun PersonalJourneyOnboarding(onBack: () -> Unit, onContinue: () -> Unit) {
    val context = LocalContext.current
    val state = rememberJourneyState()
    var step by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<JourneyKind?>(null) }
    var editing by remember { mutableStateOf<JourneyKind?>(null) }
    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding().navigationBarsPadding()
        .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (step > 0) step-- else onBack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, journeyText("back"), tint = Forest)
            }
            Spacer(Modifier.weight(1f))
            repeat(3) { index ->
                Box(Modifier.padding(4.dp).width(36.dp).height(5.dp)
                    .clip(RoundedCornerShape(8.dp)).background(if (index <= step) Forest else Color(0xFFDFCEB1)))
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }
        Image(painterResource(if (step == 0) R.drawable.journey_mascot else R.drawable.journey_calendar),
            null, Modifier.align(Alignment.CenterHorizontally).size(150.dp))
        Text(journeyText(if (step == 0) "gender" else "personal"), color = Ink,
            fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(journeyText(if (step == 0) "genderIntro" else "journeyIntro"), color = Ink)
        if (step == 0) JourneyGenderChoices()
        else {
            JourneyChoice(journeyText("normal"), selected == null) {
                selected = null
                state.active()?.let { PersonalJourneyStore.from(context).finish(it.id) }
            }
            JourneyKind.entries.forEach { kind ->
                JourneyChoice(journeyText(kind.labelKey()), selected == kind) { selected = kind }
            }
        }
        Button(onClick = {
            if (step == 0 && state.gender == JourneyGender.FEMALE) step = 1
            else if (step == 1 && selected != null) editing = selected
            else onContinue()
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
            Text(journeyText("next"))
        }
        TextButton(onClick = onContinue, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(journeyText("skip")) }
    }
    editing?.let { kind ->
        JourneyFullDialog(onDismiss = { editing = null }) { close ->
            JourneyEditor(kind, null, onClose = { close(); onContinue() })
        }
    }
}

@Composable
fun JourneyFullDialog(onDismiss: () -> Unit, content: @Composable (close: () -> Unit) -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        content(onDismiss)
    }
}

@Composable
private fun JourneyDate(label: String, date: LocalDate, onChange: (LocalDate) -> Unit, maxToday: Boolean = true) {
    val context = LocalContext.current
    OutlinedButton(onClick = {
        DatePickerDialog(context, { _, y, m, d -> onChange(LocalDate.of(y, m + 1, d)) },
            date.year, date.monthValue - 1, date.dayOfMonth).apply {
            if (maxToday) datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }, modifier = Modifier.fillMaxWidth()) {
        Text(label + " · " + date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)), color = Forest)
    }
}

@Composable
private fun JourneyEditor(kind: JourneyKind, existing: JourneyRecord?, onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    var start by remember { mutableStateOf(existing?.start ?: LocalDate.now()) }
    var end by remember { mutableStateOf(existing?.end ?: LocalDate.now()) }
    var closed by remember { mutableStateOf(existing?.end != null) }
    var due by remember { mutableStateOf(existing?.due) }
    var error by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var useLmp by remember { mutableStateOf(false) }
    var lmp by remember { mutableStateOf(LocalDate.now().minusWeeks(1)) }
    JourneyPage(journeyText(kind.labelKey()), onClose) {
        Image(painterResource(kind.art()), null, Modifier.align(Alignment.CenterHorizontally).size(140.dp))
        JourneyDate(journeyText("start"), start, { start = it })
        if (kind != JourneyKind.PREGNANCY) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(journeyText("markEnded"), Modifier.weight(1f), color = Forest)
                Switch(closed, { closed = it })
            }
            if (closed) JourneyDate(journeyText("end"), end, { end = it })
        }
        if (kind == JourneyKind.PREGNANCY) {
            Text(journeyText("dateIntro"), color = Ink, fontSize = 14.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(journeyText("due") + " · " + journeyText("optional"), Modifier.weight(1f), color = Forest)
                Switch(checked = due != null, onCheckedChange = { due = if (it) start.plusWeeks(40) else null })
            }
            if (due != null) {
                JourneyChoice(journeyText("dueOption"), !useLmp) {
                    useLmp = false
                    if (useLmp) due = lmp.plusDays(280)
                }
                JourneyChoice(journeyText("lmp"), useLmp) {
                    useLmp = true
                    lmp = due?.minusDays(280) ?: lmp
                }
                if (useLmp) JourneyDate(journeyText("lmp"), lmp, { lmp = it; due = it.plusDays(280) })
                else JourneyDate(journeyText("dueOption"), due ?: start.plusDays(280), { date -> due = date }, false)
            }
        }
        OutlinedTextField(value = note, onValueChange = { note = it.take(2000) },
            label = { Text(journeyText("notesHint")) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        if (error) Text(journeyText("invalid"), color = MaterialTheme.colorScheme.error)
        Button(onClick = {
            val r = existing?.copy(start = start, end = if (closed) end else null, due = due, note = note)
                ?: JourneyRecord(kind = kind, start = start, end = if (closed) end else null, due = due, note = note)
            if (store.put(r)) onClose() else error = true
        }, modifier = Modifier.fillMaxWidth()) { Text(journeyText("save")) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JourneyGenderSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    var selected by remember { mutableStateOf(store.state.value.gender) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Paper) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(journeyText("gender"), color = Forest, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(journeyText("genderIntro"), color = Forest)
            JourneyGender.entries.forEach { gender ->
                val key = when (gender) {
                    JourneyGender.UNSPECIFIED -> "noAnswer"
                    JourneyGender.MALE -> "male"
                    JourneyGender.FEMALE -> "female"
                }
                JourneyChoice(journeyText(key), gender == selected, gender.symbol()) { selected = gender }
            }
            Button(onClick = { store.setGender(selected); onDismiss() }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text(journeyText("save")) }
        }
    }
}

@Composable
fun PersonalJourneyHost(initial: String = "manage", onOpenTool: (String) -> Unit = {}, onDismiss: () -> Unit) {
    if (initial == "gender") {
        JourneyGenderSheet(onDismiss)
        return
    }
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    val state = rememberJourneyState()
    var page by remember { mutableStateOf(initial) }
    var editKind by remember { mutableStateOf<JourneyKind?>(null) }
    var editing by remember { mutableStateOf<JourneyRecord?>(null) }
    var deleting by remember { mutableStateOf<String?>(null) }
    var birthDate by remember { mutableStateOf(LocalDate.now()) }
    var birthError by remember { mutableStateOf(false) }
    JourneyFullDialog(onDismiss) { close ->
        when (page) {
            "gender" -> JourneyPage(journeyText("gender"), close) { JourneyGenderChoices() }
            "calendar" -> JourneyCalendar(state, { page = "manage" })
            "guide" -> JourneyGuide(state.active(), { page = "manage" }, { page = "calendar" },
                {
                    val active = state.active()
                    if (active?.kind == JourneyKind.PREGNANCY) {
                        editing = active
                        editKind = active.kind
                    } else page = "manage"
                }, { route ->
                    if (route == "worship-support") page = "topic" else { close(); onOpenTool(route) }
                })
            "topic" -> JourneyTopic(state.active()?.kind ?: JourneyKind.PERIOD, { page = "guide" })
            else -> JourneyPage(journeyText("personal"), close) {
                Text(journeyText("privacy"), color = Forest, fontSize = 14.sp)
                if (state.gender == JourneyGender.FEMALE) {
                    state.active()?.let { record ->
                        JourneyBanner(record, { page = "guide" })
                        OutlinedButton(onClick = { page = "calendar" }) { Text(journeyText("calendar")) }
                        OutlinedButton(onClick = { page = "guide" }) { Text(journeyText("guide")) }
                        OutlinedButton(onClick = { editing = record; editKind = record.kind }) { Text(journeyText("edit")) }
                        if (record.kind == JourneyKind.PREGNANCY) {
                            JourneyDate(journeyText("birthDate"), birthDate, { birthDate = it })
                            if (birthError) Text(journeyText("invalid"), color = MaterialTheme.colorScheme.error)
                            Button(onClick = { birthError = !store.recordBirth(record.id, birthDate) }) { Text(journeyText("confirmBirth")) }
                        }
                        TextButton(onClick = { store.finish(record.id) }) { Text(journeyText("finish")) }
                    }
                    if (state.active() == null) {
                        Text(journeyText("add"), color = Forest, fontWeight = FontWeight.Bold)
                        JourneyKind.entries.forEach { kind ->
                            OutlinedButton(onClick = { editing = null; editKind = kind }, modifier = Modifier.fillMaxWidth()) {
                                Text(journeyText(kind.labelKey()))
                            }
                        }
                    }
                    OutlinedButton(onClick = { page = "calendar" }) { Text(journeyText("calendar")) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(journeyText("pauseTracker"), Modifier.weight(1f), color = Ink)
                        Switch(state.pauseTracker, { store.setPreferences(it, state.pauseReminders) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(journeyText("pauseReminders"), Modifier.weight(1f), color = Ink)
                        Switch(state.pauseReminders, { store.setPreferences(state.pauseTracker, it) })
                    }
                    Text(journeyText("pauseInfo"), color = Forest, fontSize = 13.sp)
                }
                Text(journeyText("history"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Forest)
                if (state.records.isEmpty()) Text(journeyText("empty"), color = Ink)
                state.records.sortedByDescending { it.start }.forEach { record ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(journeyText(record.kind.labelKey()), color = Ink, fontWeight = FontWeight.SemiBold)
                            Text(record.start.toString() + (record.end?.let { " – $it" } ?: ""), color = Forest)
                        }
                        if (state.gender == JourneyGender.FEMALE) {
                            TextButton(onClick = { editing = record; editKind = record.kind }) { Text(journeyText("edit")) }
                        }
                        TextButton(onClick = { deleting = record.id }) { Text(journeyText("delete")) }
                    }
                }
                if (state.records.isNotEmpty()) TextButton(onClick = { deleting = "*" }) { Text(journeyText("deleteAll")) }
            }
        }
    }
    editKind?.let { kind ->
        JourneyFullDialog({ editKind = null; editing = null }) { close ->
            JourneyEditor(kind, editing, { close(); editing = null })
        }
    }
    deleting?.let { id ->
        AlertDialog(onDismissRequest = { deleting = null }, text = { Text(journeyText("deleteConfirm")) },
            confirmButton = { TextButton(onClick = { if (id == "*") store.clear() else store.remove(id); deleting = null }) { Text(journeyText("delete")) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(journeyText("cancel")) } })
    }
}

@Composable
private fun JourneyCalendar(state: JourneyState, onBack: () -> Unit) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(LocalDate.now()) }
    val firstOffset = month.atDay(1).dayOfWeek.value - 1
    val periodStarts = state.records.filter { it.kind == JourneyKind.PERIOD }.map { it.start }.sorted()
    val interval = periodStarts.zipWithNext { a, b -> ChronoUnit.DAYS.between(a, b) }
        .filter { it in 15..60 }.takeLast(6).takeIf { it.isNotEmpty() }?.average()?.toLong()
    fun predicted(day: LocalDate): Boolean {
        if (state.active() != null) return false
        val last = periodStarts.lastOrNull() ?: return false
        if (interval == null || !day.isAfter(last) || !day.isAfter(LocalDate.now())) return false
        val offset = ChronoUnit.DAYS.between(last, day)
        val duration = state.records.filter { it.kind == JourneyKind.PERIOD && it.end != null }
            .map { ChronoUnit.DAYS.between(it.start, it.end!!) + 1 }.takeLast(3)
            .takeIf { it.isNotEmpty() }?.average()?.toLong() ?: 1
        return offset % interval < duration
    }
    JourneyPage(journeyText("calendar"), onBack) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { month = month.minusMonths(1) }) { Text("‹", fontSize = 26.sp) }
            Text(month.format(DateTimeFormatter.ofPattern("LLLL yyyy")), color = Forest, fontWeight = FontWeight.Bold)
            TextButton(onClick = { month = month.plusMonths(1) }) { Text("›", fontSize = 26.sp) }
        }
        val locale = java.util.Locale.getDefault()
        Row(Modifier.fillMaxWidth()) {
            (1..7).forEach { d ->
                Text(java.time.DayOfWeek.of(d).getDisplayName(java.time.format.TextStyle.NARROW, locale),
                    Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = Forest)
            }
        }
        val cells = ((firstOffset + month.lengthOfMonth() + 6) / 7) * 7
        for (row in 0 until cells / 7) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (col in 0..6) {
                    val day = row * 7 + col - firstOffset + 1
                    val date = if (day in 1..month.lengthOfMonth()) month.atDay(day) else null
                    val record = date?.let { d -> state.records.firstOrNull { it.includes(d) } }
                    val bg = when {
                        date == selected -> Color(0xFFB8D4AE)
                        record != null -> record.kind.colors().last()
                        date != null && predicted(date) -> Color(0xFFFBE5DB)
                        else -> Color.Transparent
                    }
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                        .clip(RoundedCornerShape(10.dp)).background(bg)
                        .clickable(enabled = date != null) { if (date != null) selected = date },
                        contentAlignment = Alignment.Center) {
                        if (date != null) Text(day.toString(), color = Ink)
                    }
                }
            }
        }
        val record = state.records.firstOrNull { it.includes(selected) }
        Text(selected.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)), color = Forest, fontWeight = FontWeight.Bold)
        Text(if (record != null) journeyText("logged") + " · " + journeyText(record.kind.labelKey())
            else if (predicted(selected)) journeyText("predicted") else journeyText("normal"), color = Ink)
        Text(journeyText("predictionNote"), color = Forest, fontSize = 14.sp)
    }
}

@Composable
private fun JourneyGuide(
    record: JourneyRecord?, onBack: () -> Unit, onCalendar: () -> Unit,
    onManage: () -> Unit, onTool: (String) -> Unit
) {
    val context = LocalContext.current
    val kind = record?.kind ?: JourneyKind.PERIOD
    val source = when (kind) {
        JourneyKind.PERIOD -> "https://quran.com/2/222"
        JourneyKind.PREGNANCY -> "https://quran.com/2/184-185"
        JourneyKind.POSTPARTUM -> "https://sunnah.com/tirmidhi:139"
    }
    val label = when (kind) {
        JourneyKind.PERIOD -> "periodSource"
        JourneyKind.PREGNANCY -> "pregnancySource"
        JourneyKind.POSTPARTUM -> "postpartumSource"
    }
    JourneyPage(journeyText(kind.labelKey()), onBack) {
        Box(Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(kind.colors()))) {
            Image(painterResource(kind.art()), null, Modifier.align(Alignment.BottomEnd).size(165.dp))
            Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.64f).padding(start = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val sub = record?.subtitle()
                Text(sub?.let { journeyText(it.first) + " " + it.second } ?: journeyText(kind.labelKey()),
                    color = Forest, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                val date = if (kind == JourneyKind.PREGNANCY) record?.due else record?.start
                if (date != null) {
                    Text(journeyText(if (kind == JourneyKind.PREGNANCY) "due" else "start"),
                        color = Ink, fontSize = 13.sp)
                    Text(date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
                        color = Ink, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Button(onClick = onManage, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
            Text(journeyText(if (kind == JourneyKind.PREGNANCY) "changeDate" else "manage"))
        }
        Text(journeyText("worshipGuide"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Forest)
        val tools = when (kind) {
            JourneyKind.PERIOD -> listOf("purification" to "worship-support", "fastingQada" to "fidyah", "duaDhikr" to "doa-zikir")
            JourneyKind.PREGNANCY -> listOf("pregnancyWorship" to "worship-support", "duaDhikr" to "doa-zikir")
            JourneyKind.POSTPARTUM -> listOf("purification" to "worship-support", "fastingQada" to "fidyah", "duaDhikr" to "doa-zikir")
        }
        tools.forEach { (title, route) ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White)
                .clickable { onTool(route) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(journeyText(title), Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Default.ChevronRight, null, tint = Forest)
            }
        }
        OutlinedButton(onClick = onCalendar, modifier = Modifier.fillMaxWidth()) { Text(journeyText("calendar")) }
        if (kind == JourneyKind.POSTPARTUM) {
            TextButton(onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.who.int/health-topics/maternal-health"))) }
            }) { Text(journeyText("recovery")) }
        }
        Text(journeyText("guideIntro"), color = Ink, fontSize = 14.sp)
        Text(journeyText(label), color = Forest, fontWeight = FontWeight.Bold)
        Button(onClick = {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source))) }
        }) { Text(journeyText("reference")) }
        if (record?.note?.isNotBlank() == true) {
            Text(journeyText("journeyNotes"), color = Forest, fontWeight = FontWeight.Bold)
            Text(record.note, color = Ink)
        }
    }
}

@Composable
private fun JourneyTopic(kind: JourneyKind, onBack: () -> Unit) {
    val context = LocalContext.current
    val info = when (kind) {
        JourneyKind.PERIOD -> "periodInfo"
        JourneyKind.PREGNANCY -> "pregnancyInfo"
        JourneyKind.POSTPARTUM -> "postpartumInfo"
    }
    val source = when (kind) {
        JourneyKind.PERIOD -> "https://quran.com/2/222"
        JourneyKind.PREGNANCY -> "https://quran.com/2/184-185"
        JourneyKind.POSTPARTUM -> "https://sunnah.com/tirmidhi:139"
    }
    JourneyPage(journeyText("worshipGuide"), onBack) {
        Image(painterResource(kind.art()), null, Modifier.align(Alignment.CenterHorizontally).size(150.dp))
        Text(journeyText(kind.labelKey()), color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(journeyText(info), color = Ink, fontSize = 16.sp)
        Button(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source))) } },
            colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text(journeyText("reference")) }
    }
}
