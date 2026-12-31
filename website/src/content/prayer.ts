export type PrayerKey = 'fajr' | 'sunrise' | 'dhuhr' | 'asr' | 'maghrib' | 'isha'
export type ObligatoryPrayer = Exclude<PrayerKey, 'sunrise'>
export const PRAYER_ORDER: PrayerKey[] = ['fajr', 'sunrise', 'dhuhr', 'asr', 'maghrib', 'isha']
export const OBLIGATORY: ObligatoryPrayer[] = ['fajr', 'dhuhr', 'asr', 'maghrib', 'isha']
