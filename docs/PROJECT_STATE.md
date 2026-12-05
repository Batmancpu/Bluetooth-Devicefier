## 2026-12-05 — v0.4.7 release lint repair
Release candidate 3014b382e69ef9186b5f64d04ea3be5efb68af13 passed debug workflow 47511412330, but signed workflow 47511412329 correctly blocked publication: Android lint reported two SuspiciousIndentation errors after moving titles into the floating header. This commit adjusts whitespace only in affected Health, Customize and Settings statements; no semantic change. Re-trigger the strict release workflow with the same unpublished versionCode 12 and v0.4.7. Do not claim publication until the exact replacement commit passes signing and release verification.


## 2026-12-05 — v0.4.7 release candidate
Guarded startup/observation commit 7e8f214e0144ade47e085d3a5efffbf8e1e311a3 passed exact debug workflow 47510751275; UI continuation 8e7e8a4107dd8a744319ba4b2318dcf0f37cfcf1 passed exact debug workflow 47511202817. Increment versionCode 11 -> 12, v0.4.6 -> v0.4.7, and publish through the existing permanent signing workflow. Final signed workflow and assets not yet verified. New authorization is limited to foreground connection/clock sync; no unverified automatic reads, new command encoding, notification/call transmission, firmware or face uploads. Physical behavior remains unverified. Next: exact release verification and evidence-first follow-up.


## 2026-12-05 — brrMusic UI parity batch: header and controls
Guarded startup commit 7e8f214e0144ade47e085d3a5efffbf8e1e311a3 passed exact debug CI 47510751275. This batch adds a floating glass title/back/report header, separate saved scroll/search state for Settings subpages, icon-led settings rows, glass-styled Material switches, segmented local theme selection, visible crop-slider readouts, a media-routing help page and refined glass rims. Existing action callbacks and device gates remain; the startup permission callback gains a cancellation guard. No new watch commands, permissions or audio profile operations. Exact brrMusic physical visual parity still pending. CI pending for this batch. Next: verify and publish signed milestone, then continue the UI checklist and evidence-first notification testing. Original matching HiWatchPro APK unavailable from current file search; third-party FitPro notification format alone is insufficient for transmission to V09708.


## 2026-12-05 — Guarded automatic startup and read-observation repair
Starting from signed v0.4.6 (source 6421153fbc01f8a321b325da1b6ce02fde4a268b), owner now specifically authorizes foreground automatic scan/connect and the existing clock sync. First automatic discovery waits for a unique exact-name result; subsequent launches connect immediately to the address locally recognized only after exact identity verification. No address in exports/logs; no auto retries or background worker. Existing saved clock opt-out respected; new preferences default enabled. No automatic unverified reads. Fix explicit event observation when auto time sync already subscribed to UART: reuse current subscription rather than requiring an extra descriptor success to mark event observation active. This is a possible explanation for disabled read actions, not physical proof. Add pure target-selection tests. Existing codec, GATT write endpoints and identity/time gates unchanged. Add Android Bluetooth settings shortcut and routing explanation. No notification/call packets implemented; target protocol evidence pending. CI pending; physical validation unavailable. Next: verify CI, audit full brrMusic behavior and investigate exact candidate push/call protocol before any transmission.


## 2026-12-05 — v0.4.6 signed release verified

The Android-only BR Liquid milestone is publicly released as v0.4.6 (version code 11), exact release source and tag commit 6421153fbc01f8a321b325da1b6ce02fde4a268b. Debug workflow 47508155819 and signed production workflow 47508155724 both completed successfully, including release unit tests, lint, APK build, original pinned certificate verification, package/SDK/permissions/alignment checks and publication. Public release is neither draft nor prerelease. APK T700-Companion-v0.4.6.apk is 6,617,398 bytes; GitHub SHA-256 50ee8a950ae8da231c69f42a817c3c80152a7fa4143163b287c11f0f077028f0. Checksum and version-code assets exist. Existing Android application ID io.github.batmancpu.watchcompanion preserved; signer SHA-256 d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153 matches the pinned release signer. Release: https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.6. Final source audit confirms 13 existing device-action gate blocks and 27 operation-related lines match baseline after normalizing presentation-only wrappers. No watch hardware operations performed. Actual installation, physical watch connection regression, rendering quality, frame performance and exact photo match remain unverified; this is a UI milestone, not full brrMusic parity. Next action: owner may install through Obtainium and inspect Android-only presentation, preferably initially disconnected; preserve all watch safety constraints. No new watch commands, transfers or firmware work authorized.


## 2026-12-05 — Android-only UI milestone v0.4.6 candidate
Batch 9 commit aa52f546737aa7d2f4f5b67d94e8da58718c8332 passed exact-commit Android workflow 47507928291. All nine visual batches passed their debug CI runs. Final comparison against baseline a3a38393edae8cfc9f9a0b1b72c1367d3b700360 shows BLE client, codecs, safety policies, FaceLab and manifest unchanged; 27 existing device/permission/export call lines also match after normalizing presentation-only button wrapper names. This commit increments version 0.4.5/code 10 to 0.4.6/code 11 and supplies release notes. Signed build, lint, permanent certificate, permissions and publication still pending. Do not claim release until workflow and public assets are verified. No hardware operations; actual Android rendering and performance remain untested, exact original photo match pending. Full brrMusic visual parity remains future phone-only polish; no expansion of watch operations authorized.


## 2026-12-05 — Android-only UI batch 9
Batch 8 commit 9709e71bee13e7c3456178ee6f966db862432513 passed exact-commit Android workflow 47507675001. Batch 9 caches navigation blur effects by size/density and adds an original bounded AGSL lens distortion on API 33+, with blur fallback on shader setup failure and solid fallback/opt-out. No device or permission code changes. Repository-wide blob comparison before batch 9 showed all BLE, protocol, safety, crop/export and manifest files unchanged from baseline a3a38393edae8cfc9f9a0b1b72c1367d3b700360. Physical visual/GPU validation remains outstanding. CI pending; no hardware operations. Next: signed Android-only UI milestone release after CI.


