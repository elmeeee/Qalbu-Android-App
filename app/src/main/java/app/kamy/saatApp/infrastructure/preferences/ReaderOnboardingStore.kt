package app.kamy.saatApp.infrastructure.preferences

import android.content.Context

class ReaderOnboardingStore(context: Context) {
    private val prefs = (context.applicationContext ?: context)
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasShownScrollHint(): Boolean = prefs.getBoolean(KEY_SCROLL_HINT, false)

    fun markScrollHintShown() {
        prefs.edit().putBoolean(KEY_SCROLL_HINT, true).apply()
    }

    fun hasShownQuranCoachMark(): Boolean = prefs.getBoolean(KEY_QURAN_COACH_MARK, false)

    fun markQuranCoachMarkShown() {
        prefs.edit().putBoolean(KEY_QURAN_COACH_MARK, true).apply()
    }

    fun shouldAskLastReadOnExit(): Boolean = prefs.getBoolean(KEY_ASK_LAST_READ_ON_EXIT, true)

    fun setAskLastReadOnExit(ask: Boolean) {
        prefs.edit().putBoolean(KEY_ASK_LAST_READ_ON_EXIT, ask).apply()
    }

    companion object {
        private const val PREFS_NAME = "saat_reader_onboarding"
        private const val KEY_SCROLL_HINT = "chapter_scroll_hint_shown"
        private const val KEY_QURAN_COACH_MARK = "quran_coach_mark_shown"
        private const val KEY_ASK_LAST_READ_ON_EXIT = "ask_last_read_on_exit"

        fun from(context: Context): ReaderOnboardingStore = ReaderOnboardingStore(context)
    }
}
