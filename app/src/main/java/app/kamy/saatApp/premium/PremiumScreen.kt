package app.kamy.saatApp.premium

import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import app.kamy.saatApp.BuildConfig
import app.kamy.saatApp.R
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.design.components.pressScale
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.design.theme.TajweedFontFamily
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import com.google.firebase.auth.FirebaseAuth
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.models.StoreTransaction
import com.revenuecat.purchases.ui.revenuecatui.Paywall
import com.revenuecat.purchases.ui.revenuecatui.PaywallListener
import com.revenuecat.purchases.ui.revenuecatui.PaywallOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.ceil

internal enum class PremiumPage { HOME, AUDIO, KHATAM, HIFZ, STUDY, DEVICES }
internal enum class PremiumNotice { PURCHASED, RESTORED, ACCESS_PENDING }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
    onBack: () -> Unit,
    onAccount: () -> Unit,
    onOpenVerse: (Int, Int) -> Unit,
    onOpenJuz: (Int) -> Unit
) {
    val vm: PremiumViewModel = hiltViewModel()
    val content by vm.state.collectAsStateWithLifecycle()
    val access by PremiumAccess.state.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableStateOf(PremiumPage.HOME) }
    var notice by rememberSaveable(access.userId) { mutableStateOf<PremiumNotice?>(null) }
    val signedIn = access.userId != null || FirebaseAuth.getInstance().currentUser != null
    val exit = { if (page == PremiumPage.HOME) onBack() else { page = PremiumPage.HOME } }
    BackHandler(enabled = page != PremiumPage.HOME, onBack = exit)
    LaunchedEffect(access.userId, access.ready) {
        if (access.ready) {
            PremiumAccess.refresh()
            vm.reload()
        }
    }
    LaunchedEffect(access.active, notice) {
        if (access.active && notice == PremiumNotice.ACCESS_PENDING) notice = PremiumNotice.RESTORED
    }
    if (page == PremiumPage.HOME && signedIn && access.ready && !access.active &&
        notice == null && access.packages.isNotEmpty()
    ) {
        val dismiss by rememberUpdatedState(onBack)
        val uid = access.userId
        val options = remember(uid) {
            PaywallOptions.Builder(dismissRequest = {
                PremiumAccess.refresh()
                if (notice == null) dismiss()
            }).setShouldDisplayDismissButton(true)
                .setListener(object : PaywallListener {
                    override fun onPurchaseCompleted(customerInfo: CustomerInfo, storeTransaction: StoreTransaction) {
                        val active = PremiumAccess.onPaywallCustomerInfo(uid, customerInfo) ?: return
                        notice = if (active) PremiumNotice.PURCHASED else PremiumNotice.ACCESS_PENDING
                    }

                    override fun onRestoreCompleted(customerInfo: CustomerInfo) {
                        val active = PremiumAccess.onPaywallCustomerInfo(uid, customerInfo) ?: return
                        notice = if (active) PremiumNotice.RESTORED else PremiumNotice.ACCESS_PENDING
                    }
                }).build()
        }
        Paywall(options = options)
        return
    }
    notice?.let { result ->
        val pending = result == PremiumNotice.ACCESS_PENDING
        val closeNotice: () -> Unit = {
            notice = null
            if (pending) onBack()
        }
        AlertDialog(
            onDismissRequest = closeNotice,
            title = {
                Text(
                    stringResource(
                        when (result) {
                            PremiumNotice.PURCHASED -> R.string.premium_purchase_success
                            PremiumNotice.RESTORED -> R.string.premium_access_active
                            PremiumNotice.ACCESS_PENDING -> R.string.premium_access_pending
                        }
                    )
                )
            },
            text = {
                Text(
                    stringResource(
                        if (pending) R.string.premium_access_pending_message
                        else R.string.premium_purchase_success_message
                    )
                )
            },
            confirmButton = {
                if (pending) TextButton(onClick = { PremiumAccess.refresh() }, enabled = !access.busy) {
                    Text(stringResource(R.string.premium_check_access))
                } else TextButton(onClick = closeNotice) { Text(stringResource(R.string.premium_continue)) }
            },
            dismissButton = {
                if (pending) TextButton(onClick = closeNotice) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
    val title = when (page) {
        PremiumPage.HOME -> R.string.premium_title
        PremiumPage.AUDIO -> R.string.premium_audio
        PremiumPage.KHATAM -> R.string.premium_khatam
        PremiumPage.HIFZ -> R.string.premium_hifz
        PremiumPage.STUDY -> R.string.premium_study
        PremiumPage.DEVICES -> R.string.premium_devices
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(title),
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.ink(PremiumPalette.Deep)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = exit) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.back),
                            tint = SaatColors.ink(PremiumPalette.Deep)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SaatColors.ScreenBackground
                )
            )
        },
        containerColor = SaatColors.ScreenBackground
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (page != PremiumPage.HOME && page != PremiumPage.DEVICES && page != PremiumPage.AUDIO && !access.active) {
                Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                    PremiumCard {
                        PremiumEmptyState(
                            icon = Icons.Outlined.Info,
                            title = stringResource(R.string.premium_required),
                            subtitle = stringResource(R.string.membership_hero_subtitle)
                        )
                        PremiumPrimaryButton(
                            text = stringResource(R.string.premium_title),
                            onClick = { page = PremiumPage.HOME }
                        )
                    }
                }
            } else when (page) {
                PremiumPage.HOME -> PremiumHome(
                    access = access,
                    signedIn = signedIn,
                    onAccount = onAccount,
                    onPage = { page = it }
                )
                PremiumPage.AUDIO -> AudioPage(vm, content, access.active)
                PremiumPage.KHATAM -> KhatamPage(vm, content, onOpenJuz)
                PremiumPage.HIFZ -> HifzPage(vm, content, onOpenVerse)
                PremiumPage.STUDY -> StudyPage(vm, content, onOpenVerse)
                PremiumPage.DEVICES -> DevicesPage(vm, content, signedIn, onAccount, access.active)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 1. AUDIO OFFLINE
// ---------------------------------------------------------------------------
@Composable
private fun AudioPage(vm: PremiumViewModel, content: PremiumContent, active: Boolean) {
    val context = LocalContext.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    var chapter by rememberSaveable { mutableIntStateOf(1) }
    var reciter by rememberSaveable { mutableIntStateOf(1) }
    var choosing by remember { mutableStateOf(false) }
    var reciterMenu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    var complete by remember { mutableStateOf(false) }
    var hasFiles by remember { mutableStateOf(false) }
    var showingDownloads by remember { mutableStateOf(false) }
    var downloads by remember { mutableStateOf<List<DownloadedSurah>>(emptyList()) }

    val range = remember(content.chapters, chapter) { vm.chapterRange(chapter) }
    val selectedChapter = content.chapters.find { it.id == chapter }
    val name = selectedChapter?.displayComplexName ?: chapter.toString()
    val versesCount = selectedChapter?.versesCount
    val reciterName = LocalQuranConfig.recitations.find { it.id == reciter }?.displayName.orEmpty()

    val workFlow = remember(reciter, chapter) {
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(QuranDownloads.workName(reciter, chapter))
    }
    val work by workFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val running = work.any { it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED }
    val progress = work.firstOrNull { it.state == WorkInfo.State.RUNNING }?.progress

    LaunchedEffect(range, reciter, running, revision) {
        val status = withContext(Dispatchers.IO) {
            val numbers = QuranDownloads.savedNumbers(context, reciter)
            val count = range?.let { r -> (r.first until r.first + r.second).count(numbers::containsKey) } ?: 0
            (range != null && count == range.second) to (count > 0)
        }
        complete = status.first
        hasFiles = status.second
    }
    LaunchedEffect(showingDownloads, revision) {
        if (showingDownloads) downloads = vm.downloadedSurahs()
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PremiumFeatureHero(
                icon = Icons.Rounded.DownloadForOffline,
                badge = pText(lang, "Audio Offline", "Audio Luar Talian", "Offline Audio"),
                title = name,
                subtitle = reciterName.ifBlank { pText(lang, "Pilih qari favoritmu", "Pilih qari pilihan", "Choose a reciter") },
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                            .clickable { showingDownloads = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.LibraryMusic, stringResource(R.string.premium_downloads), tint = PremiumPalette.Gold)
                    }
                }
            )
        }

        if (content.failed) {
            item {
                PremiumCard(backgroundColor = PremiumPalette.DangerSoft, borderColor = PremiumPalette.Danger.copy(alpha = 0.25f)) {
                    Text(stringResource(R.string.premium_load_failed), color = PremiumPalette.Danger, fontSize = 13.sp)
                }
            }
        }

        item {
            PremiumSectionHeader(
                title = pText(lang, "Pilih Surah & Qari", "Pilih Surah & Qari", "Select Surah & Reciter")
            )
        }

        item {
            PremiumCard(padding = 0.dp) {
                SelectorRow(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    label = pText(lang, "Surah", "Surah", "Surah"),
                    value = "$chapter. $name",
                    supporting = versesCount?.let {
                        pText(lang, "$it ayat", "$it ayat", "$it verses")
                    },
                    onClick = { choosing = true }
                )
                HorizontalDivider(color = SaatColors.panel(PremiumPalette.Border), modifier = Modifier.padding(horizontal = 16.dp))
                Box {
                    SelectorRow(
                        icon = Icons.Rounded.GraphicEq,
                        label = pText(lang, "Qari", "Qari", "Reciter"),
                        value = reciterName,
                        supporting = pText(lang, "Audio ayat demi ayat", "Audio ayat demi ayat", "Verse-by-verse recitation"),
                        onClick = { reciterMenu = true }
                    )
                    DropdownMenu(expanded = reciterMenu, onDismissRequest = { reciterMenu = false }) {
                        LocalQuranConfig.recitations.forEach { r ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        r.displayName,
                                        fontWeight = if (r.identifiableId == reciter) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                trailingIcon = {
                                    if (r.identifiableId == reciter) {
                                        Icon(Icons.Default.Check, null, tint = PremiumPalette.Forest)
                                    }
                                },
                                onClick = {
                                    reciter = r.identifiableId
                                    reciterMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            PremiumCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    complete -> PremiumPalette.Forest
                                    running -> PremiumPalette.GoldDeep
                                    else -> SaatColors.muted(Color(0xFF94A3B8))
                                }
                            )
                    )
                    Text(
                        text = when {
                            complete -> pText(lang, "Tersimpan Offline", "Tersimpan Luar Talian", "Saved Offline")
                            running -> stringResource(R.string.premium_downloading)
                            hasFiles -> pText(lang, "Unduhan Belum Lengkap", "Muat Turun Belum Lengkap", "Partial Download")
                            else -> pText(lang, "Belum Diunduh", "Belum Dimuat Turun", "Not Downloaded")
                        },
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.ink(PremiumPalette.Deep),
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                when {
                    !BuildConfig.LICENSED_QURAN_DOWNLOADS -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PremiumPalette.GoldSoft)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Info, null, tint = PremiumPalette.GoldDeep, modifier = Modifier.size(18.dp))
                            Text(
                                stringResource(R.string.premium_license_pending),
                                color = Color(0xFF6B4C0E),
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        }
                        if (complete || hasFiles) {
                            PremiumSecondaryButton(
                                text = stringResource(R.string.premium_remove),
                                onClick = { confirmDelete = true },
                                icon = Icons.Outlined.DeleteOutline,
                                contentColor = PremiumPalette.Danger,
                                borderColor = PremiumPalette.Danger.copy(alpha = 0.35f)
                            )
                        }
                    }
                    running -> {
                        val total = progress?.getInt("total", 0) ?: 0
                        val done = progress?.getInt("done", 0) ?: 0
                        if (total > 0) {
                            LinearProgressIndicator(
                                progress = { done.toFloat() / total },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(7.dp)),
                                color = PremiumPalette.Forest,
                                trackColor = PremiumPalette.Mint
                            )
                            Text(
                                "$done / $total " + pText(lang, "ayat", "ayat", "verses"),
                                fontSize = 12.sp,
                                color = SaatColors.muted(PremiumPalette.Slate)
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(7.dp)),
                                color = PremiumPalette.Forest,
                                trackColor = PremiumPalette.Mint
                            )
                        }
                        PremiumSecondaryButton(
                            text = stringResource(R.string.premium_cancel),
                            onClick = { WorkManager.getInstance(context).cancelUniqueWork(QuranDownloads.workName(reciter, chapter)) },
                            icon = Icons.Rounded.Close
                        )
                    }
                    complete -> {
                        if (active) {
                            PremiumPrimaryButton(
                                text = stringResource(R.string.premium_play),
                                onClick = { vm.playDownload(chapter, reciter) },
                                icon = Icons.Rounded.PlayArrow
                            )
                        }
                        PremiumSecondaryButton(
                            text = stringResource(R.string.premium_remove),
                            onClick = { confirmDelete = true },
                            icon = Icons.Outlined.DeleteOutline,
                            contentColor = PremiumPalette.Danger,
                            borderColor = PremiumPalette.Danger.copy(alpha = 0.35f)
                        )
                    }
                    active && range != null -> {
                        if (work.any { it.state == WorkInfo.State.FAILED }) {
                            Text(
                                stringResource(R.string.premium_download_failed),
                                color = PremiumPalette.Danger,
                                fontSize = 12.5.sp
                            )
                        }
                        PremiumPrimaryButton(
                            text = stringResource(R.string.premium_download),
                            onClick = { QuranDownloads.enqueue(context, reciter, chapter, range.first, range.second) },
                            icon = Icons.Rounded.DownloadForOffline
                        )
                        if (hasFiles) {
                            PremiumSecondaryButton(
                                text = stringResource(R.string.premium_remove),
                                onClick = { confirmDelete = true },
                                icon = Icons.Outlined.DeleteOutline,
                                contentColor = PremiumPalette.Danger,
                                borderColor = PremiumPalette.Danger.copy(alpha = 0.35f)
                            )
                        }
                    }
                    else -> {
                        Text(
                            stringResource(R.string.premium_required),
                            color = SaatColors.muted(PremiumPalette.Slate),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item {
            PremiumSecondaryButton(
                text = stringResource(R.string.premium_downloads),
                onClick = { showingDownloads = true },
                icon = Icons.Rounded.LibraryMusic
            )
        }
    }

    if (showingDownloads) {
        AlertDialog(
            onDismissRequest = { showingDownloads = false },
            title = { Text(stringResource(R.string.premium_downloads), fontWeight = FontWeight.Bold) },
            text = {
                if (downloads.isEmpty()) {
                    Text(
                        pText(lang, "Belum ada surah yang tersimpan offline.", "Tiada surah disimpan luar talian lagi.", "No surahs downloaded yet."),
                        color = SaatColors.muted(PremiumPalette.Slate)
                    )
                } else {
                    LazyColumn(Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(downloads) { entry ->
                            val chapterName = content.chapters.find { it.id == entry.chapter }?.displayComplexName ?: entry.chapter.toString()
                            val rName = LocalQuranConfig.recitations.find { it.id == entry.reciter }?.displayName.orEmpty()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SaatColors.panel(PremiumPalette.Cream),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    chapter = entry.chapter
                                    reciter = entry.reciter
                                    showingDownloads = false
                                }
                            ) {
                                Row(
                                    Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.GraphicEq, null, tint = PremiumPalette.Forest)
                                    Column(Modifier.weight(1f)) {
                                        Text("${entry.chapter}. $chapterName", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            "$rName · ${Formatter.formatFileSize(context, entry.bytes)}",
                                            fontSize = 12.sp,
                                            color = SaatColors.muted(PremiumPalette.Slate)
                                        )
                                    }
                                    Icon(Icons.Default.ChevronRight, null, tint = PremiumPalette.Forest)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showingDownloads = false }) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
    if (choosing) {
        AlertDialog(
            onDismissRequest = { choosing = false },
            title = { Text(stringResource(R.string.premium_choose_surah), fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(Modifier.heightIn(max = 400.dp)) {
                    items(content.chapters) { c ->
                        ListItem(
                            headlineContent = { Text("${c.id}. ${c.displayComplexName}", fontWeight = FontWeight.Medium) },
                            supportingContent = c.versesCount?.let { { Text(pText(lang, "$it ayat", "$it ayat", "$it verses")) } },
                            trailingContent = if (c.id == chapter) ({ Icon(Icons.Default.Check, null, tint = PremiumPalette.Forest) }) else null,
                            modifier = Modifier.clickable {
                                chapter = c.id
                                choosing = false
                            }
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { choosing = false }) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
    if (confirmDelete && range != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.premium_remove)) },
            confirmButton = {
                TextButton(onClick = {
                    QuranDownloads.remove(context, reciter, range.first, range.second)
                    revision++
                    confirmDelete = false
                }) { Text(stringResource(R.string.premium_remove), color = PremiumPalette.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
}

@Composable
private fun SelectorRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    supporting: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PremiumPalette.Mint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = PremiumPalette.Forest, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontSize = 11.5.sp, color = SaatColors.muted(PremiumPalette.Slate), fontWeight = FontWeight.Medium)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SaatColors.ink(PremiumPalette.Deep))
            if (!supporting.isNullOrBlank()) {
                Text(supporting, fontSize = 12.sp, color = SaatColors.muted(PremiumPalette.Slate))
            }
        }
        Icon(Icons.Default.ChevronRight, null, tint = PremiumPalette.Forest)
    }
}

// ---------------------------------------------------------------------------
// 2. KHATAM PLANNER (PERENCANA KHATAM)
// ---------------------------------------------------------------------------
@Composable
private fun KhatamPage(vm: PremiumViewModel, content: PremiumContent, onOpenJuz: (Int) -> Unit) {
    val context = LocalContext.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    val plan = content.learning.plan
    var days by rememberSaveable { mutableIntStateOf(30) }
    var confirm by remember { mutableStateOf(false) }
    var confirmCancel by remember { mutableStateOf(false) }
    var reminderEnabled by remember { mutableStateOf(KhatamReminderScheduler.isEnabled(context)) }
    val today = LearningSchedule.todayDay()
    val completedCount = plan?.completedJuz?.size ?: 0
    val remainingCount = (30 - completedCount).coerceAtLeast(0)
    val dueToday = plan?.let { LearningSchedule.today(it, today) } ?: emptyList()
    val daysLeft = plan?.let { (it.endDay - today + 1).coerceAtLeast(1) } ?: days.toLong()
    val dailyPace = ceil(remainingCount.toDouble() / daysLeft.coerceAtLeast(1)).toInt().coerceAtLeast(if (remainingCount > 0) 1 else 0)
    val progress = completedCount / 30f
    val presets = listOf(30, 60, 90, 120, 365)

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PremiumFeatureHero(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                badge = pText(lang, "Target Khatam", "Sasaran Khatam", "Khatam Goal"),
                title = if (plan != null) {
                    stringResource(R.string.premium_plan_progress, completedCount, 30)
                } else {
                    pText(lang, "Atur Ritme Khatammu", "Tetapkan Rentak Khatam", "Set Your Khatam Pace")
                },
                subtitle = if (plan != null) {
                    pText(lang, "Target selesai ", "Sasaran tamat ", "Target finish ") +
                        LocalDate.ofEpochDay(plan.endDay).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
                } else {
                    pText(lang, "Bagi 30 juz sesuai tanggal target yang realistis.", "Bahagikan 30 juz mengikut tarikh sasaran anda.", "Split 30 juz evenly toward a realistic finish date.")
                },
                trailing = if (plan != null) {
                    {
                        PremiumProgressRing(
                            progress = progress,
                            centerLabel = "${(progress * 100).toInt()}%",
                            subLabel = "$completedCount/30"
                        )
                    }
                } else null,
                bottomContent = if (plan != null) {
                    {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PremiumStatTile("$completedCount", pText(lang, "Juz Selesai", "Juz Selesai", "Juz Done"), Modifier.weight(1f))
                                PremiumStatTile("${content.readChapters.size}/114", pText(lang, "Surah Dibaca", "Surah Dibaca", "Surah Read"), Modifier.weight(1f))
                                PremiumStatTile("$dailyPace", pText(lang, "Juz / hari", "Juz / hari", "Juz / day"), Modifier.weight(1f))
                            }
                            Text(
                                text = pText(
                                    lang,
                                    "Progres surah tercatat otomatis saat selesai membaca 1 surah (mis. Al-Fatihah). Juz tercentang saat 1 juz penuh selesai atau ditandai manual.",
                                    "Kemajuan surah direkodkan apabila tamat 1 surah. Juz ditanda apabila tamat 1 juz penuh atau secara manual.",
                                    "Surah count updates when you finish a surah (e.g. Al-Fatihah). Juz checks off when a full juz is read or toggled manually."
                                ),
                                color = Color(0xFFD5E9DC),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                } else {
                    {
                        if (content.readChapters.isNotEmpty()) {
                            Text(
                                text = pText(
                                    lang,
                                    "Sudah selesai membaca ${content.readChapters.size}/114 surah — buat rencana untuk melacak target juz harian.",
                                    "Sudah tamat ${content.readChapters.size}/114 surah — bina pelan untuk sasaran juz harian.",
                                    "You've finished ${content.readChapters.size}/114 surahs — create a plan to pace daily juz goals."
                                ),
                                color = PremiumPalette.Gold,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            )
        }

        if (plan != null && dueToday.isNotEmpty()) {
            item {
                PremiumCard(
                    backgroundColor = PremiumPalette.GoldSoft,
                    borderColor = PremiumPalette.GoldDeep.copy(alpha = 0.3f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Schedule, null, tint = PremiumPalette.GoldDeep, modifier = Modifier.size(19.dp))
                        Text(
                            stringResource(R.string.premium_today),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B4C0E),
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            pText(lang, "${dueToday.size} juz", "${dueToday.size} juz", "${dueToday.size} juz"),
                            fontWeight = FontWeight.SemiBold,
                            color = PremiumPalette.GoldDeep,
                            fontSize = 12.sp
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dueToday) { juz ->
                            val interaction = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .pressScale(interaction)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.dp, PremiumPalette.GoldDeep.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .clickable(interactionSource = interaction, indication = null) { onOpenJuz(juz) }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    stringResource(R.string.juz_number, juz),
                                    color = PremiumPalette.Deep,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Icon(Icons.Default.ChevronRight, null, tint = PremiumPalette.GoldDeep, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            PremiumCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.premium_plan_days, days),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SaatColors.ink(PremiumPalette.Deep),
                        modifier = Modifier.weight(1f)
                    )
                    val estPerDay = ceil(30.0 / days.coerceAtLeast(1)).toInt()
                    Text(
                        pText(lang, "~$estPerDay juz/hari", "~$estPerDay juz/hari", "~$estPerDay juz/day"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PremiumPalette.Forest
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets) { preset ->
                        PremiumPillChip(
                            label = if (preset == 365) pText(lang, "1 Tahun", "1 Tahun", "1 Year")
                            else pText(lang, "$preset hr", "$preset hr", "${preset}d"),
                            selected = days == preset,
                            onClick = { days = preset }
                        )
                    }
                }
                Slider(
                    value = days.toFloat(),
                    onValueChange = { days = it.toInt() },
                    valueRange = 7f..365f,
                    colors = SliderDefaults.colors(
                        thumbColor = PremiumPalette.Forest,
                        activeTrackColor = PremiumPalette.Forest,
                        inactiveTrackColor = PremiumPalette.Mint
                    )
                )
                PremiumPrimaryButton(
                    text = stringResource(if (plan == null) R.string.premium_create else R.string.premium_replace),
                    onClick = { if (plan == null) vm.createPlan(days) else confirm = true },
                    icon = if (plan == null) Icons.Rounded.Add else Icons.Rounded.Replay
                )
                if (plan != null) {
                    HorizontalDivider(color = SaatColors.panel(PremiumPalette.Border))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = pText(
                                    lang,
                                    "Pengingat harian (${String.format("%02d:%02d", KhatamReminderScheduler.REMINDER_HOUR, KhatamReminderScheduler.REMINDER_MINUTE)})",
                                    "Peringatan harian (${String.format("%02d:%02d", KhatamReminderScheduler.REMINDER_HOUR, KhatamReminderScheduler.REMINDER_MINUTE)})",
                                    "Daily reminder (${String.format("%02d:%02d", KhatamReminderScheduler.REMINDER_HOUR, KhatamReminderScheduler.REMINDER_MINUTE)})"
                                ),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = SaatColors.ink(PremiumPalette.Deep)
                            )
                            Text(
                                text = pText(
                                    lang,
                                    "Mengingatkan target juz hari ini bila belum selesai.",
                                    "Mengingatkan sasaran juz hari ini jika belum selesai.",
                                    "Gently reminds you about today's remaining juz."
                                ),
                                fontSize = 11.5.sp,
                                color = SaatColors.muted(PremiumPalette.Slate)
                            )
                        }
                        androidx.compose.material3.Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { enabled ->
                                reminderEnabled = enabled
                                KhatamReminderScheduler.setEnabled(context, enabled)
                            },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedTrackColor = PremiumPalette.Forest
                            )
                        )
                    }
                    PremiumSecondaryButton(
                        text = pText(lang, "Batalkan Rencana Khatam", "Batalkan Pelan Khatam", "Cancel Khatam Plan"),
                        onClick = { confirmCancel = true },
                        icon = Icons.Rounded.Close,
                        contentColor = PremiumPalette.Danger,
                        borderColor = PremiumPalette.Danger.copy(alpha = 0.35f)
                    )
                }
            }
        }

        if (plan != null) {
            item {
                PremiumSectionHeader(
                    title = pText(lang, "Progres 30 Juz", "Kemajuan 30 Juz", "30-Juz Progress"),
                    trailing = pText(lang, "Ketuk bulat untuk centang", "Tekan bulat untuk tanda", "Tap circle to check")
                )
            }
            val rows = (1..30).chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { juz ->
                        val done = juz in plan.completedJuz
                        val isDue = juz in dueToday
                        JuzGridCard(
                            juz = juz,
                            done = done,
                            isDue = isDue,
                            dueLabel = pText(lang, "Hari ini", "Hari ini", "Today"),
                            onToggle = { vm.toggleJuz(juz) },
                            onOpen = { onOpenJuz(juz) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.premium_replace), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    pText(
                        lang,
                        "Rencana saat ini akan diperbarui ke target $days hari. Progres juz yang sudah selesai tetap tersimpan.",
                        "Pelan semasa akan dikemas kini ke sasaran $days hari. Rekod juz yang selesai kekal disimpan.",
                        "Your current plan will update to a $days-day target. Completed juz stay saved."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.createPlan(days)
                    confirm = false
                }) { Text(stringResource(R.string.premium_create)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = {
                Text(
                    pText(lang, "Batalkan Rencana Khatam?", "Batalkan Pelan Khatam?", "Cancel Khatam Plan?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    pText(
                        lang,
                        "Target harian & pengingat khatam akan dihentikan. Riwayat surah/juz yang sudah kamu baca tetap aman tersimpan.",
                        "Sasaran harian & peringatan khatam akan dihentikan. Sejarah surah/juz yang dibaca kekal selamat.",
                        "Daily targets and khatam reminders will stop. Your read surah/juz history stays safe."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.cancelPlan()
                    confirmCancel = false
                }) {
                    Text(
                        pText(lang, "Ya, Batalkan", "Ya, Batalkan", "Yes, Cancel"),
                        color = PremiumPalette.Danger,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmCancel = false }) {
                    Text(stringResource(R.string.premium_cancel))
                }
            }
        )
    }
}

@Composable
private fun JuzGridCard(
    juz: Int,
    done: Boolean,
    isDue: Boolean,
    dueLabel: String,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val border = when {
        done -> PremiumPalette.Forest
        isDue -> PremiumPalette.GoldDeep
        else -> PremiumPalette.Border
    }
    val bg = when {
        done -> PremiumPalette.Mint
        isDue -> PremiumPalette.GoldSoft
        else -> Color.White
    }
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .pressScale(interaction, pressedScale = 0.97f)
            .clip(RoundedCornerShape(16.dp))
            .background(SaatColors.panel(bg))
            .border(if (isDue || done) 1.5.dp else 1.dp, SaatColors.panel(border), RoundedCornerShape(16.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onOpen)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (done) PremiumPalette.Forest else Color.White)
                .border(1.5.dp, if (done) PremiumPalette.Forest else border, CircleShape)
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.juz_number, juz),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = SaatColors.ink(PremiumPalette.Deep)
            )
            if (isDue && !done) {
                Text(dueLabel, fontSize = 10.sp, color = PremiumPalette.GoldDeep, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. HIFZ & MURAJAAH (HAFALAN & MURAJAAH)
// ---------------------------------------------------------------------------
@Composable
private fun HifzPage(vm: PremiumViewModel, content: PremiumContent, onOpenVerse: (Int, Int) -> Unit) {
    val context = LocalContext.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    var key by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    var invalid by remember { mutableStateOf(false) }
    val today = LearningSchedule.todayDay()

    val reviews = content.learning.reviews.sortedBy { it.dueDay }
    val dueCount = reviews.count { it.dueDay <= today }
    val masteredCount = reviews.count { it.intervalDays >= 14 }
    val quickSuggestions = listOf("1:1", "2:255", "36:1", "67:1", "112:1")

    LaunchedEffect(selected) {
        selected?.let { vm.loadVerse(it, false) }
        revealed = false
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (selected == null) {
            item {
                PremiumFeatureHero(
                    icon = Icons.Rounded.Psychology,
                    badge = pText(lang, "Spaced Repetition", "Ulangan Berjadual", "Spaced Repetition"),
                    title = stringResource(R.string.premium_hifz),
                    subtitle = pText(
                        lang,
                        "Jadwal murajaah otomatis agar hafalan makin kuat.",
                        "Jadual murajaah automatik agar hafazan kekal kuat.",
                        "Automatic review intervals to lock in your memorization."
                    ),
                    bottomContent = {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PremiumStatTile("$dueCount", pText(lang, "Hari Ini", "Hari Ini", "Due Today"), Modifier.weight(1f))
                            PremiumStatTile("${reviews.size}", pText(lang, "Total Ayat", "Jumlah Ayat", "Total"), Modifier.weight(1f))
                            PremiumStatTile("$masteredCount", pText(lang, "Kuat", "Kukuh", "Strong"), Modifier.weight(1f))
                        }
                    }
                )
            }

            item {
                PremiumCard {
                    Text(
                        pText(lang, "Tambah Ayat ke Jadwal", "Tambah Ayat ke Jadual", "Add Verse to Review Deck"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SaatColors.ink(PremiumPalette.Deep)
                    )
                    VerseInput(key) { key = it; invalid = false }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickSuggestions) { ref ->
                            PremiumPillChip(label = ref, selected = key == ref, onClick = { key = ref; invalid = false })
                        }
                    }
                    if (invalid) {
                        Text(
                            stringResource(R.string.premium_invalid_verse),
                            color = PremiumPalette.Danger,
                            fontSize = 12.sp
                        )
                    }
                    PremiumPrimaryButton(
                        text = stringResource(R.string.premium_add),
                        onClick = {
                            invalid = !vm.addReview(key)
                            if (!invalid) key = ""
                        },
                        icon = Icons.Rounded.Add
                    )
                }
            }

            val existing = content.existingHifz.filter { entry ->
                reviews.none { it.verseKey == entry.verseKey }
            }
            if (existing.isNotEmpty()) {
                item {
                    PremiumSectionHeader(
                        title = pText(lang, "Dari Tracker Hafalanmu", "Daripada Rekod Hafazan", "From Your Hifz Tracker")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(existing, key = { "existing_" + it.verseKey }) { entry ->
                            PremiumPillChip(
                                label = "+ ${entry.verseKey}",
                                selected = false,
                                onClick = { vm.addReview(entry.verseKey) }
                            )
                        }
                    }
                }
            }

            item {
                PremiumSectionHeader(
                    title = pText(lang, "Antrean Murajaah", "Giliran Murajaah", "Review Deck"),
                    trailing = "${reviews.size}"
                )
            }

            if (reviews.isEmpty()) {
                item {
                    PremiumEmptyState(
                        icon = Icons.Rounded.Psychology,
                        title = pText(lang, "Belum ada ayat di jadwal", "Belum ada ayat dalam jadual", "No verses scheduled yet"),
                        subtitle = pText(
                            lang,
                            "Tambahkan ayat seperti 2:255 atau 112:1 untuk mulai latihan murajaah harian.",
                            "Tambah ayat seperti 2:255 atau 112:1 untuk mula ulang kaji harian.",
                            "Add a verse like 2:255 or 112:1 to start daily spaced repetition."
                        )
                    )
                }
            } else {
                items(reviews, key = { it.verseKey }) { card ->
                    val isDue = card.dueDay <= today
                    val dueLabel = if (isDue) {
                        stringResource(R.string.premium_today)
                    } else {
                        LocalDate.ofEpochDay(card.dueDay).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
                    }
                    PremiumCard(
                        borderColor = if (isDue) PremiumPalette.GoldDeep.copy(alpha = 0.45f) else PremiumPalette.Border,
                        backgroundColor = if (isDue) PremiumPalette.GoldSoft.copy(alpha = 0.65f) else Color.White,
                        onClick = { selected = card.verseKey }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(if (isDue) PremiumPalette.Gold.copy(alpha = 0.45f) else PremiumPalette.Mint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Bookmark,
                                    null,
                                    tint = if (isDue) PremiumPalette.GoldDeep else PremiumPalette.Forest,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    pText(lang, "QS. ${card.verseKey}", "QS. ${card.verseKey}", "Verse ${card.verseKey}"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = SaatColors.ink(PremiumPalette.Deep)
                                )
                                Text(
                                    dueLabel,
                                    fontSize = 12.sp,
                                    color = if (isDue) PremiumPalette.GoldDeep else SaatColors.muted(PremiumPalette.Slate),
                                    fontWeight = if (isDue) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isDue) Color.White else PremiumPalette.Mint)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    pText(lang, "${card.intervalDays} hr", "${card.intervalDays} hr", "${card.intervalDays}d"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PremiumPalette.Deep
                                )
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = PremiumPalette.Forest)
                        }
                    }
                }
            }
        } else {
            item {
                val verseKey = selected!!
                PremiumCard(
                    modifier = Modifier.animateContentSize(),
                    borderColor = PremiumPalette.Forest.copy(alpha = 0.35f),
                    padding = 20.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PremiumPalette.Mint)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                "QS. $verseKey",
                                fontWeight = FontWeight.Bold,
                                color = PremiumPalette.Forest,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        if (revealed && content.verse != null && content.verseKey == verseKey) {
                            IconButton(
                                onClick = {
                                    copyPremiumText(context, verseKey, content.verse!!.textUthmani.orEmpty(), lang)
                                }
                            ) {
                                Icon(Icons.Outlined.ContentCopy, null, tint = PremiumPalette.Forest, modifier = Modifier.size(18.dp))
                            }
                        }
                        IconButton(onClick = { removing = true }) {
                            Icon(Icons.Outlined.DeleteOutline, null, tint = PremiumPalette.Danger, modifier = Modifier.size(19.dp))
                        }
                    }

                    if (!revealed) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(SaatColors.panel(PremiumPalette.Cream))
                                .border(1.dp, SaatColors.panel(PremiumPalette.Border), RoundedCornerShape(18.dp))
                                .padding(horizontal = 20.dp, vertical = 34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Visibility, null, tint = PremiumPalette.Forest, modifier = Modifier.size(32.dp))
                                Text(
                                    pText(lang, "Coba ingat bunyi ayat ini", "Cuba ingat ayat ini", "Try recalling this verse"),
                                    fontWeight = FontWeight.Bold,
                                    color = SaatColors.ink(PremiumPalette.Deep)
                                )
                                Text(
                                    pText(lang, "Tekan tombol di bawah untuk mencocokkan.", "Tekan butang di bawah untuk semak.", "Tap below to reveal and check."),
                                    fontSize = 12.5.sp,
                                    color = SaatColors.muted(PremiumPalette.Slate),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        PremiumPrimaryButton(
                            text = stringResource(R.string.premium_reveal),
                            onClick = { revealed = true },
                            icon = Icons.Rounded.Visibility
                        )
                    } else if (content.verseKey == verseKey) {
                        when {
                            content.loading -> Box(
                                Modifier.fillMaxWidth().padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) { CircularProgressIndicator(color = PremiumPalette.Forest) }
                            content.failed -> Text(
                                stringResource(R.string.premium_load_failed),
                                color = PremiumPalette.Danger
                            )
                            content.verse != null -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(SaatColors.panel(PremiumPalette.Cream))
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = content.verse!!.textUthmani.orEmpty(),
                                        style = TextStyle(
                                            fontFamily = TajweedFontFamily,
                                            fontSize = 26.sp,
                                            lineHeight = 46.sp,
                                            textDirection = TextDirection.Rtl,
                                            textAlign = TextAlign.End
                                        ),
                                        color = SaatColors.ink(PremiumPalette.Deep),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PremiumSecondaryButton(
                                        text = stringResource(R.string.premium_again),
                                        onClick = {
                                            vm.grade(verseKey, false)
                                            selected = null
                                        },
                                        icon = Icons.Rounded.Replay,
                                        contentColor = PremiumPalette.Danger,
                                        borderColor = PremiumPalette.Danger.copy(alpha = 0.4f),
                                        modifier = Modifier.weight(1f)
                                    )
                                    PremiumPrimaryButton(
                                        text = stringResource(R.string.premium_remembered),
                                        onClick = {
                                            vm.grade(verseKey, true)
                                            selected = null
                                        },
                                        icon = Icons.Default.CheckCircle,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = {
                            val p = verseKey.split(':')
                            onOpenVerse(p[0].toInt(), p[1].toInt())
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = PremiumPalette.Forest, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.premium_open_reader), color = PremiumPalette.Forest)
                        }
                        TextButton(onClick = { selected = null }) {
                            Text(stringResource(R.string.back), color = SaatColors.muted(PremiumPalette.Slate))
                        }
                    }
                }
            }
        }
    }

    if (removing) {
        AlertDialog(
            onDismissRequest = { removing = false },
            title = { Text(stringResource(R.string.premium_remove)) },
            confirmButton = {
                TextButton(onClick = {
                    selected?.let(vm::removeReview)
                    selected = null
                    removing = false
                }) { Text(stringResource(R.string.premium_remove), color = PremiumPalette.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { removing = false }) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
}

@Composable
private fun VerseInput(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(8)) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = PremiumPalette.Forest) },
        label = { Text(stringResource(R.string.premium_verse_reference)) },
        placeholder = { Text("2:255") },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PremiumPalette.Forest,
            focusedLabelColor = PremiumPalette.Forest,
            cursorColor = PremiumPalette.Forest
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// ---------------------------------------------------------------------------
// 4. QURAN STUDY MODE (MODE STUDI QURAN)
// ---------------------------------------------------------------------------
@Composable
private fun StudyPage(vm: PremiumViewModel, content: PremiumContent, onOpenVerse: (Int, Int) -> Unit) {
    val context = LocalContext.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    var key by rememberSaveable { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    var note by remember(content.verseKey, content.revision) { mutableStateOf(vm.note(content.verseKey)) }
    var saved by remember { mutableStateOf(false) }
    var confirmNoteRemoval by remember { mutableStateOf(false) }
    val quickVerses = listOf("1:1" to "Al-Fatihah", "2:255" to "Ayat Kursi", "94:5" to "Al-Insyirah", "112:1" to "Al-Ikhlas")

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PremiumFeatureHero(
                icon = Icons.Rounded.AutoStories,
                badge = pText(lang, "Tafsir & Catatan", "Tafsir & Nota", "Tafsir & Notes"),
                title = stringResource(R.string.premium_study),
                subtitle = pText(
                    lang,
                    "Bandingkan Tafsir Wajiz & Tahlili serta simpan refleksi pribadimu.",
                    "Bandingkan Tafsir Wajiz & Tahlili serta simpan nota peribadi.",
                    "Compare tafsir sources side-by-side and keep personal verse notes."
                )
            )
        }

        item {
            PremiumCard {
                VerseInput(key) { key = it; saved = false; invalid = false }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickVerses) { (ref, label) ->
                        PremiumPillChip(
                            label = "$label · $ref",
                            selected = content.verseKey == ref,
                            onClick = {
                                key = ref
                                invalid = false
                                saved = false
                                vm.loadVerse(ref, true)
                            }
                        )
                    }
                }
                if (invalid) {
                    Text(stringResource(R.string.premium_invalid_verse), color = PremiumPalette.Danger, fontSize = 12.sp)
                }
                PremiumPrimaryButton(
                    text = stringResource(R.string.premium_compare),
                    onClick = {
                        val valid = vm.validKey(key)
                        invalid = valid == null
                        if (valid != null) {
                            vm.loadVerse(valid, true)
                            saved = false
                        }
                    },
                    icon = Icons.Rounded.Search
                )
            }
        }

        if (content.loading) {
            item {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PremiumPalette.Forest)
                }
            }
        }
        if (content.failed) {
            item {
                PremiumCard(backgroundColor = PremiumPalette.DangerSoft, borderColor = PremiumPalette.Danger.copy(alpha = 0.25f)) {
                    Text(stringResource(R.string.premium_load_failed), color = PremiumPalette.Danger, fontSize = 13.sp)
                }
            }
        }

        content.verse?.let { verse ->
            item {
                PremiumCard(borderColor = PremiumPalette.MintBorder) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PremiumPalette.Mint)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                "QS. ${content.verseKey}",
                                fontWeight = FontWeight.Bold,
                                color = PremiumPalette.Forest,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = {
                            val payload = buildString {
                                appendLine(verse.textUthmani.orEmpty())
                                verse.translations?.forEach { appendLine(it.text.orEmpty()) }
                                append("— QS. ${content.verseKey}")
                            }
                            copyPremiumText(context, content.verseKey, payload, lang)
                        }) {
                            Icon(Icons.Outlined.ContentCopy, null, tint = PremiumPalette.Forest, modifier = Modifier.size(18.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SaatColors.panel(PremiumPalette.Cream))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = verse.textUthmani.orEmpty(),
                            style = TextStyle(
                                fontFamily = TajweedFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 42.sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.End
                            ),
                            color = SaatColors.ink(PremiumPalette.Deep),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    verse.translations?.forEach { tr ->
                        Text(
                            tr.text.orEmpty(),
                            color = SaatColors.ink(PremiumPalette.Deep),
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    }
                    TextButton(onClick = {
                        val p = content.verseKey.split(':')
                        onOpenVerse(p[0].toInt(), p[1].toInt())
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = PremiumPalette.Forest, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.premium_open_reader), color = PremiumPalette.Forest, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (content.tafsirs.isNotEmpty()) {
                item {
                    PremiumSectionHeader(
                        title = pText(lang, "Perbandingan Tafsir", "Perbandingan Tafsir", "Tafsir Comparison"),
                        trailing = "${content.tafsirs.size}"
                    )
                }
            }

            items(content.tafsirs) { tafsir ->
                var expanded by remember(tafsir.resourceName, content.verseKey) { mutableStateOf(true) }
                PremiumCard(
                    modifier = Modifier.animateContentSize(),
                    onClick = { expanded = !expanded }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEEE8F7))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                tafsir.resourceName.orEmpty(),
                                color = Color(0xFF54347A),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                copyPremiumText(context, tafsir.resourceName.orEmpty(), tafsir.text.orEmpty(), lang)
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, null, tint = PremiumPalette.Forest, modifier = Modifier.size(16.dp))
                        }
                        Icon(
                            if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            null,
                            tint = PremiumPalette.Forest
                        )
                    }
                    if (expanded) {
                        HorizontalDivider(color = SaatColors.panel(PremiumPalette.Border))
                        Text(
                            tafsir.text.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = SaatColors.ink(PremiumPalette.Deep)
                        )
                    }
                }
            }

            item {
                PremiumCard {
                    Text(
                        stringResource(R.string.premium_note),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SaatColors.ink(PremiumPalette.Deep)
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(10000); saved = false },
                        shape = RoundedCornerShape(14.dp),
                        placeholder = {
                            Text(
                                pText(
                                    lang,
                                    "Tulis tadabbur atau catatan penting dari ayat ini...",
                                    "Tulis tadabbur atau nota penting daripada ayat ini...",
                                    "Write a reflection or study note for this verse..."
                                )
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumPalette.Forest,
                            cursorColor = PremiumPalette.Forest
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${note.length}/10000",
                            fontSize = 11.sp,
                            color = SaatColors.muted(PremiumPalette.Slate),
                            modifier = Modifier.weight(1f)
                        )
                        AnimatedVisibility(visible = saved) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.CheckCircle, null, tint = PremiumPalette.Forest, modifier = Modifier.size(15.dp))
                                Text(
                                    stringResource(R.string.premium_saved),
                                    color = PremiumPalette.Forest,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    PremiumPrimaryButton(
                        text = stringResource(R.string.premium_save),
                        onClick = {
                            if (note.isBlank() && vm.note(content.verseKey).isNotBlank()) confirmNoteRemoval = true
                            else {
                                vm.saveNote(content.verseKey, note)
                                saved = true
                            }
                        },
                        icon = Icons.Default.CheckCircle
                    )
                }
            }
        }

        if (content.notes.isNotEmpty()) {
            item {
                PremiumSectionHeader(
                    title = pText(lang, "Catatan Tersimpan", "Nota Tersimpan", "Saved Notes"),
                    trailing = "${content.notes.size}"
                )
            }
            items(content.notes, key = { "note_" + it.verseKey }) { noteEntry ->
                PremiumCard(onClick = {
                    key = noteEntry.verseKey
                    saved = false
                    vm.loadVerse(noteEntry.verseKey, true)
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PremiumPalette.Mint)
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                noteEntry.verseKey,
                                fontWeight = FontWeight.Bold,
                                color = PremiumPalette.Forest,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            noteEntry.text,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = SaatColors.ink(PremiumPalette.Deep),
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ChevronRight, null, tint = PremiumPalette.Forest)
                    }
                }
            }
        }
    }

    if (confirmNoteRemoval) {
        AlertDialog(
            onDismissRequest = { confirmNoteRemoval = false },
            title = { Text(stringResource(R.string.premium_remove)) },
            confirmButton = {
                TextButton(onClick = {
                    vm.saveNote(content.verseKey, "")
                    saved = true
                    confirmNoteRemoval = false
                }) { Text(stringResource(R.string.premium_remove), color = PremiumPalette.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmNoteRemoval = false }) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// 5. MULTI-DEVICE SYNC (SINKRONISASI PERANGKAT)
// ---------------------------------------------------------------------------
@Composable
private fun DevicesPage(
    vm: PremiumViewModel,
    content: PremiumContent,
    signedIn: Boolean,
    onAccount: () -> Unit,
    isPremium: Boolean
) {
    val context = LocalContext.current
    val lang by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    var removing by remember { mutableStateOf<String?>(null) }
    val limit = if (isPremium) 3 else 1
    val used = content.devices.size

    LaunchedEffect(signedIn) { if (signedIn) vm.loadDevices() }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PremiumFeatureHero(
                icon = Icons.Rounded.Devices,
                badge = if (isPremium) "Premium" else "Free",
                title = stringResource(R.string.premium_devices),
                subtitle = stringResource(R.string.premium_devices_desc),
                trailing = if (signedIn) {
                    {
                        PremiumProgressRing(
                            progress = (used.toFloat() / limit).coerceIn(0f, 1f),
                            centerLabel = "$used/$limit",
                            subLabel = pText(lang, "aktif", "aktif", "active")
                        )
                    }
                } else null
            )
        }

        if (!signedIn) {
            item {
                PremiumEmptyState(
                    icon = Icons.Rounded.Devices,
                    title = pText(lang, "Masuk untuk sinkronisasi", "Log masuk untuk segerak", "Sign in to sync devices"),
                    subtitle = pText(
                        lang,
                        "Kelola perangkat yang terhubung dengan akun Sāat milikmu.",
                        "Urus peranti yang dipautkan dengan akaun Sāat anda.",
                        "Manage the devices linked to your Sāat account."
                    )
                )
            }
            item {
                PremiumPrimaryButton(
                    text = stringResource(R.string.premium_sign_in),
                    onClick = onAccount
                )
            }
        } else {
            if (content.failed) {
                item {
                    PremiumCard(backgroundColor = PremiumPalette.DangerSoft, borderColor = PremiumPalette.Danger.copy(alpha = 0.25f)) {
                        Text(stringResource(R.string.premium_load_failed), color = PremiumPalette.Danger, fontSize = 13.sp)
                    }
                }
            }

            item {
                PremiumSectionHeader(
                    title = pText(lang, "Perangkat Terhubung", "Peranti Dipautkan", "Linked Devices"),
                    trailing = "$used / $limit"
                )
            }

            if (content.devices.isEmpty()) {
                item {
                    PremiumEmptyState(
                        icon = Icons.Rounded.Smartphone,
                        title = pText(lang, "Memuat daftar perangkat...", "Memuatkan senarai peranti...", "Loading devices..."),
                        subtitle = pText(lang, "Tekan muat ulang jika daftar belum tampil.", "Tekan muat semula jika senarai belum muncul.", "Tap refresh if the list hasn't appeared yet.")
                    )
                }
            } else {
                items(content.devices.withIndex().toList(), key = { it.value.id }) { (index, device) ->
                    PremiumCard(
                        borderColor = if (device.current) PremiumPalette.Forest.copy(alpha = 0.45f) else PremiumPalette.Border
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (device.current) PremiumPalette.Mint else Color(0xFFF3F4F2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Smartphone,
                                    null,
                                    tint = if (device.current) PremiumPalette.Forest else PremiumPalette.Slate
                                )
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    stringResource(R.string.premium_device_number, index + 1),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = SaatColors.ink(PremiumPalette.Deep)
                                )
                                if (device.current) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(PremiumPalette.Mint)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            stringResource(R.string.premium_this_device),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PremiumPalette.Forest
                                        )
                                    }
                                } else {
                                    Text(
                                        pText(lang, "Terhubung ke cloud sync", "Dipautkan ke segerak awan", "Connected to cloud sync"),
                                        fontSize = 12.sp,
                                        color = SaatColors.muted(PremiumPalette.Slate)
                                    )
                                }
                            }
                            if (!device.current) {
                                TextButton(onClick = { removing = device.id }) {
                                    Icon(Icons.Outlined.DeleteOutline, null, tint = PremiumPalette.Danger, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.premium_remove), color = PremiumPalette.Danger, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }
            }

            item {
                PremiumSecondaryButton(
                    text = stringResource(R.string.premium_retry),
                    onClick = vm::loadDevices,
                    icon = Icons.Outlined.Refresh
                )
            }

            item {
                PremiumCard(backgroundColor = PremiumPalette.Cream, borderColor = PremiumPalette.Border) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Info, null, tint = PremiumPalette.Forest, modifier = Modifier.padding(top = 2.dp).size(18.dp))
                        Text(
                            pText(
                                lang,
                                "Paket Free mendukung 1 perangkat. Upgrade ke Premium untuk sinkronisasi hingga 3 perangkat sekaligus (bookmark, hafalan, catatan & progres baca).",
                                "Pelan Free menyokong 1 peranti. Naik taraf ke Premium untuk segerak sehingga 3 peranti serentak.",
                                "Free supports 1 device. Upgrade to Premium to sync up to 3 devices seamlessly."
                            ),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = SaatColors.muted(PremiumPalette.Slate)
                        )
                    }
                }
            }
        }
    }

    removing?.let { id ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(stringResource(R.string.premium_remove)) },
            confirmButton = {
                TextButton(onClick = {
                    vm.removeDevice(id)
                    removing = null
                }) { Text(stringResource(R.string.premium_remove), color = PremiumPalette.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { removing = null }) { Text(stringResource(R.string.premium_cancel)) }
            }
        )
    }
}
