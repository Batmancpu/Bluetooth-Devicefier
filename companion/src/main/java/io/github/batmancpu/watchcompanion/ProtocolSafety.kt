package io.github.batmancpu.watchcompanion

/** Watch UUID allowlists. Each proprietary write requires its own typed, evidence-backed feature command. */
object ProtocolSafety {
    const val BATTERY_SERVICE = "0000180f-0000-1000-8000-00805f9b34fb"
    const val BATTERY_LEVEL = "00002a19-0000-1000-8000-00805f9b34fb"
    const val INFO_SERVICE = "0000180a-0000-1000-8000-00805f9b34fb"
    const val VENDOR_UART_SERVICE = "6e400001-b5a3-f393-e0a9-e50e24dcca9d"
    const val VENDOR_UART_WRITE = "6e400002-b5a3-f393-e0a9-e50e24dcca9d"
    const val VENDOR_UART_NOTIFY = "6e400003-b5a3-f393-e0a9-e50e24dcca9d"
    const val OTHER_VENDOR_SERVICE = "0000ffff-0000-1000-8000-00805f9b34fb"
    const val OTHER_VENDOR_NOTIFY = "0000ff11-0000-1000-8000-00805f9b34fb"
    const val CCCD = "00002902-0000-1000-8000-00805f9b34fb"

    /** Observation allowlist only; payload writes are checked by typed feature commands. */
    fun canObserve(serviceUuid: String, characteristicUuid: String): Boolean {
        val pair = serviceUuid.lowercase() to characteristicUuid.lowercase()
        return pair in setOf(
            BATTERY_SERVICE to BATTERY_LEVEL,
            VENDOR_UART_SERVICE to VENDOR_UART_NOTIFY
        )
    }

    /** Exact normal UART write endpoint observed on this watch, never the FFFF/FF22 OTA endpoint. */
    fun isKnownWriteEndpoint(serviceUuid: String, characteristicUuid: String): Boolean =
        serviceUuid.equals(VENDOR_UART_SERVICE, ignoreCase = true) &&
            characteristicUuid.equals(VENDOR_UART_WRITE, ignoreCase = true)

    /** Standard Device Information characteristic string fields known from GATT survey. */
    fun infoLabel(uuid: String): String? = when (uuid.lowercase().take(8)) {
        "00002a29" -> "Manufacturer"
        "00002a26" -> "Firmware"
        "00002a27" -> "Hardware"
        "00002a24" -> "Model"
        else -> null
    }

    fun batteryPercent(value: ByteArray): Int? =
        value.firstOrNull()?.let { it.toInt() and 0xFF }?.takeIf { it in 0..100 }

    fun toHex(value: ByteArray): String = value.joinToString("") { "%02X".format(it.toInt() and 255) }
}
