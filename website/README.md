# Sāat — official website

Public product website for the Sāat app, served by Firebase Hosting
(project `saatnya-hijra`, https://saatnya-hijra.web.app/).

- `/` — product website (React + TypeScript + Vite, prerendered to static HTML).
- `/delete-account.html` — account & associated data deletion page (static, preserved
  from the previous site; source in `public/delete-account.html`).

The website is fully separate from the Android/iOS app sources.

## Requirements

- Node.js 20+ and npm
- Firebase CLI (`npm i -g firebase-tools`) for deployment

## Development

```bash
cd website
npm ci
npm run dev          # http://localhost:5173
```

## Build & preview

```bash
npm run build        # type-check, client build, SSR prerender -> dist/
npm run preview      # serves dist/ on http://localhost:4173
```

`npm run build` prerenders the Indonesian markup into `dist/index.html` (so the page
works without JavaScript) and fails if `dist/delete-account.html` is missing.

## Deploy to Firebase Hosting

`firebase.json` (repo root) serves `website/dist` and runs the build automatically as a
`predeploy` step.

```bash
# from the repository root
npm --prefix website ci
firebase login
firebase use saatnya-hijra
firebase hosting:channel:deploy preview --expires 7d   # optional: review on a preview URL
firebase deploy --only hosting                          # production
```

Using `--only hosting` avoids touching Firestore rules.

## Structure

```
src/
  i18n/locales/{id,en,ms}.ts   all public copy (id.ts defines the key shape)
  i18n/index.tsx               detection (?lang= > saved > browser > id), provider
  content/links.ts             verified external links (Google Play, policy, support)
  content/livePrayer.ts        local astronomical calculation
  motion/MotionContext.tsx     reduced-motion, tab visibility, reveal
  components/                  sections, layered 3D hero, demos
public/
  assets/                      optimized copies of real app artwork (res/drawable-*)
  delete-account.html          account deletion page
scripts/prerender.mjs          injects SSR markup into dist/index.html
```

### Languages

Indonesian (default/fallback), English, Malay. The choice is stored in `localStorage`
(`saat.lang`), shared with the deletion page, and can be forced with `?lang=id|en|ms`.
All locales must keep identical keys — TypeScript enforces this.

### Prayer times and location

The browser requests geolocation only after a visitor chooses device location,
or reuses an existing granted browser permission. A searchable offline city list
is available as a fallback. Nearby city names are approximate and only shown
within 45 km of a catalog entry. Outside that coverage the page displays
“Device location” and uses the device time zone. Coordinates are not sent to a
server or stored by the website.

The calculator runs locally in `src/content/livePrayer.ts`. Method presets in
`src/content/prayerMethods.ts` include Kemenag, Muhammadiyah, MUIS, JAKIM,
Brunei, MWL and others. The automatic choice uses the nearby city or time zone;
visitors can override it. These are astronomical estimates, not official
published regional timetables. Local corrections and high-latitude rules can
produce differences. Visitors should verify with their local authority.

References include [Muhammadiyah’s Subuh criterion](https://muhammadiyah.or.id/2022/03/ketinggian-matahari-untuk-awal-waktu-subuh-itu-minus-18-derajat/),
[Malaysia’s MKI decision](https://ciri.islam.gov.my/view/get_content.php?id=16575&ty=1),
and [KHEU’s published timetable](https://www.kheu.gov.bn/Lists/WaktuSolat/waktusolat.aspx).

Run the calculation tests with `npm run test:prayer`.

### 3D and motion

The hero combines layered landscape artwork, a CSS 3D phone and continuous
ambient animation. Page sections use scroll and pointer depth, with shared
illustrated icons. Motion respects the visitor’s reduced-motion preference
and pauses when the tab is hidden.
