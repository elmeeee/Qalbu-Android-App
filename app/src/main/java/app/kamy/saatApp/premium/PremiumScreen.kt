package app.kamy.saatApp.premium

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import app.kamy.saatApp.R
import app.kamy.saatApp.BuildConfig
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.design.theme.SaatColors
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private enum class PremiumPage { HOME, AUDIO, KHATAM, HIFZ, STUDY, DEVICES }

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
    val context = LocalContext.current
    val signedIn = access.userId != null || FirebaseAuth.getInstance().currentUser != null
    val exit = { if (page == PremiumPage.HOME) onBack() else { page = PremiumPage.HOME } }
    BackHandler(enabled = page != PremiumPage.HOME, onBack = exit)
    LaunchedEffect(access.userId, access.ready) {
        if (access.ready) { PremiumAccess.refresh(); vm.reload() }
    }
    val title = when (page) {
        PremiumPage.HOME -> R.string.premium_title
        PremiumPage.AUDIO -> R.string.premium_audio
        PremiumPage.KHATAM -> R.string.premium_khatam
        PremiumPage.HIFZ -> R.string.premium_hifz
        PremiumPage.STUDY -> R.string.premium_study
        PremiumPage.DEVICES -> R.string.premium_devices
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { Text(stringResource(title)) }, navigationIcon = {
            IconButton(onClick = exit) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
        })
    }, containerColor = SaatColors.ScreenBackground) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (page != PremiumPage.HOME && page != PremiumPage.DEVICES && page != PremiumPage.AUDIO && !access.active) {
                Button(onClick = { page = PremiumPage.HOME }, modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.premium_title))
                }
            } else when (page) {
                PremiumPage.HOME -> PremiumHome(
                    access = access, signedIn = signedIn, onAccount = onAccount,
                    onPage = { page = it }, onPurchase = { pkg -> context.activity()?.let { PremiumAccess.purchase(it, pkg) } }
                )
                PremiumPage.AUDIO -> AudioPage(vm, content, access.active)
                PremiumPage.KHATAM -> KhatamPage(vm, content, onOpenJuz)
                PremiumPage.HIFZ -> HifzPage(vm, content, onOpenVerse)
                PremiumPage.STUDY -> StudyPage(vm, content, onOpenVerse)
                PremiumPage.DEVICES -> DevicesPage(vm, content, signedIn, onAccount)
            }
        }
    }
}

private fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

@Composable
private fun PremiumHome(
    access: PremiumState, signedIn: Boolean, onAccount: () -> Unit,
    onPage: (PremiumPage) -> Unit, onPurchase: (com.revenuecat.purchases.Package) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(SaatColors.DeepEmerald, SaatColors.Teal)), RoundedCornerShape(28.dp)
            ).padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Star, null, tint = Color(0xFFFFD991), modifier = Modifier.size(32.dp))
                Text(stringResource(R.string.premium_title), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, color = Color.White)
                Text(stringResource(if (access.active) R.string.premium_active else R.string.premium_intro), color = Color.White)
            }
        }
        val features = listOf(
            Triple(PremiumPage.AUDIO, R.string.premium_audio, R.string.premium_audio_desc),
            Triple(PremiumPage.KHATAM, R.string.premium_khatam, R.string.premium_khatam_desc),
            Triple(PremiumPage.HIFZ, R.string.premium_hifz, R.string.premium_hifz_desc),
            Triple(PremiumPage.STUDY, R.string.premium_study, R.string.premium_study_desc),
            Triple(PremiumPage.DEVICES, R.string.premium_devices, R.string.premium_devices_desc)
        )
        items(features) { (page, title, description) ->
            val open = access.active || page == PremiumPage.DEVICES || page == PremiumPage.AUDIO
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().then(if (open) Modifier.clickable { onPage(page) } else Modifier)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(if (page == PremiumPage.AUDIO && !BuildConfig.LICENSED_QURAN_DOWNLOADS)
                            R.string.premium_license_pending else description),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (open) Icon(Icons.Default.ChevronRight, null)
                }
            }
        }
        if (!access.active) item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    !signedIn -> Button(onClick = onAccount, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.premium_sign_in)) }
                    !access.configured -> Text(stringResource(R.string.premium_unavailable))
                    access.busy -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    else -> {
                        access.packages.forEach { pkg ->
                            val period = when (pkg.product.period?.iso8601) {
                                "P1M" -> stringResource(R.string.premium_monthly)
                                "P1Y" -> stringResource(R.string.premium_yearly)
                                else -> pkg.product.period?.iso8601 ?: pkg.product.title
                            }
                            Button(onClick = { onPurchase(pkg) }, modifier = Modifier.fillMaxWidth()) {
                                Text(period + " · " + pkg.product.price.formatted)
                            }
                        }
                        if (access.packages.isNotEmpty()) Text(stringResource(R.string.premium_renewal))
                        if (access.error || access.packages.isEmpty()) {
                            Text(stringResource(R.string.premium_unavailable))
                            TextButton(onClick = { PremiumAccess.refresh() }) { Text(stringResource(R.string.premium_retry)) }
                        }
                    }
                }
            }
        }
        if (signedIn && access.configured) item {
            TextButton(onClick = { PremiumAccess.restore() }, enabled = !access.busy) {
                Text(stringResource(R.string.premium_restore))
            }
        }
        if (access.active && access.error) item {
            Text(stringResource(R.string.premium_load_failed), color = MaterialTheme.colorScheme.error)
        }
        item {
            val context = LocalContext.current
            Column {
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/account/subscriptions"))) }
                }) { Text(stringResource(R.string.premium_manage)) }
                val language = context.resources.configuration.locales[0].toLanguageTag()
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://elmee.my/saat/terms?lang=" + language))) }
                }) { Text(stringResource(R.string.terms_and_conditions)) }
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://elmee.my/saat/privacy?lang=" + language))) }
                }) { Text(stringResource(R.string.privacy_policy)) }
            }
        }
    }
}

