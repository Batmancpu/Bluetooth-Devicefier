package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FitProHeartAutoSettingCodecTest {
    @Test fun buildsExactReferenceReadOnlyRequest() {
        assertEquals("CD00051A01080000", ProtocolSafety.toHex(FitProHeartAutoSettingCodec.request()))
    }

    @Test fun decodesSettingsAndPreservesUnspecifiedFrequencyUnit() {
        assertEquals(
            FitProHeartAutoSettingCodec.Settings(true, false, 2, 360, 1320),
            FitProHeartAutoSettingCodec.parse(response(1, 0, 2, 360, 1320))
        )
    }

    @Test fun reassemblesOnlyCompleteMatchingResponse() {
        val frame = response(0, 1, 0x1234, 0, 1439)
        assertNull(FitProHeartAutoSettingCodec.append(byteArrayOf(), frame.copyOfRange(0, 9)))
        val complete = FitProHeartAutoSettingCodec.append(
            frame.copyOfRange(0, 9), frame.copyOfRange(9, frame.size)
        )
        assertNotNull(complete)
        assertEquals(0x1234, FitProHeartAutoSettingCodec.parse(complete!!)?.frequencyRaw)
    }

    @Test fun rejectsWrongGroupKeyLengthAndIncompleteFrames() {
        assertNull(FitProHeartAutoSettingCodec.parse(response(1, 0, 2, 0, 1439).apply { this[3] = 0x12 }))
        assertNull(FitProHeartAutoSettingCodec.parse(response(1, 0, 2, 0, 1439).apply { this[5] = 7 }))
        assertNull(FitProHeartAutoSettingCodec.parse(response(1, 0, 2, 0, 1439).apply { this[7] = 7 }))
        assertNull(FitProHeartAutoSettingCodec.parse(response(1, 0, 2, 0, 1439).copyOf(15)))
    }

    @Test fun rejectsInvalidSwitchesAndMinuteBounds() {
        assertNull(FitProHeartAutoSettingCodec.parse(response(2, 0, 2, 0, 1439)))
        assertNull(FitProHeartAutoSettingCodec.parse(response(1, 2, 2, 0, 1439)))
        assertNull(FitProHeartAutoSettingCodec.parse(response(1, 0, 2, 1440, 1439)))
        assertNull(FitProHeartAutoSettingCodec.parse(response(1, 0, 2, 0, 1440)))
    }

    private fun response(enabled: Int, sleepAssist: Int, frequency: Int, start: Int, end: Int): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 13, 0x1a, 1, 8, 0, 8,
        enabled.toByte(), sleepAssist.toByte(),
        (frequency ushr 8).toByte(), frequency.toByte(),
        (start ushr 8).toByte(), start.toByte(), (end ushr 8).toByte(), end.toByte()
    )
}
