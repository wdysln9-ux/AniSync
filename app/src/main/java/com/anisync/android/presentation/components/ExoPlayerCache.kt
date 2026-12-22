package com.anisync.android.presentation.components

import android.content.Context
import android.os.HandlerThread
import android.util.Log
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.SimpleCache
import java.io.File
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.preload.PreCacheHelper
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheEvictor
import androidx.media3.datasource.cache.CacheSpan
import androidx.media3.datasource.okhttp.OkHttpDataSource
import okhttp3.OkHttpClient
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.upstream.Loader
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.mkv.MatroskaExtractor
import com.anisync.android.data.media.MediaHttp
import java.util.Collections
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap

/**
 * CompositionLocal providing an [ExoPlayerCache] to composables in the tree.
 *
 * The default value is `null`, meaning no caching — the [VideoPlayer] will create
 * and release its own ExoPlayer instance (original behavior).
 */
val LocalExoPlayerCache = compositionLocalOf<ExoPlayerCache?> { null }

/** Disk-only cache allocation targets. RAM sample queues remain separately bounded. */
internal object VideoDiskCacheBudget {
    const val FORWARD_BYTES = 500L * 1024L * 1024L
    const val BACKWARD_BYTES = 350L * 1024L * 1024L
    const val NEXT_EPISODE_BYTES = 150L * 1024L * 1024L
    const val TOTAL_BYTES = FORWARD_BYTES + BACKWARD_BYTES + NEXT_EPISODE_BYTES
    const val MAX_DISK_BYTES = 1_024L * 1024L * 1024L
}

/**
 * A scoped cache of [ExoPlayer] instances keyed by video URL.
 */
class ExoPlayerCache internal constructor(private val context: Context) {

    private val maxSize = 6

    private val players = object : LinkedHashMap<String, ExoPlayer>(maxSize, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ExoPlayer>?): Boolean {
            val evict = size > maxSize
            if (evict) {
                eldest?.value?.release()
                Log.d(
                    "PerfMetrics",
                    "ExoPlayer evicted & released. Cache limit ($maxSize) exceeded."
                )
            }
            return evict
        }
    }

    /**
     * Returns an existing [ExoPlayer] for [url] if one is cached, or creates and
     * caches a new one.
     */
    fun getOrCreate(url: String, headers: Map<String, String> = emptyMap()): ExoPlayer {
        val cacheKey = url + headers.toSortedMap().toString()
        return players.getOrPut(cacheKey) {
            val start = System.currentTimeMillis()
            buildVideoExoPlayer(context, url, headers = headers).also {
                val initTime = System.currentTimeMillis() - start
                Log.d("PerfMetrics", "New ExoPlayer cached for $url in ${initTime}ms")
            }
        }
    }

    /** Releases all cached players and clears the cache. */
    fun releaseAll() {
        players.values.forEach { it.release() }
        players.clear()
        Log.d("PerfMetrics", "All cached ExoPlayers released.")
    }

    companion object {
        /**
         * Live caches, so the process can hand back player memory and decoders when the system
         * asks. Each cache is scoped to a composition and already releases on dispose, so this
         * only exists for the case where nothing is being disposed and memory is short anyway.
         */
        private val live: MutableSet<ExoPlayerCache> =
            Collections.newSetFromMap(ConcurrentHashMap())

        internal fun track(cache: ExoPlayerCache) {
            live += cache
        }

        internal fun untrack(cache: ExoPlayerCache) {
            live -= cache
        }

        /** Releases every player held anywhere in the process. Main thread only, as ExoPlayer requires. */
        fun releaseAllCaches() = live.forEach { it.releaseAll() }
    }
}

