package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage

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
    val importantNotesEn: String? = null
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> titleMs
        AppLanguage.INDONESIAN -> titleId
        else -> titleEn
    }

    fun desc(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> descMs
        AppLanguage.INDONESIAN -> descId
        else -> descEn
    }

    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> translationMs
        AppLanguage.INDONESIAN -> translationId
        else -> translationEn
    }

    fun importantNotes(lang: AppLanguage): String? = when (lang) {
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
    val translationEn: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> titleMs
        AppLanguage.INDONESIAN -> titleId
        else -> titleEn
    }

    fun subtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> subtitleMs
        AppLanguage.INDONESIAN -> subtitleId
        else -> subtitleEn
    }

    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> translationMs
        AppLanguage.INDONESIAN -> translationId
        else -> translationEn
    }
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
    val hadithRef: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> titleMs
        AppLanguage.INDONESIAN -> titleId
        else -> titleEn
    }

    fun imamPosition(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> imamPositionMs
        AppLanguage.INDONESIAN -> imamPositionId
        else -> imamPositionEn
    }

    fun description(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> descriptionMs
        AppLanguage.INDONESIAN -> descriptionId
        else -> descriptionEn
    }
}

data class JanazahDuaItem(
    val titleId: String,
    val titleMs: String,
    val titleEn: String,
    val arabic: String,
    val latin: String,
    val translationId: String,
    val translationMs: String,
    val translationEn: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> titleMs
        AppLanguage.INDONESIAN -> titleId
        else -> titleEn
    }

    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> translationMs
        AppLanguage.INDONESIAN -> translationId
        else -> translationEn
    }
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
    val afterDuas: List<JanazahDuaItem>
) {
    fun principleDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> principleDescMs
        AppLanguage.INDONESIAN -> principleDescId
        else -> principleDescEn
    }

    fun rewardHadith(lang: AppLanguage): String = when (lang) {
        AppLanguage.MALAY -> rewardHadithMs
        AppLanguage.INDONESIAN -> rewardHadithId
        else -> rewardHadithEn
    }

    fun pillars(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.MALAY -> pillarsMs
        AppLanguage.INDONESIAN -> pillarsId
        else -> pillarsEn
    }

    fun conditions(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.MALAY -> conditionsMs
        AppLanguage.INDONESIAN -> conditionsId
        else -> conditionsEn
    }
}