## 2026-12-05 — Android-only UI batch 8
Batch 7 commit 6e947f3336b35ec15064fe80cf3c91d609e6262f passed Android workflow 47507370192. Batch 8 adds a phone-local Compose graphics-layer backdrop blur for floating navigation on API 31+, with a persistent opt-out, fallback, and scroll content behind the bar. This uses bounded local GPU layers and does not save screen images or access device operations. No new dependencies; brrMusic uses Kotlin 2.3.20 and Foundation 1.10.0 while this app uses Kotlin 2.0.21 and older Compose BOM, so avoid wholesale port. Full optical refraction and physical UI/performance validation remain pending. Existing device callbacks unchanged. CI pending, no hardware operations. Next: exact-commit safety audit and signed Android milestone release if validated.


## 2026-12-05 — Android-only UI batch 7
Batch 6 commit 5b479916113e0b5be8b1c5ce5598bb45c2c27e32 passed Android workflow 47507148357. Batch 7 adds lightweight spring-driven navigation stretch, vector tab icons, press deformation for existing buttons and navigation rows, and honors the phone-only reduced-motion setting. Existing Material click/disabled semantics and device callbacks are unchanged. This is original compatible Compose presentation code, not the full brrMusic optical backdrop engine; full content-sampling/refraction remains pending due to dependency/API compatibility and physical rendering validation. No new device operations or dependencies. CI pending for batch 7; no hardware operations. Next: safety diff, validation and signed release preparation.


## 2026-12-05 — Android-only UI batch 6
Batch 5 commit 6bd0fb8ba50abc7156c258274b7708f1150b5b62 passed exact-commit Android workflow 47506931820. Batch 6 adds six original procedural wallpaper presets and a phone-local gallery, uses the existing crop/export pipeline and separates display-information reads from editing. Imported photos still work; selected artwork stays in memory until exported. No new device operations, transfer, permissions or changes to FaceLab. Operation callbacks compared unchanged. CI pending; no signed release or hardware operations. Next: elastic phone UI refinement and final release checks.


## 2026-12-05 — Android-only UI batch 5
Batch 4 commit d453c60345c9614a888194d66d2393c015bdd8ba passed Android workflow 47506730040. Batch 5 adds searchable grouped settings, separate read-only device/diagnostics/about/appearance pages, persistent phone-only system/light/dark and reduced-motion settings, and settings search unit tests. The existing device-related callback lines are unchanged; no BLE, permission, firmware, face transfer, dependency or manifest changes. CI pending for batch 5. Next: local customization studio and elastic glass polish, then release validation.


## 2026-12-05 — Android-only UI batch 4
Batch 3 commit aa489febeb4f5ef650bd6448024869db4e3beaf4 passed exact-commit Android workflow 47505260944. Batch 4 adds a dashboard status/battery strip, navigation-only quick links and glass activity metrics using only the existing transient candidate daily summary. Missing and unverified measurements have explicit unavailable states; no fabricated rings/history/goals. Existing operation-related source lines compared unchanged; no device code, manifest, permissions, dependencies or transfer changes. CI pending for batch 4; no hardware operations or signed release. Next: grouped settings and local wallpaper studio polish.


## 2026-12-05 — Android-only UI batch 3
Batch 2 commit 64b8af84eb4f11a04e2a74d4e10777e3c3c48082 passed exact-commit Android workflow 47504999489 (tests, debug APK and verification). Batch 3 adds a reusable vector-like Compose watch frame with dark strap, metallic case, bezel and exact aspect-ratio display; shared by the dashboard illustration and local crop preview. The illustration is approximate because the original photographs were not available to this agent. It does not display or modify the actual installed watch face. Existing crop math, gesture bounds, export, BLE operation callbacks and gates remain unchanged. No new hardware operation, permission, transfer or device capability. Batch 3 CI pending. Next: richer local health and grouped settings styling, motion and release validation.


## 2026-12-05 — Android-only UI batch 2
Batch 1 commit 1c6a35533fc0a87dfcb133c1fafaee8b6492d152 passed exact-commit Android workflow 47504754203 (unit tests, debug APK build, signature/alignment/package/permission checks and artifact upload). Batch 2 reorganizes only CompanionActivity presentation into Watch, Health, Customize and Settings. Watch retains connection, existing clock and observation controls; Health contains the existing activity read and decoded candidate summary plus explicit no-data states; Settings contains the existing read-only setting controls and advanced diagnostics; Customize is local-only preview/export. Per-tab saveable state preserves scroll position. Existing operation-related lines were compared and are unchanged. No new device capabilities or permissions, no watch transfer and no hardware operations. Batch 2 CI pending; no signed release or physical UI validation yet. Next: local watch renderer and richer presentation, then release after verified CI.


## 2026-12-05 — Android-only UI batch 1
Owner-approved restriction: phone presentation only; no new device operations. Batch 1 adds an original, dependency-free BR Liquid gradient theme, translucent panels and a spring-selected floating navigation capsule; existing Watch/Wallpaper/Diagnostics destinations and every existing operation callback/gate are unchanged. The launcher package/signature/version are unchanged; no production publication in this batch. CI pending for this commit; no hardware operations performed. Optical backdrop/refraction, four-tab organization, precise photo-matched model and further polish are later UI-only batches. Do not add new BLE capabilities or face uploads.


# Project state — canonical handoff

