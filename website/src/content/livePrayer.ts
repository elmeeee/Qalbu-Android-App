import { OBLIGATORY, PRAYER_ORDER, type PrayerKey, type ObligatoryPrayer } from './prayer'
import { METHODS, type PrayerMethod } from './prayerMethods'
export type { PrayerMethod } from './prayerMethods'

export type Coordinates = { latitude: number; longitude: number }
export type LiveEntry = { key: PrayerKey; at: number; adjusted?: boolean }
export type LiveSchedule = { entries: LiveEntry[]; next: LiveEntry; current: ObligatoryPrayer | null }

const rad = Math.PI / 180
const sin = (x: number) => Math.sin(x * rad)
const cos = (x: number) => Math.cos(x * rad)
const tan = (x: number) => Math.tan(x * rad)
const deg = (x: number) => x / rad
const DAY = 86_400_000
const MINUTE = 60_000

// Solar declination and equation of time, using NOAA's Meeus-based equations.
function solar(at: number) {
  const t = (at / DAY + 2440587.5 - 2451545) / 36525
  const l = ((280.46646 + t * (36000.76983 + t * 0.0003032)) % 360 + 360) % 360
  const m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
  const e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
  const c = sin(m) * (1.914602 - t * (0.004817 + 0.000014 * t))
    + sin(2 * m) * (0.019993 - 0.000101 * t) + sin(3 * m) * 0.000289
  const omega = 125.04 - 1934.136 * t
  const lambda = l + c - 0.00569 - 0.00478 * sin(omega)
  const obliq = 23 + (26 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60) / 60 + 0.00256 * cos(omega)
  const decl = deg(Math.asin(sin(obliq) * sin(lambda)))
  const y = Math.tan(obliq * rad / 2) ** 2
  const eq = 4 * deg(y * sin(2 * l) - 2 * e * sin(m) + 4 * e * y * sin(m) * cos(2 * l)
    - 0.5 * y * y * sin(4 * l) - 1.25 * e * e * sin(2 * m))
  return { decl, eq }
}

function civilDate(at: number, zone: string): [number, number, number] {
  const parts = new Intl.DateTimeFormat('en-CA', { timeZone: zone, year: 'numeric', month: '2-digit', day: '2-digit' }).formatToParts(at)
  const part = (type: string) => Number(parts.find(p => p.type === type)?.value)
  return [part('year'), part('month'), part('day')]
}

function dayFor(base: number, coords: Coordinates, method: PrayerMethod): LiveEntry[] | null {
  const { latitude: lat, longitude: lon } = coords
  const solarNoon = (day: number) => {
    let at = day + (720 - 4 * lon) * MINUTE
    for (let i = 0; i < 3; i++) at = day + (720 - 4 * lon - solar(at).eq) * MINUTE
    return at
  }
  const noon = solarNoon(base)
  const angleEvent = (altitude: number, before: boolean, day = base) => {
    let at = solarNoon(day)
    for (let i = 0; i < 4; i++) {
      const decl = solar(at).decl
      const denominator = cos(lat) * cos(decl)
      const v = (sin(altitude) - sin(lat) * sin(decl)) / denominator
      if (!Number.isFinite(v) || v < -1 || v > 1) return NaN
      const hour = deg(Math.acos(v))
      at = day + (720 - 4 * lon - solar(at).eq + (before ? -4 : 4) * hour) * MINUTE
    }
    return at
  }
  const noonDecl = solar(noon).decl
  const preset: { fajr: number; isha?: number; ishaMinutes?: number; hanafi?: boolean } = METHODS[method]
  const asrAltitude = deg(Math.atan(1 / ((preset.hanafi ? 2 : 1) + tan(Math.abs(lat - noonDecl)))))
  const fajrAngle = preset.fajr
  const ishaAngle = preset.isha ?? 18
  const sunrise = angleEvent(-0.833, true)
  const sunset = angleEvent(-0.833, false)
  const previousSunset = angleEvent(-0.833, false, base - DAY)
  const nextSunrise = angleEvent(-0.833, true, base + DAY)
  let fajr = angleEvent(-fajrAngle, true)
  let isha = preset.ishaMinutes ? sunset + preset.ishaMinutes * MINUTE : angleEvent(-ishaAngle, false)
  let fajrAdjusted = false
  let ishaAdjusted = false
  // Limit twilight to an angle-based portion of the adjacent night at high latitudes.
  if (Number.isFinite(sunrise) && Number.isFinite(previousSunset) && sunrise > previousSunset) {
    const earliest = sunrise - (sunrise - previousSunset) * fajrAngle / 60
    if (!Number.isFinite(fajr) || fajr < earliest) { fajr = earliest; fajrAdjusted = true }
  }
  if (!preset.ishaMinutes && Number.isFinite(sunset) && Number.isFinite(nextSunrise) && nextSunrise > sunset) {
    const latest = sunset + (nextSunrise - sunset) * ishaAngle / 60
    if (!Number.isFinite(isha) || isha > latest) { isha = latest; ishaAdjusted = true }
  }
  const times: Record<PrayerKey, number> = {
    fajr,
    sunrise,
    dhuhr: noon,
    asr: Math.abs(lat - noonDecl) >= 90 ? NaN : angleEvent(asrAltitude, false),
    maghrib: sunset,
    isha,
  }
  if (Object.values(times).some(t => !Number.isFinite(t))) return null
  return PRAYER_ORDER.map(key => ({ key, at: Math.round(times[key] / MINUTE) * MINUTE,
    adjusted: key === 'fajr' ? fajrAdjusted : key === 'isha' ? ishaAdjusted : false }))
}

/** Calculates on the device. Coordinates never leave the browser. */
export function liveSchedule(coords: Coordinates, now: number, zone: string, method: PrayerMethod = 'kemenag'): LiveSchedule | null {
  if (!Number.isFinite(coords.latitude) || !Number.isFinite(coords.longitude) ||
      Math.abs(coords.latitude) > 90 || Math.abs(coords.longitude) > 180) return null
  try {
    const [y, m, d] = civilDate(now, zone)
    const base = Date.UTC(y, m - 1, d)
    // Pick the solar noon belonging to the device's civil date, including date-line zones.
    const aligned = (day: number): LiveEntry[] | null => {
      for (const shift of [0, -1, 1]) {
        const entries = dayFor(day + shift * DAY, coords, method)
        if (!entries) continue
        const noon = entries.find(e => e.key === 'dhuhr')!.at
        const a = civilDate(noon, zone)
        const target = new Date(day)
        if (a[0] === target.getUTCFullYear() && a[1] === target.getUTCMonth() + 1 && a[2] === target.getUTCDate()) return entries
      }
      return null
    }
    const entries = aligned(base)
    if (!entries) return null
    const prayers = entries.filter(e => e.key !== 'sunrise')
    const next = prayers.find(e => e.at > now) ?? aligned(base + DAY)?.find(e => e.key === 'fajr')
    if (!next) return null
    const past = prayers.filter(e => e.at <= now).at(-1)
    return { entries, next, current: past && OBLIGATORY.includes(past.key as ObligatoryPrayer) ? past.key as ObligatoryPrayer : null }
  } catch { return null }
}

export function formatPrayerTime(at: number, zone: string) {
  return new Intl.DateTimeFormat('en-GB', { timeZone: zone, hour: '2-digit', minute: '2-digit', hourCycle: 'h23' }).format(at)
}
export function countdown(at: number, now: number) {
  const s = Math.max(0, Math.ceil((at - now) / 1000))
  return [Math.floor(s / 3600), Math.floor(s / 60) % 60, s % 60].map(n => String(n).padStart(2, '0')).join(':')
}
