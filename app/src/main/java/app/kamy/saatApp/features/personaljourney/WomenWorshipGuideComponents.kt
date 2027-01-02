package app.kamy.saatApp.features.personaljourney

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.R
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.design.components.pressScale
import app.kamy.saatApp.design.components.saatGlassPanel
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.design.theme.TajweedFontFamily
import app.kamy.saatApp.domain.model.WomenGuideContent
import app.kamy.saatApp.domain.model.WorshipChecklistItem
import app.kamy.saatApp.domain.model.WorshipDalilItem
import app.kamy.saatApp.domain.model.WorshipDuaItem
import app.kamy.saatApp.domain.model.WorshipFaqItem
import app.kamy.saatApp.domain.model.WorshipQuickActionItem
import app.kamy.saatApp.domain.model.WorshipRuleStatus
import app.kamy.saatApp.domain.model.WorshipRuleSummaryItem
import app.kamy.saatApp.domain.model.WorshipTopicItem
import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal enum class WomenGuideTab(
    val labelId: String,
    val labelMs: String,
    val labelEn: String
) {
    OVERVIEW("Ringkasan", "Ringkasan", "Overview"),
    FIQH("Fikih", "Fikah", "Fiqh"),
    DALIL("Dalil", "Dalil", "Evidence"),
    DUA("Doa", "Doa", "Duas"),
    FAQ("Tanya Jawab", "Soalan", "FAQs"),
    CHECKLIST("Checklist", "Semakan", "Checklist");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> labelMs
        AppLanguage.INDONESIAN -> labelId
        else -> labelEn
    }
}

private val WomenInk get() = SaatColors.ink(Color(0xFF173728))
private val WomenMuted get() = SaatColors.muted(Color(0xFF4B5F53))
private val WomenCard get() = SaatColors.panel(Color(0xFFFFFAF2))
private val WomenSoftGreen get() = SaatColors.panel(Color(0xFFE5E9D5))
private val WomenBorder get() = SaatColors.panel(Color(0xFFE4D8C7))
private val WomenAccent get() = Color(0xFF0E6140)

@DrawableRes
internal fun iconResForKey(key: String): Int = when (key.lowercase()) {
    "prayer", "mosque" -> R.drawable.period_ui_mosque
    "fast", "calendar" -> R.drawable.period_ui_calendar
    "dhikr", "lantern" -> R.drawable.period_ui_lantern
    "quran" -> R.drawable.period_ui_quran
    "charity" -> R.drawable.period_ui_charity
    "water", "info", "heart" -> R.drawable.period_ui_book
    else -> R.drawable.period_ui_guide
}

private data class StatusBadgeStyle(
    val bg: Color,
    val fg: Color,
    val icon: ImageVector,
    val textId: String,
    val textMs: String,
    val textEn: String
)

private fun statusStyle(status: WorshipRuleStatus): StatusBadgeStyle = when (status) {
    WorshipRuleStatus.ALLOWED -> StatusBadgeStyle(
        bg = Color(0xFFE1F3E8),
        fg = Color(0xFF0D5E3C),
        icon = Icons.Outlined.CheckCircle,
        textId = "Dianjurkan",
        textMs = "Digalakkan",
        textEn = "Encouraged"
    )
    WorshipRuleStatus.CONCESSION -> StatusBadgeStyle(
        bg = Color(0xFFE6EEF9),
        fg = Color(0xFF1D4E89),
        icon = Icons.Outlined.Verified,
        textId = "Keringanan",
        textMs = "Kelonggaran",
        textEn = "Concession"
    )
    WorshipRuleStatus.MAKEUP -> StatusBadgeStyle(
        bg = Color(0xFFFFF0DA),
        fg = Color(0xFF8A5200),
        icon = Icons.Outlined.Schedule,
        textId = "Wajib Qada",
        textMs = "Wajib Qada",
        textEn = "Make Up"
    )
    WorshipRuleStatus.PAUSED -> StatusBadgeStyle(
        bg = Color(0xFFFCE6E4),
        fg = Color(0xFF8C2D2D),
        icon = Icons.Outlined.PauseCircle,
        textId = "Dijeda",
        textMs = "Dijeda",
        textEn = "Paused"
    )
    WorshipRuleStatus.DIFFERING -> StatusBadgeStyle(
        bg = Color(0xFFEEE8F7),
        fg = Color(0xFF54347A),
        icon = Icons.Outlined.Info,
        textId = "Khilaf Ulama",
        textMs = "Khilaf Ulama",
        textEn = "Differing Views"
    )
}

