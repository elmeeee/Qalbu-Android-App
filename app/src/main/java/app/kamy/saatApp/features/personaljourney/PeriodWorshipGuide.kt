package app.kamy.saatApp.features.personaljourney

import app.kamy.saatApp.design.components.saatGlassPanel
import app.kamy.saatApp.design.theme.SaatColors

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.graphics.Path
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

private val GuideInk get() = SaatColors.ink(Color(0xFF173728))
private val GuidePaper get() = SaatColors.panel(Color(0xFFFAF2E6))
private val GuideBorder get() = SaatColors.panel(Color(0xFFE5D9C8))

@Composable
internal fun PeriodHomeGuideCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
        .background(SaatColors.panel(Color(0xFFE5E9D5))).saatGlassPanel().clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Image(painterResource(R.drawable.period_ui_book), null, Modifier.size(44.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(journeyText("periodGuideTitle"), color = GuideInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(journeyText("periodGuideSubtitle"), color = GuideInk, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = GuideInk)
    }
}

@Composable
internal fun GuideRow(title: String, subtitle: String, @DrawableRes icon: Int, onClick: () -> Unit,
                     highlighted: Boolean = false) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
        .background(if (highlighted) SaatColors.panel(Color(0xFFE5E9D5)) else SaatColors.panel(Color(0xFFFFF8EF)))
        .saatGlassPanel().border(1.dp, GuideBorder, RoundedCornerShape(17.dp)).clickable(onClick = onClick)
        .heightIn(min = 68.dp).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(icon), null, Modifier.size(48.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = GuideInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(subtitle, color = SaatColors.muted(Color(0xFF45584D)), fontSize = 14.sp, lineHeight = 19.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = GuideInk)
    }
}