**Last consolidated:** 2026-12-05 (Asia/Kolkata)
**Repository:** Batmancpu/brrWatch (previous URL `Bluetooth-Devicefier` redirects)
**Primary branch:** main  
**Active application:** T700 Companion
**Latest verified release:** v0.4.5 (versionCode 10), permanent signed GitHub Release
**Latest verified release source:** `c11c9a647c59487bf78900e374e5d432836b28bb` (debug run `47488588748`; signed release run `47488588873`; 76 annotated tests)
**APK:** 6,568,246 bytes; SHA-256 `39e18650bca72987743cc98e5a0dd258736da718ccb8bd143e8f10af914f66e6`
**Certificate SHA-256:** `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153`
**Release:** https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.5
**Current feature status:** v0.4.5 includes a read-only DND schedule query derived from HiWatch Pro; response/value comparison on physical V09708 remains pending.
**Release validation:** debug and signed workflows passed on the exact release commit; permanent certificate, package/version, APK signature, ZIP alignment, permissions, and published checksum were verified. The direct APK and checksum are available from the public release; release is Obtainium-ready. No DND query was sent by this agent.
**Latest workflow artifact:** `T700-Companion-v0.4.5-debug-APK`, built by run `47488588748`; the published signed asset is `T700-Companion-v0.4.5.apk`.
**Latest CI source:** `9e36a97f906370467d86feedff27ae529b8c2b08` (Android run `47491006726` SUCCESS; 92 annotated tests and debug APK verification passed).
**Current implementation batch:** read-only automatic heart-rate monitoring configuration query derived from HiWatch Pro key 8; decoder, policy and Android path are CI-verified. It reads configuration only; the physical response remains unobserved and no setting write or measurement is implemented. The previous sedentary read batch passed CI run `47490306911` (84 annotated tests).

## Current authoritative objective — 2026-12-05

The user has authorized full implementation, one verified batch at a time, of a privacy-first independent companion for the T700 Pro Max. Continue beyond plans and research until useful supported features are implemented; never stop after a partial batch if independent work remains. Keep the existing application ID `io.github.batmancpu.watchcompanion`, repository branch `main`, stable signing identity and Obtainium-ready signed release path.

Safety constraints remain absolute: never send guessed commands; never use OTA/DFU, firmware, bootloader, factory-reset, destructive, or arbitrary flash operations; never disturb earbuds or other Bluetooth devices. The first physical watch-face upload must remain a separate user-initiated action and is disabled until a target-specific image package and normal-transfer completion behavior are validated. Do not claim physical validation based on CI.

Latest user evidence: the actual watch reports 240×286 pixels, watch model H22, main model LY726, config 0, algorithm 2. The user reports that time synchronization works on the watch. The latest supplied diagnostic export's time-sync field says “Not attempted” for that session, so preserve the distinction. See `docs/DEVICE_PROFILE.md` and `docs/PROTOCOL_RESEARCH.md`.

Time sync commit `877a343c555a8d852e5777b5fe86d7ae2b1845e6` passed run `47361486592`; offline dial-frame commit `d93dedd2e8df66faffc7b3499c92270b6b807956` passed run `47375243757`; the chunk-bound correction `3c6c0e36c7ad29c62677d00b92754d19bb6ab712` passed run `47384756039`; crop regression `57cf2bc288177cde8d7fbc887a08a0131d2a41d6` passed run `47385509676`; and raw-packet removal `775aae71dafaf1e03ddf65d52ca4a6c171ac48be` passed run `47386600005`. Commit `6fac42b1d7e415a4d98f44c6ca4baf154a64a2ea` adds a read-only daily activity notification decoder and transient UI summary; run `47390241772` passed all 43 JUnit tests, APK build, signature/alignment/package checks and artifact upload. Commit `f32a9a43ad5ade8130e3a13d4ade985fe16ed10e` implements the exact APK-derived manual daily-summary read request; run `47482039754` passed with 52 tests. Alarm-list candidate commit `98abf9e8494d316bedabd511c4bd7f4d1b6178ad` passed run `47483383907` with 62 tests; invalid-date/leap-day parser hardening commit `7b13f4dd7f7a32e072ca5551c5b0bcae078660bc` passed run `47483802619` with 63 tests. Release commit `26ede901298da229567842db6013d9694ad33942` passed debug run `47484282793` and signed release run `47484282800`; permanent certificate `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153` was verified. Public non-draft/non-prerelease v0.4.3/code 8 points to that exact commit. APK size 6,551,862 bytes, SHA-256 `5570aeec6cd4c95a6adc145772c58d1d41f21a216048c6f1917bc2aa3468aa2f`; checksum independently matched after downloading the asset. Link https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.3. Alarm and daily-summary requests remain physically unverified; no agent sent BLE commands.

Historical sections below are preserved for audit. Their earlier statements about project scope, APK availability, dimensions, signing and feature status are superseded by this current snapshot and later dated entries.

## 1. Current objective

Maintain and expand the existing one-app T700 Companion into a privacy-first independent replacement for the useful HiWatch Pro features verified on this physical watch. Reuse the existing BLE client, typed protocol code, offline wallpaper preview and direct signed GitHub Release pipeline. Continue implementing safe features in small, tested batches; a diagnostic-only prototype is not the goal. The exact fingerprint-matching HiWatch Pro APK is available privately to the current workspace and is never committed to public GitHub.

## 2. Functional target

Keep the companion offline-first and owner-controlled. Implement only T700 features supported by exact protocol and device evidence: time, notifications/calls, settings, health/history, and normal custom-face transfer where safely verified. No ads, telemetry, mandatory account, unrelated networking, unnecessary permissions, firmware updates or destructive operations. Background service and battery optimization work comes only after verified foreground features; battery use must be measured rather than promised.

## 3. Current repository state

- Canonical repository: `Batmancpu/brrWatch`; primary branch `main`.
- Active Android module: `companion/`, Kotlin and Jetpack Compose, minSdk 26 / targetSdk 35, package `io.github.batmancpu.watchcompanion`.
- Latest release: signed v0.4.3, versionCode 8; permanent owner signing identity retained and verified.
- Latest verified release source: `26ede901298da229567842db6013d9694ad33942`; release run `47484282800` passed and published direct APK/checksum assets.
- Current privacy cleanup replaced a raw notification test capture with a synthetic parser fixture and removed the raw bytes from current docs; run `47386600005` passed. Historical commits remain immutable.

## 4. User environment and constraints

- Watch: T700 Pro Max / T700Pro Max, purchased around ₹1,200 in India.
- Watch is not Android/Wear OS.
- Only practical watch-to-phone interface available to user is Bluetooth; no USB/data cable.
- User does not want to brick or otherwise damage the watch.
- Phone: OPPO Reno10 5G, Android 15 / ColorOS 15, Dimensity 7050.
- User can operate Android and GitHub; avoid requiring desktop, ADB, Termux or local Android Studio unless unavoidable and explained.
- User wants one functional, maintainable companion app rather than a diagnostic-only prototype or a chain of unrelated tools.
- Premium Liquid Glass style is desired for the eventual polished UI. The diagnostic tool should be clean and efficient; don't let aesthetics undermine functionality.

