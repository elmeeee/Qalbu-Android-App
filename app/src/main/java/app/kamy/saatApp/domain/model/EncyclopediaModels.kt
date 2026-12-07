package app.kamy.saatApp.domain.model

import androidx.annotation.StringRes
import app.kamy.saatApp.R
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.resolveLocalized

enum class EncyclopediaCategory(
    val id: String,
    @StringRes val labelRes: Int,
    val iconRes: Int
) {
    ALL("all", R.string.encyclopedia_cat_all, R.drawable.ic_encyclopedia_custom),
    PROPHETS("prophets", R.string.encyclopedia_cat_prophets, R.drawable.ic_faraidh_people),
    COMPANIONS("companions", R.string.encyclopedia_cat_companions, R.drawable.ic_faraidh_people),
    FIQH("fiqh", R.string.encyclopedia_cat_fiqh, R.drawable.ic_faraidh_terms),
    GLOSSARY("glossary", R.string.encyclopedia_cat_glossary, R.drawable.ic_dua);

    companion object {
        fun fromId(id: String): EncyclopediaCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: ALL
    }
}

data class QuranReference(
    val surahNumber: Int,
    val surahName: String,
    val surahNameEn: String = "",
    val surahNameMs: String = "",
    val ayahRange: String,
    val verseTextAr: String = "",
    val verseTextLatin: String = "",
    val verseTextLatinEn: String = "",
    val verseTextTranslation: String = "",
    val verseTextTranslationEn: String = "",
    val verseTextTranslationMs: String = "",
    val surahNameByLang: Map<String, String> = emptyMap(),
    val verseTranslationByLang: Map<String, String> = emptyMap()
) {
    fun localizedSurahName(language: AppLanguage): String =
        resolveLocalized(language, surahNameByLang, surahName, surahNameMs, surahNameEn)

    fun localizedVerseLatin(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> verseTextLatinEn.ifBlank { verseTextLatin }
        else -> verseTextLatin
    }

    fun localizedVerseTranslation(language: AppLanguage): String =
        resolveLocalized(language, verseTranslationByLang, verseTextTranslation, verseTextTranslationMs, verseTextTranslationEn)
}

data class EncyclopediaTopic(
    val id: String,
    val categoryId: String,
    val title: String,
    val titleEn: String = "",
    val titleMs: String = "",
    val subtitle: String,
    val subtitleEn: String = "",
    val subtitleMs: String = "",
    val icon: String,
    val readTimeMinutes: Int,
    val summary: String,
    val summaryEn: String = "",
    val summaryMs: String = "",
    val content: String,
    val contentEn: String = "",
    val contentMs: String = "",
    val quranReferences: List<QuranReference> = emptyList(),
    val titleByLang: Map<String, String> = emptyMap(),
    val subtitleByLang: Map<String, String> = emptyMap(),
    val summaryByLang: Map<String, String> = emptyMap(),
    val contentByLang: Map<String, String> = emptyMap()
) {
    fun localizedTitle(language: AppLanguage): String =
        resolveLocalized(language, titleByLang, title, titleMs, titleEn)

    fun localizedSubtitle(language: AppLanguage): String =
        resolveLocalized(language, subtitleByLang, subtitle, subtitleMs, subtitleEn)

    fun localizedSummary(language: AppLanguage): String =
        resolveLocalized(language, summaryByLang, summary, summaryMs, summaryEn)

    fun localizedContent(language: AppLanguage): String =
        resolveLocalized(language, contentByLang, content, contentMs, contentEn)
}

data class GlossaryTerm(
    val id: String,
    val term: String,
    val termAr: String,
    val definition: String,
    val definitionEn: String = "",
    val definitionMs: String = "",
    val definitionByLang: Map<String, String> = emptyMap()
) {
    fun localizedDefinition(language: AppLanguage): String =
        resolveLocalized(language, definitionByLang, definition, definitionMs, definitionEn)
}
