package app.kamy.saatApp.core.config

import android.content.Context
import app.kamy.saatApp.domain.model.WomenGuideContent
import app.kamy.saatApp.domain.model.WomenWorshipGuideCatalog
import app.kamy.saatApp.domain.model.WorshipChecklistItem
import app.kamy.saatApp.domain.model.WorshipDalilItem
import app.kamy.saatApp.domain.model.WorshipDuaItem
import app.kamy.saatApp.domain.model.WorshipFaqItem
import app.kamy.saatApp.domain.model.WorshipQuickActionItem
import app.kamy.saatApp.domain.model.WorshipRuleStatus
import app.kamy.saatApp.domain.model.WorshipRuleSummaryItem
import app.kamy.saatApp.domain.model.WorshipTopicDalil
import app.kamy.saatApp.domain.model.WorshipTopicItem
import app.kamy.saatApp.features.personaljourney.JourneyKind
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object LocalWomenWorshipGuideCatalog {

    const val ASSET_PATH = "personal_journey/women_worship_guide.json"

    private val json = Json { ignoreUnknownKeys = true }
    private val langSuffixes = listOf("en" to "En", "id" to "Id", "ms" to "Ms")

    @Volatile
    private var cached: WomenWorshipGuideCatalog? = null

    fun getCatalog(context: Context): WomenWorshipGuideCatalog {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: loadFromAssets(context).also { cached = it }
        }
    }

    fun getGuide(context: Context, kind: JourneyKind): WomenGuideContent? =
        getCatalog(context).guide(kind)

    fun parseJson(jsonText: String): WomenWorshipGuideCatalog {
        val root = json.parseToJsonElement(jsonText).jsonObject
        val version = root["version"]?.jsonPrimitive?.intOrNull ?: 1
        val guidesArr = root["guides"]?.jsonArray ?: JsonArray(emptyList())
        val map = mutableMapOf<JourneyKind, WomenGuideContent>()
        for (element in guidesArr) {
            val g = element.jsonObject
            val rawKind = g.str("kind")
            val kind = runCatching { JourneyKind.valueOf(rawKind) }.getOrNull() ?: continue
            map[kind] = parseGuide(kind, g)
        }
        return WomenWorshipGuideCatalog(version = version, guides = map)
    }

    private fun loadFromAssets(context: Context): WomenWorshipGuideCatalog = runCatching {
        val jsonText = context.assets.open(ASSET_PATH)
            .bufferedReader()
            .use { it.readText() }
        parseJson(jsonText)
    }.getOrElse {
        WomenWorshipGuideCatalog(version = 1, guides = emptyMap())
    }

    private fun parseGuide(kind: JourneyKind, g: JsonObject): WomenGuideContent = WomenGuideContent(
        kind = kind,
        heroBadgeId = g.str("heroBadgeId"),
        heroBadgeMs = g.str("heroBadgeMs"),
        heroBadgeEn = g.str("heroBadgeEn"),
        titleId = g.str("titleId"),
        titleMs = g.str("titleMs"),
        titleEn = g.str("titleEn"),
        subtitleId = g.str("subtitleId"),
        subtitleMs = g.str("subtitleMs"),
        subtitleEn = g.str("subtitleEn"),
        encouragementId = g.str("encouragementId"),
        encouragementMs = g.str("encouragementMs"),
        encouragementEn = g.str("encouragementEn"),
        disclaimerId = g.str("disclaimerId"),
        disclaimerMs = g.str("disclaimerMs"),
        disclaimerEn = g.str("disclaimerEn"),
        overview = g.objList("overview") { o ->
            WorshipRuleSummaryItem(
                id = o.str("id"),
                icon = o.str("icon"),
                status = WorshipRuleStatus.fromKey(o.str("status")),
                labelId = o.str("labelId"),
                labelMs = o.str("labelMs"),
                labelEn = o.str("labelEn"),
                summaryId = o.str("summaryId"),
                summaryMs = o.str("summaryMs"),
                summaryEn = o.str("summaryEn"),
                labelByLang = o.langMap("label"),
                summaryByLang = o.langMap("summary")
            )
        },
        quickActions = g.objList("quickActions") { a ->
            WorshipQuickActionItem(
                id = a.str("id"),
                route = a.str("route"),
                icon = a.str("icon"),
                titleId = a.str("titleId"),
                titleMs = a.str("titleMs"),
                titleEn = a.str("titleEn"),
                subtitleId = a.str("subtitleId"),
                subtitleMs = a.str("subtitleMs"),
                subtitleEn = a.str("subtitleEn"),
                titleByLang = a.langMap("title"),
                subtitleByLang = a.langMap("subtitle")
            )
        },
        topics = g.objList("topics") { t ->
            WorshipTopicItem(
                id = t.str("id"),
                icon = t.str("icon"),
                titleId = t.str("titleId"),
                titleMs = t.str("titleMs"),
                titleEn = t.str("titleEn"),
                summaryId = t.str("summaryId"),
                summaryMs = t.str("summaryMs"),
                summaryEn = t.str("summaryEn"),
                bulletsId = t.strList("bulletsId"),
                bulletsMs = t.strList("bulletsMs"),
                bulletsEn = t.strList("bulletsEn"),
                noteId = t.str("noteId"),
                noteMs = t.str("noteMs"),
                noteEn = t.str("noteEn"),
                dalil = (t["dalil"] as? JsonObject)?.let { d ->
                    WorshipTopicDalil(
                        arabic = d.str("arabic"),
                        transliteration = d.str("transliteration"),
                        translationId = d.str("translationId"),
                        translationMs = d.str("translationMs"),
                        translationEn = d.str("translationEn"),
                        referenceId = d.str("referenceId"),
                        referenceMs = d.str("referenceMs"),
                        referenceEn = d.str("referenceEn"),
                        quranChapter = d.intOpt("quranChapter"),
                        quranAyah = d.intOpt("quranAyah"),
                        translationByLang = d.langMap("translation"),
                        referenceByLang = d.langMap("reference")
                    )
                },
                titleByLang = t.langMap("title"),
                summaryByLang = t.langMap("summary"),
                noteByLang = t.langMap("note")
            )
        },
        dalilList = g.objList("dalilList") { d ->
            WorshipDalilItem(
                id = d.str("id"),
                titleId = d.str("titleId"),
                titleMs = d.str("titleMs"),
                titleEn = d.str("titleEn"),
                arabic = d.str("arabic"),
                transliteration = d.str("transliteration"),
                translationId = d.str("translationId"),
                translationMs = d.str("translationMs"),
                translationEn = d.str("translationEn"),
                referenceId = d.str("referenceId"),
                referenceMs = d.str("referenceMs"),
                referenceEn = d.str("referenceEn"),
                explanationId = d.str("explanationId"),
                explanationMs = d.str("explanationMs"),
                explanationEn = d.str("explanationEn"),
                quranChapter = d.intOpt("quranChapter"),
                quranAyah = d.intOpt("quranAyah"),
                titleByLang = d.langMap("title"),
                translationByLang = d.langMap("translation"),
                referenceByLang = d.langMap("reference"),
                explanationByLang = d.langMap("explanation")
            )
        },
        duas = g.objList("duas") { d ->
            WorshipDuaItem(
                id = d.str("id"),
                titleId = d.str("titleId"),
                titleMs = d.str("titleMs"),
                titleEn = d.str("titleEn"),
                arabic = d.str("arabic"),
                transliteration = d.str("transliteration"),
                translationId = d.str("translationId"),
                translationMs = d.str("translationMs"),
                translationEn = d.str("translationEn"),
                noteId = d.str("noteId"),
                noteMs = d.str("noteMs"),
                noteEn = d.str("noteEn"),
                reference = d.str("reference"),
                quranChapter = d.intOpt("quranChapter"),
                quranAyah = d.intOpt("quranAyah"),
                titleByLang = d.langMap("title"),
                translationByLang = d.langMap("translation"),
                noteByLang = d.langMap("note")
            )
        },
        faqs = g.objList("faqs") { f ->
            WorshipFaqItem(
                id = f.str("id"),
                questionId = f.str("questionId"),
                questionMs = f.str("questionMs"),
                questionEn = f.str("questionEn"),
                answerId = f.str("answerId"),
                answerMs = f.str("answerMs"),
                answerEn = f.str("answerEn"),
                questionByLang = f.langMap("question"),
                answerByLang = f.langMap("answer")
            )
        },
        checklist = g.objList("checklist") { c ->
            WorshipChecklistItem(
                id = c.str("id"),
                titleId = c.str("titleId"),
                titleMs = c.str("titleMs"),
                titleEn = c.str("titleEn"),
                titleByLang = c.langMap("title")
            )
        },
        heroBadgeByLang = g.langMap("heroBadge"),
        titleByLang = g.langMap("title"),
        subtitleByLang = g.langMap("subtitle"),
        encouragementByLang = g.langMap("encouragement"),
        disclaimerByLang = g.langMap("disclaimer")
    )

    private fun JsonObject.str(key: String): String =
        (this[key] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull.orEmpty()

    private fun JsonObject.intOpt(key: String): Int? =
        (this[key] as? kotlinx.serialization.json.JsonPrimitive)?.intOrNull

    private fun JsonObject.strList(key: String): List<String> =
        (this[key] as? JsonArray)
            ?.mapNotNull { (it as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull?.takeIf { s -> s.isNotBlank() } }
            ?: emptyList()

    private inline fun <T> JsonObject.objList(key: String, transform: (JsonObject) -> T): List<T> =
        (this[key] as? JsonArray)
            ?.mapNotNull { (it as? JsonObject)?.let(transform) }
            ?: emptyList()

    private fun JsonObject.langMap(prefix: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        for ((tag, suffix) in langSuffixes) {
            val value = str("$prefix$suffix")
            if (value.isNotBlank()) result[tag] = value
        }
        val explicit = this["${prefix}ByLang"] as? JsonObject
        if (explicit != null) {
            for ((tag, _) in langSuffixes) {
                val value = explicit.str(tag)
                if (value.isNotBlank()) result[tag] = value
            }
        }
        return result
    }
}
