package app.kamy.saatApp.infrastructure.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.kamy.saatApp.MainActivity
import app.kamy.saatApp.R
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.features.personaljourney.JourneyGender
import app.kamy.saatApp.features.personaljourney.JourneyKind
import app.kamy.saatApp.features.personaljourney.JourneyState
import app.kamy.saatApp.features.personaljourney.PersonalJourneyStore
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Inexact, device-local reminders for Personal Journey.
 * - Milestone reminders via [next] (H-2 before predicted period, H-7 before due date, day 7 postpartum).
 * - Rich rotating faith-based daily messages via [dailySpiritualMessage] **strictly** while the user
 *   has an active logged condition (Haid / Hamil / Nifas). Never shown outside those active states.
 */
object JourneyReminderScheduler {
    private const val CHANNEL = "personal_journey_reminders_v1"
    private const val REQUEST = 18041
    private const val NOTIFICATION = 18042
    private const val SPIRITUAL_REQUEST = 18043
    private const val SPIRITUAL_NOTIFICATION = 18044
    private const val PREFS = "journey_reminder_delivery"

    data class Reminder(val kind: JourneyKind, val date: LocalDate, val notifyOn: LocalDate) {
        val key get() = "$kind:$date"
    }

    data class SpiritualMessage(val title: String, val body: String)

    private data class LocalizedMsg(
        val titleId: String, val bodyId: String,
        val titleMs: String, val bodyMs: String,
        val titleEn: String, val bodyEn: String
    ) {
        fun resolve(lang: AppLanguage) = when (lang) {
            AppLanguage.INDONESIAN -> SpiritualMessage(titleId, bodyId)
            AppLanguage.MALAY -> SpiritualMessage(titleMs, bodyMs)
            else -> SpiritualMessage(titleEn, bodyEn)
        }
    }

    private val periodMessages = listOf(
        LocalizedMsg(
            "Istirahat yang Diberkahi",
            "Saat haid, salat dijeda tanpa perlu qada (HR. Muslim 335). Perbanyak zikir & istighfar ringan hari ini.",
            "Rehat yang Diberkati",
            "Semasa haid, solat dijeda tanpa perlu qada (HR. Muslim 335). Perbanyakkan zikir & istighfar hari ini.",
            "A Blessed Pause",
            "During your period, prayer is paused with no make-up required (Sahih Muslim 335). Fill today with gentle dhikr."
        ),
        LocalizedMsg(
            "Pintu Ibadah Tetap Terbuka",
            "Sabda Nabi ﷺ: lakukan semua kebaikan kecuali thawaf (HR. Bukhari 294). Doa & selawat selalu bernilai pahala.",
            "Pintu Ibadah Tetap Terbuka",
            "Sabda Nabi ﷺ: lakukan segala kebaikan kecuali tawaf (HR. Bukhari 294). Doa & selawat sentiasa berpahala.",
            "Doors of Worship Stay Open",
            "The Prophet ﷺ said: do all acts of devotion except Tawaf (Bukhari 294). Dua and salawat remain richly rewarded."
        ),
        LocalizedMsg(
            "Tenangkan Hati dengan Murottal",
            "Mendengarkan Al-Qur'an menenangkan jiwa di hari istirahat. Yuk putar 1 surah pilihan di Sāat.",
            "Tenangkan Hati dengan Murottal",
            "Mendengar al-Quran menenangkan jiwa pada hari rehat. Jom putar 1 surah pilihan di Sāat.",
            "Soothe Your Heart with Quran Audio",
            "Listening to recitation brings calm during rest days. Play a comforting surah in Sāat today."
        ),
        LocalizedMsg(
            "Sedekah & Kebaikan",
            "Senyum, sedekah, dan membantu keluarga tetap dicatat pahala penuh saat haid. Tetap dekat dengan Allah.",
            "Sedekah & Kebaikan",
            "Senyum, sedekah dan membantu keluarga tetap berpahala penuh semasa haid. Terus dekat dengan Allah.",
            "Charity & Kindness Count",
            "A kind word, charity, and helping loved ones carry full reward during your period."
        ),
        LocalizedMsg(
            "Doa Saat Nyeri / Kram",
            "Bismillah (3×), A'ūdzu billāhi wa qudratihi min syarri mā ajidu wa uḥādzir (7×) — HR. Muslim 2202. Semoga segera lega.",
            "Doa Ketika Senggugut",
            "Bismillah (3×), A'ūdzu billāhi wa qudratihi min syarri mā ajidu wa uḥādzir (7×) — HR. Muslim 2202. Semoga segera lega.",
            "Dua for Cramps & Pain",
            "Bismillah (3×), I seek refuge in Allah and His power from what I feel and fear (7×) — Muslim 2202."
        ),
        LocalizedMsg(
            "Waktu Mustajab Berdoa",
            "Tak sedang salat bukan berarti tak bisa bermunajat. Titipkan doa terbaikmu di waktu mustajab hari ini.",
            "Waktu Mustajab Berdoa",
            "Berehat daripada solat bukan bermakna terhenti munajat. Titipkan doa terbaikmu pada waktu mustajab hari ini.",
            "A Moment for Heartfelt Dua",
            "Pausing prayer never pauses your connection to Allah. Raise a quiet dua at a blessed hour today."
        ),
        LocalizedMsg(
            "Catatan & Persiapan Suci",
            "Jangan lupa catat tanggal haid & hari puasa Ramadan (jika ada). Saat yakin suci nanti, segera mandi wajib.",
            "Catatan & Persediaan Suci",
            "Jangan lupa catat tarikh haid & hari puasa Ramadan (jika ada). Apabila yakin suci nanti, segeralah mandi wajib.",
            "Track Gently & Prepare for Ghusl",
            "Log your cycle dates and any missed Ramadan fasts. Once clearly pure, perform ghusl to resume prayer."
        )
    )

