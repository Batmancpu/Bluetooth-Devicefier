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


## 2026-12-05 — Owner restriction: Android-only visual overhaul
The owner explicitly limits the brrWatch redesign to the Android companion presentation layer. Do not redesign the physical watch UI, upload faces, change watch settings, introduce new device commands/read requests, subscriptions, background polling, permissions, firmware/OTA/DFU/reset or alter existing BLE safety policies as part of this work. Keep existing deliberate operations and their exact gates unchanged. Wallpaper editing, previews and PNG export are phone-local only. Health UI may present existing data with truthful confidence/missing states; no fabricated measurements. This supersedes any broader feature authorization for the redesign. No agent may treat visual changes as authorization for hardware work. Proceed sequentially on main, verify each code batch in CI, and publish only a fully verified signed Android update.


## 2026-12-05 — Android-only UI batch 1
Owner-approved restriction: phone presentation only; no new device operations. Batch 1 adds an original, dependency-free BR Liquid gradient theme, translucent panels and a spring-selected floating navigation capsule; existing Watch/Wallpaper/Diagnostics destinations and every existing operation callback/gate are unchanged. The launcher package/signature/version are unchanged; no production publication in this batch. CI pending for this commit; no hardware operations performed. Optical backdrop/refraction, four-tab organization, precise photo-matched model and further polish are later UI-only batches. Do not add new BLE capabilities or face uploads.


# T700 Companion — current continuation prompt (2026-12-05)

Continue the user's full implementation authorization: build the maximum useful, genuinely supported T700 Pro Max feature set, independently reimplement it, and continue through tested signed release publication. Work sequentially in small batches on `main`; inspect the exact live parent, preserve user work, update the handoff files in the same commit, run/poll GitHub Actions to completion, repair failures from logs, then start the next batch. Do not stop at a plan or after this one clock feature.

Read `AGENTS.md`, this prompt, `docs/PROJECT_STATE.md`, `docs/DECISIONS.md`, `docs/DEVICE_PROFILE.md`, `docs/APK_REFERENCE.md`, `docs/PROTOCOL_RESEARCH.md`, `docs/FEATURE_PARITY.md`, `docs/PRIVACY_AUDIT.md`, `docs/TEST_MATRIX.md`, `docs/RELEASE_PROCESS.md`, and the latest `docs/SESSION_LOG.md` entry. Use GitHub live `main` as authority. Never force-push, rewrite history, discard `repo/`, expose secrets, or commit the original APK/decompiled source/captures.

Repository: `Batmancpu/brrWatch` (legacy Bluetooth-Devicefier URL redirects here), branch `main`; package `io.github.batmancpu.watchcompanion`; latest published version v0.4.5/code 10; permanent release signing key, secrets and private backup are configured. Preserve the same signing identity. Source commit `c11c9a647c59487bf78900e374e5d432836b28bb` passed Android run `47488588748` and signed release run `47488588873`; 76 annotated JUnit tests passed. The signed APK is 6,568,246 bytes; SHA-256 `39e18650bca72987743cc98e5a0dd258736da718ccb8bd143e8f10af914f66e6`; certificate SHA-256 `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153`. Direct release: https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.5. The versioned debug artifact is `T700-Companion-v0.4.5-debug-APK`. Continue with the next evidence-backed feature; do not send hardware commands as part of CI validation. Use a fresh clean checkout of live `main` for edits and preserve any separate workspace folder containing user changes. Never overwrite or discard unknown files.

Verified target: T700Pro Max, LY716 / V09708 / hardware 01 / model MI RC. The physical display response reports 240×286, H22/LY726, config 0, algorithm 2. Normal UART: service `6e400001-b5a3-f393-e0a9-e50e24dcca9d`, write `...0002...cca9d`, notify `...0003...cca9d`. Never substitute `cca9e`; never use FFFF/FF11/FF22. The owner reports a successful manual time sync, while the newest diagnostic JSON said “Not attempted” for its own session.

Latest signed release v0.4.5/code 10 is public at https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.5. The exact source `c11c9a647c59487bf78900e374e5d432836b28bb` passed Android run `47488588748` and signed run `47488588873`; 76 annotated tests passed. APK SHA-256 `39e18650bca72987743cc98e5a0dd258736da718ccb8bd143e8f10af914f66e6`; permanent certificate SHA-256 `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153`. The read-only DND query is included, but DND, daily-summary, alarm-list and raise-to-wake responses/values still require physical comparison; alarm repeat semantics are unknown. Do not claim candidates as physically verified.

