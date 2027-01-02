package app.kamy.saatApp.features.personaljourney

import app.kamy.saatApp.design.theme.SaatColors

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import app.kamy.saatApp.ui.permissions.openAppNotificationSettings
import app.kamy.saatApp.infrastructure.notifications.JourneyReminderScheduler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.R
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

private val Forest get() = SaatColors.ink(Color(0xFF154528))
private val Ink get() = SaatColors.ink(Color(0xFF142333))
private val Paper get() = SaatColors.panel(Color(0xFFFFF7EB))
private val selectableGenders = listOf(JourneyGender.MALE, JourneyGender.FEMALE)
private fun JourneyGender.labelKey() = if (this == JourneyGender.FEMALE) "female" else "male"

private fun JourneyGender.symbol() = when (this) {
    JourneyGender.MALE -> "♂"
    JourneyGender.FEMALE -> "♀"
    JourneyGender.UNSPECIFIED -> "–"
}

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

private fun JourneyKind.nameKey() = when (this) {
    JourneyKind.PERIOD -> "period"
    JourneyKind.PREGNANCY -> "pregnancy"
    JourneyKind.POSTPARTUM -> "postpartum"
}
private fun JourneyKind.labelKey() = when (this) {
    JourneyKind.PERIOD -> "periodGuide"
    JourneyKind.PREGNANCY -> "pregnancy"
    JourneyKind.POSTPARTUM -> "postpartumGuide"
}
private fun JourneyKind.art() = when (this) {
    JourneyKind.PERIOD -> R.drawable.journey_haid
    JourneyKind.PREGNANCY -> R.drawable.journey_pregnancy
    JourneyKind.POSTPARTUM -> R.drawable.journey_postpartum
}
private fun JourneyKind.icon() = when (this) {
    JourneyKind.PERIOD -> R.drawable.saat_haid_active
    JourneyKind.PREGNANCY -> R.drawable.saat_kehamilan_active
    JourneyKind.POSTPARTUM -> R.drawable.saat_nifas_active
}
private fun JourneyKind.colors() = when (this) {
    JourneyKind.PERIOD -> listOf(SaatColors.panel(Color(0xFFFCEDE5)), SaatColors.panel(Color(0xFFF8D1C7)))
    JourneyKind.PREGNANCY -> listOf(SaatColors.panel(Color(0xFFF5F0DD)), SaatColors.panel(Color(0xFFE1E6BF)))
    JourneyKind.POSTPARTUM -> listOf(SaatColors.panel(Color(0xFFF7E8ED)), SaatColors.panel(Color(0xFFEAD1DF)))
}
private fun JourneyRecord.subtitle(): Pair<String, Long>? = if (kind == JourneyKind.PREGNANCY)
    due?.let { "week" to (ChronoUnit.DAYS.between(it.minusDays(280), LocalDate.now()).coerceAtLeast(0) / 7) }
else "day" to dayNumber(LocalDate.now()).toLong()

@Composable
private fun JourneyLandscape(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier.fillMaxSize()) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, size.height * .78f)
            cubicTo(size.width * .25f, size.height * .48f, size.width * .42f, size.height * 1.02f, size.width * .67f, size.height * .75f)
            cubicTo(size.width * .82f, size.height * .59f, size.width * .92f, size.height * .75f, size.width, size.height * .64f)
            lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(path, Forest.copy(alpha = .09f))
    }
}

@Composable
fun JourneyBanner(record: JourneyRecord, onClick: () -> Unit, modifier: Modifier = Modifier, compactGuide: Boolean = false) {
    Box(modifier.fillMaxWidth().height(144.dp).clip(RoundedCornerShape(24.dp))
        .background(Brush.horizontalGradient(record.kind.colors())).clickable(onClick = onClick)) {
        JourneyLandscape()
        if (compactGuide) {
            Image(painterResource(record.kind.art()), null,
                Modifier.align(Alignment.BottomEnd).padding(end = 91.dp).size(38.dp))
            Image(painterResource(R.drawable.journey_mascot), null,
                Modifier.align(Alignment.CenterEnd).padding(end = 24.dp).size(96.dp))
        } else {
            Image(
                painterResource(record.kind.art()),
                null,
                Modifier.align(Alignment.BottomEnd).padding(end = 12.dp).height(138.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.FillHeight
            )
        }
        Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.62f).padding(start = 18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!compactGuide) Text(journeyText("todayJourney") + ":", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(journeyText(record.kind.labelKey()), color = Ink, fontSize = 22.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold)
            if (compactGuide) Text(journeyText("guideSubtitle"), color = Ink, fontSize = 14.sp)
            else record.subtitle()?.let { (unit, count) -> Text(journeyText(unit) + " " + count, color = Ink, fontSize = 14.sp) }
        }
        Icon(Icons.Default.ChevronRight, null, Modifier.align(Alignment.CenterEnd).padding(end = 4.dp), tint = Ink)
    }
}

