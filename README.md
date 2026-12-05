# MEDAL OF HONOR: EUROPEAN ASSAULT — Android ARM64

Android-only development is in the `android-foundation-0.1` branch.

## Current Android foundation
- Full-screen landscape Android app shell.
- Select and verify the extracted game-data folder (`DEFAULT.XBE` + `DATA/`).
- Touch movement and camera-look controls.
- Jump, Heal, Adrenaline and Interact touch events.
- Gyroscope input bridge.
- Saved FPS preference (30/60/120), graphics preset and sensitivity.
- GitHub Actions ARM64 debug APK build.

## Build status
GitHub Actions builds a **foundation APK**, not the complete playable game.

## Important engine requirement
The Xbox `DEFAULT.XBE` cannot run directly as an Android app. The generated recompiled game source and Android renderer/audio/filesystem/platform integration are not yet in this repository. These are required before a playable Android port can be produced.

The PC source/build must remain separate and unchanged. Do not commit copyrighted game ISO or extracted game assets.
