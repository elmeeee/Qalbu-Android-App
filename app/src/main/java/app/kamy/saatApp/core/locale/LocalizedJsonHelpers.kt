package app.kamy.saatApp.core.locale

import org.json.JSONObject

private val ALL_LANG_SUFFIXES = listOf(
    "en" to "En",
    "id" to "Id",
    "ms" to "Ms",
    "de" to "De",
    "tr" to "Tr",
    "fr" to "Fr",
    "ja" to "Ja",
    "ko" to "Ko",
    "pt" to "Pt"
)

/**
 * Extracts all language-suffixed fields (e.g. `titleEn`, `titleId`, `titleDe`, ...)
 * from a [JSONObject] into a lowercase-tag map (`"en" -> ...`, `"de" -> ...`).
 */
fun JSONObject.localizedMap(prefix: String): Map<String, String> {
    val result = mutableMapOf<String, String>()
    for ((tag, suffix) in ALL_LANG_SUFFIXES) {
        val value = optString("$prefix$suffix")
        if (value.isNotBlank()) {
            result[tag] = value
        }
    }
    val explicit = optJSONObject("${prefix}ByLang")
    if (explicit != null) {
        for ((tag, _) in ALL_LANG_SUFFIXES) {
            val value = explicit.optString(tag).takeIf { it.isNotBlank() }
            if (value != null) result[tag] = value
        }
    }
    return result
}

/**
 * Extracts all language entries from a nested `{"id": "...", "en": "...", "de": "..."}` [JSONObject].
 */
fun JSONObject?.nestedLangMap(): Map<String, String> {
    if (this == null) return emptyMap()
    val result = mutableMapOf<String, String>()
    val keys = keys()
    while (keys.hasNext()) {
        val key = keys.next()
        val value = optString(key)
        if (value.isNotBlank()) {
            result[key.lowercase()] = value
        }
    }
    return result
}

/**
 * Resolves a localized string for [language], preferring [byLang] for all 9 supported languages
 * and falling back cleanly to explicit [id]/[ms]/[en] fields.
 */
fun resolveLocalized(
    language: AppLanguage,
    byLang: Map<String, String>,
    id: String = "",
    ms: String = "",
    en: String = ""
): String {
    byLang[language.tag]?.takeIf { it.isNotBlank() }?.let { return it }
    return when (language) {
        AppLanguage.INDONESIAN -> id.ifBlank { en.ifBlank { ms } }
        AppLanguage.MALAY -> ms.ifBlank { id.ifBlank { en } }
        else -> en.ifBlank { id.ifBlank { ms } }
    }
}
