package app.kamy.saatApp.premium

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Serializable
data class KhatamPlan(
    val startDay: Long,
    val endDay: Long,
    val completedJuz: Set<Int> = emptySet()
)

@Serializable
data class ReviewCard(
    val verseKey: String,
    val intervalDays: Int = 0,
    val dueDay: Long = 0
)

@Serializable
data class LearningData(
    val plan: KhatamPlan? = null,
    val reviews: List<ReviewCard> = emptyList(),
    val updatedAt: Long = 0
)

object LearningSchedule {
    /** Allocate remaining whole juz across the remaining calendar days, including today. */
    fun today(plan: KhatamPlan, day: Long): List<Int> {
        if (day < plan.startDay || plan.completedJuz.size >= 30) return emptyList()
        val remaining = (1..30).filterNot { it in plan.completedJuz }
        val days = (plan.endDay - day + 1).coerceAtLeast(1)
        val count = ((remaining.size + days - 1) / days).toInt().coerceIn(1, remaining.size)
        return remaining.take(count)
    }

    fun review(card: ReviewCard, remembered: Boolean, day: Long): ReviewCard {
        val interval = if (!remembered) 0 else when (card.intervalDays) {
            0 -> 1
            1 -> 3
            3 -> 7
            else -> (card.intervalDays * 2).coerceAtMost(60)
        }
        return card.copy(intervalDays = interval, dueDay = day + interval)
    }

    fun endDay(start: Long, days: Int): Long = start + days.coerceIn(1, 365) - 1
    fun todayDay(): Long = LocalDate.now().toEpochDay()
}

object PremiumLearningStore {
    const val PREFS = "saat_premium_learning"
    private val json = Json { ignoreUnknownKeys = true }
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun key(): String = FirebaseAuth.getInstance().currentUser?.uid?.let { "data_$it" } ?: "signed_out"

    fun read(context: Context): LearningData = decode(prefs(context).getString(key(), null))
    fun encode(data: LearningData): String = json.encodeToString(data)
    fun decode(value: String?): LearningData = value?.let {
        runCatching { json.decodeFromString<LearningData>(it) }.getOrNull()
    } ?: LearningData()

    @Synchronized
    fun update(context: Context, transform: (LearningData) -> LearningData) {
        val storageKey = key()
        check(storageKey != "signed_out")
        val next = transform(decode(prefs(context).getString(storageKey, null))).copy(updatedAt = System.currentTimeMillis())
        prefs(context).edit().putString(storageKey, encode(next)).apply()
    }

    @Synchronized
    fun restore(context: Context, uid: String, incoming: LearningData) {
        if (FirebaseAuth.getInstance().currentUser?.uid != uid) return
        val storageKey = "data_" + uid
        if (incoming.updatedAt > decode(prefs(context).getString(storageKey, null)).updatedAt) {
            prefs(context).edit().putString(storageKey, encode(incoming)).apply()
        }
    }

    fun clear(context: Context) { prefs(context).edit().clear().apply() }

    fun clearUser(context: Context, uid: String) {
        prefs(context).edit().remove("data_" + uid).apply()
    }
}
