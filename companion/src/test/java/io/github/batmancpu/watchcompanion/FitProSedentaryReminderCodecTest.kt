package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class FitProSedentaryReminderCodecTest {
    @Test fun buildsExactReferenceReadOnlyRequest() {
        assertEquals("CD00051A01030000", ProtocolSafety.toHex(FitProSedentaryReminderCodec.request()))
    }

    @Test fun decodesSettingsWithoutInterpretingRepeatMask() {
        assertEquals(
            FitProSedentaryReminderCodec.Reminder(true, true, 4, 8, 22, 0x7f),
            FitProSedentaryReminderCodec.parse(response(1, 1, 4, 8, 22, 0x7f))
        )
    }

    @Test fun reassemblesOnlyCompleteMatchingResponse() {
        val frame = response(0, 1, 5, 7, 21, 0x55)
        assertNull(FitProSedentaryReminderCodec.append(byteArrayOf(), frame.copyOfRange(0, 10)))
        val complete = FitProSedentaryReminderCodec.append(
            frame.copyOfRange(0, 10), frame.copyOfRange(10, frame.size)
        )
        assertNotNull(complete)
        assertEquals(false, FitProSedentaryReminderCodec.parse(complete!!)?.siestaEnabled)
    }

    @Test fun rejectsUnexpectedHeaderKeyAndDataLength() {
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 4, 8, 22, 0).apply { this[3] = 0x12 }))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 4, 8, 22, 0).apply { this[5] = 0x05 }))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 4, 8, 22, 0).apply { this[7] = 7 }))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 4, 8, 22, 0).copyOf(15)))
    }

    @Test fun rejectsInvalidSwitchesAndTimeFields() {
        assertNull(FitProSedentaryReminderCodec.parse(response(2, 1, 4, 8, 22, 0)))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 2, 4, 8, 22, 0)))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 0, 8, 22, 0)))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 11, 8, 22, 0)))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 4, 24, 22, 0)))
        assertNull(FitProSedentaryReminderCodec.parse(response(0, 1, 4, 8, 24, 0)))
    }

    private fun response(
        siesta: Int,
        enabled: Int,
        interval: Int,
        startHour: Int,
        endHour: Int,
        repeatMask: Int
    ): ByteArray = byteArrayOf(
        0xcd.toByte(), 0, 13, 0x1a, 1, 3, 0, 8,
        siesta.toByte(), enabled.toByte(), 0.toByte(), 150.toByte(), interval.toByte(),
        startHour.toByte(), endHour.toByte(), repeatMask.toByte()
    )
}
