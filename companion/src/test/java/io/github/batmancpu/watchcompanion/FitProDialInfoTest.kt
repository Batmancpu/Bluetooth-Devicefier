package io.github.batmancpu.watchcompanion

import org.junit.Assert.*
import org.junit.Test

class FitProDialInfoTest {
    private val packet = byteArrayOf(0xcd.toByte(),0,13,0x20,1,2,0,8,0,0,0,0xf0.toByte(),1,0x1d,0,0)
    @Test fun exactReadCommand() {
        assertEquals("CD00052001020000", ProtocolSafety.toHex(FitProDialInfo.request()))
    }
    @Test fun completeAndFragmentedReplies() {
        assertEquals(FitProDialInfo.Dimensions(240,285), FitProDialInfo.Reply().accept(packet))
        val parser = FitProDialInfo.Reply()
        assertNull(parser.accept(packet.copyOfRange(0,10)))
        assertEquals(FitProDialInfo.Dimensions(240,285), parser.accept(packet.copyOfRange(10,16)))
    }
    @Test fun malformedRepliesRejected() {
        assertNull(FitProDialInfo.Reply().accept(packet.copyOf().apply { this[5] = 1 }))
        assertNull(FitProDialInfo.Reply().accept(packet.copyOf().apply { this[14] = 100 }))
        assertNull(FitProDialInfo.Reply().accept(packet.copyOf().apply { this[10] = 100 }))
    }
}
