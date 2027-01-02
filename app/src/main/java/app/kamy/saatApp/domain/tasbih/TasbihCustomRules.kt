package app.kamy.saatApp.domain.tasbih

enum class TasbihAmbientMode(val id: String, val displayName: String, val description: String) {
    NONE("none", "Tanpa", "Hening fokus zikir"),
    TENANG("tenang", "Tenang", "Pad hangat lembut (tanpa vokal)"),
    TEDUH("teduh", "Teduh", "Harmoni mayor menenangkan"),
    SYAHDU("syahdu", "Syahdu", "Harmoni minor dalam & teduh")
    ;

    companion object {
        fun fromId(id: String?): TasbihAmbientMode =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

data class CustomDhikr(
    val id: String,
    val latin: String,
    val arabic: String = "",
    val meaning: String = "",
    val target: Int = 33
)

object TasbihCustomRules {
    const val MIN_TARGET = 1
    const val MAX_TARGET = 9999
    val defaultTargets: List<Int> = listOf(33, 99, 100)

    fun parseAndValidateTarget(raw: String): Int? {
        val trimmed = raw.trim()
        val value = trimmed.toIntOrNull() ?: return null
        return value.takeIf { it in MIN_TARGET..MAX_TARGET }
    }

    fun normalizeCustomTargets(existing: List<Int>): List<Int> =
        existing.filter { it in MIN_TARGET..MAX_TARGET && it !in defaultTargets }
            .distinct()
            .sorted()

    fun validateCustomDhikr(
        latin: String,
        arabic: String,
        meaning: String,
        target: Int,
        existingId: String? = null,
        idFactory: () -> String = { "custom_${System.currentTimeMillis()}" }
    ): CustomDhikr? {
        val cleanLatin = latin.trim()
        if (cleanLatin.isEmpty()) return null
        val safeTarget = target.coerceIn(MIN_TARGET, MAX_TARGET)
        return CustomDhikr(
            id = existingId ?: idFactory(),
            latin = cleanLatin,
            arabic = arabic.trim(),
            meaning = meaning.trim(),
            target = safeTarget
        )
    }

    fun chordFrequenciesHz(mode: TasbihAmbientMode): DoubleArray = when (mode) {
        TasbihAmbientMode.NONE -> doubleArrayOf()
        // Warm A2–E3–A3 drone
        TasbihAmbientMode.TENANG -> doubleArrayOf(110.0, 164.81, 220.0)
        // Soft Cmaj9 pad (C3–G3–B3–D4)
        TasbihAmbientMode.TEDUH -> doubleArrayOf(130.81, 196.0, 246.94, 293.66)
        // Calm Dm7 pad (D3–A3–C4–F4)
        TasbihAmbientMode.SYAHDU -> doubleArrayOf(146.83, 220.0, 261.63, 349.23)
    }

    fun clampAmbientVolume(volume: Float): Float =
        if (volume.isNaN()) 0f else volume.coerceIn(0f, 1f)
}
