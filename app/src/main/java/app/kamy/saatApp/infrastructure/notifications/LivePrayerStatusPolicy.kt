package app.kamy.saatApp.infrastructure.notifications

internal object LivePrayerStatusPolicy {
    const val ARRIVED_WINDOW = 15 * 60_000L
    const val FINISHED_WINDOW = 45 * 60_000L

    enum class Phase { UPCOMING, ARRIVED, FINISHED, UNAVAILABLE }

    data class Status(
        val phase: Phase,
        val current: PrayerNotificationItem?,
        val next: PrayerNotificationItem?
    )

    fun resolve(prayers: List<PrayerNotificationItem>, now: Long): Status {
        val current = prayers.filter { it.fireAtMillis <= now }.maxByOrNull { it.fireAtMillis }
        val next = prayers.filter { it.fireAtMillis > now }.minByOrNull { it.fireAtMillis }
        val age = current?.let { now - it.fireAtMillis }
        val phase = when {
            age != null && age < ARRIVED_WINDOW -> Phase.ARRIVED
            age != null && age < FINISHED_WINDOW -> Phase.FINISHED
            next != null -> Phase.UPCOMING
            else -> Phase.UNAVAILABLE
        }
        return Status(phase, current, next)
    }
}