## 5. Verified physical-watch evidence so far

From user-supplied nRF Connect screenshots:
- Advertised local name: T700Pro Max.
- BLE device type: LE only.
- Advertising type: Legacy.
- Flags: LE Limited Discoverable; BR/EDR Not Supported.
- One RSSI sample: approximately -80 dBm; not a stable characteristic.
- Scanner displayed a reserved company identifier 0x344C in manufacturer data.
- GATT services shown:
  - Generic Access — 0x1800
  - Generic Attribute — 0x1801
  - Device Information — 0x180A
  - Battery Service — 0x180F
  - Vendor/unknown service — 6e400001-b5a3-f393-e0a9-e50e24dcca9d
  - Unknown 16-bit service — 0xFFFF
  - Human Interface Device — 0x1812
  - Device Information 0x180A appeared a second time in the screenshot.
- The GATT screen displayed connected/disconnect and NOT BONDED.
- The first image shows primary services only; no characteristic list or descriptors were expanded.
- A Bluetooth MAC was visible in the original screenshot; it is redacted from repository docs because this repo is public.

**Critical:** the vendor UUID ends in cca9d, not cca9e. Do not assume Nordic UART semantics or known characteristic UUIDs. The service's characteristics, descriptors and packet format remain unknown.

## 6. Original HiWatchPro APK

The user supplied /mnt/data/HiWatchPro.apk in the originating ChatGPT session. The exact file is fingerprinted in docs/APK_REFERENCE.md.

Verified archive-level facts:
- 111,842,623 bytes (106.66 MiB).
- SHA-256 d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc.
- 4,623 archive entries.
- 13 DEX files, including the two under assets/audience_network.
- No top-level lib/ entries in the archive listing.
- Strings/resources include HiWatchPro, 1.3.79, xfkj.fitpro and com.legend.bluetooth.fitprolib, plus Yichip, Telink and Realtek/RealSil DFU/OTA SDK namespace strings.

These observations do not prove the T700's chipset. The app may bundle code for multiple models. Package ID and manifest details still need proper parser-based verification.

APK omitted from this public repository because it is 106.66 MiB (GitHub blocks regular Git files above 100 MiB) and is a proprietary app binary. Do not use Git LFS or other delivery to publish it publicly without user's explicit rights/authorization and a privacy decision. The user can attach the exact file privately to an AI agent session; verify SHA-256 before relying on it.

## 7. Current status by workstream

| Workstream | Status |
|---|---|
| Repository handoff docs | Being established |
| Physical watch identification | Partial |
| BLE advertising details | Partial, screenshot only |
| Full GATT characteristics/descriptors | Not collected |
| Safe Device Information reads | Not collected |
| Chipset identification | Unknown |
| HiWatchPro static reverse engineering | Basic archive/string inspection only |
| HiWatchPro feature map | Not completed |
| Runtime protocol capture | Not collected |
| Message/call protocol | Unknown |
| Watch-face file format/protocol | Unknown; original app allows photo/album-based custom face workflow per prior discussion, exact implementation unverified |
| Diagnostic Android app | Not implemented |
| Final companion app | Not started |
| Battery benchmark | Not applicable yet |

## 8. Critical next actions

1. Verify this documentation commit exists on main and read it from GitHub.
2. Have the next coding agent inspect the exact APK after the user provides it to that agent; parse manifest/package/version, inspect resources and decompile relevant application code.
3. Identify device-family routing and protocol selection inside HiWatchPro; distinguish bundled SDKs from the code path selected for this watch.
4. Design the one-shot diagnostic app's data model and guided flow before coding.
5. Ensure it can inspect BLE advertising/GATT, read supported information, import optional Bluetooth HCI snoop captures, analyse local image metadata and export a comprehensive report.
6. Keep all protocol writes disabled until individually understood and approved. Watch-face transfer may eventually be a reversible app-level operation, but do not send guessed payloads.
7. Build and test through GitHub Actions; device testing must be labelled as not performed until the user reports results.

## 9. Open questions

- What chipset is physically inside this specific T700 Pro Max?
- What characteristic UUIDs and descriptors are beneath the vendor and 0xFFFF services?
- Are any useful characteristics readable without bonding?
- What device information values does 0x180A expose?
- Which HiWatchPro device-family branch does this watch select?
- What is the exact notification/call/health synchronization protocol?
- What image dimensions, formats, packing, metadata and packet/acknowledgement protocol does watch-face upload use?
- Can a Bluetooth HCI snoop log be conveniently exported from the user's OPPO/ColorOS build without a PC?
- Does the device accept custom faces beyond the vendor app's templates?

Do not silently fill these gaps. Record evidence and confidence as it becomes available.


## 10. Update — two-part APK preparation and next-agent prompt (2026-11-14)

- The original HiWatchPro APK was split into two byte-exact parts for private transfer. Sizes and SHA-256 values are documented in `docs/EVIDENCE/APK_PARTS.md` and `docs/EVIDENCE/APK_PARTS.json`.
- Both parts were reassembled in the working environment; the output matched the original size (111,842,623 bytes), SHA-256 (`d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc`) and passed byte-for-byte comparison.
- The split part files are downloadable ChatGPT artifacts, **not committed to this GitHub repository**. The repository was last observed as public. Do not add the proprietary binary or parts to public Git history. The user must make the repository private and authorize private storage before a future coding agent adds the parts.
- Each chunk is about 53.33 MiB. GitHub browser uploads have a 25 MiB per-file limit; command-line Git allows up to 100 MiB per file. These chunks therefore require a Git CLI/agent environment, not browser upload.
- Added `NEXT_AGENT_PROMPT.md` as the canonical copy-ready prompt for the next AI. `AGENTS.md` now requires refreshing it in the same commit as every substantive change, alongside project state/session log updates.
- Added `docs/EVIDENCE/APK_PARTS.md`, `docs/EVIDENCE/APK_PARTS.json` and `tools/reassemble_HiWatchPro.py`.
- No Android diagnostic app has been implemented; no Bluetooth or firmware operation was performed.


