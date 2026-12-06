package com.docknd.mediashrink.compression

import kotlin.math.roundToInt

object CompressionMath {
    fun savedBytes(original: Long, compressed: Long): Long {
        if (original <= 0L || compressed < 0L || compressed >= original) return 0L
        return original - compressed
    }

    fun savedPercent(original: Long, compressed: Long): Int {
        if (original <= 0L || compressed < 0L || compressed >= original) return 0
        return (((original - compressed).toDouble() / original.toDouble()) * 100.0)
            .roundToInt().coerceIn(0, 100)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 0L) return "—"
        if (bytes < 1024L) return "$bytes B"

        val units = listOf("B", "KB", "MB", "GB", "TB", "PB", "EB")
        var value = bytes.toDouble()
        var unit = 0
        while (value >= 1024.0 && unit < units.lastIndex) {
            value /= 1024.0
            unit++
        }
        if (unit < units.lastIndex && (value * 10.0).roundToInt() >= 10240) {
            value /= 1024.0
            unit++
        }
        return String.format(java.util.Locale.UK, "%.1f %s", value, units[unit])
    }
}
