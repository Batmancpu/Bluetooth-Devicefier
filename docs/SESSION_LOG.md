# Session log

Append a new dated section at the end of every work session. Do not replace earlier entries. Record facts, not intended work.

## 2026-12-04 — physical display profile fixture and preview default
**Task:** Continue the owner's authorized feature work from current GitHub `main` v0.4.2 (`c953ba1343b7b029860838bc26c63c0b9d1ffa55`) while preserving the separate older checkout that contains uncommitted local changes. GitHub now reports the repository's canonical name as `Batmancpu/brrWatch`; the owner-provided `Bluetooth-Devicefier` URL redirects to it. All checks found no active Actions runs before editing.

**Evidence:** Verified the exact private HiWatchPro APK fingerprint in the workspace and inspected its `BaseReceiveData.parseDialInfo`, `SendData`, `WatchThemeTools` and face model path. The owner-provided sanitized device reply is 20+6 notification bytes and parses to a 240×286 display, H22 watch model, LY726 main model, config 0 and algorithm 2. Algorithm-2 custom photo conversion in the reference path requires a remote/model-specific font `.bin`; no such target font binary is present in the APK archive. The APK performs normal face upload with group 0x1f on the regular UART path, but this does not prove T700 V09708 transfer completion or render correctness. No face upload code was added or enabled.

**Changes in this batch:** `FitProDialInfo` now returns typed model/config/algorithm metadata; parser tests use the owner's real split response and reject malformed length, route, dimensions and model bounds. Preview fallback is changed from 240×285 to the physically reported 240×286. The one-tap diagnostic JSON includes the decoded display profile. Current state, privacy, release, device, protocol, feature and test documentation was updated; `README.md`, `AGENTS.md` and this prompt now describe the active companion project rather than superseded diagnostic-only scope.

**Validation:** Local Gradle and Android SDK are not installed in this workspace, so no local test/build was run. GitHub Actions for the source commit is pending. No watch connection, Bluetooth write, physical image selection or upload was performed by this agent. The user's existing time-sync success report remains distinct from the newest diagnostic JSON's `Not attempted` state.

**Next action:** Poll the matching debug workflow to completion; inspect failure logs and repair if necessary. After green CI, update this handoff with the exact result, then continue the next independent implementation batch. Face transfer must remain blocked until its model font/package and target-specific completion handling are evidenced.

## 2026-11-14 — Initial repository handoff consolidation

**Agent/task:** Consolidate the smartwatch project context into the user's newly created GitHub repository so future AI agents can resume after chat context changes.

### Repository inspected
- Repository: Batmancpu/Bluetooth-Devicefier
- Visibility observed: public
- Default branch: main
- Starting tree: only README.md
- Starting main commit: 5c2e514eea618db6af7d3df75ebe98e28e627b3a

### User/device facts preserved
- Target watch is marketed as T700 Pro Max / T700Pro Max.
- User has Bluetooth-only practical access and no USB/data cable.
- User does not want to brick the watch.
- Phone is OPPO Reno10 5G, Android 15 / ColorOS 15.
- User intends one comprehensive diagnostic tool first, then possibly an open-source replacement companion.
- Watch-face upload in HiWatchPro is an important research target.

### Screenshot evidence transcribed
The nRF Connect screenshots showed the advertised name, BLE LE-only/legacy advertising, flags, reserved manufacturer identifier 0x344C, and service UUIDs listed in docs/DEVICE_PROFILE.md. The hardware address was not copied into public documentation.

### APK fingerprinted
- Supplied file: HiWatchPro.apk
- Size: 111,842,623 bytes (106.66 MiB)
- SHA-256: d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc
- ZIP entries: 4,623
- DEX files: 13
- Archive string observations are in docs/APK_REFERENCE.md.
- APK was not committed because the repository is public, the file exceeds 100 MiB, and it is a proprietary third-party app binary.

### Repository changes in this consolidation
- Added durable agent instructions and lowercase agent.md entry point.
- Replaced the minimal README with a repository orientation page.
- Added project state, device profile, APK fingerprint, requirements/research plan, decision log, conversation handoff and evidence notes.
- Added a .gitignore that prevents accidental commits of APKs and private evidence.

### Tests and hardware actions
- No Android project exists yet, so no build/test was run.
- No BLE scan, connection, pairing, characteristic read or write was performed during this repository documentation task.
- No watch firmware/configuration was changed.
- No physical hardware operation was performed.

### Remaining blockers
- APK is not accessible to a future agent from the repository. User must attach the fingerprint-matching binary privately for static reverse engineering.
- Chipset, full characteristic database, readable values, firmware ID and actual protocol are unknown.
- No implementation has started.

### Next action
After verifying this handoff commit on main, the next agent should obtain the APK privately and perform focused static analysis before designing the comprehensive one-shot diagnostic app. Do not ask the user to install a sequence of third-party test apps.

**Handoff documentation commit:** `581ba62ad770e2420c838ad01c8a806eb7ec9c4b` (verified on `main`; see GitHub commit history).


## 2026-11-14 — Two-part APK preparation and continuation prompt

**Task:** User requested the exact original APK be split into two files and the next-agent prompt be maintained after every commit.

### Binary preparation
- Original: `HiWatchPro.apk`, 111,842,623 bytes.
- Original SHA-256: `d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc`.
- Part 01: 55,921,312 bytes; SHA-256 `74e033ce802fdc5d00bea29bb8f500c571b2b543db59c9389e83c28a6a634ead`.
- Part 02: 55,921,311 bytes; SHA-256 `3b2c352331e926644f9c5243d87a7aab9b665584b581e8d6ea6039fe33c41dbb`.
- Reassembly succeeded; expected output size/hash matched and `cmp` byte-for-byte test passed.
- Part files were prepared as downloadable attachments. They were not committed to GitHub because the repository is public, the APK is proprietary and this session's GitHub connector does not support uploading binary files or Git LFS assets.

