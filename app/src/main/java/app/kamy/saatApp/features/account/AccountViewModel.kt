package app.kamy.saatApp.features.account

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kamy.saatApp.domain.adhan.AdhanVoice
import app.kamy.saatApp.domain.adhan.AdhanVoiceCatalog
import app.kamy.saatApp.domain.adhan.FajrAdhanVoice
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.domain.model.QuranTranslation
import app.kamy.saatApp.domain.model.QuranReadingStyle
import app.kamy.saatApp.domain.model.PrayerType
import app.kamy.saatApp.domain.prayer.PrayerCalculationMethod
import app.kamy.saatApp.domain.prayer.PrayerMethodOption
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.infrastructure.audio.AdhanPreviewPlayer
import app.kamy.saatApp.core.error.AppError
import app.kamy.saatApp.core.error.AppErrorKind
import app.kamy.saatApp.core.error.toAppError
import app.kamy.saatApp.infrastructure.notifications.DailyVerseNotificationScheduler
import app.kamy.saatApp.infrastructure.notifications.PrayerNotificationCoordinator
import app.kamy.saatApp.infrastructure.notifications.PrayerScheduleRefresher
import app.kamy.saatApp.infrastructure.preferences.AdhanPreferencesStore
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import app.kamy.saatApp.infrastructure.preferences.DailyVerseNotificationStore
import app.kamy.saatApp.infrastructure.preferences.PrayerCalculationStore
import app.kamy.saatApp.infrastructure.preferences.PrayerNotificationPreferencesStore
import app.kamy.saatApp.infrastructure.preferences.TranslationPreferencesStore
import app.kamy.saatApp.infrastructure.preferences.ThemePreferencesStore
import app.kamy.saatApp.infrastructure.preferences.SurahReminder
import app.kamy.saatApp.infrastructure.preferences.SurahReminderStore
import app.kamy.saatApp.domain.share.VerseShareTextComposer
import app.kamy.saatApp.infrastructure.widget.WidgetCoordinator
import app.kamy.saatApp.infrastructure.repository.AlAdhanRepository
import app.kamy.saatApp.infrastructure.repository.QuranRepository
import app.kamy.saatApp.infrastructure.repository.AdditionalCloudSync
import app.kamy.saatApp.domain.model.AuthUser
import app.kamy.saatApp.domain.repository.AuthRepository
import app.kamy.saatApp.domain.repository.UserDataSyncRepository
import app.kamy.saatApp.domain.repository.SyncStatus
import app.kamy.saatApp.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class EmailAuthMode { LOGIN, REGISTER, FORGOT_PASSWORD }

