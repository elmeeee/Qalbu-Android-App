package app.kamy.saatApp.premium

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.domain.model.QuranChapter
import app.kamy.saatApp.domain.model.HifzEntry
import app.kamy.saatApp.domain.model.HifzStatus
import app.kamy.saatApp.domain.model.VerseNote
import app.kamy.saatApp.domain.model.RandomAyahPayload
import app.kamy.saatApp.domain.model.TafsirPayload
import app.kamy.saatApp.infrastructure.audio.AudioPlayerController
import app.kamy.saatApp.infrastructure.audio.AudioQueueItem
import app.kamy.saatApp.infrastructure.preferences.QuranPersonalStore
import app.kamy.saatApp.infrastructure.repository.QuranRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class PremiumContent(
    val chapters: List<QuranChapter> = emptyList(),
    val learning: LearningData = LearningData(),
    val readChapters: Set<Int> = emptySet(),
    val notes: List<VerseNote> = emptyList(),
    val existingHifz: List<HifzEntry> = emptyList(),
    val devices: List<SyncDevice> = emptyList(),
    val verse: RandomAyahPayload? = null,
    val tafsirs: List<TafsirPayload> = emptyList(),
    val verseKey: String = "",
    val loading: Boolean = false,
    val failed: Boolean = false,
    val revision: Int = 0
)

data class DownloadedSurah(val chapter: Int, val reciter: Int, val bytes: Long, val complete: Boolean)

