package app.kamy.saatApp.domain.quran

import app.kamy.saatApp.core.config.LocalQuranConfig

internal object QuranTranslationCorrections {
    /** Fills a missing Korean verse from https://quran.com/ghafir/81/translations/ko */
    fun missingText(translationId: Int, sura: Int, aya: Int): String? =
        if (translationId == LocalQuranConfig.TRANSLATION_KOREAN && sura == 40 && aya == 81) {
            "하나님은 너희에게 항상 그 분의 예증을 보이고 있으나 그래 도 너희는 하나님의 예증을 거역 하느뇨"
        } else null
}
