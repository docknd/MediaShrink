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
- User-controlled batch cancellation.

## 2.0 — Final validation candidate
- Correct EXIF orientation handling when an image does not require resizing.
- Align Gradle version metadata and in-app version label at 2.0 (versionCode 9).
- Run the full GitHub Actions unit-test and debug-APK build.
- Verify the APK artifact exists and can be retrieved.
- Resolve the build and test failures encountered during validation.
- Review source code for permissions, privacy behaviour, image processing, batch handling, history and sharing.

## Verification record — 6 December 2026

- Commit: `6cc02dabc955d5e84899a0b133e2ccc743e31f4d`.
- GitHub Actions run: [47676394869](https://github.com/docknd/MediaShrink/actions/runs/47676394869).
- CI result: **success**; Gradle test/build step and artifact upload both completed successfully.
- Artifact: `MediaShrink-debug`; downloaded ZIP contained `app-debug.apk` (11,833,602 bytes).
- APK file identification: verified as an Android package.
- Signing: debug signing identity; this is not a production release.
- Physical-device testing: **not yet verified**. A successful CI build does not prove the app has been tested on the user's Android device.

## Signing and release boundary

The user chose to defer a dedicated release keystore for MediaShrink. Development and CI therefore use Android's debug signing identity. A debug APK is suitable for testing, not a production Play Store release. A future production release must be signed with a separately protected, persistent MediaShrink release key; it must not replace the signing identity of an already-published app.

## Remaining 2.0 acceptance checks

- Install and launch the single candidate APK on a physical Android phone/tablet.
- Confirm the launcher icon and splash screen display correctly.
- Exercise photo picking, JPEG/PNG/WebP output, EXIF orientation, batch success/failure, cancellation, before/after preview, sharing and history.
- Check large images, storage behaviour and smaller-screen/tablet layouts.
- Record any device-specific defects, fix them, and rerun CI before declaring 2.0 fully complete.