@HiltViewModel
class PremiumViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val quran: QuranRepository,
    private val player: AudioPlayerController
) : ViewModel() {
    private val mutable = MutableStateFlow(PremiumContent())
    val state = mutable.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                mutable.value = mutable.value.copy(chapters = quran.getChapters())
                reload()
            } catch (_: Exception) { mutable.value = mutable.value.copy(failed = true) }
        }
    }

    fun reload() {
        val stored = PremiumLearningStore.read(context)
        val readJuzs = QuranPersonalStore.readJuzs(context)
        val syncedLearning = if (stored.plan != null && !readJuzs.all { it in stored.plan.completedJuz }) {
            val mergedPlan = stored.plan.copy(completedJuz = stored.plan.completedJuz + readJuzs)
            stored.copy(plan = mergedPlan)
        } else {
            stored
        }
        if (syncedLearning !== stored && FirebaseAuth.getInstance().currentUser != null) {
            PremiumLearningStore.update(context) { data ->
                val p = data.plan ?: return@update data
                data.copy(plan = p.copy(completedJuz = p.completedJuz + readJuzs))
            }
        }
        mutable.value = mutable.value.copy(
            learning = syncedLearning,
            readChapters = QuranPersonalStore.readChapters(context),
            notes = QuranPersonalStore.notes(context),
            existingHifz = QuranPersonalStore.hifzEntries(context),
            revision = mutable.value.revision + 1
        )
    }

    fun createPlan(days: Int) {
        if (!PremiumAccess.isActive()) return
        val today = LearningSchedule.todayDay()
        PremiumLearningStore.update(context) {
            it.copy(plan = KhatamPlan(today, LearningSchedule.endDay(today, days), QuranPersonalStore.readJuzs(context)))
        }
        KhatamReminderScheduler.schedule(context)
        reload()
    }

    fun cancelPlan() {
        if (!PremiumAccess.isActive()) return
        PremiumLearningStore.update(context) { it.copy(plan = null) }
        KhatamReminderScheduler.cancel(context)
        reload()
    }

    fun toggleJuz(juz: Int) {
        if (!PremiumAccess.isActive() || juz !in 1..30) return
        var nowCompleted: Boolean? = null
        PremiumLearningStore.update(context) { data ->
            data.copy(plan = data.plan?.let {
                val shouldComplete = juz !in it.completedJuz
                nowCompleted = shouldComplete
                it.copy(completedJuz = if (shouldComplete) it.completedJuz + juz else it.completedJuz - juz)
            })
        }
        nowCompleted?.let { QuranPersonalStore.setJuzRead(context, juz, it) }
        KhatamReminderScheduler.schedule(context)
        reload()
    }

    fun validKey(raw: String): String? {
        val parts = raw.trim().split(':')
        val chapter = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val ayah = parts.getOrNull(1)?.toIntOrNull() ?: return null
        val count = mutable.value.chapters.find { it.id == chapter }?.versesCount ?: return null
        return if (parts.size == 2 && ayah in 1..count) "$chapter:$ayah" else null
    }

    fun addReview(raw: String): Boolean {
        val key = validKey(raw) ?: return false
        if (!PremiumAccess.isActive()) return false
        PremiumLearningStore.update(context) { data ->
            if (data.reviews.any { it.verseKey == key }) data
            else data.copy(reviews = data.reviews + ReviewCard(key, dueDay = LearningSchedule.todayDay()))
        }
        val parts = key.split(':')
        if (QuranPersonalStore.hifzStatus(context, key) == HifzStatus.NONE) {
            QuranPersonalStore.setHifzStatus(context, key, parts[0].toInt(), parts[1].toInt(), HifzStatus.LEARNING)
        }
        reload()
        return true
    }

    fun grade(key: String, remembered: Boolean) {
        if (!PremiumAccess.isActive()) return
        PremiumLearningStore.update(context) { data ->
            data.copy(reviews = data.reviews.map { if (it.verseKey == key) LearningSchedule.review(it, remembered, LearningSchedule.todayDay()) else it })
        }
        val parts = key.split(':')
        if (parts.size == 2) QuranPersonalStore.setHifzStatus(context, key, parts[0].toInt(), parts[1].toInt(),
            if (remembered) app.kamy.saatApp.domain.model.HifzStatus.MEMORIZED else app.kamy.saatApp.domain.model.HifzStatus.NEEDS_REVIEW)
        reload()
    }

    fun removeReview(key: String) {
        if (!PremiumAccess.isActive()) return
        PremiumLearningStore.update(context) { it.copy(reviews = it.reviews.filterNot { card -> card.verseKey == key }) }
        reload()
    }

    fun loadVerse(raw: String, compare: Boolean) {
        val key = validKey(raw) ?: run { mutable.value = mutable.value.copy(failed = true); return }
        viewModelScope.launch {
            mutable.value = mutable.value.copy(loading = true, failed = false, verseKey = key, verse = null, tafsirs = emptyList())
            try {
                val verse = quran.getVerseByKey(key)
                val sources = if (compare) listOf(LocalQuranConfig.TAFSIR_WAJIZ_ID, LocalQuranConfig.TAFSIR_TAHLILI_ID)
                    .mapNotNull { quran.getTafsirByAyah(key, it) } else emptyList()
                if (mutable.value.verseKey == key) mutable.value = mutable.value.copy(loading = false, verse = verse, tafsirs = sources, failed = verse == null)
            } catch (_: Exception) {
                if (mutable.value.verseKey == key) mutable.value = mutable.value.copy(loading = false, failed = true)
            }
        }
    }

    fun saveNote(key: String, text: String) {
        val valid = validKey(key) ?: return
        if (!PremiumAccess.isActive()) return
        val parts = valid.split(':')
        QuranPersonalStore.saveNote(context, valid, parts[0].toInt(), parts[1].toInt(), text.take(10000))
        reload()
    }

    fun note(key: String): String = QuranPersonalStore.noteFor(context, key)?.text.orEmpty()

    fun chapterRange(chapter: Int): Pair<Int, Int>? {
        val chapters = mutable.value.chapters.sortedBy { it.id }
        val current = chapters.find { it.id == chapter } ?: return null
        val count = current.versesCount ?: return null
        val prior = chapters.filter { it.id < chapter }
        if (prior.any { it.versesCount == null }) return null
        return (1 + prior.sumOf { it.versesCount ?: 0 }) to count
    }

    suspend fun downloadedSurahs(): List<DownloadedSurah> = withContext(Dispatchers.IO) {
        val chapters = mutable.value.chapters
        val ranges = chapters.mapNotNull { chapter -> chapterRange(chapter.id)?.let { chapter.id to it } }
        LocalQuranConfig.recitations.flatMap { reciter ->
            val numbers = QuranDownloads.savedNumbers(context, reciter.identifiableId)
            ranges.mapNotNull { (chapter, range) ->
                val files = (range.first until range.first + range.second).mapNotNull(numbers::get)
                if (files.isEmpty()) null else DownloadedSurah(chapter, reciter.identifiableId, files.sum(), files.size == range.second)
            }
        }
    }

    fun playDownload(chapter: Int, reciter: Int) {
        if (!PremiumAccess.isActive()) return
        val range = chapterRange(chapter) ?: return
        if (!QuranDownloads.complete(context, reciter, range.first, range.second)) return
        viewModelScope.launch {
            try {
                val verses = quran.getVersesByChapter(chapter, perPage = range.second, audioRecitationId = reciter).verses
                val items = verses.mapNotNull { verse ->
                    val key = verse.verseKey ?: return@mapNotNull null
                    val url = verse.audio?.url ?: return@mapNotNull null
                    AudioQueueItem(key, verse.resolvedVerseNumber ?: return@mapNotNull null, url, key, chapterNumber = chapter)
                }
                if (items.size != range.second) { mutable.value = mutable.value.copy(failed = true); return@launch }
                val title = mutable.value.chapters.find { it.id == chapter }?.displayComplexName.orEmpty()
                val name = LocalQuranConfig.recitations.find { it.id == reciter }?.displayName.orEmpty()
                player.playSequence(items, title, name, chapterNumber = chapter)
            } catch (_: Exception) { mutable.value = mutable.value.copy(failed = true) }
        }
    }

    fun loadDevices() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val devices = SyncDevices.list(context, uid)
                if (FirebaseAuth.getInstance().currentUser?.uid == uid) mutable.value = mutable.value.copy(devices = devices, failed = false)
            } catch (_: Exception) { mutable.value = mutable.value.copy(failed = true) }
        }
    }

    fun removeDevice(id: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            try { SyncDevices.remove(uid, id); loadDevices() }
            catch (_: Exception) { mutable.value = mutable.value.copy(failed = true) }
        }
    }
}
