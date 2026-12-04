package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FitProDialInfoTest {
    // Synthetic protocol response for parser behavior; this is not a captured watch packet.
    private val syntheticFrame = byteArrayOf(
        0xcd.toByte(), 0, 0x17, 0x20, 1, 2, 0, 0x12,
        1, 2, 0, 0xf0.toByte(), 1, 0x1e, 3,
        0x53, 0x49, 0x4d, 5, 0x54, 0x45, 0x53, 0x54, 0x31, 2, 4
    )
    private val firstNotification = syntheticFrame.copyOfRange(0, 20)
    private val secondNotification = syntheticFrame.copyOfRange(20, syntheticFrame.size)

    @Test fun exactReadCommand() {
        assertEquals("CD00052001020000", ProtocolSafety.toHex(FitProDialInfo.request()))
    }

    @Test fun parsesSyntheticReplyAcrossNotificationBoundary() {
        val parser = FitProDialInfo.Reply()
        assertNull(parser.accept(firstNotification))
        assertEquals(
            FitProDialInfo.DisplayInfo(
                screenType = 1,
                grade = 2,
                width = 240,
                height = 286,
                watchModel = "SIM",
                mainModel = "TEST1",
                config = 2,
                algorithm = 4
            ),
            parser.accept(secondNotification)
        )
    }

    @Test fun alsoParsesSyntheticFrameAsOneNotification() {
        assertEquals(
            FitProDialInfo.DisplayInfo(1, 2, 240, 286, "SIM", "TEST1", 2, 4),
            FitProDialInfo.Reply().accept(syntheticFrame)
        )
    }

    @Test fun rejectsWrongCommandLengthDimensionsAndModelBounds() {
        assertNull(FitProDialInfo.Reply().accept(syntheticFrame.copyOf().apply { this[7] = 17 }))
        assertNull(FitProDialInfo.Reply().accept(syntheticFrame.copyOf().apply { this[10] = 0; this[11] = 0 }))
        assertNull(FitProDialInfo.Reply().accept(syntheticFrame.copyOf().apply { this[18] = 100 }))
        assertNull(FitProDialInfo.Reply().accept(syntheticFrame.copyOf().apply { this[3] = 0x1f }))
    }
}
