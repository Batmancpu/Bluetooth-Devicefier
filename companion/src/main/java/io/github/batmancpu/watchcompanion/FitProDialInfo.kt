package io.github.batmancpu.watchcompanion

/** Normal read-only dial information protocol, not a dial update/OTA command. */
internal object FitProDialInfo {
    data class DisplayInfo(
        val screenType: Int,
        val grade: Int,
        val width: Int,
        val height: Int,
        val watchModel: String,
        val mainModel: String,
        val config: Int,
        val algorithm: Int
    )
    fun request(): ByteArray = byteArrayOf(0xcd.toByte(),0,5,0x20,1,2,0,0)
    private fun u(b: Byte) = b.toInt() and 255
    private fun word(a: ByteArray, i: Int) = (u(a[i]) shl 8) or u(a[i+1])

    class Reply {
        private var buffer = byteArrayOf()
        fun accept(chunk: ByteArray): DisplayInfo? {
            if (chunk.isEmpty() || chunk.size > 512) return null
            if (buffer.isEmpty()) {
                if (chunk.size < 8 || u(chunk[0]) != 0xcd || u(chunk[3]) != 0x20 ||
                    u(chunk[4]) != 1 || u(chunk[5]) != 2) return null
                val total = word(chunk, 1) + 3
                if (total !in 16..512 || word(chunk, 6) != total - 8) return null
            } else if (buffer.size + chunk.size > 512) { buffer = byteArrayOf(); return null }
            buffer += chunk
            val expected = word(buffer, 1) + 3
            if (buffer.size > expected) { buffer = byteArrayOf(); return null }
            if (buffer.size < expected) return null
            val data = buffer
            buffer = byteArrayOf()
            val payload = data.copyOfRange(8, data.size)
            if (payload.size < 9) return null
            val vendorLength = u(payload[6])
            val vendorStart = 7
            val mainLengthIndex = vendorStart + vendorLength
            if (mainLengthIndex >= payload.size) return null
            val mainLength = u(payload[mainLengthIndex])
            val mainStart = mainLengthIndex + 1
            val configIndex = mainStart + mainLength
            val algorithmIndex = configIndex + 1
            if (algorithmIndex >= payload.size) return null
            val vendor = printableAscii(payload, vendorStart, vendorLength) ?: return null
            val main = printableAscii(payload, mainStart, mainLength) ?: return null
            val width = word(payload, 2)
            val height = word(payload, 4)
            if (!FaceLab.supportedSize(width, height) || vendor.isEmpty() || main.isEmpty()) return null
            return DisplayInfo(
                screenType = u(payload[0]),
                grade = u(payload[1]),
                width = width,
                height = height,
                watchModel = vendor,
                mainModel = main,
                config = u(payload[configIndex]),
                algorithm = u(payload[algorithmIndex])
            )
        }

        private fun printableAscii(bytes: ByteArray, start: Int, length: Int): String? {
            if (length <= 0 || start < 0 || start.toLong() + length > bytes.size) return null
            val slice = bytes.copyOfRange(start, start + length)
            if (slice.any { u(it) !in 0x20..0x7e }) return null
            return slice.toString(Charsets.US_ASCII)
        }
    }
}