Source commit `05f8b312ce08ccea257abe38dc04886f1b4b393f` adds a read-only DND schedule query using the original app's exact key 9 frame `CD00051A01090000`; decoder tests, strict watch identity, active temporary observation, normal UART write-with-response, one attempt per connection and five-second no-retry behavior are included. Its Android workflow run `47487648171` passed with 76 annotated test methods. No setting write is exposed. The target response and values remain unverified until the owner compares them with the watch.

The latest implementation batch adds a one-tap read-only sedentary reminder settings query from the reference APK's exact key-3 request. Source `e9a4a131c459182afb7707707175fdeb0676cf0b` passed Android run `47490306911` with 84 annotated tests, APK verification, and the `T700-Companion-v0.4.5-debug-APK` artifact. Initial run `47490077623` failed on a Kotlin test-fixture Int/Byte mismatch; the narrow conversion repair passed. The physical response comparison is pending. The interval unit and repeat mask remain uninterpreted; never expose the separate group 0x12/key 0x05 setting write.

The latest batch adds a read-only automatic heart-rate monitoring configuration query from the reference APK's key-8 path. It does not initiate a measurement. Source `9e36a97f906370467d86feedff27ae529b8c2b08` passed Android run `47491006726` with 92 annotated tests, APK verification, and debug artifact `T700-Companion-v0.4.5-debug-APK` (ID `15919694862`). Target response and frequency unit remain unknown. Never implement the separate group 0x12/key 0x16 setting write without a distinct safety/evidence review.

The debug artifact label repair is included in the release source: it derives and validates `versionName` from `companion/build.gradle.kts`; the latest debug artifact is `T700-Companion-v0.4.5-debug-APK`.

Wallpaper editing offers a device-shaped 240×286 crop/zoom preview and local PNG export. It does not upload. The original algorithm-2 transfer requires a missing model-specific font/template; the supplied APK declares a native bitmap converter but contains no `.so`; exact pixel packing and T700 transfer completion remain unknown. Never invent a template or packet. Continue safe protocol research and implement independent verified features. First face upload remains a separate user-initiated action after exact packaging, bounded ACK/recovery behavior and reversibility are evidenced. Firmware/OTA/DFU, bootloader, reset, destructive writes and arbitrary opcode tests are prohibited.

Keep no ads, analytics, telemetry, network permission, notification listener, contacts/SMS/call-log access, background scanning or interaction with unrelated Bluetooth devices. Do not affect earbuds or audio routing. Current manual time write and read-only display query require exact identity; future settings/features require typed, evidence-backed operations. Update `NEXT_AGENT_PROMPT.md`, `docs/PROJECT_STATE.md` and `docs/SESSION_LOG.md` in every substantive commit, plus decisions/technical docs as needed. Never claim physical validation based only on CI.

---

# Historical handoff: v0.3.1 sideload-safe watch-only build (superseded)

## 2026-11-15 — v0.3.1 Play Protect compatibility and strict watch-only connection
User reports the sideloaded v0.3.0 APK is **blocked by Google Play Protect**, and wants their usually connected earbuds left entirely alone. Google Play Protect developer guidance and Google's enhanced fraud-protection announcement for India identify BIND_NOTIFICATION_LISTENER_SERVICE as a sensitive capability that can trigger installation blocking of apps sideloaded from messaging/file/browser sources. This is a **likely explanation, not a proven root cause without the exact dialog**. Never recommend disabling Play Protect or disguising permissions.
**Changes:** For v0.3.1, remove the Android NotificationListenerService entirely, including the class, manifest service declaration, system permission settings button, automatic phone event storage, and corresponding test/assertion. Retain manual WhatsApp/SMS/call *named test windows* only: the app can count incoming watch-origin BLE packets while user manually performs an action, but it cannot detect or forward phone messages/calls. No Internet, Accessibility, SMS, contacts or call-log permissions. Add build-time checks to reject a manifest that declares the sensitive notification listener or INTERNET.
**Watch/earbud isolation:** BLE scanner now uses exact advertised-name scan filters (`T700Pro Max` and `T700 Pro Max`) and a second exact-name check before collecting/connecting. Connection action rejects devices not present in that scan; after GATT discovery, reject any peripheral lacking the watch's previously verified vendor service `6e400001-b5a3-f393-e0a9-e50e24dcca9d`, `FFFF` and `180F` battery service. No pairing, device-list enumeration, system-audio controls, audio-profile API use, Bluetooth adapter resets or changes to existing earbud links. Only a GATT belonging to the selected watch is closed. No hardware test by agent; actual device's name/services were previously observed.
**Version:** `T700 Companion v0.3.1`, versionCode 4, package unchanged `io.github.batmancpu.watchcompanion`, still CI-generated debug signed. Certificate can differ across CI builds; may require uninstall of earlier 0.2.0/0.3.0 debug APK before installing. Removal of the listener **does not guarantee** Play Protect installation acceptance, as APK reputation and other checks exist. Capture the exact wording or screenshot of any remaining Play Protect block and use Google's official developer appeal/review process if incorrect. Tests/build pending CI at this entry.