## 11. Implementation update — 2026-11-14, WatchProbe 0.1.0
- First native Android Kotlin/Jetpack Compose project added under `app/`, with Gradle 8.9 / AGP 8.7.3 / Kotlin 2.0.21 and GitHub Actions debug APK builder.
- Phone-only workflow: permission-gated BLE discovery, manual watch selection, GATT service/characteristic/descriptor enumeration, READ-only unencrypted characteristic reads, local status and evidence.
- Optional local metadata analysis for uncompressed H4 btsnoop (no captured payload retained/exported), and local image bounds inspection (no watch-face upload).
- ZIP research export includes environment, device, advertising, GATT, safe readable values, imported capture summary, image input dimensions, APK reference, diagnostics, readable Markdown report and privacy notes.
- Default ZIP redacts Bluetooth addresses, raw advertising/manufacturer bytes and opaque characteristic values. User may explicitly enable local raw export and must inspect before sharing.
- No Android binary or real-device test had been verified when this code was first committed; GitHub Actions must establish build status. No watch operations were performed by this agent.
- The original HiWatchPro binary or split parts were not present in the current session; static reverse engineering is a remaining blocker, but does not block baseline GATT diagnostics.
- Next: verify CI compile/unit tests and artifact, fix failures if any, install/test on OPPO Reno10 5G and export the first watch report. Then use verified report and privately provided exact APK/captures to map watch-specific protocol.


### CI repair 1 — 2026-11-14
- Initial GitHub Actions run 43620460480 failed before compilation in android-actions/setup-android@v3 because sdkmanager rejected obsolete `tools` package. This was workflow infrastructure, not a Kotlin compile result.
- Replaced setup-android action with direct runner command-line SDK installer. Re-run triggered on main by workflow change; results must be verified independently.


### Verified CI artifact — 2026-11-14
- First CI run 43620460480 failed only during SDK setup. Follow-up run [43620616666](https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43620616666) on commit `7dff8fea6310ab9dbeb90b1ffca53de9e3e5c361` completed SUCCESS.
- Gradle ran `:app:testDebugUnitTest`, `:app:assembleDebug`, plus APK upload. Build was successful with 41 actionable tasks, 41 executed.
- Artifact name: `WatchProbe-0.1.0-debug-APK`; artifact ID `14124400066`. Contains `app-debug.apk` (9,510,840 bytes), SHA-256 `f89e60bfa1d7b365e74d88e93fff7af106f59cfaf8b820d3909410acb5e7de72`. Downloaded and verified ZIP integrity and inner APK ZIP structure. Artifact retention: 30 days per workflow.
- This proves build/packaging and local unit-test execution, NOT that Bluetooth scanning, GATT reads, permission UI or watch safety have been tested on the physical watch.
- No physical watch operations were performed. User should install APK, run scan/read, and provide REDACTED ZIP for evidence-based next phase.

### Installation failure report — 2026-11-14
User reported that WatchProbe 0.1.0 APK would not install on their phone. No exact Android error code or screenshot was supplied in this message. Downloaded previous APK `WatchProbe-v0.1.0-read-only-debug.apk` was checked locally: SHA-256 matches the CI report (`f89e60bfa1d7b365e74d88e93fff7af106f59cfaf8b820d3909410acb5e7de72`), ZIP archive integrity passes, package ID appears as `io.github.batmancpu.watchprobe`, and APK Signing Block v2 record exists. This does not prove device acceptance. The CI workflow was augmented with `apksigner verify`, `zipalign -c`, and `aapt dump badging` to validate output before publishing future artifacts. Await CI results and exact installer message to diagnose ColorOS restriction, source permission, package conflict, or file-transfer issue. Do not claim the problem is fixed until installed successfully.

### Installation validation result — 2026-11-14
Official verification CI run 43621720479 SUCCESS: APK compiles and passes unit tests; apksigner verifies valid v2 signature, zipalign passes, aapt reports package io.github.batmancpu.watchprobe, minSdk 26, targetSdk 35. New APK artifact ID 14124885541 from run; downloaded APK 9,510,840 bytes, SHA-256 510895c0c2b2fb420d5b73ee376e01eeba25ad650fb3505802ac05b7ae9a493b, archive integrity passes. This does NOT prove installability on OPPO ColorOS 15. Next action requires the exact system install error if failure persists and consideration of permissions/installer-specific policy and package certificate conflicts. No watch hardware accessed.

## 2026-11-14 — Companion development started from physical WatchProbe export
User uploaded private sanitized report `WatchProbe-20261114-2317.zip`; inspected its 12 files. Confirmed successful scan/connect/read, 8 GATT service entries, 24 characteristic entries, manufacturer LY716, firmware V09708, model MI RC, hardware 01, 100% battery at snapshot, vendor CC(C)A9D and FFFF write/notify endpoints. Private raw data OFF, protocol-events.jsonl empty, snoop imported=false. Report does not provide proprietary packets or opcodes, nor proof of chipset. Never commit raw ZIP.
User explicitly requested to begin a functional companion APK and defer aesthetics. Created separate `companion` module, version 0.2.0 and package io.github.batmancpu.watchcompanion. Implements T700 scan/manual connect, standard battery and device-info READ, explicit optional approved CCCD-only passive subscription on battery/…CCA9D/003/FFFF/FF11, local privacy-first report. No app-level writes, no fake UI for unsupported functions. Updated Actions to build/test/signature-verify both modules; build status and physical companion test still pending at authoring. See docs/COMPANION_STAGE1.md. Original HiWatchPro APK's SHA/reference exist, but its binary is not in current accessible conversation/Library/container.

