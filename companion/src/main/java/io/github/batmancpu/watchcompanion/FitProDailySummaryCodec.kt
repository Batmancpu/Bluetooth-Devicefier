package io.github.batmancpu.watchcompanion

/** Strict decoder and exact APK-derived request for the read-only FitPro daily summary. */
internal object FitProDailySummaryCodec {
    data class Summary(
        val steps: Int,
        val distanceMeters: Long,
        val calories: Int
    )

    private const val FRAME_SIZE = 20
    private const val PAYLOAD_SIZE = 12
    private const val METRICS_OFFSET = 10

    /** Exact request from SendData.getSportKeyDayGet(true); caller must enforce the user-action gate. */
    fun request(): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 6, 0x15, 1, 0x0d, 0, 1, 1
    )

    fun parse(frame: ByteArray): Summary? {
        if (frame.size != FRAME_SIZE || unsigned(frame[0]) != 0xcd) return null
        if (unsigned(frame[3]) != 0x15 || unsigned(frame[4]) != 0x01 || unsigned(frame[5]) != 0x0c) return null
        if (word(frame, 1) + 3 != frame.size || word(frame, 6) != PAYLOAD_SIZE) return null
        if (8 + word(frame, 6) != frame.size) return null

        // The original daily-summary decoder skips the first two payload bytes.
        // It clamps step counts at 100,000; retain that display behavior.
        val steps = minOf(dword(frame, METRICS_OFFSET), 100_000L).toInt()
        val distanceMeters = dword(frame, METRICS_OFFSET + 4)
        val calories = word(frame, METRICS_OFFSET + 8)
        return Summary(steps, distanceMeters, calories)
    }

    private fun unsigned(value: Byte): Int = value.toInt() and 0xff

    private fun word(bytes: ByteArray, offset: Int): Int =
        (unsigned(bytes[offset]) shl 8) or unsigned(bytes[offset + 1])

    private fun dword(bytes: ByteArray, offset: Int): Long =
        (unsigned(bytes[offset]).toLong() shl 24) or
            (unsigned(bytes[offset + 1]).toLong() shl 16) or
            (unsigned(bytes[offset + 2]).toLong() shl 8) or
            unsigned(bytes[offset + 3]).toLong()
}
