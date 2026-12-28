# Sāat Premium for Android

## Configuration

1. In RevenueCat, add the Google Play app for `app.kamy.saatApp`, configure its Play service credentials and real-time developer notifications.
2. Create the entitlement `saat_premium`. Attach the Google Play subscription products/base plans to it and add them to the current offering.
3. Put the **public Google SDK key** (`goog_...`) in the gitignored `local.properties` as `REVENUECAT_GOOGLE_KEY`, or provide the environment variable in CI. Do not put service-account JSON or secret RevenueCat keys in the app.
4. Deploy the updated `firestore.rules` to the intended Firebase project. Review existing rules and test with the emulator before deployment.
5. Test using a Play internal testing build and license testers. Verify purchase, restore, cancellation, expiry, account switching and device removal.

The Premium entry is in Quran. A Firebase account is required for purchases so the same UID can identify the RevenueCat customer on other devices. Existing Google and email sign-in are unchanged. Product names and prices are loaded from the current offering.

## Audio rights and downloads

Current streaming URLs use Al Quran Cloud / Islamic Network. Its terms allow personal and educational downloads and warn that reciters may request removal from commercial products. Confirm rights for each recording and commercial offline use before enabling `LICENSED_QURAN_DOWNLOADS=true`. The flag defaults to false. The current download implementation uses the same per-ayah URLs as streaming and stores files in the app's no-backup storage. It does not grant rights or host recordings. If the permission only covers some recordings, restrict the allowed reciters in code before enabling the flag.

Source: https://alquran.cloud/terms-and-conditions

## Device limits and data

The client registers up to one installation for Free or three for Premium in `users/{uid}/devices/sync` using a Firestore transaction. Removing a device releases its slot. A reinstalled app gets a new installation ID. Existing devices are registered on their next sync once the SDK is configured. On expiry, the earliest registered device remains eligible until slots are removed.

This is a best-effort client-side limit. Firestore rules cannot independently verify RevenueCat entitlements or authenticate an installation ID. A modified client or another app can bypass the limit. For enforceable paid access, add a trusted server that validates RevenueCat events and enforces device registration and access in rules. Do not trust a client-written premium flag. Until a public SDK key is configured, existing sync behavior is preserved.

Plans and review schedules are stored locally and synchronized in `users/{uid}/learning/premium` with last-write-wins timestamps. Existing Quran bookmarks, notes and reading progress retain their existing sync paths. Concurrent edits on two devices can overwrite each other. Offline audio files remain local to each device.

## Validation

The schedule allocates remaining whole juz across remaining days. Marking a juz complete recalculates the daily assignment. Review intervals start at 1, 3 and 7 days and double up to 60 days; “review again” schedules the verse for today. Review uses self-assessment. Study mode compares available Wajiz and Tahlili commentary from the bundled data and uses existing verse notes. Commentary language may fall back according to the existing Quran data source.
