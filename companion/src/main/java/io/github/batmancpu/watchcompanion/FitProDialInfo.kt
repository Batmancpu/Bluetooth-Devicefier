package io.github.batmancpu.watchcompanion

/** Normal read-only dial information protocol, not a dial update/OTA command. */
internal object FitProDialInfo {
    data class Dimensions(val width: Int, val height: Int)
    fun request(): ByteArray = byteArrayOf(0xcd.toByte(),0,5,0x20,1,2,0,0)
    private fun u(b: Byte) = b.toInt() and 255
    private fun word(a: ByteArray, i: Int) = (u(a[i]) shl 8) or u(a[i+1])

    class Reply {
        private var buffer = byteArrayOf()
        fun accept(chunk: ByteArray): Dimensions? {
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
            val w = word(data, 10)
            val h = word(data, 12)
            if (!FaceLab.supportedSize(w,h)) return null
            val vendorLength = u(data[14])
            val modelLengthIndex = 15 + vendorLength
            if (modelLengthIndex >= data.size) return null
            if (modelLengthIndex + 1 + u(data[modelLengthIndex]) > data.size) return null
            return Dimensions(w,h)
        }
    }
}