/**
 * Builds a prepared [ExoPlayer] for an inline video [url], muted and looping by default.
 *
 * A theme song wants the opposite of an embedded clip, so [muted], [loop] and [autoPlay]
 * are overridable: the openings and endings sheet opens with sound and plays once. A [cache]
 * keeps what was streamed on disk, so a looped or replayed song reads the file it already has.
 *
 * Single source of truth so the cached ([ExoPlayerCache]) and self-managed ([VideoPlayer])
 * paths can't drift. Two things make user-embedded clips actually play instead of erroring:
 *  - **OkHttp data source with a browser UA** ([MediaHttp.videoClient]). Hosts like catbox
 *    reject ExoPlayer's default User-Agent and answer 403, which surfaces as a "broken"
 *    video that plays fine in a browser. OkHttp also transparently follows the
 *    cross-protocol (http↔https) redirects these CDNs use — the platform
 *    `DefaultHttpDataSource` refuses those by default.
 *  - **Eager [ExoPlayer.prepare]** so buffering starts the instant the player is created
 *    (i.e. when scrolled near), not when its surface finally attaches.
 */
@OptIn(UnstableApi::class)
internal fun buildVideoExoPlayer(
    context: Context,
    url: String,
    muted: Boolean = true,
    loop: Boolean = true,
    autoPlay: Boolean = false,
    cache: Cache? = null,
    headers: Map<String, String> = emptyMap(),
    httpClient: OkHttpClient? = null,
    mimeType: String? = null,
    useWsolaAudio: Boolean = false,
    audioRenderer: EpisodeAudioRenderer = if (useWsolaAudio) EpisodeAudioRenderer.RUBBER_BAND else EpisodeAudioRenderer.MEDIA3_SONIC,
    preloadBufferPercent: Int? = null,
): ExoPlayer {
    // Keep episode playback bounded in both media duration and sample-queue memory.
    // The shared disk cache can retain downloaded bytes without keeping an hour of samples
    // queued in each active ExoPlayer instance.
    val isPreloadPlayer = preloadBufferPercent != null
    val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            if (isPreloadPlayer) 5_000 else 15_000,
            if (isPreloadPlayer) 3 * 60_000 else 10 * 60_000,
            1_000,
            2_000
        )
        // The next-episode player warms a few minutes ahead without retaining playback history.
        .setBackBuffer(if (isPreloadPlayer) 0 else 60_000, !isPreloadPlayer)
        // Keep sample queues bounded while allowing a less aggressive active-playback buffer.
        .setTargetBufferBytes(if (isPreloadPlayer) 16 * 1024 * 1024 else 64 * 1024 * 1024)
        .setPrioritizeTimeOverSizeThresholds(false)
        .build()

    // Keep every available audio path selectable for direct A/B testing in episode playback.
    val renderersFactory = when (audioRenderer) {
        EpisodeAudioRenderer.RUBBER_BAND ->
            RubberBandRenderersFactory(context).setEnableAudioFloatOutput(true)
                .setEnableAudioOutputPlaybackParameters(false)
        EpisodeAudioRenderer.WSOLA ->
            WsolaRenderersFactory(context).setEnableAudioFloatOutput(false)
                .setEnableAudioOutputPlaybackParameters(false)
        EpisodeAudioRenderer.PLATFORM ->
            DefaultRenderersFactory(context).setEnableAudioFloatOutput(false)
                .setEnableAudioOutputPlaybackParameters(true)
        EpisodeAudioRenderer.MEDIA3_SONIC ->
            DefaultRenderersFactory(context).setEnableAudioFloatOutput(false)
                .setEnableAudioOutputPlaybackParameters(false)
    }

    val diskCache = cache ?: SharedVideoDiskCache.get(context)
    return ExoPlayer.Builder(context, renderersFactory)
        .setLoadControl(loadControl)
        .setMediaSourceFactory(DefaultMediaSourceFactory(videoDataSourceFactory(diskCache, headers, httpClient)))
        .build().apply {
            setMediaItem(
                MediaItem.Builder()
                    .setUri(url)
                    .setMimeType(mimeType)
                    .build()
            )
            repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            volume = if (muted) 0f else 1f
            playWhenReady = autoPlay
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    if (error.isMatroskaFormatFailure() && reloadedWithoutCueSeek.add(this@apply)) {
                        Log.w("VideoPlayer", "Reloading $url without the seek for Cues", error)
                        reloadWithoutCueSeek(url, cache, headers, httpClient)
                    }
                }
            })
            prepare()
        }
}

