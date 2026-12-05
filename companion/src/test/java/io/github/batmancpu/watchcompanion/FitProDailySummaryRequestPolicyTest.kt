package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FitProDailySummaryRequestPolicyTest {
    private fun allowed(
        connected: Boolean = true,
        exactIdentity: Boolean = true,
        eventCapture: Boolean = true,
        uart: Boolean = true,
        alreadySent: Boolean = false,
        idle: Boolean = true
    ) = FitProDailySummaryRequestPolicy.shouldStart(
        connected, exactIdentity, eventCapture, uart, alreadySent, idle
    )

    @Test fun permitsOneRequestOnVerifiedObservedIdleConnection() = assertTrue(allowed())
    @Test fun blocksWhenDisconnected() = assertFalse(allowed(connected = false))
    @Test fun blocksForUnverifiedIdentity() = assertFalse(allowed(exactIdentity = false))
    @Test fun requiresExplicitWatchEventObservation() = assertFalse(allowed(eventCapture = false))
    @Test fun requiresUartNotificationSubscription() = assertFalse(allowed(uart = false))
    @Test fun blocksSecondRequestInSameConnection() = assertFalse(allowed(alreadySent = true))
    @Test fun waitsUntilOtherGattOperationsFinish() = assertFalse(allowed(idle = false))
}