private fun localizedUi(lang: AppLanguage, id: String, ms: String, en: String): String = when (lang) {
    AppLanguage.MALAY -> ms
    AppLanguage.INDONESIAN -> id
    else -> en
}

@Composable
internal fun WomenGuideProgressPill(
    kind: JourneyKind,
    record: JourneyRecord?,
    today: LocalDate,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    if (record == null) return
    val text: String
    val sub: String
    val progress: Float?
    when (kind) {
        JourneyKind.PERIOD -> {
            val day = record.dayNumber(today).coerceAtLeast(1)
            text = localizedUi(lang, "Hari ke-$day haid", "Hari ke-$day haid", "Period day $day")
            sub = localizedUi(
                lang,
                "Jaga istirahat, minum air cukup, dan tetap tenang dalam zikir.",
                "Jaga rehat, minum air secukupnya dan kekal tenang berzikir.",
                "Rest gently, hydrate well, and stay grounded in remembrance."
            )
            progress = null
        }
        JourneyKind.PREGNANCY -> {
            val due = record.due
            if (due != null) {
                val daysElapsed = (280 - ChronoUnit.DAYS.between(today, due)).coerceIn(0, 280)
                val week = (daysElapsed / 7).toInt()
                val trimester = when {
                    week < 13 -> 1
                    week < 28 -> 2
                    else -> 3
                }
                text = localizedUi(
                    lang,
                    "Minggu ke-$week · Trimester $trimester",
                    "Minggu ke-$week · Trimester $trimester",
                    "Week $week · Trimester $trimester"
                )
                sub = localizedUi(
                    lang,
                    when (trimester) {
                        1 -> "Prioritaskan salat sesuai kemampuan dan istirahat cukup."
                        2 -> "Waktu nyaman untuk tilawah rutin dan belajar fikih nifas."
                        else -> "Perbanyak doa kemudahan persalinan dan tawakal."
                    },
                    when (trimester) {
                        1 -> "Utamakan solat mengikut kemampuan dan rehat secukupnya."
                        2 -> "Masa sesuai untuk tilawah rutin dan ilmu nifas."
                        else -> "Perbanyakkan doa kemudahan bersalin dan tawakal."
                    },
                    when (trimester) {
                        1 -> "Prioritize obligatory prayers comfortably and rest guilt-free."
                        2 -> "A steady season for gentle Quran reading and learning."
                        else -> "Focus on ease-of-birth duas, charity, and tawakkul."
                    }
                )
                progress = (daysElapsed / 280f).coerceIn(0f, 1f)
            } else {
                text = localizedUi(lang, "Kehamilan aktif", "Kehamilan aktif", "Active pregnancy")
                sub = localizedUi(
                    lang,
                    "Tambahkan HPL agar tips trimester tampil otomatis.",
                    "Tambah tarikh jangkaan bersalin untuk tip trimester.",
                    "Add a due date to unlock trimester-specific guidance."
                )
                progress = null
            }
        }
        JourneyKind.POSTPARTUM -> {
            val day = record.dayNumber(today).coerceAtLeast(1)
            text = localizedUi(
                lang,
                "Nifas hari ke-$day (umum 40 / maks 60)",
                "Nifas hari ke-$day (lazim 40 / maks 60)",
                "Postpartum day $day (typical 40 / max 60)"
            )
            sub = localizedUi(
                lang,
                "Jika darah sudah benar-benar berhenti, segera mandi wajib dan salat tanpa menunggu hari ke-40.",
                "Jika darah sudah benar-benar berhenti, terus mandi wajib dan solat tanpa menunggu hari ke-40.",
                "Once bleeding genuinely stops, perform ghusl and pray without waiting for day 40."
            )
            progress = (day / 60f).coerceIn(0f, 1f)
        }
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WomenSoftGreen)
            .saatGlassPanel()
            .border(1.dp, WomenBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text, color = WomenAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(sub, color = WomenInk, fontSize = 13.sp, lineHeight = 18.sp)
        if (progress != null) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = WomenAccent,
                trackColor = Color.White.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
internal fun AdzanPauseStatusBanner(
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember(context) { PersonalJourneyStore.from(context) }
    val state by store.state.collectAsStateWithLifecycle()
    val paused = state.pauseReminders
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (paused) Color(0xFFF6EFE7) else WomenSoftGreen)
            .border(1.dp, WomenBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (paused) Color(0xFFEAD9CA) else Color.White.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (paused) Icons.Outlined.NotificationsOff else Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = if (paused) Color(0xFF7D4B2A) else WomenAccent,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (paused) localizedUi(
                    lang,
                    "Semua adzan dijeda sementara",
                    "Semua azan dijeda sementara",
                    "All adhan reminders paused"
                ) else localizedUi(
                    lang,
                    "Pengingat adzan tetap aktif",
                    "Peringatan azan masih aktif",
                    "Adhan reminders stay active"
                ),
                color = WomenInk,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp
            )
            Text(
                text = if (paused) localizedUi(
                    lang,
                    "Aktif otomatis saat kamu tandai suci / selesai.",
                    "Aktif semula apabila ditanda suci / tamat.",
                    "Resumes automatically once you mark ended."
                ) else localizedUi(
                    lang,
                    "Aktifkan sakelar untuk jeda adzan sampai bersih.",
                    "Aktifkan suis untuk jeda azan hingga suci.",
                    "Toggle on to pause adhan until ended."
                ),
                color = WomenMuted,
                fontSize = 11.5.sp,
                lineHeight = 15.sp
            )
        }
        androidx.compose.material3.Switch(
            checked = paused,
            onCheckedChange = { store.setPreferences(state.pauseTracker, it) },
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedTrackColor = WomenAccent
            )
        )
    }
}