@Composable
private fun GuideHero() {
    Box(Modifier.fillMaxWidth().height(164.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(SaatColors.panel(Color(0xFFFAEFE5)), SaatColors.panel(Color(0xFFF6E0D8)))))
            val wave = Path().apply {
                moveTo(0f, size.height * .52f)
                cubicTo(size.width * .29f, size.height * .81f, size.width * .57f, size.height * .04f,
                    size.width, size.height * .17f)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(wave, Brush.horizontalGradient(listOf(SaatColors.panel(Color(0xFFF8DFD5)), SaatColors.panel(Color(0xFFF3CFC7)))))
            val edge = Path().apply {
                moveTo(0f, size.height * .96f)
                cubicTo(size.width * .23f, size.height * .82f, size.width * .55f, size.height * 1.08f,
                    size.width * .77f, size.height * .94f)
                cubicTo(size.width * .87f, size.height * .88f, size.width * .95f, size.height * .91f,
                    size.width, size.height * .93f)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(edge, GuidePaper)
        }
        Image(painterResource(R.drawable.journey_haid), null,
            Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(142.dp))
        Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.61f).padding(start = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(journeyText("periodHeroTitle"), color = GuideInk, fontSize = 27.sp, lineHeight = 31.sp,
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
            Text(journeyText("periodHeroSubtitle"), color = SaatColors.muted(Color(0xFF45584D)), fontSize = 14.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
internal fun GuideLandscape() {
    Box(Modifier.fillMaxWidth().height(94.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            fun hills(level: Float, color: Color) {
                val path = Path().apply {
                    moveTo(0f, size.height * level)
                    cubicTo(size.width * .19f, size.height * (level - .32f),
                        size.width * .36f, size.height * (level + .23f), size.width * .59f, size.height * level)
                    cubicTo(size.width * .76f, size.height * (level - .24f),
                        size.width * .87f, size.height * (level - .42f), size.width, size.height * (level - .3f))
                    lineTo(size.width, size.height); lineTo(0f, size.height); close()
                }
                drawPath(path, color)
            }
            hills(.56f, SaatColors.panel(Color(0xFFE9E4CD)))
            val mosque = SaatColors.panel(Color(0xFFD6D6B6))
            val w = size.width
            val h = size.height
            val dome = Path().apply {
                moveTo(w * .79f, h * .68f)
                cubicTo(w * .78f, h * .51f, w * .84f, h * .49f, w * .85f, h * .35f)
                cubicTo(w * .86f, h * .49f, w * .92f, h * .51f, w * .91f, h * .68f)
                close()
            }
            drawPath(dome, mosque)
            drawRect(mosque, androidx.compose.ui.geometry.Offset(w * .79f, h * .66f),
                androidx.compose.ui.geometry.Size(w * .12f, h * .22f))
            listOf(.765f, .93f).forEach { x ->
                val tower = Path().apply {
                    moveTo(w * x, h * .76f)
                    lineTo(w * x, h * .37f)
                    lineTo(w * (x + .008f), h * .22f)
                    lineTo(w * (x + .016f), h * .37f)
                    lineTo(w * (x + .016f), h * .76f)
                    close()
                }
                drawPath(tower, mosque)
            }
            hills(.77f, SaatColors.panel(Color(0xFFD9DAB9)))
            hills(1.02f, Color(0xFFC6CBA7))
        }
        Image(painterResource(R.drawable.journey_leaves), null,
            Modifier.align(Alignment.BottomStart).padding(start = 4.dp).size(62.dp))
    }
}

@Composable
internal fun PeriodWorshipGuide(
    onBack: () -> Unit,
    onOpenTool: (String) -> Unit,
    record: JourneyRecord? = null,
    onOpenVerse: (Int, Int) -> Unit = { _, _ -> }
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    val guide = remember(context) { LocalWomenWorshipGuideCatalog.getGuide(context, JourneyKind.PERIOD) }
    var selectedTab by remember { mutableStateOf(WomenGuideTab.OVERVIEW) }
    var info by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(GuidePaper).statusBarsPadding().navigationBarsPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().background(GuidePaper).padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = GuideInk) }
            Text(
                guide?.title(lang) ?: journeyText("periodGuideTitle"),
                color = GuideInk,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp
            )
        }
        HorizontalDivider(color = GuideBorder.copy(alpha = 0.7f))
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GuideHero()
            if (guide != null) {
                Column(
                    Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WomenGuideProgressPill(
                        kind = JourneyKind.PERIOD,
                        record = record,
                        today = LocalDate.now(),
                        lang = lang
                    )
                    if (record != null) {
                        AdzanPauseStatusBanner(lang = lang)
                    }
                }
                WomenGuideTabBar(selected = selectedTab, onSelect = { selectedTab = it }, lang = lang)
                WomenGuideContentBody(
                    guide = guide,
                    selectedTab = selectedTab,
                    lang = lang,
                    onOpenTool = onOpenTool,
                    onOpenVerse = onOpenVerse
                )
            } else {
                // Safe fallback if asset fails to load
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(journeyText("periodActions"), color = GuideInk, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    GuideRow(journeyText("duaDhikr"), journeyText("periodDuaSubtitle"), R.drawable.period_ui_lantern,
                        { onOpenTool("doa-zikir") })
                    GuideRow(journeyText("periodListen"), journeyText("periodListenSubtitle"), R.drawable.period_ui_quran,
                        { onOpenTool("quran-audio") })
                    GuideRow(journeyText("periodCharity"), journeyText("periodCharitySubtitle"), R.drawable.period_ui_charity,
                        { info = "periodCharity" })
                    Spacer(Modifier.height(4.dp))
                    Text(journeyText("periodNotes"), color = GuideInk, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    GuideRow(journeyText("periodQada"), journeyText("periodQadaSubtitle"), R.drawable.period_ui_calendar,
                        { onOpenTool("fidyah") }, highlighted = true)
                }
            }
            GuideLandscape()
        }
    }
    info?.let { key ->
        AlertDialog(onDismissRequest = { info = null }, title = { Text(journeyText(key)) },
            text = { Text(if (key == "periodCharity") journeyText("periodCharityInfo")
                else journeyText("prayerPeriodBody") + "\n\n" + journeyText("quranBody") + "\n\n" + journeyText("fastPeriodBody")) },
            confirmButton = { TextButton(onClick = { info = null }) { Text(journeyText("close")) } })
    }
}
