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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import app.kamy.saatApp.infrastructure.preferences.QuickAccessPrefsStore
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
        R.drawable.saat_salat_lentera, listOf("qibla", "sunnah-prayer", "jamak-qashar", "jenazah", "worship-support")),
    ToolGroup("dhikr", R.string.saat_group_dhikr, R.string.saat_group_dhikr_desc,
        R.drawable.saat_tasbih_lentera, listOf("doa-zikir", "dhikr", "asmaul-husna", "manzil")),
    ToolGroup("quran", R.string.saat_group_quran, R.string.saat_group_quran_desc,
        R.drawable.saat_quran_lentera, listOf("radio")),
    ToolGroup("guide", R.string.saat_group_guide, R.string.saat_group_guide_desc,
        R.drawable.saat_guide_lentera, listOf("hajj-umrah", "encyclopedia")),
    ToolGroup("finance", R.string.saat_group_finance, R.string.saat_group_finance_desc,
        R.drawable.saat_zakat_lentera, listOf("zakat", "fidyah", "faraidh"))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpiritualToolsScreen(
    onOpenTool: (String) -> Unit,
    onDetailOpenChanged: (Boolean) -> Unit = {}
) {
    val haptic = rememberTapHaptic()
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedGroup by rememberSaveable { mutableStateOf<String?>(null) }
    var quickAccessRoutes by remember { mutableStateOf(QuickAccessPrefsStore.load(context)) }
    var showCustomizeQuickAccess by remember { mutableStateOf(false) }
    val allTools = remember {
        listOf(
            // Prayer & Time
            SpiritualToolItem(
                R.drawable.saat_qibla_lentera,
                R.string.tool_qibla_title,
                R.string.tool_qibla_desc,
                "qibla"
            ),
            SpiritualToolItem(
                R.drawable.saat_sunnah_lentera,
                R.string.tool_sunnah_practices_title,
                R.string.tool_sunnah_practices_desc,
                "sunnah-prayer"
            ),
            SpiritualToolItem(
                R.drawable.saat_jamak_lentera,
                R.string.tool_jamak_guide_title,
                R.string.tool_jamak_guide_desc,
                "jamak-qashar"
            ),
            SpiritualToolItem(
                R.drawable.saat_radio_lentera,
                R.string.tool_radio_title,
                R.string.tool_radio_desc,
                "radio"
            ),

            // Dhikr & Du'a
            SpiritualToolItem(
                R.drawable.saat_doa_lentera,
                R.string.tool_dua_dhikr_title,
                R.string.tool_dua_dhikr_desc,
                "doa-zikir"
            ),
            SpiritualToolItem(
                R.drawable.saat_tasbih_lentera,
                R.string.tool_tasbih_title,
                R.string.tool_tasbih_desc,
                "dhikr"
            ),
            SpiritualToolItem(
                R.drawable.saat_asmaul_lentera,
                R.string.tool_asmaul_husna_title,
                R.string.tool_asmaul_husna_desc,
                "asmaul-husna"
            ),
            SpiritualToolItem(
                R.drawable.saat_manzil_lentera,
                R.string.tool_manzil_title,
                R.string.tool_manzil_desc,
                "manzil"
            ),

            // Fiqh & Guides
            SpiritualToolItem(
                R.drawable.saat_worship_lentera,
                R.string.worship_support_title,
                R.string.worship_support_desc,
                "worship-support"
            ),
            SpiritualToolItem(
                R.drawable.saat_zakat_lentera,
                R.string.tool_zakah_title,
                R.string.tool_zakah_desc,
                "zakat"
            ),
            SpiritualToolItem(
                R.drawable.saat_fidyah_lentera,
                R.string.tool_fidyah_tracker_title,
                R.string.tool_fidyah_tracker_desc,
                "fidyah"
            ),
            SpiritualToolItem(
                R.drawable.saat_faraidh_lentera,
                R.string.tool_faraidh_title,
                R.string.tool_faraidh_desc,
                "faraidh"
            ),
            SpiritualToolItem(
                R.drawable.saat_hajj_lentera,
                R.string.tool_hajj_umrah_title,
                R.string.tool_hajj_umrah_desc,
                "hajj-umrah"
            ),
            SpiritualToolItem(
                R.drawable.saat_jenazah_lentera,
                R.string.tool_janazah_guide_title,
                R.string.tool_janazah_guide_desc,
                "jenazah"
            ),
            SpiritualToolItem(
                R.drawable.saat_encyclopedia_lentera,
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
    LaunchedEffect(selectedGroup) {
        onDetailOpenChanged(selectedGroup != null)
    }
    DisposableEffect(Unit) {
        onDispose { onDetailOpenChanged(false) }
    }
    val selected = toolGroups.firstOrNull { it.id == selectedGroup }
    val display = mapOf(
        "prayer" to Triple("prayerGuide", "prayerGuideDesc", R.drawable.saat_salat_lentera),
        "dhikr" to Triple("duaDhikr", "periodDuaSubtitle", R.drawable.saat_tasbih_lentera),
        "quran" to Triple("audioQuran", "audioQuranDesc", R.drawable.saat_quran_lentera),
        "guide" to Triple("islamGuide", "islamGuideDesc", R.drawable.saat_guide_lentera),
        "finance" to Triple("islamCalculator", "islamCalculatorDesc", R.drawable.saat_zakat_lentera)
    )
    val screenBg = SaatColors.panel(Color(0xFFF7EFE4))
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(screenBg),
        contentPadding = PaddingValues(
            bottom = if (selected != null) 28.dp else floatingNavBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "heading") {
            if (selected != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tabContentStatusBarInset()
                        .padding(start = 12.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedGroup = null }) {
                        Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                    Text(
                        journeyText(display.getValue(selected.id).first),
                        color = SaatColors.ink(Color(0xFF173728)),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Full-bleed illustrated Worship header background matching Quran tab
                    Image(
                        painter = painterResource(R.drawable.bg_worship_header),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(212.dp)
                    )
                    // Soft vertical gradient blending smoothly into screen background
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(212.dp)
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to screenBg.copy(alpha = 0.35f),
                                        0.38f to Color.Transparent,
                                        0.72f to screenBg.copy(alpha = 0.65f),
                                        1.0f to screenBg
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tabContentStatusBarInset()
                            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(0.76f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                stringResource(R.string.worship_header_title),
                                color = SaatColors.ink(Color(0xFF173728)),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                journeyText("worshipIntro"),
                                color = SaatColors.muted(Color(0xFF36493E)),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            placeholder = { Text(stringResource(R.string.tool_search_hint)) },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = SaatColors.Accent) },
                            trailingIcon = {
                                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Clear, stringResource(R.string.saat_clear_search))
                                }
                            },
                            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { focus.clearFocus() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SaatColors.panel(Color(0xFFEFF4EA)).copy(alpha = 0.94f),
                                unfocusedContainerColor = SaatColors.panel(Color(0xFFEFF4EA)).copy(alpha = 0.92f),
                                focusedBorderColor = SaatColors.Accent,
                                unfocusedBorderColor = SaatColors.panel(Color(0xFFC5D5BE))
                            )
                        )
                    }
                }
            }
        }
        if (selected == null && query.isBlank()) {
            item(key = "quick_access") {
                val quickItems = remember(quickAccessRoutes, byRoute) {
                    quickAccessRoutes.mapNotNull(byRoute::get)
                        .ifEmpty { QuickAccessPrefsStore.DEFAULT_ROUTES.mapNotNull(byRoute::get) }
                }
                Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(SaatColors.panel(Color(0xFFE7EDD5)), SaatColors.panel(Color(0xFFDCE8C8))))).saatGlassPanel()
                    .padding(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                journeyText("quickAccess"),
                                color = SaatColors.ink(Color(0xFF173728)),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = { haptic(); showCustomizeQuickAccess = true },
                                shape = RoundedCornerShape(16.dp),
                                color = SaatColors.panel(Color(0xFFFFF8EE)),
                                border = BorderStroke(1.dp, SaatColors.panel(Color(0xFFC5D5BE)))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = null,
                                        tint = SaatColors.Accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.INDONESIAN -> "Atur"
                                            AppLanguage.MALAY -> "Ubah"
                                            else -> "Customize"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SaatColors.ink(Color(0xFF173728))
                                    )
                                }
                            }
                        }
                        quickItems.chunked(2).forEach { rowItems ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowItems.forEach { tool ->
                                    val label = if (tool.route == "fidyah") journeyText("qadaFidyah")
                                        else stringResource(tool.titleRes)
                                    val iconRes = when (tool.route) {
                                        "qibla" -> R.drawable.saat_qibla_lentera
                                        "fidyah" -> R.drawable.saat_fidyah_lentera
                                        else -> tool.iconRes
                                    }
                                    Surface(
                                        onClick = {
                                            haptic()
                                            onOpenTool(if (tool.route == "radio") "quran-audio" else tool.route)
                                        },
                                        modifier = Modifier.weight(1f),
                                        color = SaatColors.panel(Color(0xFFFFF8EE)),
                                        shape = RoundedCornerShape(16.dp),
                                        shadowElevation = 1.dp
                                    ) {
                                        Row(
                                            Modifier.heightIn(min = 56.dp).padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Image(painterResource(iconRes), null, Modifier.size(30.dp))
                                            Text(
                                                label,
                                                color = SaatColors.ink(Color(0xFF173728)),
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            item(key = "explore_title") {
                Text(journeyText("exploreWorship"), Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp), color = SaatColors.ink(Color(0xFF173728)),
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(toolGroups, key = { it.id }) { group ->
                val (title, desc, icon) = display.getValue(group.id)
                Box(Modifier.padding(horizontal = 20.dp)) {
                    WorshipFeatureRow(journeyText(title), journeyText(desc), icon) {
                        haptic()
                        if (group.routes.size == 1) onOpenTool(if (group.id == "quran") "quran-audio" else group.routes.first())
                        else selectedGroup = group.id
                    }
                }
            }
        } else {
            val tools = if (selected != null) selected.routes.mapNotNull(byRoute::get)
                else allTools.filter { it.route in matches }
            if (tools.isEmpty()) item {
                Text(stringResource(R.string.tool_search_empty), Modifier.padding(horizontal = 24.dp, vertical = 16.dp), color = SaatColors.Slate700)
            }
            items(tools, key = { it.route }) { tool ->
                Box(Modifier.padding(horizontal = 20.dp)) {
                    WorshipFeatureRow(stringResource(tool.titleRes), stringResource(tool.descRes), tool.iconRes) {
                        haptic(); focus.clearFocus(); onOpenTool(if (tool.route == "radio") "quran-audio" else tool.route)
                    }
                }
            }
        }
    }

    if (showCustomizeQuickAccess) {
        var draft by remember(quickAccessRoutes) { mutableStateOf(quickAccessRoutes) }
        val sheetTitle = when (lang) {
            AppLanguage.INDONESIAN -> "Atur Akses Cepat"
            AppLanguage.MALAY -> "Ubah Akses Pantas"
            else -> "Customize Quick Access"
        }
        val sheetSubtitle = when (lang) {
            AppLanguage.INDONESIAN -> "Pilih 1–${QuickAccessPrefsStore.MAX_ITEMS} pintasan favoritmu"
            AppLanguage.MALAY -> "Pilih 1–${QuickAccessPrefsStore.MAX_ITEMS} pintasan kegemaran"
            else -> "Choose 1–${QuickAccessPrefsStore.MAX_ITEMS} favorite shortcuts"
        }
        ModalBottomSheet(
            onDismissRequest = { showCustomizeQuickAccess = false },
            containerColor = SaatColors.panel(Color(0xFFFFF8EE))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            sheetTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = SaatColors.ink(Color(0xFF173728))
                        )
                        Text(
                            sheetSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = SaatColors.muted(Color(0xFF45584D))
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SaatColors.panel(Color(0xFFE3EBDD))
                    ) {
                        Text(
                            "${draft.size}/${QuickAccessPrefsStore.MAX_ITEMS}",
                            fontWeight = FontWeight.Bold,
                            color = SaatColors.ink(Color(0xFF173728)),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allTools, key = { "qa_${it.route}" }) { tool ->
                        val isSelected = tool.route in draft
                        val canSelect = isSelected || draft.size < QuickAccessPrefsStore.MAX_ITEMS
                        val label = if (tool.route == "fidyah") journeyText("qadaFidyah")
                            else stringResource(tool.titleRes)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    if (isSelected) SaatColors.panel(Color(0xFFE3EEDC))
                                    else SaatColors.panel(Color.White)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) SaatColors.Accent else SaatColors.panel(Color(0xFFE4D7C2)),
                                    RoundedCornerShape(15.dp)
                                )
                                .clickable(enabled = canSelect) {
                                    haptic()
                                    draft = if (isSelected) {
                                        if (draft.size > 1) draft - tool.route else draft
                                    } else {
                                        draft + tool.route
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(painterResource(tool.iconRes), null, Modifier.size(32.dp))
                            Text(
                                label,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.SemiBold,
                                color = SaatColors.ink(
                                    if (canSelect) Color(0xFF173728) else Color(0xFF94A3B8)
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) SaatColors.Accent else Color.Transparent)
                                    .border(
                                        1.5.dp,
                                        if (isSelected) SaatColors.Accent else Color(0xFFC5D5BE),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { draft = QuickAccessPrefsStore.DEFAULT_ROUTES },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Reset")
                    }
                    Button(
                        onClick = {
                            QuickAccessPrefsStore.save(context, draft)
                            quickAccessRoutes = QuickAccessPrefsStore.load(context)
                            showCustomizeQuickAccess = false
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaatColors.Accent)
                    ) {
                        Text(
                            when (lang) {
                                AppLanguage.INDONESIAN -> "Simpan"
                                AppLanguage.MALAY -> "Simpan"
                                else -> "Save"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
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
