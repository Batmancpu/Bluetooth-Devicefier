package io.github.batmancpu.watchcompanion

import org.junit.Assert.*
import org.junit.Test

class WatchConnectionSafetyTest {
    @Test fun automaticConnectionRequiresKnownOrUnambiguousTarget() {
        assertEquals("a", WatchConnectionSafety.autoTarget(null, listOf("a")))
        assertEquals("a", WatchConnectionSafety.autoTarget(null, listOf("a", "a")))
        assertNull(WatchConnectionSafety.autoTarget(null, emptyList()))
        assertNull(WatchConnectionSafety.autoTarget(null, listOf("a", "b")))
        assertEquals("b", WatchConnectionSafety.autoTarget("b", listOf("a", "b")))
        assertNull(WatchConnectionSafety.autoTarget("b", listOf("a")))
    }

    @Test fun staleScanCallbacksAreRejected() {
        assertTrue(WatchConnectionSafety.currentScan(true, 3, 3))
        assertFalse(WatchConnectionSafety.currentScan(true, 4, 3))
        assertFalse(WatchConnectionSafety.currentScan(false, 3, 3))
    }

    @Test fun discoveryAndConnectionShareDeadline() {
        assertTrue(WatchConnectionSafety.connectionTimedOut(3, 3, "Connecting to T700Pro Max"))
        assertTrue(WatchConnectionSafety.connectionTimedOut(3, 3, "Discovering services"))
        assertFalse(WatchConnectionSafety.connectionTimedOut(3, 3, "Connected"))
        assertFalse(WatchConnectionSafety.connectionTimedOut(4, 3, "Discovering services"))
        assertFalse(WatchConnectionSafety.connectionTimedOut(3, 3, "Disconnected"))
    }
}
