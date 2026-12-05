package io.github.batmancpu.watchcompanion

/** Gate for one explicit, read-only sedentary-reminder query on the verified T700 session. */
internal object FitProSedentaryReminderRequestPolicy {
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
