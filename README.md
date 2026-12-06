# MediaShrink

**A local-first Android image compressor by DOCKND.**

MediaShrink creates a smaller copy of a selected photo and keeps the original untouched.

## Version 1.0 scope
- Native Kotlin, Jetpack Compose and Material 3
- Android Photo Picker; no broad photo-library permission
- On-device JPEG compression with adjustable quality
- Downscaling to a maximum 2560-pixel dimension
- Saves a separate copy in Pictures/MediaShrink
- Original/compressed size and savings calculations
- Share and view the compressed result
- No account, cloud upload, ads, analytics SDK or paid API
- Video compression is out of scope

## Build
Requires JDK 17 and Android SDK 36.
```bash
gradle testDebugUnitTest assembleDebug
```
GitHub Actions builds and tests the app and uploads a debug APK artifact. A debug APK is for testing, not a signed production release.

## Privacy
Images are processed locally. The app does not request broad storage permissions and never overwrites the source image.

## Current limitations
- JPEG output only; transparent source images are flattened during JPEG encoding.
- This is the first functional MVP, not yet the complete history/settings experience.
- CI and real-device testing are required before claiming release readiness.