### T700 Companion 0.2.0 build verified
GitHub Actions run https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43623972393 (source commit 554438ea7c03b0c14bfafd0ff9b88b78c5f020de) PASSED: both modules unit tested and assembled, official Android apksigner v2 verify, zipalign -c and aapt badging. Companion APK is package io.github.batmancpu.watchcompanion, minSdk 26, targetSdk 35, version 0.2.0; artifact ID 14125256837. Downloaded and locally verified ZIP and APK archive integrity. APK size 9,494,460 bytes, SHA256 8d8f6e160cd03d285009998876f84a4ebf2769a6efae59ad08789bb44f8c47a4. This is DEBUG-signed; future builds may have different signing identity and require uninstall before installation, until stable signing setup. There is no physical-phone/watch test of companion yet. WatchProbe physical export had 24 characteristic entries (15 READ_OK, 5 not readable, 1 SecurityException, 3 read start failures).


## 2026-11-15 — WatchProbe retired; companion only
**Current goal:** Maintain T700 Companion as the sole Android application. After the user's successful physical WatchProbe read-only survey, WatchProbe is no longer necessary on their phone. User explicitly requested its retirement/removal. The former `app/` module and its CI build/artifact have been removed from main; its original source remains recoverable only through Git history. Do not recreate WatchProbe or require another diagnostic installation unless new evidence makes that necessary and the user agrees. The **sanitized watch findings** (8 GATT service entries; 24 characteristics; LY716; V09708; MI RC; battery 100% at inspection; proprietary vendor notify/write endpoints) remain documented in `docs/DEVICE_PROFILE.md`. The private WatchProbe ZIP has not been committed. Future builds target only `:companion:testDebugUnitTest` and `:companion:assembleDebug`. Watch-specific advanced command support is still blocked by absent verified protocol traces/accessible original HiWatchPro APK; never send guessed vendor commands. Signing remains ephemeral debug signing until a permanent release key is securely configured. Physical T700 Companion v0.2.0 operation has not been verified by the agent. Repository cleanup itself cannot uninstall an app from the user's phone; user may remove WatchProbe through Android Settings > Apps.
**Cleanup verification:** The new companion-only GitHub Actions run is triggered by the workflow/configuration change; record its outcome after execution. Existing verified companion v0.2.0 artifact remains from run 43623972393. No watch-side operations were performed during repository cleanup.

## 2026-11-15 — v0.2.0 hardware evidence and v0.3.0 functional test build
Uploaded user file `T700-Companion-20261115-0109.zip` was read. `companion-state.json` states connected, 8 services, 100% battery, manufacturer LY716, firmware V09708, hardware 01, model MI RC. Three notification CCCDs enabled; exactly 2 proprietary vendor notification packets, 20 bytes each, from channel 6e400003-...-cca9d. `private_watch_payloads_included:false` and `vendor_write_commands_sent:0`; no command semantics can be decoded from packet lengths alone. `session-log.json` shows multiple scans requested with Bluetooth OFF and repeated scan restarts.
Implemented Kotlin companion v0.3.0: Bluetooth-enable prompt, scan duplicate suppression, new phone notification observer opt-in NotificationListenerService that records only allowlisted app class / event kind / timestamp (no content), guided experiment window correlation with watch-origin messages, offline selected-image crop/PNG export, clock check, expanded ZIP export, unit tests. Only standard BLE CCCD writes remain; no user-proprietary time/messages/call/health/faces commands sent. Build and physical testing pending CI at authoring. The original fingerprinted HiWatchPro APK binary could not be found by container or Files conversation/Library search; protocol command extraction requires exact APK bytes. See docs/FEATURE_ROADMAP.md. WatchProbe retired.

### 2026-11-15 v0.3.0 Kotlin compiler fix
Initial CI run 43634665772 FAILED at `companion:compileDebugKotlin` because `PhoneNoticeLab.enabled` generated setter and manually declared `setEnabled(Boolean)` had the same JVM signature. Changed method name to `setMonitoringActive(Boolean)` in service state object and Activity call sites. No hardware action. Re-running CI; don't claim passing APK before verifying.


### v0.3.0 release verification — 2026-11-15
GitHub Actions run 43634806135 (source commit 5086f0d5fff1b2942098c51514051cc6e829c8dc) completed SUCCESS: :companion:testDebugUnitTest, :companion:assembleDebug, Android apksigner v2, zipalign, aapt metadata. Package io.github.batmancpu.watchcompanion, version 0.3.0/versionCode 3, minSdk 26, targetSdk 35, label T700 Companion. Artifact ID 14130235385, name T700-Companion-0.3.0-debug-APK. Extracted companion-debug.apk is 9,511,020 bytes; SHA-256 6c00c77fa0cf89e910e991d1c972a8a405e7eef4f537e53b74b60b4c616437a5. Both artifact ZIP and APK archive integrity passed. This is still a CI debug-signed APK, may require uninstall of previous CI-signed 0.2.0 due signing certificate mismatch. Actual v0.3.0 execution on watch/phone remains pending user verification. No developer-side watch operations performed.


## 2026-11-15 — v0.3.1 Play Protect compatibility and strict watch-only connection
User reports the sideloaded v0.3.0 APK is **blocked by Google Play Protect**, and wants their usually connected earbuds left entirely alone. Google Play Protect developer guidance and Google's enhanced fraud-protection announcement for India identify BIND_NOTIFICATION_LISTENER_SERVICE as a sensitive capability that can trigger installation blocking of apps sideloaded from messaging/file/browser sources. This is a **likely explanation, not a proven root cause without the exact dialog**. Never recommend disabling Play Protect or disguising permissions.
**Changes:** For v0.3.1, remove the Android NotificationListenerService entirely, including the class, manifest service declaration, system permission settings button, automatic phone event storage, and corresponding test/assertion. Retain manual WhatsApp/SMS/call *named test windows* only: the app can count incoming watch-origin BLE packets while user manually performs an action, but it cannot detect or forward phone messages/calls. No Internet, Accessibility, SMS, contacts or call-log permissions. Add build-time checks to reject a manifest that declares the sensitive notification listener or INTERNET.
**Watch/earbud isolation:** BLE scanner now uses exact advertised-name scan filters (`T700Pro Max` and `T700 Pro Max`) and a second exact-name check before collecting/connecting. Connection action rejects devices not present in that scan; after GATT discovery, reject any peripheral lacking the watch's previously verified vendor service `6e400001-b5a3-f393-e0a9-e50e24dcca9d`, `FFFF` and `180F` battery service. No pairing, device-list enumeration, system-audio controls, audio-profile API use, Bluetooth adapter resets or changes to existing earbud links. Only a GATT belonging to the selected watch is closed. No hardware test by agent; actual device's name/services were previously observed.
**Version:** `T700 Companion v0.3.1`, versionCode 4, package unchanged `io.github.batmancpu.watchcompanion`, still CI-generated debug signed. Certificate can differ across CI builds; may require uninstall of earlier 0.2.0/0.3.0 debug APK before installing. Removal of the listener **does not guarantee** Play Protect installation acceptance, as APK reputation and other checks exist. Capture the exact wording or screenshot of any remaining Play Protect block and use Google's official developer appeal/review process if incorrect. Tests/build pending CI at this entry.


