package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoTimeSyncPolicyTest {
    private fun ready(
        enabled: Boolean = true,
        alreadyAttempted: Boolean = false,
        connected: Boolean = true,
        exactWatchIdentity: Boolean = true,
        operationIdle: Boolean = true
    ) = AutoTimeSyncPolicy.shouldStart(
        enabled, alreadyAttempted, connected, exactWatchIdentity, operationIdle
    )

    @Test fun onlyExactPhysicalWatchIdentityMatches() {
        val target = mapOf(
            "Manufacturer" to "LY716", "Firmware" to "V09708",
            "Hardware" to "01", "Model" to "MI RC"
        )
        assertTrue(AutoTimeSyncPolicy.matchesExactWatchIdentity(target))
        assertFalse(AutoTimeSyncPolicy.matchesExactWatchIdentity(target + ("Firmware" to "V09709")))
        assertFalse(AutoTimeSyncPolicy.matchesExactWatchIdentity(target - "Model"))
    }

    @Test fun onlyEnabledAfterExactIdentityAndIdleConnection() {
        assertTrue(ready())
        assertFalse(ready(enabled = false))
        assertFalse(ready(connected = false))
        assertFalse(ready(exactWatchIdentity = false))
        assertFalse(ready(operationIdle = false))
    }

    @Test fun doesNotRepeatWithinOneConnection() {
        assertFalse(ready(alreadyAttempted = true))
    }
}
