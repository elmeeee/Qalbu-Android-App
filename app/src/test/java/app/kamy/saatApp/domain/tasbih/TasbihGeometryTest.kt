package app.kamy.saatApp.domain.tasbih

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihGeometryTest {

    @Test
    fun beadMetrics_peaksScaleAtCenter_andFadesAtEdges() {
        val center = TasbihGeometry.beadMetrics(0f)
        val side = TasbihGeometry.beadMetrics(2f)
        val outer = TasbihGeometry.beadMetrics(4f)

        assertTrue(center.isCenter)
        assertEquals(0f, center.normalizedY, 0.0001f)
        assertTrue(center.scale > side.scale)
        assertTrue(side.normalizedY < 0f)
        assertEquals(1f, center.alpha, 0.0001f)
        assertEquals(0f, outer.alpha, 0.0001f)
    }

    @Test
    fun skyMoodForHour_mapsAllPrayerWindows() {
        assertEquals(TasbihSkyMood.SUBUH, TasbihGeometry.skyMoodForHour(5))
        assertEquals(TasbihSkyMood.DZUHUR, TasbihGeometry.skyMoodForHour(12))
        assertEquals(TasbihSkyMood.ASHAR, TasbihGeometry.skyMoodForHour(16))
        assertEquals(TasbihSkyMood.MAGHRIB, TasbihGeometry.skyMoodForHour(18))
        assertEquals(TasbihSkyMood.ISYA, TasbihGeometry.skyMoodForHour(21))
    }

    @Test
    fun cycleAndImamRules_handleBoundariesAccurately() {
        assertEquals(1, TasbihGeometry.cycleNumber(0, 33))
        assertEquals(1, TasbihGeometry.cycleNumber(33, 33))
        assertEquals(2, TasbihGeometry.cycleNumber(34, 33))
        assertEquals(1f, TasbihGeometry.cycleProgress(33, 33), 0.0001f)
        assertEquals(0f, TasbihGeometry.cycleProgress(0, 33), 0.0001f)
        assertFalse(TasbihGeometry.isImamBead(0, 33))
        assertTrue(TasbihGeometry.isImamBead(33, 33))
        assertFalse(TasbihGeometry.isImamBead(34, 33))
    }
}
