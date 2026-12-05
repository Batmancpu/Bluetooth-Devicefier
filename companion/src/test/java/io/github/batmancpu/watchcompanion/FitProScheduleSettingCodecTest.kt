package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class FitProScheduleSettingCodecTest {
    @Test fun buildsExactReferenceReadOnlyQuery() {
        assertEquals("CD00051A01070000", ProtocolSafety.toHex(FitProScheduleSettingCodec.request()))
    }

    @Test fun buildsAndParsesExactDoNotDisturbReadOnlyQuery() {
        val kind = FitProScheduleSettingCodec.Kind.DO_NOT_DISTURB
        assertEquals("CD00051A01090000", ProtocolSafety.toHex(FitProScheduleSettingCodec.request(kind)))
        assertEquals(FitProScheduleSettingCodec.Schedule(true, 1320, 420),
            FitProScheduleSettingCodec.parse(response(1, 1320, 420, key = 9), kind))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 1320, 420, key = 9)))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 1320, 420), kind))
    }

    @Test fun reassemblesOnlyMatchingDoNotDisturbResponse() {
        val kind = FitProScheduleSettingCodec.Kind.DO_NOT_DISTURB
        val frame = response(enabled = 1, start = 60, end = 1380, key = kind.key)
        assertNull(FitProScheduleSettingCodec.append(byteArrayOf(), frame.copyOfRange(0, 7), kind))
        val complete = FitProScheduleSettingCodec.append(frame.copyOfRange(0, 7), frame.copyOfRange(7, frame.size), kind)
        assertNotNull(complete)
        assertEquals(FitProScheduleSettingCodec.Schedule(true, 60, 1380),
            FitProScheduleSettingCodec.parse(complete!!, kind))
        assertNull(FitProScheduleSettingCodec.append(byteArrayOf(), frame, FitProScheduleSettingCodec.Kind.RAISE_TO_WAKE))
    }

    @Test fun rejectsOutOfRangeDoNotDisturbSchedule() {
        val kind = FitProScheduleSettingCodec.Kind.DO_NOT_DISTURB
        assertNull(FitProScheduleSettingCodec.parse(response(1, 1440, 30, key = kind.key), kind))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 30, 1440, key = kind.key), kind))
    }

    @Test fun parsesEnabledScheduleInMinutesSinceMidnight() {
        assertEquals(FitProScheduleSettingCodec.Schedule(true, 420, 1320),
            FitProScheduleSettingCodec.parse(response(enabled = 1, start = 420, end = 1320)))
    }

    @Test fun parsesDisabledScheduleAndMinuteBoundaries() {
        assertEquals(FitProScheduleSettingCodec.Schedule(false, 0, 1439),
            FitProScheduleSettingCodec.parse(response(enabled = 0, start = 0, end = 1439)))
    }

    @Test fun reassemblesResponseFragments() {
        val frame = response(enabled = 1, start = 30, end = 90)
        assertNull(FitProScheduleSettingCodec.append(byteArrayOf(), frame.copyOfRange(0, 7)))
        val full = FitProScheduleSettingCodec.append(frame.copyOfRange(0, 7), frame.copyOfRange(7, frame.size))
        assertNotNull(full)
        assertEquals(FitProScheduleSettingCodec.Schedule(true, 30, 90), FitProScheduleSettingCodec.parse(full!!))
    }

    @Test fun rejectsInvalidIdentityAndLength() {
        assertNull(FitProScheduleSettingCodec.parse(response(1, 10, 20).apply { this[3] = 0x12 }))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 10, 20).apply { this[5] = 0x06 }))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 10, 20).apply { this[7] = 4 }))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 10, 20).copyOf(12)))
    }

    @Test fun rejectsInvalidStateAndScheduleTimes() {
        assertNull(FitProScheduleSettingCodec.parse(response(2, 10, 20)))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 1440, 20)))
        assertNull(FitProScheduleSettingCodec.parse(response(1, 10, 1440)))
    }

    private fun response(enabled: Int, start: Int, end: Int, key: Int = 7): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 10, 0x1a, 1, key.toByte(), 0, 5, enabled.toByte(),
        (start ushr 8).toByte(), start.toByte(), (end ushr 8).toByte(), end.toByte()
    )
}
