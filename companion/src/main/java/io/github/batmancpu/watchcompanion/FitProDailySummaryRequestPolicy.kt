package io.github.batmancpu.watchcompanion

/** Gate for the user-initiated, one-request-per-connection daily summary read. */
internal object FitProDailySummaryRequestPolicy {
    fun shouldStart(
        connected: Boolean,
        exactWatchIdentity: Boolean,
        eventCaptureEnabled: Boolean,
        uartSubscribed: Boolean,
        alreadySent: Boolean,
        operationIdle: Boolean
    ): Boolean = connected && exactWatchIdentity && eventCaptureEnabled && uartSubscribed &&
        !alreadySent && operationIdle
}
