# MediaShrink version history

This file records the agreed DOCKND MediaShrink roadmap. Earlier versions are cumulative: later versions retain the features of earlier versions.

## 1.0 — First working app
- Basic Android image compression.
- First installation and user test completed.

## 1.1 — Batch compression
- Select up to 50 images.
- Process images sequentially with progress and per-image results.
- Continue after an individual image fails.
- Keep original images unchanged.

## 1.2 — Quality and resizing
- Small file, Balanced and High quality presets.
- Adjustable compression quality and maximum output dimension.
- Save preferences locally.

## 1.3 — Before-and-after comparison
- Preview the original and compressed versions after a batch.

## 1.4 — Output formats
- JPEG, PNG and WebP output.
- Preserve transparency with PNG and supported WebP encoding.
- Record output format in compression history.

## 1.5 — Sharing
- Share individual compressed images.
- Share all successful images from a batch.

## 1.6 — History
- Recent compression history.
- Local thumbnails and individual history-entry removal.
- Clearing history does not delete the saved output images.

## 1.7 — Reliability and accessibility
- Unit tests for savings calculations, byte formatting and output-format metadata.
- Accessibility descriptions for key controls.
- Handle coroutine cancellation without swallowing cancellation exceptions.
- Tablet and smaller-screen layout improvements.
- User-controlled batch cancellation added during final development.

## 2.0 — Final validation candidate
- Correct EXIF orientation handling when an image does not require resizing.
- Align Gradle version metadata and in-app version label at 2.0 (versionCode 9).
- Run the full GitHub Actions unit-test and debug-APK build.
- Verify the APK artifact exists and can be retrieved.
- Resolve any build or test failures.
- Review app permissions, privacy behaviour, image processing, batch handling, history and sharing.
- Prepare one final debug-signed APK for the user's single final device installation.

### Signing and release boundary
The user chose to defer a dedicated release keystore for MediaShrink. Development and CI therefore use Android's debug signing identity. A debug APK is suitable for testing, not a production Play Store release. A future production release must be signed with a separately protected, persistent MediaShrink release key; it must not replace the signing identity of an already-published app.

### Verification status
A roadmap item is not considered verified merely because it is documented. CI results and device-test results must be recorded separately. The 2.0 candidate is not complete until the final workflow run succeeds and the APK artifact is available.
