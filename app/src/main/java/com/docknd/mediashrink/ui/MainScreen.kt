package com.docknd.mediashrink.ui
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.docknd.mediashrink.compression.CompressionMath
import com.docknd.mediashrink.compression.ImageCompressor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MainScreen() {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var selected by remember { mutableStateOf<Uri?>(null) }
    var quality by remember { mutableIntStateOf(80) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Choose a photo to create a smaller copy.") }
    var resultUri by remember { mutableStateOf<Uri?>(null) }
    var originalSize by remember { mutableLongStateOf(0L) }
    var compressedSize by remember { mutableLongStateOf(0L) }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selected=uri; resultUri=null
        status=if (uri==null) "No image selected." else "Image selected. Adjust quality and compress."
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), verticalArrangement=Arrangement.spacedBy(18.dp)) {
        Text("DOCKND",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,letterSpacing=3.sp)
        Text("MediaShrink",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold)
        Text("Smaller images. Kept on your device.")
        Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("IMAGE COMPRESSION",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
                Text(status,style=MaterialTheme.typography.bodyLarge)
                OutlinedButton(onClick={picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))},enabled=!busy) {
                    Text(if(selected==null) "Choose image" else "Choose another")
                }
                Text("JPEG quality: $quality%",fontWeight=FontWeight.SemiBold)
                Slider(value=quality.toFloat(),onValueChange={quality=it.toInt()},valueRange=10f..100f,enabled=!busy)
                Button(onClick={
                    val input=selected ?: return@Button
                    busy=true; status="Starting compression…"
                    scope.launch {
                        try {
                            val result=withContext(Dispatchers.IO) {
                                ImageCompressor(context).compress(input,quality,2560) { message ->
                                    withContext(Dispatchers.Main) { status=message }
                                }
                            }
                            resultUri=result.uri; originalSize=result.originalBytes; compressedSize=result.compressedBytes
                            status="Compressed copy saved to Pictures/MediaShrink."
                        } catch (error: Exception) { status=error.message ?: "Compression failed. Try another image." }
                        finally { busy=false }
                    }
                },enabled=selected!=null && !busy,modifier=Modifier.fillMaxWidth()) {
                    if(busy) CircularProgressIndicator(Modifier.size(18.dp),strokeWidth=2.dp) else Text("Compress image")
                }
            }
        }
        resultUri?.let { output ->
            Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("YOUR RESULT",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
                    Text("Original: ${CompressionMath.formatBytes(originalSize)}")
                    Text("Compressed: ${CompressionMath.formatBytes(compressedSize)}")
                    Text("Saved: ${CompressionMath.formatBytes(CompressionMath.savedBytes(originalSize,compressedSize))} (${CompressionMath.savedPercent(originalSize,compressedSize)}%)")
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick={
                            val send=Intent(Intent.ACTION_SEND).apply { type="image/jpeg"; putExtra(Intent.EXTRA_STREAM,output); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                            context.startActivity(Intent.createChooser(send,"Share compressed image"))
                        }) { Text("Share") }
                        OutlinedButton(onClick={
                            val view=Intent(Intent.ACTION_VIEW).apply { setDataAndType(output,"image/jpeg"); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                            runCatching { context.startActivity(view) }.onFailure { Toast.makeText(context,"No image viewer found.",Toast.LENGTH_SHORT).show() }
                        }) { Text("View") }
                    }
                }
            }
        }
        Text("Private by design",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
        Text("Images are processed on this device. MediaShrink does not upload photos or require an account.")
        Text("Original files are never overwritten.",style=MaterialTheme.typography.bodySmall)
    }
}
