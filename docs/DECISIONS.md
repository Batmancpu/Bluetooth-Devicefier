# Decisions and rationale

This file records durable choices. Add new decisions with date, status, rationale and consequences; do not silently rewrite prior decisions.

## 2026-11-14 — Current decisions

### D-001: One comprehensive diagnostic app, not a chain of scanner apps
**Status:** Accepted  
**Decision:** Build one purpose-built Android research tool that combines discovery, safe GATT inspection, evidence capture/import and report export.  
**Rationale:** The user already used nRF Connect and wants a single, purposeful app that collects the information needed for later development.  
**Consequence:** Do not ask the user to install several unrelated utilities as the default plan. Research existing libraries and APIs for implementation, but the deliverable remains one app.

### D-002: Diagnostic app is distinct from the final companion
**Status:** Accepted  
**Decision:** The immediate deliverable is a one-time diagnostic/reverse-engineering tool. A production, always-on replacement for HiWatchPro is a later stage.  
**Rationale:** The immediate goal is to establish the exact device protocol and feature support before building the final product.  
**Consequence:** Do not prematurely implement the permanent notification service or all companion features in the diagnostic app.

### D-003: Keep the project safe by default
**Status:** Accepted  
**Decision:** Initial discovery is read-only. No firmware, OTA/DFU, bootloader, factory reset or undocumented destructive commands. Any normal application-level write, including watch-face upload, requires protocol evidence and explicit user approval.  
**Rationale:** The user explicitly does not want to brick the watch.  
**Consequence:** Unknown commands must never be sent experimentally.

### D-004: Watch-face upload is a first-class research target
**Status:** Accepted  
**Decision:** Inspect the HiWatchPro custom watch-face workflow and reverse-engineer the input format, image processing, transfer protocol, acknowledgement and constraints.  
**Rationale:** The user knows HiWatchPro can upload a watch face from a phone image and wants to improve this capability later.  
**Consequence:** Do not assume ordinary JPEG/PNG upload or guess BLE payloads. Static APK and runtime evidence are required.

### D-005: No chipset inference from multi-platform SDKs or similar UUIDs
**Status:** Accepted  
**Decision:** Yichip/Telink/Realtek/RealSil SDK strings in the APK and the vendor service UUID are research leads, not proof of the watch chipset or protocol.  
**Rationale:** HiWatchPro may support many devices. The observed UUID differs from the common Nordic UART UUID.  
**Consequence:** Only device-specific evidence may raise a candidate to verified.

### D-006: Keep the public repository free of private/proprietary evidence
**Status:** Accepted  
**Decision:** Do not commit the original proprietary APK, unredacted device address, private notification captures, secrets or credentials.  
**Rationale:** The repository is currently public. The APK is 106.66 MiB and exceeds GitHub's normal 100 MiB single-object limit; it is also a proprietary third-party binary.  
**Consequence:** Store a fingerprint and instructions in the repo. The user can supply the APK privately to an agent. Revisit LFS/private storage only after explicit visibility and rights decision.

### D-007: One main branch
**Status:** Accepted  
**Decision:** Use main as the primary branch and avoid unnecessary long-lived branches/workflows.  
**Rationale:** The user prefers a simple repository workflow.  
**Consequence:** Make small, reversible commits and preserve user changes.

### D-008: Liquid Glass is primarily a future companion UI requirement
**Status:** Accepted  
**Decision:** Use a polished phone-friendly interface for the diagnostic tool, but do not compromise its primary research function. Full iOS 27-inspired Liquid Glass refinement belongs to the future companion if pursued.  
**Rationale:** The user wants a premium interface, but the diagnostic application is a one-time tool.

### D-009: <1% battery/24 hours is a future companion target, not a diagnostic-app guarantee
**Status:** Accepted  
**Decision:** Measure rather than promise. Keep the diagnostic app session-based and avoid unnecessary background service.  
**Rationale:** The always-on companion and a one-time diagnostic utility have different lifecycle requirements.

### D-010: Runtime HCI capture is an optional evidence route, not a third-party app requirement
**Status:** Accepted  
**Decision:** If APK static analysis and direct GATT discovery do not reveal the protocol, investigate Android's built-in Bluetooth HCI snoop logging and optionally build capture import into the diagnostic tool.  
**Rationale:** One app cannot passively inspect another app's private GATT calls through ordinary Android APIs.  
**Consequence:** Be transparent about any system-level capture/export step that cannot be fully automated from a normal app.


