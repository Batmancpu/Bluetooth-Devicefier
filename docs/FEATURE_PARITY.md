# Feature parity — APK inventory and current implementation, 2026-12-04
APK class/manifest presence is not proof of active watch support. Except standard battery/device identity, target support and acknowledgement remain unverified. No new runtime features shipped in this research batch.
| Feature | APK evidence | Target / implementation / tests |
|---|---|---|
| Discovery, connection | BleManager, BluetoothLeService, BaseLeService | Implemented; physical connection confirmed in owner reports; reconnection matrix pending |
| Battery, identity | Profile standard 180F/180A | Implemented; physically read in owner reports |
| Time/date | SDKCmdMannager.synchronTime / SendData | Implemented; user reports successful physical sync; no automatic retry |
| Notifications, WhatsApp/SMS | NotifyService, MessageSettingActivity, getSendPushRemindValue | Android opt-in permission and target encoding pending; no forwarding |
| Incoming call | getSetCallRemindValue | Call detection consent, target callback pending |
| Contacts | SynContractsActivity, getSynContractValue | Target unknown; permission not requested |
| Faces | WatchThemeHelper, two dial UI families, SendData dial methods | Interactive crop preview and PNG export implemented; physical screen 240×286, H22/LY726, config 0/algorithm 2 verified; upload remains blocked by missing target font/package and physical completion evidence |
| Brightness/raise-to-wake | BrightScreenActivity, getBrightScreenValue | Target semantics unknown |
| DND/sedentary | DisturbSwitchActivity, LongsitWarnActivity | Candidate only; not implemented |
| Alarms | AlarmActivity, getSetAlarmValue | Candidate only |
| Heart/sleep/steps | HeartAutoActivity, MoreSleepActivity, StepNumberMoreActivity | Candidate only |
| SpO2/blood pressure/ECG | SpoMeasureActivity, BloodMeasureActivity, ECGMeasureActivity | Target support unknown; no medical claims |
| Fitness/history/goals | SportHistoryActivity, getSetStepValue, getSetSportTimeValue | Target data format unknown |
| Find watch/camera/media | getSetFindMeValue, getSetCaremaValue, BaseReceiveData.DeviceControlApp | Candidate only |
| Language/weather | getSetLanguage, getWeatherInfoValue | Candidate only; weather input source not chosen |
| Accounts, payments, social, cloud maps, voice chat | RegisterActivity, PayQrcodeActivity, SportMapActivity, SpeakUserListActivity | Excluded unless genuine owner-approved feature |
| OTA/reset | multiple OTA screens and SDKs | Prohibited |

Current status labels: connection/battery/device info have owner-supplied physical evidence; time sync is owner-reported physically working; the crop editor and protocol parser are CI/offline tested only; face upload, notifications/calls to watch, settings, health data and history are not implemented. Physical preview-app interaction itself has not been attested in the latest diagnostic report.


### 2026-12-04 — physical time sync and offline face editor
Owner reports time sync works on T700Pro Max; screenshot shows connected LY716/V09708/01/MI RC, battery 70%, ACK received, 14 UART events. Owner photos establish rounded-rectangle watch shape, not pixel resolution. ZIP link was a filename presented as HTTPS and no actual ZIP attachment was retrievable; screenshot evidence only. Fix bounds-only image decoder false failure, bounded orientation-aware decode on API 28+, gesture/slider crop preview and matching local PNG export, temporary vector app icon, copyable privacy-aware diagnostic JSON, dynamic actual version and accurate time status. Retail listings suggest 240x285 but other variants 240x286/296; use 240x285 labeled preview estimate only. Original APK's read-only dial-info query (group 0x20 key 0x02) is identified but not enabled yet; exact device reply/framing needs validation. No new BLE commands, firmware writes, OTA, face upload, or permissions. First signed v0.4.1/code6 candidate. CI and publication pending.
