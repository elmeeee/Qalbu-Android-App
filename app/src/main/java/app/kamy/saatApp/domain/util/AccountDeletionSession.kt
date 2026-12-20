package app.kamy.saatApp.domain.util

/** Conservative freshness check before starting account deletion. */
internal object AccountDeletionSession {
    fun isRecent(authTimeSeconds: Long?, nowSeconds: Long): Boolean {
        if (authTimeSeconds == null || authTimeSeconds < 0 || authTimeSeconds > nowSeconds) return false
        return nowSeconds - authTimeSeconds <= 300
    }
}
