package io.github.batmancpu.watchcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FitProDialInfoTest {
    // Sanitized user-provided response from the physical T700Pro Max; Android emitted two notifications.
    private val firstNotification = "CD00172001020012000000F0011E03483232054C".hexBytes()
    private val secondNotification = "593732360002".hexBytes()

    @Test fun exactReadCommand() {
        assertEquals("CD00052001020000", ProtocolSafety.toHex(FitProDialInfo.request()))
    }

    @Test fun parsesPhysicalT700ReplyAcrossNotificationBoundary() {
        val parser = FitProDialInfo.Reply()
        assertNull(parser.accept(firstNotification))
        assertEquals(
            FitProDialInfo.DisplayInfo(
                screenType = 0,
                grade = 0,
                width = 240,
                height = 286,
                watchModel = "H22",
                mainModel = "LY726",
                config = 0,
                algorithm = 2
            ),
            parser.accept(secondNotification)
        )
    }

    @Test fun alsoParsesTheCompleteFrameAsOneNotification() {
        assertEquals(
            FitProDialInfo.DisplayInfo(0, 0, 240, 286, "H22", "LY726", 0, 2),
            FitProDialInfo.Reply().accept(firstNotification + secondNotification)
        )
    }

    @Test fun rejectsWrongCommandLengthDimensionsAndModelBounds() {
        val full = firstNotification + secondNotification
        assertNull(FitProDialInfo.Reply().accept(full.copyOf().apply { this[7] = 17 }))
        assertNull(FitProDialInfo.Reply().accept(full.copyOf().apply { this[10] = 0; this[11] = 0 }))
        assertNull(FitProDialInfo.Reply().accept(full.copyOf().apply { this[18] = 100 }))
        assertNull(FitProDialInfo.Reply().accept(full.copyOf().apply { this[3] = 0x1f }))
    }

    private fun String.hexBytes(): ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