/**
 * Disk pre-cache for the next episode. Media3's PreCacheHelper resolves progressive,
 * HLS, DASH and SmoothStreaming media into the same shared cache used by playback.
 * The byte limit is independent of ExoPlayer's RAM sample queue.
 */
@OptIn(UnstableApi::class)
internal fun startNextEpisodeDiskPreCache(
    context: Context,
    url: String,
    headers: Map<String, String> = emptyMap(),
    mimeType: String? = null,
    trackSelectionParameters: TrackSelectionParameters? = null,
    maxBytes: Long = VideoDiskCacheBudget.NEXT_EPISODE_BYTES
): AutoCloseable {
    val appContext = context.applicationContext
    val thread = HandlerThread("AniSync-NextEpisode-PreCache").apply { start() }
    var preCacheHelper: PreCacheHelper? = null
    val upstream = OkHttpDataSource.Factory(MediaHttp.videoClient)
        .setUserAgent(MediaHttp.USER_AGENT)
        .setDefaultRequestProperties(headers)
    val helper = PreCacheHelper.Factory(
        appContext,
        SharedVideoDiskCache.get(appContext),
        upstream,
        thread.looper
    )
        .apply {
            if (trackSelectionParameters != null) {
                setTrackSelectionParameters(trackSelectionParameters)
            }
        }
        .setListener(object : PreCacheHelper.Listener {
            override fun onPreCacheProgress(
                mediaItem: MediaItem,
                contentLength: Long,
                bytesDownloaded: Long,
                percentageDownloaded: Float
            ) {
                if (bytesDownloaded >= maxBytes) {
                    Log.d("VideoCache", "Next episode pre-cache reached its ${maxBytes / (1024L * 1024L)} MiB disk budget.")
                    preCacheHelper?.stop()
                }
            }

            override fun onPreCacheCompleted(mediaItem: MediaItem) {
                Log.d("VideoCache", "Next episode disk pre-cache completed.")
            }

            override fun onDownloadError(mediaItem: MediaItem, error: java.io.IOException) {
                Log.w("VideoCache", "Next episode disk pre-cache failed.", error)
            }

            override fun onPrepareError(mediaItem: MediaItem, error: java.io.IOException) {
                Log.w("VideoCache", "Next episode media preparation failed.", error)
            }
        })
        .create(
            MediaItem.Builder()
                .setUri(url)
                .setMimeType(mimeType)
                .build()
        )
    preCacheHelper = helper
    helper.preCache(0L, C.TIME_UNSET)

    return AutoCloseable {
        helper.release(false)
        thread.quitSafely()
    }
}

/**
 * Fills the shared disk cache ahead of the active playhead. The cap is measured in
 * downloaded bytes and does not change ExoPlayer's in-memory sample queue.
 */
