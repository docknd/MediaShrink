# MediaShrink

**A local-first Android image compressor by DOCKND.**

MediaShrink creates a smaller copy of a selected photo and keeps the original untouched.

## Version 1.0 MVP features
- Native Kotlin, Jetpack Compose and Material 3 interface
- Adaptive Android launcher icon
- Android Photo Picker; no broad photo-library permission
- Selected-image preview
- On-device JPEG compression with adjustable quality
- Preferred quality saved locally on the device
- Downscaling to a maximum 2560-pixel dimension
- EXIF orientation handling, including mirrored orientations
- Saves a separate copy in Pictures/MediaShrink
- Original/compressed size and savings calculations
- Recent compression history (up to 20 entries), stored locally
- Share and view the compressed result
- Scrollable layout for smaller displays
- No account, cloud upload, ads, analytics SDK or paid API
- Video compression is out of scope

## Build
Requires JDK 17 and Android SDK 36.

```bash
gradle testDebugUnitTest assembleDebug
```

GitHub Actions runs unit tests and assembles a debug APK artifact. A debug APK is for testing, not a signed production release.

## Privacy
Image processing is performed locally. The app does not request broad storage permissions and never overwrites source images. Compression history and quality preference are stored in private app preferences on the device.

## Known limitations
- JPEG is the only output format; transparent source images are flattened during JPEG encoding.
- History currently records file URI and size/time metadata, not image thumbnails.
- The interface is an MVP; accessibility review, broader format support, and more extensive automated tests remain future work.
- CI and real-device testing are required before claiming release readiness.
