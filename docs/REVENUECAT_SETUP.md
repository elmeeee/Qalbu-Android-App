# Sāat Premium on Android

## Dashboard

1. In Google Play Console, open the Sāat app (package `app.kamy.saatApp`) and its subscriptions. The existing product ID is `saat_premium`.
2. Check the actual billing period and renewal type of each base plan. A base plan named `monthly` configured as 3 days prepaid and one named `yearly` configured as 1 week prepaid do not renew monthly/yearly. If you want recurring monthly/yearly billing, create and activate auto-renewing base plans with the corresponding durations and prices. Keep existing plans if customers use them.
3. In RevenueCat, open the Google Play app for this package and verify the Google service account credentials. Import the Play products/base plans. Google subscription product identifiers in RevenueCat generally use `subscription_id:base_plan_id`.
4. Under Entitlements, create or verify the exact identifier `saat_premium`. Attach each intended Play product and, if applicable, the iOS products to that entitlement.
5. Under Offerings, create or open `default` and mark it as the current offering. Add a Monthly package and an Annual package, each linked to its corresponding platform product. Use custom packages for prepaid durations if you keep those. The Android app reads `offerings.current.availablePackages`.
6. Use the Google Play app's public SDK key (`goog_…`) as `REVENUECAT_GOOGLE_KEY` in untracked `local.properties` or the build environment. A `test_…` key is for RevenueCat Test Store development. Never put a secret API key in the app.
7. Test through a Play internal testing track with a license tester. Confirm the paywall displays Play prices and billing periods, purchase, restore, cancellation/expiry and sign-in with the same Firebase account on another device. Check RevenueCat customer history and active entitlement.

## Existing Android integration

`SaatApplication` starts `PremiumAccess`. It configures Purchases once, binds the Firebase UID to RevenueCat, checks `saat_premium`, fetches the current offering, purchases packages and restores purchases. The Compose paywall is custom and uses the Purchases SDK directly. No separate RevenueCatUI dependency is required for this flow.

Offline Quran downloads are shown only when `LICENSED_QURAN_DOWNLOADS=true`. Confirm content licensing before enabling downloads. Subscription status is supplied by RevenueCat; Firestore is not an authority for premium access.

## Website

`website/` is a React/TypeScript/Vite site. `website/public/sitemap.xml` is a search-engine sitemap. Privacy and terms are generated as static HTML in `website/public/` by `website/scripts/legal-pages.mjs` during the build. Firebase Hosting serves `website/dist`.
