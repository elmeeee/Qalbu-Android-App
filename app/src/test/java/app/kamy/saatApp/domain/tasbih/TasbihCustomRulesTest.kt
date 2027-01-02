package app.kamy.saatApp.domain.tasbih

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihCustomRulesTest {

    @Test
    fun parseAndValidateTarget_acceptsRangeAndRejectsInvalid() {
        assertEquals(33, TasbihCustomRules.parseAndValidateTarget("33"))
        assertEquals(1, TasbihCustomRules.parseAndValidateTarget(" 1 "))
        assertEquals(9999, TasbihCustomRules.parseAndValidateTarget("9999"))
        assertNull(TasbihCustomRules.parseAndValidateTarget("0"))
        assertNull(TasbihCustomRules.parseAndValidateTarget("10000"))
        assertNull(TasbihCustomRules.parseAndValidateTarget("abc"))
    }

    @Test
    fun normalizeCustomTargets_filtersDefaultsDuplicatesAndSorts() {
        val result = TasbihCustomRules.normalizeCustomTargets(listOf(33, 50, 7, 50, 99, 10000, 12))
        assertEquals(listOf(7, 12, 50), result)
    }

    @Test
    fun validateCustomDhikr_requiresLatinAndClampsTarget() {
        assertNull(TasbihCustomRules.validateCustomDhikr("   ", "س", "m", 33))
        val created = TasbihCustomRules.validateCustomDhikr(
            latin = "  Laa ilaaha illaa anta  ",
            arabic = " لَا إِلٰهَ إِلَّا أَنْتَ ",
            meaning = " Tiada tuhan selain Engkau ",
            target = 50000,
            idFactory = { "custom_1" }
        )
        assertNotNull(created)
        assertEquals("custom_1", created?.id)
        assertEquals("Laa ilaaha illaa anta", created?.latin)
        assertEquals(9999, created?.target)
    }

    @Test
    fun chordFrequenciesHz_returnsEmptyForNoneAndNonEmptyForPads() {
        assertTrue(TasbihCustomRules.chordFrequenciesHz(TasbihAmbientMode.NONE).isEmpty())
        assertTrue(TasbihCustomRules.chordFrequenciesHz(TasbihAmbientMode.TENANG).size >= 3)
        assertTrue(TasbihCustomRules.chordFrequenciesHz(TasbihAmbientMode.TEDUH).size >= 3)
        assertTrue(TasbihCustomRules.chordFrequenciesHz(TasbihAmbientMode.SYAHDU).size >= 3)
    }
}
