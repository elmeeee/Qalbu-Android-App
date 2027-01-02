package app.kamy.saatApp.domain.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AmbienceMixRulesTest {

    @Test
    fun withLayerVolume_addsClampsAndRemovesNearZero() {
        var state = LofiAmbienceState()
        state = AmbienceMixRules.withLayerVolume(state, LofiAmbienceLayer.RAIN, 1.5f)
        assertEquals(1f, state.volumeOf(LofiAmbienceLayer.RAIN), 0.0001f)
        assertEquals(1, state.activeLayerCount)

        state = AmbienceMixRules.withLayerVolume(state, LofiAmbienceLayer.RAIN, 0.005f)
        assertFalse(state.hasActiveLayers)
        assertNull(state.activePresetId)
    }

    @Test
    fun applyPreset_setsVolumesAndPresetId_andClearAllResets() {
        val preset = AmbienceMixRules.presets.first()
        val applied = AmbienceMixRules.applyPreset(preset)
        assertEquals(preset.id, applied.activePresetId)
        assertEquals(preset.volumes.size, applied.activeLayerCount)

        val cleared = AmbienceMixRules.clearAll()
        assertFalse(cleared.hasActiveLayers)
    }

    @Test
    fun shouldRunAudio_requiresMurottalPlayingActiveLayersAndPositiveFade() {
        val active = AmbienceMixRules.applyPreset(AmbienceMixRules.presets.first())
        assertTrue(AmbienceMixRules.shouldRunAudio(active, isMurottalPlaying = true, masterFade = 0.5f))
        assertFalse(AmbienceMixRules.shouldRunAudio(active, isMurottalPlaying = false, masterFade = 1f))
        assertFalse(AmbienceMixRules.shouldRunAudio(LofiAmbienceState(), isMurottalPlaying = true, masterFade = 1f))
        assertFalse(AmbienceMixRules.shouldRunAudio(active, isMurottalPlaying = true, masterFade = 0f))
    }

    @Test
    fun softClip_preventsHardClippingWhenLayersSum() {
        val loud = AmbienceMixRules.softClip(2.5)
        assertTrue(loud > 0.8 && loud < 1.3)
        assertEquals(0.0, AmbienceMixRules.softClip(0.0), 0.0001)
    }
}
