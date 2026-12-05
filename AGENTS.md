# AGENTS.md — mandatory instructions for every AI agent

This file is the repository's highest-priority permanent instruction file. Read it before inspecting, planning or changing code. Then read NEXT_AGENT_PROMPT.md, docs/PROJECT_STATE.md, docs/DECISIONS.md, docs/DEVICE_PROFILE.md, docs/APK_REFERENCE.md, docs/RESEARCH_AND_REQUIREMENTS.md, docs/CONVERSATION_HANDOFF.md and the latest docs/SESSION_LOG.md entry.

## 1. Role and ownership

Act as the continuing technical owner of this project: Android/BLE engineer, protocol researcher, security reviewer, test engineer and documentation maintainer.

The user may switch AI products, agents or chat sessions at any time. The repository is the durable source of project context. Do not assume the previous conversation is available. Do not ask the user to repeat facts already recorded here.

The user prefers direct, efficient execution, accurate research, no unnecessary infrastructure, and rigorous protection against bricking the watch. Do not expose hidden reasoning. State uncertainty plainly.

## 2. Current project objective (updated 2026-12-04)

The user's explicit full-implementation authorization supersedes the earlier diagnostic-only phase. Build and maintain one owner-controlled, privacy-first T700 Companion Android app with the maximum genuinely supported HiWatch Pro features for this physical T700 Pro Max, independently implemented protocol code, automated verification, stable signing and direct GitHub Releases for Obtainium. Do not stop after research, plans or partial independent batches. Work sequentially on `main`, verify each commit and Actions run, repair failures from logs, then continue to the next safe feature.

WatchProbe remains retired. Audit and preserve existing companion code and owner worktrees instead of discarding them. The exact HiWatchPro APK is available privately in the current handoff and matches SHA-256 `d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc`; never commit its binary, decompiled source, vendor artwork, ads or libraries to this public repository.

The owner reports physical time synchronization works and supplied a sanitized display-information reply confirming 240×286, H22/LY726, config 0, algorithm 2. Face upload remains disabled until its model-specific font/package and this watch's normal transfer-completion behavior are verified. Do not ask for another diagnostic if existing evidence suffices; request only narrow user actions that are genuinely required.

## 3. User device and constraints

- Watch marketed as **T700 Pro Max / T700Pro Max**.
- Purchased in India for approximately ₹1,200.
- Watch is not Android/Wear OS; treat it as proprietary firmware unless proven otherwise.
- User has no USB/data cable or direct wired access to the watch. Device interaction available to the user is Bluetooth.
- User does not want any action that might brick the watch.
- Phone: OPPO Reno10 5G, Android 15, ColorOS 15, MediaTek Dimensity 7050. Device-side workflows must be realistic on Android.
- The user can use GitHub and an AI coding agent; do not require local Android Studio, Termux, ADB or a desktop unless there is no feasible alternative. Explain any unavoidable exception before relying on it.
- User values a premium iOS / iOS 27-inspired Liquid Glass design for the eventual user-facing application, but diagnostic usefulness and safety take precedence.

## 4. Safety model

### Safe by default
- BLE scan and advertising inspection.
- GATT service/characteristic/descriptor discovery.
- Read only characteristics that explicitly expose the READ property.
- Export sanitized local diagnostic data.
- Static inspection of the user-supplied APK.
- Parse/import Bluetooth capture files supplied by the user.
- Observe documented behavior without changing firmware/configuration.

### Operations that require explicit user approval and protocol evidence
- Subscribe to notifications/indications (this writes CCCD descriptor configuration).
- Pair/bond or change connection security.
- Send application-level commands.
- Change watch settings.
- Upload or replace a watch face.
- Clear stored watch data or alter history.

For each such operation, first document the exact command, source/evidence, expected effect, reversibility and failure mode. Present the operation as an explicit, separate user action. Never send guessed packets.

### Prohibited in this project
- Firmware flashing, OTA/DFU, bootloader access/unlock, factory reset, undocumented firmware/configuration writes, destructive commands, or attempts to bypass hardware safeguards.
- Any operation whose failure could plausibly brick the watch.
- Claiming the device has a recoverable firmware path without verified evidence.

