import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { liveSchedule, type Coordinates, type LiveSchedule } from '../content/livePrayer'
import { isPrayerMethod, suggestedMethod, type PrayerMethod } from '../content/prayerMethods'
import { countryForZone, nearestCity, type City } from '../content/cities'

type LocationStatus = 'idle' | 'locating' | 'denied' | 'unavailable' | 'ready'
type Location = { coords: Coordinates; city: City | null; source: 'device' | 'manual'; zone: string }
type PrayerContextValue = {
  status: LocationStatus; requestLocation: () => void; selectCity: (city: City) => void
  location: Location | null; schedule: LiveSchedule | null; now: number; zone: string
  method: PrayerMethod; methodChoice: PrayerMethod | 'auto'; setMethod: (m: PrayerMethod | 'auto') => void
}
const Context = createContext<PrayerContextValue | null>(null)

export function PrayerProvider({ children }: { children: ReactNode }) {
  const [status, setStatus] = useState<LocationStatus>('idle')
  const [location, setLocation] = useState<Location | null>(null)
  const [now, setNow] = useState(0)
  const [deviceZone, setDeviceZone] = useState('UTC')
  const [methodChoice, setChoice] = useState<PrayerMethod | 'auto'>('auto')
  const pending = useRef(false)
  const mounted = useRef(false)
  const generation = useRef(0)
  const requestLocation = useCallback(() => {
    if (pending.current) return
    if (!navigator.geolocation || !window.isSecureContext) { setStatus('unavailable'); return }
    const request = ++generation.current
    pending.current = true
    setStatus('locating')
    navigator.geolocation.getCurrentPosition(
      p => {
        pending.current = false
        if (!mounted.current || request !== generation.current) return
        const coords = { latitude: p.coords.latitude, longitude: p.coords.longitude }
        const city = nearestCity(coords)
        const zone = city?.zone ?? (Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC')
        setLocation({ coords, city, source: 'device', zone })
        setStatus('ready')
        setNow(Date.now())
        setDeviceZone(zone)
      },
      e => {
        pending.current = false
        if (!mounted.current || request !== generation.current) return
        setLocation(null)
        setStatus(e.code === 1 ? 'denied' : 'unavailable')
      },
      { enableHighAccuracy: false, timeout: 15000, maximumAge: 300000 },
    )
  }, [])
  const selectCity = useCallback((city: City) => {
    generation.current++
    setLocation({ coords: city, city, source: 'manual', zone: city.zone })
    setStatus('ready')
    setNow(Date.now())
  }, [])
  useEffect(() => {
    mounted.current = true
    setDeviceZone(Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC')
    let permission: PermissionStatus | undefined
    let cancelled = false
    const check = () => {
      if (permission?.state === 'granted') requestLocation()
      if (permission?.state === 'denied') { setLocation(null); setStatus('denied') }
    }
    if (navigator.permissions?.query) {
      navigator.permissions.query({ name: 'geolocation' }).then(p => {
        if (cancelled) return
        permission = p
        check()
        p.addEventListener('change', check)
      }).catch(() => {})
    }
    try {
      const saved = localStorage.getItem('saat.prayer-method')
      if (isPrayerMethod(saved)) setChoice(saved)
    } catch { /* storage may be unavailable */ }
    const tick = () => {
      setNow(Date.now())
      setDeviceZone(Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC')
    }
    tick()
    const timer = window.setInterval(tick, 1000)
    document.addEventListener('visibilitychange', tick)
    return () => {
      mounted.current = false
      cancelled = true
      permission?.removeEventListener('change', check)
      window.clearInterval(timer)
      document.removeEventListener('visibilitychange', tick)
    }
  }, [requestLocation])
  const setMethod = useCallback((m: PrayerMethod | 'auto') => {
    setChoice(m)
    try {
      if (m === 'auto') localStorage.removeItem('saat.prayer-method')
      else localStorage.setItem('saat.prayer-method', m)
    } catch { /* storage may be unavailable */ }
  }, [])
  const zone = location?.zone ?? deviceZone
  const method = methodChoice === 'auto'
    ? suggestedMethod(location?.city?.country ?? countryForZone(zone))
    : methodChoice
  const minute = Math.floor(now / 60000)
  const schedule = useMemo(() => location ? liveSchedule(location.coords, minute * 60000, zone, method) : null, [location, minute, zone, method])
  const value = useMemo(() => ({ status, requestLocation, selectCity, location, schedule, now, zone, method, methodChoice, setMethod }),
    [status, requestLocation, selectCity, location, schedule, now, zone, method, methodChoice, setMethod])
  return <Context.Provider value={value}>{children}</Context.Provider>
}

export function usePrayer() {
  const value = useContext(Context)
  if (!value) throw new Error('usePrayer requires PrayerProvider')
  return value
}
