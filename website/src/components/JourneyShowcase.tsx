import { DepthBackdrop } from './DepthBackdrop'
import { useState } from 'react'
import { useI18n } from '../i18n'
import { refreshCopy } from '../content/siteRefresh'

const MODES = ['normal', 'haid', 'hamil', 'nifas'] as const
type Mode = (typeof MODES)[number]
const ART: Record<Mode, string> = {
  normal: '/assets/journey/quran.webp',
  haid: '/assets/journey/haid.webp',
  hamil: '/assets/journey/hamil.webp',
  nifas: '/assets/journey/nifas.webp',
}

export function JourneyShowcase() {
  const { locale, t } = useI18n()
  const c = refreshCopy[locale]
  const [mode, setMode] = useState<Mode>('haid')
  return (
    <section className="journey-showcase section" id="journey" aria-labelledby="journey-title" data-parallax>
      <DepthBackdrop />
      <div className="container journey-showcase__grid">
        <div className="journey-showcase__copy">
          <p className="refresh-kicker"><span />{c.journeyEyebrow}</p>
          <h2 id="journey-title" className="refresh-title">{c.journeyTitle}</h2>
          <p className="refresh-lead">{c.journeyLead}</p>
          <div className="journey-showcase__tabs" role="group" aria-label={c.journeyEyebrow}>
            {MODES.map(m => <button key={m} type="button" aria-pressed={m === mode} onClick={() => setMode(m)}>
              {c.modes[m].title}
            </button>)}
          </div>
          <p className="journey-showcase__free"><span aria-hidden="true">✓</span>{c.freeNote}</p>
        </div>
        <div data-parallax className={'journey-stage journey-stage--' + mode}>
          <div className="journey-stage__halo" aria-hidden="true" />
          <img key={mode} className="journey-stage__art" src={ART[mode]} alt="" width="600" height="600" loading="lazy" />
          <div className="journey-stage__caption" aria-live="polite">
            <span>{t.common.sample}</span>
            <strong>{c.modes[mode].detail}</strong>
            <p>{c.modes[mode].body}</p>
          </div>
        </div>
      </div>
    </section>
  )
}
