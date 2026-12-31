import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync, existsSync } from 'node:fs'
import { pages } from '../scripts/legal-content.mjs'

const file = name => new URL('../public/' + name, import.meta.url)
const suffix = lang => lang === 'id' ? '' : '-' + lang

test('legal translations have matching sections and required disclosures', () => {
  for (const kind of ['privacy', 'terms']) {
    const sectionKey = kind + 'Sections'
    const expected = pages.id[sectionKey].length
    for (const [lang, page] of Object.entries(pages)) {
      assert.equal(page[sectionKey].length, expected, lang + ' ' + kind)
      const body = page[sectionKey].flat().join(' ')
      for (const term of ['Premium', 'Sāat']) assert.ok(body.includes(term), lang + ' ' + term)
      if (kind === 'privacy') {
        for (const term of ['Firebase', 'RevenueCat', 'Groq']) assert.ok(body.includes(term), lang + ' ' + term)
      }
    }
  }
})

test('generated pages link to matching translations and account deletion', () => {
  for (const lang of Object.keys(pages)) {
    for (const kind of ['privacy', 'terms']) {
      const html = readFileSync(file(kind + suffix(lang) + '.html'), 'utf8')
      assert.ok(html.includes('<html lang="' + lang + '">'))
      assert.ok(html.includes('href="/delete-account' + suffix(lang) + '.html"'))
      for (const other of Object.keys(pages)) {
        assert.ok(existsSync(file(kind + suffix(other) + '.html')))
        assert.ok(html.includes('href="/' + kind + suffix(other) + '.html"'))
      }
      assert.ok(!html.includes('section-undefined'))
      if (kind === 'terms') {
        for (const store of ['Google Play', 'Apple App Store', 'Huawei AppGallery', 'Microsoft Store']) {
          assert.ok(html.includes(store), lang + ' ' + store)
        }
      }
    }
    assert.ok(existsSync(file('delete-account' + suffix(lang) + '.html')))
  }
})
