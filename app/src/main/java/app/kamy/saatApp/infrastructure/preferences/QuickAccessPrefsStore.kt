package app.kamy.saatApp.infrastructure.preferences

import android.content.Context

/**
 * Stores user-customized Quick Access tool shortcuts for the Ibadah hub.
 * Keeps 1..4 ordered route keys. Defaults to Qibla and Qada/Fidyah.
 */
object QuickAccessPrefsStore {
    private const val PREFS = "saat_quick_access_prefs"
    private const val KEY_ROUTES = "quick_access_routes"
    const val MAX_ITEMS = 4
    val DEFAULT_ROUTES: List<String> = listOf("qibla", "fidyah")

    fun load(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ROUTES, null)
            .orEmpty()
        val parsed = raw.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_ITEMS)
        return parsed.ifEmpty { DEFAULT_ROUTES }
    }

    fun save(context: Context, routes: List<String>) {
        val cleaned = routes
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_ITEMS)
            .ifEmpty { DEFAULT_ROUTES }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ROUTES, cleaned.joinToString(","))
            .apply()
    }
}
