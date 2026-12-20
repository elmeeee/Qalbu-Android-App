package app.kamy.saatApp.infrastructure.widget

internal object PrayerWidgetRefreshPolicy {
    /** Refresh only when the displayed prayer phase or day can change. */
    fun nextBoundary(now: Long, prayerTimes: List<Long>, midnight: Long): Long? {
        if (prayerTimes.isEmpty()) return null
        return (prayerTimes.flatMap { listOf(it, it + 15 * 60_000L, it + 45 * 60_000L) } + midnight)
            .filter { it > now }
            .minOrNull()
    }
}
