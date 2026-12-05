package io.github.batmancpu.watchcompanion

/** Gate for one explicit, read-only raise-to-wake schedule query. */
internal object FitProWakeSettingRequestPolicy {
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
