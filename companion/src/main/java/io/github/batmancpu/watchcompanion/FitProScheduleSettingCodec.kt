package io.github.batmancpu.watchcompanion

/** Strict read-only time-window setting frames traced to HiWatch Pro's FitPro handlers. */
internal object FitProScheduleSettingCodec {
    enum class Kind(val key: Int, val label: String) {
        RAISE_TO_WAKE(0x07, "raise-to-wake"),
        DO_NOT_DISTURB(0x09, "Do Not Disturb")
    }

    data class Schedule(val enabled: Boolean, val startMinute: Int, val endMinute: Int)

    private const val GROUP = 0x1A
    private const val FRAME_SIZE = 13
    private const val MAX_FRAME_SIZE = 128

    /** Exact SendData.getSetInfoByKey(key) request for a supported read-only setting. */
    fun request(kind: Kind = Kind.RAISE_TO_WAKE): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 5, GROUP.toByte(), 1, kind.key.toByte(), 0, 0
    )

    fun append(current: ByteArray, fragment: ByteArray, kind: Kind = Kind.RAISE_TO_WAKE): ByteArray? {
        if (fragment.isEmpty()) return null
        if (current.isEmpty() && (fragment.size < 4 || u(fragment[0]) != 0xcd)) return null
        val joined = current + fragment
        if (joined.size > MAX_FRAME_SIZE || u(joined[0]) != 0xcd) return null
        if (joined.size >= 4 && u(joined[3]) != GROUP) return null
        if (joined.size >= 5 && u(joined[4]) != 1) return null
        if (joined.size >= 6 && u(joined[5]) != kind.key) return null
        if (joined.size < 3) return null
        val expectedSize = word(joined, 1) + 3
        if (expectedSize != FRAME_SIZE || joined.size > expectedSize) return null
        return joined.takeIf { it.size == expectedSize }
    }

    fun parse(frame: ByteArray, kind: Kind = Kind.RAISE_TO_WAKE): Schedule? {
        if (frame.size != FRAME_SIZE || u(frame[0]) != 0xcd) return null
        if (word(frame, 1) + 3 != frame.size || u(frame[3]) != GROUP ||
            u(frame[4]) != 1 || u(frame[5]) != kind.key || word(frame, 6) != 5
        ) return null
        val enabled = u(frame[8])
        val startMinute = word(frame, 9)
        val endMinute = word(frame, 11)
        if (enabled !in 0..1 || startMinute !in 0..1439 || endMinute !in 0..1439) return null
        return Schedule(enabled == 1, startMinute, endMinute)
    }

    private fun u(value: Byte): Int = value.toInt() and 0xff
    private fun word(bytes: ByteArray, offset: Int): Int = (u(bytes[offset]) shl 8) or u(bytes[offset + 1])
}
