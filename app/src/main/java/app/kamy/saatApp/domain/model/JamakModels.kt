package app.kamy.saatApp.domain.model

import androidx.compose.runtime.Immutable
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.resolveLocalized

@Immutable
enum class JamakType(val key: String) {
    JAMAK_TAQDIM_DZUHUR_ASHAR("JAMAK_TAQDIM_DZUHUR_ASHAR"),
    JAMAK_TAKHIR_DZUHUR_ASHAR("JAMAK_TAKHIR_DZUHUR_ASHAR"),
    JAMAK_TAQDIM_MAGHRIB_ISYA("JAMAK_TAQDIM_MAGHRIB_ISYA"),
    JAMAK_TAKHIR_MAGHRIB_ISYA("JAMAK_TAKHIR_MAGHRIB_ISYA"),
    QASHAR_ONLY("QASHAR_ONLY");

    companion object {
        fun fromKey(key: String): JamakType =
            entries.find { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: JAMAK_TAQDIM_DZUHUR_ASHAR
    }
}

@Immutable
data class JamakTypeInfo(
    val type: JamakType,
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
data class JamakDalilItem(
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
    val titleByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap(),
    val referenceByLang: Map<String, String> = emptyMap(),
    val explanationByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)

    fun reference(lang: AppLanguage): String = resolveLocalized(lang, referenceByLang, referenceId, referenceMs, referenceEn)

    fun explanation(lang: AppLanguage): String = resolveLocalized(lang, explanationByLang, explanationId, explanationMs, explanationEn)
}

@Immutable
data class JamakRuleItem(
    val id: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val descId: String,
    val descMs: String,
    val descEn: String,
    val detailId: String,
    val detailMs: String,
    val detailEn: String,
    val dalilRefId: String? = null,
    val dalilRefMs: String? = null,
    val dalilRefEn: String? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val descByLang: Map<String, String> = emptyMap(),
    val detailByLang: Map<String, String> = emptyMap(),
    val dalilRefByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun desc(lang: AppLanguage): String = resolveLocalized(lang, descByLang, descId, descMs, descEn)

    fun detail(lang: AppLanguage): String = resolveLocalized(lang, detailByLang, detailId, detailMs, detailEn)

    fun dalilRef(lang: AppLanguage): String? =
        dalilRefByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> dalilRefMs
                AppLanguage.INDONESIAN -> dalilRefId
                else -> dalilRefEn
            }
}

@Immutable
data class JamakNiatItem(
    val id: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val arabic: String,
    val transliteration: String,
    val translationId: String,
    val translationMs: String,
    val translationEn: String,
    val noteId: String? = null,
    val noteMs: String? = null,
    val noteEn: String? = null,
    val hadithRef: String? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap(),
    val noteByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)

    fun note(lang: AppLanguage): String? =
        noteByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> noteMs
                AppLanguage.INDONESIAN -> noteId
                else -> noteEn
            }
}

@Immutable
data class JamakStepItem(
    val stepNumber: Int,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val descId: String,
    val descMs: String,
    val descEn: String,
    val arabic: String? = null,
    val transliteration: String? = null,
    val translationId: String? = null,
    val translationMs: String? = null,
    val translationEn: String? = null,
    val tipId: String? = null,
    val tipMs: String? = null,
    val tipEn: String? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val descByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap(),
    val tipByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun desc(lang: AppLanguage): String = resolveLocalized(lang, descByLang, descId, descMs, descEn)

    fun translation(lang: AppLanguage): String? =
        translationByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> translationMs
                AppLanguage.INDONESIAN -> translationId
                else -> translationEn
            }

    fun tip(lang: AppLanguage): String? =
        tipByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> tipMs
                AppLanguage.INDONESIAN -> tipId
                else -> tipEn
            }
}

@Immutable
data class JamakGuideData(
    val typeInfos: List<JamakTypeInfo>,
    val dalilList: List<JamakDalilItem>,
    val rules: List<JamakRuleItem>,
    val niatList: List<JamakNiatItem>,
    val stepsMap: Map<JamakType, List<JamakStepItem>>
) {
    fun typeInfo(type: JamakType): JamakTypeInfo? =
        typeInfos.find { it.type == type }
}