data class AccountUiState(
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val showFontScaleSheet: Boolean = false,
    val showTranslatorSheet: Boolean = false,
    val showPrayerSheet: Boolean = false,
    val showNotifTimeSheet: Boolean = false,
    val translations: List<QuranTranslation> = emptyList(),
    val translationsLoading: Boolean = false,
    val translationsError: AppError? = null,
    val translatorQuery: String = "",
    val selectedTranslationId: Int = 0,
    val selectedTranslationName: String = "",
    val fontScale: Float = 1.0f,
    val readingStyle: QuranReadingStyle = QuranReadingStyle.PAGER,
    val showReadingStyleSheet: Boolean = false,
    val showTranslation: Boolean = true,
    val showTransliteration: Boolean = false,
    val prayerMethod: PrayerCalculationMethod = PrayerCalculationMethod.defaultMethod,
    val prayerMethods: List<PrayerMethodOption> = emptyList(),
    val prayerMethodsLoading: Boolean = false,
    val prayerMethodsError: AppError? = null,
    val dailyVerseEnabled: Boolean = true,
    val reminderHour: Int = DailyVerseNotificationStore.DEFAULT_HOUR,
    val reminderMinute: Int = DailyVerseNotificationStore.DEFAULT_MINUTE,
    val reminderTimeLabel: String = "",
    val dailyVerseDays: Set<Int> = (1..7).toSet(),
    val fajrNotificationEnabled: Boolean = true,
    val dhuhrNotificationEnabled: Boolean = true,
    val asrNotificationEnabled: Boolean = true,
    val maghribNotificationEnabled: Boolean = true,
    val ishaNotificationEnabled: Boolean = true,
    val imsakEnabled: Boolean = true,
    val midnightEnabled: Boolean = true,
    val firstThirdEnabled: Boolean = true,
    val tahajudEnabled: Boolean = false,
    val tahajudHour: Int = 3,
    val tahajudMinute: Int = 30,
    val tahajudTimeLabel: String = "03:30",
    val tahajudDays: Set<Int> = (1..7).toSet(),
    val yasinReminderEnabled: Boolean = true,
    val kahfReminderEnabled: Boolean = true,
    val importantDaysReminderEnabled: Boolean = true,
    val adhanSoundEnabled: Boolean = true,
    val monThuFastReminderEnabled: Boolean = true,
    val quranReminderEnabled: Boolean = true,
    val dhuhaReminderEnabled: Boolean = false,
    val dhuhaHour: Int = 8,
    val dhuhaMinute: Int = 30,
    val dhuhaTimeLabel: String = "08:30",
    val dhuhaDays: Set<Int> = (1..7).toSet(),
    val liveCountdownEnabled: Boolean = true,
    val showAdhanSheet: Boolean = false,
    val showLanguageSheet: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val appTheme: app.kamy.saatApp.infrastructure.preferences.AppThemeColor = app.kamy.saatApp.infrastructure.preferences.AppThemeColor.EMERALD,
    val surahReminders: List<SurahReminder> = emptyList(),
    val showSurahRemindersSheet: Boolean = false,
    val showThemeSheet: Boolean = false,
    val prayerMadhab: app.kamy.saatApp.domain.prayer.PrayerMadhab = app.kamy.saatApp.domain.prayer.PrayerMadhab.SHAFI,
    val showMadhabSheet: Boolean = false,
    val selectedAdhanVoice: AdhanVoice = AdhanVoice.DEFAULT,
    val selectedFajrVoice: FajrAdhanVoice = FajrAdhanVoice.DEFAULT,
    val previewingAdhanVoiceId: String? = null,
    val forceRamadanMode: Boolean = false,
    val forceTenLastNights: Boolean = false,
    val authUser: AuthUser? = null,
    val isAuthLoading: Boolean = false,
    val authErrorMessage: String? = null,
    val showEmailAuthSheet: Boolean = false,
    val emailAuthMode: EmailAuthMode = EmailAuthMode.LOGIN,
    val authSuccessMessage: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncTimeMillis: Long? = null,
    val syncErrorMessage: String? = null,
    val sensitiveSyncEnabled: Boolean = false
) {
    fun isPrayerNotificationEnabled(type: PrayerType): Boolean = when (type) {
        PrayerType.FAJR -> fajrNotificationEnabled
        PrayerType.DHUHR -> dhuhrNotificationEnabled
        PrayerType.ASR -> asrNotificationEnabled
        PrayerType.MAGHRIB -> maghribNotificationEnabled
        PrayerType.ISHA -> ishaNotificationEnabled
        else -> false
    }
}

