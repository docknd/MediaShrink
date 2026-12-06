# MediaShrink

**A local-first Android image compressor by DOCKND.**

MediaShrink creates smaller copies of selected photos and keeps the originals untouched.

## Version 2.0 candidate features
- Native Kotlin, Jetpack Compose and Material 3 interface
- Adaptive Android launcher icon and Android 12+ splash screen
- Android Photo Picker; no broad photo-library permission
- Selected-image preview
- On-device JPEG, PNG and WebP output selection
- PNG output preserves transparency; quality is not adjustable for PNG
- WebP uses lossless encoding for alpha images on Android 11+ and the platform WebP encoder on older supported Android versions
- Adjustable quality for JPEG and lossy WebP output
- Batch selection and sequential compression of up to 50 images
- Per-image progress, failure isolation, and aggregate batch savings
- Small file, Balanced, and High quality presets
- Adjustable maximum output dimension, saved locally
- Before-and-after preview for the first successfully compressed image
- Open, share, and view each compressed batch result
- Share all successful images from a batch in one multi-image share action
- Preferred quality, output format and resize limit saved locally
- EXIF orientation handling, including mirrored orientations
- Saves a separate copy in Pictures/MediaShrink
- Original/compressed size and savings calculations
- Recent compression history (up to 20 entries), stored locally, with thumbnails, open-result action, and individual removal from history
- Scrollable layout for smaller displays
- Accessibility descriptions for key controls
- User-controlled batch cancellation; completed images are retained and the current operation stops at a cancellation point
- Unit tests cover savings calculations, byte formatting and output-format metadata
- No account, cloud upload, ads, analytics SDK or paid API
- Video compression is out of scope

## Build and verification

Requires JDK 17 and Android SDK 36.

```bash
gradle testDebugUnitTest assembleDebug
```

GitHub Actions runs unit tests and assembles a debug APK artifact. The 2.0 candidate's CI run **passed** on commit `6cc02dabc955d5e84899a0b133e2ccc743e31f4d` (6 December 2026). The workflow uploaded the `MediaShrink-debug` artifact, and the APK was retrieved and verified as an Android package.

The APK uses Android's debug signing identity. It is for testing, not a production Play Store release. Production release signing is deliberately deferred; no keystore or signing secrets are required for development or CI.

## Privacy

Image processing is performed locally. The app does not request broad storage permissions and never overwrites source images. Compression history and quality preferences are stored in private app preferences on the device.

## Known limitations and release checks

- JPEG output flattens transparent source images; choose PNG or WebP when transparency must be retained. PNG is lossless and does not use the quality slider.
- History thumbnails are generated locally from saved compressed images. Removing an entry only removes its history record; it does not delete the saved image.
- Before-and-after comparison currently displays the first successfully compressed image in a batch.
- CI passing does not replace real-device testing. Photo picking, compression, output formats, sharing, history, cancellation, launcher appearance and tablet/phone layouts still need a physical-device check before calling the release fully verified.
- A future production release must use a separately protected, persistent MediaShrink release key. Do not change signing identity after publishing an app update.
