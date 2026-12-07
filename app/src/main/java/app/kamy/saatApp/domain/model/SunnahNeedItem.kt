package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.resolveLocalized

data class SunnahActionStep(
    val stepNumber: Int,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val descId: String,
    val descMs: String,
    val descEn: String,
    val arabic: String? = null,
    val latin: String? = null,
    val targetCountId: String? = null,
    val targetCountMs: String? = null,
    val targetCountEn: String? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val descByLang: Map<String, String> = emptyMap(),
    val targetCountByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String =
        resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun desc(lang: AppLanguage): String =
        resolveLocalized(lang, descByLang, descId, descMs, descEn)

    fun targetCount(lang: AppLanguage): String? =
        targetCountByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> targetCountMs ?: targetCountId
                AppLanguage.INDONESIAN -> targetCountId
                else -> targetCountEn ?: targetCountId
            }
}

data class SunnahNeedItem(
    val id: String,
    val category: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleMs: String,
    val subtitleEn: String,
    val descriptionId: String,
    val descriptionMs: String,
    val descriptionEn: String,
    val hadithReference: String,
    val dalilArabic: String? = null,
    val dalilLatin: String? = null,
    val dalilTranslationId: String? = null,
    val dalilTranslationMs: String? = null,
    val dalilTranslationEn: String? = null,
    val actionSteps: List<SunnahActionStep> = emptyList(),
    val titleByLang: Map<String, String> = emptyMap(),
    val subtitleByLang: Map<String, String> = emptyMap(),
    val descriptionByLang: Map<String, String> = emptyMap(),
    val dalilTranslationByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String =
        resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun subtitle(lang: AppLanguage): String =
        resolveLocalized(lang, subtitleByLang, subtitleId, subtitleMs, subtitleEn)

    fun description(lang: AppLanguage): String =
        resolveLocalized(lang, descriptionByLang, descriptionId, descriptionMs, descriptionEn)

    fun dalilTranslation(lang: AppLanguage): String? =
        dalilTranslationByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> dalilTranslationMs
                AppLanguage.INDONESIAN -> dalilTranslationId
                else -> dalilTranslationEn
            }
}
