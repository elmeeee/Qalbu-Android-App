package app.kamy.saatApp.infrastructure.preferences

import android.content.Context
import app.kamy.saatApp.domain.adhan.AdhanDecisionEngine
import app.kamy.saatApp.domain.adhan.AdhanVoice
import app.kamy.saatApp.domain.adhan.FajrAdhanVoice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdhanPreferencesStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _selectedVoice = MutableStateFlow(currentVoice())
    val selectedVoice: StateFlow<AdhanVoice> = _selectedVoice.asStateFlow()

    private val _selectedFajrVoice = MutableStateFlow(currentFajrVoice())
    val selectedFajrVoice: StateFlow<FajrAdhanVoice> = _selectedFajrVoice.asStateFlow()

    private val _followDeviceVolume = MutableStateFlow(isFollowDeviceVolume())
    val followDeviceVolume: StateFlow<Boolean> = _followDeviceVolume.asStateFlow()

    private val _customVolumeFraction = MutableStateFlow(customVolumeFraction())
    val customVolumeFraction: StateFlow<Float> = _customVolumeFraction.asStateFlow()

    private val _quietOnSilentRinger = MutableStateFlow(isQuietOnSilentRinger())
    val quietOnSilentRinger: StateFlow<Boolean> = _quietOnSilentRinger.asStateFlow()

    private val _quietOnFridayJumuah = MutableStateFlow(isQuietOnFridayJumuah())
    val quietOnFridayJumuah: StateFlow<Boolean> = _quietOnFridayJumuah.asStateFlow()

    fun currentVoice(): AdhanVoice = AdhanVoice.fromId(prefs.getString(KEY_VOICE_ID, null))
    fun currentFajrVoice(): FajrAdhanVoice = FajrAdhanVoice.fromId(prefs.getString(KEY_FAJR_VOICE_ID, null))
    fun isFollowDeviceVolume(): Boolean = prefs.getBoolean(KEY_FOLLOW_DEVICE_VOLUME, true)
    fun customVolumeFraction(): Float = prefs.getFloat(
        KEY_CUSTOM_VOLUME_FRACTION,
        AdhanDecisionEngine.DEFAULT_CUSTOM_VOLUME
    ).coerceIn(AdhanDecisionEngine.MIN_CUSTOM_VOLUME, 1.0f)
    fun isQuietOnSilentRinger(): Boolean = prefs.getBoolean(KEY_QUIET_ON_SILENT_RINGER, true)
    fun isQuietOnFridayJumuah(): Boolean = prefs.getBoolean(KEY_QUIET_ON_FRIDAY_JUMUAH, false)

    fun setVoice(voice: AdhanVoice) {
        prefs.edit().putString(KEY_VOICE_ID, voice.id).apply()
        _selectedVoice.value = voice
    }

    fun setFajrVoice(voice: FajrAdhanVoice) {
        prefs.edit().putString(KEY_FAJR_VOICE_ID, voice.id).apply()
        _selectedFajrVoice.value = voice
    }

    fun setFollowDeviceVolume(follow: Boolean) {
        prefs.edit().putBoolean(KEY_FOLLOW_DEVICE_VOLUME, follow).apply()
        _followDeviceVolume.value = follow
    }

    fun setCustomVolumeFraction(fraction: Float) {
        val clamped = fraction.coerceIn(AdhanDecisionEngine.MIN_CUSTOM_VOLUME, 1.0f)
        prefs.edit().putFloat(KEY_CUSTOM_VOLUME_FRACTION, clamped).apply()
        _customVolumeFraction.value = clamped
    }

    fun setQuietOnSilentRinger(quiet: Boolean) {
        prefs.edit().putBoolean(KEY_QUIET_ON_SILENT_RINGER, quiet).apply()
        _quietOnSilentRinger.value = quiet
    }

    fun setQuietOnFridayJumuah(quiet: Boolean) {
        prefs.edit().putBoolean(KEY_QUIET_ON_FRIDAY_JUMUAH, quiet).apply()
        _quietOnFridayJumuah.value = quiet
    }

    companion object {
        private const val PREFS_NAME = "saat_adhan_prefs"
        private const val KEY_VOICE_ID = "selectedAdhanVoiceId"
        private const val KEY_FAJR_VOICE_ID = "selectedFajrAdhanVoiceId"
        private const val KEY_FOLLOW_DEVICE_VOLUME = "followDeviceVolume"
        private const val KEY_CUSTOM_VOLUME_FRACTION = "customVolumeFraction"
        private const val KEY_QUIET_ON_SILENT_RINGER = "quietOnSilentRinger"
        private const val KEY_QUIET_ON_FRIDAY_JUMUAH = "quietOnFridayJumuah"

        fun from(context: Context): AdhanPreferencesStoreBase =
            AdhanPreferencesStoreBase(
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            )
    }
}

class AdhanPreferencesStoreBase(private val prefs: android.content.SharedPreferences) {
    fun currentVoice(): AdhanVoice = AdhanVoice.fromId(prefs.getString(KEY_VOICE_ID, null))
    fun currentFajrVoice(): FajrAdhanVoice = FajrAdhanVoice.fromId(prefs.getString(KEY_FAJR_VOICE_ID, null))
    fun isFollowDeviceVolume(): Boolean = prefs.getBoolean(KEY_FOLLOW_DEVICE_VOLUME, true)
    fun customVolumeFraction(): Float? =
        if (isFollowDeviceVolume()) null
        else prefs.getFloat(KEY_CUSTOM_VOLUME_FRACTION, AdhanDecisionEngine.DEFAULT_CUSTOM_VOLUME)
            .coerceIn(AdhanDecisionEngine.MIN_CUSTOM_VOLUME, 1.0f)
    fun isQuietOnSilentRinger(): Boolean = prefs.getBoolean(KEY_QUIET_ON_SILENT_RINGER, true)
    fun isQuietOnFridayJumuah(): Boolean = prefs.getBoolean(KEY_QUIET_ON_FRIDAY_JUMUAH, false)

    companion object {
        private const val KEY_VOICE_ID = "selectedAdhanVoiceId"
        private const val KEY_FAJR_VOICE_ID = "selectedFajrAdhanVoiceId"
        private const val KEY_FOLLOW_DEVICE_VOLUME = "followDeviceVolume"
        private const val KEY_CUSTOM_VOLUME_FRACTION = "customVolumeFraction"
        private const val KEY_QUIET_ON_SILENT_RINGER = "quietOnSilentRinger"
        private const val KEY_QUIET_ON_FRIDAY_JUMUAH = "quietOnFridayJumuah"
    }
}