**Immediate next action:** Verify GitHub Actions run for v0.3.1 (compilation, tests, manifest audit, signing, zipalign), download and verify APK, deliver to user for an OPPO phone test. Do not claim Play Protect approval until user installs successfully. Avoid forcing Bluetooth headset disconnect. Original HiWatchPro APK actual binary remains absent; do not send unknown vendor commands.

## Historical notes below (not current instructions)

# CURRENT TOP PRIORITY 2026-11-15: T700 Companion 0.3.0 feature lab

User wants substantial progress including time sync, calls, messages, health/watch faces, explicitly asks to test and implement. We inspected private `/mnt/data/T700-Companion-20261115-0109.zip` (1.5KB): watch is physically CONNECTED, GATT 8 services, battery 100, manufacturer LY716, firmware V09708, hardware 01, model MI RC. All 3 CCCD subscribe operations succeeded, and 2 events of 20 bytes were received on `6e400003-b5a3-f393-e0a9-e50e24dcca9d`; raw content OFF, zero vendor writes. Session report shows user repeatedly tapped scan while Bluetooth OFF and scan in progress; improve UX. Original HiWatchPro 1.3.79 SHA d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc is known from older notes but exact binary is NOT present in current container, conversation uploads or Files Library. Do NOT claim static analysis of its code in this session.

New v0.3.0 code: separate `PhoneNoticeLab.kt` with Android NotificationListenerService only for WhatsApp/SMS/Telegram/known dialers, manual system permission and opt-in switch, metadata counts only; `FaceLab.kt` selects/crops local image into user-sized offline PNG, no upload; `CompanionActivity.kt` new integrated test workbench with clock check and start/end feature experiments correlated against watch packets and phone notifications and ZIP report; `WatchBleClient.kt` scan debounce and repeated-connect safeguards. `companion/build.gradle.kts` version bump to 0.3.0, AndroidManifest registers listener; JUnit tests in FeatureLabTest.kt; GitHub Actions artifacts rename 0.3.0. Build/status **PENDING at source authoring**, verify CI and handle errors before delivering APK. No app-level BLE writes, time sync, forwarded messages, calls TO watch, health/steps, or faces transferred; require evidence. The previous v0.2.0 APK is CI verified and physically tested only via user's ZIP. See docs/FEATURE_ROADMAP.md for ordered comprehensive plan and exact v0.3 tests. WatchProbe retired from main, don't restore. Keep docs/PROJECT_STATE and docs/SESSION_LOG updated with each code commit.

---

# CURRENT PRIORITY (overrides older historical handoffs)

## 2026-11-15 — WatchProbe retired; companion only
**Current goal:** Maintain T700 Companion as the sole Android application. After the user's successful physical WatchProbe read-only survey, WatchProbe is no longer necessary on their phone. User explicitly requested its retirement/removal. The former `app/` module and its CI build/artifact have been removed from main; its original source remains recoverable only through Git history. Do not recreate WatchProbe or require another diagnostic installation unless new evidence makes that necessary and the user agrees. The **sanitized watch findings** (8 GATT service entries; 24 characteristics; LY716; V09708; MI RC; battery 100% at inspection; proprietary vendor notify/write endpoints) remain documented in `docs/DEVICE_PROFILE.md`. The private WatchProbe ZIP has not been committed. Future builds target only `:companion:testDebugUnitTest` and `:companion:assembleDebug`. Watch-specific advanced command support is still blocked by absent verified protocol traces/accessible original HiWatchPro APK; never send guessed vendor commands. Signing remains ephemeral debug signing until a permanent release key is securely configured. Physical T700 Companion v0.2.0 operation has not been verified by the agent. Repository cleanup itself cannot uninstall an app from the user's phone; user may remove WatchProbe through Android Settings > Apps.

## Historical continuation notes (do not interpret as current deployment instructions)
# NEXT AGENT PROMPT — Bluetooth-Devicefier / T700 Pro Max

You are inheriting this project from a previous AI agent. The user deliberately maintains project memory in this repository because chat context can expire and AI agents can change. **The repository is the source of truth.** Continue from the exact recorded state; do not restart the conversation or ask the user to repeat facts already documented.

