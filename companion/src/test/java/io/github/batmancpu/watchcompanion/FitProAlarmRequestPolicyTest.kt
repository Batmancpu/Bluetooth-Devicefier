package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FitProAlarmRequestPolicyTest {
    private fun allowed(
        connected: Boolean = true,
        exactIdentity: Boolean = true,
        capture: Boolean = true,
        uart: Boolean = true,
        alreadySent: Boolean = false,
        idle: Boolean = true
    ) = FitProAlarmRequestPolicy.shouldStart(connected, exactIdentity, capture, uart, alreadySent, idle)

    @Test fun permitsOneVerifiedObservedIdleRead() = assertTrue(allowed())
    @Test fun blocksUnverifiedSessionOrDisconnectedWatch() {
        assertFalse(allowed(connected = false))
        assertFalse(allowed(exactIdentity = false))
    }
    @Test fun requiresExplicitCaptureAndUartSubscription() {
        assertFalse(allowed(capture = false))
        assertFalse(allowed(uart = false))
    }
    @Test fun blocksDuplicateAndConcurrentReads() {
        assertFalse(allowed(alreadySent = true))
        assertFalse(allowed(idle = false))
    }
}
