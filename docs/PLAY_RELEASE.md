# Releasing Stick 'Em Up

## itch.io (paid APK, full game included)
1. Set up `keystore.properties` (step 3-4 below) if you haven't.
2. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
3. `./gradlew assembleItchRelease` -> `app/build/outputs/apk/itch/release/app-itch-release.apk`.
4. Install it on a phone, play Level 3 (it should be open), then upload it to the itch.io page as an Android file.

The itch build has app id `com.blazestudiosbs.stickemup.itch`, so it can sit next to a Play install.

# Google Play

## One-time setup
1. Google Play Console developer account ($25 once). An **organization** account (needs a D-U-N-S number for the LLC) skips the closed-test rule below. A **personal** account created after Nov 2023 must run a closed test with at least 12 testers for 14 days before production.
2. Payments profile in Play Console (needed for paid apps or in-app purchases).
3. Create an upload key (keep it backed up, outside the repo):
   ```
   keytool -genkeypair -v -keystore ~/keys/stickemup-upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   ```
4. Create `keystore.properties` in the project root (git-ignored):
   ```
   storeFile=/Users/<you>/keys/stickemup-upload.jks
   storePassword=...
   keyAlias=upload
   keyPassword=...
   ```
5. Turn on Play App Signing when creating the app (default).

## Full-game unlock (in-app product)
- Free: Levels 1 and 2. Paid once: Levels 3-5, the secret Rainbow level and Expert mode.
- In Play Console > Monetize > In-app products, create a one-time product with id `full_game_unlock`, price $2.99, and activate it. The id must match `BillingRepository.PRODUCT_ID`.
- In-app products can only be created after one build with the billing library is uploaded to any track.
- Add your Google account under Settings > License testing so test purchases are free.
- Test: finish Level 2, tap NEXT LEVEL, buy, and confirm Level 3 starts. Then reinstall and confirm the unlock comes back on its own.

## Each release
1. Bump `versionCode` (+1) and `versionName` in `app/build.gradle.kts`.
2. `./gradlew bundlePlayRelease` -> `app/build/outputs/bundle/playRelease/app-play-release.aab`.
3. Install the release build on a phone and play one level before uploading (minify is on).
4. Upload the .aab to the testing track first, then promote.

## Store listing checklist
- App id: `com.blazestudiosbs.stickemup` (permanent after first upload)
- Icon 512x512, feature graphic 1024x500, at least 2 phone screenshots (see `/screenshots`)
- Short description (80 chars), full description (4000 chars)
- Privacy policy URL (draft in `docs/privacy-policy.md`, host it on blazestudiosbs.com)
- Data safety: the app collects and shares no data and has no internet permission
- Content rating questionnaire (IARC): cartoon violence against stick figures, no blood
- Target audience: 13+ is simplest (under-13 triggers Families policy)