## Mandatory reading order

Before any work, read:
1. `AGENTS.md`
2. This file, `NEXT_AGENT_PROMPT.md`
3. `docs/PROJECT_STATE.md`
4. `docs/DECISIONS.md`
5. `docs/DEVICE_PROFILE.md`
6. `docs/APK_REFERENCE.md` and `docs/EVIDENCE/APK_STORAGE.md`
7. `docs/RESEARCH_AND_REQUIREMENTS.md`
8. `docs/CONVERSATION_HANDOFF.md`
9. The latest entries in `docs/SESSION_LOG.md`

Then inspect the repository tree, current branch, git status and recent commits. Do not overwrite or discard user work.

## Project identity and user constraints

- Repository: `Batmancpu/Bluetooth-Devicefier`; primary branch: `main`.
- Target hardware: **T700 Pro Max / T700Pro Max** proprietary Bluetooth smartwatch.
- Original companion: **HiWatchPro 1.3.79** (supplied by the user).
- Phone: OPPO Reno10 5G, Android 15 / ColorOS 15, MediaTek Dimensity 7050.
- User has no USB/data cable for the watch; Bluetooth is the only practical connection.
- User emphatically does not want to brick, reset, or damage the watch.
- Diagnostic app working name: **WatchProbe** (provisional).
- User prefers direct execution, minimal unnecessary tooling, one comprehensive research application, and persistent repository handoff across agents.

## Immediate project objective

Build **one comprehensive, one-time Android diagnostic/research application** that collects the maximum useful information about the actual physical watch and the working HiWatchPro companion. This is NOT yet the final always-on companion.

The user has already used nRF Connect and supplied screenshots. Do not send them through a chain of unrelated scanner apps. The diagnostic tool should combine, in one guided workflow:
- advertising and manufacturer data;
- connection and BLE identity information;
- complete GATT services, characteristics, descriptors and properties;
- safe readable characteristics and device information;
- supported connection details / capabilities;
- protocol evidence and optional imported HCI snoop capture analysis;
- feature/protocol clues derived from static HiWatchPro APK analysis;
- watch-face image/template format, dimensions, processing, packetization, acknowledgements, limits and transfer behavior;
- structured export (JSON plus readable report and sanitized evidence).

The user expects a purposeful instrument, not just a scanner or attractive mock UI. Static APK analysis should guide which features and protocol paths the tool investigates. The goal is the fullest defensible technical picture of this specific watch, not an unsupported claim to know hidden hardware information.

## Long-term objective (later stage only)

After the actual watch protocol is understood, the user may want a privacy-first open-source replacement for HiWatchPro:
- no ads, telemetry, analytics or unnecessary permissions;
- WhatsApp and other app notifications;
- phone call notifications;
- health/activity data and watch settings where supported;
- custom/better watch-face support where possible;
- polished iOS 27-inspired Liquid Glass foreground UI;
- minimal, event-driven background engine.

The user's ambition of less than 1% phone battery consumption in 24 hours belongs to the future always-on companion. It is an optimization target to measure, not a guarantee and not a requirement for this one-shot diagnostic tool. Keep foreground UI independent from background BLE logic.

## Verified physical-watch evidence

User-supplied nRF Connect screenshots showed:
- Complete local name: `T700Pro Max`.
- BLE LE-only, legacy advertising.
- Flags displayed: LE Limited Discoverable and BR/EDR Not Supported.
- One RSSI sample around -80 dBm (not a fixed property).
- Manufacturer data shown with reserved company ID `0x344C`.
- Primary GATT services: `0x1800`, `0x1801`, `0x180A`, `0x180F`, `0x1812`, `0xFFFF`, and vendor UUID `6e400001-b5a3-f393-e0a9-e50e24dcca9d`.
- nRF Connect displayed NOT BONDED.
- Screenshots showed service entries only; characteristics/descriptors were not expanded.
- The screenshot showed a hardware address, intentionally excluded from public docs.

**Critical UUID warning:** the vendor UUID ends in `cca9d`, not `cca9e`. Do not call this Nordic UART or assume typical Nordic UART RX/TX characteristic UUIDs. Discover actual characteristic UUIDs/properties and actual traffic.

Chipset, firmware revision, full GATT database, protocol and watch-face format remain unknown.

## Original HiWatchPro APK

Exact user-supplied file:
- Name: `HiWatchPro.apk`
- Size: 111,842,623 bytes (106.66 MiB)
- SHA-256: `d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc`
- 4,623 ZIP entries; 13 DEX files.
- Archive/string observations: HiWatchPro 1.3.79, `xfkj.fitpro`, `com.legend.bluetooth.fitprolib`, plus Yichip, Telink and Realtek/RealSil DFU/OTA namespace evidence.
- These are bundled app observations, NOT proof of which chipset this watch uses.