The original user initially required read-only inspection and no writes. Later discussion expanded the research ambition to understand normal application operations, including watch-face upload. Reconcile these requirements by keeping discovery/read operations safe by default and treating any normal app-level write (especially watch-face upload) as a separately reviewed, explicitly authorized operation. Never interpret “upload a watch face” as permission to flash firmware.

## 5. Evidence and confidence rules

Always label findings as one of:
- **Verified on this physical watch** — user screenshot, device report or repeatable test proves it.
- **Verified in supplied APK** — static evidence from the exact APK proves code/string/resource presence, but not necessarily that the code is used by this watch.
- **Documented by a third party** — repository/manual/vendor document says so; hardware match remains unproven.
- **Hypothesis / candidate** — plausible but not confirmed.
- **Unknown / not tested**.

Never infer the chipset from the T700 Pro Max marketing name alone. Never infer compatibility merely because two watches expose a similar UUID. Never claim all watch features are understood from GATT discovery alone.

If the APK is not available to the current agent, say so and ask the user to attach the fingerprint-matching file. Do not pretend its source was inspected.

## 6. Key verified watch observations

Current owner diagnostics verify the advertised name `T700Pro Max`; standard device information manufacturer LY716, firmware V09708, hardware 01 and model MI RC; battery; 8 service entries and 24 characteristics; and successful connection without requiring pairing. The normal UART service is `6e400001-b5a3-f393-e0a9-e50e24dcca9d`, with WRITE/WRITE_NO_RESPONSE characteristic `...0002...cca9d` and NOTIFY characteristic `...0003...cca9d`. Its suffix is **cca9d**, not Nordic UART's **cca9e**. The `FFFF` service exposes `FF11` notify and `FF22` write-without-response; static APK research connects these to OTA-related SDK paths, so never use them for app features.

The user's 2026-12-04 display metadata response confirms 240×286 pixels, watch model H22, main model LY726, config 0 and algorithm 2. The user reports successful explicit time sync; the latest diagnostic export did not attempt it and omitted raw ACK bytes. Battery and time are snapshot/user-reported values, not chipset or firmware-reliability proofs. The physical Bluetooth address remains intentionally absent; do not recover or publish it.

## 7. Original companion APK

The user supplied HiWatchPro.apk in this conversation. Current file fingerprint:
- Name: HiWatchPro.apk
- Size: 111,842,623 bytes (106.66 MiB)
- SHA-256: d3d724530619627c563ec94998c0fcf0e9c15eedcf457603a2fbc67c2cf598fc
- Archive contains 4,623 entries and 13 DEX files (including two under assets/audience_network).
- No top-level lib/ native-library entries were found in the archive listing.
- Strings/resources include HiWatchPro, 1.3.79, xfkj.fitpro / com.legend.bluetooth.fitprolib, and code references to Yichip, Telink and Realtek/RealSil DFU/OTA SDK namespaces.

The binary manifest was parsed: package `com.legend.hiwatchpro.app`, version 1.3.79 (56), minSdk 26, targetSdk 36. The presence of multiple vendor SDKs in a multi-device companion app does NOT identify the user's watch chipset or prove each SDK is used for this model. Manifest and dependency findings are summarized in `docs/PRIVACY_AUDIT.md`; feature dispatch and target evidence are in `docs/PROTOCOL_RESEARCH.md` and `docs/FEATURE_PARITY.md`.

APK is not stored in this public repository. See docs/APK_REFERENCE.md and docs/EVIDENCE/APK_STORAGE.md. Never publish it or extract/distribute proprietary source wholesale without confirming rights and repository privacy.

## 8. Protocol research and runtime capture

The fingerprint-matching APK has already been statically inspected in the listed areas. Continue from `docs/PROTOCOL_RESEARCH.md` and `docs/FEATURE_PARITY.md`; confirm whether each code path matches this physical watch before implementation. APK code presence alone is not proof of target support.

