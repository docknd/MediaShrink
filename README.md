# MediaShrink

**A local-first Android image compressor by DOCKND.**

MediaShrink creates a smaller copy of a selected photo and keeps the original untouched.

## Version 1.7 features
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
- Batch cancellation is handled without swallowing coroutine cancellation
- Unit tests cover savings calculations and output-format file metadata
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
- JPEG output flattens transparent source images; choose PNG or WebP when transparency must be retained. PNG is lossless and does not use the quality slider.
- History thumbnails are generated locally from the saved compressed images. Removing an entry only removes its history record; it does not delete the saved image.
- A broader accessibility review and real-device compatibility checks across Android versions remain before a public production release.
- CI passing does not replace testing on physical Android devices. The 1.7 debug build passed GitHub Actions; a signed 2.0 production release has not yet been produced.


## Production signing (2.0 release preparation)

The release build is configured to use a private Android signing keystore supplied through environment variables. Never commit a keystore, passwords, or signing credentials to this repository.

For GitHub Actions, add these repository Actions secrets:
- `ANDROID_KEYSTORE_BASE64`: the keystore file encoded as Base64
- `ANDROID_KEYSTORE_PASSWORD`: keystore password
- `ANDROID_KEY_ALIAS`: key alias
- `ANDROID_KEY_PASSWORD`: key password

The release workflow will skip signing when these secrets are not configured. Once configured, it can build a signed APK and Android App Bundle. Keep a secure offline backup of the keystore and passwords: losing the signing key can prevent updates to an already-published app.

The current 1.7 CI artifact is a debug APK and is not the production release.
