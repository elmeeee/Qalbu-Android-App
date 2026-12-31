import type { Messages } from '../i18n/locales/id'
import type { Locale } from '../i18n'
import { countdown, formatPrayerTime, type LiveSchedule } from '../content/livePrayer'
import { PRAYER_ORDER } from '../content/prayer'
import { MosqueIcon, PinIcon } from './Icons'

export type Moment = 'morning' | 'afternoon' | 'night'
export const MOMENTS: Moment[] = ['morning', 'afternoon', 'night']
type Live = { schedule: LiveSchedule | null; now: number; zone: string; locale: Locale; locationLabel?: string }

export function PhoneScreen({ t, moment, personalLabel, personalDetail, live }: {
  t: Messages; moment: Moment; personalLabel?: string; personalDetail?: string; live?: Live
}) {
  const schedule = live?.schedule
  const next = schedule?.next
  const date = live && schedule ? new Intl.DateTimeFormat(live.locale, {
    timeZone: live.zone, day: 'numeric', month: 'short', year: 'numeric',
  }).format(live.now) : '—'
  const entries = schedule?.entries ?? PRAYER_ORDER.map(key => ({ key, at: null }))
  return (
    <div className={`screen screen--${moment}`} aria-hidden="true">
      <div className="screen__status"><span>9:41</span><span className="screen__status-icons"><i /><i /><b /></span></div>
      <div className="screen__header">
        <img className="screen__art is-active" src="/assets/scene/lantern-landscape.webp" alt="" />
        <div className="screen__greet"><strong>{t.screen.greeting}</strong><span>{date}</span></div>
        {live?.locationLabel && schedule && <span className="screen__loc"><PinIcon />{live.locationLabel}</span>}
      </div>
      <div className="screen__card screen__next">
        <div className="screen__next-top">
          <div><span className="screen__muted">{t.screen.nextPrayer}</span><strong className="screen__prayer">{next ? t.prayers[next.key] : '—'}</strong></div>
          <div className="screen__arc">
            <svg viewBox="0 0 80 46"><path d="M6 42a34 34 0 0 1 68 0" className="screen__arc-bg" />
              <path d="M6 42a34 34 0 0 1 68 0" className="screen__arc-fg" /></svg>
            <span className="screen__count">{next && live ? countdown(next.at, live.now) : '—'}</span>
            <span className="screen__until">{t.screen.untilPrayer}</span>
          </div>
        </div>
        <div className="screen__times">{entries.map(e => <span key={e.key} className={e.key === next?.key ? 'is-next' : ''}>
          <em>{t.prayers[e.key]}</em><b>{e.at === null ? '—' : formatPrayerTime(e.at, live!.zone)}</b>
        </span>)}</div>
      </div>
      <div className="screen__card screen__reading">
        <span className="screen__reading-copy"><span className="screen__muted">Al-Qur’an</span><strong>Al-Baqarah · 33</strong><i><b /></i></span>
        <img src="/assets/journey/quran.webp" alt="" width="90" height="90" />
      </div>
      {personalLabel && <div className="screen__card screen__personal">
        <span><strong>{personalLabel}</strong><em>{personalDetail}</em></span>
        <img src="/assets/journey/haid.webp" alt="" width="90" height="90" />
      </div>}
      <div className="screen__nav">
        <span className="is-active"><MosqueIcon />{t.screen.tabs.home}</span>
        <span><i className="screen__nav-ic screen__nav-ic--quran" />Al-Qur’an</span>
        <span><i className="screen__nav-ic screen__nav-ic--worship" />{t.screen.tabs.worship}</span>
        <span><i className="screen__nav-ic screen__nav-ic--more" />{t.screen.tabs.more}</span>
      </div>
    </div>
  )
}
