package io.github.batmancpu.watchcompanion

import org.junit.Assert.*
import org.junit.Test

class PhoneSettingsSearchTest {
    private val item = PhoneSettingsEntry("device", "Watch settings", "Read only", "Device", "alarm display")
    @Test fun emptyAndWhitespaceShowEntries() {
        assertTrue(item.matches(""))
        assertTrue(item.matches("   "))
    }
    @Test fun caseInsensitiveAndMultiWord() {
        assertTrue(item.matches("WATCH alarm"))
        assertTrue(item.matches("read  display"))
        assertFalse(item.matches("watch upload"))
    }
}
