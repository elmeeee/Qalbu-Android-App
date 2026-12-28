package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.config.LocalQuranConfig
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ContentLocalizationTest {
    @Test fun blankTranslationUsesAvailableFallback() {
        val text = FlexibleTranslationData("default", mapOf("de" to "", "en" to "English"))
        assertEquals("English", text.resolve(AppLanguage.MALAY))
    }

    @Test fun notesAcceptLegacyStringsAndLocalizedMaps() {
        val json = Json { ignoreUnknownKeys = true }
        val legacy = json.decodeFromString<DoaItem>("""{"notes":"Catatan","fawaid":"Sumber"}""")
        val localized = json.decodeFromString<DoaItem>("""{"notes":{"id":"Catatan","ms":"Nota"}}""")
        assertEquals("Catatan", legacy.notes)
        assertEquals("Sumber", legacy.fawaid)
        assertEquals("Nota", localized.notesData?.resolve(AppLanguage.MALAY))
    }

    @Test fun unsupportedSavedTranslationsUseEnglish() {
        for (id in 5..10) {
            assertEquals(LocalQuranConfig.TRANSLATION_ENGLISH, LocalQuranConfig.normalizeTranslationId(id))
        }
    }
}
