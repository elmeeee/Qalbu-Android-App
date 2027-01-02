package app.kamy.saatApp.infrastructure.preferences

import android.content.Context
import app.kamy.saatApp.domain.tasbih.CustomDhikr
import app.kamy.saatApp.domain.tasbih.TasbihAmbientMode
import app.kamy.saatApp.domain.tasbih.TasbihCustomRules
import app.kamy.saatApp.domain.tasbih.TasbihTheme
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class DhikrPreset(
    val id: String,
    val labelResKey: String,
    val arabic: String,
    val transliterationResKey: String,
    val meaningResKey: String,
    val target: Int
)

object DhikrStore {
    private const val PREFS = "saat_dhikr"
    private const val KEY_COUNT_PREFIX = "count_"
    private const val KEY_TOTAL_PREFIX = "total_"
    private const val KEY_THEME = "tasbih_theme"
    private const val KEY_SOUND_ENABLED = "tasbih_sound_enabled"
    private const val KEY_HAPTICS_ENABLED = "tasbih_haptics_enabled"
    private const val KEY_AMBIENT_MODE = "tasbih_ambient_mode"
    private const val KEY_AMBIENT_VOLUME = "tasbih_ambient_volume"
    private const val KEY_CUSTOM_TARGETS = "tasbih_custom_targets"
    private const val KEY_TARGET_OVERRIDE_PREFIX = "target_override_"
    private const val KEY_DAILY_PREFIX = "daily_"
    private const val KEY_CUSTOM_DHIKR = "tasbih_custom_dhikr_v1"

    val presets: List<DhikrPreset> = listOf(
        DhikrPreset(
            "subhanallah", "dhikr_subhanallah", "سُبْحَانَ اللَّهِ",
            "dhikr_translit_subhanallah", "dhikr_meaning_subhanallah", 33
        ),
        DhikrPreset(
            "alhamdulillah", "dhikr_alhamdulillah", "الْحَمْدُ لِلَّهِ",
            "dhikr_translit_alhamdulillah", "dhikr_meaning_alhamdulillah", 33
        ),
        DhikrPreset(
            "allahuakbar", "dhikr_allahuakbar", "اللَّهُ أَكْبَرُ",
            "dhikr_translit_allahuakbar", "dhikr_meaning_allahuakbar", 33
        ),
        DhikrPreset(
            "istighfar", "dhikr_istighfar", "أَسْتَغْفِرُ اللَّهَ",
            "dhikr_translit_istighfar", "dhikr_meaning_istighfar", 100
        ),
        DhikrPreset(
            "salawat", "dhikr_salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّد",
            "dhikr_translit_salawat", "dhikr_meaning_salawat", 100
        )
    )