### Repository changes
- Added `NEXT_AGENT_PROMPT.md`.
- Updated `AGENTS.md` to require same-commit prompt refresh for every substantive change.
- Added `docs/EVIDENCE/APK_PARTS.md`, `docs/EVIDENCE/APK_PARTS.json` and `tools/reassemble_HiWatchPro.py`.
- Updated `.gitignore` to keep local APK chunks and reconstructed APK in private workspace storage.
- The canonical project state now records the current APK availability and privacy blocker.

### Verification
- Reassembled APK: 111,842,623 bytes.
- Reassembled SHA-256: `d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc`.
- Byte-for-byte comparison against source: PASS.
- No Android build or physical-watch test was run.
- No BLE pairing, GATT write, notification subscription, firmware update or watch modification was performed.

### Next action
User should attach both part files to the next coding agent. If the parts are to be stored in GitHub, the user must first make the repository private and explicitly authorize it; the agent must use Git CLI because each part exceeds GitHub's 25 MiB browser-upload limit. Then reconstruct with `tools/reassemble_HiWatchPro.py`, verify the fingerprint and inspect the APK. Keep `NEXT_AGENT_PROMPT.md` current in the same commit as every substantive change.


## 2026-11-14 — WatchProbe first Android implementation
**Task:** Build safe, single-purpose diagnostic APK source directly in main with automated GitHub Actions packaging.

**Files:** `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/io/github/batmancpu/watchprobe/{MainActivity,BleSurvey,BtsnoopParser,ReportWriter}.kt`, `app/src/test/java/io/github/batmancpu/watchprobe/BtsnoopParserTest.kt`, `.github/workflows/android.yml`, `docs/IMPLEMENTATION.md`; updated README, DECISIONS, PROJECT_STATE, NEXT_AGENT_PROMPT and this log in the SAME commit.

**Safety:** No BLE hardware accessed by this coding session. App contains no characteristic/descriptor write, CCCD subscription, pairing request, OTA/DFU, factory reset or firmware update API. Local report export redacts identifiers/opaque payloads unless explicitly opted in.

**Validation at source-commit time:** Source review only; GitHub Actions compile, unit test and APK output pending. UI, permissions and physical watch not tested on hardware; do not claim success before CI proves it.

**Remaining:** HiWatchPro exact proprietary APK or split parts absent from this chat session; deep static protocol research pending. User must perform first on-device scan/read and supply sanitized report; maintain safety gates.

**Next action:** Verify GitHub Actions workflow, download APK only if the build succeeds, test on the specified OPPO handset, inspect exported ZIP without publishing device addresses.


### CI run 1 and workflow repair — 2026-11-14
- Run 43620460480 on main: FAILED at android-actions/setup-android@v3; underlying error `Warning: Failed to find package 'tools'` and exit 1. Compile/test/upload steps were skipped.
- Repair: remove incompatible Android setup action and invoke existing runner `sdkmanager` to install API 35/build-tools 35.0.0. CI rerun pending. No hardware accessed.


## 2026-11-14 — WatchProbe 0.1.0 CI VERIFIED
- Run [43620616666](https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43620616666) for commit `7dff8fea6310ab9dbeb90b1ffca53de9e3e5c361`: SUCCESS.
- Verified steps: SDK 35 install, `:app:testDebugUnitTest` PASS, `:app:assembleDebug` PASS, upload-artifact PASS. 41 Gradle tasks executed; Kotlin compilation successful.
- Artifact ID `14124400066`, name `WatchProbe-0.1.0-debug-APK`, internal filename `app-debug.apk`. Size 9,510,840 bytes; SHA-256 `f89e60bfa1d7b365e74d88e93fff7af106f59cfaf8b820d3909410acb5e7de72`.
- Downloaded artifact ZIP from GitHub through connected GitHub action, integrity-checked ZIP and APK archives, verified APK file type. Debug signing is for local development only. No physical watch operations performed.
- Remaining: validate app on OPPO Reno10 5G, inspect sanitized report, obtain exact HiWatchPro APK privately for additional reverse engineering. Do not treat successful compilation as successful device interoperability.

## 2026-11-14 — Android installation failure investigation
User reports "App not installed" without a readable screenshot or detailed Android installer code. Checked previously shipped file in container; APK SHA-256 matches recorded build, APK ZIP integrity clean, v2 APK Signature Block present (ID `0x7109871a`), and manifest contains expected application ID and Bluetooth permissions. Cannot conclude the failure cause from this alone; signer cryptographic verification and APK package compatibility check were added as mandatory CI steps. No Bluetooth device accessed or modified. Next: inspect CI verification and collect full installer dialog if failure persists.

## 2026-11-14 — APK install validation passed in CI
- GitHub Actions run 43621720479: successful Gradle tests and APK build; official Android apksigner (v2 true), zipalign and aapt badging all passed. Output has package io.github.batmancpu.watchprobe, minSdk 26, targetSdk 35. Artifact 14124885541.
- Verified artifact ZIP and extracted app-debug.apk locally (9,510,840 bytes), SHA-256 510895c0c2b2fb420d5b73ee376e01eeba25ad650fb3505802ac05b7ae9a493b. This is a new ephemeral debug signature, so may not replace any existing installation signed differently.
- User's precise Android installation dialog remains unavailable; no claim the issue is resolved, no watch or phone testing performed.

## 2026-11-14 — Physical report analyzed; companion stage-one source created
Inspected uploaded `WatchProbe-20261114-2317.zip` directly: validated 12 ZIP members including 8-services GATT inventory; device and standard READ results (LY716, V09708, 01, MI RC, 100%). Vendor write/notify channels found on exact …cca9d and FFFF endpoints; no watch-specific opcode captured. Source was sanitized, and raw/private data toggled OFF. Search of current accessible Files conversation and Library did not locate the original 111MB HiWatchPro APK, so did NOT static reverse-engineer its bytes or claim it is available.
Created a distinct `companion` module targeting Android minSdk 26: manual T700 scan/connect, battery + identity read, opt-in CCCD-only notification observation, bounded watch-only in-memory packet capture with opt-in raw export, and no vendor writes/no OTA/no reset/no cloud. Added ProtocolSafety gate and unit tests, CI build and Android signature validation for both APKs. See docs/COMPANION_STAGE1.md. Build and device validation pending.

