package com.anisync.android.presentation.components

import android.content.Context
import android.util.Log
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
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
import androidx.media3.common.Timeline
import androidx.media3.exoplayer.source.TrackGroupArray
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import okhttp3.OkHttpClient
import androidx.media3.exoplayer.analytics.PlayerId
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.trackselection.ExoTrackSelection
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
    // Keep active playback on Media3's unwrapped DefaultLoadControl so its normal
    // buffering and lifecycle callbacks remain untouched. Only preload players use
    // the percentage wrapper, which is isolated from the normal playback path.
    val maxBufferMs = Int.MAX_VALUE
    val defaultLoadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            10_000,       // Keep enough forward data without delaying recovery on slow connections.
            maxBufferMs,  // Preload uses the episode-duration percentage gate below.
            1_000,        // Start promptly after the first playable data arrives.
            1_000         // Resume promptly after rebuffering.
        )
        // Keep several minutes behind the playhead available for backward seeking.
        .setBackBuffer(4 * 60_000, true)
        // The disk cache holds downloaded segments; prioritize time so buffering is not
        // prematurely constrained by a small sample-queue byte threshold.
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()
    // Use the same duration-percentage LoadControl for every player by default.
    // Normal DefaultLoadControl buffering remains the delegate; the percentage is an
    // additional ceiling shared by active playback and preload.
    val loadControl: LoadControl =
        EpisodePercentageLoadControl(defaultLoadControl, preloadBufferPercent ?: 80)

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

/** Caps a preload player at a percentage of the media period's actual duration. */
@OptIn(UnstableApi::class)
private class EpisodePercentageLoadControl(
    private val delegate: DefaultLoadControl,
    percent: Int
) : LoadControl by delegate {
    private val bufferPercent = percent.coerceIn(1, 100)

    // Kotlin interface delegation does not forward Media3 Java default methods.
    // DefaultLoadControl creates per-player state in onPrepared and initializes its target
    // buffer size in onTracksSelected. If either call is not forwarded, its loading methods
    // later fail because that state is missing (affecting every media type).
    override fun onPrepared(playerId: PlayerId) = delegate.onPrepared(playerId)

    override fun onTracksSelected(
        parameters: LoadControl.Parameters,
        trackGroups: TrackGroupArray,
        trackSelections: Array<ExoTrackSelection?>
    ) = delegate.onTracksSelected(parameters, trackGroups, trackSelections)

    // Forward player lifecycle events so DefaultLoadControl can release its per-player state.
    override fun onStopped(playerId: PlayerId) = delegate.onStopped(playerId)

    override fun onReleased(playerId: PlayerId) = delegate.onReleased(playerId)

    // Kotlin interface delegation does not reliably forward Media3's Java default
    // methods. ExoPlayer calls these while constructing every player, including
    // the next-episode preload player, so explicitly forward them to the real
    // DefaultLoadControl instead of hitting LoadControl's throwing stub.
    @Suppress("DEPRECATION")
    override fun getBackBufferDurationUs(): Long = 4L * 60L * 1_000_000L

    override fun getBackBufferDurationUs(playerId: PlayerId): Long =
        delegate.getBackBufferDurationUs(playerId)

    @Suppress("DEPRECATION")
    override fun retainBackBufferFromKeyframe(): Boolean = true

    override fun retainBackBufferFromKeyframe(playerId: PlayerId): Boolean =
        delegate.retainBackBufferFromKeyframe(playerId)

    /**
     * Uses DefaultLoadControl's normal loading decision, with only an additional
     * duration-based ceiling. Unknown/live durations are left entirely to the delegate.
     */
    override fun shouldContinueLoading(parameters: LoadControl.Parameters): Boolean =
        isBelowDurationCap(
            parameters.timeline,
            parameters.mediaPeriodId,
            parameters.bufferedDurationUs
        ) && delegate.shouldContinueLoading(parameters)

    /**
     * The preload manager has its own LoadControl callback. Apply the same ceiling there
     * instead of relying on Kotlin interface delegation to forward Java default methods.
     */
    override fun shouldContinuePreloading(
        playerId: PlayerId,
        timeline: Timeline,
        mediaPeriodId: MediaSource.MediaPeriodId,
        bufferedDurationUs: Long
    ): Boolean =
        isBelowDurationCap(timeline, mediaPeriodId, bufferedDurationUs) &&
            delegate.shouldContinuePreloading(
                playerId,
                timeline,
                mediaPeriodId,
                bufferedDurationUs
            )

    override fun shouldStartPlayback(parameters: LoadControl.Parameters): Boolean =
        delegate.shouldStartPlayback(parameters)

    private fun isBelowDurationCap(
        timeline: Timeline,
        mediaPeriodId: MediaSource.MediaPeriodId,
        bufferedDurationUs: Long
    ): Boolean {
        val periodIndex = timeline.getIndexOfPeriod(mediaPeriodId.periodUid)
        val durationUs = if (periodIndex != C.INDEX_UNSET) {
            timeline.getPeriod(periodIndex, Timeline.Period()).durationUs
        } else {
            C.TIME_UNSET
        }
        // Unknown/live durations must retain DefaultLoadControl's normal behavior.
        if (durationUs == C.TIME_UNSET || durationUs <= 0L) return true
        val maxBufferUs = durationUs * bufferPercent / 100L
        return bufferedDurationUs < maxBufferUs
    }
}

/**
 * Shared persistent cache for streamed video. The LRU evictor keeps the directory below 1.2 GB
 * and removes least-recently-used media when space is needed.
 */
@OptIn(UnstableApi::class)
internal object SharedVideoDiskCache {
    private const val MAX_CACHE_BYTES = 1_200L * 1024L * 1024L
    @Volatile private var instance: SimpleCache? = null

    fun get(context: Context): Cache = instance ?: synchronized(this) {
        instance ?: SimpleCache(
            File(context.applicationContext.cacheDir, "stream-video-cache"),
            LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES),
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
