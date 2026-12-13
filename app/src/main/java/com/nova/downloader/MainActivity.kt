package com.nova.downloader

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.URLUtil
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101827)
private val Panel = Color(0xFF1B2940)
private val Cyan = Color(0xFF36D6C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp() }
    }
}

@Composable
fun NovaApp() {
    val context = LocalContext.current
    var url by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("Home") }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, background = Navy, surface = Panel,
        onPrimary = Navy, onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("NOVA", color = Cyan, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(8.dp))
                    Text("DOWNLOADER", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text("Download what you can access.", color = Color.LightGray, fontSize = 14.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Home", "My Library").forEach { item ->
                        FilterChip(
                            selected = section == item,
                            onClick = { section = item },
                            label = { Text(item) }
                        )
                    }
                }

                if (section == "Home") {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Link, contentDescription = null, tint = Cyan)
                                Spacer(Modifier.width(8.dp))
                                Text("Direct link downloader", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            OutlinedTextField(
                                value = url, onValueChange = { url = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Paste direct media URL") },
                                placeholder = { Text("https://example.com/video.mp4") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = fileName, onValueChange = { fileName = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("File name (optional)") },
                                singleLine = true
                            )
                            Button(
                                onClick = { startDownload(context, url.trim(), fileName.trim()) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("START DOWNLOAD")
                            }
                            Text("Works with direct HTTP/HTTPS file links. Some websites use protected or dynamic streams that cannot be downloaded as direct files.", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }

                    Text("QUICK ACCESS", color = Cyan, fontWeight = FontWeight.Bold)
                    PlatformTile("YouTube", "Open official YouTube", "https://www.youtube.com", context)
                    PlatformTile("Facebook", "Open Facebook", "https://www.facebook.com", context)
                    PlatformTile("Instagram", "Open Instagram", "https://www.instagram.com", context)
                    PlatformTile("TikTok", "Open TikTok", "https://www.tiktok.com", context)
                    PlatformTile("X", "Open X", "https://x.com", context)
                } else {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = Cyan, modifier = Modifier.size(34.dp))
                            Text("Your downloaded files", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Downloads are saved in your device's Downloads folder. Open the system Downloads app to view and play them.", color = Color.LightGray)
                            Button(onClick = {
                                val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
                                runCatching { context.startActivity(intent) }.onFailure {
                                    Toast.makeText(context, "Open the Downloads app from your phone", Toast.LENGTH_LONG).show()
                                }
                            }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("OPEN DOWNLOADS")
                            }
                        }
                    }
                }

                Text("NOVA Downloader • v1.0", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun PlatformTile(title: String, subtitle: String, url: String, context: Context) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
            }
            OutlinedButton(onClick = { openWeb(context, url) }) { Text("OPEN") }
        }
    }
}

private fun startDownload(context: Context, url: String, customName: String) {
    if (!(url.startsWith("https://") || url.startsWith("http://"))) {
        Toast.makeText(context, "Enter a valid http or https direct link", Toast.LENGTH_LONG).show()
        return
    }
    try {
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(if (customName.isNotBlank()) customName else URLUtil.guessFileName(url, null, null))
            .setDescription("Downloading with NOVA Downloader")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                if (customName.isNotBlank()) customName else URLUtil.guessFileName(url, null, null))
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        manager.enqueue(request)
        Toast.makeText(context, "Download added. Check notifications.", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Could not start download: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

private fun openWeb(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "No browser found", Toast.LENGTH_SHORT).show() }
}