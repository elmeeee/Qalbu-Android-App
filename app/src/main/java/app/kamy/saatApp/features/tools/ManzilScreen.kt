package app.kamy.saatApp.features.tools

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.R
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.model.RandomAyahPayload
import app.kamy.saatApp.domain.model.displayTransliteration
import app.kamy.saatApp.ui.common.TajweedHtmlView
import app.kamy.saatApp.ui.feedback.rememberConfirmHaptic

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import app.kamy.saatApp.features.tools.components.SpiritualToolTopBar
import app.kamy.saatApp.ui.common.TajweedTextAlign
import app.kamy.saatApp.ui.common.toReaderPlainText

@Composable
fun ManzilScreen(
    onBack: () -> Unit,
    viewModel: ManzilViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    val listState = rememberLazyListState()
    val section = state.sections.getOrNull(selected)
    val haptic = rememberConfirmHaptic()
    BackHandler(enabled = section != null) { selected = -1 }
    Column(Modifier.fillMaxSize().background(SaatColors.HomeBg)) {
        SpiritualToolTopBar(
            title = stringResource(R.string.manzil_title),
            subtitle = if (section == null) stringResource(R.string.manzil_subtitle)
                else stringResource(section.def.titleRes),
            onBack = { if (section != null) selected = -1 else onBack() }
        )
        if (section == null) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "hero") { ManzilIntro(state.sections.size) }
                item(key = "list_title") {
                    Text(stringResource(R.string.manzil_reading_list), Modifier.padding(top = 8.dp, bottom = 2.dp),
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        color = SaatColors.ink(Color(0xFF173728)))
                }
                itemsIndexed(state.sections, key = { _, entry -> entry.def.key }) { index, entry ->
                    ManzilListRow(index + 1, entry, onClick = { haptic(); selected = index })
                }
                item(key = "about") { ManzilInfoCard() }
            }
        } else {
            key(section.def.key) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp,
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "section_intro") {
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .background(SaatColors.panel(Color(0xFFE3EBD8))).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(section.def.titleRes), style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold, color = SaatColors.ink(Color(0xFF173728)))
                            Text(stringResource(section.def.descriptionRes), style = MaterialTheme.typography.bodyMedium,
                                color = SaatColors.muted(Color(0xFF45584D)))
                        }
                    }
                    when {
                        section.loading || state.loading -> item {
                            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = SaatColors.DeepEmerald, modifier = Modifier.size(28.dp))
                            }
                        }
                        section.verses.isEmpty() -> item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.manzil_verses_unavailable), color = SaatColors.Slate700)
                                Button(onClick = viewModel::retry) { Text(stringResource(R.string.manzil_retry)) }
                            }
                        }
                        else -> itemsIndexed(section.verses, key = { index, _ -> index }) { _, verse ->
                            ManzilReadingVerse(verse, state.translationId)
                        }
                    }
                    if (selected < state.sections.lastIndex) item(key = "next") {
                        Button(onClick = { haptic(); selected += 1 }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.manzil_next_section))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManzilIntro(count: Int) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFF164C38), Color(0xFF286B50))))) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(stringResource(R.string.manzil_title), color = Color.White,
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.manzil_subtitle), color = Color(0xFFE2EEDC),
                    style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.manzil_section_count, count), color = Color(0xFFF1D699),
                    style = MaterialTheme.typography.labelMedium)
            }
            Image(painterResource(R.drawable.saat_manzil_lentera), null, Modifier.size(76.dp), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
private fun ManzilListRow(number: Int, section: ManzilSectionUi, onClick: () -> Unit) {
    val def = section.def
    val range = if (def.startAyah == def.endAyah) "" else "–${def.endAyah}"
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
        .background(SaatColors.panel(Color(0xFFFFF8EF)))
        .border(1.dp, SaatColors.panel(Color(0xFFE4D7C2)), RoundedCornerShape(18.dp))
        .clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(SaatColors.panel(Color(0xFFE4EBD8))),
            contentAlignment = Alignment.Center) {
            Text(number.toString().padStart(2, '0'), color = SaatColors.ink(Color(0xFF174C36)),
                style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(def.titleRes), color = SaatColors.ink(Color(0xFF173728)),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.manzil_verse_range, def.surah, def.startAyah, range),
                color = SaatColors.muted(Color(0xFF45584D)), style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SaatColors.Accent)
    }
}

