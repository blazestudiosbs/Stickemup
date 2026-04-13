# Project Plan

Fix the "Deploy Mission" crash and add sound effects and music to "Stick em up".

## Project Brief

# Project Brief: Stick em up - Crash Fix & Audio Integration

### Goal
Fix a crash occurring when clicking "Deploy Mission" and integrate high-quality sound effects and background music into the game.

### Current Status
- Game features 5 levels with a side-scrolling Canvas loop.
- Weapon selection and progression systems are implemented.
- A "Deploy Mission" button exists but causes the app to exit.

### Requirements

#### 1. Crash Investigation & Fix
- Identify the source of the "Deploy Mission" crash.
- Ensure all game states (Level, Player, Weapons) are correctly initialized before transitioning to the `GameScreen`.
- Fix any navigation or lifecycle issues.

#### 2. Audio Integration
- **Background Music (BGM)**:
    - Implement a looping background track for the menu and gameplay.
    - Music should pause/resume with the app lifecycle.
- **Sound Effects (SFX)**:
    - Shooting (distinct for different weapon types if possible).
    - Jumping.
    - Taking damage / Enemy death.
    - Mission Victory / Game Over.
- **Implementation**:
    - Use `SoundPool` for low-latency SFX.
    - Use `MediaPlayer` for BGM.
    - Create a central `AudioManager` to manage resources.

#### 3. UX Polish
- Ensure audio settings (if any) or basic mute/unmute functionality is considered.
- Ensure audio doesn't cause performance regressions in the 60 FPS game loop.

## Implementation Steps

### Task_28_Dev_Settings_Menu: Implement a Developer Settings menu within the Tactical Menu (Pause Menu) visible only in test mode. Include toggles for BGM, SFX, God Mode, Hitbox Visibility, and actions like Unlock All Weapons, Heal Player, and Clear Enemies.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Dev Settings button is visible in Pause Menu during Test Mode
  - Dev Settings Dialog opens with toggles for BGM, SFX, God Mode, and Hitboxes
  - Actions for Heal Player, Clear Enemies, and Unlock All Weapons work correctly
  - BGM and SFX toggles immediately affect the game audio
  - Hitbox rendering is integrated into the GameCanvas
  - HUD health bar remains at 135x11dp

