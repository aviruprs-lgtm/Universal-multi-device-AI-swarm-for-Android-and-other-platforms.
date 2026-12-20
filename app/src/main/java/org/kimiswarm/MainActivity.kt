package org.kimiswarm

import android.os.Bundle
import android.os.Build
import android.app.ActivityManager
import android.content.Context
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import android.os.Environment
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SwarmApp() }
    }
}

private enum class Page(val label: String) { Home("Overview"), Models("Models"), Devices("Devices"), Storage("Storage"), Docs("Guide") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwarmApp() {
    var page by remember { mutableStateOf(Page.Home) }
    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF315B91))) {
        Scaffold(
            topBar = { TopAppBar(title = { Column {
                Text("Kimi Swarm", fontWeight = FontWeight.Bold)
                Text("Universal multi-device AI runtime", style = MaterialTheme.typography.labelSmall)
            }}) },
            bottomBar = {
                NavigationBar {
                    Page.values().forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = { Icon(when(item) {
                                Page.Home -> Icons.Default.Dashboard
                                Page.Models -> Icons.Default.Memory
                                Page.Devices -> Icons.Default.Devices
                                Page.Storage -> Icons.Default.Storage
                                Page.Docs -> Icons.Default.MenuBook
                            }, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                Page.Home -> Overview(Modifier.padding(padding))
                Page.Models -> ModelsScreen(Modifier.padding(padding))
                Page.Devices -> DevicesScreen(Modifier.padding(padding))
                Page.Storage -> StorageScreen(Modifier.padding(padding))
                Page.Docs -> GuideScreen(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Overview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val metrics = remember { deviceMetrics(context) }
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Your device", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { MetricCard("Android runtime", "Ready", "App shell is running. Inference engine is not yet installed.") }
        item { MetricCard("Processor", metrics.cpu, "${metrics.abi} · ${metrics.cores} logical cores") }
        item { MetricCard("Memory", metrics.ram, "Total physical memory reported by Android") }
        item { MetricCard("Storage", metrics.storage, "Available internal storage") }
        item { MetricCard("Swarm network", "Not connected", "Peer discovery and encrypted transport are planned next.") }
        item { MetricCard("Inference", "No engine installed", "The compatibility resolver will select and verify a backend.") }
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Build status", fontWeight = FontWeight.Bold)
                    Text("Milestone 1: installable Android foundation")
                    Text("This version reports device capabilities. It does not yet load or run language models.")
                }
            }
        }
    }
}

private data class DeviceMetrics(val cpu: String, val abi: String, val cores: Int, val ram: String, val storage: String)

private fun deviceMetrics(context: Context): DeviceMetrics {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val stat = StatFs(Environment.getDataDirectory().path)
    val free = stat.availableBytes / (1024.0 * 1024.0 * 1024.0)
    val total = memory.totalMem / (1024.0 * 1024.0 * 1024.0)
    val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown ABI"
    val cpu = when {
        abi.contains("arm64") -> "ARM 64-bit"
        abi.contains("armeabi") -> "ARM 32-bit"
        abi.contains("x86_64") -> "x86 64-bit"
        else -> Build.HARDWARE.ifBlank { "Unknown CPU" }
    }
    return DeviceMetrics(cpu, abi, Runtime.getRuntime().availableProcessors(),
        String.format(Locale.US, "%.1f GB", total),
        String.format(Locale.US, "%.1f GB free", free))
}

@Composable
private fun MetricCard(title: String, value: String, detail: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ModelsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var report by remember { mutableStateOf<GgufReport?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val metadata = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        val name = if (nameIndex >= 0) cursor.getString(nameIndex) else "Selected model"
                        val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else -1L
                        name to size
                    } else "Selected model" to -1L
                } ?: ("Selected model" to -1L)
                report = GgufInspector.inspect(context.contentResolver, uri, metadata.first, metadata.second)
                error = null
            } catch (e: Exception) {
                report = null
                error = e.message ?: "Could not inspect this file."
            }
        }
    }
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Model library", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Import a local model", fontWeight = FontWeight.Bold)
                    Text("Choose a GGUF file from internal storage, USB storage or a document provider.")
                    Button(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.FileOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Select model file")
                    }
                    Text("The current inspector validates the GGUF header only; it does not yet run the model.")
                }
            }
        }
        if (error != null) item { MetricCard("Import result", "Could not inspect file", error!!) }
        report?.let { model ->
            item { MetricCard("Selected file", model.fileName, if (model.sizeBytes >= 0) String.format(Locale.US, "%.2f GB", model.sizeBytes / 1_073_741_824.0) else "File size unavailable") }
            item { MetricCard("Container", model.status, "GGUF version ${model.version} · ${model.tensorCount} tensors · ${model.metadataCount} metadata entries") }
            item { MetricCard("Compatibility", "Not yet verified", model.detail) }
        }
        item { Text("Runtime candidates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(listOf("GGUF / llama.cpp", "ONNX Runtime", "ExecuTorch", "MLC / TVM", "Architecture-specific adapters")) {
            ListItem(headlineContent = { Text(it) }, supportingContent = { Text("Backend candidate · installation and runtime tests pending") }, leadingContent = { Icon(Icons.Default.Memory, null) })
        }
    }
}

@Composable
private fun DevicesScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Swarm devices", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        MetricCard("This device", "Coordinator candidate", "Role assignment will be based on measured capability and network conditions.")
        MetricCard("Other devices", "None connected", "LAN discovery, pairing and secure peer transport are not implemented in this build.")
    }
}

@Composable
private fun StorageScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Storage & downloads", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        MetricCard("Internal storage", "Available", "Device storage is measured on the Overview screen.")
        MetricCard("USB / external SSD", "Not scanned", "External storage access will use Android's Storage Access Framework.")
        MetricCard("Cloud providers", "Not connected", "Drive, OneDrive, Dropbox and S3-compatible storage require user-authorised sign-in.")
    }
}

@Composable
private fun GuideScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Project guide", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { Text("Kimi Swarm aims to coordinate AI inference across Android devices and computers. Backend and model compatibility will be detected and tested rather than assumed.") }
        item { MetricCard("Current build", "0.1.0 · Foundation", "A real Android app shell with hardware and storage capability reporting.") }
        item { MetricCard("Next milestone", "Inference backend", "Integrate a verified native runtime, then add model import and a smoke-test flow.") }
        item { Text("Important: this build does not yet contain a local LLM, distributed inference, cloud-drive integration or automatic adapter installation.") }
    }
}