/** Home shows the recorded condition. Estimates never start a condition. */
@Composable
fun JourneyHomeCard(state: JourneyState, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    if (state.gender != JourneyGender.FEMALE) return
    val record = state.active()
    val today = state.displayDay
    if (record == null) return
    val elapsed = record.dayNumber(today).coerceAtLeast(1)
    if (record.kind == JourneyKind.PERIOD) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.fillMaxWidth().height(148.dp).clip(RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(SaatColors.panel(Color(0xFFFBE7DF)), SaatColors.panel(Color(0xFFF4CFC8)))))
                .clickable { onOpen("calendar") }) {
                JourneyLandscape()
                Image(painterResource(R.drawable.journey_haid), null,
                    Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(132.dp))
                Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.61f).padding(start = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(journeyText("period"), color = Forest, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(journeyText("periodDayNumber").replace("%s", elapsed.toString()), color = Ink,
                        fontSize = 29.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
                    Text(journeyShortDate(record.start), color = Ink, fontSize = 15.sp)
                    Text(journeyText("openCalendar") + " ›", color = Forest, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
            PeriodHomeGuideCard(onClick = { onOpen("guide") })
        }
        return
    }
    val gestation = record.due?.let { (280 - ChronoUnit.DAYS.between(today, it)).coerceAtLeast(0) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().height(158.dp).clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(record.kind.colors())).clickable { onOpen("guide") }) {
            JourneyLandscape()
            Image(
                painterResource(record.kind.art()),
                null,
                Modifier.align(Alignment.BottomEnd).padding(end = 10.dp).height(152.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.FillHeight
            )
            Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.59f).padding(start = 18.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(journeyText(record.kind.nameKey()), color = Forest, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(if (record.kind == JourneyKind.PREGNANCY)
                    gestation?.let { journeyText("pregnancyWeekNumber").replace("%s", (it / 7).toString()) }
                        ?: journeyText("pregnancy")
                    else journeyText("periodDayNumber").replace("%s", elapsed.toString()),
                    color = Ink, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                if (record.kind == JourneyKind.PREGNANCY && record.due != null) {
                    Text(journeyText("due"), color = Forest, fontSize = 12.sp)
                    Text(journeyShortDate(record.due), color = Ink, fontSize = 14.sp)
                    LinearProgressIndicator(
                        progress = { ((gestation ?: 0) / 280f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(.9f).height(6.dp).clip(RoundedCornerShape(6.dp)),
                        color = Forest,
                        trackColor = Color.White.copy(alpha = 0.65f),
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                } else Text(journeyShortDate(record.start), color = Ink, fontSize = 15.sp)
            }
        }
        MaternalHomeGuideCard(record.kind) { onOpen("guide") }
    }
}

@Composable
fun JourneyPausedCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(SaatColors.panel(Color(0xFFE6EBD6)))
        .clickable(onClick = onClick).padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(journeyText("paused"), color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(journeyText("pausedInfo"), color = Ink, fontSize = 14.sp)
    }
}

@Composable
private fun JourneyPage(title: String, onBack: () -> Unit, calendarHeader: Boolean = false,
                        calendarAction: (() -> Unit)? = null,
                        content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Paper)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, journeyText("back"), tint = Ink) }
                Text(title, Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                if (calendarHeader) IconButton(onClick = { calendarAction?.invoke() }) {
                    Icon(androidx.compose.material.icons.Icons.Default.DateRange, journeyText("selectDate"),
                        Modifier.size(30.dp), tint = Forest)
                }
                else Image(painterResource(R.drawable.journey_leaves), null, Modifier.size(48.dp))
            }
            content()
            if (!calendarHeader) Image(painterResource(R.drawable.journey_leaves), null, Modifier.size(52.dp))
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun JourneyChoice(label: String, selected: Boolean, symbol: String? = null, icon: Int? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
        .background(if (selected) SaatColors.panel(Color(0xFFE3EEDC)) else SaatColors.panel(Color(0xFFFCF4E9)))
        .border(1.dp, if (selected) Color(0xFF8CBD9B) else SaatColors.panel(Color(0xFFE5D8C7)), RoundedCornerShape(15.dp))
        .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Image(painterResource(icon), null, Modifier.size(27.dp))
            Spacer(Modifier.width(10.dp))
        } else if (symbol != null) {
            Text(symbol, color = Forest, fontSize = 20.sp)
            Spacer(Modifier.width(10.dp))
        }
        Text(label, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
        RadioButton(selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = Forest))
    }
}

@Composable
private fun JourneyPrimary(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(28.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00653D))) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun JourneyGenderChoices(onChanged: () -> Unit = {}) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    val state by store.state.collectAsStateWithLifecycle()
    selectableGenders.forEach { gender ->
        JourneyChoice(journeyText(gender.labelKey()), state.gender == gender, gender.symbol()) {
            store.setGender(gender); onChanged()
        }
    }
}