## 2026-11-14 — Companion 0.2.0 CI success and exact APK delivery
GitHub Actions run 43623972393 succeeded (both Gradle tests/builds; Android apksigner v2, zipalign, aapt validation). Downloaded companion artifact ID 14125256837. `companion-debug.apk` size 9,494,460 bytes; SHA256 `8d8f6e160cd03d285009998876f84a4ebf2769a6efae59ad08789bb44f8c47a4`; unzip integrity PASS. Package id io.github.batmancpu.watchcompanion, minSdk 26, targetSdk 35. User install and watch connection NOT tested yet. Correction: original GATT report contains **24** characteristics, not the earlier mistyped 23 (15 READ_OK, 5 not readable, 4 read errors).


## 2026-11-15 — Retire WatchProbe source/module from active repository
User explicitly requested removing now-redundant WatchProbe after its physical watch survey was exported. Removed tracked `app/` Kotlin/Gradle module from active main branch, removed its `settings.gradle.kts` include, switched GitHub Actions to build/test/signature-verify/upload only `companion/`, and refreshed README, AGENTS, companion guide, decisions, handoff and project state. Archived code is accessible from previous Git commits; repository is not history-rewritten. Previously observed physical watch facts remain preserved in docs, no user ZIP/raw evidence committed. Hardware actions: none. User uninstall must be done on phone, not via GitHub. Build verification pending for the new companion-only CI run. The original HiWatchPro APK still not available for static opcode decoding; no guessed vendor commands allowed.

## 2026-11-15 — User-provided 0.2.0 live evidence and comprehensive 0.3.0 implementation
Inspected `T700-Companion-20261115-0109.zip`: connected T700, battery+identity correct, three CCCDs successfully enabled, 2 vendor notifications of 20 bytes, default privacy raw OFF; zero vendor writes. This proves live watch-origin BLE notification pathway and does NOT reveal commands. Checked container uploads, Files Library, and prior context for original HiWatchPro binary; only past metadata/fingerprint, not APK bytes. No static binary decompilation attempted or claimed. Implemented substantial 0.3.0 feature test release: notification source/call metadata-only listener with explicit Android system permission and separate on-app toggle; image crop/local PNG generator; guided named feature-test windows correlating watch/phone events; phone clock test; scan debouncing/Bluetooth enable prompt; expanded report and unit tests, manifest and gradle updates. See docs/FEATURE_ROADMAP.md for exact roadmap and testing procedure. No watch hardware commands were sent by agent. Build/CI status not yet verified at this entry.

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

## 2026-12-04 — Face workflow navigation and protocol trace
**Previous verified checkpoint:** `4ce918dc23bb01df9854af62c4d41831ec321fe4` passed debug Actions run `47353386896`; the unit tests, APK assembly, manifest/signature/alignment verification and artifact upload succeeded. Test source contains 23 annotated JUnit cases.

**Changes in this batch:** reorganized the single long screen into Watch, Wallpaper and Diagnostics destinations using existing Material 3 components. Added a persistent header `Copy report` action; raw packet export remains opt-in. No BLE transport, app permissions, network access, background components or dependency changes. Recorded the reference APK's algorithm-2 conversion and normal dial-update sequence in `PROTOCOL_RESEARCH.md`; the exact model font is absent from the APK, and the APK's JNI BMP converter library is not embedded in this standalone archive. The color conversion and target transfer remain unverified, so upload stays disabled.

**Validation:** `git diff --check` passed. The current workspace has no Android SDK/Gradle; the current batch's Android compile/tests and APK checks are pending GitHub Actions. No physical device interaction or Bluetooth write was performed.

**Next:** poll the workflow for the current main commit and fix any actual failure from its logs. After it passes, continue with independently testable image-format research and feature-parity work; do not implement or send unverified face packets.

## 2026-12-04 — opt-in automatic time sync
**Starting parent:** `7d9ada9a6ec47d8529916f977fbeecfa7c03e03b`; its debug Actions run `47356949220` completed SUCCESS.

**Changes:** added an off-by-default local preference for one packed local-time update after standard reads return the exact LY716/V09708/01/MI RC identity. The known UART notify characteristic is subscribed only as needed for the ACK; automatic ACK bytes are not added to raw event diagnostics unless the user separately starts event capture. No retries, other setup writes, new permissions, services, dependencies, Internet access or audio routing changes. Manual clock sync remains available. The report exposes preference state, result and whether a clock command was sent. Added three pure unit tests for exact identity, exact profile/idle/pref gating, and once-per-connection policy.

**Protocol evidence:** the supplied HiWatch Pro APK calls packed time sync twice after firmware identification. This companion sends one packet only. The owner has reported that the manual physical sync succeeded, while the latest provided diagnostic JSON said `Not attempted` in that session; automatic sync remains physically unverified.

**Validation:** `git diff --check` passed. The local environment has no Gradle, Kotlin compiler or Android SDK, so unit tests/Android build are not locally runnable. GitHub Actions for this code commit are pending. No Bluetooth device or physical watch operation was performed by the agent.

**Next:** poll the matching Actions run to completion, repair any failures using its logs, and then continue with a separate safe implementation/research batch. Do not turn on automatic sync during development or claim physical validation.


## 2026-12-04 — offline normal dial transfer frame batch
**Starting point:** verified main `877a343c555a8d852e5777b5fe86d7ae2b1845e6`; its Actions run `47361486592` completed successfully. Automatic time sync is implemented behind explicit opt-in but has not been physically tested.

**Scope:** add typed, offline-only encoders for the APK-derived normal dial data and finish frames, with synthetic unit fixtures. Data chunk limit follows config bit 1 (120 bytes if set, 200 otherwise); chunks use one-based big-endian u16 sequence and big-endian low-16 additive byte sum; finish uses big-endian u32 byte length and additive byte sum. No BLE call site, upload control, status parser, image format or target package is added.