### D-011: Use a standalone native Compose survey, no device mutations (2026-11-14)
**Status:** Accepted for the initial 0.1.0 implementation.
**Decision:** Use Kotlin + Compose with local-only session state, strict scan/discover/un-encrypted-READ BLE operations, manual device choice, optional metadata-only H4 btsnoop file summary, local image-dimension inspection, and ZIP export. Explicit opt-in is required for raw identifiers and opaque GATT values in exports. No internet permission, background service or pairing.
**Rationale:** One deterministic inspect-and-export tool minimizes unknown effects on the watch and creates actionable device evidence. More advanced protocol work requires the proprietary APK or controlled captures and must not be guessed.
**Consequence:** This version does not decode proprietary commands, inspect another app's memory/traffic automatically, subscribe to characteristics, or upload watch faces. Actual device validation remains necessary.

### D-012: Begin separate companion after sanitized physical watch report (2026-11-14)
**Status:** Accepted. **Decision:** User explicitly advanced the project to a functional companion after successful WatchProbe inspection; defer aesthetics, preserve WatchProbe as archived tool, build separate `companion` module/package without replacing it. **Consequence:** Deliver only implemented, auditable features; never assert full app parity from a GATT inventory.

### D-013: Explicit CCCD-only passive observation is permitted (2026-11-14)
**Status:** Accepted under separate opt-in. **Decision:** A user-tapped control may subscribe to exactly the observed NOTIFY characteristics using standard BLE CCCD value 01 00, without sending guessed application payloads, changing watch settings or initiating bonding. Observe only the selected watch. **Rationale:** Enables limited safe progression on unknown protocol, with no unsolicited vendor writes. **Consequence:** Log and export watch-origin responses with privacy safeguards; review any future command separately with protocol evidence, exact bytes, reversibility and failure mode.


### D-014: Retire WatchProbe from active source and build (2026-11-15)
**Status:** Accepted; directly requested by the user. **Decision:** Delete the diagnostic-only `app/` module from main, remove its APK artifact from ongoing CI, and make `companion/` the sole built Android module. Preserve past research results in sanitized documentation and original code in Git history; do not rewrite repository history. **Rationale:** The watch survey is complete and WatchProbe is not needed to run the standalone companion. **Consequence:** User can uninstall WatchProbe from their phone after keeping the report; the companion still lacks protocol evidence for proprietary functions. A new diagnostic app should not be required unless specifically justified and approved.

### D-015: Capture and validate phone events locally before forwarding them (2026-11-15)
**Status:** Accepted. **Decision:** Use opt-in Android NotificationListenerService restricted to named messaging/call packages, storing only source type, event type and timestamp (no message, sender or phone number). No data transmitted to the watch until exact proprietary command format is recovered. **Rationale:** Allows functional Android-side tests without guessing watch writes or collecting unrelated sensitive notifications. **Consequence:** System notification access + separate in-app opt-in; may be restricted by Android/ColorOS; never claim watch forwarding works from local counters.

### D-016: Watch-face preparation offline first (2026-11-15)
**Status:** Accepted. **Decision:** User-selected image can be inspected and center-crop converted into a standard PNG of user-chosen dimensions (unverified resolution); no watch-face BLE upload until the actual target format, checksums and transfer acknowledgements are confirmed. **Rationale:** Safe progression without risking watch firmware/config. **Consequence:** Preview PNG does not constitute a working watch-face transfer.

### D-017: Structured, watch-correlated feature tests without packet guessing (2026-11-15)
**Status:** Accepted. **Decision:** Provide start/end test windows for ordinary watch actions and phone notifications; correlate incoming watch-origin notifications and opt-in phone metadata. Keep private raw watch bytes off by default; all app-level writes forbidden without evidence and separate approval. **Rationale:** Enables repeatable user-directed evidence gathering while preserving watch safety. **Consequence:** Correlation alone cannot establish commands or feature parity. Future vendor writes must pass safety gates in docs/FEATURE_ROADMAP.md.

### D-018: Remove Notification Listener from sideload release (2026-11-15)
**Status:** Accepted. **Reason:** User's v0.3.0 install was blocked by Play Protect, and Google explicitly lists Notification Listener binding among sensitive permissions checked in India's enhanced fraud protection. **Decision:** v0.3.1 removes the listener component and its sensitive phone event capture; manual test windows remain without phone-side message access. We will not bypass Play Protect. Proper reviewed distribution and explicit permissions are required if real phone notification forwarding is reintroduced. This is not proof that every future sideload is accepted.

### D-019: Strict T700-only BLE selection (2026-11-15)
**Status:** Accepted. **Decision:** Filter on exact observed T700 advertised names, revalidate before connection, and require battery+both vendor services after GATT discovery; never scan/act on paired earbuds, their audio profiles or other Bluetooth connections. **Consequence:** Unknown advertisements and incompatible lookalikes are ignored; if watch advertising name/service profile changes it may be intentionally excluded until its identity is verified.

