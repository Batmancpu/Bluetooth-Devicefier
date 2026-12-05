# T700 Companion v0.4.4

Adds a one-tap, read-only query for the watch's raise-to-wake enabled state and schedule. The command was traced to HiWatch Pro and its encoder/decoder passed CI tests, but this exact T700 has not yet returned a response. Compare the result with the watch before treating it as supported. The app does not toggle or change the setting.

Also retains one-shot, read-only daily activity and alarm-list queries. These are CI-tested candidates and have not been compared with values shown on this physical watch. Alarm repeat codes remain uninterpreted. Alarm creation, editing, enabling, disabling and deletion are unavailable.

The alarm decoder rejects impossible calendar dates. Existing features include owner-reported working manual time sync, interactive 240×286 wallpaper crop preview, local PNG export, temporary app icon and one-tap privacy-aware diagnostics. The image is not packaged or sent as a watch face: model font/template and complete physical transfer evidence are still missing.

No ads, analytics, telemetry, Internet permission, notification listener, firmware/OTA/DFU, reset or destructive watch commands were added. This APK keeps the existing application ID and permanent signing certificate. Update through Obtainium from the GitHub Release. If upgrading from a differently signed debug APK, uninstall it first; this removes local app data.
