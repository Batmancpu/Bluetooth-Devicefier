# T700 Companion / brrWatch v0.4.6 — Android-only visual milestone

This update changes the Android companion presentation only. It introduces the BR Liquid theme, spring-driven floating navigation, four destinations (Watch, Health, Customize, Settings), a reusable T700 Pro Max illustration, battery and activity cards, searchable settings, persistent phone appearance and reduced-motion preferences, and six original offline wallpaper presets with the existing crop/PNG export path.

Android 12+ can sample and blur the phone navigation backdrop. Android 13+ adds bounded lens distortion with blur fallback. The appearance screen has an opt-out; older devices use lightweight glass. Exact visual parity with brrMusic, photo-matched watch geometry and physical ColorOS rendering/performance verification remain pending.

**Watch safety:** No new BLE commands, settings writes, subscriptions, permissions, firmware operations, watch-side UI or watch-face transfer. The BLE client, protocol codecs, safety gates and crop/export engine are byte-identical to the pre-overhaul baseline. Existing intentional operations retain their previous gates. Candidate health and settings data are not represented as verified measurements. Wallpaper selection and export are phone-local; watch upload remains disabled.

The release includes previously CI-tested sedentary reminder and automatic heart monitoring configuration read-only queries already present before the UI overhaul. These queries remain physically unverified and do not change device settings or start measurements. No other device capability was added in the UI work.

The existing application ID and permanent signing identity are retained. Obtainium can install this as an in-place update over the original signed release. No ads, analytics, Internet or sensitive phone permissions were added. This is an Android UI milestone, not a complete physical-device acceptance report.
