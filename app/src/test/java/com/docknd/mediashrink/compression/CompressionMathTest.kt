package com.docknd.mediashrink.compression

import org.junit.Assert.assertEquals
import org.junit.Test

class CompressionMathTest {
    @Test fun savingsAreNonNegative() {
        assertEquals(600L, CompressionMath.savedBytes(1_000L, 400L))
        assertEquals(0L, CompressionMath.savedBytes(400L, 1_000L))
        assertEquals(0L, CompressionMath.savedBytes(-1L, 10L))
        assertEquals(0L, CompressionMath.savedBytes(100L, -1L))
        assertEquals(0L, CompressionMath.savedBytes(Long.MIN_VALUE, Long.MAX_VALUE))
    }

    @Test fun percentageHandlesNormalAndInvalidInputs() {
        assertEquals(60, CompressionMath.savedPercent(1_000L, 400L))
        assertEquals(0, CompressionMath.savedPercent(0L, 400L))
        assertEquals(0, CompressionMath.savedPercent(-1L, 400L))
        assertEquals(0, CompressionMath.savedPercent(400L, 500L))
        assertEquals(0, CompressionMath.savedPercent(400L, 400L))
        assertEquals(0, CompressionMath.savedPercent(100L, -1L))
        assertEquals(100, CompressionMath.savedPercent(100L, 0L))
    }

    @Test fun outputFormatsHaveMatchingExtensionsAndMimeTypes() {
        assertEquals("jpg", OutputFormat.JPEG.extension)
        assertEquals("image/jpeg", OutputFormat.JPEG.mimeType)
        assertEquals("png", OutputFormat.PNG.extension)
        assertEquals("image/png", OutputFormat.PNG.mimeType)
        assertEquals("webp", OutputFormat.WEBP.extension)
        assertEquals("image/webp", OutputFormat.WEBP.mimeType)
    }

    @Test fun formatsByteSizes() {
        assertEquals("0 B", CompressionMath.formatBytes(0L))
        assertEquals("512 B", CompressionMath.formatBytes(512L))
        assertEquals("1.0 KB", CompressionMath.formatBytes(1_024L))
        assertEquals("1.0 MB", CompressionMath.formatBytes(1_048_576L))
        assertEquals("1.0 MB", CompressionMath.formatBytes(1_048_575L))
        assertEquals("1.0 GB", CompressionMath.formatBytes(1_073_741_823L))
        assertEquals("8.0 EB", CompressionMath.formatBytes(Long.MAX_VALUE))
        assertEquals("—", CompressionMath.formatBytes(-1L))
    }
}