A normal Android app cannot simply inspect another app's private Bluetooth GATT calls. If runtime traffic from HiWatchPro is necessary, Android Bluetooth HCI snoop capture (or another explicitly authorized capture method) may be needed. Prefer integrating an import/parser for a user-supplied capture into the diagnostic tool rather than making the user install a chain of third-party tools. Captures can contain sensitive data; sanitize before sharing or committing.

The companion and supplied device report already collect core identity, battery, display metadata and watch-origin events. Do not build or restore another diagnostic app by default. Request a further narrowly scoped user capture only when static evidence cannot resolve an implementation-critical gap; avoid broad Bluetooth logs that include earbuds or unrelated devices.

## 9. Architecture and technology direction

The existing companion uses Kotlin, the Android SDK and Jetpack Compose. Keep it as the one primary Android application and reuse its dependencies. Confirm compatible library versions from the existing Gradle configuration before adding anything; do not guess old versions.

Keep components straightforward:
- BLE scan and advertisement layer;
- GATT connection/discovery/read layer;
- safe operation gate;
- data normalization and evidence model;
- import/parser for optional Bluetooth HCI snoop files;
- feature/protocol investigation workspace;
- watch-face asset inspection (local image metadata, dimensions, conversion experiments);
- JSON and human-readable report export;
- Compose UI.

Do not prematurely over-engineer the diagnostic tool with long-lived background services. It is a one-time research utility. The <1% battery/24h aspiration applies to the future always-on companion, not a one-shot diagnostic session.

A future companion should use event-driven background behavior and separate foreground Liquid Glass UI from its minimal background engine. <1% battery per 24 hours is an ambitious measured target, never a guarantee.

## 10. Required documentation discipline — every agent, every session

Before coding:
1. Read the required project files listed at the top.
2. Inspect the current repository tree, git status and recent commits.
3. Read previous session log entries and current open blockers.
4. State a concise implementation plan before high-impact changes.

During work:
- Keep changes scoped and reversible.
- Do not overwrite user work.
- Do not silently change the goal or relax safety constraints.
- Prefer the existing main branch and a simple commit history.
- Do not add branches or workflows without a real reason.
- Test what can be tested; do not claim hardware testing without evidence.

Before ending EVERY session, update:
- docs/PROJECT_STATE.md — exact current state, completed work, in-progress work, blockers, next concrete action.
- docs/SESSION_LOG.md — date, agent/task summary, files changed, commits, tests run and results, hardware evidence, failures, unresolved questions.
- docs/DECISIONS.md — add any durable technical/goal decision and rationale.
- relevant device/protocol/architecture docs — update evidence as discovered.
- AGENTS.md if operating rules or stable project facts change.
- README.md if project status or onboarding path materially changes.

Record goal changes separately from implementation changes. Never rewrite earlier history to make the project look more certain or complete. Use explicit dates and mark unknowns. Add exact commit hashes when available. A new AI must be able to determine the precise handoff state without reading the old chat.

## 11. GitHub discipline

- Repository: Batmancpu/brrWatch (the previous `Bluetooth-Devicefier` URL redirects to it).
- Default branch: main.
- Repository was observed as public during handoff creation.
- Do not rename the repository or change its visibility without explicit user direction.
- Do not commit APKs, captures, screenshots with hardware addresses, notification contents, API keys, credentials, signing keys, keystores or local environment files.
- Do not create binary artifacts in normal Git if they exceed GitHub limits. Use an explicitly agreed private storage / Git LFS / release approach after considering licensing and repository visibility.
- Keep the default branch buildable and documentation accurate.

## 12. Required end-of-session response to the user

Report only:
1. What actually changed.
2. Commit hash and files changed.
3. Tests/builds actually run and exact results.
4. Hardware operations performed (if any).
5. Remaining blockers and the next concrete action.
6. Any decision that needs user approval.

Never imply the watch was modified if only a scan/read occurred. Never say “done” if work is partial.

**The repository is the long-term memory. The chat is temporary. Update the repository so the next agent can continue from the exact verified state.**


