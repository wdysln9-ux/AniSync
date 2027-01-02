package com.anisync.android.util

import android.content.Context
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslatorOptions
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

    private fun indonesianRemoteModel() =
        TranslateRemoteModel.Builder(TranslateLanguage.INDONESIAN).build()

    /** Checks whether the Indonesian ML Kit translation model is already installed. */
    fun isIndonesianModelDownloaded(): Boolean =
        runCatching {
            Tasks.await(RemoteModelManager.getInstance().isModelDownloaded(indonesianRemoteModel()))
        }.getOrDefault(false)

    /**
     * Explicitly downloads the Indonesian translation model. This is only called from the
     * Provider settings action; subtitle playback never starts a model download.
     */
    fun downloadIndonesianModel() {
        if (isIndonesianModelDownloaded()) return
        val translator = Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.INDONESIAN)
                .build()
        )
        try {
            Tasks.await(translator.downloadModelIfNeeded(DownloadConditions.Builder().build()))
        } finally {
            translator.close()
        }
    }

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

    /**
     * Fast on-device first pass. The Google Translate pass runs independently and can replace
     * these cues later; both passes share the same player-side "id-translated" selection.
     * This method is called on Dispatchers.IO because model download and ML Kit Tasks are awaited.
     */
    fun translateEnglishSubtitleWithMlKit(
        context: Context,
        url: String,
        headers: Map<String, String>,
        httpClient: OkHttpClient?
    ): List<TimedCue> {
        val outputDir = File(context.cacheDir, "processed_subtitles_v4").apply { mkdirs() }
        val output = File(outputDir, "${sha256(url + "#english-mlkit-id-v1")}.srt")
        if (output.isFile && output.length() > 0L) {
            return parseTimedCues(output)
        }

        val client = httpClient ?: OkHttpClient()
        val request = Request.Builder().url(url).apply {
            headers.forEach { (name, value) -> header(name, value) }
            header("User-Agent", "AniSync/1.0")
        }.get().build()
        val downloaded = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            response.body?.string()?.takeIf(String::isNotBlank) ?: return emptyList()
        }.removePrefix("\\uFEFF").replace("\\r\\n", "\\n").replace("\\r", "\\n")
        val source = if (downloaded.contains("[Events]", ignoreCase = true)) {
            assToSrt(downloaded) ?: return emptyList()
        } else downloaded

        val sourceFile = File(outputDir, "${sha256(url + "#mlkit-source")}.srt")
        sourceFile.writeText(source, Charsets.UTF_8)
        val cues = parseTimedCues(sourceFile)
        if (cues.isEmpty()) return emptyList()

        if (!isIndonesianModelDownloaded()) return emptyList()
        val translator = Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.INDONESIAN)
                .build()
        )
        try {
            val translated = cues.map { cue ->
                val text = cue.text
                val result = if (text.isBlank()) text else
                    runCatching { Tasks.await(translator.translate(text)) }.getOrNull()
                        ?.takeIf(String::isNotBlank) ?: text
                TimedCue(cue.startMs, cue.endMs, result)
            }
            val srt = translated.mapIndexed { index, cue ->
                val start = formatSrtTimestamp(cue.startMs)
                val end = formatSrtTimestamp(cue.endMs)
                "${index + 1}\\n$start --> $end\\n${cue.text}"
            }.joinToString("\\n\\n") + "\\n"
            val temporary = File(outputDir, output.name + ".tmp")
            temporary.writeText(srt, Charsets.UTF_8)
            if (output.exists()) output.delete()
            if (!temporary.renameTo(output)) {
                temporary.copyTo(output, overwrite = true)
                temporary.delete()
            }
            return parseTimedCues(output)
        } finally {
            translator.close()
            sourceFile.delete()
        }
    }

    private fun formatSrtTimestamp(milliseconds: Long): String {
        val value = milliseconds.coerceAtLeast(0L)
        val hours = value / 3_600_000L
        val minutes = (value / 60_000L) % 60L
        val seconds = (value / 1_000L) % 60L
        val millis = value % 1_000L
        return "%02d:%02d:%02d,%03d".format(hours, minutes, seconds, millis)
    }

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

        val downloadedSource = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            response.body?.string()?.takeIf(String::isNotBlank) ?: return null
        }.removePrefix("\uFEFF").replace("\r\n", "\n").replace("\r", "\n")
        // Normalize ASS/SSA dialogue events into timed SRT cues so the same translator and
        // lightweight overlay can handle providers that publish styled subtitle files.
        val source = if (downloadedSource.contains("[Events]", ignoreCase = true)) {
            assToSrt(downloadedSource) ?: return null
        } else downloadedSource

        val extension = if (url.substringBefore('?').lowercase().endsWith(".vtt") ||
            source.trimStart().startsWith("WEBVTT", ignoreCase = true)
        ) "vtt" else "srt"
        val outputDir = File(context.cacheDir, "processed_subtitles_v4").apply { mkdirs() }
        val geminiConfigured = !naturalizeOnly && GeminiSubtitleTranslation.apiKey(context).isNotBlank()
        val translationProviderKey = if (geminiConfigured) "gemini-${GeminiSubtitleTranslation.model(context)}-${sha256(GeminiSubtitleTranslation.apiKey(context))}" else "google"
        val cacheKey = url + if (naturalizeOnly) "#indonesian-naturalized-v4" else "#english-translated-v5-$translationProviderKey"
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
                    if (naturalizeOnly) {
                        TranslateUtils.naturalizeSubtitleCues(context, texts)
                    } else {
                        // Gemini is preferred when configured. Any quota, rate-limit, network,
                        // invalid-key, or model error falls back to the existing Google translator.
                        GeminiSubtitleTranslation.translateBatch(context, texts)
                            ?: TranslateUtils.translateSubtitleCues(context, texts)
                    }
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

    private fun assToSrt(source: String): String? {
        val formatLine = source.lineSequence().firstOrNull {
            it.trim().startsWith("Format:", ignoreCase = true)
        } ?: return null
        val columns = formatLine.substringAfter(':').split(',').map { it.trim().lowercase() }
        val startIndex = columns.indexOf("start")
        val endIndex = columns.indexOf("end")
        val textIndex = columns.indexOf("text")
        if (startIndex < 0 || endIndex < 0 || textIndex < 0) return null

        fun assTime(value: String): String? {
            val parts = value.trim().split(':')
            if (parts.size != 3) return null
            val centiseconds = parts[2].split('.', limit = 2)
            if (centiseconds.size != 2) return null
            val hours = parts[0].toLongOrNull() ?: return null
            val minutes = parts[1].toLongOrNull() ?: return null
            val seconds = centiseconds[0].toLongOrNull() ?: return null
            val fraction = centiseconds[1].take(2).padEnd(2, '0').toLongOrNull() ?: return null
            val totalMs = ((hours * 3600L + minutes * 60L + seconds) * 1000L) + fraction * 10L
            val h = totalMs / 3_600_000L
            val m = (totalMs / 60_000L) % 60L
            val s = (totalMs / 1_000L) % 60L
            val ms = totalMs % 1_000L
            return "%02d:%02d:%02d,%03d".format(h, m, s, ms)
        }

        val output = mutableListOf<String>()
        source.lineSequence().filter { it.trim().startsWith("Dialogue:", ignoreCase = true) }.forEach { line ->
            val fields = line.substringAfter(':').trimStart().split(',', limit = columns.size)
            val start = fields.getOrNull(startIndex)?.let(::assTime) ?: return@forEach
            val end = fields.getOrNull(endIndex)?.let(::assTime) ?: return@forEach
            val dialogue = fields.getOrNull(textIndex)?.trim().orEmpty()
                .replace(Regex("\\{[^}]*}"), "")
                .replace("\\N", "\n", ignoreCase = true)
                .replace("\\n", "\n")
                .replace("\\h", " ")
                .trim()
            if (dialogue.isNotBlank()) {
                output += (output.size + 1).toString()
                output += "$start --> $end"
                output += dialogue
                output += ""
            }
        }
        return output.joinToString("\n").takeIf(String::isNotBlank)
    }

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
