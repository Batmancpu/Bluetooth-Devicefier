package io.github.batmancpu.watchcompanion

/** Read-only sedentary-reminder frames traced to HiWatch Pro's key-3 settings handler. */
internal object FitProSedentaryReminderCodec {
    data class Reminder(
        val siestaEnabled: Boolean,
        val enabled: Boolean,
        val intervalValue: Int,
        val startHour: Int,
        val endHour: Int,
        val repeatMaskRaw: Int
    )

    private const val GROUP = 0x1A
    private const val KEY = 0x03
    private const val FRAME_SIZE = 16
    private const val DATA_SIZE = 8
    private const val MAX_FRAME_SIZE = 64

    /** Exact SendData.getSetInfoByKey(3) request; no settings payload or mutation. */
    fun request(): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 5, GROUP.toByte(), 1, KEY.toByte(), 0, 0
    )

    /** Accept only a complete matching response, including a one-fragment response. */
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

    fun parse(frame: ByteArray): Reminder? {
        if (frame.size != FRAME_SIZE || u(frame[0]) != 0xcd ||
            word(frame, 1) + 3 != frame.size || u(frame[3]) != GROUP ||
            u(frame[4]) != 1 || u(frame[5]) != KEY || word(frame, 6) != DATA_SIZE
        ) return null
        val siesta = u(frame[8])
        val enabled = u(frame[9])
        val interval = u(frame[12])
        val startHour = u(frame[13])
        val endHour = u(frame[14])
        if (siesta !in 0..1 || enabled !in 0..1 || interval !in 1..10 ||
            startHour !in 0..23 || endHour !in 0..23
        ) return null
        return Reminder(
            siestaEnabled = siesta == 1,
            enabled = enabled == 1,
            intervalValue = interval,
            startHour = startHour,
            endHour = endHour,
            repeatMaskRaw = u(frame[15])
        )
    }

    private fun u(value: Byte): Int = value.toInt() and 0xff
    private fun word(bytes: ByteArray, offset: Int): Int = (u(bytes[offset]) shl 8) or u(bytes[offset + 1])
}