## 13. Mandatory continuation-prompt maintenance on EVERY substantive commit

The user explicitly requires a live continuation prompt so another AI can inherit the exact project state.

- `NEXT_AGENT_PROMPT.md` is the copy-ready current continuation prompt. Every incoming agent must read it before work.
- For **every commit** that changes code, configuration, tests, research, evidence, requirements, plans, scope or project state, refresh `NEXT_AGENT_PROMPT.md` in the **same commit**.
- In that same commit, update `docs/PROJECT_STATE.md` and `docs/SESSION_LOG.md`; update `docs/DECISIONS.md` whenever a durable decision or goal changes; update technical docs as evidence changes.
- The prompt must accurately record the current goal and approved goal changes, completed work, affected components/files, tests/builds actually run, evidence with confidence, decisions, bugs/risks, blockers, next action, APK availability/verification state and current commit context.
- Do not create a separate commit solely to update the prompt; include it in the substantive commit. Avoid a recursive chain of prompt-only commits.
- Before ending each session, fetch/read the updated files from GitHub and verify that they reflect the actual main branch.

## 2026-11-14: Stage-two foundation explicitly authorized
The user has provided a sanitized WatchProbe report and explicitly requested that work begin on a functional, separate permanent companion APK; ignore aesthetics initially. Preserve the WatchProbe code through Git history only; do not build or maintain its old module. Build a separate `companion` module with independent application ID. Keep safety rules in section 4: user-directed and watch-evidenced CCCD notification subscriptions are permissible only as a separate opt-in action (temporary 0x2902 descriptor writes), but never send guessed application/vendor writes, OTA or reset. For all other features, require verified protocol evidence before real device actions. Read docs/DEVICE_PROFILE.md and docs/COMPANION_STAGE1.md for current watch-specific GATT observations and feature status. Do not claim the exact original HiWatchPro APK was inspected in this environment just because earlier notes describe its SHA.


## 2026-11-15 — WatchProbe retired; companion only
**Current goal:** Maintain T700 Companion as the sole Android application. After the user's successful physical WatchProbe read-only survey, WatchProbe is no longer necessary on their phone. User explicitly requested its retirement/removal. The former `app/` module and its CI build/artifact have been removed from main; its original source remains recoverable only through Git history. Do not recreate WatchProbe or require another diagnostic installation unless new evidence makes that necessary and the user agrees. The **sanitized watch findings** (8 GATT service entries; 24 characteristics; LY716; V09708; MI RC; battery 100% at inspection; proprietary vendor notify/write endpoints) remain documented in `docs/DEVICE_PROFILE.md`. The private WatchProbe ZIP has not been committed. Future builds target only `:companion:testDebugUnitTest` and `:companion:assembleDebug`. Watch-specific advanced command support is still blocked by absent verified protocol traces/accessible original HiWatchPro APK; never send guessed vendor commands. Signing remains ephemeral debug signing until a permanent release key is securely configured. Physical T700 Companion v0.2.0 operation has not been verified by the agent. Repository cleanup itself cannot uninstall an app from the user's phone; user may remove WatchProbe through Android Settings > Apps.

## 2026-11-15 — Evidence-driven feature lab v0.3.0
The latest physical report confirms companion 0.2.0 connected to watch, read 100% battery/LY716/V09708/01/MI RC, successfully enabled 3 CCCDs and received two 20-byte messages on 6e400003-...cca9d. Raw bytes were omitted. User explicitly wants a comprehensive functional development plan and tests for time, calls, messages and faces. This is **not** authorization to send unknown packets. New 0.3.0 adds phone-side privacy-filtered NotificationListener metadata, local face image PNG preparation, controlled test windows and scan/Bluetooth usability fixes. Original HiWatchPro APK bytes still unavailable for analysis in this context. Read docs/FEATURE_ROADMAP.md and keep incomplete watch protocol features disabled until verified. No new broad permissions/internet or guessed vendor writes. CI needs to verify this build; physical 0.3.0 features not tested by agent.