### D-020: Use the target's physical dial profile for previews (2026-12-04)
**Status:** Accepted. **Decision:** Use the owner-captured group 0x20/key 0x02 reply as the source of truth for the T700's 240×286 display, H22/LY726 identifiers, config 0 and algorithm 2. Keep the verified live metadata query optional and include parsed metadata in local diagnostics. **Rationale:** Physical response is more reliable than marketing listings or unrelated watch variants. **Consequence:** This profile determines preview crop dimensions only; it does not validate image packaging or authorize a face upload.

### D-021: Separate primary app tasks into three lightweight destinations (2026-12-04)
**Status:** Accepted. **Decision:** Organize the long companion screen into Watch, Wallpaper and Diagnostics destinations, with a persistent top-level Copy report action. Use existing Material 3 Compose components and local saved UI state; add no navigation framework, permission, service or network dependency. **Rationale:** The user needs to reach photo cropping and diagnostics directly without scrolling through connection and feature-test sections. This follows the established top-level destination pattern used by Android's open-source Now in Android sample; no sample code or assets are copied ([navigation discussion](https://github.com/android/nowinandroid/discussions/1157)). **Consequence:** Navigation is an interface-only change. The existing BLE owner, image crop/export, and raw-payload opt-in remain unchanged; CI and a manual OPPO layout check are still required.

### D-022: Automatic clock sync requires separate user opt-in (2026-12-04)
**Status:** Accepted. **Decision:** Add an off-by-default preference that sends one packed local-time command only after reading exact identity LY716/V09708/01/MI RC. Enable the known UART ACK CCCD only as needed; do not persist raw ACK bytes or retry. Preserve the existing manual one-shot. **Evidence:** The supplied HiWatch Pro APK calls its time-sync method twice after firmware identification on the accepted setup path; owner reports the manual command and ACK work on the physical T700. **Rationale:** Automatic clock correction is useful and already behavior in the reference app, while a separate explicit toggle, exact identity gate, one packet and no retry minimize unintended writes. **Consequence:** Enabling it may send immediately if the verified watch is connected, then once per future connection. It remains unverified on physical hardware until a user confirms the watch's displayed time; disabling the preference prevents future automatic writes. No other reference initialization commands are copied.


## 2026-12-04 — D-023: Keep dial-transfer encoders offline until package proof
**Status:** Accepted  
**Decision:** Implement independently testable normal data/finish frame primitives, but do not connect them to the BLE client or expose an upload action until the complete H22/LY726 package and target-specific status/completion path are established.  
**Rationale:** The physical display profile is known, while the required model font and native image conversion are missing and transfer completion has not been observed.  
**Consequence:** Synthetic encoder tests do not authorize a physical transfer. Do not add or test any guessed start packet, OTA/DFU command, arbitrary flash write, or unbounded retry.

## Daily activity read request — 2026-12-05
The group `0x15`/key `0x0D` request from HiWatch Pro 1.3.79 `getSportKeyDayGet(true)` is implemented only as a user-tapped, typed read-only operation. Require exact LY716/V09708/01/MI RC identity, a connected session, active user-enabled UART event observation, the known normal UART WRITE endpoint and an idle connection. Allow one attempt per connection, wait at most five seconds for the matching key `0x0C` summary, never retry automatically, and keep values only in memory. This narrow gate reflects that the response shape has been observed on the T700 but the request itself has not yet been physically tested. OTA, FFFF/FF22 and firmware operations remain excluded.


### D-024: Alarm protocol work is read-only until target behavior is confirmed (2026-12-05)
**Status:** Accepted. **Decision:** Implement only the exact APK-derived alarm-list query with a manual tap, exact watch identity and observation gates, one attempt per connection, bounded response parsing and transient state. Do not expose alarm create/edit/enable/disable/delete controls until both target support and every write's effect/acknowledgement are verified.
**Rationale:** HiWatch Pro uses a distinct list-read command and parser, but the target T700 has not yet produced an alarm response.
**Consequence:** Treat target alarm support and repeat-mask meaning as candidates pending owner testing; no guessed alarm writes are permitted.

### D-025: Keep raise-to-wake read separate from setting writes (2026-12-05)
**Status:** Accepted. **Decision:** Add only the original app's explicit current-state query for key 7. Require exact identity, user-enabled UART observation and an idle connection; allow one read per connection and retain results transiently. Do not expose enable/disable or schedule writes until their exact effects and acknowledgement are target-verified and separately tested.
**Rationale:** The APK distinguishes `getSetInfoByKey(7)` from the state-changing `getBrightScreenValue()` command. No key-7 response has been captured on this T700.
**Consequence:** CI-tested parsing is not physical compatibility. The user must compare the report with the watch before this can be described as supported.

