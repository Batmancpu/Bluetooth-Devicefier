package io.github.batmancpu.watchcompanion

/** Read-only automatic heart-rate monitoring settings traced to HiWatch Pro's key-8 handler. */
internal object FitProHeartAutoSettingCodec {
    data class Settings(
        val enabled: Boolean,
        val sleepAssistEnabled: Boolean,
        val frequencyRaw: Int,
        val startMinute: Int,
        val endMinute: Int
    )

    private const val GROUP = 0x1A
    private const val KEY = 0x08
    private const val FRAME_SIZE = 16
    private const val DATA_SIZE = 8
    private const val MAX_FRAME_SIZE = 64

    /** Exact SendData.getSetInfoByKey(8) request; no setting payload or mutation. */
    fun request(): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 5, GROUP.toByte(), 1, KEY.toByte(), 0, 0
    )

    fun append(current: ByteArray, fragment: ByteArray): ByteArray? {
        if (fragment.isEmpty()) return null
        if (current.isEmpty() && (fragment.size < 4 || u(fragment[0]) != 0xcd)) return null
        val joined = current + fragment
        if (joined.size > MAX_FRAME_SIZE || u(joined[0]) != 0xcd) return null
        if (joined.size >= 4 && u(joined[3]) != GROUP) return null
        if (joined.size >= 5 && u(joined[4]) != 1) return null
        if (joined.size >= 6 && u(joined[5]) != KEY) return null
        if (joined.size < 3) return null
        val expectedSize = word(joined, 1) + 3
        if (expectedSize != FRAME_SIZE || joined.size > expectedSize) return null
        return joined.takeIf { it.size == expectedSize }
    }

    fun parse(frame: ByteArray): Settings? {
        if (frame.size != FRAME_SIZE || u(frame[0]) != 0xcd ||
            word(frame, 1) + 3 != frame.size || u(frame[3]) != GROUP ||
            u(frame[4]) != 1 || u(frame[5]) != KEY || word(frame, 6) != DATA_SIZE
        ) return null
        val enabled = u(frame[8])
        val sleepAssist = u(frame[9])
        val frequency = word(frame, 10)
        val startMinute = word(frame, 12)
        val endMinute = word(frame, 14)
        if (enabled !in 0..1 || sleepAssist !in 0..1 ||
            startMinute !in 0..1439 || endMinute !in 0..1439
        ) return null
        return Settings(enabled == 1, sleepAssist == 1, frequency, startMinute, endMinute)
    }

    private fun u(value: Byte): Int = value.toInt() and 0xff
    private fun word(bytes: ByteArray, offset: Int): Int = (u(bytes[offset]) shl 8) or u(bytes[offset + 1])
}
