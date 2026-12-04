package io.github.batmancpu.watchcompanion

/**
 * Offline-only normal dial-transfer framing primitives reconstructed from HiWatch Pro 1.3.79.
 *
 * This codec is deliberately not connected to the BLE client. The target-specific custom-face
 * start package still needs the H22/LY726 font/template and the native image conversion format.
 * No watch upload, retry, OTA, or flash operation can be triggered through this object.
 */
internal object FitProDialTransferCodec {
    const val DATA_GROUP = 0x1f
    const val DATA_KEY = 0x01
    const val START_KEY = 0x02
    const val FINISH_KEY = 0x03

    private const val DEFAULT_CHUNK_BYTES = 200
    private const val SMALL_CHUNK_BYTES = 120
    private const val MAX_SEQUENCE = 0xffff
    private const val MAX_U32 = 0xffff_ffffL

    /**
     * The APK selects 120 bytes when config bit 1 is set; otherwise it selects 200 bytes.
     * The limit is only a frame-format helper and does not prove that this watch accepts a dial.
     */
    fun chunkLimit(config: Int): Int {
        require(config in 0..0xff) { "Config must be one unsigned byte" }
        return if (config and 0x02 != 0) SMALL_CHUNK_BYTES else DEFAULT_CHUNK_BYTES
    }

    /**
     * Encode one normal dial data step: big-endian 1-based sequence, raw bytes, then the
     * big-endian low 16 bits of the unsigned additive byte sum.
     */
    fun encodeDataChunk(config: Int, sequence: Int, bytes: ByteArray): ByteArray {
        val maximumChunkBytes = chunkLimit(config)
        require(sequence in 1..MAX_SEQUENCE) { "Sequence must be a non-zero unsigned 16-bit value" }
        require(bytes.isNotEmpty()) { "Dial data chunk must not be empty" }
        require(bytes.size <= maximumChunkBytes) { "Dial data chunk exceeds the configured chunk limit" }

        val checksum = unsignedByteSum(bytes) and 0xffffL
        val payload = ByteArray(2 + bytes.size + 2)
        putU16(payload, 0, sequence)
        bytes.copyInto(payload, destinationOffset = 2)
        putU16(payload, payload.size - 2, checksum.toInt())
        return frame(DATA_GROUP, DATA_KEY, payload)
    }

    /**
     * Encode the normal dial-transfer finish step as big-endian u32 payload length followed by
     * big-endian u32 additive sum of the complete dial file.
     */
    fun encodeFinish(fileBytes: ByteArray): ByteArray {
        require(fileBytes.isNotEmpty()) { "Dial file must not be empty" }
        val checksum = unsignedByteSum(fileBytes)
        require(fileBytes.size.toLong() <= MAX_U32 && checksum <= MAX_U32) {
            "Dial file length or checksum exceeds the protocol field"
        }

        val payload = ByteArray(8)
        putU32(payload, 0, fileBytes.size.toLong())
        putU32(payload, 4, checksum)
        return frame(DATA_GROUP, FINISH_KEY, payload)
    }

    private fun unsignedByteSum(bytes: ByteArray): Long =
        bytes.fold(0L) { sum, value -> sum + (value.toInt() and 0xff) }

    private fun frame(group: Int, key: Int, payload: ByteArray): ByteArray {
        require(payload.size <= 0xffff) { "Protocol payload exceeds unsigned 16-bit length" }
        val bodyLength = 5 + payload.size // entire frame length minus the 3-byte sync/length prefix
        require(bodyLength <= 0xffff) { "Protocol frame exceeds unsigned 16-bit length" }
        val result = ByteArray(8 + payload.size)
        result[0] = 0xcd.toByte()
        putU16(result, 1, bodyLength)
        result[3] = group.toByte()
        result[4] = 0x01
        result[5] = key.toByte()
        putU16(result, 6, payload.size)
        payload.copyInto(result, destinationOffset = 8)
        return result
    }

    private fun putU16(destination: ByteArray, offset: Int, value: Int) {
        require(value in 0..0xffff)
        destination[offset] = (value ushr 8).toByte()
        destination[offset + 1] = value.toByte()
    }

    private fun putU32(destination: ByteArray, offset: Int, value: Long) {
        require(value in 0..MAX_U32)
        destination[offset] = (value ushr 24).toByte()
        destination[offset + 1] = (value ushr 16).toByte()
        destination[offset + 2] = (value ushr 8).toByte()
        destination[offset + 3] = value.toByte()
    }
}
