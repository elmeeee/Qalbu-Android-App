package app.kamy.saatApp.domain.family

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FamilyModelsTest {

    @Test
    fun inviteCodeGenerator_generatesReadableNormalizedCode() {
        val code = FamilyInviteCodeGenerator.generate(length = 6, random = Random(42))
        assertEquals(6, code.length)
        assertTrue(FamilyInviteCodeGenerator.isValid(code))
        assertFalse(code.contains('0'))
        assertFalse(code.contains('O'))
        assertFalse(code.contains('1'))
        assertFalse(code.contains('I'))
        assertFalse(FamilyInviteCodeGenerator.isValid("ab12"))
    }

    @Test
    fun reminderTemplates_produceGentleMessages() {
        val prayerMsg = FamilyReminderTemplates.buildMessage(FamilyReminderKind.PRAYER, prayerName = "Subuh", variantIndex = 0)
        assertTrue(prayerMsg.contains("Subuh"))
        val quranMsg = FamilyReminderTemplates.buildMessage(FamilyReminderKind.QURAN, variantIndex = 1)
        assertTrue(quranMsg.contains("Qur'an"))
    }
}