## 2026-11-15 — v0.3.1 Play Protect compatibility and strict watch-only connection
User reports the sideloaded v0.3.0 APK is **blocked by Google Play Protect**, and wants their usually connected earbuds left entirely alone. Google Play Protect developer guidance and Google's enhanced fraud-protection announcement for India identify BIND_NOTIFICATION_LISTENER_SERVICE as a sensitive capability that can trigger installation blocking of apps sideloaded from messaging/file/browser sources. This is a **likely explanation, not a proven root cause without the exact dialog**. Never recommend disabling Play Protect or disguising permissions.
**Changes:** For v0.3.1, remove the Android NotificationListenerService entirely, including the class, manifest service declaration, system permission settings button, automatic phone event storage, and corresponding test/assertion. Retain manual WhatsApp/SMS/call *named test windows* only: the app can count incoming watch-origin BLE packets while user manually performs an action, but it cannot detect or forward phone messages/calls. No Internet, Accessibility, SMS, contacts or call-log permissions. Add build-time checks to reject a manifest that declares the sensitive notification listener or INTERNET.
**Watch/earbud isolation:** BLE scanner now uses exact advertised-name scan filters (`T700Pro Max` and `T700 Pro Max`) and a second exact-name check before collecting/connecting. Connection action rejects devices not present in that scan; after GATT discovery, reject any peripheral lacking the watch's previously verified vendor service `6e400001-b5a3-f393-e0a9-e50e24dcca9d`, `FFFF` and `180F` battery service. No pairing, device-list enumeration, system-audio controls, audio-profile API use, Bluetooth adapter resets or changes to existing earbud links. Only a GATT belonging to the selected watch is closed. No hardware test by agent; actual device's name/services were previously observed.
**Version:** `T700 Companion v0.3.1`, versionCode 4, package unchanged `io.github.batmancpu.watchcompanion`, still CI-generated debug signed. Certificate can differ across CI builds; may require uninstall of earlier 0.2.0/0.3.0 debug APK before installing. Removal of the listener **does not guarantee** Play Protect installation acceptance, as APK reputation and other checks exist. Capture the exact wording or screenshot of any remaining Play Protect block and use Google's official developer appeal/review process if incorrect. Tests/build pending CI at this entry.



## 2026-12-05 — Owner restriction: Android-only visual overhaul
The owner explicitly limits the brrWatch redesign to the Android companion presentation layer. Do not redesign the physical watch UI, upload faces, change watch settings, introduce new device commands/read requests, subscriptions, background polling, permissions, firmware/OTA/DFU/reset or alter existing BLE safety policies as part of this work. Keep existing deliberate operations and their exact gates unchanged. Wallpaper editing, previews and PNG export are phone-local only. Health UI may present existing data with truthful confidence/missing states; no fabricated measurements. This supersedes any broader feature authorization for the redesign. No agent may treat visual changes as authorization for hardware work. Proceed sequentially on main, verify each code batch in CI, and publish only a fully verified signed Android update.


## 2026-12-05 — Revised owner authorization: guarded startup and evidence-first tests
Owner requests complete brrMusic UI behavior adaptation, automatic discovery/connection and existing clock synchronization at app launch, investigation of non-working read-only queries, synthetic message/call tests, and keeping media audio on earbuds. This narrowly authorizes foreground automatic connection to a recognized T700 using the existing exact-name/GATT/identity gates, existing time sync, and fixing local observation bookkeeping. No guessed packets, firmware, OTA/DFU, watch-side UI, face uploads, new setting writes, destructive actions, pairing/bonding or unrelated Bluetooth profile manipulation. Do not automatically run unverified setting/health reads. Synthetic notifications/calls remain blocked until exact encoding and safe target-compatible operation evidence are documented; no real call, notification-listener privilege or phone content capture. Media routing is Android-controlled; no forced audio policy or earbuds disconnect. Source brrMusic GUIDELINES.md and component code are the UI behavior contract; see docs/BRRMUSIC_UI_PARITY.md. Keep changes sequential and verify CI before release.
