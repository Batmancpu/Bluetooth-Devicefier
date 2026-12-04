# Feature parity — initial APK evidence inventory, 2026-12-04
APK class/manifest presence is not proof of active watch support. Except standard battery/device identity, target support and acknowledgement remain unverified. No new runtime features shipped in this research batch.
| Feature | APK evidence | Target / implementation / tests |
|---|---|---|
| Discovery, connection | BleManager, BluetoothLeService, BaseLeService | Prior v0.2 physical success; v0.3.1 CI only |
| Battery, identity | Profile standard 180F/180A | Prior physical success; implemented |
| Time/date | SDKCmdMannager.synchronTime / SendData | Explicit single-write test implemented and CI tested; target ACK/display verification pending |
| Notifications, WhatsApp/SMS | NotifyService, MessageSettingActivity, getSendPushRemindValue | Android opt-in permission and target encoding pending; no forwarding |
| Incoming call | getSetCallRemindValue | Call detection consent, target callback pending |
| Contacts | SynContractsActivity, getSynContractValue | Target unknown; permission not requested |
| Faces | WatchThemeHelper, two dial UI families, SendData dial methods | PNG preview only; package/transfer unknown |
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
