package app.kamy.saatApp.core.config

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.domain.model.QuranTranslation
import app.kamy.saatApp.domain.model.RecitationPayload
import app.kamy.saatApp.domain.model.RecitationTranslatedName
import app.kamy.saatApp.domain.model.TranslatedSubName

object LocalQuranConfig {
    const val TRANSLATION_INDONESIAN = 1
    const val TRANSLATION_ENGLISH = 2
    const val TRANSLATION_MALAY = 3

    const val DEFAULT_TRANSLATION_ID = TRANSLATION_INDONESIAN

    const val RECITATION_ALAFASY = 1
    const val RECITATION_SHAATREE = 2
    const val RECITATION_MUAIQLY = 3
    const val RECITATION_HUSARY = 4

    const val DEFAULT_RECITATION_ID = RECITATION_ALAFASY

    const val TAFSIR_WAJIZ_ID = "wajiz"
    const val TAFSIR_TAHLILI_ID = "tahlili"
    const val TAFSIR_JALALAYN_ID = "jalalayn"
    const val TAFSIR_RESOURCE_ID = TAFSIR_WAJIZ_ID

    const val MUROTTAL_CDN = "https://cdn.islamic.network/quran/audio/128"

    val translations: List<QuranTranslation> = listOf(
        QuranTranslation(
            id = TRANSLATION_INDONESIAN,
            name = "Indonesian",
            authorName = "Kementerian Agama RI",
            slug = "id",
            languageName = "indonesian",
            translatedName = TranslatedSubName("Indonesian", "indonesian")
        ),
        QuranTranslation(
            id = TRANSLATION_ENGLISH,
            name = "Sahih International",
            authorName = "Sahih International",
            slug = "en",
            languageName = "english",
            translatedName = TranslatedSubName("Sahih International", "english")
        ),
        QuranTranslation(
            id = TRANSLATION_MALAY,
            name = "Malay",
            authorName = "DBP",
            slug = "my",
            languageName = "malay",
            translatedName = TranslatedSubName("Malay", "malay")
        )
    )

    val recitations: List<RecitationPayload> = listOf(
        recitation(RECITATION_ALAFASY,  "Mishary Rashid Alafasy",    "alafasy"),
        recitation(RECITATION_SHAATREE, "Abu Bakr Ash-Shaatree",     "shaatree"),
        recitation(RECITATION_MUAIQLY,  "Maher Al-Muaiqly",         "mahermuaiqly"),
        recitation(RECITATION_HUSARY,   "Mahmoud Khalil Al-Husary",  "husarymujawwad"),
    )

    private fun recitation(id: Int, name: String, slug: String) = RecitationPayload(
        id = id,
        reciterName = slug,
        translatedName = RecitationTranslatedName(name)
    )

    fun reciterSlug(recitationId: Int): String =
        recitations.firstOrNull { it.identifiableId == recitationId }?.reciterName ?: "alafasy"

    @androidx.annotation.DrawableRes
    fun reciterAvatar(recitationId: Int): Int = when (recitationId) {
        RECITATION_ALAFASY -> app.kamy.saatApp.R.drawable.reciter_alafasy
        RECITATION_SHAATREE -> app.kamy.saatApp.R.drawable.reciter_shaatree
        RECITATION_MUAIQLY -> app.kamy.saatApp.R.drawable.reciter_muaiqly
        RECITATION_HUSARY -> app.kamy.saatApp.R.drawable.reciter_husary
        else -> app.kamy.saatApp.R.drawable.reciter_alafasy
    }

    @androidx.annotation.DrawableRes
    fun reciterAvatarByNameOrUrl(reciterName: String, url: String? = null): Int? {
        val nameKey = reciterName.trim().lowercase()
        val urlKey = url.orEmpty().lowercase()
        val match = recitations.firstOrNull { payload ->
            val slug = payload.reciterName.orEmpty().lowercase()
            val display = payload.displayName.lowercase()
            (nameKey.isNotEmpty() && (nameKey == display || nameKey.contains(display) || display.contains(nameKey) || (slug.isNotEmpty() && nameKey.contains(slug)))) ||
                (slug.isNotEmpty() && urlKey.contains("/ar.$slug/"))
        }
        return match?.let { reciterAvatar(it.identifiableId) }
    }

