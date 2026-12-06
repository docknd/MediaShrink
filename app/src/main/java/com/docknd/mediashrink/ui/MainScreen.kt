package com.docknd.mediashrink.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.docknd.mediashrink.compression.CompressionMath
import com.docknd.mediashrink.compression.ImageCompressor
import com.docknd.mediashrink.data.HistoryEntry
import com.docknd.mediashrink.data.HistoryStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { context.getSharedPreferences("mediashrink_settings", Context.MODE_PRIVATE) }
    val historyStore = remember { HistoryStore(context) }
    var selected by remember { mutableStateOf<Uri?>(null) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var quality by remember { mutableIntStateOf(preferences.getInt("quality", 80).coerceIn(10, 100)) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Choose a photo to create a smaller copy.") }
    var resultUri by remember { mutableStateOf<Uri?>(null) }
    var originalSize by remember { mutableLongStateOf(0L) }
    var compressedSize by remember { mutableLongStateOf(0L) }
    var history by remember { mutableStateOf(historyStore.load()) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selected = uri
        resultUri = null
        preview = null
        status = if (uri == null) "No image selected." else "Image selected. Adjust quality and compress."
    }

    LaunchedEffect(selected) {
        val uri = selected ?: return@LaunchedEffect
        preview = withContext(Dispatchers.IO) { decodePreview(context, uri) }
    }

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
                Text("IMAGE COMPRESSION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(status, style = MaterialTheme.typography.bodyLarge)
                preview?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Selected image preview",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !busy
                ) { Text(if (selected == null) "Choose image" else "Choose another") }
                Text("JPEG quality: $quality%", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = quality.toFloat(),
                    onValueChange = { quality = it.toInt() },
                    onValueChangeFinished = { preferences.edit().putInt("quality", quality).apply() },
                    valueRange = 10f..100f,
                    enabled = !busy
                )
                Text("Maximum output dimension: 2560 px", style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        val input = selected ?: return@Button
                        val selectedQuality = quality
                        busy = true
                        status = "Starting compression…"
                        scope.launch {
                            try {
                                val result = withContext(Dispatchers.IO) {
                                    ImageCompressor(context).compress(input, selectedQuality, 2560) { message ->
                                        withContext(Dispatchers.Main) { status = message }
                                    }
                                }
                                resultUri = result.uri
                                originalSize = result.originalBytes
                                compressedSize = result.compressedBytes
                                status = "Compressed copy saved to Pictures/MediaShrink."
                                val entry = HistoryEntry(result.uri.toString(), result.originalBytes, result.compressedBytes, System.currentTimeMillis())
                                historyStore.add(entry)
                                history = historyStore.load()
                            } catch (error: Exception) {
                                status = error.message ?: "Compression failed. Try another image."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = selected != null && !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Compress image")
                }
            }
        }

        resultUri?.let { output ->
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR RESULT", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Original: ${CompressionMath.formatBytes(originalSize)}")
                    Text("Compressed: ${CompressionMath.formatBytes(compressedSize)}")
                    Text(
                        "Saved: ${CompressionMath.formatBytes(CompressionMath.savedBytes(originalSize, compressedSize))} " +
                            "(${CompressionMath.savedPercent(originalSize, compressedSize)}%)"
                    )
                    if (compressedSize >= originalSize && originalSize > 0L) {
                        Text("This image did not become smaller at the selected quality.", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, output)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(send, "Share compressed image"))
                        }) { Text("Share") }
                        OutlinedButton(onClick = {
                            val view = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(output, "image/jpeg")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            runCatching { context.startActivity(view) }.onFailure {
                                Toast.makeText(context, "No image viewer found.", Toast.LENGTH_SHORT).show()
                            }
                        }) { Text("View") }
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
                    }, enabled = history.isNotEmpty()) { Text("Clear") }
                }
                if (history.isEmpty()) {
                    Text("Your recent compressions will appear here.", style = MaterialTheme.typography.bodySmall)
                } else {
                    history.take(10).forEach { entry ->
                        HorizontalDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.createdAt)),
                                style = MaterialTheme.typography.labelMedium)
                            Text("${CompressionMath.formatBytes(entry.originalBytes)} → ${CompressionMath.formatBytes(entry.compressedBytes)}",
                                style = MaterialTheme.typography.bodyMedium)
                            Text("Saved ${CompressionMath.savedPercent(entry.originalBytes, entry.compressedBytes)}%",
                                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("PRIVACY & SETTINGS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Preferred quality: $quality% (saved on this device)")
                Text("Images are processed locally. MediaShrink does not upload photos or require an account.")
                Text("Original files are never overwritten. JPEG output flattens transparency.", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("MediaShrink 1.0 • DOCKND", style = MaterialTheme.typography.labelSmall)
    }
}

private fun decodePreview(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > 1200 || bounds.outHeight / sample > 1200) sample *= 2
        resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }
    }.getOrNull()
}