### Two-part APK transfer prepared

The exact APK was split into two byte chunks in the prior ChatGPT session and both were reassembled and verified byte-for-byte. The chunks are provided as downloadable artifacts in that ChatGPT response; they are **not yet in this repository**.

- `HiWatchPro.apk.part01`: 55,921,312 bytes; SHA-256 `74e033ce802fdc5d00bea29bb8f500c571b2b543db59c9389e83c28a6a634ead`.
- `HiWatchPro.apk.part02`: 55,921,311 bytes; SHA-256 `3b2c352331e926644f9c5243d87a7aab9b665584b581e8d6ea6039fe33c41dbb`.

Original expected result after reassembly:
- 111,842,623 bytes
- SHA-256 `d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc`

When the parts are available:
1. Verify both exact byte counts and hashes.
2. Reassemble part01 then part02 with `tools/reassemble_HiWatchPro.py` (if present) or a verified equivalent.
3. Verify the reconstructed APK size and SHA-256 exactly match the original.
4. If any hash differs, stop APK analysis and request the correct source file.
5. Keep reconstructed APK in an ignored private workspace folder (e.g. `private-evidence/`).

**Privacy and GitHub upload constraint:** the repository was last observed as PUBLIC. Do not commit the APK or parts into public Git history or public releases. Do not change repository visibility yourself. The user must first make the repository private and explicitly authorize private storage before a future agent adds the parts. GitHub browser repository uploads are limited to 25 MiB per file; command-line Git accepts up to 100 MiB per file, so these ~53.33 MiB parts require an agent/CLI Git environment rather than browser upload. Official documentation: https://docs.github.com/en/repositories/working-with-files/managing-files/adding-a-file-to-a-repository

## Immediate work plan

### 1. Inspect the original APK first
Once the exact APK is available and hash-verified:
- Parse AndroidManifest.xml correctly.
- Establish package ID, version code/name, minSdk/targetSdk, permissions, services, receivers and exported components.
- Extract help/manual/privacy resources.
- Decompile DEX for focused static analysis.
- Separate app-owned code from third-party SDKs.
- Locate BLE scan/connect, device-family selection, service/characteristic UUIDs, command tables, encoders/decoders and transport code.
- Map message/notification, call, time, alarm, health and settings flows.
- Trace custom watch-face workflow end-to-end: photo selection, crop/resize, pixel format/compression/packing, metadata/template, chunking, acknowledgements and completion handling.
- Identify OTA code only to explicitly exclude it from implementation.

### 2. Design the one-app diagnostic workflow
Combine:
- BLE scanner and advertisement inspector;
- complete GATT database discovery;
- explicit safe-read pass;
- device information dashboard;
- protocol evidence recorder;
- optional HCI snoop file import/parser if feasible;
- local watch-face asset inspector;
- JSON + Markdown/HTML report export with sanitized raw evidence.

Do not claim a normal Android application can directly inspect another app's private GATT calls. If runtime traffic from HiWatchPro is needed, investigate Android Bluetooth HCI snoop capture and build/import a parser where feasible. Use dummy message content and a test face during captures. Do not turn this into an endless collection of third-party apps.

### 3. Safety gate
- Safe default: BLE scan, GATT discovery, and reads only where READ property is explicitly present.
- Do not write characteristics or descriptors during initial discovery.
- Notification/indication subscriptions configure CCCD and are state-changing; do not enable automatically.
- Any normal app-level write (including watch-face transfer) requires a verified protocol path, documented effect/reversibility/failure behavior and explicit user approval.
- Never send guessed packets.
- Firmware flashing, OTA/DFU, bootloader access/unlock, factory reset and undocumented destructive operations are out of scope.

### 4. Build
- Prefer native Kotlin + Android SDK + Jetpack Compose.
- Keep architecture straightforward and robust; avoid needless modules/dependencies.
- Use GitHub Actions to build a downloadable debug APK so the user can install on Android without a PC.
- No ads, analytics, telemetry, cloud account or unnecessary internet permission.
- Request only necessary Android permissions.
- A clean, premium UI is welcome; research reliability and safety take priority.
- Test build, GATT data model, parsers, JSON export, permissions and error handling. Distinguish automated testing from actual hardware validation.

## Evidence/confidence labels

Every claim must be labelled:
- **Verified on this physical watch**
- **Verified in the exact supplied APK**
- **Documented by a third party**
- **Hypothesis / candidate**
- **Unknown / not tested**