    private val pregnancyMessages = listOf(
        LocalizedMsg(
            "Amanah yang Sangat Mulia",
            "QS. Luqman: 14 memuliakan ibu yang mengandung dalam lemah bertambah-tambah. Istirahatmu juga bagian dari ibadah.",
            "Amanah yang Sangat Mulia",
            "QS. Luqman: 14 memuliakan ibu yang mengandung dalam lemah bertambah-tambah. Rehatmu juga ibadah.",
            "A Deeply Honored Trust",
            "Quran 31:14 honors mothers carrying life in weakness upon weakness. Your rest is part of worship."
        ),
        LocalizedMsg(
            "Doa Nabi Zakaria Hari Ini",
            "Robbi hab lī mil ladunka dzurriyyatan ṭayyibah (QS. Ali 'Imran: 38). Sempatkan berdoa untuk kesehatan & kebaikan si kecil.",
            "Doa Nabi Zakaria Hari Ini",
            "Robbi hab lī mil ladunka dzurriyyatan ṭayyibah (QS. Ali 'Imran: 38). Titipkan doa kebaikan untuk si kecil.",
            "Prophet Zakariya's Dua",
            "My Lord, grant me good offspring from Yourself (Quran 3:38). Whisper a prayer for your baby today."
        ),
        LocalizedMsg(
            "Keringanan Salat Saat Hamil",
            "Bila berat berdiri atau sujud, salatlah sambil duduk atau sesuai kemampuan (HR. Bukhari 1117). Pahalanya tetap sempurna.",
            "Kelonggaran Solat Semasa Hamil",
            "Jika sukar berdiri atau sujud, solatlah sambil duduk mengikut kemampuan (HR. Bukhari 1117).",
            "Ease in Prayer",
            "If standing or bowing is hard, pray seated as able (Sahih al-Bukhari 1117). Full reward remains."
        ),
        LocalizedMsg(
            "Allah Menghendaki Kemudahan",
            "Yurīdullāhu bikumul-yusra wa lā yurīdu bikumul-'usr (QS. Al-Baqarah: 185). Jaga minum, nutrisi, dan istirahatmu.",
            "Allah Menghendaki Kemudahan",
            "Yurīdullāhu bikumul-yusra wa lā yurīdu bikumul-'usr (QS. Al-Baqarah: 185). Jaga hidrasi & rehatmu.",
            "Allah Intends Ease for You",
            "Allah intends ease and not hardship (Quran 2:185). Prioritize fluids, nourishment, and calm."
        ),
        LocalizedMsg(
            "Doa Penyejuk Mata",
            "Rabbanā hab lanā min azwājinā wa dzurriyyātinā qurrata a'yun (QS. Al-Furqan: 74). Ajak pasangan berdoa bersama hari ini.",
            "Doa Penyejuk Mata",
            "Rabbanā hab lanā min azwājinā wa dzurriyyātinā qurrata a'yun (QS. Al-Furqan: 74). Ajak pasangan berdoa bersama.",
            "Comfort to Your Eyes",
            "Our Lord, grant us spouses and offspring who comfort our eyes (Quran 25:74)."
        ),
        LocalizedMsg(
            "Doa Kemudahan Persalinan",
            "Allāhumma lā sahla illā mā ja'altahu sahlā. Perbanyak selawat & tawakal sambil menyambut hari bahagia.",
            "Doa Kemudahan Bersalin",
            "Allāhumma lā sahla illā mā ja'altahu sahlā. Perbanyakkan selawat & tawakal menjelang kelahiran.",
            "Dua for Ease in Delivery",
            "O Allah, nothing is easy except what You make easy. Lean into salawat and tawakkul today."
        ),
        LocalizedMsg(
            "Kasih Sayang Allah (QS. Maryam: 25)",
            "Sebagaimana Allah menghibur Maryam dengan ketenangan dan nutrisi terbaik, rawat tubuh dan hatimu dengan lembut hari ini.",
            "Kasih Sayang Allah (QS. Maryam: 25)",
            "Sebagaimana Allah menenangkan Maryam dengan nutrisi terbaik, rawat tubuh & hatimu dengan lembut hari ini.",
            "Tender Care (Quran 19:25)",
            "Just as Allah comforted Maryam with nourishment and calm, tend gently to your body and heart today."
        )
    )

