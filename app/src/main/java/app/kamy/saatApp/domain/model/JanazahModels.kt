package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.resolveLocalized

data class JanazahTakbirStep(
    val takbirNumber: Int,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val descId: String,
    val descMs: String,
    val descEn: String,
    val arabic: String,
    val latin: String,
    val translationId: String,
    val translationMs: String,
    val translationEn: String,
    val importantNotesId: String? = null,
    val importantNotesMs: String? = null,
    val importantNotesEn: String? = null,
    val titleByLang: Map<String, String> = emptyMap(),
    val descByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap(),
    val importantNotesByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun desc(lang: AppLanguage): String = resolveLocalized(lang, descByLang, descId, descMs, descEn)

    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)

    fun importantNotes(lang: AppLanguage): String? =
        importantNotesByLang[lang.tag]?.takeIf { it.isNotBlank() }
            ?: when (lang) {
                AppLanguage.MALAY -> importantNotesMs
                AppLanguage.INDONESIAN -> importantNotesId
                else -> importantNotesEn
            }
}

data class JanazahNiatItem(
    val id: String,
    val category: String,
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleMs: String,
    val subtitleEn: String,
    val arabic: String,
    val latin: String,
    val translationId: String,
    val translationMs: String,
    val translationEn: String,
    val titleByLang: Map<String, String> = emptyMap(),
    val subtitleByLang: Map<String, String> = emptyMap(),
    val translationByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun subtitle(lang: AppLanguage): String = resolveLocalized(lang, subtitleByLang, subtitleId, subtitleMs, subtitleEn)

    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)
}

data class JanazahPositionGuide(
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val imamPositionId: String,
    val imamPositionMs: String,
    val imamPositionEn: String,
    val descriptionId: String,
    val descriptionMs: String,
    val descriptionEn: String,
    val hadithRef: String,
    val titleByLang: Map<String, String> = emptyMap(),
    val imamPositionByLang: Map<String, String> = emptyMap(),
    val descriptionByLang: Map<String, String> = emptyMap()
) {
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun imamPosition(lang: AppLanguage): String = resolveLocalized(lang, imamPositionByLang, imamPositionId, imamPositionMs, imamPositionEn)

    fun description(lang: AppLanguage): String = resolveLocalized(lang, descriptionByLang, descriptionId, descriptionMs, descriptionEn)
}

data class JanazahDuaItem(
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
    fun title(lang: AppLanguage): String = resolveLocalized(lang, titleByLang, titleId, titleMs, titleEn)

    fun translation(lang: AppLanguage): String = resolveLocalized(lang, translationByLang, translationId, translationMs, translationEn)
}

data class JanazahGuide(
    val principleDescId: String,
    val principleDescMs: String,
    val principleDescEn: String,
    val rewardHadithId: String,
    val rewardHadithMs: String,
    val rewardHadithEn: String,
    val pillarsId: List<String>,
    val pillarsMs: List<String>,
    val pillarsEn: List<String>,
    val conditionsId: List<String>,
    val conditionsMs: List<String>,
    val conditionsEn: List<String>,
    val takbirSteps: List<JanazahTakbirStep>,
    val niatList: List<JanazahNiatItem>,
    val positionGuides: List<JanazahPositionGuide>,
    val afterDuas: List<JanazahDuaItem>,
    val principleDescByLang: Map<String, String> = emptyMap(),
    val rewardHadithByLang: Map<String, String> = emptyMap(),
    val pillarsByLang: Map<String, List<String>> = emptyMap(),
    val conditionsByLang: Map<String, List<String>> = emptyMap()
) {
    fun principleDesc(lang: AppLanguage): String = resolveLocalized(lang, principleDescByLang, principleDescId, principleDescMs, principleDescEn)

    fun rewardHadith(lang: AppLanguage): String = resolveLocalized(lang, rewardHadithByLang, rewardHadithId, rewardHadithMs, rewardHadithEn)

    fun pillars(lang: AppLanguage): List<String> =
        pillarsByLang[lang.tag]?.takeIf { it.isNotEmpty() }
            ?: when (lang) {
                AppLanguage.MALAY -> pillarsMs
                AppLanguage.INDONESIAN -> pillarsId
                else -> pillarsEn
            }

    fun conditions(lang: AppLanguage): List<String> =
        conditionsByLang[lang.tag]?.takeIf { it.isNotEmpty() }
            ?: when (lang) {
                AppLanguage.MALAY -> conditionsMs
                AppLanguage.INDONESIAN -> conditionsId
                else -> conditionsEn
            }
}