    fun sessionCount(context: Context, presetId: String): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_COUNT_PREFIX + presetId, 0)

    fun totalCount(context: Context, presetId: String): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_TOTAL_PREFIX + presetId, 0)

    fun increment(context: Context, presetId: String): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val next = prefs.getInt(KEY_COUNT_PREFIX + presetId, 0) + 1
        val dailyKey = dailyKey(presetId)
        prefs.edit()
            .putInt(KEY_COUNT_PREFIX + presetId, next)
            .putInt(KEY_TOTAL_PREFIX + presetId, prefs.getInt(KEY_TOTAL_PREFIX + presetId, 0) + 1)
            .putInt(dailyKey, prefs.getInt(dailyKey, 0) + 1)
            .apply()
        return next
    }

    fun decrement(context: Context, presetId: String): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getInt(KEY_COUNT_PREFIX + presetId, 0)
        val next = (current - 1).coerceAtLeast(0)
        val total = prefs.getInt(KEY_TOTAL_PREFIX + presetId, 0)
        val nextTotal = if (current > 0) (total - 1).coerceAtLeast(0) else total
        val dailyKey = dailyKey(presetId)
        val daily = prefs.getInt(dailyKey, 0)
        val nextDaily = if (current > 0) (daily - 1).coerceAtLeast(0) else daily
        prefs.edit()
            .putInt(KEY_COUNT_PREFIX + presetId, next)
            .putInt(KEY_TOTAL_PREFIX + presetId, nextTotal)
            .putInt(dailyKey, nextDaily)
            .apply()
        return next
    }

    fun todayCount(context: Context, presetId: String): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(dailyKey(presetId), 0)

    private fun dailyKey(presetId: String): String =
        "${KEY_DAILY_PREFIX}${LocalDate.now()}_$presetId"

    fun setSessionCount(context: Context, presetId: String, value: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_COUNT_PREFIX + presetId, value.coerceAtLeast(0))
            .apply()
    }

    fun resetSession(context: Context, presetId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_COUNT_PREFIX + presetId, 0)
            .apply()
    }

    fun selectedTheme(context: Context): TasbihTheme =
        TasbihTheme.fromId(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_THEME, null)
        )

    fun setSelectedTheme(context: Context, theme: TasbihTheme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, theme.id)
            .apply()
    }

    fun isSoundEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SOUND_ENABLED, enabled)
            .apply()
    }

    fun isHapticsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_HAPTICS_ENABLED, true)

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAPTICS_ENABLED, enabled)
            .apply()
    }

    fun ambientMode(context: Context): TasbihAmbientMode =
        TasbihAmbientMode.fromId(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_AMBIENT_MODE, null)
        )

    fun setAmbientMode(context: Context, mode: TasbihAmbientMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_AMBIENT_MODE, mode.id)
            .apply()
    }

    fun ambientVolume(context: Context): Float =
        TasbihCustomRules.clampAmbientVolume(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getFloat(KEY_AMBIENT_VOLUME, 0.35f)
        )

    fun setAmbientVolume(context: Context, volume: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_AMBIENT_VOLUME, TasbihCustomRules.clampAmbientVolume(volume))
            .apply()
    }

    fun customTargets(context: Context): List<Int> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_TARGETS, "") ?: ""
        val parsed = raw.split(",").mapNotNull { it.trim().toIntOrNull() }
        return TasbihCustomRules.normalizeCustomTargets(parsed)
    }

    fun addCustomTarget(context: Context, target: Int): List<Int> {
        val updated = TasbihCustomRules.normalizeCustomTargets(customTargets(context) + target)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_TARGETS, updated.joinToString(","))
            .apply()
        return updated
    }

    fun removeCustomTarget(context: Context, target: Int): List<Int> {
        val updated = customTargets(context).filterNot { it == target }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_TARGETS, updated.joinToString(","))
            .apply()
        return updated
    }

    fun targetFor(context: Context, presetId: String, defaultTarget: Int): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val override = prefs.getInt(KEY_TARGET_OVERRIDE_PREFIX + presetId, -1)
        return if (override in TasbihCustomRules.MIN_TARGET..TasbihCustomRules.MAX_TARGET) override else defaultTarget
    }

    fun setTargetFor(context: Context, presetId: String, target: Int) {
        val safe = target.coerceIn(TasbihCustomRules.MIN_TARGET, TasbihCustomRules.MAX_TARGET)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_TARGET_OVERRIDE_PREFIX + presetId, safe)
            .apply()
    }

    fun customDhikrList(context: Context): List<CustomDhikr> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_DHIKR, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val latin = obj.optString("latin")
                    if (id.isNotBlank() && latin.isNotBlank()) {
                        add(
                            CustomDhikr(
                                id = id,
                                latin = latin,
                                arabic = obj.optString("arabic"),
                                meaning = obj.optString("meaning"),
                                target = obj.optInt("target", 33)
                                    .coerceIn(TasbihCustomRules.MIN_TARGET, TasbihCustomRules.MAX_TARGET)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomDhikr(context: Context, item: CustomDhikr): List<CustomDhikr> {
        val existing = customDhikrList(context).toMutableList()
        val idx = existing.indexOfFirst { it.id == item.id }
        if (idx >= 0) existing[idx] = item else existing.add(item)
        writeCustomDhikrList(context, existing)
        return existing
    }

    fun deleteCustomDhikr(context: Context, id: String): List<CustomDhikr> {
        val updated = customDhikrList(context).filterNot { it.id == id }
        writeCustomDhikrList(context, updated)
        return updated
    }

    private fun writeCustomDhikrList(context: Context, list: List<CustomDhikr>) {
        val arr = JSONArray().apply {
            list.forEach { item ->
                put(
                    JSONObject()
                        .put("id", item.id)
                        .put("latin", item.latin)
                        .put("arabic", item.arabic)
                        .put("meaning", item.meaning)
                        .put("target", item.target)
                )
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_DHIKR, arr.toString())
            .apply()
    }

    fun getAllCounters(context: Context): Map<String, Int> {
        val all = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).all
        val result = mutableMapOf<String, Int>()
        for ((key, value) in all) {
            if (value is Number) {
                result[key] = value.toInt()
            }
        }
        return result
    }

    fun restoreCounters(context: Context, cloudCounters: Map<String, Int>) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for ((key, cloudValue) in cloudCounters) {
            val localValue = prefs.getInt(key, 0)
            editor.putInt(key, maxOf(localValue, cloudValue))
        }
        editor.apply()
    }

    fun clearAll(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
