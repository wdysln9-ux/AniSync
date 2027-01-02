package com.anisync.android.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.anisync.android.cloudstream.CloudStreamPlugin
import com.anisync.android.cloudstream.CloudStreamRepository
import com.anisync.android.cloudstream.CloudStreamRepositoryManager
import com.anisync.android.cloudstream.CloudStreamRuntime
import com.anisync.android.util.SubtitleTranslationUtils
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.anisync.android.util.GeminiSubtitleTranslation
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CloudStreamSettingsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val manager = remember(context) { CloudStreamRepositoryManager(context) }
    val scope = rememberCoroutineScope()
    var repositories by remember { mutableStateOf<List<CloudStreamRepository>>(emptyList()) }
    var installed by remember { mutableStateOf(manager.installedIds()) }
    var repositoryUrl by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var mlKitModelDownloaded by remember { mutableStateOf(false) }
    var mlKitModelDownloading by remember { mutableStateOf(false) }
    var mlKitModelError by remember { mutableStateOf<String?>(null) }
    var geminiApiKey by remember { mutableStateOf(GeminiSubtitleTranslation.apiKey(context)) }
    var geminiModel by remember { mutableStateOf(GeminiSubtitleTranslation.model(context)) }
    var geminiModels by remember { mutableStateOf(listOf(geminiModel to geminiModel)) }
    var geminiModelsExpanded by remember { mutableStateOf(false) }
    var geminiKeyVisible by remember { mutableStateOf(false) }
    var geminiLoadingModels by remember { mutableStateOf(false) }
    var geminiError by remember { mutableStateOf<String?>(null) }
    var geminiSaved by remember { mutableStateOf(false) }
    val priorityPrefs = remember(context) { context.getSharedPreferences("cloudstream_provider_priority", 0) }
    var priorityProviders by remember { mutableStateOf<List<String>>(emptyList()) }
    fun refreshProviderPriority() {
        scope.launch {
            val available = withContext(kotlinx.coroutines.Dispatchers.IO) {
                CloudStreamRuntime.providers().filter { p ->
                    (p["types"] as? List<*>).orEmpty().none { it?.toString()?.contains("adult", true) == true || it?.toString()?.contains("hentai", true) == true }
                }.mapNotNull { it["name"]?.toString()?.takeIf(String::isNotBlank) }.distinct()
            }
            val rawOrder = priorityPrefs.getString("order", "").orEmpty()
            // Accept legacy separators, then canonicalize against providers that are
            // actually registered right now. Persist the cleaned order so removed
            // extension providers cannot poison later reorder operations.
            val saved = when {
                rawOrder.contains('\u001F') -> rawOrder.split('\u001F')
                rawOrder.contains("\\u001F") -> rawOrder.split("\\u001F")
                rawOrder.isBlank() -> emptyList()
                else -> listOf(rawOrder)
            }.filter(String::isNotBlank).distinct()
            val cleaned = saved.filter { it in available } + available.filterNot { it in saved }
            priorityPrefs.edit().putString("order", cleaned.joinToString("\u001F")).apply()
            priorityProviders = cleaned
        }
    }
    fun moveProvider(name: String, direction: Int) {
        // Reorder only the current, already-synchronized list. Never reread stale
        // preference entries here: they may refer to an extension that was removed.
        val current = priorityProviders.toMutableList()
        val from = current.indexOf(name)
        if (from < 0 || current.isEmpty()) return
        val to = (from + direction).coerceIn(0, current.lastIndex)
        if (from == to) return
        val item = current.removeAt(from)
        current.add(to, item)
        priorityProviders = current
        priorityPrefs.edit().putString("order", current.joinToString("\u001F")).apply()
    }

    fun refresh() {
        scope.launch {
            loading = true
            error = null
            try { repositories = manager.allRepositories() }
            catch (t: Throwable) { error = t.message ?: "Gagal memuat repository" }
            finally { loading = false }
        }
    }
    LaunchedEffect(Unit) {
        refresh()
        refreshProviderPriority()
        mlKitModelDownloaded = withContext(kotlinx.coroutines.Dispatchers.IO) {
            SubtitleTranslationUtils.isIndonesianModelDownloaded()
        }
    }

    fun downloadMlKitModel() {
        scope.launch {
            mlKitModelDownloading = true
            mlKitModelError = null
            try {
                withContext(kotlinx.coroutines.Dispatchers.IO) {
                    SubtitleTranslationUtils.downloadIndonesianModel()
                }
                mlKitModelDownloaded = true
            } catch (t: Throwable) {
                mlKitModelError = t.cause?.message ?: t.message ?: "Gagal mengunduh model"
            } finally {
                mlKitModelDownloading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Provider") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah repository")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Tambahkan URL repo.json CloudStream untuk melihat dan memasang extension dari semua kategori. Pasang extension dari repository yang kamu percaya.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Model terjemahan offline", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Model Inggris–Indonesia ML Kit digunakan untuk menampilkan terjemahan lokal lebih dahulu. Model hanya diunduh saat kamu menekan tombol di bawah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        when {
                            mlKitModelDownloading -> {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                    Text("Mengunduh dan memasang model…")
                                }
                                Text(
                                    "Google ML Kit tidak menyediakan persentase unduhan untuk API ini, jadi proses ditampilkan dengan indikator berjalan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            mlKitModelDownloaded -> Text("Model Inggris–Indonesia sudah terpasang.", color = MaterialTheme.colorScheme.primary)
                            else -> Text("Model belum diunduh.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        mlKitModelError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(
                            enabled = !mlKitModelDownloading && !mlKitModelDownloaded,
                            onClick = { downloadMlKitModel() }
                        ) {
                            if (mlKitModelDownloading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Download, contentDescription = null)
                            }
                            Text(if (mlKitModelDownloaded) "Model sudah terpasang" else "Unduh model Inggris–Indonesia")
                        }
                    }
                }
            }
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Gemini untuk terjemahan subtitle", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Jika API key dipasang, Gemini menjadi penerjemah utama setelah ML Kit. Jika kuota habis, terkena rate limit, atau permintaan gagal, AniSync otomatis kembali ke Google Translate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = geminiApiKey,
                            onValueChange = { geminiApiKey = it; geminiSaved = false; geminiError = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Google Gemini API key") },
                            placeholder = { Text("Masukkan API key") },
                            visualTransformation = if (geminiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { geminiKeyVisible = !geminiKeyVisible }) {
                                    Icon(
                                        if (geminiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (geminiKeyVisible) "Sembunyikan API key" else "Tampilkan API key"
                                    )
                                }
                            }
                        )
                        Box(Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = geminiModels.firstOrNull { it.first == geminiModel }?.second ?: geminiModel,
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                singleLine = true,
                                label = { Text("Model Gemini") },
                                trailingIcon = {
                                    TextButton(onClick = { geminiModelsExpanded = true }) { Text("Pilih") }
                                }
                            )
                            DropdownMenu(
                                expanded = geminiModelsExpanded,
                                onDismissRequest = { geminiModelsExpanded = false }
                            ) {
                                geminiModels.forEach { (name, displayName) ->
                                    DropdownMenuItem(
                                        text = { Text(displayName) },
                                        onClick = { geminiModel = name; geminiModelsExpanded = false; geminiSaved = false }
                                    )
                                }
                            }
                        }
                        Text(
                            "Daftar model diambil langsung dari Gemini API dan hanya menampilkan model yang mendukung generateContent.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        geminiError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                        if (geminiSaved) {
                            Text(
                                if (geminiApiKey.isBlank()) "Gemini dinonaktifkan. Terjemahan memakai Google Translate setelah ML Kit."
                                else "API key dan model tersimpan dengan aman di perangkat.",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            TextButton(
                                enabled = geminiApiKey.isNotBlank() && !geminiLoadingModels,
                                onClick = {
                                    scope.launch {
                                        geminiLoadingModels = true
                                        geminiError = null
                                        try {
                                            val fetched = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                GeminiSubtitleTranslation.availableModels(geminiApiKey.trim())
                                            }
                                            geminiModels = fetched
                                            if (fetched.none { it.first == geminiModel }) {
                                                geminiModel = fetched.firstOrNull()?.first ?: geminiModel
                                            }
                                            if (fetched.isEmpty()) geminiError = "Tidak ada model Gemini yang mendukung generateContent."
                                        } catch (t: Throwable) {
                                            geminiError = t.cause?.message ?: t.message ?: "Gagal mengambil daftar model."
                                        } finally {
                                            geminiLoadingModels = false
                                        }
                                    }
                                }
                            ) {
                                if (geminiLoadingModels) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Default.Refresh, contentDescription = null)
                                Text("Muat model")
                            }
                            Button(
                                enabled = !geminiLoadingModels,
                                onClick = {
                                    try {
                                        GeminiSubtitleTranslation.save(context, geminiApiKey, geminiModel)
                                        geminiSaved = true
                                        geminiError = null
                                    } catch (t: Throwable) {
                                        geminiError = t.message ?: "Gagal menyimpan konfigurasi aman."
                                        geminiSaved = false
                                    }
                                }
                            ) { Text("Simpan") }
                        }
                    }
                }
            }
            if (priorityProviders.isNotEmpty()) {
                item {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Prioritas Auto Resolve", style = MaterialTheme.typography.titleMedium)
                            Text("Provider paling atas akan dicoba lebih dulu. Gunakan tombol untuk mengubah urutannya.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            priorityProviders.forEachIndexed { index, name ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${index + 1}. $name", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    TextButton(enabled = index > 0, onClick = { moveProvider(name, -1) }) { Text("Naik") }
                                    TextButton(enabled = index < priorityProviders.lastIndex, onClick = { moveProvider(name, 1) }) { Text("Turun") }
                                }
                            }
                        }
                    }
                }
            }
            if (loading) item { CircularProgressIndicator() }
            error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error) } }
            if (repositories.isEmpty() && !loading) {
                item { Text("Belum ada repository. Tekan + untuk menambahkan repo.json.") }
            }
            items(repositories, key = { it.url }) { repository ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(repository.name, style = MaterialTheme.typography.titleMedium)
                                Text(repository.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                manager.removeRepository(repository.url)
                                repositories = repositories.filterNot { it.url == repository.url }
                            }) { Icon(Icons.Default.Delete, contentDescription = "Hapus repository") }
                        }
                        Text("${repository.plugins.size} extension tersedia", style = MaterialTheme.typography.labelMedium)
                        repository.plugins.forEach { plugin ->
                            CloudStreamPluginRow(
                                plugin = plugin,
                                isInstalled = installed.contains(plugin.installId),
                                onInstall = {
                                    scope.launch {
                                        loading = true
                                        error = null
                                        try {
                                            manager.install(plugin)
                                            installed = manager.installedIds()
                                            refreshProviderPriority()
                                        } catch (t: Throwable) { error = t.message ?: "Gagal memasang extension" }
                                        finally { loading = false }
                                    }
                                },
                                onUninstall = {
                                    manager.uninstall(plugin)
                                    installed = manager.installedIds()
                                    refreshProviderPriority()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah repository") },
            text = {
                OutlinedTextField(
                    value = repositoryUrl,
                    onValueChange = { repositoryUrl = it },
                    label = { Text("URL repo.json") },
                    placeholder = { Text("https://example.com/repo.json") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    enabled = repositoryUrl.isNotBlank() && !loading,
                    onClick = {
                        val value = repositoryUrl.trim()
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                val repo = manager.addRepository(value)
                                repositories = (repositories.filterNot { it.url == repo.url } + repo)
                                repositoryUrl = ""
                                showAddDialog = false
                            } catch (t: Throwable) { error = t.message ?: "Repository tidak valid" }
                            finally { loading = false }
                        }
                    }
                ) { Text("Tambah") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun CloudStreamPluginRow(
    plugin: CloudStreamPlugin,
    isInstalled: Boolean,
    onInstall: () -> Unit,
    onUninstall: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(plugin.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                listOfNotNull(plugin.language, plugin.types.joinToString().takeIf { it.isNotBlank() }, "v${plugin.version}").joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (isInstalled) {
            TextButton(onClick = onUninstall) { Text("Hapus") }
        } else {
            TextButton(onClick = onInstall) {
                Icon(Icons.Default.Download, contentDescription = null)
                Text("Pasang")
            }
        }
    }
}
