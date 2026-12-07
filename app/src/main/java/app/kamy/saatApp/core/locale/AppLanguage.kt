package app.kamy.saatApp.core.locale

import androidx.annotation.StringRes
import app.kamy.saatApp.R

enum class AppLanguage(
    val tag: String,
    val apiCode: String,
    @StringRes val labelRes: Int
) {
    ENGLISH("en", "en", R.string.language_english),
    INDONESIAN("id", "id", R.string.language_indonesian),
    MALAY("ms", "ms", R.string.language_malay),
    GERMAN("de", "de", R.string.language_german),
    TURKISH("tr", "tr", R.string.language_turkish),
    FRENCH("fr", "fr", R.string.language_french),
    JAPANESE("ja", "ja", R.string.language_japanese),
    KOREAN("ko", "ko", R.string.language_korean),
    PORTUGUESE("pt", "pt", R.string.language_portuguese);

    /** Language name for AI prompts (English output instruction). */
    val aiPromptLanguage: String
        get() = when (this) {
            ENGLISH -> "English"
            INDONESIAN -> "Indonesian (Bahasa Indonesia)"
            MALAY -> "Malay (Bahasa Melayu)"
            GERMAN -> "German (Deutsch)"
            TURKISH -> "Turkish (Türkçe)"
            FRENCH -> "French (Français)"
            JAPANESE -> "Japanese (日本語)"
            KOREAN -> "Korean (한국어)"
            PORTUGUESE -> "Portuguese (Português)"
        }

    /** Tone hint so AI drafts sound like a real person, not a bot. */
    val aiToneHint: String
        get() = when (this) {
            ENGLISH ->
                "Everyday English — warm, honest, like a note to a close friend. Not preachy or polished."
            INDONESIAN ->
                "Bahasa Indonesia sehari-hari — hangat, jujur, seperti chat WA ke teman dekat. Jangan formal, kaku, atau seperti khutbah."
            MALAY ->
                "Bahasa Melayu harian — mesra, jujur, seperti mesej WA kepada rakan rapat. Jangan formal, kaku, atau seperti khutbah."
            GERMAN ->
                "Alltägliches Deutsch — herzlich, ehrlich, wie eine Nachricht an einen guten Freund. Nicht belehrend."
            TURKISH ->
                "Günlük Türkçe — samimi, içten, yakın bir arkadaşa yazılmış not gibi. Vaaz verir gibi değil."
            FRENCH ->
                "Français courant — chaleureux, sincère, comme un message à un ami proche. Pas moralisateur."
            JAPANESE ->
                "自然な日常の日本語 — 親しい友人へのメッセージのように温かく誠実に。説教くさくしない。"
            KOREAN ->
                "자연스러운 일상 한국어 — 친한 친구에게 보내는 메시지처럼 따뜻하고 진솔하게. 설교조 금지."
            PORTUGUESE ->
                "Português cotidiano — caloroso, sincero, como uma mensagem para um amigo próximo. Sem tom de sermão."
        }

    /** Hard rule: no English leakage when not English. */
    val aiLanguageRule: String
        get() = when (this) {
            ENGLISH -> "Write 100% in English."
            INDONESIAN -> "WAJIB 100% Bahasa Indonesia. Dilarang pakai kata/frasa English (kecuali nama surah/Allah)."
            MALAY -> "WAJIB 100% Bahasa Melayu. Dilarang guna perkataan/frasa English (kecuali nama surah/Allah)."
            GERMAN -> "Schreibe zu 100 % auf Deutsch. Keine englischen Wörter (außer Surah-Namen/Allah)."
            TURKISH -> "%100 Türkçe yaz. İngilizce kelime/ifade kullanma (sure isimleri/Allah hariç)."
            FRENCH -> "Écris 100 % en français. Aucun mot anglais (sauf noms de sourates/Allah)."
            JAPANESE -> "100%日本語で書くこと。英語の単語を混ぜないこと（スーラ名・アッラーを除く）。"
            KOREAN -> "100% 한국어로 작성할 것. 영어 단어 사용 금지(수라 이름/알라 제외)."
            PORTUGUESE -> "Escreva 100% em português. Não misture palavras em inglês (exceto nomes de suratas/Allah)."
        }

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag.equals(tag, ignoreCase = true) } ?: ENGLISH
    }
}
