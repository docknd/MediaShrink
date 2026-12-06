# MediaShrink

**A local-first Android image compressor by DOCKND.**

MediaShrink creates a smaller copy of a selected photo and keeps the original untouched.

## Version 2.0 candidate features
- Native Kotlin, Jetpack Compose and Material 3 interface
- Adaptive Android launcher icon
- Android Photo Picker; no broad photo-library permission
- Selected-image preview
- On-device JPEG, PNG and WebP output selection
- PNG output preserves transparency; WebP uses lossless encoding for alpha images on Android 11+ and the platform WebP encoder on older supported Android versions
- Adjustable quality for JPEG and lossy WebP output
- Batch selection and sequential compression of up to 50 images
- Per-image progress, failure isolation, and aggregate batch savings
- Small file, Balanced, and High quality presets
- Adjustable maximum output dimension, saved locally
- Before-and-after preview for the first successfully compressed image
- Open, share, and view each compressed batch result
- Share all successful images from a batch in one multi-image share action
- Preferred quality and output format saved locally on the device
- Adjustable downscaling limit (640–4096 pixels)
- EXIF orientation handling, including mirrored orientations
- Saves a separate copy in Pictures/MediaShrink
- Original/compressed size and savings calculations
- Recent compression history (up to 20 entries), stored locally, with thumbnails, open-result action, and individual removal from history
- Share and view the compressed result
- Scrollable layout for smaller displays
- Accessibility descriptions for key controls
- User-controlled batch cancellation; completed images are retained and the current batch stops at the next cancellation point without swallowing coroutine cancellation
- Unit tests cover savings calculations and output-format file metadata
- No account, cloud upload, ads, analytics SDK or paid API
- Video compression is out of scope

## Build
Requires JDK 17 and Android SDK 36.

```bash
gradle testDebugUnitTest assembleDebug
```

GitHub Actions runs unit tests and assembles a debug APK artifact. The debug APK is intended for testing and uses Android's debug signing identity. Production release signing is deliberately deferred; no keystore or signing secrets are required for development or CI.

## Privacy
Image processing is performed locally. The app does not request broad storage permissions and never overwrites source images. Compression history and quality preference are stored in private app preferences on the device.

## Known limitations
- JPEG output flattens transparent source images; choose PNG or WebP when transparency must be retained. PNG is lossless and does not use the quality slider.
- History thumbnails are generated locally from the saved compressed images. Removing an entry only removes its history record; it does not delete the saved image.
- The 2.0 candidate includes an EXIF-orientation correction so images are correctly oriented even when no resizing is required. Real-device compatibility checks and a broader accessibility review remain before a public production release.
- CI passing does not replace testing on physical Android devices. The 1.7 debug build passed GitHub Actions. The 2.0 candidate is undergoing a fresh CI run; a production release has not yet been prepared.
