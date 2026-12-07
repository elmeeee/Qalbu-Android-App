package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage

data class AsmaulHusnaItem(
    val number: Int,
    val arabic: String,
    val latin: String,
    val meaningEn: String,
    val meaningId: String,
    val meaningMs: String,
    val dalilEn: String,
    val dalilId: String,
    val dalilMs: String,
    val dalilReference: String,
    val fadhilahEn: String,
    val fadhilahId: String,
    val fadhilahMs: String,
    val recommendedCount: Int = 100
) {
    fun meaning(language: AppLanguage): String = when (language) {
        AppLanguage.MALAY -> meaningMs
        AppLanguage.INDONESIAN -> meaningId
        else -> meaningEn
    }

    fun dalil(language: AppLanguage): String = when (language) {
        AppLanguage.MALAY -> dalilMs
        AppLanguage.INDONESIAN -> dalilId
        else -> dalilEn
    }

    fun fadhilah(language: AppLanguage): String = when (language) {
        AppLanguage.MALAY -> fadhilahMs
        AppLanguage.INDONESIAN -> fadhilahId
        else -> fadhilahEn
    }

    val actualTargetCount: Int
        get() {
            val text = fadhilahId.ifBlank { fadhilahEn }
            val match = Regex("""(\d+)\s*x""", RegexOption.IGNORE_CASE).find(text)
                ?: Regex("""(\d+)\s*kali""", RegexOption.IGNORE_CASE).find(text)
            val parsed = match?.groupValues?.get(1)?.toIntOrNull()
            return if (parsed != null && parsed in 1..10000) parsed else recommendedCount
        }
}
