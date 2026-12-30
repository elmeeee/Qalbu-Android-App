import { writeFileSync } from 'node:fs'

const base = 'https://saatnya-hijra.web.app'
const pages = {
  id: {
    name: 'Bahasa Indonesia', privacy: 'Kebijakan Privasi', terms: 'Syarat & Ketentuan',
    home: 'Beranda', deletion: 'Hapus akun & data', updated: 'Diperbarui 30 Desember 2026',
    intro: 'Sāat membantu Anda menjalani ibadah harian. Halaman ini menjelaskan bagaimana data digunakan saat Anda memakai aplikasi dan situs.',
    privacySections: [
      ['Pengelola dan kontak', 'Sāat dikelola oleh KaMy Space yang bekerja sama dengan Meditation LLC. Untuk pertanyaan privasi atau permintaan terkait data, hubungi hello@elmee.my.'],
      ['Data yang diproses', 'Saat Anda masuk, kami memproses identitas akun seperti email, nama profil, dan ID pengguna. Jika sinkronisasi digunakan, data dapat mencakup penanda dan catatan Al-Quran, progres hafalan dan khatam, catatan shalat, zikir, pengaturan, serta catatan ibadah lain yang Anda buat. Data lokasi digunakan untuk menghitung waktu shalat. Lokasi manual berupa nama kota dapat disinkronkan.'],
      ['Data pribadi sensitif', 'Catatan haid, kehamilan, nifas dan skenario faraid disimpan di perangkat. Anda dapat memilih mengaktifkan cadangan sensitif di pengaturan akun untuk menyimpannya di Firebase. Anda dapat menonaktifkannya untuk menghapus salinan cloud kategori tersebut. Hindari memasukkan informasi sensitif yang tidak diperlukan.'],
      ['Tujuan dan penyedia layanan', 'Data digunakan untuk menyediakan fitur, memulihkan dan menyinkronkan progres, mengelola akun dan langganan, serta memahami penggunaan aplikasi. Firebase menyediakan autentikasi, penyimpanan dan analitik. Google Play dan RevenueCat membantu pemrosesan langganan. Pertanyaan yang Anda kirim ke fitur AI beserta konteks percakapan terkait dapat dikirim ke Groq untuk menghasilkan jawaban.'],
      ['Penyimpanan dan keamanan', 'Data akun disimpan selama diperlukan untuk menyediakan layanan. Akses data cloud dibatasi berdasarkan akun dan koneksi menggunakan enkripsi saat transit. Data lokal dan cadangan perangkat dapat tetap ada sampai dihapus. Penyedia layanan dapat memproses data di negara lain.'],
      ['Kontrol dan penghapusan', 'Anda dapat menghapus akun melalui pengaturan akun atau mengikuti halaman penghapusan akun. Penghapusan akun menghapus data cloud terkait yang dikelola aplikasi. Langganan Google Play perlu dikelola terpisah di Google Play. Untuk akses, koreksi atau permintaan privasi lainnya, hubungi kami.'],
      ['Perubahan', 'Kami akan memperbarui halaman ini ketika praktik berubah. Tanggal pembaruan ditampilkan di bagian atas.']
    ],
    termsSections: [
      ['Penyedia layanan', 'Sāat disediakan oleh KaMy Space yang bekerja sama dengan Meditation LLC. Dengan menggunakan Sāat, Anda menyetujui ketentuan ini dan kebijakan privasi.'],
      ['Penggunaan yang bertanggung jawab', 'Gunakan layanan secara sah dan hormati hak pihak lain. Jaga keamanan akun Anda. Jangan mencoba mengakses data orang lain, mengganggu layanan, atau menyalahgunakan fitur AI.'],
      ['Konten dan panduan', 'Konten ibadah dan jawaban AI disediakan untuk informasi. Periksa sumber dan konsultasikan pertanyaan agama kepada ahli yang Anda percaya. Perkiraan siklus dan kehamilan bukan diagnosis atau pengganti nasihat medis.'],
      ['Premium dan pembayaran', 'Fitur berbayar mengikuti harga, periode, dan ketentuan yang ditampilkan saat pembelian. Langganan yang diperpanjang otomatis dapat dikelola atau dibatalkan melalui Google Play. Pembatalan dan pengembalian dana mengikuti kebijakan platform dan hukum yang berlaku.'],
      ['Ketersediaan dan hak', 'Kami dapat memperbarui fitur untuk menjaga layanan. Hak atas konten dan merek tetap dimiliki pemiliknya. Tidak ada ketentuan yang membatasi hak konsumen yang tidak dapat dikesampingkan oleh hukum.'],
      ['Hubungi kami', 'Untuk pertanyaan tentang ketentuan ini, hubungi hello@elmee.my.']
    ]
  },
  en: {
    name: 'English', privacy: 'Privacy Policy', terms: 'Terms of Use',
    home: 'Home', deletion: 'Delete account & data', updated: 'Updated 30 December 2026',
    intro: 'Sāat supports your daily worship. This page explains how data is handled when you use the app and website.',
    privacySections: [
      ['Operator and contact', 'Sāat is managed by KaMy Space in collaboration with Meditation LLC. For privacy questions or data requests, contact hello@elmee.my.'],
      ['Data processed', 'When you sign in, we process account identifiers such as email, profile name and user ID. If sync is used, data may include Quran bookmarks and notes, memorization and khatam progress, prayer and dhikr records, settings and other worship records you create. Location is used to calculate prayer times. A manually selected city name may be synced.'],
      ['Sensitive personal data', 'Menstrual, pregnancy, postpartum and inheritance scenarios are stored on the device. You can choose sensitive backup in account settings to store them in Firebase. Turning it off deletes the cloud copies of these categories. Avoid entering unnecessary sensitive information.'],
      ['Purposes and service providers', 'Data helps provide features, restore and sync progress, manage accounts and subscriptions, and understand app usage. Firebase provides authentication, storage and analytics. Google Play and RevenueCat support subscription processing. Questions submitted to the AI feature and relevant conversation context may be sent to Groq to generate answers.'],
      ['Storage and security', 'Account data is kept as needed to provide the service. Cloud access is restricted by account and connections use encryption in transit. Local data and device backups may remain until deleted. Service providers may process data in other countries.'],
      ['Your controls and deletion', 'Delete your account in account settings or follow the account deletion page. Account deletion removes associated cloud data managed by the app. Manage Google Play subscriptions separately in Google Play. Contact us for access, correction or other privacy requests.'],
      ['Changes', 'We update this page when practices change. The revision date appears above.']
    ],
    termsSections: [
      ['Service provider', 'Sāat is provided by KaMy Space in collaboration with Meditation LLC. By using Sāat, you agree to these terms and the privacy policy.'],
      ['Responsible use', 'Use the service lawfully and respect others’ rights. Keep your account secure. Do not access others’ data, disrupt the service or misuse AI features.'],
      ['Content and guidance', 'Worship content and AI answers are for information. Check sources and consult a trusted scholar on religious questions. Cycle and pregnancy estimates are not diagnoses or a substitute for medical advice.'],
      ['Premium and payments', 'Paid features follow the price, period and terms shown at purchase. Auto-renewing subscriptions can be managed or cancelled in Google Play. Cancellation and refunds follow platform rules and applicable law.'],
      ['Availability and rights', 'We may update features to maintain the service. Content and trademarks remain the property of their owners. Nothing here limits consumer rights that cannot legally be waived.'],
      ['Contact', 'For questions about these terms, contact hello@elmee.my.']
    ]
  },
  ms: {
    name: 'Bahasa Melayu', privacy: 'Dasar Privasi', terms: 'Terma Penggunaan',
    home: 'Laman utama', deletion: 'Padam akaun & data', updated: 'Dikemas kini 30 Disember 2026',
    intro: 'Sāat menyokong ibadah harian anda. Halaman ini menerangkan cara data dikendalikan apabila anda menggunakan aplikasi dan laman web.',
    privacySections: [
      ['Pengendali dan hubungan', 'Sāat diuruskan oleh KaMy Space yang bekerjasama dengan Meditation LLC. Untuk soalan privasi atau permintaan data, hubungi hello@elmee.my.'],
      ['Data yang diproses', 'Apabila anda log masuk, kami memproses pengecam akaun seperti e-mel, nama profil dan ID pengguna. Jika penyegerakan digunakan, data boleh merangkumi penanda dan nota al-Quran, kemajuan hafalan dan khatam, rekod solat dan zikir, tetapan serta rekod ibadah lain. Lokasi digunakan untuk mengira waktu solat. Nama bandar yang dipilih secara manual boleh disegerakkan.'],
      ['Data peribadi sensitif', 'Catatan haid, kehamilan, nifas dan senario faraid disimpan pada peranti. Anda boleh mengaktifkan sandaran sensitif dalam tetapan akaun untuk menyimpannya di Firebase. Mematikannya memadam salinan awan kategori tersebut. Elakkan memasukkan maklumat sensitif yang tidak diperlukan.'],
      ['Tujuan dan penyedia perkhidmatan', 'Data membantu menyediakan ciri, memulihkan dan menyegerakkan kemajuan, mengurus akaun dan langganan serta memahami penggunaan aplikasi. Firebase menyediakan pengesahan, storan dan analitik. Google Play dan RevenueCat menyokong pemprosesan langganan. Soalan AI dan konteks perbualan berkaitan boleh dihantar kepada Groq untuk menjana jawapan.'],
      ['Storan dan keselamatan', 'Data akaun disimpan selama diperlukan untuk menyediakan perkhidmatan. Akses awan dihadkan mengikut akaun dan sambungan menggunakan penyulitan semasa penghantaran. Data setempat dan sandaran peranti mungkin kekal sehingga dipadam. Penyedia boleh memproses data di negara lain.'],
      ['Kawalan dan pemadaman', 'Padam akaun melalui tetapan akaun atau halaman pemadaman akaun. Pemadaman akaun membuang data awan berkaitan yang diurus aplikasi. Urus langganan Google Play secara berasingan di Google Play. Hubungi kami untuk akses, pembetulan atau permintaan privasi lain.'],
      ['Perubahan', 'Kami mengemas kini halaman ini apabila amalan berubah. Tarikh kemas kini dipaparkan di atas.']
    ],
    termsSections: [
      ['Penyedia perkhidmatan', 'Sāat disediakan oleh KaMy Space dengan kerjasama Meditation LLC. Dengan menggunakan Sāat, anda bersetuju dengan terma ini dan dasar privasi.'],
      ['Penggunaan bertanggungjawab', 'Gunakan perkhidmatan secara sah dan hormati hak orang lain. Lindungi akaun anda. Jangan akses data orang lain, ganggu perkhidmatan atau salah guna ciri AI.'],
      ['Kandungan dan panduan', 'Kandungan ibadah dan jawapan AI adalah untuk maklumat. Semak sumber dan rujuk ilmuwan yang dipercayai. Anggaran kitaran dan kehamilan bukan diagnosis atau pengganti nasihat perubatan.'],
      ['Premium dan bayaran', 'Ciri berbayar mengikut harga, tempoh dan terma yang dipaparkan semasa pembelian. Langganan pembaharuan automatik boleh diurus atau dibatalkan di Google Play. Pembatalan dan bayaran balik mengikut peraturan platform dan undang-undang.'],
      ['Ketersediaan dan hak', 'Kami boleh mengemas kini ciri untuk mengekalkan perkhidmatan. Kandungan dan tanda dagangan kekal milik pemiliknya. Hak pengguna yang tidak boleh diketepikan oleh undang-undang tidak terhad.'],
      ['Hubungi kami', 'Untuk soalan tentang terma ini, hubungi hello@elmee.my.']
    ]
  }
}
const escape = s => s.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;')
const path = (kind, lang) => '/' + kind + (lang === 'id' ? '' : '-' + lang) + '.html'
for (const [lang, copy] of Object.entries(pages)) {
  for (const kind of ['privacy', 'terms']) {
    const title = copy[kind]
    const sections = copy[kind + 'Sections']
    const other = kind === 'privacy' ? 'terms' : 'privacy'
    const languages = Object.entries(pages).map(([code, p]) => `<a href="${path(kind, code)}" lang="${code}" hreflang="${code}" ${code === lang ? 'aria-current="page"' : ''}>${p.name}</a>`).join('')
    const content = sections.map(([heading, body], i) => `<section id="section-${i+1}"><span class="number">0${i+1}</span><div><h2>${escape(heading)}</h2><p>${escape(body).replaceAll('hello@elmee.my', '<a href="mailto:hello@elmee.my">hello@elmee.my</a>')}</p></div></section>`).join('\n')
    const toc = sections.map(([heading], i) => `<li><a href="#section-${i+1}">${escape(heading)}</a></li>`).join('')
    const html = `<!doctype html>
<html lang="${lang}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>${escape(title)} · Sāat</title><meta name="description" content="${escape(title)} Sāat — KaMy Space, Meditation LLC">
<link rel="canonical" href="${base}${path(kind, lang)}"><link rel="icon" href="/favicon-32.png"><link rel="stylesheet" href="/legal.css">
<script defer src="/legal-query.js"></script></head><body>
<header><a class="brand" href="/"><img src="/assets/app/saat-icon.webp" alt="">Sāat</a><nav aria-label="Language">${languages}</nav></header>
<main><div class="hero"><span class="eyebrow">SĀAT · KA MY SPACE</span><h1>${escape(title)}</h1><p>${escape(copy.intro)}</p><small>${copy.updated}</small></div>
<div class="layout"><aside><ol>${toc}</ol></aside><article>${content}
<div class="related"><a href="${path(other, lang)}">${escape(copy[other])} →</a><a href="/delete-account.html">${escape(copy.deletion)} →</a></div></article></div></main>
<footer><a href="/">← ${escape(copy.home)}</a><span>KaMy Space · Meditation LLC</span></footer></body></html>`
    writeFileSync(new URL('../public' + path(kind, lang), import.meta.url), html)
  }
}

