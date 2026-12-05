package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FitProSedentaryReminderRequestPolicyTest {
    private fun allowed(
        connected: Boolean = true,
        identity: Boolean = true,
        capture: Boolean = true,
        subscribed: Boolean = true,
        attempted: Boolean = false,
        idle: Boolean = true
    ) = FitProSedentaryReminderRequestPolicy.shouldStart(
        connected, identity, capture, subscribed, attempted, idle
    )

    @Test fun allowsSingleReadOnVerifiedObservedIdleConnection() {
        assertTrue(allowed())
    }

    @Test fun rejectsDisconnectedUnverifiedUnobservedOrBusySession() {
        assertFalse(allowed(connected = false))
        assertFalse(allowed(identity = false))
        assertFalse(allowed(capture = false))
        assertFalse(allowed(subscribed = false))
        assertFalse(allowed(idle = false))
    }

    @Test fun rejectsRepeatAttemptOnSameConnection() {
        assertFalse(allowed(attempted = true))
    }
}
