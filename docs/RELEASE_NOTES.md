# T700 Companion / brrWatch v0.4.7

- Foreground automatic discovery on a fresh app launch. On first use, connect only after the bounded scan identifies a single exact-name candidate. Later launches reconnect immediately to the locally recognized watch when found; no automatic fallback to another device, no background retries.
- Existing automatic time sync defaults on for new preferences. Previous explicit opt-outs are honored. Standard device and battery reads, exact identity verification, one-shot clock write and acknowledgement gates are unchanged.
- Repair event observation when the clock sync has already subscribed to the known UART channel. This can unblock existing read-only queries after explicitly enabling observation; actual V09708 behavior still needs physical verification.
- Continue brrMusic's Android UI behavior contract: floating glass header/back/report controls, icon settings rows, saved per-subpage scroll state, glass switches, segmented phone theme selector, crop readouts and refined glass rims. Exact brrMusic visual parity is still incomplete.
- Add Media playback settings guidance and a shortcut to Android Bluetooth settings. No automatic audio routing or Bluetooth profile changes.

No new device command encoding, setting-write capability, notification/call transmission, firmware changes, face uploads or permissions. Existing user-directed read-only candidates remain physically unverified. Synthetic notification/call transmission awaits target-compatible evidence. No real phone messages or calls are captured. Existing signing identity and package are preserved; update through Obtainium.

Actual physical watch behavior, Android rendering and performance have not been tested by the agent.
