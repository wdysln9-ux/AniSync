package com.anisync.android.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.anisync.android.BuildConfig
import java.io.File
import java.io.RandomAccessFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Small, private, on-device diagnostic log.
 *
 * Android restricts access to system-wide logcat in normal release apps, so this
 * stores events emitted by AniSync itself and uncaught Kotlin/Java exceptions.
 */
object DiagnosticLog {
    private const val MAX_BYTES = 512 * 1024L
    private const val KEEP_BYTES = 384 * 1024L
    @Volatile private var appContext: Context? = null
    private val lock = Any()
    private val asyncWriter = Executors.newSingleThreadExecutor { task -> Thread(task, "AniSync-DiagnosticLog").apply { isDaemon = true } }

    fun initialize(context: Context) {
        appContext = context.applicationContext
        append("AniSync", "I", "Application started")
    }

    fun append(tag: String, level: String, message: String, throwable: Throwable? = null) {
        val context = appContext ?: return
        runCatching {
            synchronized(lock) {
                val directory = File(context.filesDir, "diagnostics")
                if (!directory.exists()) directory.mkdirs()
                val file = File(directory, "anisync.log")
                val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
                val entry = buildString {
                    append(stamp).append(' ').append(level).append('/').append(tag)
                    append(" [").append(Thread.currentThread().name).append(']')
                    append(": ").append(redact(message)).append('\n')
                    throwable?.let { append(redact(it.stackTraceToString())).append('\n') }
                }
                file.appendText(entry)
                if (file.length() > MAX_BYTES) {
                    RandomAccessFile(file, "rw").use { raf ->
                        val start = (raf.length() - KEEP_BYTES).coerceAtLeast(0L)
                        val tail = ByteArray((raf.length() - start).toInt())
                        raf.seek(start)
                        raf.readFully(tail)
                        raf.setLength(0)
                        raf.write(tail)
                    }
                }
            }
        }
    }

    /** Queues non-critical telemetry so player/audio callback threads never wait on disk I/O. */
    fun appendAsync(tag: String, level: String, message: String, throwable: Throwable? = null) {
        runCatching { asyncWriter.execute { append(tag, level, message, throwable) } }
    }

    /** Lightweight heap snapshot at meaningful diagnostic checkpoints only. */
    fun appendMemorySnapshot(reason: String) {
        val runtime = Runtime.getRuntime()
        val used = runtime.totalMemory() - runtime.freeMemory()
        append("Memory", "I", "snapshot reason=${reason} heapUsed=${used / 1024}KB " +
            "heapAllocated=${runtime.totalMemory() / 1024}KB heapMax=${runtime.maxMemory() / 1024}KB " +
            "nativeHeap=${android.os.Debug.getNativeHeapAllocatedSize() / 1024}KB")
    }

    fun reportText(context: Context, extraStackTrace: String? = null): String {
        val stored = File(context.filesDir, "diagnostics/anisync.log")
        return buildString {
            append("AniSync diagnostic report\n")
            append(AppInfo.formatted()).append('\n')
            append("Build type: ").append(if (BuildConfig.DEBUG) "debug" else "release").append('\n')
            append("System logcat is not included; Android restricts it for release apps.\n")
            if (!extraStackTrace.isNullOrBlank()) {
                append("\n--- Crash stack trace ---\n")
                append(redact(extraStackTrace)).append('\n')
            }
            append("\n--- AniSync event log ---\n")
            append(stored.takeIf { it.exists() }?.readText() ?: "No app log entries yet.")
        }
    }

    fun share(context: Context): Boolean = runCatching {
        val directory = File(context.cacheDir, "diagnostic-logs").apply { mkdirs() }
        val export = File(directory, "anisync-logs.txt")
        export.writeText(reportText(context))
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            export
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, "AniSync diagnostic log", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Share AniSync logs").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)

    private fun redact(value: String): String = value
        .replace(Regex("(?i)(authorization|bearer|access[_-]?token|refresh[_-]?token|token|password|passwd|session|api[_-]?key|client[_-]?secret|cookie)([\\s:=]+)(?:bearer[\\s]+)?[^\\s&]+")) { match ->
            "${match.groupValues[1]}${match.groupValues[2]}<redacted>"
        }
        .replace(Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"), "<email>")
}
