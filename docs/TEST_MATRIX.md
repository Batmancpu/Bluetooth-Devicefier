# Test matrix — 2026-12-04
Latest compiled source c6c6edf723def697babac508687bb869511475b1: GitHub Actions run 47297634054 SUCCESS, debug unit test task (17 annotated tests in source), APK assembly, signature and alignment checks, metadata and artifact upload passed. Artifact 15821739063, debug only. Archive digest d2a160b10126a284e32881e88f591327e1d6dbaf7bb33296fe35f2a0152d728d (ZIP, not APK digest).
Release foundation source ef1522b8038c3920b7a0a8bddec76151f51da884: run 47296712015 SUCCESS for release tests/lint/unsigned assembly, publish skipped. Earlier run 47296338473 failed lint and was repaired. Latest runtime source still requires release-mode validation.
| Area | Automated | Actual device |
|---|---|---|
| Exact names and known service profile | Unit tests | v0.2.0 connection confirmed, latest pending |
| Standard battery/device info | Bounds and allowlist tests | v0.2.0 verified, latest pending |
| Stale scan generation/connection deadline | Unit guards | Pending |
| OTA activity excluded | Allowlist unit tests | No firmware operations performed |
| Time encoder, timezone, DST, leap years | Fixtures | Pending |
| Time ACK validation | Synthetic good/rejected/malformed fixtures | No raw ACK yet |
| GATT read/write/descriptor lifecycle | Compiles; no integration simulator yet | Pending |
| Notifications, calls, health, watch-face transfer | Not implemented | Pending |
| Permission audit | Debug compiled manifest no INTERNET/no listener | Android 15 Play Protect acceptance pending |
| Earbud isolation | Exact-name tests and source review | Actual audio playback test pending |
| Signing identity | Workflow configured, unsigned validation only | Owner backup/credentials pending |
## Minimal watch test
Keep earbuds playing; launch companion, grant Nearby Devices only, scan, select exact T700, connect, compare manufacturer/firmware/hardware/model and battery, enable temporary battery/UART subscriptions. Only if exact identity is shown and owner wants to proceed, tap Set watch time — explicit test once; compare displayed time with phone and record ACK or timeout. Do not retry repeatedly or change other settings. Test out-of-range, Bluetooth off and explicit disconnect. Never disable Play Protect; if installer blocks it report dialog. No raw private capture unless user opts in.