@Composable
internal fun WomenGuideTabBar(
    selected: WomenGuideTab,
    onSelect: (WomenGuideTab) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(WomenGuideTab.entries, key = { it.name }) { tab ->
            val isSelected = tab == selected
            val interaction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .pressScale(interaction)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isSelected) WomenAccent else WomenCard)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) WomenAccent else WomenBorder,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable(interactionSource = interaction, indication = null) { onSelect(tab) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.label(lang),
                    color = if (isSelected) Color.White else WomenInk,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
internal fun WomenGuideContentBody(
    guide: WomenGuideContent,
    selectedTab: WomenGuideTab,
    lang: AppLanguage,
    onOpenTool: (String) -> Unit,
    onOpenVerse: (Int, Int) -> Unit = { _, _ -> },
    extraActionsSlot: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (selectedTab) {
            WomenGuideTab.OVERVIEW -> {
                // Warm encouragement banner
                EncouragementCard(guide.encouragement(lang))

                Text(
                    text = localizedUi(lang, "Status Ibadah Sekilas", "Status Ibadah Sepintas", "Worship at a Glance"),
                    color = WomenInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                guide.overview.forEach { item ->
                    OverviewStatusCard(item, lang)
                }

                if (guide.quickActions.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = localizedUi(lang, "Aksi Cepat", "Tindakan Pantas", "Quick Actions"),
                        color = WomenInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    guide.quickActions.forEach { action ->
                        QuickActionRow(action, lang) { onOpenTool(action.route) }
                    }
                }

                if (extraActionsSlot != null) {
                    Spacer(Modifier.height(4.dp))
                    extraActionsSlot()
                }
            }
            WomenGuideTab.FIQH -> {
                Text(
                    text = localizedUi(lang, "Panduan Fikih & Praktis", "Panduan Fikah & Praktikal", "Practical Fiqh Guide"),
                    color = WomenInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                guide.topics.forEachIndexed { index, topic ->
                    ExpandableTopicCard(
                        topic = topic,
                        lang = lang,
                        initiallyExpanded = index == 0,
                        onOpenVerse = onOpenVerse
                    )
                }
            }
            WomenGuideTab.DALIL -> {
                Text(
                    text = localizedUi(lang, "Dalil Al-Qur'an & Hadis Sahih", "Dalil al-Quran & Hadis Sahih", "Quran & Authentic Hadith"),
                    color = WomenInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                guide.dalilList.forEach { dalil ->
                    DalilCard(dalil, lang, onOpenVerse = onOpenVerse)
                }
            }
            WomenGuideTab.DUA -> {
                Text(
                    text = localizedUi(lang, "Doa & Zikir Pilihan", "Doa & Zikir Pilihan", "Curated Duas & Dhikr"),
                    color = WomenInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                guide.duas.forEach { dua ->
                    DuaCard(dua, lang, onOpenVerse = onOpenVerse)
                }
            }
            WomenGuideTab.FAQ -> {
                Text(
                    text = localizedUi(lang, "Pertanyaan yang Sering Ditanyakan", "Soalan Lazim", "Frequently Asked Questions"),
                    color = WomenInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                guide.faqs.forEachIndexed { index, faq ->
                    FaqCard(faq, lang, initiallyExpanded = index == 0)
                }
            }
            WomenGuideTab.CHECKLIST -> {
                ChecklistSection(guide.checklist, lang)
            }
        }

        Spacer(Modifier.height(4.dp))
        DisclaimerCard(guide.disclaimer(lang))
    }
}

@Composable
private fun EncouragementCard(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WomenSoftGreen)
            .border(1.dp, WomenBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = WomenAccent,
            modifier = Modifier.padding(top = 2.dp).size(18.dp)
        )
        Text(
            text = text,
            color = WomenInk,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            fontStyle = FontStyle.Italic
        )
    }
}

@Composable
private fun OverviewStatusCard(item: WorshipRuleSummaryItem, lang: AppLanguage) {
    val style = statusStyle(item.status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WomenCard)
            .saatGlassPanel()
            .border(1.dp, WomenBorder, RoundedCornerShape(16.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(iconResForKey(item.icon)),
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = item.label(lang),
                color = WomenInk,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = item.summary(lang),
                color = WomenMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
        // Status pill uses both icon + text label (never color alone).
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(style.bg)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = localizedUi(lang, style.textId, style.textMs, style.textEn),
                color = style.fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickActionRow(
    item: WorshipQuickActionItem,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .clip(RoundedCornerShape(16.dp))
            .background(WomenCard)
            .saatGlassPanel()
            .border(1.dp, WomenBorder, RoundedCornerShape(16.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(iconResForKey(item.icon)),
            contentDescription = null,
            modifier = Modifier.size(42.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.title(lang), color = WomenInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(item.subtitle(lang), color = WomenMuted, fontSize = 13.sp, lineHeight = 17.sp)
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = WomenAccent,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun OpenInQuranButton(
    chapter: Int,
    ayah: Int,
    lang: AppLanguage,
    onOpenVerse: (Int, Int) -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .pressScale(interaction)
            .clip(RoundedCornerShape(18.dp))
            .background(WomenAccent.copy(alpha = 0.11f))
            .border(1.dp, WomenAccent.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            .clickable(interactionSource = interaction, indication = null) {
                onOpenVerse(chapter, ayah)
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
            contentDescription = null,
            tint = WomenAccent,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = localizedUi(
                lang,
                "Baca di Al-Qur'an ($chapter:$ayah)",
                "Buka dalam al-Quran ($chapter:$ayah)",
                "Read in Quran ($chapter:$ayah)"
            ),
            color = WomenAccent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ExpandableTopicCard(
    topic: WorshipTopicItem,
    lang: AppLanguage,
    initiallyExpanded: Boolean,
    onOpenVerse: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    var expanded by remember(topic.id) { mutableStateOf(initiallyExpanded) }
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction, pressedScale = 0.99f)
            .clip(RoundedCornerShape(18.dp))
            .background(WomenCard)
            .saatGlassPanel()
            .border(1.dp, WomenBorder, RoundedCornerShape(18.dp))
            .animateContentSize()
            .clickable(interactionSource = interaction, indication = null) { expanded = !expanded }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(iconResForKey(topic.icon)),
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = topic.title(lang),
                    color = WomenInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )
                Text(
                    text = topic.summary(lang),
                    color = WomenMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = localizedUi(
                    lang,
                    if (expanded) "Tutup bagian" else "Buka bagian",
                    if (expanded) "Tutup bahagian" else "Buka bahagian",
                    if (expanded) "Collapse section" else "Expand section"
                ),
                tint = WomenAccent
            )
        }
        if (expanded) {
            HorizontalDivider(color = WomenBorder)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                topic.bullets(lang).forEach { bullet ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(WomenAccent)
                        )
                        Text(
                            text = bullet,
                            color = WomenInk,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                val topicDalil = topic.dalil
                if (topicDalil != null && topicDalil.arabic.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(WomenSoftGreen.copy(alpha = 0.6f))
                            .border(1.dp, WomenBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = localizedUi(lang, "Dalil: ", "Dalil: ", "Evidence: ") + topicDalil.reference(lang),
                                color = WomenAccent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    val payload = buildString {
                                        appendLine(topicDalil.arabic)
                                        if (topicDalil.transliteration.isNotBlank()) appendLine(topicDalil.transliteration)
                                        appendLine(topicDalil.translation(lang))
                                        append("— ${topicDalil.reference(lang)}")
                                    }
                                    copyText(context, topic.title(lang), payload, lang)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Outlined.ContentCopy, null, tint = WomenAccent, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = topicDalil.arabic,
                            style = TextStyle(
                                fontFamily = TajweedFontFamily,
                                fontSize = 19.sp,
                                lineHeight = 33.sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.End
                            ),
                            color = WomenInk,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (topicDalil.transliteration.isNotBlank()) {
                            Text(
                                text = topicDalil.transliteration,
                                color = WomenMuted,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        Text(
                            text = topicDalil.translation(lang),
                            color = WomenInk,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                        if (topicDalil.hasQuranLink) {
                            OpenInQuranButton(
                                chapter = topicDalil.quranChapter!!,
                                ayah = topicDalil.quranAyah!!,
                                lang = lang,
                                onOpenVerse = onOpenVerse
                            )
                        }
                    }
                }
                val note = topic.note(lang)
                if (note.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WomenSoftGreen)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = WomenAccent,
                            modifier = Modifier.padding(top = 2.dp).size(15.dp)
                        )
                        Text(
                            text = note,
                            color = WomenInk,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DalilCard(
    dalil: WorshipDalilItem,
    lang: AppLanguage,
    onOpenVerse: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WomenCard)
            .saatGlassPanel()
            .border(1.dp, WomenBorder, RoundedCornerShape(18.dp))
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = dalil.title(lang),
                    color = WomenInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = dalil.reference(lang),
                    color = WomenAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
            IconButton(
                onClick = {
                    val payload = buildString {
                        appendLine(dalil.arabic)
                        if (dalil.transliteration.isNotBlank()) appendLine(dalil.transliteration)
                        appendLine(dalil.translation(lang))
                        append("— ${dalil.reference(lang)}")
                    }
                    copyText(context, dalil.title(lang), payload, lang)
                },
                modifier = Modifier.semantics {
                    contentDescription = localizedUi(lang, "Salin dalil", "Salin dalil", "Copy evidence")
                }
            ) {
                Icon(Icons.Outlined.ContentCopy, null, tint = WomenAccent, modifier = Modifier.size(19.dp))
            }
        }
        Text(
            text = dalil.arabic,
            style = TextStyle(
                fontFamily = TajweedFontFamily,
                fontSize = 22.sp,
                lineHeight = 38.sp,
                textDirection = TextDirection.Rtl,
                textAlign = TextAlign.End
            ),
            color = WomenInk,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(WomenSoftGreen.copy(alpha = 0.55f))
                .padding(12.dp)
        )
        if (dalil.transliteration.isNotBlank()) {
            Text(
                text = dalil.transliteration,
                color = WomenMuted,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                fontStyle = FontStyle.Italic
            )
        }
        Text(
            text = dalil.translation(lang),
            color = WomenInk,
            fontSize = 13.5.sp,
            lineHeight = 20.sp
        )
        val explanation = dalil.explanation(lang)
        if (explanation.isNotBlank()) {
            HorizontalDivider(color = WomenBorder)
            Text(
                text = explanation,
                color = WomenMuted,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
        }
        if (dalil.hasQuranLink) {
            OpenInQuranButton(
                chapter = dalil.quranChapter!!,
                ayah = dalil.quranAyah!!,
                lang = lang,
                onOpenVerse = onOpenVerse
            )
        }
    }
}

@Composable
private fun DuaCard(
    dua: WorshipDuaItem,
    lang: AppLanguage,
    onOpenVerse: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WomenCard)
            .saatGlassPanel()
            .border(1.dp, WomenBorder, RoundedCornerShape(18.dp))
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(dua.title(lang), color = WomenInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                if (dua.reference.isNotBlank()) {
                    Text(dua.reference, color = WomenAccent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
            IconButton(
                onClick = {
                    val payload = buildString {
                        appendLine(dua.arabic)
                        if (dua.transliteration.isNotBlank()) appendLine(dua.transliteration)
                        appendLine(dua.translation(lang))
                        if (dua.reference.isNotBlank()) append("— ${dua.reference}")
                    }
                    copyText(context, dua.title(lang), payload, lang)
                },
                modifier = Modifier.semantics {
                    contentDescription = localizedUi(lang, "Salin doa", "Salin doa", "Copy dua")
                }
            ) {
                Icon(Icons.Outlined.ContentCopy, null, tint = WomenAccent, modifier = Modifier.size(19.dp))
            }
        }
        Text(
            text = dua.arabic,
            style = TextStyle(
                fontFamily = TajweedFontFamily,
                fontSize = 23.sp,
                lineHeight = 40.sp,
                textDirection = TextDirection.Rtl,
                textAlign = TextAlign.End
            ),
            color = WomenInk,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(WomenSoftGreen.copy(alpha = 0.55f))
                .padding(12.dp)
        )
        if (dua.transliteration.isNotBlank()) {
            Text(
                text = dua.transliteration,
                color = WomenMuted,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                fontStyle = FontStyle.Italic
            )
        }
        Text(
            text = dua.translation(lang),
            color = WomenInk,
            fontSize = 13.5.sp,
            lineHeight = 20.sp
        )
        val note = dua.note(lang)
        if (note.isNotBlank()) {
            Text(
                text = note,
                color = WomenAccent,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium
            )
        }
        if (dua.hasQuranLink) {
            OpenInQuranButton(
                chapter = dua.quranChapter!!,
                ayah = dua.quranAyah!!,
                lang = lang,
                onOpenVerse = onOpenVerse
            )
        }
    }
}

@Composable
private fun FaqCard(
    faq: WorshipFaqItem,
    lang: AppLanguage,
    initiallyExpanded: Boolean
) {
    var expanded by remember(faq.id) { mutableStateOf(initiallyExpanded) }
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction, pressedScale = 0.99f)
            .clip(RoundedCornerShape(16.dp))
            .background(WomenCard)
            .saatGlassPanel()
            .border(1.dp, WomenBorder, RoundedCornerShape(16.dp))
            .animateContentSize()
            .clickable(interactionSource = interaction, indication = null) { expanded = !expanded }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = faq.question(lang),
                color = WomenInk,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = WomenAccent
            )
        }
        if (expanded) {
            HorizontalDivider(color = WomenBorder)
            Text(
                text = faq.answer(lang),
                color = WomenMuted,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun ChecklistSection(
    items: List<WorshipChecklistItem>,
    lang: AppLanguage
) {
    val context = LocalContext.current
    val store = remember(context) { WomenGuideChecklistStore.from(context) }
    val checkedIds by store.checkedIds.collectAsStateWithLifecycle()
    val doneCount = items.count { it.id in checkedIds }
    val progress = if (items.isNotEmpty()) doneCount.toFloat() / items.size else 0f

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = localizedUi(lang, "Checklist Praktis", "Senarai Semakan", "Practical Checklist"),
                color = WomenInk,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = localizedUi(
                    lang,
                    "$doneCount dari ${items.size} selesai",
                    "$doneCount daripada ${items.size} selesai",
                    "$doneCount of ${items.size} completed"
                ),
                color = WomenMuted,
                fontSize = 12.5.sp
            )
        }
        if (doneCount > 0) {
            TextButton(onClick = { store.resetForPrefix(items.map { it.id }) }) {
                Icon(Icons.Outlined.Refresh, null, tint = WomenAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(localizedUi(lang, "Reset", "Reset", "Reset"), color = WomenAccent, fontSize = 12.5.sp)
            }
        }
    }

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(6.dp)),
        color = WomenAccent,
        trackColor = WomenBorder
    )

    items.forEach { item ->
        val checked = item.id in checkedIds
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (checked) WomenSoftGreen else WomenCard)
                .border(1.dp, WomenBorder, RoundedCornerShape(14.dp))
                .clickable { store.toggle(item.id) }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (checked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = localizedUi(
                    lang,
                    if (checked) "Selesai" else "Belum selesai",
                    if (checked) "Selesai" else "Belum selesai",
                    if (checked) "Completed" else "Not completed"
                ),
                tint = if (checked) WomenAccent else WomenMuted,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = item.title(lang),
                color = if (checked) WomenMuted else WomenInk,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DisclaimerCard(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WomenSoftGreen.copy(alpha = 0.65f))
            .border(1.dp, WomenBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = WomenMuted,
            modifier = Modifier.padding(top = 2.dp).size(16.dp)
        )
        Text(
            text = text,
            color = WomenMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp
        )
    }
}

private fun copyText(context: Context, label: String, text: String, lang: AppLanguage) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    val msg = localizedUi(lang, "Disalin ke clipboard", "Disalin ke papan keratan", "Copied to clipboard")
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}

/**
 * Standalone reader screen so users can browse any of the 3 guides (Haid, Hamil, Nifas)
 * even without an active logged condition.
 */
@Composable
internal fun WomenGuideBrowserScreen(
    kind: JourneyKind,
    activeRecord: JourneyRecord?,
    onBack: () -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenVerse: (Int, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lang by app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
        .from(context).currentFlow.collectAsStateWithLifecycle()
    val guide = remember(context, kind) {
        app.kamy.saatApp.core.config.LocalWomenWorshipGuideCatalog.getGuide(context, kind)
    }
    var selectedTab by remember(kind) { mutableStateOf(WomenGuideTab.OVERVIEW) }
    val matchingRecord = activeRecord?.takeIf { it.kind == kind }
    val heroArt = when (kind) {
        JourneyKind.PERIOD -> R.drawable.journey_haid
        JourneyKind.PREGNANCY -> R.drawable.journey_pregnancy
        JourneyKind.POSTPARTUM -> R.drawable.journey_postpartum
    }
    val heroBg = when (kind) {
        JourneyKind.PERIOD -> androidx.compose.ui.graphics.Brush.horizontalGradient(
            listOf(SaatColors.panel(Color(0xFFFAEFE5)), SaatColors.panel(Color(0xFFF3CFC7)))
        )
        JourneyKind.PREGNANCY -> androidx.compose.ui.graphics.Brush.horizontalGradient(
            listOf(SaatColors.panel(Color(0xFFF3EED9)), SaatColors.panel(Color(0xFFDDE7C5)))
        )
        JourneyKind.POSTPARTUM -> androidx.compose.ui.graphics.Brush.horizontalGradient(
            listOf(SaatColors.panel(Color(0xFFF4E6ED)), SaatColors.panel(Color(0xFFE6D3E2)))
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SaatColors.panel(Color(0xFFFAF2E6)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SaatColors.panel(Color(0xFFFAF2E6)))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = WomenInk)
            }
            Text(
                text = guide?.title(lang) ?: journeyText(kind.guideTitleKey()),
                color = WomenInk,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
        HorizontalDivider(color = WomenBorder.copy(alpha = 0.7f))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(152.dp).background(heroBg)) {
                Image(
                    painter = painterResource(heroArt),
                    contentDescription = null,
                    contentScale = if (kind == JourneyKind.PERIOD) androidx.compose.ui.layout.ContentScale.Fit
                        else androidx.compose.ui.layout.ContentScale.FillHeight,
                    modifier = if (kind == JourneyKind.PERIOD) {
                        Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(128.dp)
                    } else {
                        Modifier.align(Alignment.BottomEnd).padding(end = 12.dp).height(144.dp)
                    }
                )
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.60f).padding(start = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (guide != null) {
                        Text(
                            text = guide.heroBadge(lang),
                            color = WomenAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = guide.subtitle(lang),
                            color = WomenInk,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
            if (matchingRecord != null) {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    WomenGuideProgressPill(
                        kind = kind,
                        record = matchingRecord,
                        today = LocalDate.now(),
                        lang = lang
                    )
                }
            }
            if (guide != null) {
                WomenGuideTabBar(selected = selectedTab, onSelect = { selectedTab = it }, lang = lang)
                WomenGuideContentBody(
                    guide = guide,
                    selectedTab = selectedTab,
                    lang = lang,
                    onOpenTool = onOpenTool,
                    onOpenVerse = onOpenVerse
                )
            }
            GuideLandscape()
        }
    }
}
