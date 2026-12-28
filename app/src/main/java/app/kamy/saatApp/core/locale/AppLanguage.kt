package app.kamy.saatApp.core.locale

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import app.kamy.saatApp.R

enum class AppLanguage(
    val tag: String,
    val apiCode: String,
    @StringRes val labelRes: Int,
    @DrawableRes val flagRes: Int,
    val shortLabel: String
) {
    ENGLISH("en", "en", R.string.language_english, R.drawable.ic_flag_en, "English"),
    INDONESIAN("id", "id", R.string.language_indonesian, R.drawable.ic_flag_id, "Indonesia"),
    MALAY("ms", "ms", R.string.language_malay, R.drawable.ic_flag_ms, "Melayu");

    val aiPromptLanguage: String
        get() = when (this) {
            ENGLISH -> "English"
            INDONESIAN -> "Indonesian (Bahasa Indonesia)"
            MALAY -> "Malay (Bahasa Melayu)"
        }

    val aiToneHint: String
        get() = when (this) {
            ENGLISH -> "Everyday English — warm, honest, like a note to a close friend. Not preachy or polished."
            INDONESIAN -> "Bahasa Indonesia sehari-hari — hangat, jujur, seperti chat WA ke teman dekat. Jangan formal, kaku, atau seperti khutbah."
            MALAY -> "Bahasa Melayu harian — mesra, jujur, seperti mesej WA kepada rakan rapat. Jangan formal, kaku, atau seperti khutbah."
        }

    val aiLanguageRule: String
        get() = when (this) {
            ENGLISH -> "Write 100% in English."
            INDONESIAN -> "WAJIB 100% Bahasa Indonesia. Dilarang pakai kata/frasa English (kecuali nama surah/Allah)."
            MALAY -> "WAJIB 100% Bahasa Melayu. Dilarang guna perkataan/frasa English (kecuali nama surah/Allah)."
        }

    companion object {
        fun fromTag(tag: String?): AppLanguage {
            val language = tag?.trim()?.lowercase()?.substringBefore('-')?.substringBefore('_')
            return when (language) {
                "id", "in" -> INDONESIAN
                "ms" -> MALAY
                else -> ENGLISH
            }
        }
    }
}
