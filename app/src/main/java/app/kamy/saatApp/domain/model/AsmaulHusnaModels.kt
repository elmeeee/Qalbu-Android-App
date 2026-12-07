package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.resolveLocalized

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
    val recommendedCount: Int = 100,
    val meaningByLang: Map<String, String> = emptyMap(),
    val dalilByLang: Map<String, String> = emptyMap(),
    val fadhilahByLang: Map<String, String> = emptyMap()
) {
    fun meaning(language: AppLanguage): String =
        resolveLocalized(language, meaningByLang, meaningId, meaningMs, meaningEn)

    fun dalil(language: AppLanguage): String =
        resolveLocalized(language, dalilByLang, dalilId, dalilMs, dalilEn)

    fun fadhilah(language: AppLanguage): String =
        resolveLocalized(language, fadhilahByLang, fadhilahId, fadhilahMs, fadhilahEn)

    val actualTargetCount: Int
        get() {
            val text = fadhilahId.ifBlank { fadhilahEn }
            val match = Regex("""(\d+)\s*x""", RegexOption.IGNORE_CASE).find(text)
                ?: Regex("""(\d+)\s*kali""", RegexOption.IGNORE_CASE).find(text)
            val parsed = match?.groupValues?.get(1)?.toIntOrNull()
            return if (parsed != null && parsed in 1..10000) parsed else recommendedCount
        }
}
