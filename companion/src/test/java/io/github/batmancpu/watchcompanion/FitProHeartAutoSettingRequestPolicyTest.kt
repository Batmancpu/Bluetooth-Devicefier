package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FitProHeartAutoSettingRequestPolicyTest {
    private fun allowed(
        connected: Boolean = true,
        identity: Boolean = true,
        capture: Boolean = true,
        subscribed: Boolean = true,
        attempted: Boolean = false,
        idle: Boolean = true
    ) = FitProHeartAutoSettingRequestPolicy.shouldStart(connected, identity, capture, subscribed, attempted, idle)

    @Test fun allowsOneReadOnVerifiedObservedIdleSession() {
        assertTrue(allowed())
    }

    @Test fun blocksMissingConnectionIdentityObservationOrIdleState() {
        assertFalse(allowed(connected = false))
        assertFalse(allowed(identity = false))
        assertFalse(allowed(capture = false))
        assertFalse(allowed(subscribed = false))
        assertFalse(allowed(idle = false))
    }

    @Test fun blocksSecondAttemptInTheSameConnection() {
        assertFalse(allowed(attempted = true))
    }
}
