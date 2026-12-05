# Test matrix — 2026-12-05
## Current checkpoint
Latest signed release is v0.4.5/code 10 from source `c11c9a647c59487bf78900e374e5d432836b28bb`. Android run `47488588748` and signed release run `47488588873` passed; the release CI executed 76 annotated JUnit methods plus lint/build and signing, alignment, package/version, permission, and checksum checks. The direct APK is 6,568,246 bytes with SHA-256 `39e18650bca72987743cc98e5a0dd258736da718ccb8bd143e8f10af914f66e6`; certificate SHA-256 remains `d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153`. Release: https://github.com/Batmancpu/brrWatch/releases/tag/v0.4.5. Debug artifact `T700-Companion-v0.4.5-debug-APK` matches module version. DND, daily-summary, alarm-list and raise-to-wake target responses/values remain unverified.

The sedentary-reminder read batch adds eight annotated codec/policy tests; source `e9a4a131c459182afb7707707175fdeb0676cf0b` passed Android run `47490306911`, bringing the total to 84 annotated JUnit methods. Debug APK artifact `T700-Companion-v0.4.5-debug-APK` uploaded. Target response comparison remains pending. The reference query is read-only key 3; no reminder-setting write is included.

The key-8 automatic heart-monitoring configuration query adds eight annotated tests. Source `9e36a97f906370467d86feedff27ae529b8c2b08` passed Android run `47491006726`; the suite now has 92 annotated JUnit methods. Debug artifact `T700-Companion-v0.4.5-debug-APK` (ID `15919694862`) uploaded. Physical response comparison remains pending; the read does not start a measurement.

Latest compiled source c6c6edf723def697babac508687bb869511475b1: GitHub Actions run 47297634054 SUCCESS, debug unit test task (17 annotated tests in source), APK assembly, signature and alignment checks, metadata and artifact upload passed. Artifact 15821739063, debug only. Archive digest d2a160b10126a284e32881e88f591327e1d6dbaf7bb33296fe35f2a0152d728d (ZIP, not APK digest).
Release foundation source ef1522b8038c3920b7a0a8bddec76151f51da884: run 47296712015 SUCCESS for release tests/lint/unsigned assembly, publish skipped. Earlier run 47296338473 failed lint and was repaired. Latest runtime source still requires release-mode validation.
| Area | Automated | Actual device |
|---|---|---|
| Exact names and known service profile | Unit tests | v0.2.0 connection confirmed, latest pending |
| Standard battery/device info | Bounds and allowlist tests | v0.2.0 verified, latest pending |
| Stale scan generation/connection deadline | Unit guards | Pending |
| OTA activity excluded | Allowlist unit tests | No firmware operations performed |
| Time encoder, timezone, DST, leap years | Fixtures | Pending |
| Time ACK validation | Synthetic good/rejected/malformed fixtures | Owner reports successful time sync/ACK; raw ACK fixture not supplied |
| Automatic time-sync gate | Pure tests for preference, exact identity, connection, idle state and one attempt per connection; Actions pending | Automatic sync not physically tested; manual sync is owner-reported successful |
| T700 display profile parser | Physical split response fixture: 240×286, H22/LY726, config 0, algorithm 2 | User-provided response; offline unit test |
| Crop target dimensions | Exact physical 240×286 fallback plus live query dimensions | Offline test; actual photo UI interaction pending |
| Daily activity summary | Exact request vector, seven request-policy cases, six synthetic response decoder cases; Actions run 47482039754 passed | Target response shape observed during fitness-screen use; request and decoded values need physical comparison. One manual request per connection, transient result, no history sync |
| Alarm-list read | Exact APK request vector, bounded 5-byte-record decoder, impossible-date and leap-year coverage, 4 policy tests and 7 decoder tests; Actions run 47483802619 passed | No target alarm-list request/response observed. One explicit read per connection; create/edit/delete unavailable; repeat mask semantics pending |
| Raise-to-wake settings read | Exact APK request `CD00051A01070000`, strict five-byte settings decoder, fragment reassembly, 4 policy tests and 6 codec tests; Actions run 47485538781 passed | No key-7 response observed from T700; compare enabled state and schedule against watch. Read-only, no toggle/write |
| Do Not Disturb settings read | Exact APK request `CD00051A01090000`; strict key-aware five-byte schedule decoder; key isolation, fragmentation and bounds tests; run 47487648171 passed (76 tests) | No key-9 response observed from T700; compare enabled state and schedule against watch. Read-only, no toggle/write |
| Sedentary reminder settings read | Exact APK key-3 request vector; strict eight-byte decoder, fragment reassembly, field-bound checks and one-read policy; 8 new annotated tests, run 47490306911 passed (84 total) | No key-3 response observed from T700. One explicit read per connection; interval units and repeat-mask semantics remain unknown; no write |
| Automatic heart-rate monitoring settings | Exact key-8 request vector; strict eight-byte decoder, reassembly, switch/time bounds and one-read policy; 8 new tests, run 47491006726 passed (92 total) | Target reply not observed. Read configuration only; frequency unit unknown; spot measurement and setting writes are not included |
| Watch/Wallpaper/Diagnostics navigation and header report copy | Debug Actions run 47356949220 passed; no Compose UI harness | OPPO screen-size, bottom-nav, rotation and picker-return checks pending |
| GATT read/write/descriptor lifecycle | Compiles; no integration simulator yet | Pending |
| Notifications, calls, health, watch-face transfer | Not implemented | Pending |
| Permission audit | Debug compiled manifest no INTERNET/no listener | Android 15 Play Protect acceptance pending |
| Earbud isolation | Exact-name tests and source review | Actual audio playback test pending |
| Signing identity | Permanent certificate pinned; signed v0.4.2 verified | Owner confirmed private backup |
## Minimal watch test
Keep earbuds playing; launch companion, grant Nearby Devices only, scan, select exact T700, connect, and compare manufacturer/firmware/hardware/model and battery. With automatic time sync OFF, the manual one-shot remains available after UART observation. To validate DND or sedentary reminder, enable temporary UART observation, tap the relevant **Read … once** button, compare the displayed state with the watch, and stop if the read times out or values differ. These are read-only queries; no setting is changed. Keep candidate reads to one tap each per connection, then disconnect. Raw capture remains optional. Never disable Play Protect.