@Composable
private fun AudioPage(vm: PremiumViewModel, content: PremiumContent, active: Boolean) {
    val context = LocalContext.current
    var chapter by rememberSaveable { mutableIntStateOf(1) }
    var reciter by rememberSaveable { mutableIntStateOf(1) }
    var choosing by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    var complete by remember { mutableStateOf(false) }
    var hasFiles by remember { mutableStateOf(false) }
    var showingDownloads by remember { mutableStateOf(false) }
    var downloads by remember { mutableStateOf<List<DownloadedSurah>>(emptyList()) }
    val range = remember(content.chapters, chapter) { vm.chapterRange(chapter) }
    val name = content.chapters.find { it.id == chapter }?.displayComplexName ?: chapter.toString()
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
    LaunchedEffect(showingDownloads, revision) { if (showingDownloads) downloads = vm.downloadedSurahs() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (content.failed) Text(stringResource(R.string.premium_load_failed), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = { showingDownloads = true }) { Text(stringResource(R.string.premium_downloads)) }
        OutlinedButton(onClick = { choosing = true }, modifier = Modifier.fillMaxWidth()) { Text(name) }
        var reciterMenu by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { reciterMenu = true }, modifier = Modifier.fillMaxWidth()) {
                Text(LocalQuranConfig.recitations.find { it.id == reciter }?.displayName.orEmpty())
            }
            DropdownMenu(expanded = reciterMenu, onDismissRequest = { reciterMenu = false }) {
                LocalQuranConfig.recitations.forEach { r ->
                    DropdownMenuItem(text = { Text(r.displayName) }, onClick = { reciter = r.identifiableId; reciterMenu = false })
                }
            }
        }
        when {
            !BuildConfig.LICENSED_QURAN_DOWNLOADS && complete ->
                TextButton(onClick = { confirmDelete = true }) { Text(stringResource(R.string.premium_remove)) }
            !BuildConfig.LICENSED_QURAN_DOWNLOADS -> Text(stringResource(R.string.premium_license_pending))
            running -> {
                val total = progress?.getInt("total", 0) ?: 0
                if (total > 0) LinearProgressIndicator(progress = { (progress?.getInt("done", 0) ?: 0).toFloat() / total },
                    modifier = Modifier.fillMaxWidth()) else LinearProgressIndicator(Modifier.fillMaxWidth())
                TextButton(onClick = { WorkManager.getInstance(context).cancelUniqueWork(QuranDownloads.workName(reciter, chapter)) }) {
                    Text(stringResource(R.string.premium_cancel))
                }
            }
            complete -> {
                if (active) Button(onClick = { vm.playDownload(chapter, reciter) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.premium_play))
                }
                TextButton(onClick = { confirmDelete = true }) { Text(stringResource(R.string.premium_remove)) }
            }
            active && range != null -> {
                if (work.any { it.state == WorkInfo.State.FAILED }) Text(stringResource(R.string.premium_download_failed))
                Button(onClick = { QuranDownloads.enqueue(context, reciter, chapter, range.first, range.second) },
                    modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.premium_download)) }
            }
            else -> Text(stringResource(R.string.premium_required))
        }
        if (hasFiles && !complete && !running) {
            TextButton(onClick = { confirmDelete = true }) { Text(stringResource(R.string.premium_remove)) }
        }
        if (complete && !BuildConfig.LICENSED_QURAN_DOWNLOADS) Text(stringResource(R.string.premium_license_pending))
    }
    if (showingDownloads) AlertDialog(onDismissRequest = { showingDownloads = false },
        title = { Text(stringResource(R.string.premium_downloads)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 400.dp)) {
                items(downloads) { entry ->
                    val chapterName = content.chapters.find { it.id == entry.chapter }?.displayComplexName ?: entry.chapter.toString()
                    val reciterName = LocalQuranConfig.recitations.find { it.id == entry.reciter }?.displayName.orEmpty()
                    ListItem(headlineContent = { Text(chapterName) }, supportingContent = {
                        Text(reciterName + " · " + android.text.format.Formatter.formatFileSize(context, entry.bytes))
                    }, modifier = Modifier.clickable {
                        chapter = entry.chapter; reciter = entry.reciter; showingDownloads = false
                    })
                }
            }
        }, confirmButton = {}, dismissButton = {
            TextButton(onClick = { showingDownloads = false }) { Text(stringResource(R.string.premium_cancel)) }
        })
    if (choosing) AlertDialog(onDismissRequest = { choosing = false }, title = { Text(stringResource(R.string.premium_choose_surah)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 400.dp)) {
                items(content.chapters) { c ->
                    ListItem(headlineContent = { Text(c.id.toString() + " · " + c.displayComplexName) },
                        modifier = Modifier.clickable { chapter = c.id; choosing = false })
                }
            }
        }, confirmButton = {}, dismissButton = { TextButton(onClick = { choosing = false }) { Text(stringResource(R.string.premium_cancel)) } })
    if (confirmDelete && range != null) AlertDialog(onDismissRequest = { confirmDelete = false },
        title = { Text(stringResource(R.string.premium_remove)) },
        confirmButton = {
            TextButton(onClick = {
                QuranDownloads.remove(context, reciter, range.first, range.second)
                revision++; confirmDelete = false
            }) { Text(stringResource(R.string.premium_remove)) }
        }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.premium_cancel)) } })
}

