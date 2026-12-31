import { writeFileSync } from 'node:fs'
import { pages } from './legal-content.mjs'

const base = 'https://saatnya-hijra.web.app'

const subscriptionHelp = {
  id: ['Bantuan pengelolaan langganan', 'Gunakan panduan toko yang menagih Anda. Kanal selain Android masih direncanakan.'],
  en: ['Subscription management help', 'Use the guide for the store that billed you. Channels beyond Android are still planned.'],
  ms: ['Bantuan pengurusan langganan', 'Gunakan panduan kedai yang mengebil anda. Saluran selain Android masih dirancang.']
}
const storeGuides = [
  ['Google Play', 'https://support.google.com/googleplay/answer/7018481'],
  ['Apple App Store', 'https://support.apple.com/en-us/118428'],
  ['Huawei AppGallery', 'https://consumer.huawei.com/kh/support/content/en-us16002494/'],
  ['Microsoft Store', 'https://support.microsoft.com/en-us/accounts-billing/subscriptions/cancel-your-microsoft-subscription']
]

const escape = s => s.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;')
const path = (kind, lang) => '/' + kind + (lang === 'id' ? '' : '-' + lang) + '.html'
for (const [lang, copy] of Object.entries(pages)) {
  for (const kind of ['privacy', 'terms']) {
    const title = copy[kind]
    const sections = copy[kind + 'Sections']
    const other = kind === 'privacy' ? 'terms' : 'privacy'
    const languages = Object.entries(pages).map(([code, p]) => `<a href="${path(kind, code)}" lang="${code}" hreflang="${code}" ${code === lang ? 'aria-current="page"' : ''}>${p.name}</a>`).join('')
    const content = sections.map(([heading, body], i) => `<section id="section-${i+1}"><span class="number">${String(i+1).padStart(2, '0')}</span><div><h2>${escape(heading)}</h2><p>${escape(body).replaceAll('hello@elmee.my', '<a href="mailto:hello@elmee.my">hello@elmee.my</a>')}</p></div></section>`).join('\n')
    const toc = sections.map(([heading], i) => `<li><a href="#section-${i+1}">${escape(heading)}</a></li>`).join('')
    const [helpTitle, helpText] = subscriptionHelp[lang]
    const help = kind === 'terms' ? `<div class="store-help"><h2>${escape(helpTitle)}</h2><p>${escape(helpText)}</p><ul>${storeGuides.map(([label, url]) => `<li><a href="${url}" rel="noopener">${escape(label)} ↗</a></li>`).join('')}</ul></div>` : ''
    const html = `<!doctype html>
<html lang="${lang}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>${escape(title)} · Sāat</title><meta name="description" content="${escape(title)} Sāat — KaMy Space, Meditation LLC">
<link rel="canonical" href="${base}${path(kind, lang)}"><link rel="icon" href="/favicon-32.png"><link rel="stylesheet" href="/legal.css">
<script defer src="/legal-query.js"></script></head><body>
<header><a class="brand" href="/"><img src="/assets/app/saat-mark.webp" alt="">Sāat</a><nav aria-label="Language">${languages}</nav></header>
<main><div class="hero"><span class="eyebrow">SĀAT · KA MY SPACE</span><h1>${escape(title)}</h1><p>${escape(copy.intro)}</p><small>${copy.updated}</small></div>
<div class="layout"><aside><ol>${toc}</ol></aside><article>${content}${help}
<div class="related"><a href="${path(other, lang)}">${escape(copy[other])} →</a><a href="/delete-account${lang === 'id' ? '' : '-' + lang}.html" >${escape(copy.deletion)} →</a></div></article></div></main>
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
      ['Langganan', 'Menghapus akun Sāat tidak otomatis membatalkan langganan toko. Kelola atau batalkan melalui toko yang menagih Anda.']
    ], email: 'Kirim permintaan email'
  },
  en: {
    title: 'Delete account & data', intro: 'Request deletion of your Sāat account and associated cloud data.',
    sections: [
      ['In the app', 'Sign in to Sāat, open More, then account settings. Select Delete Account and confirm. You may be asked to sign in again to verify your identity.'],
      ['By email', 'If you cannot access the app, email hello@elmee.my with the subject Sāat Account Deletion and your registered email address. We may request proof of account ownership. Never send your password.'],
      ['Data removed', 'Deletion includes account identity and associated app-managed cloud data, including Quran, worship, settings, learning and opted-in sensitive backups. Local data or device backups may need to be removed separately.'],
      ['Subscriptions', 'Deleting a Sāat account does not automatically cancel a store subscription. Manage or cancel it through the store that billed you.']
    ], email: 'Email a deletion request'
  },
  ms: {
    title: 'Padam akaun & data', intro: 'Mohon pemadaman akaun Sāat dan data awan berkaitan.',
    sections: [
      ['Dalam aplikasi', 'Log masuk ke Sāat, buka Lainnya, kemudian tetapan akaun. Pilih Padam Akaun dan sahkan. Anda mungkin diminta log masuk semula untuk mengesahkan identiti.'],
      ['Melalui e-mel', 'Jika anda tidak dapat mengakses aplikasi, e-mel hello@elmee.my dengan subjek Pemadaman Akaun Sāat dan alamat e-mel berdaftar. Kami mungkin meminta pengesahan pemilikan akaun. Jangan hantar kata laluan.'],
      ['Data yang dipadam', 'Pemadaman merangkumi identiti akaun dan data awan berkaitan yang diurus aplikasi, termasuk al-Quran, ibadah, tetapan, pembelajaran dan sandaran sensitif yang diaktifkan. Data setempat atau sandaran peranti mungkin perlu dipadam secara berasingan.'],
      ['Langganan', 'Memadam akaun Sāat tidak membatalkan langganan kedai secara automatik. Urus atau batalkan melalui kedai yang mengebil anda.']
    ], email: 'Hantar permintaan e-mel'
  }
}
for (const [lang, copy] of Object.entries(deletionCopy)) {
  const p = pages[lang]
  const filename = code => '/delete-account' + (code === 'id' ? '' : '-' + code) + '.html'
  const nav = Object.entries(pages).map(([code, item]) => `<a href="${filename(code)}" lang="${code}" ${code === lang ? 'aria-current="page"' : ''}>${item.name}</a>`).join('')
  const content = copy.sections.map(([heading, body], i) => `<section><span class="number">${String(i+1).padStart(2, '0')}</span><div><h2>${escape(heading)}</h2><p>${escape(body).replaceAll('hello@elmee.my', '<a href="mailto:hello@elmee.my">hello@elmee.my</a>')}</p></div></section>`).join('')
  writeFileSync(new URL('../public' + filename(lang), import.meta.url), `<!doctype html><html lang="${lang}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>${escape(copy.title)} · Sāat</title><link rel="stylesheet" href="/legal.css"><link rel="icon" href="/favicon-32.png"></head><body>
<header><a class="brand" href="/"><img src="/assets/app/saat-mark.webp" alt="">Sāat</a><nav aria-label="Language">${nav}</nav></header>
<main><div class="hero"><span class="eyebrow">SĀAT · KA MY SPACE</span><h1>${escape(copy.title)}</h1><p>${escape(copy.intro)}</p></div>
<article style="margin-top:24px">${content}<div class="related"><a href="mailto:hello@elmee.my?subject=S%C4%81at%20Account%20Deletion">${escape(copy.email)} →</a><a href="${path('privacy', lang)}">${escape(p.privacy)} →</a></div></article></main>
<footer><a href="/">← ${escape(p.home)}</a><span>KaMy Space · Meditation LLC</span></footer></body></html>`)
}
