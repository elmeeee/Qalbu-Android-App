package app.kamy.saatApp.core.config

import android.content.Context
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.core.locale.localizedMap
import app.kamy.saatApp.core.locale.resolveLocalized
import org.json.JSONArray

import app.kamy.saatApp.R

enum class RadioCategory(val labelEn: String, val labelId: String, val labelMs: String) {
    ALL("All", "Semua", "Semua"),
    MALAYSIA("Malaysia", "Malaysia", "Malaysia"),
    INDONESIA("Indonesia", "Indonesia", "Indonesia"),
    SINGAPORE("Singapore", "Singapura", "Singapura"),
    BRUNEI("Brunei", "Brunei", "Brunei"),
    MUROTTAL_GLOBAL("Murottal 24/7", "Murottal 24/7", "Murottal 24/7");

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.MALAY -> labelMs
        AppLanguage.INDONESIAN -> labelId
        else -> labelEn
    }

    companion object {
        fun fromName(name: String): RadioCategory = entries.firstOrNull { it.name == name } ?: ALL
    }
}

data class QuranRadioStation(
    val id: String,
    val name: String,
    val countryEn: String,
    val countryId: String,
    val countryMs: String,
    val countryFlag: String,
    val descriptionEn: String,
    val descriptionId: String,
    val descriptionMs: String,
    val category: RadioCategory,
    val streamUrl: String,
    val countryByLang: Map<String, String> = emptyMap(),
    val descriptionByLang: Map<String, String> = emptyMap()
) {
    val iconRes: Int
        get() = when (id) {
            "suara_muslim_id" -> R.drawable.radio_suaramuslim
            "ikim_my" -> R.drawable.radio_ikimfm
            "saudi_quran" -> R.drawable.radio_makkahmadinahlive
            "warna_sg" -> R.drawable.radio_warnafm
            "nur_islam_bn" -> R.drawable.radio_rtb
            "alafasy_radio" -> R.drawable.radio_alafasy
            "minshawi_radio" -> R.drawable.radio_minshawi
            "maher_radio" -> R.drawable.radio_maher
            "abdulbasit_radio" -> R.drawable.radio_abdulbasit
            "shuraim_radio" -> R.drawable.radio_shuraim
            else -> R.drawable.ic_live_mosque
        }

    fun country(language: AppLanguage): String =
        resolveLocalized(language, countryByLang, countryId, countryMs, countryEn)

    fun description(language: AppLanguage): String =
        resolveLocalized(language, descriptionByLang, descriptionId, descriptionMs, descriptionEn)
}

object LocalRadioCatalog {

    private var cachedStations: List<QuranRadioStation>? = null

    val stations: List<QuranRadioStation>
        get() = cachedStations ?: emptyList()

    fun getStations(context: Context? = null): List<QuranRadioStation> {
        cachedStations?.let { return it }

        if (context != null) {
            val loaded = loadFromAssets(context)
            if (loaded.isNotEmpty()) {
                cachedStations = loaded
                return loaded
            }
        }
        return emptyList()
    }

    private fun loadFromAssets(context: Context): List<QuranRadioStation> = runCatching {
        val jsonText = context.assets.open("radio/radio_stations.json")
            .bufferedReader()
            .use { it.readText() }
        val jsonArray = JSONArray(jsonText)
        val list = mutableListOf<QuranRadioStation>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                QuranRadioStation(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    countryEn = obj.getString("countryEn"),
                    countryId = obj.getString("countryId"),
                    countryMs = obj.getString("countryMs"),
                    countryFlag = obj.getString("countryFlag"),
                    descriptionEn = obj.getString("descriptionEn"),
                    descriptionId = obj.getString("descriptionId"),
                    descriptionMs = obj.getString("descriptionMs"),
                    category = RadioCategory.fromName(obj.optString("category", "ALL")),
                    streamUrl = obj.getString("streamUrl"),
                    countryByLang = obj.localizedMap("country"),
                    descriptionByLang = obj.localizedMap("description")
                )
            )
        }
        list
    }.getOrDefault(emptyList())
}