    @androidx.annotation.StringRes
    fun reciterSubtitleRes(recitationId: Int): Int? = when (recitationId) {
        RECITATION_ALAFASY -> app.kamy.saatApp.R.string.reciter_subtitle_alafasy
        RECITATION_SHAATREE -> app.kamy.saatApp.R.string.reciter_subtitle_shaatree
        RECITATION_MUAIQLY -> app.kamy.saatApp.R.string.reciter_subtitle_muaiqly
        RECITATION_HUSARY -> app.kamy.saatApp.R.string.reciter_subtitle_husary
        else -> null
    }

    @androidx.annotation.DrawableRes
    fun translationAvatar(translationId: Int): Int = when (normalizeTranslationId(translationId)) {
        TRANSLATION_INDONESIAN -> app.kamy.saatApp.R.drawable.kemenag
        TRANSLATION_ENGLISH -> app.kamy.saatApp.R.drawable.sahih_international
        TRANSLATION_MALAY -> app.kamy.saatApp.R.drawable.dbp
        else -> app.kamy.saatApp.R.drawable.kemenag
    }

    /** Map legacy QF translation IDs saved in prefs to local IDs. */
    fun normalizeTranslationId(savedId: Int): Int = when (savedId) {
        TRANSLATION_INDONESIAN,
        TRANSLATION_ENGLISH,
        TRANSLATION_MALAY -> savedId
        4 -> TRANSLATION_INDONESIAN
        22, 33 -> TRANSLATION_INDONESIAN
        39 -> TRANSLATION_MALAY
        5, 6, 7, 8, 9, 10, 20, 84, 131 -> TRANSLATION_ENGLISH
        else -> DEFAULT_TRANSLATION_ID
    }

    fun normalizeRecitationId(savedId: Int): Int =
        if (recitations.any { it.identifiableId == savedId }) savedId else DEFAULT_RECITATION_ID

    fun murottalUrl(recitationId: Int, globalAyahNumber: Int): String {
        val slug = reciterSlug(recitationId)
        return "$MUROTTAL_CDN/ar.$slug/$globalAyahNumber.mp3"
    }

    fun pickTransliteration(
        translationId: Int,
        transliterationId: String?,
        transliterationEn: String?
    ): String? {
        val text = when (translationId) {
            TRANSLATION_INDONESIAN, TRANSLATION_MALAY -> transliterationId ?: transliterationEn
            else -> transliterationEn ?: transliterationId
        }
        return text?.trim()?.takeIf { it.isNotBlank() }
    }

    fun transliterationUsesHtml(translationId: Int): Boolean =
        translationId != TRANSLATION_INDONESIAN && translationId != TRANSLATION_MALAY

    fun translationForAppLanguage(language: AppLanguage): QuranTranslation =
        when (language) {
            AppLanguage.ENGLISH -> translations.first { it.id == TRANSLATION_ENGLISH }
            AppLanguage.MALAY -> translations.first { it.id == TRANSLATION_MALAY }
            AppLanguage.INDONESIAN -> translations.first { it.id == TRANSLATION_INDONESIAN }
        }

    fun appLanguageForTranslationId(translationId: Int): AppLanguage? =
        when (normalizeTranslationId(translationId)) {
            TRANSLATION_ENGLISH -> AppLanguage.ENGLISH
            TRANSLATION_MALAY -> AppLanguage.MALAY
            TRANSLATION_INDONESIAN -> AppLanguage.INDONESIAN
            else -> null
        }

    fun translationDisplayLabel(translation: QuranTranslation): String =
        translation.authorName.ifBlank { translation.name }

    fun supportsTafsir(translationId: Int): Boolean = true
}