A UUID match or bundled SDK does not prove chipset compatibility. APK code presence does not prove that a branch runs on this model. Do not claim hardware testing unless the user has performed it and provided evidence.

## Mandatory continuity: update NEXT_AGENT_PROMPT.md on EVERY substantive commit

The user explicitly requires the next AI to maintain this prompt after each commit so a later AI inherits the exact state.

For **every commit** that changes code, configuration, tests, research, evidence, requirements, plans, scope or project state:
- update `NEXT_AGENT_PROMPT.md` in the **same commit**;
- update `docs/PROJECT_STATE.md` and `docs/SESSION_LOG.md` in the same commit;
- update `docs/DECISIONS.md` when a durable decision/goal changes;
- update relevant technical docs;
- update `AGENTS.md` if permanent operating rules change;
- update `README.md` if onboarding/status changes.

The prompt must state the current goal and any approved goal change, actual completed work, files/components changed, exact tests/builds run and results, verified findings and confidence, decisions, bugs/risks, blockers, next action, APK availability and current commit context.

Do not make a second commit solely to update the prompt. Include the prompt refresh with the substantive change to avoid a self-referential prompt-only commit loop. For a documentation-only commit, refresh the prompt and log where the state materially changes.

Before ending a session, read the updated docs back from GitHub and confirm they reflect the actual main branch. The repository, not chat memory, must allow the next agent to continue without asking the user to repeat context.

## Start now

1. Inspect current main, working tree and complete documentation.
2. Check whether the user attached both APK parts to this agent session or placed them in its workspace.
3. If present, hash-check and reconstruct before APK analysis. If absent, ask only for the two exact part files; do not ask the user to repeat project context.
4. Perform focused APK analysis before designing the final diagnostic app.
5. Build the research tool rather than stopping at a plan/mockup, while keeping risky operations blocked.
6. Update this prompt, project state and session log in the same commit as every substantive change.

Final user response must report only actual changes, commit hash, tests/builds and results, hardware operations, remaining blockers and the next action. Never claim the watch was changed if it was not.


## Continuation update — 2026-11-14: exact APK split prepared

The user asked that the original HiWatchPro APK be supplied in two parts. The exact file was split into:
- `HiWatchPro.apk.part01` — 55,921,312 bytes; SHA-256 `74e033ce802fdc5d00bea29bb8f500c571b2b543db59c9389e83c28a6a634ead`.
- `HiWatchPro.apk.part02` — 55,921,311 bytes; SHA-256 `3b2c352331e926644f9c5243d87a7aab9b665584b581e8d6ea6039fe33c41dbb`.

The two pieces were reassembled successfully and verified byte-for-byte against the original:
- Size: 111,842,623 bytes.
- SHA-256: `d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc`.

The part files are downloadable artifacts from the previous chat response; they are **not stored in GitHub**. The repository was last observed as public. Do not commit proprietary parts to public Git history. Do not change repository visibility. The user must make it private and authorize storage before parts can be committed. Each part is under Git's 100 MiB command-line limit but above GitHub's 25 MiB browser upload limit; use the agent's Git environment if private storage is approved. See `docs/EVIDENCE/APK_PARTS.md` once available.

A verified reassembly script and part manifest are being added. Keep the APK in ignored private workspace storage after reconstruction.


## Handoff status updated — 2026-11-14

The repository now includes:
- `docs/EVIDENCE/APK_PARTS.md` and `docs/EVIDENCE/APK_PARTS.json` with exact part hashes/sizes;
- `tools/reassemble_HiWatchPro.py` to reassemble the supplied two parts and verify the exact original APK;
- updated `AGENTS.md` making same-commit NEXT_AGENT_PROMPT maintenance mandatory.

The parts remain downloadable artifacts from the preceding ChatGPT response, not repository files. Reassembly was tested successfully and matched the original byte-for-byte. Repository visibility was last observed as public, so do not commit the proprietary parts. Ask the user only for the required privacy/attachment step: make the repository private if they want private in-repo storage, and attach both split files to the coding-agent session. Do not ask the user to repeat project history.