const deletionCopy = {
  id: {
    title: 'Hapus akun & data', intro: 'Anda dapat meminta penghapusan akun Sāat dan data cloud terkait.',
    sections: [
      ['Melalui aplikasi', 'Masuk ke Sāat, buka Lainnya, lalu pengaturan akun. Pilih Hapus Akun dan konfirmasikan. Anda mungkin diminta masuk kembali untuk memverifikasi identitas.'],
      ['Melalui email', 'Jika tidak dapat mengakses aplikasi, kirim permintaan ke hello@elmee.my dengan subjek Penghapusan Akun Sāat dan email yang terdaftar. Kami dapat meminta verifikasi kepemilikan akun. Jangan kirim kata sandi.'],
      ['Data yang dihapus', 'Penghapusan mencakup identitas akun dan data cloud terkait yang dikelola aplikasi, termasuk catatan Al-Quran, ibadah, pengaturan, pembelajaran, dan cadangan sensitif jika diaktifkan. Data lokal atau cadangan perangkat mungkin perlu dihapus terpisah.'],
      ['Langganan', 'Menghapus akun Sāat tidak otomatis membatalkan langganan Google Play. Kelola atau batalkan melalui Google Play.']
    ], email: 'Kirim permintaan email'
  },
  en: {
    title: 'Delete account & data', intro: 'Request deletion of your Sāat account and associated cloud data.',
    sections: [
      ['In the app', 'Sign in to Sāat, open More, then account settings. Select Delete Account and confirm. You may be asked to sign in again to verify your identity.'],
      ['By email', 'If you cannot access the app, email hello@elmee.my with the subject Sāat Account Deletion and your registered email address. We may request proof of account ownership. Never send your password.'],
      ['Data removed', 'Deletion includes account identity and associated app-managed cloud data, including Quran, worship, settings, learning and opted-in sensitive backups. Local data or device backups may need to be removed separately.'],
      ['Subscriptions', 'Deleting a Sāat account does not automatically cancel a Google Play subscription. Manage or cancel it in Google Play.']
    ], email: 'Email a deletion request'
  },
  ms: {
    title: 'Padam akaun & data', intro: 'Mohon pemadaman akaun Sāat dan data awan berkaitan.',
    sections: [
      ['Dalam aplikasi', 'Log masuk ke Sāat, buka Lainnya, kemudian tetapan akaun. Pilih Padam Akaun dan sahkan. Anda mungkin diminta log masuk semula untuk mengesahkan identiti.'],
      ['Melalui e-mel', 'Jika anda tidak dapat mengakses aplikasi, e-mel hello@elmee.my dengan subjek Pemadaman Akaun Sāat dan alamat e-mel berdaftar. Kami mungkin meminta pengesahan pemilikan akaun. Jangan hantar kata laluan.'],
      ['Data yang dipadam', 'Pemadaman merangkumi identiti akaun dan data awan berkaitan yang diurus aplikasi, termasuk al-Quran, ibadah, tetapan, pembelajaran dan sandaran sensitif yang diaktifkan. Data setempat atau sandaran peranti mungkin perlu dipadam secara berasingan.'],
      ['Langganan', 'Memadam akaun Sāat tidak membatalkan langganan Google Play secara automatik. Urus atau batalkan melalui Google Play.']
    ], email: 'Hantar permintaan e-mel'
  }
}
for (const [lang, copy] of Object.entries(deletionCopy)) {
  const p = pages[lang]
  const filename = code => '/delete-account' + (code === 'id' ? '' : '-' + code) + '.html'
  const nav = Object.entries(pages).map(([code, item]) => `<a href="${filename(code)}" lang="${code}" ${code === lang ? 'aria-current="page"' : ''}>${item.name}</a>`).join('')
  const content = copy.sections.map(([heading, body], i) => `<section><span class="number">0${i+1}</span><div><h2>${escape(heading)}</h2><p>${escape(body).replaceAll('hello@elmee.my', '<a href="mailto:hello@elmee.my">hello@elmee.my</a>')}</p></div></section>`).join('')
  writeFileSync(new URL('../public' + filename(lang), import.meta.url), `<!doctype html><html lang="${lang}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>${escape(copy.title)} · Sāat</title><link rel="stylesheet" href="/legal.css"><link rel="icon" href="/favicon-32.png"></head><body>
<header><a class="brand" href="/"><img src="/assets/app/saat-icon.webp" alt="">Sāat</a><nav aria-label="Language">${nav}</nav></header>
<main><div class="hero"><span class="eyebrow">SĀAT · KA MY SPACE</span><h1>${escape(copy.title)}</h1><p>${escape(copy.intro)}</p></div>
<article style="margin-top:24px">${content}<div class="related"><a href="mailto:hello@elmee.my?subject=S%C4%81at%20Account%20Deletion">${escape(copy.email)} →</a><a href="${path('privacy', lang)}">${escape(p.privacy)} →</a></div></article></main>
<footer><a href="/">← ${escape(p.home)}</a><span>KaMy Space · Meditation LLC</span></footer></body></html>`)
}