@Composable
private fun ManzilReadingVerse(verse: RandomAyahPayload, translationId: Int) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(SaatColors.panel(Color(0xFFFFF8EF)))
        .border(1.dp, SaatColors.panel(Color(0xFFE4D7C2)), RoundedCornerShape(20.dp))
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(verse.verseKey ?: verse.resolvedVerseNumber.toString(), color = SaatColors.Accent, style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold)
        TajweedHtmlView(textUthmani = verse.textUthmani, ayahNumber = verse.resolvedVerseNumber,
            fontSizeSp = 28, textColor = SaatColors.ReaderInk, compact = true,
            textAlign = TajweedTextAlign.Right, modifier = Modifier.fillMaxWidth())
        verse.displayTransliteration(translationId)?.takeIf { it.isNotBlank() }?.let {
            Text(it.toReaderPlainText(), style = MaterialTheme.typography.bodyMedium,
                color = SaatColors.muted(Color(0xFF45584D)))
        }
        verse.translations?.firstOrNull()?.text?.toReaderPlainText()?.takeIf { it.isNotBlank() }?.let {
            HorizontalDivider(color = SaatColors.SoftGrey)
            Text(it, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                color = SaatColors.ink(Color(0xFF173728)))
        }
    }
}

/**
 * Expandable "About Manzil Al-Quran" info card — shows the 7-day division table,
 * the Fami bi Syauqin mnemonic, purpose, and how to practice Manzil.
 */