## 2026-11-14 handoff — WatchProbe Android implementation initiated
**Current approved goal:** One-time READ-ONLY diagnostic APK for the T700 Pro Max; final HiWatchPro replacement is a different stage.
**Code added:** Gradle multi-file Android Kotlin/Compose app at `app/`: `MainActivity.kt` (permissions, guided UI, local files, ZIP export), `BleSurvey.kt` (15-second BLE scans, manual connection, full service/characteristic/descriptor enumeration, unencrypted property-READ-only queue, timeouts), `BtsnoopParser.kt` (32 MiB-bounded H4 metadata-only ATT opcode counts), `ReportWriter.kt` (privacy-aware JSON + Markdown ZIP bundle), test `BtsnoopParserTest.kt`, `.github/workflows/android.yml` for debug APK.
**Risk gates:** No automatic bonding or encryption-required characteristic reads; no characteristic/descriptor writes, CCCD, notifications, guessed packets, face transfer, firmware access, OTA/DFU or reset. Scans and GATT reads are Bluetooth exchanges but should not persistently change device settings. Device selection is manual. Default local ZIP redacts MACs, raw advertising and non-standard characteristic payloads; raw option requires direct user action.
**Validation:** At time of initial code commit no Android SDK or Gradle build was available in the chat tool runtime; GitHub Actions build and unit tests are REQUIRED before claiming APK generated. Actual physical watch operations: NONE in coding session. Check GitHub Actions latest run and fix failures.
**Evidence:** Physical watch identity/UUIDs still based ONLY on prior nRF Connect screenshots. Vendor service ends in `cca9d`. Chipset and proprietary command meanings UNKNOWN. HiWatchPro.apk and exact two-part files NOT present in this current agent session, and NOT in the public repository. Do not fabricate static analysis or assume cached session files.
**Next action:** Check CI status; correct source and retest until APK artifact is available. User installs the debug APK on OPPO Android 15, grants Nearby Devices, scans/selects T700Pro Max, exports ZIP with sensitive toggle OFF; share a sanitized report. Later, privately obtain the fingerprint-matching HiWatchPro APK and analyze its relevant protocol routing; write evidence and uncertainty clearly.
**Continuity:** Every further substantive commit MUST update this file, docs/PROJECT_STATE.md, docs/SESSION_LOG.md together, plus relevant decision/technical docs; verify latest main before writing. The implementation commit is the single GitHub commit containing this section; check Git history for full hash.


### CI failure and fix — 2026-11-14
- First push-triggered Actions run: https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43620460480 FAILED during SDK setup, before compiling, because android-actions/setup-android@v3 attempted obsolete sdkmanager package `tools`.
- Workflow modified to find and invoke the GitHub runner's own SDK manager. Confirm the next run succeeds before advertising an APK. Source syntax/Android correctness has not yet been established by compilation; all Bluetooth hardware evidence remains prior screenshots only.


### WatchProbe 0.1.0 build CONFIRMED — 2026-11-14
**CI run:** https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43620616666 (`43620616666`) for source/workflow commit `7dff8fea6310ab9dbeb90b1ffca53de9e3e5c361` succeeded. `:app:testDebugUnitTest`, `:app:assembleDebug`, `actions/upload-artifact` all passed. Artifact `WatchProbe-0.1.0-debug-APK` (ID `14124400066`) contains `app-debug.apk`, 9,510,840 bytes, SHA-256 `f89e60bfa1d7b365e74d88e93fff7af106f59cfaf8b820d3909410acb5e7de72`.
**Hardware validation:** NEVER PERFORMED in this coding session; do not claim device-specific read success. User should install debug APK, grant Nearby Devices on OPPO Android 15, choose T700Pro Max manually, run GATT read-only survey, export ZIP with raw toggle OFF and provide report. Watch firmware/settings were not accessed or changed.
**Binary availability:** HiWatchPro reference APK / split parts STILL unavailable in this session, NOT in public repository. Protocol mapping, watch-face transfer and final companion remain unimplemented. Exact vendor service UUID ends in cca9d.
**Next action:** Get sanitized device report first; analyze and document what was actually read, then privately obtain fingerprint-matching original APK if deep reverse engineering is needed. Continue updating project docs plus this prompt in each substantive commit.

### Installation troubleshooting (2026-11-14)
User could not install first WatchProbe debug APK on their OPPO; installer text/screenshot was not included in this message. Existing shipped APK hash was confirmed against CI (f89e60bfa1d7b365e74d88e93fff7af106f59cfaf8b820d3909410acb5e7de72), archive test passed, V2 signature block was found, manifest app ID and permissions matched expectations. Added CI assertions for Android apksigner cryptographic verification, zipalign and aapt badging. Must confirm next GitHub Actions job success and present a verified APK if possible. If installation still fails, request the exact Android installer error/code and check sideload permission, wrong ZIP, installed package signature conflict, storage, and ColorOS restrictions before changing app code. Do not claim actual on-device install success or BLE hardware tests.