**Safety and evidence:** encoding details are derived from the supplied HiWatch Pro 1.3.79 static path and corroborated protocol notes, not from a transfer on this physical watch. The T700 H22/LY726 font/template and JNI pixel conversion are absent; no transfer is safe to attempt. No watch packet was sent.

**Validation at commit time:** this environment's local execution service is disconnected. The matching GitHub Actions run is required to compile and execute the complete JUnit suite before the batch is treated as verified. Synthetic tests are not physical validation.


## 2026-12-04 — enforce config-specific data frame bounds
**Previous batch:** commit `d93dedd2e8df66faffc7b3499c92270b6b807956`; Actions run `47375243757` passed the test/build, APK verification and artifact upload steps.

**Review finding:** the codec exposed the APK's 120-byte versus 200-byte config rule but the encoder only rejected data above 200 bytes. That could encode a frame larger than the selected limit for config bit 1.

**Change:** pass the config byte into the data encoder, apply the selected limit, and add exact-120 accepted / 121 rejected tests. Still offline only; no caller, BLE write, upload action, or watch operation.

**Validation:** local execution service unavailable. Commit and poll the matching GitHub Actions test/build before proceeding; physical transfer remains disabled.


## 2026-12-04 — align wallpaper crop regression tests with the physical panel
**Starting point:** commit `3c6c0e36c7ad29c62677d00b92754d19bb6ab712`; GitHub Actions run `47384756039` passed tests, APK assembly, signature/alignment/package checks and artifact upload.

**Change:** the crop geometry tests used 240×285 from an earlier estimate. The watch's read-only profile reply reports 240×286, and the app already defaults to that size. Tests now use 286 rows and check the exact default rectangle.

**Test inventory:** `36` annotated JUnit tests before this added regression case; `37` after it.

**Safety:** preview and export remain local. No image upload or BLE operation was added. CI is pending for this test/documentation commit; no physical UI test was performed.


## 2026-12-04 — remove captured watch bytes from the public current tree
**Starting point:** commit `57cf2bc288177cde8d7fbc887a08a0131d2a41d6`; Actions run `47385509676` passed (37 annotated JUnit tests, debug APK build, signature/alignment/package checks and artifact upload).

**Finding:** the public protocol notes and a parser unit test contained the exact split notification values from the owner's hardware report. Although the decoded information is useful, the raw values were not needed in the public source.

**Change:** public current-tree docs now retain the parsed display profile but omit raw notification bytes. The parser test uses generated synthetic values and still checks framing, split reassembly, dimensions and invalid bounds. No raw packet data is added in this batch.

**History:** prior commits are immutable and this project forbids rewriting history or force-pushes. The old blob therefore remains in repository history; this batch removes it from the current branch files only. No credentials, Bluetooth address, messages or unrelated device traffic were present in the affected fixture.

**Validation:** source/test and docs update only; CI is pending. No watch activity occurred.

## 2026-12-04 — transient daily activity summary decoder
**Starting point:** commit `775aae71dafaf1e03ddf65d52ca4a6c171ac48be`; Actions run `47386600005` passed. No active Actions run was found before this batch, and live `main` matched the inspected clean checkout.

**Evidence:** the exact private HiWatch Pro 1.3.79 receive handler dispatches group `0x15`, key `0x0C`, skips the first two payload bytes, then decodes big-endian steps, meters and calories. The user's physical report observed this group/key on the verified UART notification channel during fitness-screen use. No user health values or raw packet bytes are copied into this repository.

**Change:** add a strict 20-byte frame decoder and six synthetic tests; display a matching summary only while explicit temporary watch-event observation is enabled. Values stay in memory and clear on disconnect. The app sends no request or other command, stores no history, and excludes the values from diagnostics/logs. No watch settings, firmware or wallpaper transfer code is touched.

**Acceptance boundary:** static APK source verifies the receive layout; synthetic offline tests cover shape and validation. The target event is observed but decoded values have not been compared against the watch face. The feature remains a candidate until that physical comparison. Actions run `47390241772` for source commit `6fac42b1d7e415a4d98f44c6ca4baf154a64a2ea` completed SUCCESS: all 43 annotated JUnit tests, APK assembly, signature/alignment/package checks and artifact upload passed. No BLE/hardware operation was performed by the agent.

## 2026-12-05 — one-shot daily summary read request
**Starting point:** daily-summary decoder commit `6fac42b1d7e415a4d98f44c6ca4baf154a64a2ea` passed Actions run `47390241772` (43 tests). Handoff verification was recorded in docs-only commit `fd4126332944efdca873454eca37bbe3c0d17229`; no active workflow was present.

**Static evidence:** `SendData.getSportKeyDayGet(true)` builds group `0x15`, key `0x0D`, single-byte enable value `1`; `SDKCmdMannager.getTotalSportData()`, the home fitness action and the service connection setup call this method. `BaseLeService` uses its normal UART write characteristic. Its receive dispatcher routes group `0x15`, key `0x0C` to the daily summary handler. The target emitted the matching response shape on the observed UART notification channel, but this companion has not sent the request to the watch.

**Implementation:** adds a typed exact request, one manual tap per verified connection, exact identity and active observation gates, idle-operation serialization, GATT write-with-response tracking, five-second response wait, no retries, and diagnostic status without metrics. A valid response remains labeled candidate until compared with the watch. No settings change, persistent health data, cloud sync, OTA, firmware, FFFF/FF22, or unrelated Bluetooth path is involved.

**Validation:** pure tests cover the exact request frame, all policy gates, and the response decoder. Initial commit `cc0f4d29c1c3b32913ada7c33c38746936d7707d` failed because its GitHub API base64 blob upload included truncation text in a long Kotlin source file. The repair commit `f32a9a43ad5ade8130e3a13d4ade985fe16ed10e` re-uploaded changed files as raw UTF-8 and passed Actions run `47482039754`, including `:companion:testDebugUnitTest`, APK build, signature/alignment/package/permission checks and artifact upload. There are 52 annotated JUnit test methods in source. CI artifact is debug-signed; no release was published. No BLE operation was performed by the agent.


