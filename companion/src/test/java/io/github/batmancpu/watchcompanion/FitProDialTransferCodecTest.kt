package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class FitProDialTransferCodecTest {
    @Test
    fun chunkLimitUsesConfigBitOne() {
        assertEquals(200, FitProDialTransferCodec.chunkLimit(0))
        assertEquals(200, FitProDialTransferCodec.chunkLimit(1))
        assertEquals(120, FitProDialTransferCodec.chunkLimit(2))
        assertEquals(120, FitProDialTransferCodec.chunkLimit(0xff))
    }

    @Test
    fun dataFrameUsesOneBasedSequenceAndBigEndianAdditiveChecksum() {
        val frame = FitProDialTransferCodec.encodeDataChunk(0, 1, byteArrayOf(0xaa.toByte(), 0x55))
        assertEquals("CD000B1F010100060001AA5500FF", ProtocolSafety.toHex(frame))
    }

    @Test
    fun dataFrameCopiesChunkBytesIntoItsPayload() {
        val input = byteArrayOf(0xaa.toByte(), 0x55)
        val frame = FitProDialTransferCodec.encodeDataChunk(0, 7, input)
        input[0] = 0
        assertNotEquals(0, frame[10].toInt() and 0xff)
        assertEquals(0xaa, frame[10].toInt() and 0xff)
    }

    @Test
    fun finishFrameUsesBigEndianLengthAndUnsignedByteSum() {
        val frame = FitProDialTransferCodec.encodeFinish(byteArrayOf(1, 2, 0xfe.toByte()))
        assertEquals("CD000D1F010300080000000300000101", ProtocolSafety.toHex(frame))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroDataSequence() {
        FitProDialTransferCodec.encodeDataChunk(0, 0, byteArrayOf(1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsSequencePastUnsigned16BitRange() {
        FitProDialTransferCodec.encodeDataChunk(0, 0x1_0000, byteArrayOf(1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsEmptyDataChunk() {
        FitProDialTransferCodec.encodeDataChunk(0, 1, byteArrayOf())
    }

    @Test
    fun configuredChunkLimitIsAppliedToFrameSize() {
        val frame = FitProDialTransferCodec.encodeDataChunk(2, 1, ByteArray(120))
        assertEquals(132, frame.size)
        assertEquals("007C", ProtocolSafety.toHex(frame.copyOfRange(6, 8)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsChunkPastSmallerConfiguredLimit() {
        FitProDialTransferCodec.encodeDataChunk(2, 1, ByteArray(121))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDataChunkPastLargestDocumentedLimit() {
        FitProDialTransferCodec.encodeDataChunk(0, 1, ByteArray(201))
    }
}
