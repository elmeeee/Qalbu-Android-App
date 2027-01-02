package app.kamy.saatApp.features.personaljourney

import app.kamy.saatApp.design.theme.SaatColors

import android.app.DatePickerDialog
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.R
import app.kamy.saatApp.core.config.LocalWomenWorshipGuideCatalog
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import java.time.LocalDate

private val MaternalInk get() = SaatColors.ink(Color(0xFF173728))
private val MaternalPaper get() = SaatColors.panel(Color(0xFFFAF2E6))

internal fun JourneyKind.guideTitleKey() = when (this) {
    JourneyKind.PERIOD -> "periodGuideTitle"
    JourneyKind.PREGNANCY -> "pregnancyGuideTitle"
    JourneyKind.POSTPARTUM -> "postpartumGuideTitle"
}

internal fun JourneyKind.guideSubtitleKey() = when (this) {
    JourneyKind.PERIOD -> "periodGuideSubtitle"
    JourneyKind.PREGNANCY -> "pregnancyGuideSubtitle"
    JourneyKind.POSTPARTUM -> "postpartumGuideSubtitle"
}

@Composable
internal fun MaternalEditorHero(kind: JourneyKind) {
    val pregnant = kind == JourneyKind.PREGNANCY
    val colors = if (pregnant) listOf(SaatColors.panel(Color(0xFFF3EED9)), SaatColors.panel(Color(0xFFDDE7C5)))
        else listOf(SaatColors.panel(Color(0xFFF4E6ED)), SaatColors.panel(Color(0xFFE6D3E2)))
    Box(Modifier.fillMaxWidth().height(122.dp).clip(RoundedCornerShape(20.dp))
        .background(Brush.horizontalGradient(colors))) {
        Image(
            painterResource(if (pregnant) R.drawable.journey_pregnancy else R.drawable.journey_postpartum),
            null,
            Modifier.align(Alignment.BottomEnd).padding(end = 10.dp).height(116.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.FillHeight
        )
        Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.64f).padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(journeyText(kind.guideTitleKey()), color = MaternalInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(journeyText(kind.guideSubtitleKey()), color = MaternalInk, fontSize = 13.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
internal fun MaternalHomeGuideCard(kind: JourneyKind, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
        .background(SaatColors.panel(Color(0xFFE5E9D5))).clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Image(painterResource(R.drawable.period_ui_book), null, Modifier.size(44.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(journeyText(kind.guideTitleKey()), color = MaternalInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(journeyText(kind.guideSubtitleKey()), color = MaternalInk, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = MaternalInk)
    }
}

@Composable
internal fun MaternalWorshipGuide(
    record: JourneyRecord,
    onBack: () -> Unit,
    onOpenTool: (String) -> Unit,
    onEdit: () -> Unit,
    onFinish: () -> Unit,
    onBirth: (LocalDate) -> Boolean,
    onRecovery: () -> Unit,
    onOpenVerse: (Int, Int) -> Unit = { _, _ -> },
    reminders: @Composable () -> Unit
) {
    val pregnant = record.kind == JourneyKind.PREGNANCY
    val context = LocalContext.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    val guide = remember(context, record.kind) {
        LocalWomenWorshipGuideCatalog.getGuide(context, record.kind)
    }
    var selectedTab by remember(record.kind) { mutableStateOf(WomenGuideTab.OVERVIEW) }
    var birthDate by remember { mutableStateOf<LocalDate?>(null) }
    var birthError by remember { mutableStateOf(false) }
    val colors = if (pregnant) listOf(SaatColors.panel(Color(0xFFF3EED9)), SaatColors.panel(Color(0xFFDDE7C5)))
        else listOf(SaatColors.panel(Color(0xFFF4E6ED)), SaatColors.panel(Color(0xFFE6D3E2)))
    Column(
        Modifier.fillMaxSize().background(MaternalPaper).statusBarsPadding().navigationBarsPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().background(MaternalPaper).padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaternalInk) }
            Text(
                guide?.title(lang) ?: journeyText(record.kind.guideTitleKey()),
                color = MaternalInk,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(color = SaatColors.panel(Color(0xFFE5D9C8)).copy(alpha = 0.7f))
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(174.dp).background(Brush.horizontalGradient(colors))) {
                Image(
                    painterResource(if (pregnant) R.drawable.journey_pregnancy else R.drawable.journey_postpartum),
                    null,
                    Modifier.align(Alignment.BottomEnd).padding(end = 12.dp).height(166.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.FillHeight
                )
                Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.59f).padding(start = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(journeyText("periodHeroTitle"), color = MaternalInk, fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 31.sp)
                    Text(
                        guide?.subtitle(lang) ?: journeyText(record.kind.guideSubtitleKey()),
                        color = MaternalInk,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
            Column(
                Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WomenGuideProgressPill(
                    kind = record.kind,
                    record = record,
                    today = LocalDate.now(),
                    lang = lang
                )
                if (!pregnant) {
                    AdzanPauseStatusBanner(lang = lang)
                }
            }
            if (guide != null) {
                WomenGuideTabBar(selected = selectedTab, onSelect = { selectedTab = it }, lang = lang)
                WomenGuideContentBody(
                    guide = guide,
                    selectedTab = selectedTab,
                    lang = lang,
                    onOpenTool = onOpenTool,
                    onOpenVerse = onOpenVerse,
                    extraActionsSlot = {
                        Text(journeyText("periodNotes"), color = MaternalInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        GuideRow(
                            journeyText(if (pregnant) "changeDue" else "endPostpartum"),
                            journeyText(if (pregnant) "due" else "endInfo"),
                            R.drawable.period_ui_calendar,
                            if (pregnant) onEdit else onFinish,
                            highlighted = true
                        )
                        if (pregnant) {
                            GuideRow(journeyText("birth"), journeyText("recordBirthInfo"), R.drawable.journey_postpartum, {
                                val initial = birthDate ?: LocalDate.now()
                                DatePickerDialog(context, { _, y, m, d -> birthDate = LocalDate.of(y, m + 1, d) },
                                    initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
                                    datePicker.maxDate = System.currentTimeMillis()
                                }.show()
                            })
                        } else {
                            GuideRow(journeyText("recovery"), journeyText("sourceHealth"),
                                R.drawable.journey_postpartum, onRecovery)
                        }
                        GuideRow(journeyText("notes"), journeyText("journeyNotes"), R.drawable.period_ui_book, { onEdit() })
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(SaatColors.panel(Color(0xFFE5E9D5))).padding(14.dp)
                        ) { reminders() }
                    }
                )
            } else {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(journeyText("maternalActions"), color = MaternalInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    GuideRow(journeyText("duaDhikr"), journeyText("periodDuaSubtitle"), R.drawable.period_ui_lantern,
                        { onOpenTool("doa-zikir") })
                    GuideRow(journeyText("periodListen"), journeyText("periodListenSubtitle"), R.drawable.period_ui_quran,
                        { onOpenTool("quran-audio") })
                    Text(journeyText("periodNotes"), color = MaternalInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    GuideRow(journeyText("qadaFidyah"), journeyText("maternalFastSubtitle"), R.drawable.period_ui_calendar,
                        { onOpenTool("fidyah") }, highlighted = true)
                    GuideRow(journeyText(if (pregnant) "changeDue" else "endPostpartum"),
                        journeyText(if (pregnant) "due" else "endInfo"),
                        R.drawable.period_ui_calendar, if (pregnant) onEdit else onFinish, highlighted = true)
                    if (pregnant) {
                        GuideRow(journeyText("birth"), journeyText("recordBirthInfo"), R.drawable.journey_postpartum, {
                            val initial = birthDate ?: LocalDate.now()
                            DatePickerDialog(context, { _, y, m, d -> birthDate = LocalDate.of(y, m + 1, d) },
                                initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
                                datePicker.maxDate = System.currentTimeMillis()
                            }.show()
                        })
                    } else {
                        GuideRow(journeyText("recovery"), journeyText("postpartumGuideSubtitle"),
                            R.drawable.journey_postpartum, onRecovery)
                    }
                    GuideRow(journeyText("notes"), journeyText("journeyNotes"), R.drawable.period_ui_book, { onEdit() })
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(SaatColors.panel(Color(0xFFE5E9D5))).padding(14.dp)) { reminders() }
                }
            }
            GuideLandscape()
        }
    }
    birthDate?.let { day ->
        AlertDialog(onDismissRequest = { birthDate = null; birthError = false },
            title = { Text(journeyText("birth")) },
            text = {
                Column {
                    Text(journeyShortDate(day))
                    Text(journeyText("recordBirthInfo"))
                    if (birthError) Text(journeyText("invalid"), color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = { TextButton(onClick = {
                if (onBirth(day)) { birthDate = null; birthError = false } else birthError = true
            }) { Text(journeyText("save")) } },
            dismissButton = { TextButton(onClick = { birthDate = null; birthError = false }) { Text(journeyText("cancel")) } })
    }
}
