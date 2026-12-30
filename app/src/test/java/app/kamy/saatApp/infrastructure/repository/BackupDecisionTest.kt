package app.kamy.saatApp.infrastructure.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupDecisionTest {
    @Test fun newCloudReceivesDeviceData() {
        assertEquals(BackupDecision.Action.PUSH, BackupDecision.choose("local", null, null))
    }

    @Test fun unchangedDeviceRestoresCloud() {
        assertEquals(BackupDecision.Action.PULL, BackupDecision.choose("old", "new", "old"))
        assertEquals(BackupDecision.Action.PULL, BackupDecision.choose("{}", "new", null))
    }

    @Test fun unchangedCloudReceivesDeviceChanges() {
        assertEquals(BackupDecision.Action.PUSH, BackupDecision.choose("new", "old", "old"))
    }

    @Test fun concurrentChangesRequireChoice() {
        assertEquals(BackupDecision.Action.CONFLICT, BackupDecision.choose("device", "cloud", "old"))
        assertEquals(BackupDecision.Action.CONFLICT, BackupDecision.choose("device", "cloud", null))
        assertEquals(BackupDecision.Action.PUSH, BackupDecision.choose("device", "cloud", "old", AdditionalCloudSync.Resolution.DEVICE))
        assertEquals(BackupDecision.Action.PULL, BackupDecision.choose("device", "cloud", "old", AdditionalCloudSync.Resolution.CLOUD))
    }

    @Test fun identicalCopiesNeedNoWrite() {
        assertEquals(BackupDecision.Action.SAME, BackupDecision.choose("same", "same", "old"))
    }
}
