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
Current companion manifest (v0.3.1): legacy Bluetooth/location maxSDK30, modern scan/connect with neverForLocation; no INTERNET, notification listener, contacts/SMS/call log, analytics dependency, exported service or provider. Compose/AndroidX/JUnit only in direct Gradle dependencies. No components removed in this research batch: these were never imported. Transitive merged-manifest audit and actual network behavior verification remain release gates.