@OptIn(UnstableApi::class)
internal fun startForwardDiskCache(
    context: Context,
    url: String,
    headers: Map<String, String> = emptyMap(),
    startPositionMs: Long = 0L,
    mimeType: String? = null,
    trackSelectionParameters: TrackSelectionParameters? = null,
    maxBytes: Long = VideoDiskCacheBudget.FORWARD_BYTES
): AutoCloseable {
    val appContext = context.applicationContext
    val thread = HandlerThread("AniSync-Forward-Disk-Cache").apply { start() }
    var preCacheHelper: PreCacheHelper? = null
    val upstream = OkHttpDataSource.Factory(MediaHttp.videoClient)
        .setUserAgent(MediaHttp.USER_AGENT)
        .setDefaultRequestProperties(headers)
    val mediaItem = MediaItem.Builder()
        .setUri(url)
        .setMimeType(mimeType)
        .build()
    val helper = PreCacheHelper.Factory(
        appContext,
        SharedVideoDiskCache.get(appContext),
        upstream,
        thread.looper
    )
        .apply {
            if (trackSelectionParameters != null) {
                setTrackSelectionParameters(trackSelectionParameters)
            }
        }
        .setListener(object : PreCacheHelper.Listener {
            override fun onPreCacheProgress(
                mediaItem: MediaItem,
                contentLength: Long,
                bytesDownloaded: Long,
                percentageDownloaded: Float
            ) {
                if (bytesDownloaded >= maxBytes) {
                    Log.d("VideoCache", "Forward disk cache reached its ${maxBytes / (1024L * 1024L)} MiB budget.")
                    preCacheHelper?.stop()
                }
            }

            override fun onPreCacheCompleted(mediaItem: MediaItem) {
                Log.d("VideoCache", "Forward disk cache completed.")
            }

            override fun onDownloadError(mediaItem: MediaItem, error: java.io.IOException) {
                Log.w("VideoCache", "Forward disk cache failed.", error)
            }

            override fun onPrepareError(mediaItem: MediaItem, error: java.io.IOException) {
                Log.w("VideoCache", "Forward media preparation failed.", error)
            }
        })
        .create(mediaItem)
    preCacheHelper = helper
    helper.preCache(startPositionMs.coerceAtLeast(0L), C.TIME_UNSET)

    return AutoCloseable {
        helper.release(false)
        thread.quitSafely()
    }
}

/**
 * LRU cache evictor with a 1 GiB hard disk-cache ceiling and a 1,000 MiB cleanup target.
 * Forward and next-episode prefetch operations have independent 500/150 MiB download caps.
 * The remaining 350 MiB is not a protected history partition: all spans still share this
 * LRU pool. Playback sample queues remain separately bounded by DefaultLoadControl.
 */
@OptIn(UnstableApi::class)
private class HysteresisCacheEvictor : CacheEvictor {
    // Let the cache grow to the full 1 GiB ceiling, then trim to the 1,000 MiB
    // planned working set so writes do not trigger cleanup on every small span.
    private val triggerBytes = VideoDiskCacheBudget.MAX_DISK_BYTES
    private val targetBytes = VideoDiskCacheBudget.TOTAL_BYTES
    private val leastRecentlyUsed = java.util.TreeSet<CacheSpan>(
        compareBy<CacheSpan> { it.lastTouchTimestamp }
            .thenBy { it.key }
            .thenBy { it.position }
    )
    private var cachedBytes = 0L

    override fun onCacheInitialized() = Unit

    override fun onStartFile(cache: Cache, key: String, position: Long, maxLength: Long) = Unit

    override fun onSpanAdded(cache: Cache, span: CacheSpan) {
        if (leastRecentlyUsed.add(span)) cachedBytes += span.length
        if (cachedBytes >= triggerBytes) evictToTarget(cache)
    }

    override fun onSpanRemoved(cache: Cache, span: CacheSpan) {
        if (leastRecentlyUsed.remove(span)) cachedBytes -= span.length
    }

    override fun onSpanTouched(cache: Cache, oldSpan: CacheSpan, newSpan: CacheSpan) {
        if (leastRecentlyUsed.remove(oldSpan)) {
            cachedBytes -= oldSpan.length
            leastRecentlyUsed.add(newSpan)
            cachedBytes += newSpan.length
        }
    }

    override fun requiresCacheSpanTouches(): Boolean = true

