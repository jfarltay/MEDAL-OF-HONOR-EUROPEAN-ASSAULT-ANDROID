# Medal of Honor: European Assault — Android ARM64 Foundation

This branch contains the Android-only application foundation. The Windows PC source/build is kept separate and is not modified by this branch.

## Implemented in this branch
- Landscape, immersive Android app shell.
- Android Storage Access Framework folder picker for the user's extracted game directory.
- Validation for the expected `DEFAULT.XBE` and `DATA/` entries.
- Touch movement and camera-look pads.
- Four configurable game-action input events: Jump, Heal, Adrenaline and Interact.
- Gyroscope forwarding to native ARM64 code.
- Saved device preferences for 30/60/120 FPS target, Low/Medium/High preset, gyro enable and sensitivity.
- Native input-state bridge ready for a future engine adapter.
- GitHub Actions workflow that builds and verifies an ARM64 debug APK.

## Not yet implemented — required for a playable game
This APK is an Android shell and input prototype, not a playable port. The original Xbox `DEFAULT.XBE` is not an Android executable. The generated recompiled game C sources are not present in this repository branch, and the Windows host layer depends on Windows APIs and Direct3D/XInput. The original game renderer, audio, filesystem, threading, save system and platform adapters still need to be ported and connected.

The Android app can verify that the user selected the extracted game-data folder, but it deliberately does not claim that the mission can launch until the real game runtime is integrated.

## Build
GitHub Actions builds the debug APK on pushes to this branch and uploads it as a workflow artifact. It uses JDK 17, Gradle 8.9, Android SDK 35, NDK 27.2.12479018, CMake 3.22.1, and ARM64 only.

## Game data
Select the extracted `MOH_FILES/` directory in the app. Keep the original ISO and extracted files unchanged. Do not commit copyrighted game assets or the user's game dump to this repository.


## CI note
The workflow uses the Android SDK preinstalled on the GitHub-hosted Ubuntu runner and invokes `sdkmanager` directly to avoid requesting the removed legacy `tools` package.