@Composable
private fun KhatamPage(vm: PremiumViewModel, content: PremiumContent, onOpenJuz: (Int) -> Unit) {
    val plan = content.learning.plan
    var days by rememberSaveable { mutableIntStateOf(30) }
    var confirm by remember { mutableStateOf(false) }
    val today = LearningSchedule.todayDay()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(stringResource(R.string.premium_plan_days, days), style = MaterialTheme.typography.titleMedium)
            Slider(value = days.toFloat(), onValueChange = { days = it.toInt() }, valueRange = 7f..365f)
            Button(onClick = { if (plan == null) vm.createPlan(days) else confirm = true }) {
                Text(stringResource(if (plan == null) R.string.premium_create else R.string.premium_replace))
            }
        }
        if (plan != null) {
            item {
                val due = LearningSchedule.today(plan, today)
                Text(stringResource(R.string.premium_plan_progress, plan.completedJuz.size, 30),
                    style = MaterialTheme.typography.titleLarge)
                LinearProgressIndicator(progress = { plan.completedJuz.size / 30f }, modifier = Modifier.fillMaxWidth())
                Text(LocalDate.ofEpochDay(plan.endDay).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)))
                if (due.isNotEmpty()) {
                    Text(stringResource(R.string.premium_today))
                    due.forEach { juz ->
                        TextButton(onClick = { onOpenJuz(juz) }) { Text(stringResource(R.string.juz_number, juz)) }
                    }
                }
            }
            items((1..30).toList()) { juz ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = juz in plan.completedJuz, onCheckedChange = { vm.toggleJuz(juz) })
                    Text(stringResource(R.string.juz_number, juz), Modifier.weight(1f).clickable { onOpenJuz(juz) }.padding(12.dp))
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text(stringResource(R.string.premium_replace)) },
        confirmButton = { TextButton(onClick = { vm.createPlan(days); confirm = false }) { Text(stringResource(R.string.premium_create)) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.premium_cancel)) } })
}

