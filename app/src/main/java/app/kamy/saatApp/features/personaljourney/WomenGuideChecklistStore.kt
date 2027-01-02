package app.kamy.saatApp.features.personaljourney

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores checked item IDs for the Haid / Hamil / Nifas practical checklists locally on device.
 */
class WomenGuideChecklistStore private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutableCheckedIds = MutableStateFlow(load())
    val checkedIds = mutableCheckedIds.asStateFlow()

    private fun load(): Set<String> =
        prefs.getStringSet(KEY_CHECKED_IDS, emptySet())?.toSet() ?: emptySet()

    @Synchronized
    fun toggle(id: String) {
        val next = mutableCheckedIds.value.toMutableSet()
        if (!next.add(id)) next.remove(id)
        prefs.edit().putStringSet(KEY_CHECKED_IDS, next).apply()
        mutableCheckedIds.value = next
    }

    @Synchronized
    fun resetForPrefix(ids: Collection<String>) {
        if (ids.isEmpty()) return
        val next = mutableCheckedIds.value.toMutableSet()
        next.removeAll(ids.toSet())
        prefs.edit().putStringSet(KEY_CHECKED_IDS, next).apply()
        mutableCheckedIds.value = next
    }

    @Synchronized
    fun reloadFromStorage() {
        mutableCheckedIds.value = load()
    }

    companion object {
        private const val PREFS_NAME = "women_guide_checklist_private"
        private const val KEY_CHECKED_IDS = "checked_ids"

        @Volatile
        private var instance: WomenGuideChecklistStore? = null

        fun from(context: Context): WomenGuideChecklistStore =
            instance ?: synchronized(this) {
                instance ?: WomenGuideChecklistStore(context).also { instance = it }
            }
    }
}