@HiltViewModel
class AccountViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val quranRepository: QuranRepository,
    private val alAdhanRepository: AlAdhanRepository,
    private val prayerMethodStore: PrayerCalculationStore,
    private val translationStore: TranslationPreferencesStore,
    private val notificationStore: DailyVerseNotificationStore,
    private val prayerNotificationPrefs: PrayerNotificationPreferencesStore,
    private val adhanPrefs: AdhanPreferencesStore,
    private val adhanPreviewPlayer: AdhanPreviewPlayer,
    private val appLanguageStore: AppLanguageStore,
    private val shareComposer: VerseShareTextComposer,
    private val themeStore: ThemePreferencesStore,
    private val surahReminderStore: SurahReminderStore,
    private val authRepository: AuthRepository,
    private val syncRepository: UserDataSyncRepository,
    private val additionalSync: AdditionalCloudSync
) : ViewModel() {

    private val _state = MutableStateFlow(AccountUiState())
    val state: StateFlow<AccountUiState> = _state.asStateFlow()

    init {
        syncPreferencesIntoState()
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                val prevUser = _state.value.authUser
                _state.update { it.copy(authUser = user, isAuthLoading = false,
                    sensitiveSyncEnabled = user?.let { account -> additionalSync.isSensitiveEnabled(account.uid) } ?: false) }
                if (user != null && prevUser == null) {
                    syncRepository.syncAll(user.uid)
                }
            }
        }
        viewModelScope.launch {
            syncRepository.syncState.collect { syncState ->
                _state.update {
                    it.copy(
                        isSyncing = syncState.status == SyncStatus.SYNCING,
                        lastSyncTimeMillis = syncState.lastSyncTimeMillis,
                        syncErrorMessage = syncState.errorMessage,
                        sensitiveSyncEnabled = it.authUser?.let { user -> additionalSync.isSensitiveEnabled(user.uid) } ?: false
                    )
                }
            }
        }
        viewModelScope.launch {
            themeStore.themeFlow.collect { theme ->
                _state.update { it.copy(appTheme = theme) }
            }
        }
        viewModelScope.launch {
            prayerMethodStore.madhab.collect { madhab ->
                _state.update { it.copy(prayerMadhab = madhab) }
            }
        }

        viewModelScope.launch {
            prayerMethodStore.method.collect { method ->
                _state.update { it.copy(prayerMethod = method) }
            }
        }
        viewModelScope.launch {
            translationStore.translationId.collect { id ->
                _state.update { it.copy(selectedTranslationId = id) }
            }
        }
        viewModelScope.launch {
            translationStore.translationName.collect { name ->
                _state.update { it.copy(selectedTranslationName = name) }
            }
        }
        viewModelScope.launch {
            translationStore.showTranslation.collect { show ->
                _state.update { it.copy(showTranslation = show) }
            }
        }
        viewModelScope.launch {
            translationStore.showTransliteration.collect { show ->
                _state.update { it.copy(showTransliteration = show) }
            }
        }
        viewModelScope.launch {
            translationStore.fontScale.collect { scale ->
                _state.update { it.copy(fontScale = scale) }
            }
        }
        viewModelScope.launch {
            translationStore.readingStyle.collect { style ->
                _state.update { it.copy(readingStyle = style) }
            }
        }
        viewModelScope.launch {
            notificationStore.enabled.collect { enabled ->
                _state.update { it.copy(dailyVerseEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            notificationStore.hour.collect {
                _state.update {
                    it.copy(
                        reminderHour = notificationStore.morningHour(),
                        reminderTimeLabel = notificationStore.formattedMorningTime()
                    )
                }
            }
        }
        viewModelScope.launch {
            notificationStore.minute.collect {
                _state.update {
                    it.copy(
                        reminderMinute = notificationStore.morningMinute(),
                        reminderTimeLabel = notificationStore.formattedMorningTime()
                    )
                }
            }
        }
        viewModelScope.launch {
            prayerNotificationPrefs.changeTick.collect { syncPrayerNotificationState() }
        }
        viewModelScope.launch {
            adhanPrefs.selectedVoice.collect { voice ->
                _state.update { it.copy(selectedAdhanVoice = voice) }
            }
        }
        viewModelScope.launch {
            adhanPrefs.selectedFajrVoice.collect { voice ->
                _state.update { it.copy(selectedFajrVoice = voice) }
            }
        }
        viewModelScope.launch {
            adhanPreviewPlayer.previewingVoiceId.collect { id ->
                _state.update { it.copy(previewingAdhanVoiceId = id) }
            }
        }
    }

    private fun syncPrayerNotificationState() {
        _state.update {
            it.copy(
                fajrNotificationEnabled = prayerNotificationPrefs.isPrayerEnabled(PrayerType.FAJR),
                dhuhrNotificationEnabled = prayerNotificationPrefs.isPrayerEnabled(PrayerType.DHUHR),
                asrNotificationEnabled = prayerNotificationPrefs.isPrayerEnabled(PrayerType.ASR),
                maghribNotificationEnabled = prayerNotificationPrefs.isPrayerEnabled(PrayerType.MAGHRIB),
                ishaNotificationEnabled = prayerNotificationPrefs.isPrayerEnabled(PrayerType.ISHA),
                imsakEnabled = prayerNotificationPrefs.isImsakEnabled(),
                midnightEnabled = prayerNotificationPrefs.isMidnightEnabled(),
                firstThirdEnabled = prayerNotificationPrefs.isFirstThirdEnabled(),
                tahajudEnabled = prayerNotificationPrefs.isTahajudEnabled(),
                tahajudHour = prayerNotificationPrefs.tahajudHour(),
                tahajudMinute = prayerNotificationPrefs.tahajudMinute(),
                tahajudTimeLabel = String.format("%02d:%02d", prayerNotificationPrefs.tahajudHour(), prayerNotificationPrefs.tahajudMinute()),
                tahajudDays = prayerNotificationPrefs.tahajudDays(),
                yasinReminderEnabled = prayerNotificationPrefs.isYasinReminderEnabled(),
                kahfReminderEnabled = prayerNotificationPrefs.isKahfReminderEnabled(),
                importantDaysReminderEnabled = prayerNotificationPrefs.isImportantDaysReminderEnabled(),
                adhanSoundEnabled = prayerNotificationPrefs.isAdhanSoundEnabled(),
                monThuFastReminderEnabled = prayerNotificationPrefs.isMonThuFastEnabled(),
                quranReminderEnabled = prayerNotificationPrefs.isQuranReminderEnabled(),
                dhuhaReminderEnabled = prayerNotificationPrefs.isDhuhaEnabled(),
                dhuhaHour = prayerNotificationPrefs.dhuhaHour(),
                dhuhaMinute = prayerNotificationPrefs.dhuhaMinute(),
                dhuhaTimeLabel = String.format("%02d:%02d", prayerNotificationPrefs.dhuhaHour(), prayerNotificationPrefs.dhuhaMinute()),
                dhuhaDays = prayerNotificationPrefs.dhuhaDays(),
                liveCountdownEnabled = prayerNotificationPrefs.isLiveCountdownEnabled()
            )
        }
    }

    fun setLiveCountdownEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setLiveCountdownEnabled(enabled)
        _state.update { it.copy(liveCountdownEnabled = enabled) }
        if (enabled) {
            app.kamy.saatApp.infrastructure.notifications.LivePrayerCountdownManager.update(appContext)
        } else {
            app.kamy.saatApp.infrastructure.notifications.LivePrayerCountdownManager.cancel(appContext)
        }
    }

    fun setTahajudTime(hour: Int, minute: Int, days: Set<Int> = (1..7).toSet()) {
        prayerNotificationPrefs.setTahajudEnabled(true)
        prayerNotificationPrefs.setTahajudTime(hour, minute)
        prayerNotificationPrefs.setTahajudDays(days)
        syncPrayerNotificationState()
        reschedulePrayerNotifications()
    }

    private fun reschedulePrayerNotifications() {
        PrayerNotificationCoordinator.rescheduleFromCache(appContext, force = true)
    }

    private fun syncPreferencesIntoState() {
        _state.update {
            it.copy(
                prayerMethod = prayerMethodStore.current(),
                selectedTranslationId = translationStore.currentTranslationId(),
                selectedTranslationName = translationStore.translationName.value,
                showTranslation = translationStore.showTranslation.value,
                showTransliteration = translationStore.showTransliteration.value,
                fontScale = translationStore.fontScale.value,
                readingStyle = translationStore.readingStyle.value,
                dailyVerseEnabled = notificationStore.isEnabled(),
                reminderHour = notificationStore.morningHour(),
                reminderMinute = notificationStore.morningMinute(),
                reminderTimeLabel = notificationStore.formattedMorningTime(),
                dailyVerseDays = notificationStore.days(),
                appLanguage = appLanguageStore.current(),
                appTheme = themeStore.currentTheme(),
                prayerMadhab = prayerMethodStore.currentMadhab(),
                surahReminders = surahReminderStore.getReminders(),
                forceRamadanMode = app.kamy.saatApp.infrastructure.preferences.RamadanPreferencesStore.isForceRamadanEnabled(appContext),
                forceTenLastNights = app.kamy.saatApp.infrastructure.preferences.RamadanPreferencesStore.isForceTenLastNightsEnabled(appContext)
            )
        }
    }

    fun setForceRamadanMode(enabled: Boolean) {
        app.kamy.saatApp.infrastructure.preferences.RamadanPreferencesStore.setForceRamadanEnabled(appContext, enabled)
        _state.update { it.copy(forceRamadanMode = enabled) }
    }

    fun setForceTenLastNights(enabled: Boolean) {
        app.kamy.saatApp.infrastructure.preferences.RamadanPreferencesStore.setForceTenLastNightsEnabled(appContext, enabled)
        _state.update { it.copy(forceTenLastNights = enabled) }
    }

    fun openLanguageSheet() {
        _state.update { it.copy(showLanguageSheet = true) }
    }

    fun closeLanguageSheet() {
        _state.update { it.copy(showLanguageSheet = false) }
    }

    fun openThemeSheet() {
        _state.update { it.copy(showThemeSheet = true) }
    }

    fun closeThemeSheet() {
        _state.update { it.copy(showThemeSheet = false) }
    }

    fun setAppTheme(theme: app.kamy.saatApp.infrastructure.preferences.AppThemeColor) {
        viewModelScope.launch {
            themeStore.setTheme(theme)
        }
        _state.update {
            it.copy(
                appTheme = theme,
                showThemeSheet = false
            )
        }
    }

    fun openSurahRemindersSheet() {
        _state.update { it.copy(showSurahRemindersSheet = true) }
    }

    fun closeSurahRemindersSheet() {
        _state.update { it.copy(showSurahRemindersSheet = false) }
    }

    fun addSurahReminder(reminder: SurahReminder) {
        surahReminderStore.addReminder(reminder)
        _state.update { it.copy(surahReminders = surahReminderStore.getReminders()) }
    }

    fun updateSurahReminder(reminder: SurahReminder) {
        surahReminderStore.updateReminder(reminder)
        _state.update { it.copy(surahReminders = surahReminderStore.getReminders()) }
    }

    fun deleteSurahReminder(id: String) {
        surahReminderStore.deleteReminder(id)
        _state.update { it.copy(surahReminders = surahReminderStore.getReminders()) }
    }

    fun toggleSurahReminder(id: String, enabled: Boolean) {
        val reminder = surahReminderStore.getReminders().firstOrNull { it.id == id } ?: return
        val updated = reminder.copy(enabled = enabled)
        surahReminderStore.updateReminder(updated)
        _state.update { it.copy(surahReminders = surahReminderStore.getReminders()) }
    }



    fun openMadhabSheet() {
        _state.update { it.copy(showMadhabSheet = true) }
    }

    fun closeMadhabSheet() {
        _state.update { it.copy(showMadhabSheet = false) }
    }

    fun setPrayerMadhab(madhab: app.kamy.saatApp.domain.prayer.PrayerMadhab) {
        prayerMethodStore.setMadhab(madhab)
        viewModelScope.launch {
            PrayerNotificationCoordinator.rescheduleFromCache(appContext)
            WidgetCoordinator.refreshAll(appContext)
        }
        _state.update {
            it.copy(
                prayerMadhab = madhab,
                showMadhabSheet = false
            )
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        if (language == appLanguageStore.current()) {
            closeLanguageSheet()
            return
        }
        appLanguageStore.set(language)

        // Automatically set default translation corresponding to the new app language
        val defaultTranslation = LocalQuranConfig.translationForAppLanguage(language)
        val label = LocalQuranConfig.translationDisplayLabel(defaultTranslation)
        translationStore.setTranslation(defaultTranslation.id, label)

        quranRepository.clearCache()
        shareComposer.clearCaches()
        viewModelScope.launch {
            PrayerNotificationCoordinator.rescheduleFromCache(appContext)
            DailyVerseNotificationScheduler.reschedule(appContext)
            WidgetCoordinator.refreshAll(appContext)
        }
        _state.update {
            it.copy(
                appLanguage = language,
                showLanguageSheet = false,
                selectedTranslationId = defaultTranslation.id,
                selectedTranslationName = label
            )
        }
    }

    fun selectTranslation(translation: QuranTranslation): Boolean {
        val label = LocalQuranConfig.translationDisplayLabel(translation)
        translationStore.setTranslation(translation.id, label)
        _state.update {
            it.copy(
                showTranslatorSheet = false,
                selectedTranslationId = translation.id,
                selectedTranslationName = label
            )
        }
        return false
    }



    fun openFontScale() = _state.update { it.copy(showFontScaleSheet = true) }
    fun closeFontScale() = _state.update { it.copy(showFontScaleSheet = false) }
    fun setFontScale(value: Float) = translationStore.setFontScale(value)

    fun openReadingStyleSheet() = _state.update { it.copy(showReadingStyleSheet = true) }
    fun closeReadingStyleSheet() = _state.update { it.copy(showReadingStyleSheet = false) }
    fun setReadingStyle(style: QuranReadingStyle) {
        translationStore.setReadingStyle(style)
        _state.update { it.copy(readingStyle = style, showReadingStyleSheet = false) }
    }

    fun openTranslator() {
        _state.update { it.copy(showTranslatorSheet = true) }
        loadTranslations()
    }

    fun closeTranslator() = _state.update { it.copy(showTranslatorSheet = false) }
    fun setTranslatorQuery(q: String) = _state.update { it.copy(translatorQuery = q) }

    fun loadTranslations() {
        _state.update { it.copy(translationsLoading = true, translationsError = null) }
        viewModelScope.launch {
            runCatching { quranRepository.getTranslations() }
                .onSuccess { list ->
                    val sorted = list.sortedWith(
                        compareByDescending<QuranTranslation> {
                            it.languageName.equals(preferredTranslationLanguageName(), true)
                        }
                            .thenBy { it.languageName }
                            .thenBy { it.authorName }
                    )
                    _state.update {
                        it.copy(
                            translationsLoading = false,
                            translations = sorted,
                            translationsError = null
                        )
                    }
                }
                .onFailure { t ->
                    _state.update {
                        it.copy(
                            translationsLoading = false,
                            translationsError = t.toAppError()
                        )
                    }
                }
        }
    }

    fun togglePrayerSheet(show: Boolean) {
        _state.update { it.copy(showPrayerSheet = show) }
        if (show && _state.value.prayerMethods.isEmpty()) loadPrayerMethods()
    }

    fun loadPrayerMethods() {
        _state.update { it.copy(prayerMethodsLoading = true, prayerMethodsError = null) }
        viewModelScope.launch {
            runCatching { alAdhanRepository.fetchCalculationMethods() }
                .onSuccess { methods ->
                    _state.update { it.copy(prayerMethodsLoading = false, prayerMethods = methods, prayerMethodsError = null) }
                }
                .onFailure { t ->
                    _state.update { it.copy(prayerMethodsLoading = false, prayerMethodsError = t.toAppError()) }
                }
        }
    }

    fun toggleNotifTimeSheet(show: Boolean) = _state.update { it.copy(showNotifTimeSheet = show) }

    fun setShowTranslation(enabled: Boolean) {
        translationStore.setShowTranslation(enabled)
    }

    fun setShowTransliteration(enabled: Boolean) {
        translationStore.setShowTransliteration(enabled)
    }

    fun setDailyVerseEnabled(enabled: Boolean) {
        notificationStore.setEnabled(enabled)
        DailyVerseNotificationScheduler.reschedule(appContext)
    }

    fun saveReminderTime(hour: Int, minute: Int, days: Set<Int> = (1..7).toSet()) {
        notificationStore.setMorningTime(hour, minute)
        notificationStore.setDays(days)
        DailyVerseNotificationScheduler.reschedule(appContext)
        _state.update {
            it.copy(
                showNotifTimeSheet = false,
                reminderHour = notificationStore.morningHour(),
                reminderMinute = notificationStore.morningMinute(),
                reminderTimeLabel = notificationStore.formattedMorningTime(),
                dailyVerseDays = notificationStore.days()
            )
        }
    }

    fun setPrayerMethod(method: PrayerCalculationMethod) {
        prayerMethodStore.setMethod(method)
        viewModelScope.launch {
            runCatching { PrayerScheduleRefresher.refresh(appContext) }
            PrayerNotificationCoordinator.rescheduleFromCache(appContext)
        }
    }

    fun setPrayerNotificationEnabled(type: PrayerType, enabled: Boolean) {
        prayerNotificationPrefs.setPrayerEnabled(type, enabled)
        reschedulePrayerNotifications()
    }

    fun setImsakEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setImsakEnabled(enabled)
        reschedulePrayerNotifications()
    }

    fun setMidnightEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setMidnightEnabled(enabled)
        reschedulePrayerNotifications()
    }

    fun setFirstThirdEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setFirstThirdEnabled(enabled)
        reschedulePrayerNotifications()
    }

    fun setTahajudEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setTahajudEnabled(enabled)
        syncPrayerNotificationState()
        reschedulePrayerNotifications()
    }

    fun setYasinReminderEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setYasinReminderEnabled(enabled)
        surahReminderStore.rescheduleAlarms(surahReminderStore.getReminders())
        reschedulePrayerNotifications()
    }

    fun setKahfReminderEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setKahfReminderEnabled(enabled)
        surahReminderStore.rescheduleAlarms(surahReminderStore.getReminders())
        reschedulePrayerNotifications()
    }

    fun setImportantDaysReminderEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setImportantDaysReminderEnabled(enabled)
        prayerNotificationPrefs.setMonThuFastEnabled(enabled)
        reschedulePrayerNotifications()
    }

    fun setAdhanSoundEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setAdhanSoundEnabled(enabled)
        reschedulePrayerNotifications()
    }

    fun setMonThuFastReminderEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setMonThuFastEnabled(enabled)
        reschedulePrayerNotifications()
    }

    fun setDhuhaReminderEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setDhuhaEnabled(enabled)
        syncPrayerNotificationState()
        reschedulePrayerNotifications()
    }

    fun setDhuhaTime(hour: Int, minute: Int, days: Set<Int> = (1..7).toSet()) {
        val isIndoMalay = appLanguageStore.current() == AppLanguage.INDONESIAN || appLanguageStore.current() == AppLanguage.MALAY
        if (hour < 6 || (hour > 11 || (hour == 11 && minute > 45))) {
            val msg = if (isIndoMalay) {
                "Waktu Duha harus antara 06:00 dan 11:45 (sebelum Zuhur)"
            } else {
                "Dhuha time must be between 06:00 and 11:45 (before Dhuhr)"
            }
            android.widget.Toast.makeText(appContext, msg, android.widget.Toast.LENGTH_LONG).show()
            return
        }
        prayerNotificationPrefs.setDhuhaEnabled(true)
        prayerNotificationPrefs.setDhuhaTime(hour, minute)
        prayerNotificationPrefs.setDhuhaDays(days)
        syncPrayerNotificationState()
        reschedulePrayerNotifications()
    }


    fun setQuranReminderEnabled(enabled: Boolean) {
        prayerNotificationPrefs.setQuranReminderEnabled(enabled)
        syncPrayerNotificationState()
    }

    fun openAdhanSheet() = _state.update { it.copy(showAdhanSheet = true) }

    fun closeAdhanSheet() {
        adhanPreviewPlayer.stop()
        _state.update { it.copy(showAdhanSheet = false) }
    }

    fun selectAdhanVoice(voice: AdhanVoice) {
        adhanPrefs.setVoice(voice)
        adhanPreviewPlayer.stop()
    }

    fun selectFajrVoice(voice: FajrAdhanVoice) {
        adhanPrefs.setFajrVoice(voice)
        adhanPreviewPlayer.stop()
    }

    fun toggleAdhanPreview(voice: AdhanVoice) {
        adhanPreviewPlayer.togglePreview(voice.id, AdhanVoiceCatalog.rawResForPreview(voice))
    }

    fun toggleFajrPreview(voice: FajrAdhanVoice) {
        adhanPreviewPlayer.togglePreview(voice.id, AdhanVoiceCatalog.rawResForPreview(voice))
    }

    fun notificationSummary(state: AccountUiState = _state.value): String {
        val labels = buildList {
            if (state.dailyVerseEnabled) add(appContext.getString(R.string.notif_summary_daily_verse))
            if (state.quranReminderEnabled) add(appContext.getString(R.string.notif_summary_quran_reminder))
            val enabledPrayers = PrayerType.ADZAN_NOTIFICATION_PRAYERS
                .filter { state.isPrayerNotificationEnabled(it) }
                .map { appContext.getString(prayerNameRes(it)) }
            when {
                enabledPrayers.size == PrayerType.ADZAN_NOTIFICATION_PRAYERS.size ->
                    add(appContext.getString(R.string.notif_summary_prayer))
                enabledPrayers.isNotEmpty() ->
                    add(enabledPrayers.joinToString(", "))
            }
            if (state.imsakEnabled) add(appContext.getString(R.string.notif_summary_imsak))
            if (state.midnightEnabled) add(appContext.getString(R.string.notif_summary_midnight))
            if (state.firstThirdEnabled) add(appContext.getString(R.string.notif_summary_first_third))
            if (state.tahajudEnabled) add(appContext.getString(R.string.notif_summary_tahajud))
            if (state.yasinReminderEnabled) add(appContext.getString(R.string.notif_summary_yasin))
            if (state.kahfReminderEnabled) add(appContext.getString(R.string.notif_summary_kahf))
            if (state.importantDaysReminderEnabled) add(appContext.getString(R.string.notif_summary_important_days))
        }
        return when {
            labels.isEmpty() -> appContext.getString(R.string.notif_summary_all_off)
            labels.size >= 6 -> appContext.getString(R.string.notif_summary_count, labels.size)
            else -> labels.joinToString(" · ")
        }
    }

    private fun preferredTranslationLanguageName(): String = when (appLanguageStore.current()) {
        AppLanguage.INDONESIAN -> "indonesian"
        AppLanguage.MALAY -> "malay"
        else -> "english"
    }
    private fun prayerNameRes(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> R.string.prayer_fajr
        PrayerType.DHUHR -> R.string.prayer_dhuhr
        PrayerType.ASR -> R.string.prayer_asr
        PrayerType.MAGHRIB -> R.string.prayer_maghrib
        PrayerType.ISHA -> R.string.prayer_isha
        else -> R.string.prayer_fajr
    }

    fun filteredTranslations(): List<QuranTranslation> {
        val q = _state.value.translatorQuery.trim().lowercase()
        val all = _state.value.translations
        if (q.isEmpty()) return all
        return all.filter {
            it.name.lowercase().contains(q) ||
                it.authorName.lowercase().contains(q) ||
                it.languageName.lowercase().contains(q)
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            _state.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            val result = authRepository.signInWithGoogle(activityContext)
            result.onFailure { error ->
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authErrorMessage = error.message
                    )
                }
            }
        }
    }

    fun setAvatarKey(key: String) {
        viewModelScope.launch {
            authRepository.setAvatarKey(key)
                .onFailure { error ->
                    _state.update { it.copy(authErrorMessage = error.message) }
                }
        }
    }

    fun updateProfile(displayName: String) {
        val cleanName = displayName.trim()
        if (cleanName.isBlank()) {
            _state.update { it.copy(authErrorMessage = appContext.getString(R.string.auth_error_empty_name)) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            val result = authRepository.updateProfile(cleanName)
            result.onSuccess {
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authSuccessMessage = appContext.getString(R.string.auth_success_profile_updated)
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authErrorMessage = error.message ?: appContext.getString(R.string.auth_error_update_profile_failed)
                    )
                }
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            _state.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            authRepository.signOut(context)
            _state.update { it.copy(isAuthLoading = false) }
        }
    }

    fun deleteAccount(context: Context) {
        if (_state.value.isAuthLoading) return
        val user = _state.value.authUser ?: return
        viewModelScope.launch {
            _state.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            var cloudDeleted = false
            val result = try {
                authRepository.prepareAccountDeletion(context, user.uid)
                    .mapCatching {
                        syncRepository.deleteCloudUserData(user.uid).getOrThrow()
                        cloudDeleted = true
                    }.fold(
                        onSuccess = { authRepository.deleteAccount(context, user.uid) },
                        onFailure = { Result.failure(it) }
                    )
            } finally {
                if (cloudDeleted) syncRepository.finishAccountDeletion(user.uid)
            }
            result.onSuccess {
                additionalSync.eraseLocalAccount(user.uid)
                app.kamy.saatApp.premium.PremiumLearningStore.clearUser(context, user.uid)
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authSuccessMessage = appContext.getString(R.string.auth_success_account_deleted)
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authErrorMessage = error.message ?: appContext.getString(R.string.auth_error_delete_failed)
                    )
                }
            }
        }
    }

    fun dismissAuthError() {
        _state.update { it.copy(authErrorMessage = null) }
    }

    fun openEmailAuth(mode: EmailAuthMode = EmailAuthMode.LOGIN) {
        _state.update { it.copy(showEmailAuthSheet = true, emailAuthMode = mode, authErrorMessage = null, authSuccessMessage = null) }
    }

    fun closeEmailAuth() {
        _state.update { it.copy(showEmailAuthSheet = false, authErrorMessage = null, authSuccessMessage = null) }
    }

    fun setEmailAuthMode(mode: EmailAuthMode) {
        _state.update { it.copy(emailAuthMode = mode, authErrorMessage = null, authSuccessMessage = null) }
    }

    fun signInWithEmail(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(authErrorMessage = appContext.getString(R.string.auth_error_empty_credentials)) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            val result = authRepository.signInWithEmail(email, password)
            result.onSuccess {
                _state.update { it.copy(showEmailAuthSheet = false, isAuthLoading = false) }
            }.onFailure { error ->
                _state.update { it.copy(isAuthLoading = false, authErrorMessage = error.message) }
            }
        }
    }

    fun signUpWithEmail(name: String, email: String, password: String) {
        if (name.isBlank()) {
            _state.update { it.copy(authErrorMessage = appContext.getString(R.string.auth_error_empty_name)) }
            return
        }
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(authErrorMessage = appContext.getString(R.string.auth_error_empty_credentials)) }
            return
        }
        if (password.length < 6) {
            _state.update { it.copy(authErrorMessage = appContext.getString(R.string.auth_error_short_password)) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            val result = authRepository.signUpWithEmail(name, email, password)
            result.onSuccess {
                _state.update { it.copy(showEmailAuthSheet = false, isAuthLoading = false) }
            }.onFailure { error ->
                _state.update { it.copy(isAuthLoading = false, authErrorMessage = error.message) }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _state.update { it.copy(authErrorMessage = appContext.getString(R.string.auth_error_empty_email)) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            val result = authRepository.sendPasswordReset(email)
            result.onSuccess {
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authSuccessMessage = appContext.getString(R.string.auth_success_reset_link_sent)
                    )
                }
            }.onFailure { error ->
                _state.update { it.copy(isAuthLoading = false, authErrorMessage = error.message) }
            }
        }
    }

    fun dismissAuthSuccessMessage() {
        _state.update { it.copy(authSuccessMessage = null) }
    }

    fun syncNow() {
        val user = _state.value.authUser ?: return
        viewModelScope.launch {
            syncRepository.syncAll(user.uid)
        }
    }

    fun setSensitiveSync(enabled: Boolean) {
        val user = _state.value.authUser ?: return
        viewModelScope.launch {
            runCatching { additionalSync.setSensitiveEnabled(user.uid, enabled) }
                .onSuccess {
                    _state.update { it.copy(sensitiveSyncEnabled = enabled) }
                    if (enabled) syncRepository.syncAll(user.uid)
                }
                .onFailure { error -> _state.update { it.copy(syncErrorMessage = error.localizedMessage ?: "Sync failed") } }
        }
    }

    fun resolveSyncConflict(useDevice: Boolean) {
        val user = _state.value.authUser ?: return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    additionalSync.sync(user.uid, if (useDevice) AdditionalCloudSync.Resolution.DEVICE
                        else AdditionalCloudSync.Resolution.CLOUD)
                }
            }.onSuccess { syncRepository.syncAll(user.uid) }
                .onFailure { error -> _state.update { it.copy(syncErrorMessage = error.localizedMessage ?: "Sync failed") } }
        }
    }

    fun dismissSyncError() {
        _state.update { it.copy(syncErrorMessage = null) }
    }
}