## 2026-12-05 — candidate read-only alarm list
**Starting point:** handoff-only commit `df100510dce184cb0ec1b1b8be4aa053e2ef30dd`; last source `f32a9a43ad5ade8130e3a13d4ade985fe16ed10e` passed Actions run `47482039754`.

**Evidence:** private HiWatch Pro 1.3.79 `SDKCmdMannager.getAlarms()` and `AlarmActivity.initViews()` call `SendData.getDeviceSetInfo(1)`, exact `CD00021801`, on the normal command queue. The reference receive dispatcher routes group `0x18` alarm list responses to a 5-byte record parser. Alarm editing uses separate code paths. No physical T700 alarm-list response has been captured.

**Implementation:** add a manually initiated list-read only, exact identity/event-observation/idle gates, single attempt per connection, bounded 5-second response wait, strict frame-length validation and partial notification reassembly. Expose packed records only transiently in UI; do not save/export decoded values, and do not implement any alarm mutation controls. Repeat-byte interpretation remains raw/unknown. This is a candidate feature, not target-verified.

**Validation:** six decoder tests and four policy tests added (62 annotated JUnit test methods total in source). `git diff --check` passed. Local Gradle is unavailable. Source commit `98abf9e8494d316bedabd511c4bd7f4d1b6178ad` passed GitHub Actions run `47483383907`: unit tests, APK build, signature/alignment/package/permission checks and artifact upload succeeded. The artifact is debug-signed, not a production release. Physical request validation remains pending; the agent sent no Bluetooth commands.

## 2026-12-05 — alarm calendar validation
**Starting point:** source commit `98abf9e8494d316bedabd511c4bd7f4d1b6178ad` passed Actions run `47483383907` (62 annotated tests).

**Change:** strict alarm-list parsing now rejects impossible Gregorian dates (including month-end overflow and non-leap February 29) and accepts valid leap day. This is an offline decoder correction only; the watch command and UI are unchanged.

**Validation:** one parser regression test added; total source count is 63 annotated JUnit tests. `git diff --check` passed. Local Gradle is unavailable. Source commit `7b13f4dd7f7a32e072ca5551c5b0bcae078660bc` passed Actions run `47483802619`: unit tests, APK build, signature/alignment/package/permission checks and artifact upload succeeded. Artifact is debug-signed. No watch command was sent.

## 2026-12-05 — v0.4.3 signed release candidate
**Starting point:** v0.4.2/code 7 remains the latest published release; source commit `7b13f4dd7f7a32e072ca5551c5b0bcae078660bc` passed run `47483802619`.

**Change:** increase version to v0.4.3/code 8 and prepare release notes for CI-tested read-only daily summary/alarm-list requests. Notes state that physical alarm response/value comparison remains pending, repeat-code semantics are raw, alarm changes are unavailable, and wallpaper transfer is not implemented. No permissions, watch writes or signing identity changes.

**Validation:** commit `26ede901298da229567842db6013d9694ad33942` passed debug Actions run `47484282793` and signed release run `47484282800`. The release build passed tests, lint, APK assembly, signing, alignment, package/version and permission verification. The pinned permanent certificate SHA-256 `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153` was verified; non-draft/non-prerelease v0.4.3 published at https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.3. Asset: `T700-Companion-v0.4.3.apk`, 6,551,862 bytes; SHA-256 `5570aeec6cd4c95a6adc145772c58d1d41f21a216048c6f1917bc2aa3468aa2f`, independently confirmed against the published checksum file. Version code 8. No watch command was sent.
## 2026-12-05 — read-only raise-to-wake settings query
**Starting point:** v0.4.3 release source `26ede901298da229567842db6013d9694ad33942`; Actions runs `47484282793` and `47484282800` passed.

**Evidence:** the private HiWatch Pro APK's `BrightScreenActivity.onResume()` reads key 7 using `getSetInfoByKey(7)`, whose exact request is `CD00051A01070000`. Group 0x1A/key 7 is parsed as enabled byte plus start/end minutes (BE u16). The write path is separate and is not added.

**Change:** one explicit, exact-identity-gated read-only query, transient schedule display and strict bounded decoder. It requires user-enabled UART observation and an idle connection, runs once per connection, requires both GATT write completion and a valid response, times out after five seconds, and never retries. No settings control or watch write is exposed.

**Validation:** six decoder tests and four request-policy tests added; current JUnit count is 73. `git diff --check` passed. Local Gradle is unavailable. Source commit `0aafce9f9ddda8b2765f454f79be3f119df2c04f` passed Actions run `47485538781`: unit tests, APK build, signature/alignment/package/permission checks and artifact upload succeeded. The candidate still needs physical comparison; the agent sent no Bluetooth commands.
## 2026-12-05 — read-only Do Not Disturb schedule
**Starting point:** signed v0.4.4/code 9, source `dbd262e4073a85fcaf59385e8d77784f539d5e3b`; debug run `47486267200` and signed run `47486267223` passed.

**Evidence:** HiWatch Pro's `SDKCmdMannager.getDistuModeInfo()` calls `SendData.getSetInfoByKey(9)` for DND. `BaseReceiveData.SetInfoByKey()` dispatches group `0x1A`/key 9 to `saveDisturbSwitch()`, which reads enabled plus start/end minute values. The query is `CD00051A01090000`; the DND setter is not implemented.

**Change:** generalize the typed time-window codec/policy for keys 7 and 9, with key-specific request/response validation. Add one explicit DND read per exact T700 connection, only while user-enabled UART observation is active and the operation queue is idle. Use normal UART WRITE_WITH_RESPONSE, require GATT completion and a complete bounded response, time out after five seconds without retry, clear values on disconnect and omit values from diagnostics. Add a one-tap read-only UI section and decoder tests. No DND mutation, new permission, persistence, service, or network behavior.

