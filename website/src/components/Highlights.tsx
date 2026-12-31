import { DepthBackdrop } from './DepthBackdrop'
import { WorshipArt } from './WorshipArt'
import { useI18n } from '../i18n'

const copy = {
  id: { eyebrow: 'Kenali Sāat', title: 'Ibadah sehari-hari, lebih dekat.', prayer: 'Waktu shalat', prayerText: 'Jadwal dan pengingat adzan sesuai lokasi.', tools: 'Amalan harian', toolsText: 'Doa, zikir, kiblat, dan alat ibadah dalam satu tempat.', kimi: 'Temui Kīmi', kimiText: 'Lentera kecil yang menemani perjalanan ibadahmu.', open: 'Lihat selengkapnya' },
  en: { eyebrow: 'Discover Sāat', title: 'A closer daily worship routine.', prayer: 'Prayer times', prayerText: 'Schedules and adhan reminders for your location.', tools: 'Daily worship', toolsText: 'Du’a, dhikr, Qibla and worship tools in one place.', kimi: 'Meet Kīmi', kimiText: 'Your little lantern companion for daily worship.', open: 'Explore' },
  ms: { eyebrow: 'Kenali Sāat', title: 'Ibadah harian, lebih dekat.', prayer: 'Waktu solat', prayerText: 'Jadual dan peringatan azan mengikut lokasi.', tools: 'Amalan harian', toolsText: 'Doa, zikir, kiblat dan alat ibadah di satu tempat.', kimi: 'Kenali Kīmi', kimiText: 'Tanglung kecil yang menemani ibadah anda.', open: 'Terokai' },
}

export function Highlights() {
  const { locale } = useI18n()
  const c = copy[locale]
  return (
    <section className="highlights" aria-labelledby="highlights-title" data-parallax>
      <DepthBackdrop />
      <div className="highlights__inner">
        <div className="highlights__heading">
          <div><p className="highlights__eyebrow">{c.eyebrow}</p><h2 id="highlights-title">{c.title}</h2></div>
        </div>
        <div className="highlights__grid">
          <a className="highlight highlight--prayer" href="#prayer-times">
            <div className="highlight__art"><img src="/assets/scene/lantern-landscape.webp" alt="" loading="lazy" /></div>
            <div className="highlight__text"><h3>{c.prayer}</h3><p>{c.prayerText}</p></div><span className="highlight__arrow" aria-label={c.open}>↗</span>
          </a>
          <a className="highlight highlight--tools" href="#features">
            <div className="highlight__art"><WorshipArt name="book" /><WorshipArt name="qibla" /></div>
            <div className="highlight__text"><h3>{c.tools}</h3><p>{c.toolsText}</p></div><span className="highlight__arrow" aria-label={c.open}>↗</span>
          </a>
          <a className="highlight highlight--kimi" href="#kimi">
            <div className="highlight__art"><img src="/assets/mascot/reading.webp" alt="" loading="lazy" /></div>
            <div className="highlight__text"><h3>{c.kimi}</h3><p>{c.kimiText}</p></div><span className="highlight__arrow" aria-label={c.open}>↗</span>
          </a>
        </div>
      </div>
    </section>
  )
}