    private val postpartumMessages = listOf(
        LocalizedMsg(
            "Selamat atas Amanah Barumu",
            "Alḥamdulillāhilladzī bini'matihi tatimmuṣ-ṣāliḥāt. Semoga ibu dan si kecil senantiasa sehat dalam lindungan Allah.",
            "Tahniah atas Amanah Baharu",
            "Alḥamdulillāhilladzī bini'matihi tatimmuṣ-ṣāliḥāt. Semoga ibu & bayi sentiasa dalam lindungan Allah.",
            "Blessings on Your Newborn",
            "All praise is due to Allah by Whose favor good things are completed. Wishing you and baby gentle healing."
        ),
        LocalizedMsg(
            "Doa Perlindungan untuk Bayi",
            "U'īdzuka bikalimātillāhit-tāmmah… (HR. Bukhari 3371). Bisikkan doa perlindungan sambil memeluk si kecil hari ini.",
            "Doa Perlindungan untuk Bayi",
            "U'īdzuka bikalimātillāhit-tāmmah… (HR. Bukhari 3371). Bisikkan doa perlindungan sambil mendakap bayi.",
            "Dua of Protection for Baby",
            "Seek refuge for your newborn in Allah's perfect words (Bukhari 3371) as you hold them close."
        ),
        LocalizedMsg(
            "Sesuai Kesanggupanmu",
            "Lā yukallifullāhu nafsan illā wus'ahā (QS. Al-Baqarah: 286). Di masa begadang & pemulihan, cukupkan amalan sesuai tenagamu.",
            "Mengikut Kemampuanmu",
            "Lā yukallifullāhu nafsan illā wus'ahā (QS. Al-Baqarah: 286). Dalam fasa pemulihan, memadailah mengikut tenaga.",
            "Within Your Capacity",
            "Allah does not burden a soul beyond its capacity (Quran 2:286). Small whispers of dhikr are plenty right now."
        ),
        LocalizedMsg(
            "Doa Kesembuhan & Kekuatan",
            "Allāhumma rabban-nās, isyfi antasy-syāfī… (HR. Bukhari 5675). Beri waktu tubuhmu pulih — itu bagian dari syukur.",
            "Doa Kesembuhan & Kekuatan",
            "Allāhumma rabban-nās, isyfi antasy-syāfī… (HR. Bukhari 5675). Berehat secukupnya ialah tanda syukur.",
            "Dua for Healing & Strength",
            "O Allah, Lord of mankind, heal completely (Bukhari 5675). Resting to recover is gratitude."
        ),
        LocalizedMsg(
            "Tidak Harus Tunggu 40 Hari",
            "Bila darah nifas sudah benar-benar berhenti sebelum hari ke-40, langsung mandi wajib dan kembali salat dengan tenang.",
            "Tidak Perlu Tunggu 40 Hari",
            "Jika darah nifas berhenti awal sebelum hari ke-40, terus mandi wajib dan kembali solat dengan tenang.",
            "Purity Before Day 40",
            "If postpartum bleeding genuinely stops before day 40, perform ghusl and resume prayer right away."
        ),
        LocalizedMsg(
            "Zikir Ringan Saat Menyusui",
            "Temani momen menyusui & istirahat dengan tasbih, tahmid, atau murottal lembut yang menenangkan ibu dan bayi.",
            "Zikir Ringan Semasa Menyusu",
            "Temani detik menyusu & rehat dengan tasbih, tahmid atau murottal lembut yang menenangkan bayi.",
            "Gentle Dhikr While Nursing",
            "Keep soft tasbih or soothing recitation nearby to calm both mother and newborn during feeds."
        ),
        LocalizedMsg(
            "Doa Syukur QS. Al-Ahqaf: 15",
            "Berdoalah agar Allah melimpahkan syukur serta kebaikan bagi dirimu, orang tuamu, dan keturunanmu.",
            "Doa Syukur QS. Al-Ahqaf: 15",
            "Berdoalah agar Allah melimpahkan syukur serta kebaikan buat dirimu dan zuriatmu.",
            "Gratitude (Quran 46:15)",
            "Ask Allah to inspire gratitude and righteousness in you and your offspring."
        )
    )

