package app.kamy.saatApp.domain.model

import androidx.compose.runtime.Immutable
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.resolveLocalized
import app.kamy.saatApp.features.personaljourney.JourneyKind

@Immutable
enum class WorshipRuleStatus {
    ALLOWED,
    CONCESSION,
    MAKEUP,
    PAUSED,
    DIFFERING;

    companion object {
        fun fromKey(raw: String): WorshipRuleStatus =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: DIFFERING
    }
}

@Immutable
data class WorshipRuleSummaryItem(
    val id: String,
    val icon: String,
    val status: WorshipRuleStatus,
    val labelId: String,
    val labelMs: String,
    val labelEn: String,
    val summaryId: String,
    val summaryMs: String,
    val summaryEn: String,
    val labelByLang: Map<String, String> = emptyMap(),
    val summaryByLang: Map<String, String> = emptyMap()
) {
    fun label(lang: AppLanguage): String = resolveLocalized(lang, labelByLang, labelId, labelMs, labelEn)
    fun summary(lang: AppLanguage): String = resolveLocalized(lang, summaryByLang, summaryId, summaryMs, summaryEn)
}

@Immutable
data class WorshipQuickActionItem(
    val id: String,
    val route: String,
    val icon: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleMs: String,
    val subtitleEn: String,
    val titleByLang: Map<String, String> = emptyMap(),
    val subtitleByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)
    fun subtitle(lang: AppLanguage): String = resolveLocalized(lang, subtitleByLang, subtitleId, subtitleMs, subtitleEn)
}

@Immutable
data class WorshipTopicDalil(
    val arabic: String,
    val transliteration: String = "",
    val translationId: String = "",
    val translationMs: String = "",
    val translationEn: String = "",
    val referenceId: String = "",
    val referenceMs: String = "",
    val referenceEn: String = "",
    val quranChapter: Int? = null,
    val quranAyah: Int? = null,
    val translationByLang: Map<String, String> = emptyMap(),
    val referenceByLang: Map<String, String> = emptyMap()
) {
    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)
    fun reference(lang: AppLanguage): String = resolveLocalized(lang, referenceByLang, referenceId, referenceMs, referenceEn)
    val hasQuranLink: Boolean get() = (quranChapter ?: 0) in 1..114 && (quranAyah ?: 0) >= 1
}

@Immutable
data class WorshipTopicItem(
    val id: String,
    val icon: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val summaryId: String,
    val summaryMs: String,
    val summaryEn: String,
    val bulletsId: List<String>,
    val bulletsMs: List<String>,
    val bulletsEn: List<String>,
    val noteId: String = "",
    val noteMs: String = "",
    val noteEn: String = "",
    val dalil: WorshipTopicDalil? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val summaryByLang: Map<String, String> = emptyMap(),
    val noteByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)
    fun summary(lang: AppLanguage): String = resolveLocalized(lang, summaryByLang, summaryId, summaryMs, summaryEn)
    fun note(lang: AppLanguage): String = resolveLocalized(lang, noteByLang, noteId, noteMs, noteEn)
    fun bullets(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.MALAY -> bulletsMs.ifEmpty { bulletsId.ifEmpty { bulletsEn } }
        AppLanguage.INDONESIAN -> bulletsId.ifEmpty { bulletsEn.ifEmpty { bulletsMs } }
        else -> bulletsEn.ifEmpty { bulletsId.ifEmpty { bulletsMs } }
    }
}

@Immutable
data class WorshipDalilItem(
    val id: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val arabic: String,
    val transliteration: String,
    val translationId: String,
    val translationMs: String,
    val translationEn: String,
    val referenceId: String,
    val referenceMs: String,
    val referenceEn: String,
    val explanationId: String,
    val explanationMs: String,
    val explanationEn: String,
    val quranChapter: Int? = null,
    val quranAyah: Int? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap(),
    val referenceByLang: Map<String, String> = emptyMap(),
    val explanationByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)
    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)
    fun reference(lang: AppLanguage): String = resolveLocalized(lang, referenceByLang, referenceId, referenceMs, referenceEn)
    fun explanation(lang: AppLanguage): String = resolveLocalized(lang, explanationByLang, explanationId, explanationMs, explanationEn)
    val hasQuranLink: Boolean get() = (quranChapter ?: 0) in 1..114 && (quranAyah ?: 0) >= 1
}

@Immutable
data class WorshipDuaItem(
    val id: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val arabic: String,
    val transliteration: String,
    val translationId: String,
    val translationMs: String,
    val translationEn: String,
    val noteId: String = "",
    val noteMs: String = "",
    val noteEn: String = "",
    val reference: String = "",
    val quranChapter: Int? = null,
    val quranAyah: Int? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap(),
    val noteByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)
    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)
    fun note(lang: AppLanguage): String = resolveLocalized(lang, noteByLang, noteId, noteMs, noteEn)
    val hasQuranLink: Boolean get() = (quranChapter ?: 0) in 1..114 && (quranAyah ?: 0) >= 1
}

@Immutable
data class WorshipFaqItem(
    val id: String,
    val questionId: String,
    val questionMs: String,
    val questionEn: String,
    val answerId: String,
    val answerMs: String,
    val answerEn: String,
    val questionByLang: Map<String, String> = emptyMap(),
    val answerByLang: Map<String, String> = emptyMap()
) {
    fun question(lang: AppLanguage): String = resolveLocalized(lang, questionByLang, questionId, questionMs, questionEn)
    fun answer(lang: AppLanguage): String = resolveLocalized(lang, answerByLang, answerId, answerMs, answerEn)
}

@Immutable
data class WorshipChecklistItem(
    val id: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val titleByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)
}

@Immutable
data class WomenGuideContent(
    val kind: JourneyKind,
    val heroBadgeId: String,
    val heroBadgeMs: String,
    val heroBadgeEn: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleMs: String,
    val subtitleEn: String,
    val encouragementId: String,
    val encouragementMs: String,
    val encouragementEn: String,
    val disclaimerId: String,
    val disclaimerMs: String,
    val disclaimerEn: String,
    val overview: List<WorshipRuleSummaryItem>,
    val quickActions: List<WorshipQuickActionItem>,
    val topics: List<WorshipTopicItem>,
    val dalilList: List<WorshipDalilItem>,
    val duas: List<WorshipDuaItem>,
    val faqs: List<WorshipFaqItem>,
    val checklist: List<WorshipChecklistItem>,
    val heroBadgeByLang: Map<String, String> = emptyMap(),
    val titleByLang: Map<String, String> = emptyMap(),
    val subtitleByLang: Map<String, String> = emptyMap(),
    val encouragementByLang: Map<String, String> = emptyMap(),
    val disclaimerByLang: Map<String, String> = emptyMap()
) {
    fun heroBadge(lang: AppLanguage): String = resolveLocalized(lang, heroBadgeByLang, heroBadgeId, heroBadgeMs, heroBadgeEn)
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)
    fun subtitle(lang: AppLanguage): String = resolveLocalized(lang, subtitleByLang, subtitleId, subtitleMs, subtitleEn)
    fun encouragement(lang: AppLanguage): String = resolveLocalized(lang, encouragementByLang, encouragementId, encouragementMs, encouragementEn)
    fun disclaimer(lang: AppLanguage): String = resolveLocalized(lang, disclaimerByLang, disclaimerId, disclaimerMs, disclaimerEn)
}

@Immutable
data class WomenWorshipGuideCatalog(
    val version: Int,
    val guides: Map<JourneyKind, WomenGuideContent>
) {
    fun guide(kind: JourneyKind): WomenGuideContent? = guides[kind]
}
