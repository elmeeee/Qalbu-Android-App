package app.kamy.saatApp.shared.localization

enum class SharedLanguage(val code: String, val displayName: String) {
    INDONESIAN("id", "Bahasa Indonesia"),
    MALAY("ms", "Bahasa Melayu"),
    ENGLISH("en", "English"),
    GERMAN("de", "Deutsch"),
    TURKISH("tr", "Türkçe"),
    FRENCH("fr", "Français"),
    JAPANESE("ja", "日本語"),
    KOREAN("ko", "한국어"),
    PORTUGUESE("pt", "Português");

    companion object {
        fun fromCode(code: String): SharedLanguage = when (code.lowercase()) {
            "id", "in", "indonesia", "indonesian" -> INDONESIAN
            "ms", "my", "melayu", "malay" -> MALAY
            "de", "german", "deutsch" -> GERMAN
            "tr", "turkish", "türkçe" -> TURKISH
            "fr", "french", "français" -> FRENCH
            "ja", "jp", "japanese" -> JAPANESE
            "ko", "kr", "korean" -> KOREAN
            "pt", "portuguese", "português" -> PORTUGUESE
            else -> ENGLISH
        }
    }
}
