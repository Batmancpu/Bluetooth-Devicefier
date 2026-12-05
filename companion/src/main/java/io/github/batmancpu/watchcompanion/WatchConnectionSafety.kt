package io.github.batmancpu.watchcompanion

/** Small pure guards shared by foreground BLE callbacks and unit tests. */
internal object WatchConnectionSafety {
    /** A previously verified address wins; never silently substitute another watch. */
    fun autoTarget(recognizedAddress: String?, discovered: Collection<String>): String? {
        val unique = discovered.toSet()
        return if (recognizedAddress != null) recognizedAddress.takeIf { it in unique }
        else unique.singleOrNull()
    }

    fun currentScan(active: Boolean, current: Int, callback: Int): Boolean =
        active && current == callback

    fun connectionTimedOut(current: Int, attempted: Int, state: String): Boolean =
        current == attempted && (state.startsWith("Connecting") || state == "Discovering services")
}
