package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FitProDailySummaryCodecTest {
    @Test fun buildsExactApkDerivedReadOnlyRequest() {
        assertEquals("CD000615010D000101", ProtocolSafety.toHex(FitProDailySummaryCodec.request()))
    }

    @Test fun parsesSyntheticDailySummaryFrame() {
        assertEquals(
            FitProDailySummaryCodec.Summary(12_345, 678_901, 321),
            FitProDailySummaryCodec.parse(frame(12_345, 678_901, 321))
        )
    }

    @Test fun parsesUnsignedDistanceWithoutSignedOverflow() {
        assertEquals(
            FitProDailySummaryCodec.Summary(42, 0x80000001L, 9),
            FitProDailySummaryCodec.parse(frame(42, 0x80000001L, 9))
        )
    }

    @Test fun appliesReferenceStepDisplayCap() {
        assertEquals(
            FitProDailySummaryCodec.Summary(100_000, 0, 0),
            FitProDailySummaryCodec.parse(frame(100_001, 0, 0))
        )
    }

    @Test fun rejectsWrongFrameIdentity() {
        assertNull(FitProDailySummaryCodec.parse(frame(1, 2, 3).apply { this[0] = 0 }))
        assertNull(FitProDailySummaryCodec.parse(frame(1, 2, 3).apply { this[3] = 0x14 }))
        assertNull(FitProDailySummaryCodec.parse(frame(1, 2, 3).apply { this[5] = 0x0b }))
    }

    @Test fun rejectsPartialAndTrailingBytes() {
        val valid = frame(1, 2, 3)
        assertNull(FitProDailySummaryCodec.parse(valid.copyOf(valid.size - 1)))
        assertNull(FitProDailySummaryCodec.parse(valid + byteArrayOf(0)))
    }

    @Test fun rejectsInconsistentFrameAndPayloadLengths() {
        assertNull(FitProDailySummaryCodec.parse(frame(1, 2, 3).apply { this[2] = 0x10 }))
        assertNull(FitProDailySummaryCodec.parse(frame(1, 2, 3).apply { this[7] = 0x0b }))
    }

    private fun frame(steps: Long, meters: Long, calories: Int): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 0x11, 0x15, 1, 0x0c, 0, 0x0c,
        0, 0,
        (steps ushr 24).toByte(), (steps ushr 16).toByte(), (steps ushr 8).toByte(), steps.toByte(),
        (meters ushr 24).toByte(), (meters ushr 16).toByte(), (meters ushr 8).toByte(), meters.toByte(),
        (calories ushr 8).toByte(), calories.toByte()
    )
}
