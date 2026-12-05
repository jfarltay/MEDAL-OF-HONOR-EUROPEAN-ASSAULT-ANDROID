# MEDAL OF HONOR: EUROPEAN ASSAULT — Android Foundation

This repository branch contains the initial Android application foundation.

## Android project
See [android/README.md](android/README.md).

Current prototype:
- Landscape immersive Android activity.
- Generic movement and camera touch pads.
- Gyroscope sensor forwarding.
- ARM64 native input bridge.
- GitHub Actions workflow for a debug bootstrap APK.

## Important status
This is **not a playable game build yet**. The original game runtime, generated game implementation, Android graphics/audio/filesystem platform layers, and final input integration are not connected.

The original PC project is not changed by this Android-only branch. Keep PC-specific work separate from Android platform work.

## Build artifact
The workflow named **Android bootstrap APK** builds a debug APK and uploads it as a workflow artifact. That APK is only a foundation test, not the complete game.
