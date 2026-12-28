# Sāat — Paket aset Perjalanan Pribadi

Paket desain terpisah dari kode aplikasi. Semua layar perjalanan pribadi tetap gratis.

## Isi

- `illustrations/` memuat ilustrasi PNG transparan untuk haid, kehamilan, nifas, lentera membaca, lentera kalender, Quran terbuka, dan pengingat.
- `illustrations/optimized/` memuat versi 256, 384, dan 512 piksel dari tiap ilustrasi. Gunakan ukuran sesuai luas tampilan dan kepadatan layar.
- `app-icon/` memuat master ikon lentera yang dipilih, ikon 1024/512/192 piksel, foreground transparan, serta pasangan layer Android 432 piksel. Versi grayscale iOS disertakan sebagai bahan tinted.
- `ui-icons/svg/` memuat 51 ikon garis pada grid 24 × 24 dalam empat warna.
- `ui-icons/png/` memuat ikon yang sama pada 24, 48, 72, dan 96 piksel dalam empat warna, dengan latar transparan.
- `source-reference/` menyimpan ilustrasi Home dan ikon 3D yang sudah ada di proyek, sumber vektor Android, dan lembar desain layar.
- `illustrations/contact-sheet.png` dan `ui-icons/contact-sheet.png` memperlihatkan seluruh aset untuk review.

## Warna ikon

| Folder | Warna |
|---|---|
| active | #085E43 |
| inactive | #4E5364 |
| dark | #CDE7D5 |
| dark_active | #72C99A |

## Penempatan

| Layar | Aset |
|---|---|
| Home | day.webp / night.webp, quran-open, home, quran, ibadah, more |
| Home haid | journey-haid-hibiscus, haid, calendar |
| Home kehamilan | journey-kehamilan, kehamilan |
| Home nifas | journey-nifas, nifas |
| Onboarding | mascot-reading, mascot-calendar |
| Ibadah | salat, doa, zikir, sunnah, compass, fidyah, zakat, guide |
| More | user, language, calendar, bell, privacy, settings, theme |
| Tracker | prayer_rug, sunrise, sun, sunset, moon, check, pause |
| Pengingat | reminder-clock-calendar, bell, lock |
| Ikon aplikasi | icon-1024, android-foreground-432, android-background-432 |

Nama ikon memakai ejaan Inggris atau transliterasi agar stabil saat diintegrasikan. Varian selected pada navigasi menggunakan warna active atau dark_active. Latar pil navigasi dibuat oleh komponen UI.

## Catatan kesesuaian

Ikon aplikasi default berasal dari master pilihan sebelumnya. Ilustrasi baru direka ulang dari lembar desain, sehingga tidak identik piksel dengan ilustrasi pada gambar layar. Ikon garis dirancang ulang mengikuti gaya visual dan perlu ditinjau pada ukuran tampilan akhir. Sumber lama disertakan tanpa perubahan jika tersedia.

Layer Android merupakan bahan adaptive icon. Periksa mask launcher dan safe zone pada perangkat. Grayscale iOS merupakan bahan tinted yang masih perlu diperiksa melalui Xcode. Paket ini belum dipasang ke aplikasi.