## v0.3.1 packaging verification, 2026-11-15
CI run https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43636700958 for source commit 4377eb822cf1fb307b4b1fcdc7a2bcbdabe407c3 completed SUCCESS. Gradle :companion:testDebugUnitTest and :companion:assembleDebug PASSED; official Android apksigner v2 verification PASSED; zipalign and aapt badging PASSED. CI asserts compiled manifest does not contain BIND_NOTIFICATION_LISTENER_SERVICE and does not request INTERNET. Package io.github.batmancpu.watchcompanion, versionCode 4/versionName 0.3.1, minSdk 26, targetSdk 35. Artifact ID 14130278568, name T700-Companion-0.3.1-debug-APK. Downloaded artifact, extracted companion-debug.apk, unzip -t PASS; file size 9,510,844 bytes, SHA-256 e0e310841c5891076d868f1a3e7c121bbd00dd7d4d01bd349f0f6114d71b8ccb. Delivered exact file as T700-Companion-v0.3.1-watch-only.apk. This does NOT establish Google Play Protect acceptance or on-device operation; user must test. Debug signing identity may be ephemeral and incompatible with previous installs; long-term stable release signing is pending. No physical-watch operations performed by agent.

## 2026-12-04 — exact reference APK research checkpoint
Owner authorized full independent T700 companion feature parity and permanent signed release, sequential exact-parent batches. Actual starting main 5c8d57dacee2f09bfd7b512abbba0da7c64fd79e. Exact supplied APK accessible privately and SHA/size verified. Binary manifest parsed, classes11.dex targeted instruction analysis identified normal UART profile matching physical cca9d endpoints and packed time frame. FFFF explicitly identified as OTA-related in original Profile and Yichip SDK; never use for application writes. See docs/PROTOCOL_RESEARCH.md, docs/FEATURE_PARITY.md, docs/PRIVACY_AUDIT.md. No physical operations, runtime changes, release/signing changes, or new Android tests in this documentation checkpoint. Full call graph, response handling, capabilities, face transfer and privacy audit remain pending. Next: complete traces, then offline typed time codec/tests, safe connection hardening and protected signing pipeline in separate CI-verified batches. Do not send unverified commands. APK and private disassembly remain outside repo. Prior 0.3.1 debug artifact remains latest known build; no production release.

### Offline time codec batch
Added FitProTimeCodec and seven fixed-vector JUnit tests (minimum/maximum year, leap day, explicit India timezone, DST and two out-of-range cases). Independently calculated expected packed vectors using Python. No Android SDK/Kotlin compiler available locally; CI required. This is an offline codec only, not a watch time-setting feature. No transport or UI write enabled. Main parent 86af3e9382de981168217d0c6aa9da7fec628c5a was documentation-only and did not trigger path-filtered CI. Next: poll this code batch CI; trace acknowledgement and device capability path before enabling a user-initiated write. No hardware operations or signing changes.

### Release foundation batch
Offline codec commit 1e3959e3373ec0b87805360cd37c5ebcc6a067f2 succeeded in Actions run 47295567214; tests, assemble, debug signature/alignment and artifact upload all passed. Added signed release workflow, fail-closed signing/verification script and owner setup docs. No production signing key or credentials available; no key generated or release published. Unsigned workflow validation pending CI. No device operation. Next complete this batch CI then harden BLE, implement safe time test only after acknowledgement/handshake review, and obtain owner-controlled signing setup.

Release foundation validation run 47296338473 FAILED at lintRelease (CoarseFineLocation, AndroidManifest.xml). Repair: add ACCESS_COARSE_LOCATION only up to API 30 alongside existing legacy fine location and request both only on API <=30; update signing permission allowlist. Android 31+ remains Nearby Devices only. No lint bypass. CI rerun pending.

### BLE safety batch
Release foundation repair ef1522b8038c3920b7a0a8bddec76151f51da884 passed both Actions runs 47296711978 (debug) and 47296712015 (unit tests, lint, unsigned release; publish skipped). New batch isolates scan callbacks by generation, stops failed scans, covers discovery in connection deadline, closes failed/stalled GATT instead of overlapping timed-out ATT operations, guards posted subscription continuations against stale connections, clears prior session event buffers on new connection, and removes FFFF/FF11 CCCD observation due to APK OTA evidence. Two new pure guard tests; updated OTA observation denial test. No app-level writes or audio controls. CI pending; hardware/reconnection/background behavior remains untested. Next: validate this batch, then continue typed time response decoder and first explicit state-changing test gate.

### Explicit time test batch
BLE safety commit 923c1beb0b03d8b173c62bfa0aba0d0c41709641 passed debug run 47297161301. Added strictly identity-gated one-shot Set Watch Time test, normal UART write-with-response, conservative DC acknowledgement parser, 5s timeout and disconnect, no automatic writes or retransmissions. User must explicitly tap on physical watch; no physical test performed. ACK parser fixtures synthetic from reference receive semantics, not raw watch captures. Corrected stale FF11 UI text. CI pending. First hardware test: connect, verify four identity values, enable UART observation, tap Set Watch Time once, compare watch's displayed time with phone and note result. If no ACK, stop; do not add pairing/setup writes without evidence. Signing still blocked by owner key/backup. Other feature groups pending.

