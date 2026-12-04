package io.github.batmancpu.watchcompanion
import org.junit.Assert.*
import org.junit.Test

class FaceCropTest {
    @Test fun coverAndPanStayInsideImage() {
        for (z in listOf(1f, 2f, 5f)) for (x in listOf(-1f, 0f, 1f)) for (y in listOf(-1f, 0f, 1f)) {
            val rect = FaceLab.cropRect(800, 450, 240f, 285f, FaceCrop(z,x,y))
            assertTrue(rect.left <= 0.01f && rect.top <= 0.01f)
            assertTrue(rect.left + rect.width >= 239.99f)
            assertTrue(rect.top + rect.height >= 284.99f)
        }
    }
    @Test fun portraitAndLandscapeShareTheSameTarget() {
        val portrait = FaceLab.cropRect(300, 900, 240f, 285f, FaceCrop())
        val landscape = FaceLab.cropRect(900, 300, 240f, 285f, FaceCrop())
        assertEquals(240f, portrait.width, 0.01f)
        assertEquals(285f, landscape.height, 0.01f)
    }
}
