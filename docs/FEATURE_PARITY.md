# Feature parity — APK inventory and current implementation, 2026-12-05
APK class/manifest presence is not proof of active watch support. Except standard battery/device identity and owner-reported manual clock sync, target support and acknowledgement remain unverified. Automatic clock sync below is newly implemented behind explicit opt-in; its device behavior awaits testing.
| Feature | APK evidence | Target / implementation / tests |
|---|---|---|
| Discovery, connection | BleManager, BluetoothLeService, BaseLeService | Implemented; physical connection confirmed in owner reports; reconnection matrix pending |
| Battery, identity | Profile standard 180F/180A | Implemented; physically read in owner reports |
| Time/date | SDKCmdMannager.synchronTime / SendData; BaseLeService connection setup | Manual sync is owner-reported physically working. Optional automatic sync now sends one exact-profile update after identity reads; off by default, no retry, unit-tested gate; automatic device validation pending |
| Notifications, WhatsApp/SMS | NotifyService, MessageSettingActivity, getSendPushRemindValue | Android opt-in permission and target encoding pending; no forwarding |
| Incoming call | getSetCallRemindValue | Call detection consent, target callback pending |
| Contacts | SynContractsActivity, getSynContractValue | Target unknown; permission not requested |
| Faces | WatchThemeHelper, two dial UI families, SendData dial methods | Interactive crop preview and PNG export implemented; physical screen 240×286, H22/LY726, config 0/algorithm 2 verified; upload remains blocked by missing target font/package and physical completion evidence |
| Brightness/raise-to-wake | BrightScreenActivity.onResume uses `getSetInfoByKey(7)`; read response handled by `saveBrightScreen` | One-tap read-only current-state query and strict decoder implemented; Actions run 47485538781 passed. No toggle/write path. Physical target response and schedule comparison pending |
| Do Not Disturb | SDKCmdMannager.getDistuModeInfo, DisturbSwitchActivity, key 9 response decoder | One-tap, read-only enabled/time schedule query with strict decoder and key-specific response matching; no toggle/write; target response pending |
| Sedentary reminder | SDKCmdMannager.getLongSitWarnInfo → SendData.getSetInfoByKey(3); BaseReceiveData.SetInfoByKey → saveLongSit | One-tap read-only key-3 query and strict eight-byte response parser implemented; run 47490306911 passed (84 tests). Exact target response and field meaning remain unverified; raw repeat mask is not interpreted. Setter group 0x12/key 5 is not implemented |
| Alarms | AlarmActivity calls `getDeviceSetInfo(1)` for list reads; `getSetAlarmValue` writes alarm configuration | One-tap read-only list query and bounded decoder implemented; Actions run 47483383907 passed. Target response and repeat-mask semantics unverified. Create/edit/toggle/delete remain unavailable |
| Steps / daily summary | `SendData.getSportKeyDayGet(true)`; `BaseReceiveData` group `0x15`, key `0x0C` | Exact one-tap read request and strict response decoder implemented with synthetic tests; target response shape observed during fitness-screen use, but the request/decoded values need one physical comparison; result is transient, no history sync |
| Automatic heart-rate monitoring settings | SDKCmdMannager.getHearRateAutoMeInfo → key 8; BaseReceiveData.saveHeartAuto | Read-only key-8 configuration query with strict decoder implemented; run 47491006726 passed (92 tests). This reads schedule/config only, does not start a sensor measurement; target values remain unverified. Frequency unit unknown; setter is not implemented |
| Heart-rate spot measurement / sleep history | HeartAutoActivity, MoreSleepActivity | Candidate only; no confirmed target decoder or implementation |
| SpO2/blood pressure/ECG | SpoMeasureActivity, BloodMeasureActivity, ECGMeasureActivity | Target support unknown; no medical claims |
| Fitness/history/goals | SportHistoryActivity, getSetStepValue, getSetSportTimeValue | Target data format unknown |
| Find watch/camera/media | getSetFindMeValue, getSetCaremaValue, BaseReceiveData.DeviceControlApp | Candidate only |
| Language/weather | getSetLanguage, getWeatherInfoValue | Candidate only; weather input source not chosen |
| Accounts, payments, social, cloud maps, voice chat | RegisterActivity, PayQrcodeActivity, SportMapActivity, SpeakUserListActivity | Excluded unless genuine owner-approved feature |
| OTA/reset | multiple OTA screens and SDKs | Prohibited |

Current status labels: connection/battery/device info have owner-supplied physical evidence; manual time sync is owner-reported physically working; automatic time sync still needs physical validation; the crop editor and protocol parsers are offline-tested; daily activity, alarm-list, raise-to-wake, Do Not Disturb and sedentary reminder reads are user-initiated candidates without end-to-end target validation; face upload, notifications/calls to watch, setting writes, other health sensors and health history are not implemented. Do not treat APK support or CI fixtures as target confirmation.


### 2026-12-04 — physical time sync and offline face editor
Owner reports time sync works on T700Pro Max; screenshot shows connected LY716/V09708/01/MI RC, battery 70%, ACK received, 14 UART events. Owner photos establish rounded-rectangle watch shape, not pixel resolution. ZIP link was a filename presented as HTTPS and no actual ZIP attachment was retrievable; screenshot evidence only. Fix bounds-only image decoder false failure, bounded orientation-aware decode on API 28+, gesture/slider crop preview and matching local PNG export, temporary vector app icon, copyable privacy-aware diagnostic JSON, dynamic actual version and accurate time status. Retail listings suggest 240x285 but other variants 240x286/296; use 240x285 labeled preview estimate only. Original APK's read-only dial-info query (group 0x20 key 0x02) is identified but not enabled yet; exact device reply/framing needs validation. No new BLE commands, firmware writes, OTA, face upload, or permissions. First signed v0.4.1/code6 candidate. CI and publication pending.


### 2026-12-04 — dial transfer status update
Normal dial data/finish framing now has offline typed encoder coverage pending the matching CI run. This is **IMPLEMENTED — OFFLINE/CI TESTED** only after that run passes; it does not add a transfer feature. Face upload remains **BLOCKED BY SPECIFIC EVIDENCE**: no H22/LY726 font/template, JNI converter output format, validated response parser or physical completion evidence.


### 2026-12-04 — config-specific offline frame limit
The data-frame encoder now enforces the 120- or 200-byte maximum selected by the config byte, with exact boundary tests. This improves the offline protocol primitive only; custom-face transfer remains unavailable and physically unverified.


### 2026-12-04 — crop target regression
The wallpaper crop regression suite now checks the physically reported 240×286 fallback rather than 240×285. This is an offline test update; it does not change or validate BLE transfer. Actual phone UI behavior remains pending device use.
