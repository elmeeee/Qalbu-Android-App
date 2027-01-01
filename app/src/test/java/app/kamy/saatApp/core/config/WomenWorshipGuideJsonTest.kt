package app.kamy.saatApp.core.config

import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.features.personaljourney.JourneyKind
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WomenWorshipGuideJsonTest {

    private val allowedRoutes = setOf(
        "qibla", "worship-support", "dhikr", "doa-zikir", "zakat",
        "manzil", "radio", "quran-audio", "asmaul-husna",
        "sunnah-prayer", "jenazah", "jamak-qashar", "fidyah",
        "encyclopedia", "hajj-umrah", "faraidh"
    )

    private fun readAssetJson(): String {
        val candidates = listOf(
            File("src/main/assets/${LocalWomenWorshipGuideCatalog.ASSET_PATH}"),
            File("app/src/main/assets/${LocalWomenWorshipGuideCatalog.ASSET_PATH}")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate ${LocalWomenWorshipGuideCatalog.ASSET_PATH}")
        return file.readText()
    }

    @Test
    fun test_allThreeGuides_haveCompleteLocalizedContent() {
        val catalog = LocalWomenWorshipGuideCatalog.parseJson(readAssetJson())
        assertTrue(catalog.version >= 1)

        JourneyKind.entries.forEach { kind ->
            val guide = catalog.guide(kind)
            assertNotNull("Missing guide for $kind", guide)
            guide!!

            AppLanguage.entries.forEach { lang ->
                assertFalse("Empty title for $kind/$lang", guide.title(lang).isBlank())
                assertFalse("Empty subtitle for $kind/$lang", guide.subtitle(lang).isBlank())
                assertFalse("Empty encouragement for $kind/$lang", guide.encouragement(lang).isBlank())
                assertFalse("Empty disclaimer for $kind/$lang", guide.disclaimer(lang).isBlank())
            }

            assertTrue("Overview should have items for $kind", guide.overview.size >= 4)
            assertTrue("Topics should have rich content for $kind", guide.topics.size >= 4)
            assertTrue("Dalil list should not be empty for $kind", guide.dalilList.size >= 3)
            assertTrue("Duas should not be empty for $kind", guide.duas.size >= 3)
            assertTrue("FAQs should not be empty for $kind", guide.faqs.size >= 3)
            assertTrue("Checklist should not be empty for $kind", guide.checklist.size >= 4)

            guide.quickActions.forEach { action ->
                assertTrue(
                    "Unknown route '${action.route}' in $kind",
                    action.route in allowedRoutes
                )
            }

            guide.topics.forEach { topic ->
                AppLanguage.entries.forEach { lang ->
                    assertTrue(
                        "Topic ${topic.id} bullets empty for $lang",
                        topic.bullets(lang).isNotEmpty()
                    )
                }
                val dalil = topic.dalil
                assertNotNull("Topic ${topic.id} missing dalil", dalil)
                assertFalse("Topic ${topic.id} dalil arabic blank", dalil!!.arabic.isBlank())
                AppLanguage.entries.forEach { lang ->
                    assertFalse("Topic ${topic.id} dalil ref blank for $lang", dalil.reference(lang).isBlank())
                    assertFalse("Topic ${topic.id} dalil translation blank for $lang", dalil.translation(lang).isBlank())
                }
                if (dalil.quranChapter != null || dalil.quranAyah != null) {
                    assertTrue("Invalid Quran link on topic ${topic.id}", dalil.hasQuranLink)
                }
            }

            guide.dalilList.forEach { dalil ->
                assertFalse("Dalil ${dalil.id} missing arabic", dalil.arabic.isBlank())
                AppLanguage.entries.forEach { lang ->
                    assertFalse("Dalil ${dalil.id} missing translation for $lang", dalil.translation(lang).isBlank())
                }
                if (dalil.quranChapter != null || dalil.quranAyah != null) {
                    assertTrue("Invalid Quran link on dalil ${dalil.id}", dalil.hasQuranLink)
                }
            }

            guide.duas.forEach { dua ->
                assertFalse("Dua ${dua.id} missing arabic", dua.arabic.isBlank())
                AppLanguage.entries.forEach { lang ->
                    assertFalse("Dua ${dua.id} missing translation for $lang", dua.translation(lang).isBlank())
                }
                if (dua.quranChapter != null || dua.quranAyah != null) {
                    assertTrue("Invalid Quran link on dua ${dua.id}", dua.hasQuranLink)
                }
            }
        }
    }
}
