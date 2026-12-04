package io.github.batmancpu.watchcompanion

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Offline interoperability codec for the APK-confirmed packed local-time command.
 * Hardware use is limited to a one-shot explicit owner test on the corroborated profile.
 */
internal object FitProTimeCodec {
    enum class Ack { ACCEPTED, REJECTED }

    /** Conservative interpretation of the reference receive path; unknown frames are not success. */
    fun parseAck(frame: ByteArray): Ack? {
        if (frame.size !in 6..20 || (frame[0].toInt() and 255) != 0xdc) return null
        val length = ((frame[1].toInt() and 255) shl 8) or (frame[2].toInt() and 255)
        if (length != frame.size - 3 || frame[3].toInt() != 0x12 || frame[4].toInt() != 1) return null
        return when (frame.last().toInt()) {
            1 -> Ack.ACCEPTED
            0 -> Ack.REJECTED
            else -> null
        }
    }

    fun encode(instant: Instant, zone: ZoneId): ByteArray =
        encode(LocalDateTime.ofInstant(instant, zone))

    fun encode(local: LocalDateTime): ByteArray {
        require(local.year in 2000..2063) { "Time outside representable watch range" }
        val packed = ((local.year - 2000) shl 26) or (local.monthValue shl 22) or
            (local.dayOfMonth shl 17) or (local.hour shl 12) or
            (local.minute shl 6) or local.second
        return byteArrayOf(
            0xcd.toByte(), 0, 9, 0x12, 1, 1, 0, 4,
            (packed ushr 24).toByte(), (packed ushr 16).toByte(),
            (packed ushr 8).toByte(), packed.toByte()
        )
    }
}
