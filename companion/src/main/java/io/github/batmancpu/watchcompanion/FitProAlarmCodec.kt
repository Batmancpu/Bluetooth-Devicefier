package io.github.batmancpu.watchcompanion

import java.time.DateTimeException
import java.time.LocalDate

/** Read-only alarm-list request and strict decoder traced to HiWatch Pro's alarm list path. */
internal object FitProAlarmCodec {
    data class AlarmRecord(
        val year: Int,
        val month: Int,
        val day: Int,
        val hour: Int,
        val minute: Int,
        val repeatMask: Int
    )

    private const val RESPONSE_GROUP = 0x18
    private const val MAX_FRAME_SIZE = 512
    private const val RECORD_SIZE = 5

    /** Exact SendData.getDeviceSetInfo(1) request; only reads the current alarm list. */
    fun request(): ByteArray = byteArrayOf(0xcd.toByte(), 0, 2, RESPONSE_GROUP.toByte(), 1)

    /** Append a notification fragment; returns a complete frame only when its declared length matches. */
    fun append(current: ByteArray, fragment: ByteArray): ByteArray? {
        if (fragment.isEmpty()) return null
        if (current.isEmpty() && (fragment.size < 4 || u(fragment[0]) != 0xcd)) return null
        val joined = current + fragment
        if (joined.size > MAX_FRAME_SIZE || u(joined[0]) != 0xcd) return null
        if (joined.size >= 4 && u(joined[3]) != RESPONSE_GROUP) return null
        if (joined.size >= 5 && u(joined[4]) != 1) return null
        if (joined.size >= 6 && u(joined[5]) == 0) return null
        if (joined.size < 3) return null
        val expectedSize = word(joined, 1) + 3
        if (expectedSize !in 8..MAX_FRAME_SIZE || joined.size > expectedSize) return null
        return joined.takeIf { it.size == expectedSize }
    }

    fun parse(frame: ByteArray): List<AlarmRecord>? {
        if (frame.size !in 8..MAX_FRAME_SIZE || u(frame[0]) != 0xcd) return null
        if (word(frame, 1) + 3 != frame.size || u(frame[3]) != RESPONSE_GROUP || u(frame[4]) != 1 || u(frame[5]) == 0) return null
        val payloadSize = word(frame, 6)
        if (payloadSize != frame.size - 8 || payloadSize % RECORD_SIZE != 0) return null
        val records = ArrayList<AlarmRecord>(payloadSize / RECORD_SIZE)
        var offset = 8
        while (offset < frame.size) {
            val packed = ((u(frame[offset]).toLong() shl 32) or
                (u(frame[offset + 1]).toLong() shl 24) or
                (u(frame[offset + 2]).toLong() shl 16) or
                (u(frame[offset + 3]).toLong() shl 8) or u(frame[offset + 4]).toLong())
            val year = ((packed ushr 34) and 0x7f).toInt() + 2000
            val month = ((packed ushr 30) and 0x0f).toInt()
            val day = ((packed ushr 25) and 0x1f).toInt()
            val hour = ((packed ushr 20) and 0x1f).toInt()
            val minute = ((packed ushr 14) and 0x3f).toInt()
            val repeatMask = (packed and 0xff).toInt()
            if (hour !in 0..23 || minute !in 0..59) return null
            try {
                LocalDate.of(year, month, day)
            } catch (_: DateTimeException) {
                return null
            }
            records += AlarmRecord(year, month, day, hour, minute, repeatMask)
            offset += RECORD_SIZE
        }
        return records
    }

    private fun u(value: Byte): Int = value.toInt() and 0xff
    private fun word(bytes: ByteArray, offset: Int): Int = (u(bytes[offset]) shl 8) or u(bytes[offset + 1])
}
