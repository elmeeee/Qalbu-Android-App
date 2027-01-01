package app.kamy.saatApp.features.tools

import app.kamy.saatApp.features.personaljourney.*
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.saatGlassPanel
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.design.components.saatEditorialPattern
import app.kamy.saatApp.ui.feedback.rememberTapHaptic
import app.kamy.saatApp.ui.layout.floatingNavBottomPadding
import app.kamy.saatApp.ui.layout.tabContentStatusBarInset

private data class SpiritualToolItem(
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val route: String
)

private data class ToolGroup(
    val id: String,
    @StringRes val title: Int,
    @StringRes val description: Int,
    @DrawableRes val icon: Int,
    val routes: List<String>
)

private val toolGroups = listOf(
    ToolGroup("prayer", R.string.saat_group_prayer, R.string.saat_group_prayer_desc,
        R.drawable.worship_ui_salat, listOf("qibla", "sunnah-prayer", "jamak-qashar", "jenazah", "worship-support")),
    ToolGroup("dhikr", R.string.saat_group_dhikr, R.string.saat_group_dhikr_desc,
        R.drawable.worship_ui_zikir, listOf("doa-zikir", "dhikr", "asmaul-husna", "manzil")),
    ToolGroup("quran", R.string.saat_group_quran, R.string.saat_group_quran_desc,
        R.drawable.worship_ui_quran, listOf("radio")),
    ToolGroup("guide", R.string.saat_group_guide, R.string.saat_group_guide_desc,
        R.drawable.worship_ui_guide, listOf("hajj-umrah", "encyclopedia")),
    ToolGroup("finance", R.string.saat_group_finance, R.string.saat_group_finance_desc,
        R.drawable.worship_ui_zakat, listOf("zakat", "fidyah", "faraidh"))
)