**Validation:** source unit tests and Android build pending CI; local Gradle wrapper/tool is unavailable. Physical key-9 response is unobserved and must be compared with the watch before calling it supported. Agent sent no Bluetooth command.
## 2026-12-05 — correct the debug Actions artifact version label
**Starting point:** DND query source commit `05f8b312ce08ccea257abe38dc04886f1b4b393f`; Android run `47487648171` completed successfully. Its APK badging reported package `io.github.batmancpu.watchcompanion`, versionName `0.4.4`, versionCode `9`, but the uploaded workflow artifact was incorrectly named `T700-Companion-0.3.1-debug-APK`.

**Change:** derive and validate a semantic `versionName` from the module Gradle file, then include it in the debug artifact name. This changes only CI metadata; the signed production release asset naming is unaffected.

**Validation:** workflow run `47488030186` passed against commit `9df859e06733f8bfe0c16c9e2bd9942b40360029`. The uploaded artifact was `T700-Companion-v0.4.4-debug-APK`, and APK badging in the same job confirmed versionName `0.4.4` / versionCode `9`. Tests, APK build, signature/alignment/permission checks and artifact upload passed. No source behavior, permission, app signing or watch operation changes.
## 2026-12-05 — v0.4.4 signed release candidate
**Starting point:** latest signed release v0.4.3/code 8. Source commit `0aafce9f9ddda8b2765f454f79be3f119df2c04f` passed Actions run `47485538781` with 73 annotated tests.

**Change:** prepare version 0.4.4/code 9 to distribute the CI-tested, APK-derived read-only raise-to-wake schedule query. Release notes explicitly label its target response as unverified, along with the daily-summary and alarm-list queries. No watch setting write, permission, or signing identity change.

**Validation:** signed release workflow must pass release unit tests, lint, build, pinned signing certificate, APK alignment/signature, package/version/permissions and checksum, then publish to the exact `main` commit. No release may be claimed until verified.
**Verified result:** source commit `dbd262e4073a85fcaf59385e8d77784f539d5e3b` passed APK workflow `47486267200` and signed release workflow `47486267223`; both jobs succeeded. Release unit tests and lint passed. The signer was verified as permanent certificate SHA-256 `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153`; package `io.github.batmancpu.watchcompanion`, version 0.4.4/code 9, signature, alignment and release permission checks passed. Public non-draft/non-prerelease release: https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.4. APK asset `T700-Companion-v0.4.4.apk`, 6,568,246 bytes, SHA-256 `56f45495bf6a7d93dee94d557f49fd939fe74090460a64cabcee06ae896b7a2d`; downloaded APK hash matched both release metadata and `.sha256` asset. All 73 annotated unit test methods passed. No watch commands were sent; physical raise-to-wake, alarm, and daily-summary response checks remain outstanding.
## 2026-12-05 — v0.4.5 signed release verified
**Starting point:** signed v0.4.4/code 9; DND query commit `05f8b312ce08ccea257abe38dc04886f1b4b393f` passed run `47487648171` with 76 annotated tests, followed by debug artifact-label fix `9df859e06733f8bfe0c16c9e2bd9942b40360029`.

**Release:** source `c11c9a647c59487bf78900e374e5d432836b28bb`, version 0.4.5/code 10, package `io.github.batmancpu.watchcompanion`. Android run `47488588748` and signed run `47488588873` both succeeded on the exact release commit; release tests/lint/build, permanent certificate check, signature, alignment, package/version, permission and checksum validation passed. Permanent certificate SHA-256 `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153`. Public release: https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.5. APK `T700-Companion-v0.4.5.apk`, 6,568,246 bytes, SHA-256 `39e18650bca72987743cc98e5a0dd258736da718ccb8bd143e8f10af914f66e6`; downloaded APK matched the published checksum. Debug artifact is `T700-Companion-v0.4.5-debug-APK`.

**Safety/status:** DND remains a read-only candidate pending user comparison against watch state. No Bluetooth command was sent by the agent; no write, firmware operation, or permission was added for DND.

## 2026-12-05 — read-only sedentary reminder query implementation
**Evidence:** private HiWatch Pro 1.3.79 `SDKCmdMannager.getLongSitWarnInfo()` queues `SendData.getSetInfoByKey(3)`, exact request `CD00051A01030000`; `BaseReceiveData.SetInfoByKey()` dispatches key 3 to `saveLongSit()`. The eight-byte field mapping is documented in `docs/PROTOCOL_RESEARCH.md`. Its separate setter is group `0x12`/key `0x05` and was not implemented.

**Change:** add a typed bounded decoder and fragment reassembly, eight offline codec/policy tests, a one-tap read-only UI path and transient in-memory result. It requires the exact observed watch identity, active user-enabled UART observation, idle operation queue and normal UART write-with-response; it permits one attempt per connection, requires both GATT write completion and a valid response, times out after five seconds without retry, and clears values on disconnect. Diagnostics contain status only, not reminder settings. Repeat-mask meaning and interval units are explicitly unknown.

**Validation and repair:** local Gradle/Android SDK are unavailable. Initial Android run `47490077623` failed at `compileDebugUnitTestKotlin`: two integer literals in the synthetic `ByteArray` fixture were not explicitly converted to `Byte`. Repair commit `e9a4a131c459182afb7707707175fdeb0676cf0b` passed run `47490306911`: all 84 annotated JUnit methods, APK build, signature/alignment/package/permission checks and debug artifact upload succeeded. Artifact `T700-Companion-v0.4.5-debug-APK` (ID `15919872922`). No BLE command was sent by the agent and no physical response has been captured. Do not call the candidate target-supported until the owner compares it with the watch.

## 2026-12-05 — read-only heart-rate monitoring configuration query implementation
**Evidence:** private HiWatch Pro `SDKCmdMannager.getHearRateAutoMeInfo()` queues `SendData.getSetInfoByKey(8)`, exact request `CD00051A01080000`; group 0x1A/key 8 response dispatches to `saveHeartAuto`. The response shape is eight bytes: two boolean flags, frequency value (unit unknown), start minute and end minute as unsigned big-endian 16-bit values. The independent setting write is group 0x12/key 0x16 and is not implemented.

