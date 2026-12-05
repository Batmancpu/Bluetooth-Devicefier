package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FitProScheduleSettingRequestPolicyTest {
    private fun allowed(
        connected: Boolean = true,
        exactIdentity: Boolean = true,
        capture: Boolean = true,
        uart: Boolean = true,
        alreadySent: Boolean = false,
        idle: Boolean = true
    ) = FitProScheduleSettingRequestPolicy.shouldStart(connected, exactIdentity, capture, uart, alreadySent, idle)

    @Test fun permitsOneExplicitObservedIdleRead() = assertTrue(allowed())
    @Test fun blocksDisconnectedOrUnverifiedWatch() {
        assertFalse(allowed(connected = false))
        assertFalse(allowed(exactIdentity = false))
    }
    @Test fun requiresTemporaryObservationAndUartSubscription() {
        assertFalse(allowed(capture = false))
        assertFalse(allowed(uart = false))
    }
    @Test fun blocksRepeatedOrConcurrentRead() {
        assertFalse(allowed(alreadySent = true))
        assertFalse(allowed(idle = false))
    }
}