@Composable
private fun ManzilInfoCard() {
    var expanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "info_chevron"
    )

    val manzilRows = listOf(
        Triple(stringResource(R.string.manzil_row_1_letter), stringResource(R.string.manzil_row_1_juz), stringResource(R.string.manzil_row_1_surah)),
        Triple(stringResource(R.string.manzil_row_2_letter), stringResource(R.string.manzil_row_2_juz), stringResource(R.string.manzil_row_2_surah)),
        Triple(stringResource(R.string.manzil_row_3_letter), stringResource(R.string.manzil_row_3_juz), stringResource(R.string.manzil_row_3_surah)),
        Triple(stringResource(R.string.manzil_row_4_letter), stringResource(R.string.manzil_row_4_juz), stringResource(R.string.manzil_row_4_surah)),
        Triple(stringResource(R.string.manzil_row_5_letter), stringResource(R.string.manzil_row_5_juz), stringResource(R.string.manzil_row_5_surah)),
        Triple(stringResource(R.string.manzil_row_6_letter), stringResource(R.string.manzil_row_6_juz), stringResource(R.string.manzil_row_6_surah)),
        Triple(stringResource(R.string.manzil_row_7_letter), stringResource(R.string.manzil_row_7_juz), stringResource(R.string.manzil_row_7_surah)),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (expanded) 6.dp else 2.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = SaatColors.IndigoAccent.copy(alpha = 0.10f),
                spotColor = SaatColors.IndigoAccent.copy(alpha = 0.14f),
                clip = false
            )
            .clip(RoundedCornerShape(18.dp))
            .background(SaatColors.PureWhite)
            .border(
                width = if (expanded) 1.5.dp else 1.dp,
                color = if (expanded) SaatColors.IndigoAccent.copy(alpha = 0.30f)
                else SaatColors.SoftGrey.copy(alpha = 0.7f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { expanded = !expanded }
    ) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (expanded)
                            Brush.linearGradient(listOf(SaatColors.IndigoAccent, SaatColors.Teal))
                        else
                            Brush.linearGradient(listOf(SaatColors.IndigoAccent.copy(0.14f), SaatColors.Teal.copy(0.08f)))
                    )
                    .border(
                        width = 1.dp,
                        color = SaatColors.IndigoAccent.copy(alpha = if (expanded) 0.6f else 0.22f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = null,
                    tint = if (expanded) SaatColors.PureWhite else SaatColors.IndigoAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.manzil_info_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = SaatColors.Slate800
                )
                Text(
                    text = stringResource(R.string.manzil_info_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (expanded) SaatColors.IndigoAccent.copy(0.85f) else SaatColors.Slate500,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = if (expanded) SaatColors.IndigoAccent else SaatColors.Teal,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }

        if (expanded) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
            ) {
                HorizontalDivider(
                    color = SaatColors.IndigoAccent.copy(alpha = 0.10f),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // ── Definition ──────────────────────────────────────────
                Text(
                    text = stringResource(R.string.manzil_info_definition),
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = SaatColors.Slate700
                )

                Spacer(Modifier.height(16.dp))

                // ── Fami bi Syauqin badge ────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    SaatColors.IndigoAccent.copy(alpha = 0.09f),
                                    SaatColors.Teal.copy(alpha = 0.07f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            SaatColors.IndigoAccent.copy(alpha = 0.18f),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Column {
                        Text(
                            text = "فَمِي بِشَوْقٍ",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            textAlign = TextAlign.End,
                            color = SaatColors.Slate900,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.manzil_fami_label),
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = SaatColors.IndigoAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.manzil_fami_desc),
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = SaatColors.Slate500
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── 7-Manzil Table ───────────────────────────────────────
                Text(
                    text = stringResource(R.string.manzil_table_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = SaatColors.DeepEmerald,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Table header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(SaatColors.DeepEmerald)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.manzil_col_manzil),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.weight(1.5f)
                    )
                    Text(
                        text = stringResource(R.string.manzil_col_juz),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.weight(1.2f)
                    )
                    Text(
                        text = stringResource(R.string.manzil_col_surah),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.weight(2.3f)
                    )
                }

                // Table rows
                manzilRows.forEachIndexed { idx, (manzil, juz, surah) ->
                    val isEven = idx % 2 == 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (idx == manzilRows.lastIndex)
                                    Modifier.clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                                else Modifier
                            )
                            .background(
                                if (isEven) SaatColors.MintWash.copy(alpha = 0.55f)
                                else SaatColors.PureWhite
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = manzil,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = SaatColors.DeepEmerald,
                            modifier = Modifier.weight(1.5f)
                        )
                        Text(
                            text = juz,
                            style = MaterialTheme.typography.bodySmall,
                            color = SaatColors.Slate700,
                            modifier = Modifier.weight(1.2f)
                        )
                        Text(
                            text = surah,
                            style = MaterialTheme.typography.bodySmall,
                            color = SaatColors.Slate700,
                            modifier = Modifier.weight(2.3f)
                        )
                    }
                    if (idx < manzilRows.lastIndex) {
                        HorizontalDivider(
                            color = SaatColors.SoftGrey.copy(alpha = 0.5f),
                            thickness = 0.5.dp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── How to Practice ─────────────────────────────────────
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = SaatColors.GoldDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.manzil_how_title),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.DeepEmerald
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.manzil_how_body),
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = SaatColors.Slate700
                )

                Spacer(Modifier.height(12.dp))

                // ── Benefits chip row ────────────────────────────────────
                Text(
                    text = stringResource(R.string.manzil_benefits_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = SaatColors.DeepEmerald,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                val benefits = stringResource(R.string.manzil_benefits_list).split("|")
                benefits.forEach { benefit ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(SaatColors.GoldDeep)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = benefit.trim(),
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = SaatColors.Slate700
                        )
                    }
                }
            }
        }
    }
}