**Change:** add a strict typed decoder, fragmentation handling, eight offline codec/policy tests, and an exact-identity-gated one-shot UI read. It requires user-enabled temporary UART observation, idle operation queue, normal UART write-with-response, write completion plus a valid response, five-second no-retry timeout, and clears transient values on disconnect. Diagnostics omit all setting values. It does not start a sensor measurement.

**Validation:** source `9e36a97f906370467d86feedff27ae529b8c2b08` passed Android run `47491006726`: all 92 annotated JUnit methods, APK build, signature/alignment/package/permission checks and debug artifact upload succeeded. Artifact `T700-Companion-v0.4.5-debug-APK` (ID `15919694862`). No watch command was sent by the agent; physical response remains unknown.


## 2026-12-05 — Android-only UI batch 1
Owner-approved restriction: phone presentation only; no new device operations. Batch 1 adds an original, dependency-free BR Liquid gradient theme, translucent panels and a spring-selected floating navigation capsule; existing Watch/Wallpaper/Diagnostics destinations and every existing operation callback/gate are unchanged. The launcher package/signature/version are unchanged; no production publication in this batch. CI pending for this commit; no hardware operations performed. Optical backdrop/refraction, four-tab organization, precise photo-matched model and further polish are later UI-only batches. Do not add new BLE capabilities or face uploads.


## 2026-12-05 — Android-only UI batch 2
Batch 1 commit 1c6a35533fc0a87dfcb133c1fafaee8b6492d152 passed exact-commit Android workflow 47504754203 (unit tests, debug APK build, signature/alignment/package/permission checks and artifact upload). Batch 2 reorganizes only CompanionActivity presentation into Watch, Health, Customize and Settings. Watch retains connection, existing clock and observation controls; Health contains the existing activity read and decoded candidate summary plus explicit no-data states; Settings contains the existing read-only setting controls and advanced diagnostics; Customize is local-only preview/export. Per-tab saveable state preserves scroll position. Existing operation-related lines were compared and are unchanged. No new device capabilities or permissions, no watch transfer and no hardware operations. Batch 2 CI pending; no signed release or physical UI validation yet. Next: local watch renderer and richer presentation, then release after verified CI.


## 2026-12-05 — Android-only UI batch 3
Batch 2 commit 64b8af84eb4f11a04e2a74d4e10777e3c3c48082 passed exact-commit Android workflow 47504999489 (tests, debug APK and verification). Batch 3 adds a reusable vector-like Compose watch frame with dark strap, metallic case, bezel and exact aspect-ratio display; shared by the dashboard illustration and local crop preview. The illustration is approximate because the original photographs were not available to this agent. It does not display or modify the actual installed watch face. Existing crop math, gesture bounds, export, BLE operation callbacks and gates remain unchanged. No new hardware operation, permission, transfer or device capability. Batch 3 CI pending. Next: richer local health and grouped settings styling, motion and release validation.


## 2026-12-05 — Android-only UI batch 4
Batch 3 commit aa489febeb4f5ef650bd6448024869db4e3beaf4 passed exact-commit Android workflow 47505260944. Batch 4 adds a dashboard status/battery strip, navigation-only quick links and glass activity metrics using only the existing transient candidate daily summary. Missing and unverified measurements have explicit unavailable states; no fabricated rings/history/goals. Existing operation-related source lines compared unchanged; no device code, manifest, permissions, dependencies or transfer changes. CI pending for batch 4; no hardware operations or signed release. Next: grouped settings and local wallpaper studio polish.


## 2026-12-05 — Android-only UI batch 5
Batch 4 commit d453c60345c9614a888194d66d2393c015bdd8ba passed Android workflow 47506730040. Batch 5 adds searchable grouped settings, separate read-only device/diagnostics/about/appearance pages, persistent phone-only system/light/dark and reduced-motion settings, and settings search unit tests. The existing device-related callback lines are unchanged; no BLE, permission, firmware, face transfer, dependency or manifest changes. CI pending for batch 5. Next: local customization studio and elastic glass polish, then release validation.


## 2026-12-05 — Android-only UI batch 6
Batch 5 commit 6bd0fb8ba50abc7156c258274b7708f1150b5b62 passed exact-commit Android workflow 47506931820. Batch 6 adds six original procedural wallpaper presets and a phone-local gallery, uses the existing crop/export pipeline and separates display-information reads from editing. Imported photos still work; selected artwork stays in memory until exported. No new device operations, transfer, permissions or changes to FaceLab. Operation callbacks compared unchanged. CI pending; no signed release or hardware operations. Next: elastic phone UI refinement and final release checks.


## 2026-12-05 — Android-only UI batch 7
Batch 6 commit 5b479916113e0b5be8b1c5ce5598bb45c2c27e32 passed Android workflow 47507148357. Batch 7 adds lightweight spring-driven navigation stretch, vector tab icons, press deformation for existing buttons and navigation rows, and honors the phone-only reduced-motion setting. Existing Material click/disabled semantics and device callbacks are unchanged. This is original compatible Compose presentation code, not the full brrMusic optical backdrop engine; full content-sampling/refraction remains pending due to dependency/API compatibility and physical rendering validation. No new device operations or dependencies. CI pending for batch 7; no hardware operations. Next: safety diff, validation and signed release preparation.


## 2026-12-05 — Android-only UI batch 8
Batch 7 commit 6e947f3336b35ec15064fe80cf3c91d609e6262f passed Android workflow 47507370192. Batch 8 adds a phone-local Compose graphics-layer backdrop blur for floating navigation on API 31+, with a persistent opt-out, fallback, and scroll content behind the bar. This uses bounded local GPU layers and does not save screen images or access device operations. No new dependencies; brrMusic uses Kotlin 2.3.20 and Foundation 1.10.0 while this app uses Kotlin 2.0.21 and older Compose BOM, so avoid wholesale port. Full optical refraction and physical UI/performance validation remain pending. Existing device callbacks unchanged. CI pending, no hardware operations. Next: exact-commit safety audit and signed Android milestone release if validated.


