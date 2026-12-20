package app.kamy.saatApp.domain.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountDeletionSessionTest {
    @Test fun acceptsRecentAuthenticationAtBoundary() {
        assertTrue(AccountDeletionSession.isRecent(700, 1000))
        assertTrue(AccountDeletionSession.isRecent(1000, 1000))
    }

    @Test fun rejectsExpiredMissingAndFutureAuthentication() {
        assertFalse(AccountDeletionSession.isRecent(699, 1000))
        assertFalse(AccountDeletionSession.isRecent(null, 1000))
        assertFalse(AccountDeletionSession.isRecent(1001, 1000))
        assertFalse(AccountDeletionSession.isRecent(-1, 1000))
    }
}
