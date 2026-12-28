package app.kamy.saatApp.features.personaljourney

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore

private val journeyWords = mapOf(
    "personal" to listOf("Perjalanan pribadi", "Personal journey", "Perjalanan peribadi"),
    "gender" to listOf("Jenis kelamin", "Gender", "Jantina"),
    "noAnswer" to listOf("Tidak ingin menjawab", "Prefer not to say", "Tidak mahu menjawab"),
    "unspecified" to listOf("Tidak dipilih", "Not selected", "Tidak dipilih"),
    "male" to listOf("Laki-laki", "Male", "Lelaki"),
    "female" to listOf("Perempuan", "Female", "Perempuan"),
    "periodInfo" to listOf("Pelajari rujukan tentang haid dan bersuci. Untuk pertanyaan tentang salat, puasa, atau perdarahan di luar kebiasaan, tanyakan kepada ulama yang kamu percaya.", "Explore references on menstruation and purification. Ask a trusted scholar about prayer, fasting, or bleeding outside your usual pattern.", "Baca rujukan tentang haid dan bersuci. Rujuk ulama yang dipercayai untuk soalan tentang solat, puasa atau pendarahan di luar kebiasaan."),
    "pregnancyInfo" to listOf("Baca rujukan puasa dan diskusikan pilihan ibadah saat hamil bersama ulama yang kamu percaya. Untuk keputusan kesehatan, hubungi tenaga kesehatan.", "Read the fasting references and discuss worship during pregnancy with a trusted scholar. Contact a healthcare professional for health decisions.", "Baca rujukan puasa dan bincangkan ibadah semasa hamil dengan ulama yang dipercayai. Hubungi petugas kesihatan untuk keputusan kesihatan."),
    "postpartumInfo" to listOf("Baca rujukan tentang nifas dan tanyakan kepada ulama tentang bersuci, salat, dan puasa sesuai keadaanmu. Tenaga kesehatan dapat membantu pertanyaan tentang pemulihan.", "Read the postpartum reference and ask a trusted scholar about purification, prayer, and fasting for your situation. A healthcare professional can help with recovery questions.", "Baca rujukan nifas dan tanya ulama tentang bersuci, solat dan puasa mengikut keadaan anda. Petugas kesihatan boleh membantu dengan soalan pemulihan."),
    "markEnded" to listOf("Sudah selesai", "Already ended", "Sudah tamat"),
    "worshipGuide" to listOf("Panduan ibadah", "Worship guide", "Panduan ibadah"),
    "pregnancyWorship" to listOf("Ibadah saat hamil", "Worship during pregnancy", "Ibadah semasa hamil"),
    "purification" to listOf("Nifas & bersuci", "Postpartum & purification", "Nifas dan bersuci"),
    "fastingQada" to listOf("Puasa & qada", "Fasting & make-up fasts", "Puasa dan qada"),
    "duaDhikr" to listOf("Doa & zikir", "Dua & dhikr", "Doa dan zikir"),
    "recovery" to listOf("Panduan pemulihan", "Recovery resources", "Panduan pemulihan"),
    "notes" to listOf("Tulis catatan", "Write a note", "Tulis catatan"),
    "notesHint" to listOf("Catatan pribadi (opsional)", "Private note (optional)", "Catatan peribadi (pilihan)"),
    "journeyNotes" to listOf("Catatan perjalanan", "Journey notes", "Catatan perjalanan"),
    "changeDate" to listOf("Ubah tanggal", "Change date", "Ubah tarikh"),
    "endPostpartum" to listOf("Catat selesai nifas", "End postpartum entry", "Catat tamat nifas"),
    "confirmBirthTitle" to listOf("Catat persalinan", "Record birth", "Catat kelahiran"),
    "birthInfo" to listOf("Perjalanan nifas dimulai setelah dikonfirmasi.", "Your postpartum entry starts after confirmation.", "Catatan nifas bermula selepas pengesahan."),
    "groupPrayer" to listOf("Salat", "Prayer", "Solat"),
    "groupPrayerDesc" to listOf("Kiblat, salat sunnah, jamak & qasar", "Qibla, sunnah prayers, combining and shortening", "Kiblat, solat sunat, jamak dan qasar"),
    "groupDhikr" to listOf("Doa & zikir", "Dua & dhikr", "Doa & zikir"),
    "groupDhikrDesc" to listOf("Doa harian, tasbih, Asmaul Husna", "Daily duas, tasbih, Asmaul Husna", "Doa harian, tasbih, Asmaul Husna"),
    "groupQuran" to listOf("Quran", "Quran", "Al-Quran"),
    "groupQuranDesc" to listOf("Baca, hafalan, dan tafsir ringkas", "Reading, memorization and brief tafsir", "Bacaan, hafazan dan tafsir ringkas"),
    "groupGuide" to listOf("Panduan", "Guides", "Panduan"),
    "groupGuideDesc" to listOf("Ensiklopedia, haji & umrah", "Encyclopedia, hajj & umrah", "Ensiklopedia, haji dan umrah"),
    "groupFinance" to listOf("Zakat & lainnya", "Zakat & more", "Zakat dan lain-lain"),
    "groupFinanceDesc" to listOf("Zakat, fidyah, waris", "Zakat, fidyah, inheritance", "Zakat, fidyah, faraid"),
    "quickAccess" to listOf("Akses cepat", "Quick access", "Akses pantas"),
    "ibadahIntro" to listOf("Temukan panduan dan alat ibadahmu", "Find your worship guides and tools", "Cari panduan dan alat ibadah anda"),
    "guideSubtitle" to listOf("Salat, puasa dan bersuci", "Prayer, fasting and purification", "Solat, puasa dan bersuci"),
    "genderIntro" to listOf("Opsional untuk menyesuaikan pengalamanmu.", "Optional, to personalize your experience.", "Pilihan untuk menyesuaikan pengalaman anda."),
    "journeyIntro" to listOf("Pilih kondisi yang ingin kamu catat.", "Choose a journey to log.", "Pilih keadaan yang ingin anda catat."),
    "dueOption" to listOf("Perkiraan tanggal lahir", "Estimated due date", "Anggaran tarikh lahir"),
    "lmp" to listOf("Awal haid terakhir", "Last menstrual period", "Haid terakhir bermula"),
    "dateIntro" to listOf("Tambahkan tanggal agar perkembangan dapat ditampilkan. Bisa diisi nanti.", "Add a date to display progress. You can do this later.", "Tambah tarikh untuk memaparkan perkembangan. Boleh diisi kemudian."),
    "personalIntro" to listOf("Sesuaikan pengalaman ibadahmu. Pilihan ini bisa diubah kapan saja di More.", "Personalize your worship experience. You can change this anytime in More.", "Sesuaikan pengalaman ibadah anda. Pilihan ini boleh diubah bila-bila masa di Lagi."),
    "chooseJourney" to listOf("Perjalanan saat ini", "Current journey", "Perjalanan sekarang"),
    "normal" to listOf("Seperti biasa", "Usual experience", "Seperti biasa"),
    "period" to listOf("Haid", "Period", "Haid"),
    "pregnancy" to listOf("Kehamilan", "Pregnancy", "Kehamilan"),
    "postpartum" to listOf("Nifas", "Postpartum", "Nifas"),
    "periodGuide" to listOf("Panduan haid", "Period guide", "Panduan haid"),
    "postpartumGuide" to listOf("Panduan nifas", "Postpartum guide", "Panduan nifas"),
    "todayJourney" to listOf("Perjalananmu", "Your journey", "Perjalanan anda"),
    "start" to listOf("Tanggal mulai", "Start date", "Tarikh mula"),
    "end" to listOf("Tanggal selesai", "End date", "Tarikh tamat"),
    "due" to listOf("Perkiraan persalinan", "Estimated due date", "Anggaran bersalin"),
    "optional" to listOf("Opsional", "Optional", "Pilihan"),
    "day" to listOf("Hari", "Day", "Hari"),
    "week" to listOf("Minggu", "Week", "Minggu"),
    "calendar" to listOf("Kalender perjalanan", "Journey calendar", "Kalendar perjalanan"),
    "guide" to listOf("Buka panduan", "Open guide", "Buka panduan"),
    "manage" to listOf("Kelola perjalanan", "Manage journey", "Urus perjalanan"),
    "history" to listOf("Riwayat", "History", "Sejarah"),
    "empty" to listOf("Belum ada catatan perjalanan.", "No journey entries yet.", "Belum ada catatan perjalanan."),
    "add" to listOf("Tambah catatan", "Add entry", "Tambah catatan"),
    "edit" to listOf("Edit", "Edit", "Sunting"),
    "save" to listOf("Simpan", "Save", "Simpan"),
    "next" to listOf("Lanjut", "Continue", "Teruskan"),
    "back" to listOf("Kembali", "Back", "Kembali"),
    "skip" to listOf("Lewati", "Skip", "Langkau"),
    "finish" to listOf("Tandai selesai hari ini", "End today", "Tandakan tamat hari ini"),
    "birth" to listOf("Catat kelahiran", "Record birth", "Catat kelahiran"),
    "birthDate" to listOf("Tanggal kelahiran", "Birth date", "Tarikh kelahiran"),
    "confirmBirth" to listOf("Mulai catatan nifas", "Start postpartum entry", "Mulakan catatan nifas"),
    "delete" to listOf("Hapus", "Delete", "Padam"),
    "deleteAll" to listOf("Hapus semua riwayat", "Delete all history", "Padam semua sejarah"),
    "deleteConfirm" to listOf("Hapus catatan ini dari perangkat? Tindakan ini tidak dapat dibatalkan.", "Delete this data from this device? This cannot be undone.", "Padam data ini daripada peranti? Tindakan ini tidak boleh dibuat asal."),
    "cancel" to listOf("Batal", "Cancel", "Batal"),
    "invalid" to listOf("Periksa tanggal. Catatan tidak boleh bertumpang tindih atau berada di masa depan.", "Check the dates. Entries cannot overlap or start in the future.", "Semak tarikh. Catatan tidak boleh bertindih atau bermula pada masa hadapan."),
    "privacy" to listOf("Catatan disimpan di perangkat ini. Kamu dapat menghapusnya kapan saja.", "Entries are stored on this device. You can delete them anytime.", "Catatan disimpan pada peranti ini. Anda boleh memadamnya bila-bila masa."),
    "predicted" to listOf("Perkiraan haid", "Estimated period", "Anggaran haid"),
    "logged" to listOf("Tercatat", "Logged", "Direkodkan"),
    "predictionNote" to listOf("Perkiraan berdasarkan riwayat dan tidak mengubah status secara otomatis.", "Estimates use your history and never change your status automatically.", "Anggaran menggunakan sejarah dan tidak mengubah status secara automatik."),
    "pauseTracker" to listOf("Jeda pelacak salat", "Pause prayer tracker", "Jeda penjejak solat"),
    "pauseReminders" to listOf("Jeda pengingat waktu salat", "Pause prayer-time reminders", "Jeda peringatan waktu solat"),
    "pauseInfo" to listOf("Berlaku saat haid atau nifas dicatat aktif. Jadwal salat tetap tersedia.", "Applies during a logged period or postpartum journey. Prayer times remain available.", "Terpakai semasa haid atau nifas direkodkan aktif. Waktu solat masih tersedia."),
    "paused" to listOf("Pelacak salat sedang dijeda", "Prayer tracker is paused", "Penjejak solat dijeda"),
    "pausedInfo" to listOf("Riwayat tetap tersimpan. Quran dan ibadah lainnya tetap dapat diakses.", "Your history is kept. Quran and other worship tools remain accessible.", "Sejarah kekal disimpan. Quran dan ibadah lain masih boleh diakses."),
    "free" to listOf("Tersedia gratis", "Available for free", "Tersedia percuma"),
    "guideIntro" to listOf("Baca sumber rujukan dan sesuaikan praktik dengan bimbingan ulama yang kamu percaya.", "Read the references and consult a trusted scholar about your practice.", "Baca sumber rujukan dan rujuk ulama yang dipercayai tentang amalan anda."),
    "reference" to listOf("Baca sumber", "Read source", "Baca sumber"),
    "noDue" to listOf("Tambahkan perkiraan persalinan", "Add an estimated due date", "Tambah anggaran bersalin"),
    "sourceHealth" to listOf("Informasi kesehatan dari WHO", "Health information from WHO", "Maklumat kesihatan daripada WHO"),
    "periodSource" to listOf("Al-Qur’an 2:222", "Quran 2:222", "Al-Quran 2:222"),
    "pregnancySource" to listOf("Al-Qur’an 2:184–185", "Quran 2:184–185", "Al-Quran 2:184–185"),
    "postpartumSource" to listOf("Jami’ at-Tirmidhi 139", "Jami’ at-Tirmidhi 139", "Jami’ at-Tirmidhi 139"),
)

@Composable
fun journeyText(key: String): String {
    val context = LocalContext.current
    val language by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    val index = when (language) {
        AppLanguage.INDONESIAN -> 0
        AppLanguage.ENGLISH -> 1
        AppLanguage.MALAY -> 2
    }
    return journeyWords[key]?.get(index) ?: key
}