    private fun evictToTarget(cache: Cache) {
        while (cachedBytes > targetBytes && leastRecentlyUsed.isNotEmpty()) {
            val oldest = leastRecentlyUsed.first()
            val previousSize = cachedBytes
            runCatching { cache.removeSpan(oldest) }
                .onFailure { Log.w("VideoCache", "Failed to evict old cache span", it) }
            if (cachedBytes >= previousSize) break
        }
        Log.d("VideoCache", "Cache cleanup complete: $cachedBytes bytes remain.")
    }
}

/**
 * Shared persistent cache for streamed video. Disk cleanup targets 1,000 MiB and starts
 * at the 1,024 MiB ceiling. The 500/350/150 MiB figures are intended working-set shares,
 * not independently reserved partitions; the cache still uses one shared LRU pool.
 * Playback sample queues are independent and are not expanded to match this budget.
 */
@OptIn(UnstableApi::class)
internal object SharedVideoDiskCache {
    @Volatile private var instance: SimpleCache? = null

    fun get(context: Context): Cache = instance ?: synchronized(this) {
        instance ?: SimpleCache(
            File(context.applicationContext.cacheDir, "stream-video-cache"),
            HysteresisCacheEvictor(),
            StandaloneDatabaseProvider(context.applicationContext)
        ).also { instance = it }
    }
}

@OptIn(UnstableApi::class)
private fun videoDataSourceFactory(
    cache: Cache?,
    headers: Map<String, String> = emptyMap(),
    httpClient: OkHttpClient? = null
): DataSource.Factory {
    val http = OkHttpDataSource.Factory(httpClient ?: MediaHttp.videoClient)
        .setUserAgent(MediaHttp.USER_AGENT)
        .setDefaultRequestProperties(headers)
    if (cache == null) return http
    return CacheDataSource.Factory()
        .setCache(cache)
        .setUpstreamDataSourceFactory(http)
        .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
}

/** Players already moved to the fallback below, so a second failure is shown instead of looped. */
private val reloadedWithoutCueSeek: MutableSet<ExoPlayer> =
    Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))

/**
 * The failure Media3 1.10 and later hit on some WebM files that keep their Cues at the end, such
 * as the clip in AniList's markdown guide (forum thread 6125). The extractor holds the track
 * formats back until it has jumped to the Cues and read them, and under the player a sample then
 * reaches its queue with no format, which fails a null check inside `SampleQueue`. Plain Media3
 * fails the same way with either HTTP stack, so this is not the data source.
 */
@OptIn(UnstableApi::class)
private fun PlaybackException.isMatroskaFormatFailure(): Boolean =
    errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED &&
        cause is Loader.UnexpectedLoaderException &&
        cause?.cause is NullPointerException

/**
 * Plays the file again without the jump to the Cues, which makes the extractor send formats as
 * soon as it reads the tracks. The file then cannot seek, but it plays and still loops from the
 * start, which is all an embedded clip needs.
 */
@OptIn(UnstableApi::class)
private fun ExoPlayer.reloadWithoutCueSeek(
    url: String,
    cache: Cache?,
    headers: Map<String, String> = emptyMap(),
    httpClient: OkHttpClient? = null
) {
    val extractors = DefaultExtractorsFactory()
        .setMatroskaExtractorFlags(MatroskaExtractor.FLAG_DISABLE_SEEK_FOR_CUES)
    setMediaSource(
        ProgressiveMediaSource.Factory(videoDataSourceFactory(cache, headers, httpClient), extractors)
            .createMediaSource(MediaItem.fromUri(url))
    )
    prepare()
}

/**
 * Creates and remembers an [ExoPlayerCache] scoped to the calling composable.
 */
@Composable
fun rememberExoPlayerCache(): ExoPlayerCache {
    val context = LocalContext.current.applicationContext
    val cache = remember { ExoPlayerCache(context) }

    DisposableEffect(cache) {
        ExoPlayerCache.track(cache)
        onDispose {
            ExoPlayerCache.untrack(cache)
            cache.releaseAll()
        }
    }

    return cache
}
