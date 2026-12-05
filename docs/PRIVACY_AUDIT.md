# Privacy audit — initial reference APK static findings
Parsed manifest: 240 activities (133 explicit exported true), 30 services (14), 14 receivers (6), 19 providers (1). Explicit counts are not effective Android export resolution. Application declares persistent, largeHeap, allowBackup, cleartext, legacy external storage. Reference requests INTERNET, AD_ID, attribution/topics, install referrer, SMS, contacts, call log, phone state, fine/coarse location, background-service types, storage, camera, wake lock, ignore battery optimization, Bluetooth privileges among others. Presence is not proof of actual collection.
| Component | Classification / decision |
|---|---|
| Yandex ads, Facebook Audience Network, Vungle, Bigo, AppLovin, MBridge | Tracking/advertising; manifest init providers/services; exclude |
| AppMetrica | Analytics service/provider; exclude |
| Firebase | Initializer and component discovery; exact enabled modules not established; exclude absent necessity |
| JWebSocketClientService, UploadDataService | Network/cloud candidates; runtime data flows not yet traced; exclude |
| Baidu location, sport location foreground service | Optional phone route tracking; exclude for watch-only baseline |
| WorkManager services/receivers | General scheduler, not inherently tracking; do not import |
| LeService/BluetoothLeService | Essential BLE behavior reference; use independent transport |
| NotifyService | Optional user-authorized notification source; legitimate consent required |
| OTA SDKs | Unnecessary/prohibited; exclude |
| WatchThemeHelper / dial conversion | Useful offline candidate; independently derive format before implementation |
Current companion manifest (v0.4.4 and this source batch): legacy Bluetooth and coarse/fine location permissions are capped at API 30 for older Android; Android 31+ uses Nearby Devices with `neverForLocation`. The app does not collect location. There is no INTERNET permission, notification listener, contacts/SMS/call log, analytics dependency, exported service or provider. Compose/AndroidX/JUnit are the only direct Gradle dependencies. No advertising or analytics components were imported into the companion; there were no additional privacy components to remove in the current source. The signed release workflow checks the compiled manifest for prohibited permissions. Network behavior and Play Protect acceptance remain separate validation concerns.

The Watch/Wallpaper/Diagnostics screen organization and header `Copy report` action add no permission, background component, SDK, network access or Bluetooth operation. Copying is still a user tap; raw watch payloads remain excluded unless the user enables the existing private-data checkbox.

The optional automatic clock sync adds one local SharedPreferences boolean (`auto_time_sync`), disabled by default. When enabled, the app waits for an exact LY716/V09708/01/MI RC identity, enables only the known UART notify CCCD to receive the time ACK, and sends one typed clock packet. It does not retain the internal ACK payload in event diagnostics unless the user separately starts watch-event capture. No new Android permission, Internet access, account, service, or background task is added. The UART subscription remains active until the user disconnects; later notification callbacks are ignored unless event capture is separately enabled.


## 2026-12-04 — protocol fixture minimization
A review found raw owner-supplied watch display-notification bytes in one public parser test and the protocol note. The current tree replaces that test input with a generated synthetic frame and documents only the parsed 240×286/H22/LY726/config 0/algorithm 2 profile. The exact bytes are removed from current files. Historical Git objects remain because project policy prohibits history rewriting; the prior fixture did not contain a Bluetooth address, message text, credentials or other-device traffic.

## 2026-12-04 — transient activity summary
When the user enables the existing temporary watch-event observation, a strict decoder may render the latest matching steps/distance/calories event from the selected T700's UART notification characteristic. The user may also tap one exact, read-only daily-summary request per connection. The decoded summary is held only in the current in-memory `WatchState` and cleared on disconnect. It is not added to logs, diagnostic JSON/ZIP, preferences, files, or network requests. Diagnostics may include only whether the request was attempted, its pending/result state, and an explicit `activity_summary_values_included: false` marker. Invalid or unrelated notifications do not mutate the summary. The existing optional raw-event export remains a separate explicit control and can include watch-origin bytes; the new decoded values are not exported by that control.


## 2026-12-05 — transient alarm-list candidate
The new alarm feature sends one explicit, target-identity-gated list-read packet only after the user has enabled UART event observation. It does not create, edit, enable, disable, or delete alarms. Decoded records remain in memory until disconnect and are excluded from diagnostic reports and application logs; report fields expose only attempted/pending/result status and `alarm_records_included: false`. As with other watch events, a separately enabled raw-event export can include the notification bytes, so raw export remains opt-in. No additional permission, storage, network, service, or SDK is added.

## 2026-12-05 — transient raise-to-wake setting read
The new raise-to-wake feature is a user-tapped setting query with exact device/connection/observation gates. Its decoded enabled/schedule values remain only in connection memory and are excluded from diagnostics and logs. It does not alter the watch setting and adds no permission, storage, network, background service, or SDK.

## 2026-12-05 — transient Do Not Disturb setting read
The DND operation is one explicit read-only query after exact-device and user-enabled observation gates. Its enabled state and time window are held only in connection memory, omitted from diagnostics and logs, and cleared on disconnect. Diagnostics include attempt/pending/result only and `do_not_disturb_values_included: false`. No DND write, extra permission, storage, network, background service, or SDK is added.

## 2026-12-05 — transient sedentary reminder settings read
The one-tap query is read-only and requires exact-device identity plus user-enabled temporary UART observation. Parsed reminder values remain in connection memory only and are cleared on disconnect; diagnostics contain request attempt/pending/result status and explicitly report `sedentary_reminder_values_included: false`. No setting write, extra permission, persistent health/reminder storage, network, background service, or SDK is added.

## 2026-12-05 — transient heart-rate monitoring configuration read
The one-tap query reads monitoring configuration only; it does not start a sensor measurement or enable/disable the setting. Values remain in connection memory only, are cleared on disconnect and are omitted from diagnostics (`heart_auto_settings_values_included: false`). No sensor history, measurement values, new permission, storage, network, service or SDK is added.
