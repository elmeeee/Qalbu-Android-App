package app.kamy.saatApp.infrastructure.repository

/** Three-way comparison of the device, cloud and last synchronized snapshot. */
internal object BackupDecision {
    enum class Action { PUSH, PULL, SAME, CONFLICT }

    fun choose(
        local: String,
        remote: String?,
        base: String?,
        resolution: AdditionalCloudSync.Resolution? = null
    ): Action = when {
        remote == null -> Action.PUSH
        remote == local -> Action.SAME
        base == local -> Action.PULL
        base != null && base == remote -> Action.PUSH
        base == null && local == "{}" -> Action.PULL
        resolution == AdditionalCloudSync.Resolution.DEVICE -> Action.PUSH
        resolution == AdditionalCloudSync.Resolution.CLOUD -> Action.PULL
        else -> Action.CONFLICT
    }
}
