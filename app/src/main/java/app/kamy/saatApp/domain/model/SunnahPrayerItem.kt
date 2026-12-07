package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.resolveLocalized

data class NiatItem(
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val arabic: String,
    val latin: String,
    val translationId: String,
    val translationMs: String,
    val translationEn: String,
    val titleByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String =
        resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun translation(lang: AppLanguage): String =
        resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)
}

data class PrayerStepItem(
    val stepNumber: Int,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val descId: String,
    val descMs: String,
    val descEn: String,
    val arabic: String? = null,
    val latin: String? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val descByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String =
        resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun desc(lang: AppLanguage): String =
        resolveLocalized(lang, descByLang, descId, descMs, descEn)
}

data class SunnahPrayerItem(
    val id: String,
    val category: String, // HARIAN, MALAM, KEBUTUHAN, JENAZAH, SPECIAL
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val summaryId: String,
    val summaryMs: String,
    val summaryEn: String,
    val waktuId: String,
    val waktuMs: String,
    val waktuEn: String,
    val rakaatInfoId: String,
    val rakaatInfoMs: String,
    val rakaatInfoEn: String,
    val fadhilahId: String,
    val fadhilahMs: String,
    val fadhilahEn: String,
    val dalilHadithId: String? = null,
    val dalilHadithMs: String? = null,
    val dalilHadithEn: String? = null,
    val hadithReference: String? = null,
    val recommendedSurahsId: String? = null,
    val recommendedSurahsMs: String? = null,
    val recommendedSurahsEn: String? = null,
    val niatList: List<NiatItem>,
    val steps: List<PrayerStepItem>,
    val doaArabic: String? = null,
    val doaLatin: String? = null,
    val doaTranslationId: String? = null,
    val doaTranslationMs: String? = null,
    val doaTranslationEn: String? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val summaryByLang: Map<String, String> = emptyMap(),
    val waktuByLang: Map<String, String> = emptyMap(),
    val rakaatInfoByLang: Map<String, String> = emptyMap(),
    val fadhilahByLang: Map<String, String> = emptyMap(),
    val dalilHadithByLang: Map<String, String> = emptyMap(),
    val recommendedSurahsByLang: Map<String, String> = emptyMap(),
    val doaTranslationByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String =
        resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun summary(lang: AppLanguage): String =
        resolveLocalized(lang, summaryByLang, summaryId, summaryMs, summaryEn)

    fun waktu(lang: AppLanguage): String =
        resolveLocalized(lang, waktuByLang, waktuId, waktuMs, waktuEn)

    fun rakaatInfo(lang: AppLanguage): String =
        resolveLocalized(lang, rakaatInfoByLang, rakaatInfoId, rakaatInfoMs, rakaatInfoEn)

    fun fadhilah(lang: AppLanguage): String =
        resolveLocalized(lang, fadhilahByLang, fadhilahId, fadhilahMs, fadhilahEn)

    fun dalilHadith(lang: AppLanguage): String? =
        dalilHadithByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> dalilHadithMs
                AppLanguage.INDONESIAN -> dalilHadithId
                else -> dalilHadithEn
            }

    fun recommendedSurahs(lang: AppLanguage): String? =
        recommendedSurahsByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> recommendedSurahsMs
                AppLanguage.INDONESIAN -> recommendedSurahsId
                else -> recommendedSurahsEn
            }

    fun doaTranslation(lang: AppLanguage): String? =
        doaTranslationByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> doaTranslationMs
                AppLanguage.INDONESIAN -> doaTranslationId
                else -> doaTranslationEn
            }
}
