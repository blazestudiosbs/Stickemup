# Releasing Stick 'Em Up on Google Play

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

## Each release
1. Bump `versionCode` (+1) and `versionName` in `app/build.gradle.kts`.
2. `./gradlew bundleRelease` -> `app/build/outputs/bundle/release/app-release.aab`.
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
