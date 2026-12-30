import { useEffect, useState } from 'react'
import { useI18n } from '../i18n'
import { useMotion } from '../motion/MotionContext'
import { PhoneScreen, MOMENTS, type Moment } from './PhoneScreen'
import { StoreButton } from './StoreButton'
import { ArrowDown } from './Icons'

const art: Record<Moment, string> = {
  morning: '/assets/app/day.webp',
  afternoon: '/assets/app/sunset.webp',
  night: '/assets/app/night.webp',
}

export function Hero() {
  const { t } = useI18n()
  const { animate } = useMotion()
  const [moment, setMoment] = useState<Moment>('afternoon')
  const [playing, setPlaying] = useState(false)
  useEffect(() => {
    if (!animate) setPlaying(false)
  }, [animate])
  useEffect(() => {
    if (!playing) return
    const timer = window.setInterval(() => setMoment(m => MOMENTS[(MOMENTS.indexOf(m) + 1) % MOMENTS.length]), 6500)
    return () => window.clearInterval(timer)
  }, [playing])

  return (
    <section className="showcase" id="top" aria-labelledby="hero-title">
      <div className="showcase__pattern" aria-hidden="true" />
      <div className="showcase__inner">
        <div className="showcase__copy">
          <p className="showcase__eyebrow"><span />{t.hero.eyebrow}</p>
          <h1 id="hero-title"><span>{t.hero.titleA}</span><em>{t.hero.titleB}</em></h1>
          <p className="showcase__lead">{t.hero.lead}</p>
          <div className="showcase__actions">
            <StoreButton />
            <a className="showcase__explore" href="#features">{t.hero.explore} <ArrowDown /></a>
          </div>
          <p className="showcase__availability"><span />Android · Google Play</p>
        </div>
        <figure className="showcase__figure">
          <div className="showcase__scene">
            {MOMENTS.map(m => <img key={m} className={`showcase__art ${m === moment ? 'is-active' : ''}`}
              src={art[m]} alt="" width="1200" height="730" fetchPriority={m === 'afternoon' ? 'high' : 'low'} />)}
            <div className="showcase__scene-shade" />
            <div className="showcase__phone" aria-label={t.hero.phoneLabel}>
              <div className="showcase__phone-screen"><PhoneScreen t={t} moment={moment} /></div>
              <span className="showcase__camera" />
            </div>
          </div>
          <figcaption className="showcase__caption">
            <span className="showcase__sample">{t.common.sample}</span>
            <div className="showcase__moments" role="group" aria-label={t.hero.momentLabel}>
              {MOMENTS.map(m => <button key={m} type="button" aria-pressed={m === moment}
                onClick={() => { setMoment(m); setPlaying(false) }}>{t.hero.moments[m]}</button>)}
            </div>
            {animate && <button type="button" className="showcase__play" aria-label={playing ? t.motion.pause : t.motion.play}
              onClick={() => setPlaying(p => !p)}>{playing ? 'Ⅱ' : '▶'}</button>}
          </figcaption>
        </figure>
      </div>
    </section>
  )
}
