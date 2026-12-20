package app.kamy.saatApp.domain.model

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.domain.quran.QuranTranslationCorrections
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContentLocalizationTest {
    @Test fun blankTranslationUsesAvailableFallback() {
        val text = FlexibleTranslationData("default", mapOf("de" to "", "en" to "English"))
        assertEquals("English", text.resolve(AppLanguage.GERMAN))
    }

    @Test fun notesAcceptLegacyStringsAndLocalizedMaps() {
        val json = Json { ignoreUnknownKeys = true }
        val legacy = json.decodeFromString<DoaItem>("""{"notes":"Catatan","fawaid":"Sumber"}""")
        val localized = json.decodeFromString<DoaItem>("""{"notes":{"id":"Catatan","de":"Notiz"}}""")
        assertEquals("Catatan", legacy.notes)
        assertEquals("Sumber", legacy.fawaid)
        assertEquals("Notiz", localized.notesData?.resolve(AppLanguage.GERMAN))
    }

    @Test fun correctionOnlyAppliesToItsExactVerseAndLanguage() {
        assertNull(QuranTranslationCorrections.missingText(LocalQuranConfig.TRANSLATION_ENGLISH, 40, 81))
        assertNull(QuranTranslationCorrections.missingText(LocalQuranConfig.TRANSLATION_KOREAN, 40, 80))
        assertEquals(true, QuranTranslationCorrections.missingText(LocalQuranConfig.TRANSLATION_KOREAN, 40, 81)?.isNotBlank())
    }
}