@Composable
fun PersonalJourneyOnboarding(onBack: () -> Unit, onContinue: () -> Unit) {
    val context = LocalContext.current
    val state = rememberJourneyState()
    var step by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<JourneyKind?>(null) }
    var editing by remember { mutableStateOf<JourneyKind?>(null) }
    JourneyPage("", { if (step > 0) step-- else onBack() }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(3) { i -> Box(Modifier.padding(4.dp).width(34.dp).height(5.dp)
                .clip(RoundedCornerShape(5.dp)).background(if (i <= step) Forest else SaatColors.panel(Color(0xFFDFCEB1)))) }
        }
        Image(painterResource(if (step == 0) R.drawable.journey_mascot else R.drawable.journey_calendar),
            null, Modifier.align(Alignment.CenterHorizontally).size(150.dp))
        Text(journeyText(if (step == 0) "gender" else "personal"), color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(journeyText(if (step == 0) "genderIntro" else "journeyIntro"), color = Ink)
        if (step == 0) JourneyGenderChoices()
        else {
            JourneyChoice(journeyText("normal"), selected == null, "–") { selected = null }
            JourneyKind.entries.forEach { kind ->
                JourneyChoice(journeyText(kind.nameKey()), selected == kind, icon = kind.icon()) { selected = kind }
            }
        }
        Spacer(Modifier.height(12.dp))
        JourneyPrimary(journeyText("next"), enabled = step > 0 || state.gender in selectableGenders) {
            if (step == 0 && state.gender == JourneyGender.FEMALE) step = 1
            else if (step == 1 && selected != null) editing = selected
            else onContinue()
        }
        if (step > 0) TextButton(onClick = onContinue, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(journeyText("skip"), color = Forest)
        }
    }
    editing?.let { kind ->
        JourneyFullDialog({ editing = null }) { close ->
            JourneyEditor(kind, null, { close(); onContinue() })
        }
    }
}

@Composable
fun JourneyFullDialog(onDismiss: () -> Unit, content: @Composable (close: () -> Unit) -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val view = androidx.compose.ui.platform.LocalView.current
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    window.isStatusBarContrastEnforced = false
                    window.isNavigationBarContrastEnforced = false
                }
                androidx.core.view.WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = true
                    isAppearanceLightNavigationBars = true
                }
            }
        }
        Box(Modifier.fillMaxSize().background(Paper)) { content(onDismiss) }
    }
}

@Composable
private fun JourneyDate(label: String, date: LocalDate, onChange: (LocalDate) -> Unit, maxToday: Boolean = true, selected: Boolean = true) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SaatColors.panel(Color(0xFFFFFBF4)))
        .border(1.dp, SaatColors.panel(Color(0xFFDFD2C1)), RoundedCornerShape(14.dp)).clickable {
            DatePickerDialog(context, { _, y, m, d -> onChange(LocalDate.of(y, m + 1, d)) },
                date.year, date.monthValue - 1, date.dayOfMonth).apply {
                if (maxToday) datePicker.maxDate = System.currentTimeMillis()
            }.show()
        }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.saat_calendar_active), null, Modifier.size(25.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = Forest, fontSize = 12.sp)
            Text(if (selected) date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)) else journeyText("selectDate"),
                color = Ink, fontWeight = FontWeight.SemiBold)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Forest)
    }
}

@Composable
private fun JourneyCycleLength(days: Int, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SaatColors.panel(Color(0xFFE9EBD5))).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(journeyText("cycleLength"), Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = { onChange(days - 1) }, enabled = days > 15) { Text("−", fontSize = 20.sp) }
            Text("$days", color = Forest, fontWeight = FontWeight.Bold)
            TextButton(onClick = { onChange(days + 1) }, enabled = days < 60) { Text("+", fontSize = 20.sp) }
        }
        Text(journeyText("cycleLengthHint"), color = Forest, fontSize = 12.sp)
    }
}

