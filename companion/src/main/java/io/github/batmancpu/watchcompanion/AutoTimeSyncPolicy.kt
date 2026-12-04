package io.github.batmancpu.watchcompanion

/** Pure gate for the opt-in one-shot clock update after verified device information is read. */
internal object AutoTimeSyncPolicy {
    fun matchesExactWatchIdentity(info: Map<String, String>): Boolean =
        info["Manufacturer"] == "LY716" && info["Firmware"] == "V09708" &&
            info["Hardware"] == "01" && info["Model"] == "MI RC"

    fun shouldStart(
        enabled: Boolean,
        alreadyAttempted: Boolean,
        connected: Boolean,
        exactWatchIdentity: Boolean,
        operationIdle: Boolean
    ): Boolean = enabled && !alreadyAttempted && connected && exactWatchIdentity && operationIdle
}