### Verified first production release — v0.4.0
Source e54097139aa497f1be546a3b77b32ddba159ec32; debug run 47299335984 and signed release run 47299335977 both SUCCESS. Release tests, lint, assembly, signature, alignment, package/version and pinned fingerprint checks passed. Publish job 144927522418 succeeded. Public non-draft non-prerelease v0.4.0 points to exact source; versionCode 5, APK 6519038 bytes, SHA256 69326fa60cca8da9e7296d3a7b3111d0fae7e5911a4830a47fbf4ed932376783, certificate SHA256 d0a899f5b7e0cc246f1fdb50112b1e1e2e34a28ac5a032b68323e555b25e1153. Release https://github.com/Batmancpu/Bluetooth-Devicefier/releases/tag/v0.4.0. Owner confirmed private backup and configured credentials. No secret values committed. Hardware time sync and full feature parity are not yet verified; next step is physical explicit time test, then other protocol groups. Existing debug installation may need uninstall before production install.


### 2026-12-04 — physical time sync and offline face editor
Owner reports time sync works on T700Pro Max; screenshot shows connected LY716/V09708/01/MI RC, battery 70%, ACK received, 14 UART events. Owner photos establish rounded-rectangle watch shape, not pixel resolution. ZIP link was a filename presented as HTTPS and no actual ZIP attachment was retrievable; screenshot evidence only. Fix bounds-only image decoder false failure, bounded orientation-aware decode on API 28+, gesture/slider crop preview and matching local PNG export, temporary vector app icon, copyable privacy-aware diagnostic JSON, dynamic actual version and accurate time status. Retail listings suggest 240x285 but other variants 240x286/296; use 240x285 labeled preview estimate only. Original APK's read-only dial-info query (group 0x20 key 0x02) is identified but not enabled yet; exact device reply/framing needs validation. No new BLE commands, firmware writes, OTA, face upload, or permissions. First signed v0.4.1/code6 candidate. CI and publication pending.


### v0.4.1 verified, v0.4.2 display metadata candidate
v0.4.1 released from 79572498835f51f8b488f95d7800f3afe65e0947, debug 47304496269 and signed 47304496277 passed; APK SHA256 0c61ea6621d899c6cdf8a75fae6b535c49e8844b0fc15409eb207cae8be652f5, permanent certificate unchanged. v0.4.2 adds explicit identity-gated read-only dial-info query CD00052001020000; reference SendData.getDialClockInfo/getReadDialValue/getNoValueProtocol and BaseReceiveData.setDialUpdateInfo/parseDialInfo prove normal display query, big-endian dimensions at payload bytes 2..5 (NumberUtils.bytesToShort). No paired/firmware/update commands, no response write, no retries. Strict matching frame and bounded reassembly/metadata length checks; only dimensions in accepted 64..640 range affect local crop, no upload. Test fixtures synthetic; device-specific reply pending. User can tap Read watch display dimensions after connecting/subscribing, then copy diagnostics. CI/publication pending.


### v0.4.2 verified publication
Source 42b28c1fa21d25b1b0c38d0e7fd336116cb7f824; debug run 47305100695 and signed run 47305100882 both SUCCESS. Publish job 144947100793 passed permanent certificate verification/package version 7, public nonprerelease v0.4.2; APK 6535478 bytes, SHA256 99340855b1532f08513c5bf24aa079df054109cd2a5af3fbdcb467d81555c124. 22 annotated test cases; release lint passed. Physical display metadata response and real photo picker/crop validation pending. Owner should connect, opt in to UART observation, request display dimensions once, test photo selection/crop, copy diagnostics and paste privately. No firmware or face upload. https://github.com/Batmancpu/Bluetooth-Devicefier/releases/tag/v0.4.2


### 2026-12-04 — offline dial transfer encoder batch
Added synthetic coverage for config-bit chunk selection, one-based sequence, big-endian additive checksums, finish length/sum fields and invalid bounds. No BLE execution path exists. CI result is pending; do not count this batch as compiled until its matching Actions run succeeds. Physical transfer remains untested and disabled.


### 2026-12-04 — config-specific frame bounds correction
The prior offline frame batch passed Actions run `47375243757`. The current correction adds accepted/rejected boundary cases for config-selected chunk sizes; its build and tests are pending. No BLE or physical transfer test is appropriate until the target package/status path is confirmed.


### 2026-12-04 — physical crop target
The crop geometry tests now use the watch-reported 240×286 profile and cover the exact fallback rectangle. Current annotated JUnit total after this addition: 37. Matching Actions run is pending; no physical app interaction was performed.


### 2026-12-04 — synthetic display protocol fixture
The parser's public unit test now generates a synthetic frame instead of embedding the owner's raw watch notifications. It continues to cover the split boundary, command identity, dimensions and malformed lengths/models. Current total remains 37 annotated JUnit tests. CI is pending; no hardware operation was performed.
