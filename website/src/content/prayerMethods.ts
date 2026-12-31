// Calculation presets mirror the Android method names. These are astronomical
// estimates; official regional timetables may include additional corrections.
export const METHODS = {
  kemenag: { name: 'Kemenag RI', fajr: 20, isha: 18 },
  muhammadiyah: { name: 'Muhammadiyah', fajr: 18, isha: 18 },
  muis: { name: 'MUIS · Singapore', fajr: 20, isha: 18 },
  jakim: { name: 'JAKIM · Malaysia', fajr: 18, isha: 18 },
  brunei: { name: 'Brunei · KHEU', fajr: 20, isha: 18 },
  mwl: { name: 'Muslim World League', fajr: 18, isha: 17 },
  isna: { name: 'ISNA · North America', fajr: 15, isha: 15 },
  egyptian: { name: 'Egyptian General Survey', fajr: 19.5, isha: 17.5 },
  karachi: { name: 'University of Karachi', fajr: 18, isha: 18, hanafi: true },
  ummAlQura: { name: 'Umm Al-Qura · Makkah', fajr: 18.5, ishaMinutes: 90 },
} as const

export type PrayerMethod = keyof typeof METHODS
export const METHOD_KEYS = Object.keys(METHODS) as PrayerMethod[]
export function isPrayerMethod(value: string | null): value is PrayerMethod {
  return value !== null && Object.prototype.hasOwnProperty.call(METHODS, value)
}
export function suggestedMethod(country?: string): PrayerMethod {
  switch (country) {
    case 'ID': return 'kemenag'
    case 'SG': return 'muis'
    case 'MY': return 'jakim'
    case 'BN': return 'brunei'
    case 'SA': return 'ummAlQura'
    case 'US': case 'CA': return 'isna'
    case 'PK': case 'BD': return 'karachi'
    case 'EG': return 'egyptian'
    default: return 'mwl'
  }
}