## 2026-12-05 — Android-only UI batch 9
Batch 8 commit 9709e71bee13e7c3456178ee6f966db862432513 passed exact-commit Android workflow 47507675001. Batch 9 caches navigation blur effects by size/density and adds an original bounded AGSL lens distortion on API 33+, with blur fallback on shader setup failure and solid fallback/opt-out. No device or permission code changes. Repository-wide blob comparison before batch 9 showed all BLE, protocol, safety, crop/export and manifest files unchanged from baseline a3a38393edae8cfc9f9a0b1b72c1367d3b700360. Physical visual/GPU validation remains outstanding. CI pending; no hardware operations. Next: signed Android-only UI milestone release after CI.


## 2026-12-05 — Android-only UI milestone v0.4.6 candidate
Batch 9 commit aa52f546737aa7d2f4f5b67d94e8da58718c8332 passed exact-commit Android workflow 47507928291. All nine visual batches passed their debug CI runs. Final comparison against baseline a3a38393edae8cfc9f9a0b1b72c1367d3b700360 shows BLE client, codecs, safety policies, FaceLab and manifest unchanged; 27 existing device/permission/export call lines also match after normalizing presentation-only button wrapper names. This commit increments version 0.4.5/code 10 to 0.4.6/code 11 and supplies release notes. Signed build, lint, permanent certificate, permissions and publication still pending. Do not claim release until workflow and public assets are verified. No hardware operations; actual Android rendering and performance remain untested, exact original photo match pending. Full brrMusic visual parity remains future phone-only polish; no expansion of watch operations authorized.


## 2026-12-05 — v0.4.6 signed release verified

The Android-only BR Liquid milestone is publicly released as v0.4.6 (version code 11), exact release source and tag commit 6421153fbc01f8a321b325da1b6ce02fde4a268b. Debug workflow 47508155819 and signed production workflow 47508155724 both completed successfully, including release unit tests, lint, APK build, original pinned certificate verification, package/SDK/permissions/alignment checks and publication. Public release is neither draft nor prerelease. APK T700-Companion-v0.4.6.apk is 6,617,398 bytes; GitHub SHA-256 50ee8a950ae8da231c69f42a817c3c80152a7fa4143163b287c11f0f077028f0. Checksum and version-code assets exist. Existing Android application ID io.github.batmancpu.watchcompanion preserved; signer SHA-256 d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153 matches the pinned release signer. Release: https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.6. Final source audit confirms 13 existing device-action gate blocks and 27 operation-related lines match baseline after normalizing presentation-only wrappers. No watch hardware operations performed. Actual installation, physical watch connection regression, rendering quality, frame performance and exact photo match remain unverified; this is a UI milestone, not full brrMusic parity. Next action: owner may install through Obtainium and inspect Android-only presentation, preferably initially disconnected; preserve all watch safety constraints. No new watch commands, transfers or firmware work authorized.



## 2026-12-05 — Guarded automatic startup and read-observation repair
Starting from signed v0.4.6 (source 6421153fbc01f8a321b325da1b6ce02fde4a268b), owner now specifically authorizes foreground automatic scan/connect and the existing clock sync. First automatic discovery waits for a unique exact-name result; subsequent launches connect immediately to the address locally recognized only after exact identity verification. No address in exports/logs; no auto retries or background worker. Existing saved clock opt-out respected; new preferences default enabled. No automatic unverified reads. Fix explicit event observation when auto time sync already subscribed to UART: reuse current subscription rather than requiring an extra descriptor success to mark event observation active. This is a possible explanation for disabled read actions, not physical proof. Add pure target-selection tests. Existing codec, GATT write endpoints and identity/time gates unchanged. Add Android Bluetooth settings shortcut and routing explanation. No notification/call packets implemented; target protocol evidence pending. CI pending; physical validation unavailable. Next: verify CI, audit full brrMusic behavior and investigate exact candidate push/call protocol before any transmission.


## 2026-12-05 — brrMusic UI parity batch: header and controls
Guarded startup commit 7e8f214e0144ade47e085d3a5efffbf8e1e311a3 passed exact debug CI 47510751275. This batch adds a floating glass title/back/report header, separate saved scroll/search state for Settings subpages, icon-led settings rows, glass-styled Material switches, segmented local theme selection, visible crop-slider readouts, a media-routing help page and refined glass rims. Existing action callbacks and device gates remain; the startup permission callback gains a cancellation guard. No new watch commands, permissions or audio profile operations. Exact brrMusic physical visual parity still pending. CI pending for this batch. Next: verify and publish signed milestone, then continue the UI checklist and evidence-first notification testing. Original matching HiWatchPro APK unavailable from current file search; third-party FitPro notification format alone is insufficient for transmission to V09708.


## 2026-12-05 — v0.4.7 release candidate
Guarded startup/observation commit 7e8f214e0144ade47e085d3a5efffbf8e1e311a3 passed exact debug workflow 47510751275; UI continuation 8e7e8a4107dd8a744319ba4b2318dcf0f37cfcf1 passed exact debug workflow 47511202817. Increment versionCode 11 -> 12, v0.4.6 -> v0.4.7, and publish through the existing permanent signing workflow. Final signed workflow and assets not yet verified. New authorization is limited to foreground connection/clock sync; no unverified automatic reads, new command encoding, notification/call transmission, firmware or face uploads. Physical behavior remains unverified. Next: exact release verification and evidence-first follow-up.


## 2026-12-05 — v0.4.7 release lint repair
Release candidate 3014b382e69ef9186b5f64d04ea3be5efb68af13 passed debug workflow 47511412330, but signed workflow 47511412329 correctly blocked publication: Android lint reported two SuspiciousIndentation errors after moving titles into the floating header. This commit adjusts whitespace only in affected Health, Customize and Settings statements; no semantic change. Re-trigger the strict release workflow with the same unpublished versionCode 12 and v0.4.7. Do not claim publication until the exact replacement commit passes signing and release verification.
