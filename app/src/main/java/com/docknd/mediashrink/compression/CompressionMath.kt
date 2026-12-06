package com.docknd.mediashrink.compression
import kotlin.math.roundToInt
object CompressionMath {
    fun savedBytes(original: Long, compressed: Long): Long = (original - compressed).coerceAtLeast(0L)
    fun savedPercent(original: Long, compressed: Long): Int {
        if (original <= 0L || compressed >= original) return 0
        return (((original-compressed).toDouble()/original.toDouble())*100.0).roundToInt().coerceIn(0,100)
    }
    fun formatBytes(bytes: Long): String {
        if (bytes < 0L) return "—"
        if (bytes < 1024L) return "$bytes B"
        val units=listOf("KB","MB","GB","TB")
        var value=bytes.toDouble(); var unit=-1
        do { value/=1024.0; unit++ } while (value>=1024.0 && unit<units.lastIndex)
        return String.format(java.util.Locale.UK,"%.1f %s",value,units[unit])
    }
}
