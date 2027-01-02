package app.kamy.saatApp.domain.tasbih

import kotlin.math.abs

enum class TasbihTheme(val id: String, val displayName: String, val subtitle: String) {
    NEBULA_GLASS("nebula_glass", "Nebula Kaca", "Bola galaksi 2.5D bercahaya"),
    EMERALD_GOLD("emerald_gold", "Zamrud Emas", "Giok zamrud khas Sāat"),
    PASTEL_2D("pastel_2d", "Ilustrasi 2D", "Pastel bersih & kontras")
    ;

    companion object {
        fun fromId(id: String?): TasbihTheme =
            entries.firstOrNull { it.id == id } ?: NEBULA_GLASS
    }
}

enum class TasbihSkyMood(val label: String) {
    SUBUH("Subuh"),
    DZUHUR("Dzuhur"),
    ASHAR("Ashar"),
    MAGHRIB("Maghrib"),
    ISYA("Isya")
}

data class BeadSlotMetrics(
    val normalizedX: Float,
    val normalizedY: Float,
    val scale: Float,
    val alpha: Float,
    val rotationDegrees: Float,
    val isCenter: Boolean
)

/**
 * Pure geometry and progression rules for the curved 2.5D tasbih track.
 */
object TasbihGeometry {

    const val HALF_VISIBLE_SLOTS = 3

    fun skyMoodForHour(hour24: Int): TasbihSkyMood = when (hour24.mod(24)) {
        in 4..5 -> TasbihSkyMood.SUBUH
        in 6..14 -> TasbihSkyMood.DZUHUR
        in 15..17 -> TasbihSkyMood.ASHAR
        18 -> TasbihSkyMood.MAGHRIB
        else -> TasbihSkyMood.ISYA
    }

    /**
     * Computes curved arc placement for a bead at [slotOffset] relative to center (`0f`).
     * Negative values sit on the left, positive values on the right.
     */
    fun beadMetrics(slotOffset: Float): BeadSlotMetrics {
        val u = (slotOffset / (HALF_VISIBLE_SLOTS.toFloat() + 0.35f)).coerceIn(-1.2f, 1.2f)
        val absU = abs(u).coerceIn(0f, 1.2f)
        // Smooth U-shaped curve: lowest at center (y = 0f), rises gently toward edges (y = -1f)
        val normalizedY = -(u * u)
        val scale = (1.12f - 0.38f * absU).coerceIn(0.62f, 1.12f)
        val alpha = when {
            absU <= 0.72f -> 1f
            absU >= 1.12f -> 0f
            else -> (1f - (absU - 0.72f) / 0.40f).coerceIn(0f, 1f)
        }
        val rotationDegrees = slotOffset * 18f
        return BeadSlotMetrics(
            normalizedX = u,
            normalizedY = normalizedY,
            scale = scale,
            alpha = alpha,
            rotationDegrees = rotationDegrees,
            isCenter = abs(slotOffset) < 0.35f
        )
    }

    fun cycleNumber(count: Int, target: Int): Int {
        val safeTarget = target.coerceAtLeast(1)
        return if (count <= 0) 1 else ((count - 1) / safeTarget) + 1
    }

    fun cycleProgress(count: Int, target: Int): Float {
        val safeTarget = target.coerceAtLeast(1)
        if (count <= 0) return 0f
        val remainder = count % safeTarget
        return if (remainder == 0) 1f else (remainder.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    }

    fun isImamBead(beadGlobalIndex: Int, target: Int): Boolean {
        val safeTarget = target.coerceAtLeast(1)
        return beadGlobalIndex > 0 && beadGlobalIndex % safeTarget == 0
    }

    fun isDarkBackdrop(mood: TasbihSkyMood): Boolean =
        mood == TasbihSkyMood.SUBUH || mood == TasbihSkyMood.MAGHRIB || mood == TasbihSkyMood.ISYA
}
