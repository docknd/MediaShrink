package com.docknd.mediashrink.compression

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import java.io.IOException
import kotlin.math.max
import kotlin.math.roundToInt

enum class OutputFormat(val label: String, val extension: String, val mimeType: String) {
    JPEG("JPEG", "jpg", "image/jpeg"), PNG("PNG", "png", "image/png"), WEBP("WebP", "webp", "image/webp")
}

data class CompressionResult(val uri: Uri, val originalBytes: Long, val compressedBytes: Long, val width: Int, val height: Int, val mimeType: String)

class ImageCompressor(private val context: Context) {
    suspend fun compress(source: Uri, quality: Int, maxDimension: Int, format: OutputFormat = OutputFormat.JPEG, onProgress: suspend (String) -> Unit = {}): CompressionResult {
        require(quality in 10..100)
        require(maxDimension in 256..8192)
        val resolver = context.contentResolver
        val originalBytes = resolver.openAssetFileDescriptor(source, "r")?.use { it.length }?.takeIf { it > 0 } ?: 0L
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("This image could not be decoded.")
        var sample = 1
        while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDimension * 2) sample *= 2
        val decoded = resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 }) } ?: throw IOException("Unable to open the selected image.")
        var oriented: Bitmap = decoded
        var output: Bitmap = decoded
        try {
            onProgress("Preparing image")
            oriented = applyExifOrientation(source, decoded)
            output = oriented
            val scale = minOf(1f, maxDimension.toFloat() / max(oriented.width, oriented.height))
            if (scale < 1f) output = Bitmap.createScaledBitmap(oriented, (oriented.width * scale).roundToInt().coerceAtLeast(1), (oriented.height * scale).roundToInt().coerceAtLeast(1), true)
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "MediaShrink_" + System.currentTimeMillis() + "." + format.extension)
                put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
                if (Build.VERSION.SDK_INT >= 29) { put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MediaShrink"); put(MediaStore.Images.Media.IS_PENDING, 1) }
            }
            val destination = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: throw IOException("Could not create the compressed image.")
            try {
                onProgress("Compressing image")
                @Suppress("DEPRECATION")
                val compressFormat = when (format) {
                    OutputFormat.JPEG -> Bitmap.CompressFormat.JPEG
                    OutputFormat.PNG -> Bitmap.CompressFormat.PNG
                    OutputFormat.WEBP -> if (Build.VERSION.SDK_INT >= 30) { if (output.hasAlpha()) Bitmap.CompressFormat.WEBP_LOSSLESS else Bitmap.CompressFormat.WEBP_LOSSY } else Bitmap.CompressFormat.WEBP
                }
                val ok = resolver.openOutputStream(destination, "w")?.use { output.compress(compressFormat, quality, it) } ?: false
                if (!ok) throw IOException("Image compression failed.")
                if (Build.VERSION.SDK_INT >= 29) resolver.update(destination, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
                val bytes = resolver.openAssetFileDescriptor(destination, "r")?.use { it.length } ?: 0L
                return CompressionResult(destination, originalBytes, bytes, output.width, output.height, format.mimeType)
            } catch (error: Exception) { resolver.delete(destination, null, null); throw error }
        } finally {
            if (output !== decoded && output !== oriented) output.recycle()
            if (oriented !== decoded) oriented.recycle()
            if (!decoded.isRecycled) decoded.recycle()
        }
    }
    private fun applyExifOrientation(uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = context.contentResolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) } ?: ExifInterface.ORIENTATION_NORMAL
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.postRotate(90f); matrix.postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.postRotate(270f); matrix.postScale(-1f, 1f) }
            }
            if (matrix.isIdentity) bitmap else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (_: Exception) { bitmap }
    }
}