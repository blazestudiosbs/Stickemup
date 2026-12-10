# Stick 'em Up

A side-scrolling stick-figure shooter for Android, written in Kotlin with Jetpack Compose. The game loop and
rendering run on a Compose `Canvas`; there is no game engine.

<p>
  <img src="screenshots/menu.png" alt="Main menu" width="240">
  <img src="screenshots/game_start.png" alt="Start of a mission" width="240">
  <img src="screenshots/shotgun.png" alt="Firing the shotgun" width="240">
</p>
<p>
  <img src="screenshots/armory.png" alt="Armory / weapon selection" width="240">
  <img src="screenshots/stats.png" alt="Player stats" width="240">
</p>

## Gameplay

- Run, jump and shoot through side-scrolling levels with on-screen controls (left, right, jump, fire).
- Enemies patrol their platform and shoot back when you are in range. Health packs and weapon pickups are placed
  along each level.
- **Levels:** Infiltration, Neon Heights, Sky Bridge, Sector 7 and The Core, plus a hidden enemy-free speedrun
  level, Rainbow Dash.
- **Weapons:** Handgun, SMG, Shotgun and Heavy Revolver in the armory, plus two secret weapons (Anti-Materiel
  rifle and Railgun) that are found on hidden platforms and then stay available under "Secret Arsenal".
- **Skins:** five stick-figure skins with stat bonuses (move speed, jump height, max health), unlocked in the shop.
- **Difficulty:** Normal, or Expert (tougher, faster-firing enemies with longer sight range, double damage taken,
  no health packs). Best times are kept separately per difficulty.
- **Stats:** score, missions completed, enemies defeated, shots fired, jumps, deaths, and best/last time per level.
- Music and sound effects (SoundPool + MediaPlayer), each can be switched off.
- Debug builds have a developer test mode (level select, god mode, hitboxes, enemies on/off).

## Monetisation

None. There are no ads, no in-app purchases and no accounts. The shop prices are in-game "credits" only, and the
global leaderboard screen currently shows generated sample data (there is no backend).

## Tech stack

- Kotlin 2.2, Jetpack Compose (Material 3), Navigation Compose
- AndroidX DataStore for settings, unlocks and stats
- Android Gradle Plugin 9.1, Gradle 9.3 (wrapper included), version catalog in `gradle/libs.versions.toml`
- minSdk 24, targetSdk / compileSdk 36

## Building

Requirements: Android Studio (or the Android SDK command-line tools) with JDK 21 (the Gradle daemon toolchain is set to 21 in `gradle/gradle-daemon-jvm.properties`).

```sh
./gradlew assembleDebug          # app/build/outputs/apk/debug/
./gradlew installDebug           # install on a connected device
./gradlew test                   # unit tests
```

Release signing is not configured in the build script. Keep any signing setup (keystore and a
`keystore.properties` file) out of the repository; both are listed in `.gitignore`.

## Project layout

```
app/src/main/java/com/example/stickemup/
  game/engine/   GameViewModel (game loop, physics, combat), LevelManager (level data), AudioManager
  game/model/    GameState, Player, Enemy, Weapon, Skin, Level ...
  game/ui/       GameScreen (Canvas rendering, HUD, touch controls)
  ui/screens/    Menu, weapon selection, shop, options, credits
  data/          DataStore-backed preferences (settings, unlocks, skins, stats), sample leaderboard
```

## Status

Playable and in active development. Not yet published on Google Play.

## Licence

[MIT](LICENSE) © 2026 Blaze Studios
