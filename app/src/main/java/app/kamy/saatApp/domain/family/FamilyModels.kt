package app.kamy.saatApp.domain.family

import kotlin.random.Random

/**
 * Pure domain models and explicit repository contract for Family Worship Circle.
 * Privacy note: sensitive fields such as menstrual/maternal logs, notes, and location
 * are intentionally excluded from [FamilyMemberSummary].
 */
data class FamilyMemberSummary(
    val memberId: String,
    val displayName: String,
    val prayersCompletedToday: Int,
    val isMorningDhikrDone: Boolean,
    val isEveningDhikrDone: Boolean,
    val isQuranDoneToday: Boolean,
    val streakDays: Int
)

enum class FamilyReminderKind {
    PRAYER,
    MORNING_DHIKR,
    EVENING_DHIKR,
    QURAN
}

data class FamilyGroup(
    val groupId: String,
    val name: String,
    val inviteCode: String,
    val members: List<FamilyMemberSummary>
)

interface FamilyRepository {
    suspend fun getMyFamily(): FamilyGroup?
    suspend fun createFamily(name: String): Result<FamilyGroup>
    suspend fun joinByCode(inviteCode: String): Result<FamilyGroup>
    suspend fun leaveFamily(groupId: String): Result<Unit>
    suspend fun sendGentleReminder(
        groupId: String,
        targetMemberId: String,
        kind: FamilyReminderKind,
        message: String
    ): Result<Unit>
}

object FamilyInviteCodeGenerator {
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generate(length: Int = 6, random: Random = Random.Default): String {
        val safeLen = length.coerceIn(6, 10)
        return buildString(safeLen) {
            repeat(safeLen) {
                append(ALPHABET[random.nextInt(ALPHABET.length)])
            }
        }
    }

    fun normalize(raw: String): String =
        raw.trim().uppercase().filter { it in ALPHABET }

    fun isValid(raw: String): Boolean {
        val normalized = normalize(raw)
        return normalized.length in 6..10
    }
}

object FamilyReminderTemplates {
    fun buildMessage(
        kind: FamilyReminderKind,
        prayerName: String? = null,
        variantIndex: Int = 0
    ): String {
        val idx = (variantIndex and Int.MAX_VALUE) % 3
        return when (kind) {
            FamilyReminderKind.PRAYER -> {
                val p = prayerName?.takeIf { it.isNotBlank() } ?: "wajib"
                when (idx) {
                    0 -> "Sudah masuk waktu $p, yuk salat."
                    1 -> "Jangan lupa salat $p, ya."
                    else -> "Kalau sudah salat $p, jangan lupa dicatat, ya."
                }
            }
            FamilyReminderKind.MORNING_DHIKR -> when (idx) {
                0 -> "Yuk, zikir pagi dulu."
                1 -> "Jangan lupa zikir pagi, ya."
                else -> "Kalau sudah zikir pagi, jangan lupa dicatat, ya."
            }
            FamilyReminderKind.EVENING_DHIKR -> when (idx) {
                0 -> "Yuk, zikir sore dulu."
                1 -> "Jangan lupa zikir sore, ya."
                else -> "Kalau sudah zikir sore, jangan lupa dicatat, ya."
            }
            FamilyReminderKind.QURAN -> when (idx) {
                0 -> "Yuk, baca Qur'an hari ini."
                1 -> "Jangan lupa baca Qur'an, ya."
                else -> "Kalau sudah baca Qur'an, jangan lupa dicatat, ya."
            }
        }
    }
}