### Verified checkpoint
Time-test commit c6c6edf723def697babac508687bb869511475b1: Actions 47297634054 completed SUCCESS, 17 annotated unit tests in source, debug build/signature/alignment/metadata/upload passed. Artifact 15821739063 debug ZIP digest d2a160b10126a284e32881e88f591327e1d6dbaf7bb33296fe35f2a0152d728d, not APK hash. No production release or hardware test. Release foundation earlier unsigned validation run 47296712015 passed; latest runtime release-mode validation required. Owner signing key/secure backup and actual watch ACK test remain human prerequisites. See TEST_MATRIX, PROTOCOL_RESEARCH, RELEASE_PROCESS. Continue other protocol groups with exact evidence; no claim of full feature parity.


### 2026-12-04 — permanent signing setup authorized
Owner confirmed all four signing secrets, fingerprint and backup confirmation variables are configured and the private backup retained. First release candidate v0.4.0/versionCode 5; exact runtime from last CI plus packaging/version updates. Explicit release-prefixed push on main triggers gated publication; normal pushes do not publish. PKCS12 signing type explicitly selected. Publish only after required checks and matching certificate. Physical time test and other unimplemented features remain outstanding. CI and publication pending at commit time.


### Verified first production release — v0.4.0
Source e54097139aa497f1be546a3b77b32ddba159ec32; debug run 47299335984 and signed release run 47299335977 both SUCCESS. Release tests, lint, assembly, signature, alignment, package/version and pinned fingerprint checks passed. Publish job 144927522418 succeeded. Public non-draft non-prerelease v0.4.0 points to exact source; versionCode 5, APK 6519038 bytes, SHA256 69326fa60cca8da9e7296d3a7b3111d0fae7e5911a4830a47fbf4ed932376783, certificate SHA256 d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153. Release https://github.com/Batmancpu/Bluetooth-Devicefier/releases/tag/v0.4.0. Owner confirmed private backup and configured credentials. No secret values committed. Hardware time sync and full feature parity are not yet verified; next step is physical explicit time test, then other protocol groups. Existing debug installation may need uninstall before production install.


### 2026-12-04 — physical time sync and offline face editor
Owner reports time sync works on T700Pro Max; screenshot shows connected LY716/V09708/01/MI RC, battery 70%, ACK received, 14 UART events. Owner photos establish rounded-rectangle watch shape, not pixel resolution. ZIP link was a filename presented as HTTPS and no actual ZIP attachment was retrievable; screenshot evidence only. Fix bounds-only image decoder false failure, bounded orientation-aware decode on API 28+, gesture/slider crop preview and matching local PNG export, temporary vector app icon, copyable privacy-aware diagnostic JSON, dynamic actual version and accurate time status. Retail listings suggest 240x285 but other variants 240x286/296; use 240x285 labeled preview estimate only. Original APK's read-only dial-info query (group 0x20 key 0x02) is identified but not enabled yet; exact device reply/framing needs validation. No new BLE commands, firmware writes, OTA, face upload, or permissions. First signed v0.4.1/code6 candidate. CI and publication pending.


### v0.4.1 verified, v0.4.2 display metadata candidate
v0.4.1 released from 79572498835f51f8b488f95d7800f3afe65e0947, debug 47304496269 and signed 47304496277 passed; APK SHA256 0c61ea6621d899c6cdf8a75fae6b535c49e8844b0fc15409eb207cae8be652f5, permanent certificate unchanged. v0.4.2 adds explicit identity-gated read-only dial-info query CD00052001020000; reference SendData.getDialClockInfo/getReadDialValue/getNoValueProtocol and BaseReceiveData.setDialUpdateInfo/parseDialInfo prove normal display query, big-endian dimensions at payload bytes 2..5 (NumberUtils.bytesToShort). No paired/firmware/update commands, no response write, no retries. Strict matching frame and bounded reassembly/metadata length checks; only dimensions in accepted 64..640 range affect local crop, no upload. Test fixtures synthetic; device-specific reply pending. User can tap Read watch display dimensions after connecting/subscribing, then copy diagnostics. CI/publication pending.


### v0.4.2 verified publication
Source 42b28c1fa21d25b1b0c38d0e7fd336116cb7f824; debug run 47305100695 and signed run 47305100882 both SUCCESS. Publish job 144947100793 passed permanent certificate verification/package version 7, public nonprerelease v0.4.2; APK 6535478 bytes, SHA256 99340855b1532f08513c5bf24aa079df054109cd2a5af3fbdcb467d81555c124. 22 annotated test cases; release lint passed. Physical display metadata response and real photo picker/crop validation pending. Owner should connect, opt in to UART observation, request display dimensions once, test photo selection/crop, copy diagnostics and paste privately. No firmware or face upload. https://github.com/Batmancpu/Bluetooth-Devicefier/releases/tag/v0.4.2


## 2026-12-04 — offline normal dial transfer frame batch
The current source change adds typed offline frame encoders for 0x1F/key 0x01 data chunks and key 0x03 finish, plus synthetic vector and bounds tests. The APK-derived config rule is 120 bytes when config bit 1 is set and 200 otherwise. These primitives are not called by the BLE layer. The device-specific start package, H22/LY726 font/template, native image conversion, status-reply parsing, transfer flow control and physical acceptance remain unresolved. Do not enable or send a face upload.


## 2026-12-04 — enforce configured dial chunk size
Review of the offline codec found that it selected the correct 120/200-byte limit in a helper but did not apply the smaller limit to individual frames. The encoder now requires the config byte and rejects chunks over that profile's selected limit. Added boundary coverage; no protocol call site or hardware transmission is enabled.


## 2026-12-04 — crop geometry regression coverage
Updated the pure geometry tests from the obsolete 240×285 estimate to the physical 240×286 profile and added an exact fallback rectangle case. The actual preview and local PNG export already share the same crop geometry; this change aligns regression evidence with the watch-reported dimensions.
