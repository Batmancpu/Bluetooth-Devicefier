# T700 Companion

An owner-controlled Android companion for the T700 Pro Max, developed independently from the supplied HiWatch Pro reference. The app is offline-first, filters Bluetooth discovery to the verified watch identity, and does not control audio routes or interact with earbuds.

## Current release

The latest published release is [T700 Companion v0.4.2](https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.2), package `io.github.batmancpu.watchcompanion`, versionCode 7. It is signed with the owner's permanent release key and distributed as a direct APK for Obtainium. See [release process](docs/RELEASE_PROCESS.md).

## Current capabilities

- Scan for the observed T700 name and verify its GATT profile before connecting.
- Read battery and standard device information.
- Explicitly enable temporary notifications from the watch's known notify channel.
- Set watch time with a deliberate action, or enable a new off-by-default one-shot automatic sync after the exact watch identity is verified. The owner reports that manual sync works physically; automatic sync still needs a phone/watch test.
- Read the display profile through the known normal metadata request. The physical watch reports **240 × 286**, `H22` / `LY726`, config `0`, algorithm `2`.
- Select a local photo, pan and zoom it in a watch-shaped preview, and export the exact-size cropped PNG.
- Use separate Watch, Wallpaper and Diagnostics screens instead of one long settings page.
- Copy a structured diagnostic report from the header with one tap; raw packets remain opt-in.

The current image editor does **not** upload a face to the watch. The reference app's algorithm-2 path requires a model-specific font/template binary; its exact H22/LY726 resource and physical transfer completion have not been verified. No guessed image-only transfer is sent. See [protocol research](docs/PROTOCOL_RESEARCH.md).

Notification forwarding, call controls, alarms, device settings and health/history sync are not enabled because their T700 commands and behavior are not yet verified. Feature status and evidence are tracked in [feature parity](docs/FEATURE_PARITY.md).

## Privacy and safety

- No advertising, analytics, telemetry uploads, account, cloud API or `INTERNET` permission in the companion.
- No notification listener, contacts, SMS, call-log or accessibility access. Legacy BLE location permissions are capped at Android 11; the app does not collect location.
- Watch packets stay local and in memory; raw payload export is off by default.
- No background scanning, unrelated-device collection, pairing automation, firmware/OTA/DFU, reset or arbitrary vendor writes.

See [privacy audit](docs/PRIVACY_AUDIT.md), [watch isolation](docs/PLAY_PROTECT_AND_WATCH_ISOLATION.md), and [decisions](docs/DECISIONS.md).

## Build and verify

Use the repository's GitHub Actions workflows to build and verify. The debug workflow runs `:companion:testDebugUnitTest` and `:companion:assembleDebug`; the signed release workflow verifies tests, lint, package metadata, ZIP alignment and the pinned release certificate before publishing. Read [AGENTS.md](AGENTS.md) and [NEXT_AGENT_PROMPT.md](NEXT_AGENT_PROMPT.md) before continuing development.
