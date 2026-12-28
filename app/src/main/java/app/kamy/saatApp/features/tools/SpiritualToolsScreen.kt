package app.kamy.saatApp.features.tools

import app.kamy.saatApp.features.personaljourney.*
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
    val journey = rememberJourneyState()
    var journeyPage by remember { mutableStateOf<String?>(null) }
    val haptic = rememberTapHaptic()
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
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
        val term = query.trim()
        allTools.filter {
            term.isEmpty() || context.getString(it.titleRes).contains(term, ignoreCase = true) ||
                context.getString(it.descRes).contains(term, ignoreCase = true)
        }.map { it.route }.toSet()
    }
    val visibleGroups = toolGroups.filter { group -> group.routes.any { it in matches } }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SaatColors.HomeBg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp,
            bottom = floatingNavBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "heading") {
            Column(Modifier.fillMaxWidth().tabContentStatusBarInset().padding(top = 18.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.fillMaxWidth()) {
                    Image(painterResource(R.drawable.journey_leaves), null,
                        Modifier.align(Alignment.TopEnd).size(62.dp))
                    Column(Modifier.fillMaxWidth(.78f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(stringResource(R.string.worship_header_title), color = SaatColors.Slate900,
                            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(journeyText("ibadahIntro"), color = SaatColors.Slate700,
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(18.dp),
                    placeholder = { Text(stringResource(R.string.tool_search_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, stringResource(R.string.saat_clear_search))
                        }
                    },
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { focus.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SaatColors.SageTint,
                        unfocusedContainerColor = SaatColors.SageTint,
                        focusedBorderColor = SaatColors.DeepEmerald, unfocusedBorderColor = SaatColors.SoftGrey)
                )
            }
        }
        if (query.isBlank()) {
            journey.active()?.let { record ->
                item(key = "personal_journey") {
                    JourneyBanner(record, { journeyPage = "guide" }, compactGuide = true)
                }

            }
            item(key = "quick_access") {
                val personal = journey.active() != null
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(if (personal)
                        listOf(Color(0xFFE7EDD5), Color(0xFFDCE8C8))
                    else listOf(Color(0xFF126346), Color(0xFF235F47))))
                    .padding(18.dp)) {

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.fillMaxWidth().height(if (personal) 34.dp else 68.dp)) {
                            Image(painterResource(if (personal) R.drawable.journey_leaves else R.drawable.journey_mascot), null,
                                Modifier.align(Alignment.CenterEnd).size(if (personal) 42.dp else 78.dp))
                            Text(journeyText("quickAccess"), Modifier.align(Alignment.CenterStart), color = if (personal) SaatColors.Slate900 else Color.White,
                                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val shortcuts = if (journey.active() == null) listOf(
                                Triple("qibla", R.drawable.worship_ui_compass, "qibla"),
                                Triple("doa-zikir", R.drawable.worship_ui_doa, "doa-zikir")
                            ) else listOf(
                                Triple("doa-zikir", R.drawable.worship_ui_doa, "doa-zikir"),
                                Triple("fidyah", R.drawable.worship_ui_fidyah, "fidyah")
                            )
                            shortcuts.forEach { (route, icon, _) ->
                                byRoute[route]?.let { tool ->
                                    Surface(onClick = { haptic(); onOpenTool(route) }, modifier = Modifier.weight(1f),
                                        color = Color(0xFFFFF7EB).copy(alpha = .94f), shape = RoundedCornerShape(16.dp)) {
                                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Image(painterResource(icon), null, Modifier.size(25.dp))
                                            Text(stringResource(tool.titleRes), color = Color(0xFF142333),
                                                style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (visibleGroups.isEmpty()) {
            item { Text(stringResource(R.string.tool_search_empty), Modifier.padding(vertical = 24.dp), color = SaatColors.Slate700) }
        }
        items(visibleGroups, key = { it.id }) { group ->
            val isOpen = query.isNotBlank() || expanded == group.id
            val groupItems = group.routes.mapNotNull(byRoute::get).filter { it.route in matches }
            val icon = group.icon
            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFFFF9F1),
                border = BorderStroke(1.dp, Color(0xFFEADCC7))) {
                Column {
                    Row(Modifier.fillMaxWidth().clickable {
                        if (query.isBlank()) {
                            if (groupItems.size == 1) onOpenTool(groupItems.first().route)
                            else expanded = if (isOpen) null else group.id
                        } else focus.clearFocus()
                    }.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(painterResource(icon), null, Modifier.size(38.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(group.title), color = SaatColors.Slate900,
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(stringResource(group.description), color = SaatColors.Slate700,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(if (isOpen && groupItems.size > 1) Icons.Default.ExpandLess
                            else Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SaatColors.DeepEmerald)
                    }
                    AnimatedVisibility(query.isNotBlank() || (isOpen && groupItems.size > 1)) {
                        Column(Modifier.padding(horizontal = 14.dp)) {
                            groupItems.forEach { tool ->
                                HorizontalDivider(color = SaatColors.SoftGrey)
                                Row(Modifier.fillMaxWidth().clickable { haptic(); focus.clearFocus(); onOpenTool(tool.route) }
                                    .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Image(painterResource(tool.iconRes), null, Modifier.size(32.dp), contentScale = ContentScale.Fit)
                                    Column(Modifier.weight(1f)) {
                                        Text(stringResource(tool.titleRes), color = SaatColors.Slate900)
                                        Text(stringResource(tool.descRes), color = SaatColors.Slate700, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (query.isBlank()) {
            item(key = "editorial") { WorshipEditorial(journey.active()?.kind, onOpenTool) }
            journey.active()?.let { record ->
                item(key = "personal_worship") {
                    JourneyWorshipSection(record.kind,
                        onTopic = { key -> journeyPage = "topic:$key" },
                        onDua = { onOpenTool("doa-zikir") })
                }
            }
            if (journey.gender == JourneyGender.FEMALE) {
                item(key = "condition_settings") {
                    TextButton(onClick = { journeyPage = "manage" }) { Text(journeyText("setupCondition")) }
                }
            }
        }
    }
    journeyPage?.let { page ->
        PersonalJourneyHost(initial = page, onOpenTool = onOpenTool, onDismiss = { journeyPage = null })
    }
}
