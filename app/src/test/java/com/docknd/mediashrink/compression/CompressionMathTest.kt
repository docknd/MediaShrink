package com.docknd.mediashrink.compression
import org.junit.Assert.assertEquals
import org.junit.Test
class CompressionMathTest {
    @Test fun savingsAreNonNegative() {
        assertEquals(600L,CompressionMath.savedBytes(1000L,400L))
        assertEquals(0L,CompressionMath.savedBytes(400L,1000L))
    }
    @Test fun percentageHandlesInvalidInputs() {
        assertEquals(60,CompressionMath.savedPercent(1000L,400L))
        assertEquals(0,CompressionMath.savedPercent(0L,400L))
        assertEquals(0,CompressionMath.savedPercent(400L,500L))
    }
    @Test fun formatsByteSizes() {
        assertEquals("512 B",CompressionMath.formatBytes(512L))
        assertEquals("1.0 KB",CompressionMath.formatBytes(1024L))
        assertEquals("1.0 MB",CompressionMath.formatBytes(1048576L))
    }
}