### D-026: Keep Do Not Disturb inspection read-only (2026-12-05)
**Status:** Accepted. **Decision:** Implement only the APK's exact key-9 schedule read with a manual tap, exact watch identity and UART observation gates, bounded parsing, one attempt per connection and transient state. Do not expose DND writes or toggles until their effect and acknowledgement are evidenced for this target.
**Rationale:** HiWatch Pro calls `getSetInfoByKey(9)` and decodes the setting via `saveDisturbSwitch()`, but no key-9 response from this T700 has been observed.
**Consequence:** The owner may test the read without changing settings; target support remains a candidate until the decoded state matches the watch UI.


## 2026-12-05 — Owner restriction: Android-only visual overhaul
The owner explicitly limits the brrWatch redesign to the Android companion presentation layer. Do not redesign the physical watch UI, upload faces, change watch settings, introduce new device commands/read requests, subscriptions, background polling, permissions, firmware/OTA/DFU/reset or alter existing BLE safety policies as part of this work. Keep existing deliberate operations and their exact gates unchanged. Wallpaper editing, previews and PNG export are phone-local only. Health UI may present existing data with truthful confidence/missing states; no fabricated measurements. This supersedes any broader feature authorization for the redesign. No agent may treat visual changes as authorization for hardware work. Proceed sequentially on main, verify each code batch in CI, and publish only a fully verified signed Android update.


## 2026-12-05 — Four phone-only destinations
Reorganize existing actions and read results; no new watch behavior. Keep diagnostics accessible from Settings and local wallpapers under Customize. Do not enable unverified health or watch-side features.


## 2026-12-05 — Phone-only reusable watch illustration
The device frame is a local approximate rendering of the documented T700 Pro Max shape, not a firmware or installed-face view. Keep local preview/export and verified crop math separate from device operations.


## 2026-12-05 — Dashboard and health presentation
Show only actual existing connection and candidate activity values; no invented metrics or synthetic history. Quick links are navigation only.


## 2026-12-05 — Local appearance and settings
Settings navigation, search, theme and reduced motion are phone-only. Persist appearance separately from watch state; retain all device read controls and their gates.


## 2026-12-05 — Local wallpaper gallery
Original procedural presets are generated on demand at 480 × 572 and use the existing exact target crop/export pipeline. No watch transfer, new commands or external asset fetches.


## 2026-12-05 — Elastic phone interactions
Use original, dependency-free Compose spring and layer transforms with existing Material interaction semantics. Keep reduced-motion opt-out and never tie an animation to a BLE action.


## 2026-12-05 — Compatible phone backdrop
Use Compose local graphics layers and API 31+ blur with a phone-local opt-out and solid fallback. Do not upgrade the entire toolchain to port brrMusic or modify watch capabilities.


## 2026-12-05 — Bounded native phone lens
Cache the optical effect and keep Android 13+ shader displacement isolated to the navigation backdrop. Fall back to blur if shader setup fails; do not alter foreground touch geometry or device code.


## 2026-12-05 — Android UI milestone release
Publish v0.4.6 only via existing permanent-signing workflow; keep the Android-only restriction and report physical validation separately.


## 2026-12-05 — Revised owner authorization: guarded startup and evidence-first tests
Owner requests complete brrMusic UI behavior adaptation, automatic discovery/connection and existing clock synchronization at app launch, investigation of non-working read-only queries, synthetic message/call tests, and keeping media audio on earbuds. This narrowly authorizes foreground automatic connection to a recognized T700 using the existing exact-name/GATT/identity gates, existing time sync, and fixing local observation bookkeeping. No guessed packets, firmware, OTA/DFU, watch-side UI, face uploads, new setting writes, destructive actions, pairing/bonding or unrelated Bluetooth profile manipulation. Do not automatically run unverified setting/health reads. Synthetic notifications/calls remain blocked until exact encoding and safe target-compatible operation evidence are documented; no real call, notification-listener privilege or phone content capture. Media routing is Android-controlled; no forced audio policy or earbuds disconnect. Source brrMusic GUIDELINES.md and component code are the UI behavior contract; see docs/BRRMUSIC_UI_PARITY.md. Keep changes sequential and verify CI before release.


## 2026-12-05 — brrMusic presentation contract continuation
Use independent compatible header/controls and separate phone subpage state; audio routing remains system-managed. No notification or call packet without target evidence.