@Composable
private fun JourneyReminderSettings(state: JourneyState) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    fun permitted() = androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        (android.os.Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED)
    var permission by remember { mutableStateOf(permitted()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permission = granted
        store.setJourneyReminders(granted)
    }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        permission = permitted()
        onPauseOrDispose {}
    }
    LaunchedEffect(permission) { if (permission) JourneyReminderScheduler.schedule(context) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(journeyText("journeyReminder"), Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
            Switch(state.journeyReminders && permission, { enabled ->
                if (enabled && !permission) {
                    if (android.os.Build.VERSION.SDK_INT >= 33) launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    else context.openAppNotificationSettings()
                }
                else store.setJourneyReminders(enabled)
            })
        }
        Text(journeyText("journeyReminderInfo"), color = Forest, fontSize = 13.sp)
        if (!permission) {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                TextButton(onClick = { launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text(journeyText("notificationPermission"), color = Forest)
                }
            }
            TextButton(onClick = { context.openAppNotificationSettings() }) {
                Text(journeyText("notificationSettings"), color = Forest)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JourneyConditionPicker(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    var editing by remember { mutableStateOf<JourneyKind?>(null) }
    var showCalendar by remember { mutableStateOf(false) }
    var confirmNormal by remember { mutableStateOf(false) }
    val state by store.state.collectAsStateWithLifecycle()
    val active = state.active()
    if (showCalendar) {
        PersonalJourneyHost(initial = "calendar", onDismiss = onDismiss)
    } else if (editing != null) {
        val kind = editing!!
        JourneyFullDialog({ editing = null }) {
            JourneyEditor(kind, active?.takeIf { it.kind == kind }, {
                if (kind == JourneyKind.PERIOD && store.state.value.active()?.kind == kind) showCalendar = true
                else onDismiss()
            }, requireDue = kind == JourneyKind.PREGNANCY)
        }
    } else ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Paper
    ) {
        Column(
            Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(journeyText("currentCondition"), color = Forest, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(journeyText("journeyIntro"), color = Ink)
            JourneyKind.entries.forEach { kind ->
                JourneyChoice(journeyText(kind.nameKey()), active?.kind == kind, icon = kind.icon()) { editing = kind }
            }
            JourneyChoice(journeyText("normal"), active == null, "–") {
                if (active == null) onDismiss() else confirmNormal = true
            }
            if (state.records.any { it.kind == JourneyKind.PERIOD }) {
                TextButton(
                    onClick = { showCalendar = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(journeyText("openCalendar"), color = Forest)
                }
            }
        }
    }
    if (confirmNormal && active != null) {
        AlertDialog(onDismissRequest = { confirmNormal = false },
            title = { Text(journeyText("normal")) },
            text = { Text(journeyText("endConditionInfo")) },
            confirmButton = { TextButton(onClick = {
                store.finish(active.id)
                confirmNormal = false
                onDismiss()
            }) { Text(journeyText("confirmEnd")) } },
            dismissButton = { TextButton(onClick = { confirmNormal = false }) { Text(journeyText("cancel")) } })
    }
}

@Composable
private fun JourneyEditor(kind: JourneyKind, existing: JourneyRecord?, onClose: () -> Unit,
                          initialDate: LocalDate = LocalDate.now(), finishOn: LocalDate? = null, requireDue: Boolean = false) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    var start by remember { mutableStateOf(existing?.start ?: initialDate) }
    var end by remember { mutableStateOf(finishOn ?: existing?.end ?: LocalDate.now()) }
    var closed by remember { mutableStateOf(finishOn != null || existing?.end != null) }
    var due by remember { mutableStateOf(existing?.due) }
    var hasDue by remember { mutableStateOf(existing?.due != null || requireDue) }
    var error by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var symptoms by remember { mutableStateOf(existing?.symptoms?.toSet() ?: emptySet()) }
    var pendingTransition by remember { mutableStateOf<JourneyRecord?>(null) }
    var useLmp by remember { mutableStateOf(false) }
    var lmp by remember { mutableStateOf(existing?.due?.minusDays(280) ?: initialDate) }
    var cycleLength by remember { mutableIntStateOf(store.state.value.cycleLength) }
    var offerPermission by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        store.setJourneyReminders(granted)
        if (granted) JourneyReminderScheduler.schedule(context)
        onClose()
    }
    fun saveCycle() {
        if (kind == JourneyKind.PERIOD && cycleLength != store.state.value.cycleLength) store.setCycleLength(cycleLength)
    }
    fun completeSave() {
        saveCycle()
        if (existing == null && store.state.value.journeyReminders && !store.hasOfferedReminderPermission() &&
            android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            offerPermission = true
        } else onClose()
    }
    JourneyPage(journeyText(if (finishOn != null && kind == JourneyKind.PERIOD) "logEnd" else if (kind == JourneyKind.PERIOD && existing == null) "logStart" else kind.nameKey()), onClose) {
        if (kind != JourneyKind.PERIOD) MaternalEditorHero(kind)
        if (finishOn != null) {
            JourneyDate(journeyText("end"), end, { end = it })
            Text(journeyText("endInfo"), Modifier.fillMaxWidth().background(SaatColors.panel(Color(0xFFE4ECD9)), RoundedCornerShape(14.dp)).padding(14.dp), color = Forest)
        } else if (kind == JourneyKind.PREGNANCY) {
            Text(journeyText("dateIntro"), color = Ink)
            if (!requireDue) Row(verticalAlignment = Alignment.CenterVertically) {
                Text(journeyText("due") + " · " + journeyText("optional"), Modifier.weight(1f), color = Forest)
                Switch(hasDue, { checked ->
                    hasDue = checked
                })
            }
            if (hasDue) {
                JourneyChoice(journeyText("dueOption"), !useLmp, icon = R.drawable.saat_calendar_active) {
                    useLmp = false
                }
                JourneyChoice(journeyText("lmp"), useLmp, icon = R.drawable.saat_haid_active) {
                    lmp = due?.minusDays(280) ?: lmp; useLmp = true
                }
                if (useLmp) JourneyDate(journeyText("lmp"), lmp, { lmp = it; due = it.plusDays(280) }, selected = due != null)
                else JourneyDate(journeyText("dueOption"), due ?: start.plusDays(280), { due = it }, false, selected = due != null)
            }
        } else {
            JourneyDate(journeyText("start"), start, { start = it })
            if (kind == JourneyKind.PERIOD) {
                JourneyCycleLength(cycleLength) { cycleLength = it }
                Text(journeyText("symptoms"), color = Ink, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("cramps", "tired", "headache").forEach { key ->
                        FilterChip(selected = key in symptoms, onClick = {
                            symptoms = if (key in symptoms) symptoms - key else symptoms + key
                        }, label = { Text(journeyText(key), fontSize = 12.sp) })
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(journeyText("markEnded"), Modifier.weight(1f), color = Forest)
                Switch(closed, { closed = it })
            }
            if (closed) JourneyDate(journeyText("end"), end, { end = it })
        }
        if (finishOn == null) OutlinedTextField(value = note, onValueChange = { note = it.take(2000) },
            label = { Text(journeyText("notesHint")) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        if (error) Text(journeyText(if (requireDue && due == null) "selectDueFirst" else "invalid"),
            color = MaterialTheme.colorScheme.error)
        JourneyPrimary(journeyText(if (finishOn != null) "confirmEnd" else "save")) {
            if (requireDue && due == null) { error = true; return@JourneyPrimary }
            val savedDue = if (kind == JourneyKind.PREGNANCY && hasDue) due else null
            val record = existing?.copy(start = start, end = if (closed) end else null, due = savedDue, note = note, symptoms = symptoms.toList())
                ?: JourneyRecord(kind = kind, start = start, end = if (closed) end else null, due = savedDue, note = note, symptoms = symptoms.toList())
            val active = store.state.value.active()
            if (existing == null && active != null && active.kind != kind) {
                pendingTransition = record
            } else if (store.put(record)) completeSave() else error = true
        }
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(journeyText("cancel"), color = Forest) }
    }
    pendingTransition?.let { record ->
        AlertDialog(onDismissRequest = { pendingTransition = null },
            text = { Text(journeyText(if (store.state.value.active()?.let { record.start <= it.start } == true)
                "replaceActiveInfo" else "transitionInfo")) },
            confirmButton = { TextButton(onClick = {
                pendingTransition = null
                if (store.transition(record)) completeSave() else error = true
            }) { Text(journeyText("save")) } },
            dismissButton = { TextButton(onClick = { pendingTransition = null }) { Text(journeyText("cancel")) } })
    }
    if (offerPermission) {
        fun skipPermission() {
            store.markReminderPermissionOffered()
            store.setJourneyReminders(false)
            onClose()
        }
        AlertDialog(onDismissRequest = { skipPermission() },
            title = { Text(journeyText("journeyReminder")) },
            text = { Text(journeyText("journeyReminderInfo")) },
            confirmButton = { TextButton(onClick = {
                store.markReminderPermissionOffered()
                offerPermission = false
                if (android.os.Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }) { Text(journeyText("notificationPermission")) } },
            dismissButton = { TextButton(onClick = { skipPermission() }) { Text(journeyText("skip")) } })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JourneyGenderSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    val state by store.state.collectAsStateWithLifecycle()
    var choosingCondition by remember { mutableStateOf(false) }
    if (choosingCondition) { JourneyConditionPicker(onDismiss); return }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Paper) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(journeyText("gender"), color = Forest, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(journeyText("genderIntro"), color = Forest)
            selectableGenders.forEach { gender ->
                JourneyChoice(journeyText(gender.labelKey()), gender == state.gender, gender.symbol()) {
                    store.setGender(gender)
                    if (gender == JourneyGender.FEMALE) choosingCondition = true else onDismiss()
                }
            }
        }
    }
}

@Composable
private fun JourneyRow(label: String, icon: Int, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SaatColors.panel(Color(0xFFFCF4E9)))
        .border(1.dp, SaatColors.panel(Color(0xFFE5D8C7)), RoundedCornerShape(14.dp)).clickable(onClick = onClick)
        .padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(icon), null, Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
        Icon(Icons.Default.ChevronRight, null, tint = Forest)
    }
}

@Composable
private fun JourneyHero(record: JourneyRecord) {
    Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(22.dp))
        .background(Brush.horizontalGradient(record.kind.colors()))) {
        JourneyLandscape()
        Image(
            painterResource(record.kind.art()),
            null,
            Modifier.align(Alignment.BottomEnd).padding(end = 10.dp).height(176.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.FillHeight
        )
        Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.60f).padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(record.subtitle()?.let { journeyText(it.first) + " " + it.second } ?: journeyText(record.kind.nameKey()),
                color = Forest, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            val date = if (record.kind == JourneyKind.PREGNANCY) record.due else record.start
            if (date != null) {
                Text(journeyText(if (record.kind == JourneyKind.PREGNANCY) "due" else "start"), color = Ink, fontSize = 13.sp)
                Text(date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)), color = Ink, fontWeight = FontWeight.SemiBold)
            }
            if (record.kind == JourneyKind.PREGNANCY && record.due != null) {
                val progress = (ChronoUnit.DAYS.between(record.due.minusDays(280), LocalDate.now()) / 280f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(.85f).height(6.dp).clip(RoundedCornerShape(6.dp)),
                    color = Forest,
                    trackColor = SaatColors.panel(Color(0xFFCCD2AC)),
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
        }
    }
}

@Composable
fun PersonalJourneyHost(
    initial: String = "manage",
    onOpenTool: (String) -> Unit = {},
    onOpenVerse: (Int, Int) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    if (initial == "gender") { JourneyGenderSheet(onDismiss); return }
    if (initial == "choose") { JourneyConditionPicker(onDismiss); return }
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    val state = rememberJourneyState()
    var page by remember(initial) { mutableStateOf(initial) }
    var editKind by remember { mutableStateOf<JourneyKind?>(null) }
    var editing by remember { mutableStateOf<JourneyRecord?>(null) }
    var editDate by remember { mutableStateOf(LocalDate.now()) }
    var finishDate by remember { mutableStateOf<LocalDate?>(null) }
    var deleting by remember { mutableStateOf<String?>(null) }
    var browseGuideKind by remember { mutableStateOf<JourneyKind?>(null) }
    var selected by remember(state.active()?.id) { mutableStateOf(state.active()?.kind) }
    fun back() {
        if (browseGuideKind != null) { browseGuideKind = null; return }
        if (page == "history" && initial == "calendar") page = "calendar"
        else if (page != initial) page = initial
        else onDismiss()
    }
    fun edit(kind: JourneyKind, record: JourneyRecord? = null, date: LocalDate = LocalDate.now(), finish: LocalDate? = null) {
        editKind = kind; editing = record; editDate = date; finishDate = finish
    }
    JourneyFullDialog(onDismiss) {
        val active = state.active()
        when {
            browseGuideKind != null -> WomenGuideBrowserScreen(
                kind = browseGuideKind!!,
                activeRecord = active,
                onBack = { browseGuideKind = null },
                onOpenTool = { tool -> onDismiss(); onOpenTool(tool) },
                onOpenVerse = { chapter, ayah -> onDismiss(); onOpenVerse(chapter, ayah) }
            )
            page == "calendar" -> JourneyCalendar(state, { back() }, { page = "history" },
                onStart = { day -> edit(JourneyKind.PERIOD, date = day) },
                onEnd = { record, day -> edit(JourneyKind.PERIOD, record, finish = day) },
                onEdit = { record -> edit(record.kind, record) })
            page == "history" -> JourneyPage(journeyText("periodHistory"), { back() }) {
                val records = state.records.filter { it.kind == JourneyKind.PERIOD }.sortedByDescending { it.start }
                if (records.isEmpty()) Text(journeyText("empty"), color = Ink)
                records.forEach { r -> JourneyRow(r.start.toString() + (r.end?.let { " – $it" } ?: ""),
                    r.kind.icon()) { edit(r.kind, r) } }
            }
            page == "guide" && active?.kind == JourneyKind.PERIOD ->
                PeriodWorshipGuide(
                    onBack = { back() },
                    onOpenTool = { tool -> onDismiss(); onOpenTool(tool) },
                    record = active,
                    onOpenVerse = { chapter, ayah -> onDismiss(); onOpenVerse(chapter, ayah) }
                )
            page == "guide" && active != null -> MaternalWorshipGuide(
                record = active, onBack = { back() },
                onOpenTool = { tool -> onDismiss(); onOpenTool(tool) },
                onEdit = { edit(active.kind, active) },
                onFinish = { edit(active.kind, active, finish = LocalDate.now()) },
                onBirth = { day -> store.recordBirth(active.id, day) },
                onRecovery = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.who.int/health-topics/maternal-health"))) }
                },
                onOpenVerse = { chapter, ayah -> onDismiss(); onOpenVerse(chapter, ayah) },
                reminders = { JourneyReminderSettings(state) }
            )
            else -> JourneyPage(journeyText("personal"), { back() }) {
                if (state.gender == JourneyGender.FEMALE) {
                    val art = selected?.art() ?: R.drawable.journey_mascot
                    Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(selected?.colors() ?: listOf(SaatColors.panel(Color(0xFFF5F0DD)), SaatColors.panel(Color(0xFFE1E6BF)))))) {
                        Image(
                            painterResource(art),
                            null,
                            Modifier.align(Alignment.BottomEnd).padding(end = 10.dp).height(144.dp),
                            contentScale = androidx.compose.ui.layout.ContentScale.FillHeight
                        )
                        Text(journeyText("personal"), Modifier.align(Alignment.CenterStart).fillMaxWidth(.55f).padding(start = 14.dp),
                            color = Forest, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(journeyText("currentCondition"), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    JourneyChoice(journeyText("normal"), selected == null, "–") { selected = null }
                    JourneyKind.entries.forEach { kind -> JourneyChoice(journeyText(kind.nameKey()), selected == kind, icon = kind.icon()) { selected = kind } }
                    JourneyPrimary(journeyText("saveChanges")) {
                        if (selected == active?.kind) onDismiss()
                        else if (selected == null && active != null) edit(active.kind, active, finish = LocalDate.now())
                        else selected?.let { kind -> edit(kind) }
                    }
                    if (active != null) JourneyRow(journeyText("guide"), R.drawable.worship_ui_ibadah) { page = "guide" }
                    Text(journeyText("worshipGuide"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    JourneyKind.entries.forEach { kind ->
                        JourneyRow(journeyText(kind.guideTitleKey()), kind.icon()) {
                            if (active?.kind == kind) page = "guide" else browseGuideKind = kind
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(journeyText("pauseTracker"), Modifier.weight(1f), color = Ink)
                        Switch(state.pauseTracker, { store.setPreferences(it, state.pauseReminders) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(journeyText("pauseReminders"), Modifier.weight(1f), color = Ink)
                        Switch(state.pauseReminders, { store.setPreferences(state.pauseTracker, it) })
                    }
                    JourneyReminderSettings(state)
                } else Text(journeyText("genderIntro"), color = Ink)
                Text(journeyText("privateData"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(journeyText("privacy"), color = Forest, fontSize = 14.sp)
                state.records.sortedByDescending { it.start }.forEach { r ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(journeyText(r.kind.nameKey()) + " · " + r.start, Modifier.weight(1f), color = Ink)
                        if (state.gender == JourneyGender.FEMALE) TextButton(onClick = { edit(r.kind, r) }) { Text(journeyText("edit")) }
                        TextButton(onClick = { deleting = r.id }) { Text(journeyText("delete")) }
                    }
                }
                if (state.records.isNotEmpty()) TextButton(onClick = { deleting = "*" }) { Text(journeyText("deleteAll")) }
            }
        }
    }
    editKind?.let { kind ->
        JourneyFullDialog({ editKind = null }) { close ->
            JourneyEditor(kind, editing, {
                close()
                if (initial == "calendar") { page = "calendar" }
                else if (page == "manage") onDismiss()
            }, initialDate = editDate, finishOn = finishDate, requireDue = kind == JourneyKind.PREGNANCY)
        }
    }
    deleting?.let { id ->
        AlertDialog(onDismissRequest = { deleting = null }, text = { Text(journeyText("deleteConfirm")) },
            confirmButton = { TextButton(onClick = { if (id == "*") store.clear() else store.remove(id); deleting = null }) { Text(journeyText("delete")) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(journeyText("cancel")) } })
    }
}

@Composable
private fun JourneyCalendar(state: JourneyState, onBack: () -> Unit, onHistory: () -> Unit,
                            onStart: (LocalDate) -> Unit, onEnd: (JourneyRecord, LocalDate) -> Unit,
                            onEdit: (JourneyRecord) -> Unit) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(LocalDate.now()) }
    val context = LocalContext.current
    val starts = state.records.filter { it.kind == JourneyKind.PERIOD }.map { it.start }.sorted()
    val interval = starts.zipWithNext { a, b -> ChronoUnit.DAYS.between(a, b) }.filter { it in 15..60 }
        .takeLast(6).takeIf { it.isNotEmpty() }?.average()?.toLong() ?: state.cycleLength.toLong()
    val duration = state.estimatedPeriodDuration().coerceIn(1, interval - 1)
    val active = state.active()?.takeIf { it.kind == JourneyKind.PERIOD }
    fun predicted(d: LocalDate): Boolean {
        if (!d.isAfter(state.displayDay)) return false
        if (active != null) return d.isBefore(active.start.plusDays(duration))
        val last = starts.lastOrNull() ?: return false
        return state.predictedPeriod() != null && d.isAfter(last) &&
            ChronoUnit.DAYS.between(last, d) % interval < duration
    }
    val record = state.records.firstOrNull { it.kind == JourneyKind.PERIOD && it.includes(selected) }
    val heroRecord = active ?: record
    val dash = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
    JourneyPage(journeyText("periodCalendar"), onBack, calendarHeader = true, calendarAction = {
        DatePickerDialog(context, { _, year, monthIndex, day ->
            selected = LocalDate.of(year, monthIndex + 1, day)
            month = YearMonth.from(selected)
        }, selected.year, selected.monthValue - 1, selected.dayOfMonth).show()
    }) {
        if (heroRecord != null) {
            Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(20.dp))
                .background(SaatColors.panel(Color(0xFFF3DFDA)))) {
                Image(painterResource(R.drawable.period_ui_hibiscus), null,
                    Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(108.dp))
                Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.64f).padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Box(Modifier.size(9.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFFB76A76)))
                        Text(journeyText("currentCycle"), color = Forest, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(journeyText("periodDayNumber").replace("%s",
                        heroRecord.dayNumber(if (active != null) state.displayDay else selected).toString()),
                        color = Forest, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text(if (heroRecord.start == state.displayDay) journeyText("periodStartedToday")
                        else journeyShortDate(heroRecord.start), color = Forest, fontSize = 14.sp)
                }
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(SaatColors.panel(Color(0xFFFCF6ED)))
            .border(1.dp, SaatColors.panel(Color(0xFFE5D9CA)), RoundedCornerShape(20.dp)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { month = month.minusMonths(1); selected = month.atDay(1) }) {
                    Text("‹", fontSize = 26.sp, color = Forest)
                }
                Text(month.format(DateTimeFormatter.ofPattern("LLLL yyyy",
                    java.util.Locale.forLanguageTag(journeyLanguageTag()))).replaceFirstChar { it.uppercase() }, Modifier.weight(1f),
                    color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                IconButton(onClick = { month = month.plusMonths(1); selected = month.atDay(1) }) {
                    Text("›", fontSize = 26.sp, color = Forest)
                }
            }
            HorizontalDivider(color = SaatColors.panel(Color(0xFFE5D9CA)))
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                (1..7).forEach { d ->
                    Text(java.time.DayOfWeek.of(d).getDisplayName(java.time.format.TextStyle.SHORT,
                        java.util.Locale.forLanguageTag(journeyLanguageTag())).replaceFirstChar { it.uppercase() },
                        Modifier.weight(1f), color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            val offset = month.atDay(1).dayOfWeek.value - 1
            for (row in 0 until (offset + month.lengthOfMonth() + 6) / 7) {
                Row(Modifier.fillMaxWidth()) {
                    for (col in 0..6) {
                        val d = row * 7 + col - offset + 1
                        val date = if (d in 1..month.lengthOfMonth()) month.atDay(d) else null
                        val logged = date != null && state.records.any { it.kind == JourneyKind.PERIOD && it.includes(date) }
                        val estimated = date != null && predicted(date)
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(if (logged) Color(0xFFC3757D) else Color.Transparent)
                            .then(if (date != null && date == selected) Modifier.border(2.dp, Forest,
                                androidx.compose.foundation.shape.CircleShape) else Modifier)
                            .then(if (estimated && !logged) Modifier.drawBehind {
                                drawCircle(Color(0xFFB75F70), radius = size.minDimension / 2 - 1.dp.toPx(),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx(), pathEffect = dash))
                            } else Modifier)
                            .clickable(enabled = date != null) { if (date != null) selected = date },
                            contentAlignment = Alignment.Center) {
                            if (date != null) Text(d.toString(), color = if (logged) Color.White else Ink, fontSize = 14.sp)
                        }
                    }
                }
            }
            HorizontalDivider(color = SaatColors.panel(Color(0xFFE5D9CA)))
            Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("●  " + journeyText("logged"), color = Color(0xFFB76A76), fontSize = 13.sp)
                Text("◌  " + journeyText("estimated"), color = Forest, fontSize = 13.sp)
            }
        }
        if (active != null) JourneyPrimary(journeyText("logEnd")) { onEnd(active, LocalDate.now()) }
        else if (record != null) JourneyPrimary(journeyText("edit")) { onEdit(record) }
        else if (!selected.isAfter(state.displayDay)) JourneyPrimary(journeyText("logStart")) { onStart(selected) }
        else {
            Text(journeyText("predictionNote"), color = Forest, fontSize = 13.sp)
            JourneyPrimary(journeyText("logStartToday")) { onStart(state.displayDay) }
        }
        Text(journeyText("cycleSummary"), color = Forest, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(SaatColors.panel(Color(0xFFFCF6ED)))
            .border(1.dp, SaatColors.panel(Color(0xFFE5D9CA)), RoundedCornerShape(18.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            listOf(interval to "cycleDays", duration to "periodDays").forEachIndexed { index, (days, label) ->
                if (index > 0) Box(Modifier.width(1.dp).height(44.dp).background(SaatColors.panel(Color(0xFFD9DCCB))))
                Column(Modifier.weight(1f).padding(start = if (index == 0) 0.dp else 16.dp)) {
                    Text("$days " + journeyText("day").lowercase(), color = Color(0xFFAD596B),
                        fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(journeyText(label), color = Forest, fontSize = 13.sp)
                }
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(SaatColors.panel(Color(0xFFFCF6ED)))
            .border(1.dp, SaatColors.panel(Color(0xFFE5D9CA)), RoundedCornerShape(18.dp)).padding(12.dp)) {
            JourneyReminderSettings(state)
        }
        JourneyRow(journeyText("periodHistory"), R.drawable.saat_history_active, onHistory)
        Text(journeyText("predictionNote"), color = Forest, fontSize = 13.sp)
    }
}

/** Shown once after entering the app. Sensitive choices stay on this device. */
@Composable
fun JourneyProfilePrompt(onDone: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    var gender by remember { mutableStateOf<JourneyGender?>(null) }
    var conditionStep by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<JourneyKind?>(null) }
    var showCalendar by remember { mutableStateOf(false) }
    val close = {
        if (!store.state.value.profilePromptCompleted && gender != null) store.setGender(gender!!)
        onDone()
    }
    if (showCalendar) {
        PersonalJourneyHost(initial = "calendar", onDismiss = close)
    } else if (editing != null) {
        val kind = editing!!
        JourneyFullDialog({ editing = null }) {
            JourneyEditor(kind, null, {
                if (kind == JourneyKind.PERIOD && store.state.value.active()?.kind == kind) showCalendar = true
                else close()
            }, requireDue = kind == JourneyKind.PREGNANCY)
        }
    } else Dialog(onDismissRequest = { if (conditionStep) close() }) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(SaatColors.panel(Color(0xFFFFFBF3)), SaatColors.panel(Color(0xFFE4EDDB)))))
            .border(1.dp, Color.White.copy(alpha = .8f), RoundedCornerShape(28.dp))
            .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.journey_mascot), null,
                Modifier.align(Alignment.CenterHorizontally).size(82.dp))
            Text(journeyText(if (conditionStep) "currentCondition" else "gender"),
                color = Forest, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(journeyText(if (conditionStep) "journeyIntro" else "genderIntro"), color = Ink, fontSize = 14.sp)
            if (!conditionStep) {
                selectableGenders.forEach { value ->
                    JourneyChoice(journeyText(value.labelKey()), gender == value, value.symbol()) { gender = value }
                }
                JourneyPrimary(journeyText("next"), enabled = gender != null) {
                    if (gender == JourneyGender.FEMALE) {
                        store.setGender(JourneyGender.FEMALE, completePrompt = false)
                        conditionStep = true
                    } else close()
                }
            } else {
                JourneyChoice(journeyText("normal"), false, "–") { close() }
                JourneyKind.entries.forEach { kind ->
                    JourneyChoice(journeyText(kind.nameKey()), false, icon = kind.icon()) { editing = kind }
                }
                TextButton(onClick = close, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(journeyText("skip"), color = Forest)
                }
            }
            Text(journeyText("privacy"), color = Forest, fontSize = 12.sp)
        }
    }
}
