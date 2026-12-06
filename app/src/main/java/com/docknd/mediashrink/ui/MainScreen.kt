package com.docknd.mediashrink.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.docknd.mediashrink.compression.CompressionMath
import com.docknd.mediashrink.compression.ImageCompressor
import com.docknd.mediashrink.compression.OutputFormat
import com.docknd.mediashrink.data.HistoryEntry
import com.docknd.mediashrink.data.HistoryStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

private data class BatchItemResult(
    val position: Int,
    val sourceUri: Uri,
    val outputUri: Uri,
    val originalBytes: Long,
    val compressedBytes: Long,
    val mimeType: String
)

private data class BatchItemFailure(
    val position: Int,
    val message: String
)

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { context.getSharedPreferences("mediashrink_settings", Context.MODE_PRIVATE) }
    val historyStore = remember { HistoryStore(context) }
    var selected by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var comparisonSource by remember { mutableStateOf<Bitmap?>(null) }
    var comparisonOutput by remember { mutableStateOf<Bitmap?>(null) }
    var quality by remember { mutableIntStateOf(preferences.getInt("quality", 80).coerceIn(10, 100)) }
    var maxDimension by remember { mutableIntStateOf(preferences.getInt("max_dimension", 2560).coerceIn(640, 4096)) }
    var outputFormat by remember { mutableStateOf(runCatching { OutputFormat.valueOf(preferences.getString("format", "JPEG") ?: "JPEG") }.getOrDefault(OutputFormat.JPEG)) }
    var busy by remember { mutableStateOf(false) }
    var compressionJob by remember { mutableStateOf<Job?>(null) }
    var status by remember { mutableStateOf("Choose up to 50 photos to compress together.") }
    var completed by remember { mutableIntStateOf(0) }
    var results by remember { mutableStateOf<List<BatchItemResult>>(emptyList()) }
    var failures by remember { mutableStateOf<List<BatchItemFailure>>(emptyList()) }
    var history by remember { mutableStateOf(historyStore.load()) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(50)
    ) { uris ->
        selected = uris
        results = emptyList()
        failures = emptyList()
        comparisonSource = null
        comparisonOutput = null
        completed = 0
        preview = null
        status = if (uris.isEmpty()) "No images selected." else "${uris.size} image(s) selected. Adjust quality and start the batch."
    }

    LaunchedEffect(results.firstOrNull()?.outputUri) {
        val first = results.firstOrNull() ?: return@LaunchedEffect
        val pair = withContext(Dispatchers.IO) {
            decodePreview(context, first.sourceUri) to decodePreview(context, first.outputUri)
        }
        comparisonSource = pair.first
        comparisonOutput = pair.second
    }

    LaunchedEffect(selected.firstOrNull()) {
        val uri = selected.firstOrNull() ?: return@LaunchedEffect
        preview = withContext(Dispatchers.IO) { decodePreview(context, uri) }
    }

    val totalOriginal = results.sumOf { it.originalBytes }
    val totalCompressed = results.sumOf { it.compressedBytes }
    val totalSaved = CompressionMath.savedBytes(totalOriginal, totalCompressed)

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("DOCKND", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("MediaShrink", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Smaller images. Kept on your device.")

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("BATCH IMAGE COMPRESSION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(status, style = MaterialTheme.typography.bodyLarge)
                preview?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Preview of first selected image",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                if (selected.isNotEmpty()) {
                    Text("${selected.size} of 50 images selected", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (selected.isEmpty()) "Choose photos" else "Change selected photos") }

                Text("QUICK PRESETS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = quality == 60 && maxDimension == 1600,
                        onClick = { quality = 60; maxDimension = 1600; preferences.edit().putInt("quality", 60).putInt("max_dimension", 1600).apply() },
                        label = { Text("Small file") },
                        enabled = !busy
                    )
                    FilterChip(
                        selected = quality == 80 && maxDimension == 2560,
                        onClick = { quality = 80; maxDimension = 2560; preferences.edit().putInt("quality", 80).putInt("max_dimension", 2560).apply() },
                        label = { Text("Balanced") },
                        enabled = !busy
                    )
                    FilterChip(
                        selected = quality == 92 && maxDimension == 3840,
                        onClick = { quality = 92; maxDimension = 3840; preferences.edit().putInt("quality", 92).putInt("max_dimension", 3840).apply() },
                        label = { Text("High quality") },
                        enabled = !busy
                    )
                }
                Text("OUTPUT FORMAT", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutputFormat.entries.forEach { format ->
                        FilterChip(selected = outputFormat == format, onClick = { outputFormat = format; preferences.edit().putString("format", format.name).apply() }, label = { Text(format.label) }, enabled = !busy)
                    }
                }
                Text(if (outputFormat == OutputFormat.PNG) "PNG keeps transparent areas; quality is not adjustable for PNG." else if (outputFormat == OutputFormat.WEBP) "WebP uses lossless encoding for transparent images on Android 11 and newer." else "JPEG is widely compatible and flattens transparent areas.", style = MaterialTheme.typography.bodySmall)
                Text(if (outputFormat == OutputFormat.PNG) "PNG selected • lossless output" else "Quality: $quality%", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = quality.toFloat(),
                    modifier = Modifier.semantics { contentDescription = "Image compression quality" },
                    onValueChange = { quality = it.toInt() },
                    onValueChangeFinished = { preferences.edit().putInt("quality", quality).apply() },
                    valueRange = 10f..100f,
                    enabled = !busy && outputFormat != OutputFormat.PNG
                )
                Text("Maximum image dimension: $maxDimension px", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = maxDimension.toFloat(),
                    modifier = Modifier.semantics { contentDescription = "Maximum output image dimension" },
                    onValueChange = { maxDimension = (it.toInt() / 64) * 64 },
                    onValueChangeFinished = { preferences.edit().putInt("max_dimension", maxDimension).apply() },
                    valueRange = 640f..4096f,
                    enabled = !busy
                )
                Text("Resize limit is applied to the longest side. Original proportions are preserved.", style = MaterialTheme.typography.bodySmall)

                if (busy) {
                    LinearProgressIndicator(
                        progress = { if (selected.isEmpty()) 0f else completed.toFloat() / selected.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Completed $completed of ${selected.size}")
                }

                Button(
                    onClick = {
                        val inputs = selected.toList()
                        if (inputs.isEmpty()) return@Button
                        val selectedQuality = quality
                        val selectedMaxDimension = maxDimension
                        val selectedFormat = outputFormat
                        busy = true
                        completed = 0
                        results = emptyList()
                        failures = emptyList()
                        comparisonSource = null
                        comparisonOutput = null
                        status = "Preparing batch…"
                        compressionJob = scope.launch {
                            val successful = mutableListOf<BatchItemResult>()
                            val unsuccessful = mutableListOf<BatchItemFailure>()
                            try {
                                inputs.forEachIndexed { index, input ->
                                    status = "Compressing image ${index + 1} of ${inputs.size}…"
                                    try {
                                        val result = withContext(Dispatchers.IO) {
                                            ImageCompressor(context).compress(input, selectedQuality, selectedMaxDimension, selectedFormat) { message ->
                                                withContext(Dispatchers.Main) {
                                                    status = "Image ${index + 1} of ${inputs.size}: $message"
                                                }
                                            }
                                        }
                                        successful.add(BatchItemResult(index + 1, input, result.uri, result.originalBytes, result.compressedBytes, result.mimeType))
                                        historyStore.add(
                                            HistoryEntry(
                                                result.uri.toString(),
                                                result.originalBytes,
                                                result.compressedBytes,
                                                System.currentTimeMillis(),
                                                result.mimeType
                                            )
                                        )
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (error: Exception) {
                                        unsuccessful.add(
                                            BatchItemFailure(index + 1, error.message ?: "Could not compress this image.")
                                        )
                                    }
                                    completed = index + 1
                                    results = successful.toList()
                                    failures = unsuccessful.toList()
                                    history = historyStore.load()
                                }
                                status = "Finished: ${successful.size} compressed, ${unsuccessful.size} failed."
                            } catch (cancelled: CancellationException) {
                                status = "Batch cancelled. ${successful.size} image(s) were completed before cancellation."
                                throw cancelled
                            } finally {
                                busy = false
                                compressionJob = null
                            }
                        }
                    },
                    enabled = selected.isNotEmpty() && !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(if (selected.size > 1) "Compress ${selected.size} photos" else "Compress image")
                }
                if (busy) {
                    OutlinedButton(
                        onClick = { compressionJob?.cancel() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Cancel batch") }
                }
            }
        }

        if (results.isNotEmpty() || failures.isNotEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("BATCH RESULTS", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("${results.size} successful • ${failures.size} failed")
                    if (comparisonSource != null && comparisonOutput != null) {
                        Text("BEFORE & AFTER", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Original", style = MaterialTheme.typography.labelMedium)
                                Image(bitmap = comparisonSource!!.asImageBitmap(), contentDescription = "Original image before compression", modifier = Modifier.fillMaxWidth().height(130.dp), contentScale = ContentScale.Fit)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Compressed", style = MaterialTheme.typography.labelMedium)
                                Image(bitmap = comparisonOutput!!.asImageBitmap(), contentDescription = "Compressed image after compression", modifier = Modifier.fillMaxWidth().height(130.dp), contentScale = ContentScale.Fit)
                            }
                        }
                    }
                    if (results.isNotEmpty()) {
                        Text("Original total: ${CompressionMath.formatBytes(totalOriginal)}")
                        Text("Compressed total: ${CompressionMath.formatBytes(totalCompressed)}")
                        OutlinedButton(onClick = { shareImages(context, results.map { it.outputUri }, results.map { it.mimeType }.distinct().singleOrNull() ?: "image/*") }, modifier = Modifier.fillMaxWidth()) { Text("Share all ${results.size} compressed images") }
                        Text(
                            "Total saved: ${CompressionMath.formatBytes(totalSaved)} " +
                                "(${CompressionMath.savedPercent(totalOriginal, totalCompressed)}%)",
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider()
                        results.forEachIndexed { index, item ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("Image ${item.position}", fontWeight = FontWeight.SemiBold)
                                Text("${CompressionMath.formatBytes(item.originalBytes)} → ${CompressionMath.formatBytes(item.compressedBytes)}")
                                Text(
                                    "Saved ${CompressionMath.savedPercent(item.originalBytes, item.compressedBytes)}%",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { shareImage(context, item.outputUri, item.mimeType) }) { Text("Share") }
                                    OutlinedButton(onClick = { viewImage(context, item.outputUri, item.mimeType) }) { Text("View") }
                                }
                            }
                            if (index != results.lastIndex) HorizontalDivider()
                        }
                    }
                    failures.forEach { failure ->
                        Text("Image ${failure.position} failed: ${failure.message}", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("RECENT HISTORY", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        historyStore.clear()
                        history = emptyList()
                    }, enabled = history.isNotEmpty() && !busy) { Text("Clear") }
                }
                if (history.isEmpty()) {
                    Text("Your recent compressions will appear here.", style = MaterialTheme.typography.bodySmall)
                } else {
                    history.take(10).forEach { entry ->
                        HorizontalDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HistoryThumbnail(Uri.parse(entry.uri))
                            Text(
                                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.createdAt)),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                "${CompressionMath.formatBytes(entry.originalBytes)} → ${CompressionMath.formatBytes(entry.compressedBytes)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Saved ${CompressionMath.savedPercent(entry.originalBytes, entry.compressedBytes)}%",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { viewImage(context, Uri.parse(entry.uri), entry.mimeType) }) { Text("Open") }
                                TextButton(onClick = { historyStore.remove(entry.uri); history = historyStore.load() }, enabled = !busy) { Text("Remove from history") }
                            }
                        }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("PRIVACY & SETTINGS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Preferred quality: $quality% • Maximum dimension: $maxDimension px (saved on this device)")
                Text("Select up to 50 images per batch. Use presets or tune quality and resize limits. Images are processed locally; nothing is uploaded.")
                Text("Original files are never overwritten. PNG and WebP can preserve transparency; JPEG flattens it.", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("MediaShrink 1.7 • DOCKND", style = MaterialTheme.typography.labelSmall)
    }
}

private fun shareImages(context: Context, uris: List<Uri>, mimeType: String) {
    if (uris.isEmpty()) return
    val streams = ArrayList<Uri>(uris)
    val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = mimeType
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, streams)
        clipData = ClipData.newUri(context.contentResolver, "Compressed images", uris.first()).apply {
            uris.drop(1).forEach { addItem(ClipData.Item(it)) }
        }
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share compressed images"))
}

private fun shareImage(context: Context, uri: Uri, mimeType: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Share compressed image"))
}

private fun viewImage(context: Context, uri: Uri, mimeType: String) {
    val view = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(view) }.onFailure {
        Toast.makeText(context, "No image viewer found.", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun HistoryThumbnail(uri: Uri) {
    val context = LocalContext.current
    var bitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(uri) {
        bitmap = withContext(Dispatchers.IO) { decodePreview(context, uri, 160) }
    }
    bitmap?.let {
        Image(bitmap = it.asImageBitmap(), contentDescription = "Compressed image history thumbnail", modifier = Modifier.size(76.dp), contentScale = ContentScale.Crop)
    } ?: Box(Modifier.size(76.dp).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        Text("Preview", style = MaterialTheme.typography.labelSmall)
    }
}

private fun decodePreview(context: Context, uri: Uri, maxDimension: Int = 1200): Bitmap? {
    return runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) sample *= 2
        resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }
    }.getOrNull()
}
