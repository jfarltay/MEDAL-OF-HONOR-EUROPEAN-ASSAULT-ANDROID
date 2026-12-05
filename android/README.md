# Medal of Honor: European Assault — Android ARM64 Foundation

## Updated Android shell
- WWII-inspired command menu with mission briefing, game-data status, and tactical preview.
- Expanded tactical HUD preview with health, ammo, grenade and objective counters.
- Touch move/look pads and gyroscope forwarding.
- Ten touch action inputs: Jump, Heal, Adrenaline, Interact, Fire, Aim, Reload, Crouch, Prone and Grenade.
- Saved 30/60/120 FPS preference, Low/Medium/High graphics preference, gyro toggle and sensitivity.
- Custom adaptive Android launcher icon with medal-and-soldier styling.
- ARM64 native input bridge expanded to expose all ten action states.

## Important runtime status
This is still an Android interface and input foundation, not a playable port. The Xbox DEFAULT.XBE is not an Android executable. The original game runtime, renderer, audio, filesystem, save system, and Android platform adapters are not integrated. The current HUD counters are visual preview values and do not represent live game state. The buttons forward input state to the native bridge, but no game engine consumes those inputs yet.

To make the original game playable, the project still needs a compatible game runtime or source port and the Android-specific engine integration. Do not upload copyrighted ISO files or extracted game assets to this public repository.

## Build
GitHub Actions builds an ARM64 debug APK using JDK 17, Gradle 8.9, Android SDK 35, NDK 27.2.12479018 and CMake 3.22.1.


## New control and game-source options

- Select an extracted game folder and check for `DEFAULT.XBE` plus `DATA`.
- Select an `.iso` file through Android's document picker. The URI is saved for later access; this is file selection only, not proof that the game can boot.
- Tactical HUD has additional touch-action slots and a control appearance workshop.
- Button appearance presets: military rectangle, rounded, square, pill, and tactical.
- Button size and opacity are saved in app preferences.
- The launcher emblem was redesigned as an original helmet-and-medal crest.

## Runtime status

The current APK remains an Android shell and input/HUD foundation. It does **not** contain an Xbox CPU/JIT, Xbox kernel/HLE, Direct3D-to-Vulkan renderer, game audio runtime, or a working ISO/XISO loader. Selecting an ISO or folder does not launch the mission. A compatible, license-compliant Android Xbox runtime must be integrated and tested before claiming gameplay support.


## Interface update — 0.3 foundation

- Reworked the home screen into a cinematic field-operations command panel.
- Added a dedicated HUD layout editor. Press and drag any control to reposition it; each control position is saved locally.
- The editor includes move/look, fire, aim, reload, jump, heal, adrenaline, interact, grenade, crouch, prone, sprint, flashlight, map and pause controls.
- The control workshop keeps the shape, size and opacity presets.
- Updated the launcher emblem with a new helmet-and-medal crest.
- The ISO and extracted-folder selectors both remember the selected source. The folder check looks for DEFAULT.XBE and DATA at its root.

## What is still required for actual game launch

The uploaded PC project is a static-recompilation port, not a general-purpose Xbox emulator. Its source README states that the generated game code (about 86 MB) is not included and must be produced from the owner's own DEFAULT.XBE; the hand-edit/post-processing stage is also not automated. The Windows host additionally depends on Direct3D 11, DXGI, XInput and Windows APIs. The Android app currently has no compiled game-code module or Android renderer/audio/platform layer.

Therefore, the current ISO/folder controls are source selection and validation only; they do not boot the mission yet. The next engine milestone requires the user's own DEFAULT.XBE to generate the missing game code, followed by Android-specific renderer, audio, input, filesystem and save adapters. Keep copyrighted game binaries/assets out of the public repository.
