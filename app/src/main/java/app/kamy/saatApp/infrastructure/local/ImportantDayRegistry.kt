package app.kamy.saatApp.infrastructure.local

import android.content.Context
import androidx.annotation.StringRes
import app.kamy.saatApp.R

data class ImportantDayDetail(
    val description: String,
    val sunnah: String
)

object ImportantDayRegistry {

    private data class EventStringRes(
        @StringRes val nameRes: Int,
        @StringRes val descRes: Int,
        @StringRes val sunnahRes: Int
    )

    private val events = mapOf(
        "Awal Ramadhan" to EventStringRes(
            R.string.important_day_awal_ramadhan_name,
            R.string.important_day_awal_ramadhan_desc,
            R.string.important_day_awal_ramadhan_sunnah
        ),
        "Ayyamul Bidh" to EventStringRes(
            R.string.important_day_ayyamul_bidh_name,
            R.string.important_day_ayyamul_bidh_desc,
            R.string.important_day_ayyamul_bidh_sunnah
        ),
        "Hari Arafah" to EventStringRes(
            R.string.important_day_arafah_name,
            R.string.important_day_arafah_desc,
            R.string.important_day_arafah_sunnah
        ),
        "Hari Asyuro" to EventStringRes(
            R.string.important_day_asyuro_name,
            R.string.important_day_asyuro_desc,
            R.string.important_day_asyuro_sunnah
        ),
        "Hari Idul Adha" to EventStringRes(
            R.string.important_day_idul_adha_name,
            R.string.important_day_idul_adha_desc,
            R.string.important_day_idul_adha_sunnah
        ),
        "Hari Idul Fitri" to EventStringRes(
            R.string.important_day_idul_fitri_name,
            R.string.important_day_idul_fitri_desc,
            R.string.important_day_idul_fitri_sunnah
        ),
        "Hari Isra Mi'raj" to EventStringRes(
            R.string.important_day_isra_miraj_name,
            R.string.important_day_isra_miraj_desc,
            R.string.important_day_isra_miraj_sunnah
        ),
        "Hari Maulid Nabi" to EventStringRes(
            R.string.important_day_maulid_name,
            R.string.important_day_maulid_desc,
            R.string.important_day_maulid_sunnah
        ),
        "Hari Nuzulul Quran" to EventStringRes(
            R.string.important_day_nuzulul_quran_name,
            R.string.important_day_nuzulul_quran_desc,
            R.string.important_day_nuzulul_quran_sunnah
        ),
        "Hari Tahun baru Islam (Hijriah)" to EventStringRes(
            R.string.important_day_tahun_baru_name,
            R.string.important_day_tahun_baru_desc,
            R.string.important_day_tahun_baru_sunnah
        ),
        "Hari Tasua" to EventStringRes(
            R.string.important_day_tasua_name,
            R.string.important_day_tasua_desc,
            R.string.important_day_tasua_sunnah
        ),
        "Hari Tasyrik" to EventStringRes(
            R.string.important_day_tasyrik_name,
            R.string.important_day_tasyrik_desc,
            R.string.important_day_tasyrik_sunnah
        )
    )

    fun getLocalizedEventName(context: Context, rawEvent: String): String {
        val res = events[rawEvent] ?: return rawEvent
        return context.getString(res.nameRes)
    }

    fun getLocalizedSectionHeaders(context: Context): Triple<String, String, String> = Triple(
        context.getString(R.string.important_day_badge),
        context.getString(R.string.important_day_section_about),
        context.getString(R.string.important_day_section_sunnah)
    )

    fun getImportantDayDetail(context: Context, rawEvent: String): ImportantDayDetail? {
        val res = events[rawEvent] ?: return null
        return ImportantDayDetail(
            description = context.getString(res.descRes),
            sunnah = context.getString(res.sunnahRes)
        )
    }
}
