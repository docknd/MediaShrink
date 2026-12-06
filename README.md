# MediaShrink

**A local-first Android image compressor by DOCKND.**

MediaShrink creates a smaller copy of a selected photo and keeps the original untouched.

## Version 1.3 features
- Native Kotlin, Jetpack Compose and Material 3 interface
- Adaptive Android launcher icon
- Android Photo Picker; no broad photo-library permission
- Selected-image preview
- On-device JPEG compression with adjustable quality
- Batch selection and sequential compression of up to 50 images
- Per-image progress, failure isolation, and aggregate batch savings
- Small file, Balanced, and High quality presets
- Adjustable maximum output dimension, saved locally
- Before-and-after preview for the first successfully compressed image
- Open, share, and view each compressed batch result
- Preferred quality saved locally on the device
- Adjustable downscaling limit (640–4096 pixels)
- EXIF orientation handling, including mirrored orientations
- Saves a separate copy in Pictures/MediaShrink
- Original/compressed size and savings calculations
- Recent compression history (up to 20 entries), stored locally, with open-result action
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
- The interface is still evolving; accessibility review, broader format support, output comparison, and more extensive automated tests remain future work.
- CI and real-device testing are required before claiming release readiness.
