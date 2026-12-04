package io.github.batmancpu.watchcompanion

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FitProTimeCodecTest {
    private fun frame(local: String) =
        ProtocolSafety.toHex(FitProTimeCodec.encode(LocalDateTime.parse(local)))

    @Test fun minimumDate() {
        assertEquals("CD0009120101000400420000", frame("2000-01-01T00:00:00"))
    }

    @Test fun leapDay() {
        assertEquals("CD0009120101000460BA0001", frame("2024-02-29T00:00:01"))
    }

    @Test fun maximumDate() {
        assertEquals("CD00091201010004FF3F7EFB", frame("2063-12-31T23:59:59"))
    }

    @Test fun localTimeUsesExplicitZone() {
        val instant = Instant.parse("2026-12-04T13:00:59Z")
        assertEquals("CD000912010100046B0927BB",
            ProtocolSafety.toHex(FitProTimeCodec.encode(instant, ZoneId.of("Asia/Kolkata"))))
    }

    @Test fun daylightSavingUsesLocalTime() {
        val instant = Instant.parse("2026-07-01T12:00:00Z")
        assertEquals(frame("2026-07-01T08:00:00"),
            ProtocolSafety.toHex(FitProTimeCodec.encode(instant, ZoneId.of("America/New_York"))))
    }

    @Test fun acceptsOnlyMatchingWellFormedAcknowledgements() {
        val ack = byteArrayOf(0xdc.toByte(), 0, 3, 0x12, 1, 1)
        assertEquals(FitProTimeCodec.Ack.ACCEPTED, FitProTimeCodec.parseAck(ack))
        assertEquals(FitProTimeCodec.Ack.REJECTED, FitProTimeCodec.parseAck(ack.copyOf().apply { this[5] = 0 }))
        assertNull(FitProTimeCodec.parseAck(ack.copyOf().apply { this[4] = 2 }))
        assertNull(FitProTimeCodec.parseAck(ack.copyOf().apply { this[2] = 4 }))
        assertNull(FitProTimeCodec.parseAck(ack.copyOf().apply { this[5] = 2 }))
        assertNull(FitProTimeCodec.parseAck(ack.copyOf(5)))
        assertNull(FitProTimeCodec.parseAck(byteArrayOf()))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsEarlyDate() { frame("1999-12-31T23:59:59") }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsLateDate() { frame("2064-01-01T00:00:00") }
}