@Composable
private fun HifzPage(vm: PremiumViewModel, content: PremiumContent, onOpenVerse: (Int, Int) -> Unit) {
    var key by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    var invalid by remember { mutableStateOf(false) }
    val today = LearningSchedule.todayDay()
    LaunchedEffect(selected) { selected?.let { vm.loadVerse(it, false) }; revealed = false }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (selected == null) {
            item {
                VerseInput(key, { key = it })
                Button(onClick = { invalid = !vm.addReview(key); if (!invalid) key = "" }) {
                    Text(stringResource(R.string.premium_add))
                }
                if (invalid) Text(stringResource(R.string.premium_invalid_verse), color = MaterialTheme.colorScheme.error)
            }
            val existing = content.existingHifz.filter { entry ->
                content.learning.reviews.none { it.verseKey == entry.verseKey }
            }
            items(existing, key = { "existing_" + it.verseKey }) { entry ->
                TextButton(onClick = { vm.addReview(entry.verseKey) }) {
                    Text(stringResource(R.string.premium_add) + " · " + entry.verseKey)
                }
            }
            items(content.learning.reviews.sortedBy { it.dueDay }, key = { it.verseKey }) { card ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().clickable { selected = card.verseKey }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(card.verseKey, style = MaterialTheme.typography.titleMedium)
                        Text(LocalDate.ofEpochDay(card.dueDay).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)))
                        if (card.dueDay <= today) Text(stringResource(R.string.premium_today))
                    }
                }
            }
        } else item {
            Text(selected.orEmpty(), style = MaterialTheme.typography.titleLarge)
            if (revealed && content.verseKey == selected) {
                if (content.loading) CircularProgressIndicator()
                else if (content.failed) Text(stringResource(R.string.premium_load_failed))
                else content.verse?.let { Text(it.textUthmani.orEmpty(), style = MaterialTheme.typography.headlineSmall) }
            }
            if (!revealed) Button(onClick = { revealed = true }) { Text(stringResource(R.string.premium_reveal)) }
            if (revealed && content.verseKey == selected && !content.loading && !content.failed && content.verse != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.grade(selected!!, false); selected = null }) { Text(stringResource(R.string.premium_again)) }
                    Button(onClick = { vm.grade(selected!!, true); selected = null }) { Text(stringResource(R.string.premium_remembered)) }
                }
            }
            TextButton(onClick = {
                val p = selected!!.split(':'); onOpenVerse(p[0].toInt(), p[1].toInt())
            }) { Text(stringResource(R.string.premium_open_reader)) }
            TextButton(onClick = { removing = true }) { Text(stringResource(R.string.premium_remove)) }
            TextButton(onClick = { selected = null }) { Text(stringResource(R.string.back)) }
        }
    }
    if (removing) AlertDialog(onDismissRequest = { removing = false },
        title = { Text(stringResource(R.string.premium_remove)) },
        confirmButton = { TextButton(onClick = {
            selected?.let(vm::removeReview); selected = null; removing = false
        }) { Text(stringResource(R.string.premium_remove)) } },
        dismissButton = { TextButton(onClick = { removing = false }) { Text(stringResource(R.string.premium_cancel)) } })
}

@Composable
private fun VerseInput(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = { onChange(it.take(8)) }, singleLine = true,
        label = { Text(stringResource(R.string.premium_verse_reference)) }, placeholder = { Text("2:255") },
        modifier = Modifier.fillMaxWidth())
}