@Composable
fun SpiritualToolsScreen(onOpenTool: (String) -> Unit) {
    val haptic = rememberTapHaptic()
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedGroup by rememberSaveable { mutableStateOf<String?>(null) }
    val allTools = remember {
        listOf(
            // Prayer & Time
            SpiritualToolItem(
                R.drawable.worship_ui_compass,
                R.string.tool_qibla_title,
                R.string.tool_qibla_desc,
                "qibla"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_sunnah,
                R.string.tool_sunnah_practices_title,
                R.string.tool_sunnah_practices_desc,
                "sunnah-prayer"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_jamak,
                R.string.tool_jamak_guide_title,
                R.string.tool_jamak_guide_desc,
                "jamak-qashar"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_radio,
                R.string.tool_radio_title,
                R.string.tool_radio_desc,
                "radio"
            ),

            // Dhikr & Du'a
            SpiritualToolItem(
                R.drawable.worship_ui_doa,
                R.string.tool_dua_dhikr_title,
                R.string.tool_dua_dhikr_desc,
                "doa-zikir"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_zikir,
                R.string.tool_tasbih_title,
                R.string.tool_tasbih_desc,
                "dhikr"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_asmaul,
                R.string.tool_asmaul_husna_title,
                R.string.tool_asmaul_husna_desc,
                "asmaul-husna"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_manzil,
                R.string.tool_manzil_title,
                R.string.tool_manzil_desc,
                "manzil"
            ),

            // Fiqh & Guides
            SpiritualToolItem(
                R.drawable.worship_ui_worship,
                R.string.worship_support_title,
                R.string.worship_support_desc,
                "worship-support"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_zakat,
                R.string.tool_zakah_title,
                R.string.tool_zakah_desc,
                "zakat"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_fidyah,
                R.string.tool_fidyah_tracker_title,
                R.string.tool_fidyah_tracker_desc,
                "fidyah"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_faraidh,
                R.string.tool_faraidh_title,
                R.string.tool_faraidh_desc,
                "faraidh"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_hajj,
                R.string.tool_hajj_umrah_title,
                R.string.tool_hajj_umrah_desc,
                "hajj-umrah"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_jenazah,
                R.string.tool_janazah_guide_title,
                R.string.tool_janazah_guide_desc,
                "jenazah"
            ),
            SpiritualToolItem(
                R.drawable.worship_ui_encyclopedia,
                R.string.tool_encyclopedia_title,
                R.string.tool_encyclopedia_desc,
                "encyclopedia"
            )
        )
    }

    val byRoute = remember(allTools) { allTools.associateBy { it.route } }
    val matches = remember(allTools, query, context) {
        fun normalize(value: String) = value.trim()
            .replace("qadha", "qada", ignoreCase = true)
            .replace("fidiyah", "fidyah", ignoreCase = true)
        val term = normalize(query)
        allTools.filter {
            term.isEmpty() || normalize(context.getString(it.titleRes)).contains(term, ignoreCase = true) ||
                normalize(context.getString(it.descRes)).contains(term, ignoreCase = true) ||
                (it.route == "radio" && listOf("audio quran", "al-quran", "murottal")
                    .any { alias -> alias.contains(term, ignoreCase = true) }) ||
                (it.route == "fidyah" && listOf("qada", "puasa", "fasting", "qadha")
                    .any { alias -> normalize(alias).contains(term, ignoreCase = true) })
        }.map { it.route }.toSet()
    }
    androidx.activity.compose.BackHandler(enabled = selectedGroup != null) { selectedGroup = null }
    val selected = toolGroups.firstOrNull { it.id == selectedGroup }
    val display = mapOf(
        "prayer" to Triple("prayerGuide", "prayerGuideDesc", R.drawable.worship_ui_salat),
        "dhikr" to Triple("duaDhikr", "periodDuaSubtitle", R.drawable.worship_ui_zikir),
        "quran" to Triple("audioQuran", "audioQuranDesc", R.drawable.worship_ui_quran),
        "guide" to Triple("islamGuide", "islamGuideDesc", R.drawable.worship_ui_guide),
        "finance" to Triple("islamCalculator", "islamCalculatorDesc", R.drawable.worship_ui_zakat)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SaatColors.panel(Color(0xFFF7EFE4))),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp,
            bottom = floatingNavBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "heading") {
            Column(Modifier.fillMaxWidth().tabContentStatusBarInset().padding(top = 16.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (selected != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { selectedGroup = null }) {
                            Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                        Text(journeyText(display.getValue(selected.id).first), color = SaatColors.ink(Color(0xFF173728)),
                            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(Modifier.fillMaxWidth()) {
                        Image(painterResource(R.drawable.journey_leaves), null,
                            Modifier.align(Alignment.TopEnd).size(62.dp))
                        Column(Modifier.fillMaxWidth(.79f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(stringResource(R.string.worship_header_title), color = SaatColors.ink(Color(0xFF173728)),
                                style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            Text(journeyText("worshipIntro"), color = SaatColors.muted(Color(0xFF45584D)),
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    OutlinedTextField(
                        value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true, shape = RoundedCornerShape(18.dp),
                        placeholder = { Text(stringResource(R.string.tool_search_hint)) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = SaatColors.Accent) },
                        trailingIcon = {
                            if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, stringResource(R.string.saat_clear_search))
                            }
                        },
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { focus.clearFocus() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SaatColors.panel(Color(0xFFE3EBDD)), unfocusedContainerColor = SaatColors.panel(Color(0xFFE3EBDD)),
                            focusedBorderColor = SaatColors.Accent, unfocusedBorderColor = SaatColors.panel(Color(0xFFC5D5BE)))
                    )
                }
            }
        }
        if (selected == null && query.isBlank()) {
            item(key = "quick_access") {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(SaatColors.panel(Color(0xFFE7EDD5)), SaatColors.panel(Color(0xFFDCE8C8))))).saatGlassPanel()
                    .padding(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.fillMaxWidth().height(36.dp)) {
                            Text(journeyText("quickAccess"), Modifier.align(Alignment.CenterStart),
                                color = SaatColors.ink(Color(0xFF173728)), style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold)
                            Image(painterResource(R.drawable.journey_leaves), null,
                                Modifier.align(Alignment.CenterEnd).size(42.dp))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(Triple("qibla", R.drawable.worship_ui_compass, null),
                                Triple("fidyah", R.drawable.worship_ui_fidyah, "qadaFidyah")).forEach { (route, icon, label) ->
                                Surface(onClick = { haptic(); onOpenTool(route) }, modifier = Modifier.weight(1f),
                                    color = SaatColors.panel(Color(0xFFFFF8EE)), shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                                    Row(Modifier.heightIn(min = 54.dp).padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Image(painterResource(icon), null, Modifier.size(32.dp))
                                        Text(if (label != null) journeyText(label) else stringResource(R.string.tool_qibla_title),
                                            color = SaatColors.ink(Color(0xFF173728)), fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("dhikr", R.drawable.ic_tasbih_3d, R.string.tool_tasbih_title),
                                Triple("manzil", R.drawable.ic_manzil_3d, R.string.tool_manzil_title)
                            ).forEach { (route, icon, title) ->
                                Surface(onClick = { haptic(); onOpenTool(route) }, modifier = Modifier.weight(1f),
                                    color = SaatColors.panel(Color(0xFFFFF8EE)), shape = RoundedCornerShape(16.dp),
                                    shadowElevation = 1.dp) {
                                    Row(Modifier.heightIn(min = 54.dp).padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Image(painterResource(icon), null, Modifier.size(32.dp), contentScale = ContentScale.Fit)
                                        Text(stringResource(title), color = SaatColors.ink(Color(0xFF173728)),
                                            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item(key = "explore_title") {
                Text(journeyText("exploreWorship"), Modifier.padding(top = 8.dp), color = SaatColors.ink(Color(0xFF173728)),
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(toolGroups, key = { it.id }) { group ->
                val (title, desc, icon) = display.getValue(group.id)
                WorshipFeatureRow(journeyText(title), journeyText(desc), icon) {
                    haptic()
                    if (group.routes.size == 1) onOpenTool(if (group.id == "quran") "quran-audio" else group.routes.first())
                    else selectedGroup = group.id
                }
            }
        } else {
            val tools = if (selected != null) selected.routes.mapNotNull(byRoute::get)
                else allTools.filter { it.route in matches }
            if (tools.isEmpty()) item {
                Text(stringResource(R.string.tool_search_empty), Modifier.padding(16.dp), color = SaatColors.Slate700)
            }
            items(tools, key = { it.route }) { tool ->
                WorshipFeatureRow(stringResource(tool.titleRes), stringResource(tool.descRes), tool.iconRes) {
                    haptic(); focus.clearFocus(); onOpenTool(if (tool.route == "radio") "quran-audio" else tool.route)
                }
            }
        }
    }
}

@Composable
private fun WorshipFeatureRow(title: String, description: String, @DrawableRes icon: Int, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(18.dp))
        .clip(RoundedCornerShape(18.dp)).background(SaatColors.panel(Color(0xFFFFF8EF))).saatGlassPanel()
        .border(BorderStroke(1.dp, SaatColors.panel(Color(0xFFE4D7C2))), RoundedCornerShape(18.dp))
        .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(50.dp).clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(SaatColors.panel(Color(0xFFE8EED8)), SaatColors.panel(Color(0xFFDEE8C9))))),
            contentAlignment = Alignment.Center) {
            Image(painterResource(icon), null, Modifier.size(39.dp), contentScale = ContentScale.Fit)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = SaatColors.ink(Color(0xFF173728)), style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            Text(description, color = SaatColors.muted(Color(0xFF45584D)), style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SaatColors.Accent)
    }
}
