package com.anisync.android.util

import android.content.Context
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executors
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Downloads an English SRT/WebVTT subtitle, translates each cue through the app's existing
 * Indonesian translator, and writes a timed subtitle file into the app cache.
 * Cue identifiers, timestamps, positioning/settings and blank-line structure are preserved.
 */
object SubtitleTranslationUtils {
    data class TimedCue(val startMs: Long, val endMs: Long, val text: String)

    /** Parse the generated SRT/WebVTT file for the lightweight overlay renderer. */
    fun parseTimedCues(file: File): List<TimedCue> {
        if (!file.isFile || file.length() <= 0L) return emptyList()
        val source = runCatching { file.readText(Charsets.UTF_8) }
            .getOrNull()?.removePrefix("\uFEFF")?.replace("\r\n", "\n")?.replace("\r", "\n")
            ?: return emptyList()

        fun timestamp(value: String): Long? {
            val clean = value.trim().substringBefore(' ').replace(',', '.')
            val parts = clean.split(':')
            if (parts.size !in 2..3) return null
            val secondsPart = parts.last().split('.', limit = 2)
            val seconds = secondsPart[0].toLongOrNull() ?: return null
            val millis = secondsPart.getOrNull(1)?.take(3)?.padEnd(3, '0')?.toLongOrNull() ?: 0L
            val minutes = parts[parts.size - 2].toLongOrNull() ?: return null
            val hours = if (parts.size == 3) parts[0].toLongOrNull() ?: return null else 0L
            return ((hours * 3600L + minutes * 60L + seconds) * 1000L) + millis
        }

        return source.split(Regex("\\n[ \\t]*\\n")).mapNotNull { block ->
            val lines = block.lines()
            val timeIndex = lines.indexOfFirst { "-->" in it }
            if (timeIndex < 0) return@mapNotNull null
            val timing = lines[timeIndex].split("-->", limit = 2)
            if (timing.size != 2) return@mapNotNull null
            val start = timestamp(timing[0]) ?: return@mapNotNull null
            val end = timestamp(timing[1]) ?: return@mapNotNull null
            if (end <= start) return@mapNotNull null
            val rawText = lines.drop(timeIndex + 1).joinToString("\n").trim()
            val plainText = rawText
                .replace(Regex("<(?!/?(?:b|i|u|ruby|rt)\\b)[^>]*>", RegexOption.IGNORE_CASE), "")
                .replace(Regex("</?(?:b|i|u|ruby|rt)[^>]*>", RegexOption.IGNORE_CASE), "")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .trim()
            plainText.takeIf(String::isNotBlank)?.let { TimedCue(start, end, it) }
        }.sortedBy { it.startMs }
    }
    fun translateEnglishSubtitle(
        context: Context,
        url: String,
        headers: Map<String, String>,
        httpClient: OkHttpClient?,
        onProgress: (Int) -> Unit
    ): File? = processSubtitle(context, url, headers, httpClient, onProgress, naturalizeOnly = false)

    fun naturalizeIndonesianSubtitle(
        context: Context,
        url: String,
        headers: Map<String, String>,
        httpClient: OkHttpClient?,
        onProgress: (Int) -> Unit
    ): File? = processSubtitle(context, url, headers, httpClient, onProgress, naturalizeOnly = true)

    private fun processSubtitle(
        context: Context,
        url: String,
        headers: Map<String, String>,
        httpClient: OkHttpClient?,
        onProgress: (Int) -> Unit,
        naturalizeOnly: Boolean
    ): File? {
        val client = httpClient ?: OkHttpClient()
        val request = Request.Builder().url(url).apply {
            headers.forEach { (name, value) -> header(name, value) }
            header("User-Agent", "AniSync/1.0")
        }.get().build()

        val source = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            response.body?.string()?.takeIf(String::isNotBlank) ?: return null
        }.removePrefix("\uFEFF").replace("\r\n", "\n").replace("\r", "\n")

        val extension = if (url.substringBefore('?').lowercase().endsWith(".vtt") ||
            source.trimStart().startsWith("WEBVTT", ignoreCase = true)
        ) "vtt" else "srt"
        val outputDir = File(context.cacheDir, "processed_subtitles_v4").apply { mkdirs() }
        val cacheKey = url + if (naturalizeOnly) "#indonesian-naturalized-v4" else "#english-translated-v4"
        val output = File(outputDir, "${sha256(cacheKey)}.$extension")
        if (output.isFile && output.length() > 0L) {
            onProgress(100)
            return output
        }

        val blocks = source.split(Regex("\n[ \t]*\n")).toMutableList()
        val cueIndices = blocks.indices.filter { index ->
            blocks[index].lineSequence().any { it.contains("-->") } &&
                blocks[index].lineSequence().dropWhile { !it.contains("-->") }.drop(1).any { it.isNotBlank() }
        }
        if (cueIndices.isEmpty()) return null

        // Translate neighboring cues together so the service can use local dialogue context.
        val cueBatches = mutableListOf<List<Int>>()
        var currentBatch = mutableListOf<Int>()
        var currentLength = 0
        cueIndices.forEach { index ->
            val lines = blocks[index].split('\n')
            val timeIndex = lines.indexOfFirst { it.contains("-->") }
            val cueText = lines.drop(timeIndex + 1).joinToString("\n").trim()
            if (currentBatch.isNotEmpty() &&
                (currentBatch.size >= 6 || currentLength + cueText.length > 1800)
            ) {
                cueBatches += currentBatch
                currentBatch = mutableListOf()
                currentLength = 0
            }
            currentBatch += index
            currentLength += cueText.length
        }
        if (currentBatch.isNotEmpty()) cueBatches += currentBatch

        val executor = Executors.newFixedThreadPool(3)
        try {
            val futures = cueBatches.map { batch ->
                executor.submit<List<String?>> {
                    val texts = batch.map { index ->
                        val lines = blocks[index].split('\n')
                        val timeIndex = lines.indexOfFirst { it.contains("-->") }
                        lines.drop(timeIndex + 1).joinToString("\n").trim()
                    }
                    if (naturalizeOnly) TranslateUtils.naturalizeSubtitleCues(context, texts)
                    else TranslateUtils.translateSubtitleCues(context, texts)
                }
            }
            var completed = 0
            cueBatches.forEachIndexed { batchIndex, batch ->
                val translations = runCatching { futures[batchIndex].get() }.getOrNull()
                batch.forEachIndexed { cuePosition, index ->
                    val lines = blocks[index].split('\n')
                    val timeIndex = lines.indexOfFirst { it.contains("-->") }
                    val translated = translations?.getOrNull(cuePosition)
                    if (!translated.isNullOrBlank()) {
                        blocks[index] = (lines.take(timeIndex + 1) + translated.split('\n')).joinToString("\n")
                    }
                    completed++
                    onProgress((completed * 100 / cueIndices.size).coerceIn(0, 100))
                }
            }
        } finally {
            executor.shutdownNow()
        }

        val translatedContent = blocks.joinToString("\n\n").trim() + "\n"
        if (translatedContent.isBlank()) return null
        val temporary = File(outputDir, output.name + ".tmp")
        temporary.writeText(translatedContent, Charsets.UTF_8)
        if (output.exists()) output.delete()
        if (!temporary.renameTo(output)) {
            temporary.copyTo(output, overwrite = true)
            temporary.delete()
        }
        return output.takeIf { it.isFile && it.length() > 0L }
    }

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