    /**
     * Returns a faith-based daily message **only** when the user is currently logging an active
     * PERIOD, PREGNANCY, or POSTPARTUM state. Returns null in all other cases.
     */
    fun dailySpiritualMessage(
        state: JourneyState,
        today: LocalDate = LocalDate.now(),
        lang: AppLanguage = AppLanguage.INDONESIAN
    ): SpiritualMessage? {
        if (state.gender != JourneyGender.FEMALE || !state.journeyReminders) return null
        val activeKind = state.active(today)?.kind ?: return null
        val pool = when (activeKind) {
            JourneyKind.PERIOD -> periodMessages
            JourneyKind.PREGNANCY -> pregnancyMessages
            JourneyKind.POSTPARTUM -> postpartumMessages
        }
        val idx = (today.dayOfYear - 1).coerceAtLeast(0) % pool.size
        return pool[idx].resolve(lang)
    }

    fun next(state: JourneyState, today: LocalDate = LocalDate.now()): Reminder? {
        if (state.gender != JourneyGender.FEMALE || !state.journeyReminders) return null
        val active = state.active(today)
        return when (active?.kind) {
            JourneyKind.PREGNANCY -> active.due?.takeUnless { it < today }?.let {
                Reminder(JourneyKind.PREGNANCY, it, it.minusDays(7))
            }
            JourneyKind.POSTPARTUM -> active.start.plusDays(7).takeIf { it >= today }?.let {
                Reminder(JourneyKind.POSTPARTUM, it, it)
            }
            JourneyKind.PERIOD -> null // Wait for the user to record the end of the current period.
            null -> state.predictedPeriod(today)?.takeUnless { it < today }?.let {
                Reminder(JourneyKind.PERIOD, it, it.minusDays(2))
            }
        }
    }

