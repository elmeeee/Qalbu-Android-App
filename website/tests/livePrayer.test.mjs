import { test, before, after } from 'node:test'
import assert from 'node:assert/strict'
import { createServer } from 'vite'

let server, prayer, methods, cities
before(async () => {
  server = await createServer({ configFile: false, server: { middlewareMode: true }, appType: 'custom' })
  prayer = await server.ssrLoadModule('/src/content/livePrayer.ts')
  methods = await server.ssrLoadModule('/src/content/prayerMethods.ts')
  cities = await server.ssrLoadModule('/src/content/cities.ts')
})
after(async () => { await server?.close() })

const jakarta = { latitude: -6.2088, longitude: 106.8456 }
const noon = Date.parse('2026-12-31T05:00:00Z')
test('Jakarta schedule is ordered and uses local civil time', () => {
  const result = prayer.liveSchedule(jakarta, noon, 'Asia/Jakarta')
  assert.ok(result)
  assert.equal(result.entries.length, 6)
  assert.ok(result.entries.every((e, i, a) => !i || e.at > a[i - 1].at))
  const fajr = result.entries[0]
  const time = prayer.formatPrayerTime(fajr.at, 'Asia/Jakarta')
  assert.ok(time >= '03:45' && time <= '05:15', time)
  assert.equal(result.next.key, 'asr')
})
test('after Isha the next prayer is tomorrow’s Fajr', () => {
  const result = prayer.liveSchedule(jakarta, Date.parse('2026-12-31T16:00:00Z'), 'Asia/Jakarta')
  assert.equal(result.next.key, 'fajr')
  assert.ok(result.next.at > Date.parse('2026-12-31T17:00:00Z'))
})
test('method selection changes twilight and supports interval Isha', () => {
  const k = prayer.liveSchedule(jakarta, noon, 'Asia/Jakarta', 'kemenag')
  const m = prayer.liveSchedule(jakarta, noon, 'Asia/Jakarta', 'muhammadiyah')
  assert.ok(m.entries[0].at > k.entries[0].at)
  const u = prayer.liveSchedule(jakarta, noon, 'Asia/Jakarta', 'ummAlQura')
  assert.equal(u.entries[5].at - u.entries[4].at, 90 * 60000)
  assert.ok(methods.METHOD_KEYS.includes('muis') && methods.METHOD_KEYS.includes('jakim') && methods.METHOD_KEYS.includes('brunei'))
  assert.equal(methods.suggestedMethod('SG'), 'muis')
  assert.equal(methods.suggestedMethod('MY'), 'jakim')
  assert.equal(methods.suggestedMethod('BN'), 'brunei')
})
test('handles high latitude and invalid coordinates without fabricating times', () => {
  assert.equal(prayer.liveSchedule({ latitude: 91, longitude: 0 }, noon, 'UTC'), null)
  assert.equal(prayer.liveSchedule({ latitude: 69.65, longitude: 18.96 }, Date.parse('2026-06-21T12:00Z'), 'Europe/Oslo'), null)
  const london = prayer.liveSchedule({ latitude: 51.5, longitude: -0.12 }, Date.parse('2026-06-21T12:00Z'), 'Europe/London')
  assert.ok(london)
  assert.ok(london.entries.some(e => e.adjusted))
})
test('offline city matching labels only nearby cities', () => {
  assert.equal(cities.nearestCity(jakarta).name, 'Jakarta')
  assert.equal(cities.nearestCity({ latitude: 0, longitude: -30 }), null)
  assert.equal(prayer.countdown(65000, 0), '00:01:05')
})
