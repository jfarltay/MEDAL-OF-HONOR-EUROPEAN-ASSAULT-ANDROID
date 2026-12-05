# Android foundation

This is a separate Android bootstrap layer. The existing PC source is not modified by this branch.

## Included
- Landscape immersive Android activity.
- Generic movement and camera touch pads.
- Gyroscope sensor forwarding.
- ARM64 native input bridge.
- GitHub Actions debug APK workflow.

## Current status
This is a bootstrap prototype only. It does not yet run the original game. The generated game implementation and Android-compatible runtime/rendering/audio layers are not connected.

## Build
Run `gradle --no-daemon assembleDebug` from this directory with Android SDK, NDK 27.2.12479018, CMake 3.22.1, and Gradle 8.9 installed.
