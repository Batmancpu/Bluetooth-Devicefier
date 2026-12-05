package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class FitProWakeSettingCodecTest {
    @Test fun buildsExactReferenceReadOnlyQuery() {
        assertEquals("CD00051A01070000", ProtocolSafety.toHex(FitProWakeSettingCodec.request()))
    }

    @Test fun parsesEnabledScheduleInMinutesSinceMidnight() {
        assertEquals(FitProWakeSettingCodec.Schedule(true, 420, 1320),
            FitProWakeSettingCodec.parse(response(enabled = 1, start = 420, end = 1320)))
    }

    @Test fun parsesDisabledScheduleAndMinuteBoundaries() {
        assertEquals(FitProWakeSettingCodec.Schedule(false, 0, 1439),
            FitProWakeSettingCodec.parse(response(enabled = 0, start = 0, end = 1439)))
    }

    @Test fun reassemblesResponseFragments() {
        val frame = response(enabled = 1, start = 30, end = 90)
        assertNull(FitProWakeSettingCodec.append(byteArrayOf(), frame.copyOfRange(0, 7)))
        val full = FitProWakeSettingCodec.append(frame.copyOfRange(0, 7), frame.copyOfRange(7, frame.size))
        assertNotNull(full)
        assertEquals(FitProWakeSettingCodec.Schedule(true, 30, 90), FitProWakeSettingCodec.parse(full!!))
    }

    @Test fun rejectsInvalidIdentityAndLength() {
        assertNull(FitProWakeSettingCodec.parse(response(1, 10, 20).apply { this[3] = 0x12 }))
        assertNull(FitProWakeSettingCodec.parse(response(1, 10, 20).apply { this[5] = 0x06 }))
        assertNull(FitProWakeSettingCodec.parse(response(1, 10, 20).apply { this[7] = 4 }))
        assertNull(FitProWakeSettingCodec.parse(response(1, 10, 20).copyOf(12)))
    }

    @Test fun rejectsInvalidStateAndScheduleTimes() {
        assertNull(FitProWakeSettingCodec.parse(response(2, 10, 20)))
        assertNull(FitProWakeSettingCodec.parse(response(1, 1440, 20)))
        assertNull(FitProWakeSettingCodec.parse(response(1, 10, 1440)))
    }

    private fun response(enabled: Int, start: Int, end: Int): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 10, 0x1a, 1, 7, 0, 5, enabled.toByte(),
        (start ushr 8).toByte(), start.toByte(), (end ushr 8).toByte(), end.toByte()
    )
}