@Composable
private fun StudyPage(vm: PremiumViewModel, content: PremiumContent, onOpenVerse: (Int, Int) -> Unit) {
    var key by rememberSaveable { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    var note by remember(content.verseKey, content.revision) { mutableStateOf(vm.note(content.verseKey)) }
    var saved by remember { mutableStateOf(false) }
    var confirmNoteRemoval by remember { mutableStateOf(false) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            VerseInput(key) { key = it; saved = false }
            Button(onClick = {
                val valid = vm.validKey(key)
                invalid = valid == null
                if (valid != null) { vm.loadVerse(valid, true); saved = false }
            }) { Text(stringResource(R.string.premium_compare)) }
            if (invalid) Text(stringResource(R.string.premium_invalid_verse), color = MaterialTheme.colorScheme.error)
        }
        if (content.loading) item { CircularProgressIndicator() }
        if (content.failed) item { Text(stringResource(R.string.premium_load_failed)) }
        content.verse?.let { verse ->
            item {
                Text(content.verseKey, style = MaterialTheme.typography.titleLarge)
                Text(verse.textUthmani.orEmpty(), style = MaterialTheme.typography.headlineSmall)
                verse.translations?.forEach { Text(it.text.orEmpty()) }
                TextButton(onClick = {
                    val p = content.verseKey.split(':'); onOpenVerse(p[0].toInt(), p[1].toInt())
                }) { Text(stringResource(R.string.premium_open_reader)) }
            }
            items(content.tafsirs) { tafsir ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tafsir.resourceName.orEmpty(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(tafsir.text.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (!content.loading && content.tafsirs.isEmpty()) item { Text(stringResource(R.string.premium_load_failed)) }
            item {
                OutlinedTextField(value = note, onValueChange = { note = it.take(10000); saved = false },
                    label = { Text(stringResource(R.string.premium_note)) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Button(onClick = {
                    if (note.isBlank() && vm.note(content.verseKey).isNotBlank()) confirmNoteRemoval = true
                    else { vm.saveNote(content.verseKey, note); saved = true }
                }) { Text(stringResource(R.string.premium_save)) }
                if (saved) Text(stringResource(R.string.premium_saved))
            }
        }
        items(content.notes, key = { "note_" + it.verseKey }) { noteEntry ->
            TextButton(onClick = {
                key = noteEntry.verseKey
                saved = false
                vm.loadVerse(noteEntry.verseKey, true)
            }) { Text(stringResource(R.string.premium_note) + " · " + noteEntry.verseKey) }
        }
    }
    if (confirmNoteRemoval) AlertDialog(onDismissRequest = { confirmNoteRemoval = false },
        title = { Text(stringResource(R.string.premium_remove)) },
        confirmButton = { TextButton(onClick = {
            vm.saveNote(content.verseKey, ""); saved = true; confirmNoteRemoval = false
        }) { Text(stringResource(R.string.premium_remove)) } },
        dismissButton = { TextButton(onClick = { confirmNoteRemoval = false }) { Text(stringResource(R.string.premium_cancel)) } })
}

@Composable
private fun DevicesPage(vm: PremiumViewModel, content: PremiumContent, signedIn: Boolean, onAccount: () -> Unit) {
    var removing by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(signedIn) { if (signedIn) vm.loadDevices() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.premium_devices_desc))
        if (!signedIn) Button(onClick = onAccount) { Text(stringResource(R.string.premium_sign_in)) }
        else {
            if (content.failed) Text(stringResource(R.string.premium_load_failed))
            content.devices.forEachIndexed { index, device ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.premium_device_number, index + 1) +
                if (device.current) " · " + stringResource(R.string.premium_this_device) else "", Modifier.weight(1f))
                    if (!device.current) TextButton(onClick = { removing = device.id }) { Text(stringResource(R.string.premium_remove)) }
                }
            }
            TextButton(onClick = vm::loadDevices) { Text(stringResource(R.string.premium_retry)) }
        }
    }
    removing?.let { id -> AlertDialog(onDismissRequest = { removing = null }, title = { Text(stringResource(R.string.premium_remove)) },
        confirmButton = { TextButton(onClick = { vm.removeDevice(id); removing = null }) { Text(stringResource(R.string.premium_remove)) } },
        dismissButton = { TextButton(onClick = { removing = null }) { Text(stringResource(R.string.premium_cancel)) } }) }
}
