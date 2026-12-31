import catalog from './cities.json'
import type { Coordinates } from './livePrayer'

export type City = (typeof catalog)[number]
export const CITIES: City[] = catalog

// Great-circle distance, in km. A nearby catalog entry is never presented as an exact address.
export function distanceKm(a: Coordinates, b: Coordinates) {
  const rad = Math.PI / 180
  const dLat = (b.latitude - a.latitude) * rad
  const dLon = (b.longitude - a.longitude) * rad
  const h = Math.sin(dLat / 2) ** 2 + Math.cos(a.latitude * rad) * Math.cos(b.latitude * rad) * Math.sin(dLon / 2) ** 2
  return 6371 * 2 * Math.asin(Math.sqrt(Math.min(1, h)))
}
export function nearestCity(coords: Coordinates): City | null {
  let nearest: City | null = null
  let distance = 45
  for (const city of CITIES) {
    const d = distanceKm(coords, city)
    if (d < distance) { nearest = city; distance = d }
  }
  return nearest
}
export function cityLabel(city: City) {
  return city.region && city.region !== city.name ? city.name + ', ' + city.region : city.name
}
export function countryForZone(zone: string) {
  if (zone === 'Asia/Jakarta' || zone === 'Asia/Makassar' || zone === 'Asia/Jayapura' || zone === 'Asia/Pontianak') return 'ID'
  if (zone === 'Asia/Kuala_Lumpur' || zone === 'Asia/Kuching') return 'MY'
  if (zone === 'Asia/Singapore') return 'SG'
  if (zone === 'Asia/Brunei') return 'BN'
  if (zone === 'Asia/Riyadh') return 'SA'
  return undefined
}
