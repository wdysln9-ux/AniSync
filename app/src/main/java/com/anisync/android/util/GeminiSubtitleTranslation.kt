package com.anisync.android.util

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Secure local configuration and Gemini API access for subtitle translation. */
object GeminiSubtitleTranslation {
    private const val PREFS = "gemini_subtitle_translation_secure"
    private const val KEY_API = "api_key"
    private const val KEY_MODEL = "model"
    private const val DEFAULT_MODEL = "gemini-3.5-flash-lite"

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun preferences(context: Context) = runCatching {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context.applicationContext,
            PREFS,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrThrow()

    fun apiKey(context: Context): String =
        runCatching { preferences(context).getString(KEY_API, "").orEmpty() }.getOrDefault("")

    fun model(context: Context): String =
        runCatching { preferences(context).getString(KEY_MODEL, DEFAULT_MODEL).orEmpty() }
            .getOrDefault(DEFAULT_MODEL).ifBlank { DEFAULT_MODEL }

    fun save(context: Context, apiKey: String, model: String) {
        preferences(context).edit()
            .putString(KEY_API, apiKey.trim())
            .putString(KEY_MODEL, model.trim().ifBlank { DEFAULT_MODEL })
            .apply()
    }

    fun availableModels(apiKey: String): List<Pair<String, String>> {
        if (apiKey.isBlank()) throw IOException("Masukkan API key Gemini terlebih dahulu.")
        val url = okhttp3.HttpUrl.Builder()
            .scheme("https").host("generativelanguage.googleapis.com")
            .addPathSegments("v1beta/models")
            .addQueryParameter("key", apiKey.trim())
            .build()
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IOException("Gemini HTTP ${response.code}: ${errorMessage(body)}")
            val models = JSONObject(body).optJSONArray("models") ?: JSONArray()
            return (0 until models.length()).mapNotNull { index ->
                val item = models.optJSONObject(index) ?: return@mapNotNull null
                val methods = item.optJSONArray("supportedGenerationMethods") ?: JSONArray()
                val supportsGenerate = (0 until methods.length()).any {
                    methods.optString(it) == "generateContent"
                }
                val name = item.optString("name").removePrefix("models/")
                if (!supportsGenerate || !name.startsWith("gemini-", ignoreCase = true)) null
                else name to item.optString("displayName").ifBlank { name }
            }.sortedBy { it.second.lowercase() }
        }
    }

    /**
     * Returns null on any API/quota/model failure so the caller can transparently use
     * the existing Google Translate implementation for this batch.
     */
    fun translateBatch(context: Context, cues: List<String>): List<String>? {
        if (cues.isEmpty()) return emptyList()
        val key = apiKey(context)
        if (key.isBlank()) return null
        val model = model(context)
        val input = JSONArray().apply { cues.forEachIndexed { index, cue ->
            put(JSONObject().put("index", index).put("text", cue))
        } }
        val prompt = """
            Translate each subtitle cue from English into natural, concise Indonesian.
            Preserve the meaning, tone, names, and intent. Do not add explanations.
            Keep one translated entry for every input index and preserve their order.
            Return only valid JSON in this exact shape: {"translations":[{"index":0,"text":"..."}]}.
            Input cues:
            ${input}
        """.trimIndent()
        val payload = JSONObject().put(
            "contents",
            JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt))))
        ).put(
            "generationConfig",
            JSONObject().put("temperature", 0.15).put("responseMimeType", "application/json")
        )
        val url = okhttp3.HttpUrl.Builder()
            .scheme("https").host("generativelanguage.googleapis.com")
            .addPathSegments("v1beta/models/$model:generateContent")
            .addQueryParameter("key", key)
            .build()
        val request = Request.Builder().url(url)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
        return runCatching {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Gemini HTTP ${response.code}: ${errorMessage(body)}")
                val candidates = JSONObject(body).optJSONArray("candidates") ?: throw IOException("Respons Gemini kosong")
                val text = candidates.optJSONObject(0)?.optJSONObject("content")
                    ?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")
                    ?.trim()?.removePrefix("```json")?.removePrefix("```")?.removeSuffix("```")?.trim()
                    ?: throw IOException("Teks terjemahan Gemini kosong")
                val translated = JSONObject(text).optJSONArray("translations")
                    ?: throw IOException("Format terjemahan Gemini tidak valid")
                val result = MutableList<String?>(cues.size) { null }
                for (i in 0 until translated.length()) {
                    val item = translated.optJSONObject(i) ?: continue
                    val index = item.optInt("index", -1)
                    val value = item.optString("text").trim()
                    if (index in result.indices && value.isNotBlank()) result[index] = value
                }
                result.takeIf { it.all { value -> !value.isNullOrBlank() } }?.filterNotNull()
                    ?: throw IOException("Hasil Gemini tidak lengkap")
            }
        }.getOrNull()
    }

    private fun errorMessage(body: String): String =
        runCatching { JSONObject(body).optJSONObject("error")?.optString("message") }
            .getOrNull()?.takeIf { it.isNotBlank() }?.take(240) ?: "Permintaan gagal"
}