### Installer verification completed — 2026-11-14
GitHub Actions run https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43621720479 for f7df4d8e8d6548093ade63f4ad541814798d3cc6 PASSED Gradle unit tests, compilation, APK assembly, official Android apksigner verification, zipalign -c -p 4, aapt metadata dump and artifact upload. APK v0.1.0 debug has v2 signature true, v1/v3 false, package io.github.batmancpu.watchprobe, minSDK 26, targetSDK 35. Downloaded newly verified APK: 9,510,840 bytes, SHA-256 510895c0c2b2fb420d5b73ee376e01eeba25ad650fb3505802ac05b7ae9a493b. Watch hardware NOT accessed, user reports installation failure but the precise dialog remains unknown; do not claim this build installs until user tests it. UI workflow and BLE behavior not tested.

## IMMEDIATE HANDOFF: 2026-11-14 companion stage-one
User uploaded a private 5.2KB sanitized `WatchProbe-20261114-2317.zip`, verified 8 GATT services and 24 characteristic entries on physical T700Pro Max. Manufacturer string LY716, firmware V09708, hardware 01, model MI RC, battery 100% at read; exact vendor UART-ish service `6e400001-b5a3-f393-e0a9-e50e24dcca9d` with `…0002…cca9d` WRITE and `…0003…cca9d` NOTIFY; FFFF service FF22 WRITE_NO_RESPONSE and FF11 NOTIFY. ZIP has no proprietary packet bytes (raw OFF, protocol events empty, no snoop import). User wants functional APK now, without aesthetic work. New `companion` module version 0.2.0 and package io.github.batmancpu.watchcompanion is separate from WatchProbe, implements scan/connect/standard battery+identity read, manual CCCD-only temporary subscribe on strictly observed notify channels, private-by-default local ZIP. No vendor data writes, OTA, bonding, device setting changes, or guessed commands. Read docs/COMPANION_STAGE1.md and docs/DEVICE_PROFILE.md. Original HiWatchPro APK reference SHA is documented, but actual APK is NOT accessible in current conversation/Library/container; user may need to reattach privately. Never claim its code was inspected. Next actions: check Android CI, repair compilation or signing failures, download verified companion APK for user, and await physical test and capture. Update NEXT_AGENT_PROMPT, PROJECT_STATE, SESSION_LOG in every substantive commit. Do not claim advanced companion functions work without verified watch-specific protocol.

### First companion APK build complete
Actions run https://github.com/Batmancpu/Bluetooth-Devicefier/actions/runs/43623972393 (commit 554438e) SUCCESS, all tests, both builds, APK signature/zipalign/aapt. Companion artifact 14125256837 is a valid DEBUG-signed APK (9,494,460 bytes SHA256 8d8f6e160cd03d285009998876f84a4ebf2769a6efae59ad08789bb44f8c47a4), package io.github.batmancpu.watchcompanion. Physical watch is NOT tested with this module; user should install, scan, connect, check battery/identity, optionally tap CCCD notification observation, export ZIP with raw OFF. Original physical GATT ZIP enumerates **24 characteristics** (15 successful reads). Debug signer is ephemeral across CI runs, so do not claim upgrade-in-place compatibility. Original HiWatchPro APK bytes not accessible. No proprietary features implemented until protocol proven.

### 2026-11-15 v0.3.0 Kotlin compiler fix
Initial CI run 43634665772 FAILED at `companion:compileDebugKotlin` because `PhoneNoticeLab.enabled` generated setter and manually declared `setEnabled(Boolean)` had the same JVM signature. Changed method name to `setMonitoringActive(Boolean)` in service state object and Activity call sites. No hardware action. Re-running CI; don't claim passing APK before verifying.


### v0.3.0 release verification — 2026-11-15
GitHub Actions run 43634806135 (source commit 5086f0d5fff1b2942098c51514051cc6e829c8dc) completed SUCCESS: :companion:testDebugUnitTest, :companion:assembleDebug, Android apksigner v2, zipalign, aapt metadata. Package io.github.batmancpu.watchcompanion, version 0.3.0/versionCode 3, minSdk 26, targetSdk 35, label T700 Companion. Artifact ID 14130235385, name T700-Companion-0.3.0-debug-APK. Extracted companion-debug.apk is 9,511,020 bytes; SHA-256 6c00c77fa0cf89e910e991d1c972a8a405e7eef4f537e53b74b60b4c616437a5. Both artifact ZIP and APK archive integrity passed. This is still a CI debug-signed APK, may require uninstall of previous CI-signed 0.2.0 due signing certificate mismatch. Actual v0.3.0 execution on watch/phone remains pending user verification. No developer-side watch operations performed.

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
