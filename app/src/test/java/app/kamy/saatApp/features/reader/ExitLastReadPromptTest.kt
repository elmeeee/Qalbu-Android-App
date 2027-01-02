package app.kamy.saatApp.features.reader

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExitLastReadPromptTest {

    @Test
    fun shouldPromptLastReadOnExit_checksPreferenceValidityAndDuplicateVerse() {
        assertTrue(shouldPromptLastReadOnExit(askEnabled = true, chapterNumber = 2, verseNumber = 255, alreadyMarkedSameVerse = false))
        assertFalse(shouldPromptLastReadOnExit(askEnabled = false, chapterNumber = 2, verseNumber = 255, alreadyMarkedSameVerse = false))
        assertFalse(shouldPromptLastReadOnExit(askEnabled = true, chapterNumber = 0, verseNumber = 1, alreadyMarkedSameVerse = false))
        assertFalse(shouldPromptLastReadOnExit(askEnabled = true, chapterNumber = 2, verseNumber = 255, alreadyMarkedSameVerse = true))
    }
}
