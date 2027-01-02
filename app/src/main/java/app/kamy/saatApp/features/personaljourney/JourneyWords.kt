package app.kamy.saatApp.features.personaljourney

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val journeyWords = mapOf(
    "periodGuideTitle" to listOf("Panduan saat haid", "Guide during menstruation", "Panduan semasa haid"),
    "periodGuideSubtitle" to listOf("Amalan yang bisa dilakukan hari ini", "Worship options for today", "Amalan yang boleh dilakukan hari ini"),
    "periodHeroTitle" to listOf("Tetap dekat dengan Allah", "Stay close to Allah", "Terus dekat dengan Allah"),
    "periodHeroSubtitle" to listOf("Pilihan amalan selama haid.", "Worship options during menstruation.", "Pilihan amalan semasa haid."),
    "periodActions" to listOf("Amalan yang bisa dilakukan", "Worship options", "Amalan yang boleh dilakukan"),
    "periodDuaSubtitle" to listOf("Baca doa dan zikir harian", "Read daily duas and dhikr", "Baca doa dan zikir harian"),
    "periodListen" to listOf("Dengarkan Al-Quran", "Listen to the Quran", "Dengar al-Quran"),
    "periodListenSubtitle" to listOf("Putar murottal", "Listen to recitation", "Dengar bacaan murottal"),
    "periodCharity" to listOf("Sedekah", "Charity", "Sedekah"),
    "periodCharitySubtitle" to listOf("Amal kebaikan", "Acts of kindness", "Amal kebaikan"),
    "periodCharityInfo" to listOf("Sedekah dapat dilakukan sesuai kemampuan, termasuk melalui bantuan dan perbuatan baik.", "Give charity according to your means, including through help and good deeds.", "Bersedekah mengikut kemampuan, termasuk melalui bantuan dan perbuatan baik."),
    "periodNotes" to listOf("Catatan ibadah", "Worship notes", "Catatan ibadah"),
    "periodQada" to listOf("Qada puasa Ramadan", "Ramadan fasts to make up", "Qada puasa Ramadan"),
    "periodQadaSubtitle" to listOf("Catat puasa yang perlu diganti", "Track fasts to make up", "Catat puasa yang perlu diganti"),
    "periodDifferences" to listOf("Pelajari panduan dan perbedaan pendapat", "Read guidance and differing views", "Pelajari panduan dan perbezaan pendapat"),
    "cycleSummary" to listOf("Ringkasan siklus", "Cycle summary", "Ringkasan kitaran"),
    "cycleDays" to listOf("Panjang siklus", "Cycle length", "Panjang kitaran"),
    "periodDays" to listOf("Durasi haid", "Period duration", "Tempoh haid"),
    "currentCycle" to listOf("Siklus saat ini", "Current cycle", "Kitaran semasa"),
    "periodStartedToday" to listOf("Haid dimulai hari ini", "Period started today", "Haid bermula hari ini"),
    "periodDayNumber" to listOf("Hari ke-%s", "Day %s", "Hari ke-%s"),
    "pregnancyWeekNumber" to listOf("Minggu ke-%s", "Week %s", "Minggu ke-%s"),
    "pregnancyGuideTitle" to listOf("Panduan saat hamil", "Pregnancy guide", "Panduan semasa hamil"),
    "postpartumGuideTitle" to listOf("Panduan saat nifas", "Postpartum guide", "Panduan semasa nifas"),
    "pregnancyGuideSubtitle" to listOf("Amalan dan keringanan saat hamil", "Worship and accommodations during pregnancy", "Amalan dan kelonggaran semasa hamil"),
    "postpartumGuideSubtitle" to listOf("Amalan dan panduan bersuci saat nifas", "Worship and purification guidance during nifas", "Amalan dan panduan bersuci semasa nifas"),
    "maternalActions" to listOf("Panduan ibadah", "Worship guidance", "Panduan ibadah"),
    "maternalNotes" to listOf("Catatan perjalanan", "Journey records", "Catatan perjalanan"),
    "maternalPrayerSubtitle" to listOf("Salat dan bersuci sesuai kondisi", "Prayer and purification guidance", "Solat dan bersuci mengikut keadaan"),
    "maternalFastSubtitle" to listOf("Puasa, qada, dan fidyah", "Fasting, make-up fasts and fidyah", "Puasa, qada dan fidyah"),
    "endConditionInfo" to listOf("Catatan kondisi aktif akan diakhiri hari ini. Riwayat tetap tersimpan.", "The active condition will end today. Your history will be kept.", "Catatan keadaan aktif akan ditamatkan hari ini. Sejarah kekal disimpan."),
    "periodStarted" to listOf("Haid sedang berlangsung", "Period in progress", "Haid sedang berlangsung"),
    "exploreWorship" to listOf("Jelajahi ibadah", "Explore worship", "Terokai ibadah"),
    "worshipIntro" to listOf("Panduan dan alat ibadah harian", "Daily worship guides and tools", "Panduan dan alat ibadah harian"),
    "prayerGuide" to listOf("Panduan shalat", "Prayer guides", "Panduan solat"),
    "prayerGuideDesc" to listOf("Kiblat, sunnah, dan panduan shalat", "Qibla, sunnah and prayer guides", "Kiblat, sunat dan panduan solat"),
    "audioQuran" to listOf("Audio Quran", "Quran audio", "Audio Quran"),
    "audioQuranDesc" to listOf("Dengarkan bacaan Al-Quran", "Listen to Quran recitations", "Dengar bacaan al-Quran"),
    "islamGuide" to listOf("Panduan Islam", "Islamic guides", "Panduan Islam"),
    "islamGuideDesc" to listOf("Haji, umrah, dan ensiklopedia", "Hajj, Umrah and encyclopedia", "Haji, umrah dan ensiklopedia"),
    "islamCalculator" to listOf("Kalkulator Islam", "Islamic calculators", "Kalkulator Islam"),
    "islamCalculatorDesc" to listOf("Zakat, fidyah, dan waris", "Zakat, fidyah and inheritance", "Zakat, fidyah dan faraid"),
    "qadaFidyah" to listOf("Qada & Fidyah", "Qadha & Fidyah", "Qada dan Fidyah"),
    "chooseCondition" to listOf("Pilih kondisi", "Choose a condition", "Pilih keadaan"),
    "cycleLength" to listOf("Panjang siklus (hari)", "Cycle length (days)", "Panjang kitaran (hari)"),
    "cycleLengthHint" to listOf("Digunakan sampai tersedia riwayat siklus yang cukup.", "Used until enough cycle history is available.", "Digunakan sehingga sejarah kitaran mencukupi."),
    "journeyReminder" to listOf("Pengingat pribadi", "Personal reminders", "Peringatan peribadi"),
    "journeyReminderInfo" to listOf("Pengingat harian berbasis agama saat haid, hamil, atau nifas aktif, serta pengingat perkiraan haid, persalinan, dan check-in nifas.", "Daily faith-based reminders during active period, pregnancy, or postpartum, plus estimated period, due date, and postpartum check-ins.", "Peringatan harian berteraskan agama semasa haid, hamil, atau nifas aktif, serta anggaran haid, tarikh bersalin, dan semakan nifas."),
    "journeyReminderInSettings" to listOf("Pengingat pribadi & jeda adzan kini diatur di Akun → Notifikasi.", "Personal reminders & adhan pause are now managed in Account → Notifications.", "Peringatan peribadi & jeda azan kini diurus di Akaun → Pemberitahuan."),
    "notificationPermission" to listOf("Aktifkan izin notifikasi", "Allow notifications", "Benarkan pemberitahuan"),
    "notificationSettings" to listOf("Buka pengaturan notifikasi", "Open notification settings", "Buka tetapan pemberitahuan"),
    "logStartToday" to listOf("Catat mulai hari ini", "Log start today", "Catat mula hari ini"),
    "selectDate" to listOf("Pilih tanggal", "Select date", "Pilih tarikh"),
    "travelDistanceCalculator" to listOf("Kalkulator jarak safar", "Travel distance calculator", "Kalkulator jarak musafir"),
    "radioStations" to listOf("Stasiun radio", "Radio stations", "Stesen radio"),
    "playing" to listOf("Sedang diputar", "Playing", "Sedang dimainkan"),
    "fiqhSchoolSelect" to listOf("Pilih mazhab fikih", "Select a school of jurisprudence", "Pilih mazhab fikah"),
    "fidyahResult" to listOf("Hasil perhitungan fidyah", "Fidyah calculation result", "Hasil kiraan fidyah"),
    "requiredPillars" to listOf("Rukun wajib", "Required rites", "Rukun wajib"),
    "prayerIntention" to listOf("Niat salat", "Prayer intention", "Niat solat"),
    "funeralPrayerConditions" to listOf("Syarat sah salat jenazah", "Conditions for funeral prayer", "Syarat sah solat jenazah"),
    "readingTitle" to listOf("Bacaan ibadah", "Worship reading", "Bacaan ibadah"),
    "readAll" to listOf("Lihat semua", "View all", "Lihat semua"),
    "close" to listOf("Tutup", "Close", "Tutup"),
    "setupCondition" to listOf("Atur kondisi saat ini", "Set current condition", "Tetapkan keadaan sekarang"),
    "transitionInfo" to listOf("Catatan aktif akan diakhiri sehari sebelum tanggal mulai baru. Lanjutkan?", "The current entry will end the day before the new start date. Continue?", "Catatan aktif akan tamat sehari sebelum tarikh mula baharu. Teruskan?"),
    "replaceActiveInfo" to listOf("Tanggal baru bertepatan atau lebih awal dari catatan aktif. Catatan aktif akan diganti dengan kondisi baru. Lanjutkan?", "The new date is on or before the active entry. The active entry will be replaced. Continue?", "Tarikh baharu sama atau lebih awal daripada catatan aktif. Catatan aktif akan digantikan. Teruskan?"),
    "selectDueFirst" to listOf("Pilih perkiraan tanggal lahir atau tanggal haid terakhir terlebih dahulu.", "Select the estimated due date or last menstrual period first.", "Pilih anggaran tarikh lahir atau tarikh haid terakhir dahulu."),
    "normal" to listOf("Tidak ada saat ini", "None right now", "Tiada buat masa ini"),
    "period" to listOf("Haid", "Period", "Haid"),
    "postpartum" to listOf("Nifas", "Postpartum", "Nifas"),
    "currentCondition" to listOf("Kondisi saat ini", "Current condition", "Keadaan sekarang"),
    "saveChanges" to listOf("Simpan perubahan", "Save changes", "Simpan perubahan"),
    "privateData" to listOf("Data pribadi", "Private data", "Data peribadi"),
    "privacySettings" to listOf("Pengaturan privasi", "Privacy settings", "Tetapan privasi"),
    "periodCalendar" to listOf("Kalender haid", "Period calendar", "Kalendar haid"),
    "periodHistory" to listOf("Riwayat siklus", "Cycle history", "Sejarah kitaran"),
    "cycleEstimate" to listOf("Perkiraan siklus", "Cycle estimate", "Anggaran kitaran"),
    "logged" to listOf("Tercatat", "Logged", "Direkodkan"),
    "estimated" to listOf("Perkiraan", "Estimated", "Anggaran"),
    "symptoms" to listOf("Gejala (opsional)", "Symptoms (optional)", "Gejala (pilihan)"),
    "cramps" to listOf("Kram", "Cramps", "Kejang"),
    "tired" to listOf("Lelah", "Fatigue", "Letih"),
    "headache" to listOf("Sakit kepala", "Headache", "Sakit kepala"),
    "logStart" to listOf("Catat mulai haid", "Log period start", "Catat mula haid"),
    "logEnd" to listOf("Catat selesai haid", "Log period end", "Catat tamat haid"),
    "confirmEnd" to listOf("Konfirmasi selesai", "Confirm end", "Sahkan tamat"),
    "endInfo" to listOf("Home akan kembali normal setelah dikonfirmasi.", "Home returns to normal after confirmation.", "Home kembali normal selepas pengesahan."),
    "changeDue" to listOf("Ubah tanggal", "Change date", "Ubah tarikh"),
    "worshipPeriod" to listOf("Salat saat haid", "Prayer during menstruation", "Solat semasa haid"),
    "worshipPregnancy" to listOf("Salat saat hamil", "Prayer during pregnancy", "Solat semasa hamil"),
    "worshipPostpartum" to listOf("Salat & bersuci saat nifas", "Prayer & purification postpartum", "Solat dan bersuci semasa nifas"),
    "fastingTopic" to listOf("Puasa & qada", "Fasting & make-up fasts", "Puasa dan qada"),
    "quranTopic" to listOf("Membaca Al-Qur’an", "Reading Quran", "Membaca al-Quran"),
    "prayerTopic" to listOf("Salat & bersuci", "Prayer & purification", "Solat dan bersuci"),
    "pregFasting" to listOf("Puasa saat hamil", "Fasting during pregnancy", "Puasa semasa hamil"),
    "prayerPeriodBody" to listOf("Saat haid, salat ditinggalkan dan tidak perlu diqada. Setelah haid selesai, lakukan mandi wajib sebelum kembali salat. Untuk perdarahan yang tidak biasa, tanyakan kepada ulama tentang istihadah.", "During menstruation, prayers are paused and do not need to be made up. Perform ghusl when menstruation ends before resuming prayer. Ask a scholar about unusual bleeding.", "Semasa haid, solat ditinggalkan dan tidak perlu diqada. Selepas haid tamat, mandi wajib sebelum kembali solat. Tanya ulama tentang pendarahan luar kebiasaan."),
    "prayerPregBody" to listOf("Salat tetap dijalankan selama mampu. Jika berdiri sulit atau tidak mampu, ada keringanan untuk salat sambil duduk atau sesuai kemampuan. Tanyakan tata caranya kepada ulama dan konsultasikan keluhan fisik dengan tenaga kesehatan.", "Prayer continues during pregnancy. If standing is not possible, prayer may be performed sitting or according to ability. Ask a trusted scholar about the form and a healthcare professional about physical symptoms.", "Solat diteruskan semasa hamil. Jika tidak mampu berdiri, solat boleh dilakukan sambil duduk atau mengikut kemampuan. Rujuk ulama tentang caranya dan petugas kesihatan tentang gejala fizikal."),
    "prayerPostBody" to listOf("Saat nifas, salat ditinggalkan selama darah yang dihukumi nifas masih ada. Ketika suci, mandi wajib dan kembali salat. Lama dan pola perdarahan dapat berbeda. Tanyakan kepada ulama jika ragu.", "During nifas, prayer is paused while bleeding is considered postpartum bleeding. When purified, perform ghusl and resume prayer. Bleeding patterns vary. Ask a scholar if unsure.", "Semasa nifas, solat ditinggalkan selagi darah dihukumkan nifas. Apabila suci, mandi wajib dan sambung solat. Corak pendarahan berbeza. Tanya ulama jika ragu."),
    "fastPeriodBody" to listOf("Puasa wajib yang ditinggalkan karena haid diganti setelah Ramadan. Salat yang ditinggalkan saat haid tidak perlu diqada. Catat hari puasa yang perlu diganti sesuai kebutuhanmu.", "Make up obligatory fasts missed due to menstruation after Ramadan. Prayers missed during menstruation are not made up. Keep a note of the fasting days you need to make up.", "Puasa wajib yang ditinggalkan kerana haid diganti selepas Ramadan. Solat yang ditinggalkan semasa haid tidak perlu diqada. Catat hari puasa yang perlu diganti."),
    "fastPregBody" to listOf("Kehamilan dapat menjadi alasan mengambil keringanan puasa bila ada kekhawatiran terhadap kesehatan ibu atau bayi. Bicarakan risiko puasa dengan tenaga kesehatan. Ketentuan qada dan fidyah berbeda menurut pendapat fikih, jadi tanyakan kepada ulama yang dipercaya.", "Pregnancy may qualify for a fasting concession when there are concerns about the mother or baby. Discuss fasting risks with a healthcare professional. Guidance on make-up fasts and fidyah varies by school, so consult a trusted scholar.", "Kehamilan boleh memberi rukhsah puasa apabila dikhuatiri kesihatan ibu atau bayi. Bincangkan risiko dengan petugas kesihatan. Ketetapan qada dan fidyah berbeza mengikut pandangan fikah, jadi rujuk ulama."),
    "fastPostBody" to listOf("Puasa wajib yang terlewat karena nifas perlu diganti. Jika menyusui atau pemulihan memengaruhi kemampuan berpuasa, konsultasikan dengan tenaga kesehatan dan ulama tentang pilihan yang sesuai.", "Obligatory fasts missed because of nifas need to be made up. If breastfeeding or recovery affects fasting, consult a healthcare professional and a scholar about suitable options.", "Puasa wajib yang tertinggal kerana nifas perlu diganti. Jika penyusuan atau pemulihan menjejaskan kemampuan berpuasa, rujuk petugas kesihatan dan ulama."),
    "quranBody" to listOf("Doa dan zikir tetap dapat diamalkan. Pandangan ulama tentang membaca atau menyentuh mushaf saat haid atau nifas berbeda. Pelajari pendapat mazhab yang kamu ikuti bersama ulama yang dipercaya.", "Dua and dhikr remain available. Scholars differ on Quran recitation and touching the mushaf during menstruation or nifas. Consult a trusted scholar about your school of practice.", "Doa dan zikir boleh diamalkan. Pandangan ulama tentang membaca atau menyentuh mushaf semasa haid atau nifas berbeza. Rujuk ulama tentang mazhab yang diikuti."),
    "openCalendar" to listOf("Buka kalender haid", "Open period calendar", "Buka kalendar haid"),
    "recordBirthInfo" to listOf("Masukkan tanggal persalinan untuk memulai catatan nifas.", "Enter the birth date to start a postpartum entry.", "Masukkan tarikh bersalin untuk memulakan catatan nifas."),
    "personal" to listOf("Perjalanan pribadi", "Personal journey", "Perjalanan peribadi"),
    "gender" to listOf("Jenis kelamin", "Gender", "Jantina"),
    "selectGender" to listOf("Pilih jenis kelamin", "Select gender", "Pilih jantina"),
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
    "genderIntro" to listOf("Pilih jenis kelamin untuk menyesuaikan pengalamanmu.", "Select your gender to personalize your experience.", "Pilih jantina untuk menyesuaikan pengalaman anda."),
    "journeyIntro" to listOf("Pilih kondisi yang ingin kamu catat.", "Choose a journey to log.", "Pilih keadaan yang ingin anda catat."),
    "dueOption" to listOf("Perkiraan tanggal lahir", "Estimated due date", "Anggaran tarikh lahir"),
    "lmp" to listOf("Awal haid terakhir", "Last menstrual period", "Haid terakhir bermula"),
    "dateIntro" to listOf("Tambahkan tanggal agar perkembangan dapat ditampilkan. Bisa diisi nanti.", "Add a date to display progress. You can do this later.", "Tambah tarikh untuk memaparkan perkembangan. Boleh diisi kemudian."),
    "personalIntro" to listOf("Sesuaikan pengalaman ibadahmu. Pilihan ini bisa diubah kapan saja di More.", "Personalize your worship experience. You can change this anytime in More.", "Sesuaikan pengalaman ibadah anda. Pilihan ini boleh diubah bila-bila masa di Lagi."),
    "chooseJourney" to listOf("Perjalanan saat ini", "Current journey", "Perjalanan sekarang"),
    "pregnancy" to listOf("Kehamilan", "Pregnancy", "Kehamilan"),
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
    "privacy" to listOf("Catatan disimpan di perangkat. Cadangan cloud dapat diaktifkan di pengaturan akun.", "Entries are stored on this device. You can enable cloud backup in account settings.", "Catatan disimpan pada peranti. Sandaran awan boleh diaktifkan dalam tetapan akaun."),
    "predicted" to listOf("Perkiraan haid", "Estimated period", "Anggaran haid"),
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

@Composable
internal fun journeyShortDate(date: LocalDate): String {
    val context = LocalContext.current
    val language by AppLanguageStore.from(context).currentFlow.collectAsStateWithLifecycle()
    val locale = when (language) {
        AppLanguage.INDONESIAN -> Locale.forLanguageTag("id")
        AppLanguage.ENGLISH -> Locale.ENGLISH
        AppLanguage.MALAY -> Locale.forLanguageTag("ms")
    }
    return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
}

@Composable
internal fun journeyLanguageTag(): String {
    val language by AppLanguageStore.from(LocalContext.current).currentFlow.collectAsStateWithLifecycle()
    return when (language) {
        AppLanguage.INDONESIAN -> "id"
        AppLanguage.ENGLISH -> "en"
        AppLanguage.MALAY -> "ms"
    }
}
