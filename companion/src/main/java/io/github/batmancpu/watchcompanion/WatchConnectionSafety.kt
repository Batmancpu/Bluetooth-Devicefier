package io.github.batmancpu.watchcompanion

/** Small pure guards shared by foreground BLE callbacks and unit tests. */
internal object WatchConnectionSafety {
    fun currentScan(active: Boolean, current: Int, callback: Int): Boolean =
        active && current == callback

    fun connectionTimedOut(current: Int, attempted: Int, state: String): Boolean =
        current == attempted && (state.startsWith("Connecting") || state == "Discovering services")
}
