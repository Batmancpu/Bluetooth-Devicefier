package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class FitProAlarmCodecTest {
    @Test fun buildsExactReferenceAlarmListReadRequest() {
        assertEquals("CD00021801", ProtocolSafety.toHex(FitProAlarmCodec.request()))
    }

    @Test fun parsesPackedAlarmFieldsFromSyntheticResponse() {
        val expected = FitProAlarmCodec.AlarmRecord(2026, 12, 5, 7, 45, 0x55)
        val frame = response(listOf(expected))
        assertEquals("CD000A18010100056B0A7B4855", ProtocolSafety.toHex(frame))
        assertEquals(listOf(expected), FitProAlarmCodec.parse(frame))
    }

    @Test fun acceptsEmptyAlarmList() {
        assertEquals(emptyList<FitProAlarmCodec.AlarmRecord>(), FitProAlarmCodec.parse(response(emptyList())))
    }

    @Test fun reassemblesResponseFragments() {
        val frame = response(listOf(FitProAlarmCodec.AlarmRecord(2026, 12, 5, 7, 45, 0)))
        val first = FitProAlarmCodec.append(byteArrayOf(), frame.copyOfRange(0, 7))
        assertNull(first)
        val full = FitProAlarmCodec.append(frame.copyOfRange(0, 7), frame.copyOfRange(7, frame.size))
        assertNotNull(full)
        assertEquals(listOf(FitProAlarmCodec.AlarmRecord(2026, 12, 5, 7, 45, 0)), FitProAlarmCodec.parse(full!!))
    }

    @Test fun rejectsWrongGroupVersionAndKey() {
        assertNull(FitProAlarmCodec.parse(response(emptyList()).apply { this[3] = 0x19 }))
        assertNull(FitProAlarmCodec.parse(response(emptyList()).apply { this[4] = 2 }))
        assertNull(FitProAlarmCodec.parse(response(emptyList()).apply { this[5] = 0 }))
    }

    @Test fun rejectsLengthAndInvalidTimeFields() {
        assertNull(FitProAlarmCodec.parse(response(emptyList()).apply { this[2] = 0x09 }))
        assertNull(FitProAlarmCodec.parse(response(listOf(FitProAlarmCodec.AlarmRecord(2026, 12, 5, 7, 45, 0))).apply { this[8] = 0 }))
    }

    @Test fun rejectsImpossibleCalendarDatesAndAcceptsLeapDay() {
        assertNull(FitProAlarmCodec.parse(response(listOf(FitProAlarmCodec.AlarmRecord(2026, 2, 29, 7, 45, 0)))))
        assertEquals(
            listOf(FitProAlarmCodec.AlarmRecord(2028, 2, 29, 7, 45, 0)),
            FitProAlarmCodec.parse(response(listOf(FitProAlarmCodec.AlarmRecord(2028, 2, 29, 7, 45, 0))))
        )
    }

    private fun response(records: List<FitProAlarmCodec.AlarmRecord>): ByteArray {
        val payload = records.flatMap { record ->
            val packed = ((record.year - 2000).toLong() shl 34) or
                (record.month.toLong() shl 30) or (record.day.toLong() shl 25) or
                (record.hour.toLong() shl 20) or (record.minute.toLong() shl 14) or
                (1L shl 11) or record.repeatMask.toLong()
            (4 downTo 0).map { (packed ushr (8 * it)).toByte() }
        }.toByteArray()
        val frame = ByteArray(8 + payload.size)
        frame[0] = 0xcd.toByte()
        val declaredFrameLength = frame.size - 3
        frame[1] = (declaredFrameLength ushr 8).toByte()
        frame[2] = declaredFrameLength.toByte()
        frame[3] = 0x18
        frame[4] = 1
        frame[5] = 1
        frame[6] = (payload.size ushr 8).toByte()
        frame[7] = payload.size.toByte()
        payload.copyInto(frame, 8)
        return frame
    }
}