    private fun pending(context: Context) = PendingIntent.getBroadcast(
        context, REQUEST, Intent(context, JourneyReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun spiritualPending(context: Context) = PendingIntent.getBroadcast(
        context, SPIRITUAL_REQUEST, Intent(context, JourneyDailySpiritualReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun schedule(context: Context, state: JourneyState = PersonalJourneyStore.from(context).state.value) {
        val app = context.applicationContext
        val alarms = app.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = pending(app)
        val spiritualIntent = spiritualPending(app)
        runCatching {
            alarms.cancel(intent)
            alarms.cancel(spiritualIntent)
            val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            if (!state.journeyReminders || state.gender != JourneyGender.FEMALE) {
                nm?.cancel(NOTIFICATION)
                nm?.cancel(SPIRITUAL_NOTIFICATION)
                return@runCatching
            }
            // 1. Schedule milestone reminder (H-2 period estimate, H-7 due date, day 7 postpartum).
            var reminder = next(state)
            if (reminder != null) {
                val last = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("last", null)
                if (last == reminder.key) {
                    reminder = if (reminder.kind == JourneyKind.PERIOD) next(state, reminder.date.plusDays(1)) else null
                }
                if (reminder != null) {
                    val at = reminder.notifyOn.atTime(LocalTime.of(9, 0)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    val trigger = maxOf(at, System.currentTimeMillis() + 60_000L)
                    if (Build.VERSION.SDK_INT >= 23) alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, intent)
                    else alarms.set(AlarmManager.RTC_WAKEUP, trigger, intent)
                }
            }
            // 2. Schedule daily faith-based reminder ONLY while active condition is logged.
            val active = state.active(LocalDate.now())
            if (active == null) {
                nm?.cancel(SPIRITUAL_NOTIFICATION)
            } else {
                val now = System.currentTimeMillis()
                val today = LocalDate.now()
                val time = LocalTime.of(9, 30)
                val todayAt = today.atTime(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                val trigger = if (todayAt > now + 60_000L) todayAt
                else today.plusDays(1).atTime(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                if (Build.VERSION.SDK_INT >= 23) alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, spiritualIntent)
                else alarms.set(AlarmManager.RTC_WAKEUP, trigger, spiritualIntent)
            }
        }
    }

    fun deliver(context: Context) {
        val app = context.applicationContext
        val reminder = next(PersonalJourneyStore.from(app).state.value) ?: return
        val today = LocalDate.now()
        if (today < reminder.notifyOn || today > reminder.date) {
            schedule(app)
            return
        }
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString("last", null) == reminder.key) return
        if (!canPost(app)) return
        val lang = AppLanguageStore.from(app).current()
        fun localized(id: String, en: String, ms: String) = when (lang) {
            AppLanguage.INDONESIAN -> id
            AppLanguage.ENGLISH -> en
            AppLanguage.MALAY -> ms
        }
        val title = localized("Pengingat pribadi", "Personal reminder", "Peringatan peribadi")
        val body = when (reminder.kind) {
            JourneyKind.PERIOD -> localized("Perkiraan haidmu sudah dekat. Buka Sāat untuk melihat kalender.", "Your estimated period is approaching. Open Sāat to view your calendar.", "Anggaran haid anda semakin dekat. Buka Sāat untuk melihat kalendar.")
            JourneyKind.PREGNANCY -> localized("Perkiraan persalinanmu sudah dekat. Buka panduan kehamilan.", "Your estimated due date is approaching. Open your pregnancy guide.", "Anggaran bersalin semakin dekat. Buka panduan kehamilan.")
            JourneyKind.POSTPARTUM -> localized("Sudah seminggu sejak tanggal nifas yang dicatat. Tinjau catatanmu di Sāat.", "It has been a week since your logged postpartum start. Review your entry in Sāat.", "Sudah seminggu sejak tarikh mula nifas yang dicatat. Semak catatan di Sāat.")
        }
        postPrivateNotification(app, NOTIFICATION, title, body, lang)
        prefs.edit().putString("last", reminder.key).apply()
        if (reminder.kind == JourneyKind.PERIOD) schedule(app)
    }

    fun deliverDailySpiritual(context: Context) {
        val app = context.applicationContext
        val state = PersonalJourneyStore.from(app).state.value
        val today = LocalDate.now()
        val lang = AppLanguageStore.from(app).current()
        // Strictly refuse to deliver outside active PERIOD, PREGNANCY, or POSTPARTUM.
        val message = dailySpiritualMessage(state, today, lang) ?: run {
            (app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.cancel(SPIRITUAL_NOTIFICATION)
            return
        }
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = "${state.active(today)?.kind}:$today"
        if (prefs.getString("last_spiritual", null) == key) {
            schedule(app, state)
            return
        }
        if (!canPost(app)) {
            schedule(app, state)
            return
        }
        postPrivateNotification(app, SPIRITUAL_NOTIFICATION, message.title, message.body, lang)
        prefs.edit().putString("last_spiritual", key).apply()
        schedule(app, state)
    }

    private fun canPost(app: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(app).areNotificationsEnabled()
    }

    private fun postPrivateNotification(
        app: Context,
        id: Int,
        title: String,
        body: String,
        lang: AppLanguage
    ) {
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelName = when (lang) {
            AppLanguage.INDONESIAN -> "Pengingat pribadi"
            AppLanguage.ENGLISH -> "Personal reminders"
            AppLanguage.MALAY -> "Peringatan peribadi"
        }
        val lockText = when (lang) {
            AppLanguage.INDONESIAN -> "Buka Sāat untuk melihat pengingat."
            AppLanguage.ENGLISH -> "Open Sāat to view your reminder."
            AppLanguage.MALAY -> "Buka Sāat untuk melihat peringatan."
        }
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, channelName, NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val open = PendingIntent.getActivity(
            app, id,
            Intent(app, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse("saat://today")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val publicVersion = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.saat_status_icon)
            .setContentTitle(channelName)
            .setContentText(lockText)
            .build()
        val notification = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.saat_status_icon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { manager.notify(id, notification) }
    }
}

class JourneyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        JourneyReminderScheduler.deliver(context)
    }
}

class JourneyDailySpiritualReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        JourneyReminderScheduler.deliverDailySpiritual(context)
    }
}
