package io.github.batmancpu.watchcompanion

/** Gate for one explicit, read-only alarm-list query on the verified T700 session. */
internal object FitProAlarmRequestPolicy {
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
