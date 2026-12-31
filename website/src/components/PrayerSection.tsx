import { useI18n } from '../i18n'
import { usePrayer } from '../motion/PrayerContext'
import { prayerCopy } from '../content/prayerCopy'
import { locationCopy } from '../content/locationCopy'
import { countdown, formatPrayerTime } from '../content/livePrayer'
import { METHODS, METHOD_KEYS, type PrayerMethod } from '../content/prayerMethods'
import { PRAYER_ORDER } from '../content/prayer'
import { ClockIcon, PinIcon } from './Icons'
import { LocationPicker } from './LocationPicker'
import { DepthBackdrop } from './DepthBackdrop'

export function PrayerSection() {
  const { locale, t } = useI18n()
  const c = prayerCopy[locale]
  const l = locationCopy[locale]
  const { status, requestLocation, schedule, now, zone, method, methodChoice, setMethod } = usePrayer()
  const date = schedule ? new Intl.DateTimeFormat(locale === 'id' ? 'id-ID' : locale === 'ms' ? 'ms-MY' : 'en-US',
    { timeZone: zone, weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }).format(now) : ''
  const tomorrow = schedule && schedule.next.at > schedule.entries[schedule.entries.length - 1].at
  const entries = schedule?.entries ?? PRAYER_ORDER.map(key => ({ key, at: null }))
  return <section className="section local-prayer" id="prayer-times" aria-labelledby="prayer-title" data-parallax>
    <DepthBackdrop />
    <div className="container depth-content">
      <header className="local-prayer__header">
        <div><p className="refresh-kicker"><span />{c.eyebrow}</p>
          <h2 id="prayer-title" className="refresh-title">{c.title}</h2><p className="refresh-lead">{c.lead}</p></div>
        <LocationPicker />
      </header>
      <div className="local-prayer__body">
        <div className="local-prayer__visual" data-parallax>
          <img className="local-prayer__landscape" src="/assets/scene/lantern-landscape.webp" alt="" width="1600" height="900" loading="lazy" />
          <div className="local-prayer__overlay" aria-hidden="true" />
          {schedule ? <div className="local-prayer__next">
            <span><ClockIcon />{c.next}{tomorrow ? ' · ' + c.tomorrow : ''}</span>
            <strong>{t.prayers[schedule.next.key]}</strong><b>{countdown(schedule.next.at, now)}</b>
          </div> : <div className="local-prayer__prompt">
            <p role="status">{status === 'locating' ? c.locating : status === 'denied' ? c.denied
              : status === 'unavailable' ? c.unavailable : status === 'ready' ? c.polar : c.idle}</p>
            {status !== 'ready' && <button type="button" onClick={requestLocation} disabled={status === 'locating'}>
              <PinIcon />{status === 'locating' ? c.locating : status === 'idle' ? c.enable : c.retry}
            </button>}
          </div>}
        </div>
        <div className="local-prayer__schedule">
          <div className="local-prayer__schedule-head"><h3>{c.live}</h3>{date && <p>{date}</p>}</div>
          <ul className="local-prayer__rows" aria-label={c.live}>
            {entries.map(e => <li key={e.key} className={e.at !== null && e.at === schedule?.next.at ? 'is-next' : ''}>
              <span className="local-prayer__dot" aria-hidden="true" /><span>{t.prayers[e.key]}</span>
              <strong>{e.at === null ? '—' : formatPrayerTime(e.at, zone)}</strong>
            </li>)}
          </ul>
          <div className="local-prayer__settings">
            <label>{l.estimated}<select value={methodChoice} onChange={e => setMethod(e.target.value as PrayerMethod | 'auto')}>
              <option value="auto">{l.auto} · {METHODS[method].name}</option>
              {METHOD_KEYS.map(k => <option key={k} value={k}>{METHODS[k].name}</option>)}
            </select></label>
            <p>{method === 'karachi' ? 'Asr · Hanafi' : c.standard} · {c.zone} {zone.replaceAll('_', ' ')}</p>
            <p>{l.methodNote}</p><p>{c.note}</p>
            {schedule?.entries.some(e => e.adjusted) && <p>{c.adjusted}</p>}
          </div>
        </div>
      </div>
    </div>
  </section>
}
