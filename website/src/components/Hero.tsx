import { useI18n } from '../i18n'
import { refreshCopy } from '../content/siteRefresh'
import { usePrayer } from '../motion/PrayerContext'
import { PhoneScreen, type Moment } from './PhoneScreen'
import { StoreButton } from './StoreButton'
import { ArrowDown } from './Icons'
import { LocationPicker } from './LocationPicker'
import { cityLabel } from '../content/cities'
import { locationCopy } from '../content/locationCopy'

export function Hero() {
  const { t, locale } = useI18n()
  const c = refreshCopy[locale]
  const { schedule, now, zone, location } = usePrayer()
  const locationLabel = location?.city ? cityLabel(location.city) : location ? locationCopy[locale].device : undefined
  const hour = Number(new Intl.DateTimeFormat('en-GB', { timeZone: zone, hour: '2-digit', hourCycle: 'h23' }).format(now))
  const moment: Moment = !now || hour < 10 ? 'morning' : hour < 18 ? 'afternoon' : 'night'
  return <section className="cinema" id="top" aria-labelledby="hero-title" data-parallax>
    <div className="cinema__landscape" aria-hidden="true"><img src="/assets/scene/lantern-landscape.webp" alt="" fetchPriority="high" /></div>
    <div className="cinema__veil" aria-hidden="true" />
    <div className="cinema__inner">
      <div className="cinema__copy">
        <p className="showcase__eyebrow"><span />{c.eyebrow}</p>
        <h1 id="hero-title"><span>{c.title}</span> <em>{c.accent}</em></h1>
        <p className="cinema__lead">{c.lead}</p>
        <div className="cinema__actions"><StoreButton /><a className="showcase__explore" href="#features">{c.explore} <ArrowDown /></a></div>
        <div className="cinema__location"><LocationPicker /></div>
      </div>
      <figure className="cinema__device" aria-label={t.hero.phoneLabel}>
        <div className="cinema__phone">
          <div className="showcase__phone-screen"><PhoneScreen t={t} moment={moment}
            personalLabel={c.modes.haid.title} personalDetail={c.modes.haid.detail} live={{ schedule, now, zone, locale, locationLabel }} /></div>
          <span className="showcase__camera" />
        </div>
        <figcaption>{c.scene}</figcaption>
      </figure>
    </div>
    <div className="cinema__light" aria-hidden="true" />
  </section>
}
