import { useEffect, useRef, useState } from 'react'
import { CITIES, cityLabel } from '../content/cities'
import { locationCopy } from '../content/locationCopy'
import { prayerCopy } from '../content/prayerCopy'
import { useI18n } from '../i18n'
import { usePrayer } from '../motion/PrayerContext'
import { PinIcon } from './Icons'

export function LocationPicker() {
  const { locale } = useI18n()
  const c = locationCopy[locale]
  const { location, status, requestLocation, selectCity } = usePrayer()
  const [open, setOpen] = useState(false)
  const [query, setQuery] = useState('')
  const dialog = useRef<HTMLDialogElement>(null)
  const trigger = useRef<HTMLButtonElement>(null)
  useEffect(() => {
    if (open && !dialog.current?.open) dialog.current?.showModal()
  }, [open])
  const close = () => {
    dialog.current?.close()
    setOpen(false)
    setQuery('')
    requestAnimationFrame(() => trigger.current?.focus())
  }
  const label = location?.city
    ? (location.source === 'device' ? c.near + ' ' : '') + cityLabel(location.city)
    : location ? c.device : c.choose
  const q = query.trim().toLocaleLowerCase()
  const matches = CITIES.filter(city => !q || [city.name, city.region, city.country].some(s => s.toLocaleLowerCase().includes(q)))
  return <>
    <button ref={trigger} className="location-pill" type="button" onClick={() => setOpen(true)}>
      <PinIcon /><span>{status === 'locating' ? locationCopy[locale].device + '…' : label}</span>
    </button>
    {(status === 'denied' || status === 'unavailable') && <span className="location-pill__notice" role="status">
      {status === 'denied' ? prayerCopy[locale].denied : prayerCopy[locale].unavailable}
    </span>}
    {open && <dialog ref={dialog} className="location-dialog" onCancel={e => { e.preventDefault(); close() }} onClick={e => {
      if (e.target === e.currentTarget) close()
    }} aria-labelledby="location-dialog-title">
      <div className="location-dialog__inner">
        <header><h2 id="location-dialog-title">{c.title}</h2><button type="button" onClick={close} aria-label={c.close}>×</button></header>
        <p>{c.help}</p>
        <button className="location-dialog__device" type="button" onClick={() => { close(); requestLocation() }}><PinIcon />{c.device}</button>
        <label>{c.manual}<input autoFocus placeholder={c.search} value={query} onChange={e => setQuery(e.target.value)} /></label>
        <ul className="location-dialog__cities">
          {matches.map(city => <li key={city.name + city.country}><button type="button" onClick={() => { selectCity(city); close() }}>
            <span>{cityLabel(city)}</span><small>{city.country}</small>
          </button></li>)}
          {!matches.length && <li>{c.empty}</li>}
        </ul>
      </div>
    </dialog>}
  </>
}
