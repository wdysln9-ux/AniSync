@file:kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.anisync.android.presentation.components

import androidx.compose.runtime.withFrameNanos
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.material.icons.filled.Brightness6
import android.provider.Settings as AndroidSettings
import android.media.AudioManager
import android.view.TextureView
import android.graphics.Matrix
import android.content.ContextWrapper
import android.provider.OpenableColumns
import android.widget.Toast
import java.io.File
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import android.graphics.Typeface
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import okhttp3.OkHttpClient
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import com.anisync.android.R
import com.anisync.android.presentation.util.shimmerEffect
import com.anisync.android.util.SubtitleTranslationUtils
import com.anisync.android.util.DiagnosticLog
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
private fun SubtitleSettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SubtitleSliderSetting(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    steps: Int = 0,
    suffix: String = " dp",
    enabled: Boolean = true
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                if (suffix == "%") "${value.toInt()}%" else "${"%.1f".format(value)}$suffix",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled
        )
    }
}

@Composable
private fun SubtitleChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) }
    )
}

@Composable
private fun SubtitleStyleStepper(
    label: String, value: Float, minimum: Float, maximum: Float, step: Float,
    valueLabel: String, onValueChange: (Float) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = Color(0xFF211914),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF35271E))
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), color = Color.White, style = MaterialTheme.typography.bodyMedium)
            TextButton(enabled = value > minimum, onClick = { onValueChange((value - step).coerceAtLeast(minimum)) }) {
                Text("−", color = Color(0xFF82958A), fontSize = 22.sp)
            }
            Text(valueLabel, color = Color.White)
            TextButton(enabled = value < maximum, onClick = { onValueChange((value + step).coerceAtMost(maximum)) }) {
                Text("+", color = Color(0xFFFF710D), fontSize = 22.sp)
            }
        }
    }
}

@Composable
private fun SubtitleStyleColorRow(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = Color(0xFF211914),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF35271E))
    ) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), color = Color.White, style = MaterialTheme.typography.bodyMedium)
            Box(Modifier.size(27.dp).clip(CircleShape).background(color).border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape))
        }
    }
}


@Composable
private fun SubtitleStylePreviewText(
    text: String, font: String, sizeSp: Float, weight: Int, italic: Boolean,
    textColor: Int, textOpacity: Float, outlineColor: Int, outlineOpacity: Float,
    outlineWidthDp: Float, shadowColor: Int, shadowRadiusDp: Float,
    shadowSpreadDp: Float, shadowWidthDp: Float,
    shadowDistanceDp: Float, shadowAngleDegrees: Float,
    backgroundColor: Int, backgroundOpacity: Float
) {
    Box(
        Modifier.fillMaxWidth()
            .graphicsLayer(alpha = textOpacity.coerceIn(0f, 1f))
            .background(Color(backgroundColor).copy(alpha = backgroundOpacity.coerceIn(0f, 1f)))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                AnimeWSubtitleTextView(ctx).apply {
                    gravity = android.view.Gravity.CENTER
                    includeFontPadding = false
                    setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
                }
            },
            update = { view ->
                view.text = text
                view.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, sizeSp)
                view.typeface = resolveSubtitleTypeface(view.context, font, weight, italic)
                view.setTextColor(textColor)
                view.outlineColor = outlineColor
                view.outlineOpacity = outlineOpacity
                view.outlineWidthDp = outlineWidthDp
                view.subtitleShadowColor = shadowColor
                view.shadowBlurDp = shadowRadiusDp
                view.shadowWidthDp = shadowWidthDp
                view.shadowDistanceDp = shadowDistanceDp
                view.shadowAngleDegrees = shadowAngleDegrees
                view.updateDecorationPadding()
                view.invalidate()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Android equivalent of AnimeW's buildSubtitleShadows(): render the exact same
 * ring of offset glyph shadows, the soft blurred halo, and the separate drop
 * shadow ring. This avoids substituting a generic Android stroke preset.
 */
private class AnimeWSubtitleTextView(context: Context) : android.widget.TextView(context) {
    var outlineColor: Int = android.graphics.Color.BLACK
    var outlineOpacity: Float = 1f
    var outlineWidthDp: Float = 2.5f
    var subtitleShadowColor: Int = android.graphics.Color.BLACK
    var shadowBlurDp: Float = 2.5f
    var shadowWidthDp: Float = 2.5f
    var shadowDistanceDp: Float = 2.5f
    var shadowAngleDegrees: Float = 45f

    /**
     * Reserve enough view space for the outline and the complete shadow blur.
     * TextView otherwise clips paint drawn outside the glyph layout bounds.
     */
    fun updateDecorationPadding() {
        val density = resources.displayMetrics.density
        val outlineExtent = outlineWidthDp.coerceAtLeast(0f)
        val shadowVisible = android.graphics.Color.alpha(subtitleShadowColor) > 0
        val radians = Math.toRadians(shadowAngleDegrees.toDouble())
        val shadowX = if (shadowVisible) kotlin.math.abs(kotlin.math.cos(radians).toFloat() * shadowDistanceDp) else 0f
        val shadowY = if (shadowVisible) kotlin.math.abs(kotlin.math.sin(radians).toFloat() * shadowDistanceDp) else 0f
        val shadowRadius = if (shadowVisible) shadowWidthDp.coerceAtLeast(0f) + shadowBlurDp.coerceAtLeast(0f) * 3f else 0f
        val extentDp = maxOf(
            outlineExtent,
            shadowX + shadowRadius,
            shadowY + shadowRadius
        ) + 2f
        val paddingPx = (extentDp * density).roundToInt()
        setPadding(paddingPx, paddingPx, paddingPx, paddingPx)
    }

    override fun onDraw(canvas: android.graphics.Canvas) {
        val textLayout = layout
        if (textLayout != null && text.isNotEmpty()) {
            val textPaint = paint
            val originalColor = textPaint.color
            val originalStyle = textPaint.style
            val originalStrokeWidth = textPaint.strokeWidth
            val density = resources.displayMetrics.density
            val save = canvas.save()
            canvas.translate(compoundPaddingLeft.toFloat(), extendedPaddingTop.toFloat())

            fun alphaColor(color: Int, opacity: Float): Int = android.graphics.Color.argb(
                (android.graphics.Color.alpha(color) * opacity.coerceIn(0f, 1f)).roundToInt(),
                android.graphics.Color.red(color),
                android.graphics.Color.green(color),
                android.graphics.Color.blue(color)
            )

            fun drawPass(color: Int, blurPx: Float, dxPx: Float, dyPx: Float) {
                textPaint.color = color
                textPaint.style = android.graphics.Paint.Style.FILL
                textPaint.strokeWidth = 0f
                if (blurPx > 0f) textPaint.setShadowLayer(blurPx, 0f, 0f, color)
                else textPaint.clearShadowLayer()
                val layer = canvas.save()
                canvas.translate(dxPx, dyPx)
                textLayout.draw(canvas)
                canvas.restoreToCount(layer)
                textPaint.clearShadowLayer()
            }

            val edge = alphaColor(outlineColor, outlineOpacity * 0.8f)
            if (outlineWidthDp > 0f && android.graphics.Color.alpha(edge) > 0) {
                val radius = outlineWidthDp * density
                val count = maxOf(12, (outlineWidthDp * 8f).roundToInt())
                for (i in 0 until count) {
                    val angle = 2.0 * Math.PI * i / count
                    drawPass(
                        edge, 0f,
                        kotlin.math.cos(angle).toFloat() * radius,
                        kotlin.math.sin(angle).toFloat() * radius
                    )
                }
            }

            val shade = subtitleShadowColor
            if (android.graphics.Color.alpha(shade) > 0 &&
                (shadowDistanceDp > 0f || shadowBlurDp > 0f)
            ) {
                val radians = Math.toRadians(shadowAngleDegrees.toDouble())
                val baseX = kotlin.math.cos(radians).toFloat() * shadowDistanceDp * density
                val baseY = kotlin.math.sin(radians).toFloat() * shadowDistanceDp * density
                val blur = shadowBlurDp * density
                if (shadowWidthDp <= 0f) {
                    drawPass(shade, blur, baseX, baseY)
                } else {
                    val radius = shadowWidthDp * density
                    val count = maxOf(12, (shadowWidthDp * 8f).roundToInt())
                    for (i in 0 until count) {
                        val angle = 2.0 * Math.PI * i / count
                        drawPass(
                            shade, blur,
                            baseX + kotlin.math.cos(angle).toFloat() * radius,
                            baseY + kotlin.math.sin(angle).toFloat() * radius
                        )
                    }
                }
            }

            textPaint.color = originalColor
            textPaint.style = originalStyle
            textPaint.strokeWidth = originalStrokeWidth
            textPaint.clearShadowLayer()
            canvas.restoreToCount(save)
        }
        super.onDraw(canvas)
    }
}

/** Resolve built-in font families and app-imported subtitle font files. */
private fun resolveSubtitleTypeface(
    context: Context,
    font: String,
    weight: Int,
    italic: Boolean
): Typeface {
    val family = if (font.isBlank()) "sans-serif-medium" else font
    val base = if (family.startsWith("custom-font-file:")) {
        val fileName = family.substringAfter("custom-font-file:")
        runCatching {
            Typeface.createFromFile(File(context.filesDir, "subtitle_fonts/$fileName"))
        }.getOrElse { Typeface.create("sans-serif", Typeface.NORMAL) }
    } else if (family.startsWith("custom-font:")) {
        val extension = family.substringAfter(':').lowercase()
        runCatching {
            Typeface.createFromFile(File(context.filesDir, "subtitle_fonts/subtitle-font.$extension"))
        }.getOrElse { Typeface.create("sans-serif", Typeface.NORMAL) }
    } else {
        Typeface.create(family, Typeface.NORMAL)
    }
    return Typeface.create(base, weight.coerceIn(100, 900), italic)
}

/** Maps provider language names/codes to ISO-639-1 tags understood by Media3. */
internal fun normalizeSubtitleLanguage(value: String?): String {
    val raw = value.orEmpty().trim().lowercase()
    val normalized = raw.substringBefore('(').substringBefore('[').trim()
    return when {
        normalized == "id" || normalized == "in" || normalized == "ind" || normalized.startsWith("indones") || normalized.startsWith("bahasa indonesia") -> "id"
        normalized == "en" || normalized == "eng" || normalized.startsWith("english") -> "en"
        normalized == "ja" || normalized.startsWith("japan") || normalized.startsWith("日本") -> "ja"
        normalized == "ko" || normalized.startsWith("korean") -> "ko"
        normalized == "zh" || normalized.startsWith("chinese") || normalized.startsWith("mandarin") -> "zh"
        normalized == "und" || normalized.isBlank() -> "und"
        normalized.matches(Regex("^[a-z]{2,3}(-[a-z0-9]+)*$")) -> normalized.substringBefore('-')
        else -> "und"
    }
}

/** Detect Indonesian from provider language codes and human-readable subtitle names. */
private fun subtitleTrackLanguage(track: Map<String, Any?>): String {
    val candidates = listOf("lang", "language", "label", "name", "title")
        .mapNotNull { key -> track[key]?.toString()?.trim()?.takeIf(String::isNotBlank) }
    val looksIndonesian = candidates.any { value ->
        val lower = value.lowercase()
        lower.contains("indo") || lower.contains("indonesia") ||
            Regex("(^|[^a-z])id([^a-z]|$)", RegexOption.IGNORE_CASE).containsMatchIn(value)
    }
    if (looksIndonesian) return "id"
    return candidates.firstNotNullOfOrNull { value ->
        normalizeSubtitleLanguage(value).takeIf { it != "und" }
    } ?: "und"
}

private fun preferredSubtitleLanguage(tracks: List<Map<String, Any?>>): String? {
    val available = tracks.filter { track ->
        val url = (track["url"] ?: track["file"] ?: track["src"])?.toString()
        !url.isNullOrBlank()
    }.map { subtitleTrackLanguage(it) }
    return when {
        "id" in available -> "id"
        "en" in available -> "en"
        else -> null
    }
}

/** Visual state shared by the inline player and its fullscreen overlay. */
internal enum class PlayerState { Loading, Ready, Buffering, Error }

/**
 * Tallest aspect ratio (width/height) the inline frame will take. A portrait clip taller than
 * this (e.g. a 9:16 phone capture) is pillar-boxed inside a 4:5 frame instead of growing to
 * ~1.8× the screen width and shoving the rest of the post off-screen.
 */
private const val MIN_DISPLAY_ASPECT = 0.8f // 4:5

/** Widest aspect ratio the inline frame will take, so an ultrawide clip keeps a usable height. */
private const val MAX_DISPLAY_ASPECT = 2.4f // ~21:9

internal const val DEFAULT_VIDEO_ASPECT = 16f / 9f

internal fun VideoSize.displayAspectRatio(): Float {
    if (width <= 0 || height <= 0) return DEFAULT_VIDEO_ASPECT
    val raw = (width.toFloat() * pixelWidthHeightRatio) / height.toFloat()
    return if (unappliedRotationDegrees % 180 != 0) 1f / raw else raw
}

/** How long the controls linger after the last interaction before fading, while playing. */
private const val CONTROLS_HIDE_DELAY_MS = 3000L

/** Surface width past which the controls step up to tablet-sized touch targets. */
private val WIDE_CONTROLS_MIN_WIDTH = 600.dp

/**
 * An inline video player for the short, looping, user-embedded clips that appear in rich text
 * (activity posts, forum replies, bios). Built on Media3 [ExoPlayer] + [ContentFrame] with a fully
 * custom Material 3 overlay.
 *
 * UX:
 * - **Adaptive framing** — the frame's aspect ratio is clamped to a sane range and the video is
 *   letterboxed ([ContentScale.Fit]) inside themed bars, so odd-shaped, tiny, or huge clips all sit
 *   tidily in the feed instead of distorting or dominating the screen.
 * - **Auto-hiding controls** — controls appear on tap and fade [CONTROLS_HIDE_DELAY_MS] after the
 *   last interaction while playing; they stay put while paused. A single tap toggles them; the
 *   centre button (not the whole surface) controls playback, so there are no accidental pauses.
 * - **Real scrubber** — current/total time with drag-to-seek.
 * - **Fullscreen** — keeps the same player and composition in a fullscreen overlay on the
 *   existing Activity; the host handles orientation changes without launching another page.
 * - **Robust states** — loading skeleton, mid-playback buffering spinner, and a friendly retry card.
 *
 * @param url The URL of the video to play.
 * @param modifier Optional [Modifier] for the root container.
 * @param playerCache [ExoPlayerCache] for retaining player state across recomposition / scrolling.
 * Defaults to [LocalExoPlayerCache]. When `null`, the player is self-managed and released on dispose.
 * @param artwork Drawn in place of the picture, for a source that has none such as an audio file.
 */
@ExperimentalMaterial3Api
@OptIn(UnstableApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayer(
    url: String,
    modifier: Modifier = Modifier,
    headers: Map<String, String> = emptyMap(),
    httpClient: OkHttpClient? = null,
    mimeType: String? = null,
    playerCache: ExoPlayerCache? = LocalExoPlayerCache.current,
    startMuted: Boolean = true,
    loop: Boolean = true,
    autoPlay: Boolean = false,
    useWsolaAudio: Boolean = false,
    artwork: (@Composable () -> Unit)? = null,
    sourceOptions: List<String> = emptyList(),
    onSelectSource: (Int) -> Unit = {},
    onPlaybackEnded: () -> Unit = {},
    onAutoNextChange: (Boolean) -> Unit = {},
    autoEnterFullscreen: Boolean = false,
    onFullscreenEntered: () -> Unit = {},
    onFullscreenExited: () -> Unit = {},
    onCinematicLightingChange: (Float) -> Unit = {},
    preloadUrl: String? = null,
    preloadHeaders: Map<String, String> = emptyMap(),
    onBufferComplete: () -> Unit = {},
    aniskipMalId: Int? = null,
    stretchAnimeId: Int? = null,
    aniskipEpisodeNumber: Int? = null,
    youtubeVideoId: String? = null,
    preferredVideoHeight: Int? = null,
    onPreferredVideoHeightChange: (Int) -> Unit = {},
    containerCornerRadius: Dp = 24.dp,
    playbackSpeedOverride: Float? = null,
    forceContentFit: Boolean = false,
    initialPositionMs: Long = 0L,
    onPlaybackPositionChange: (Long, Long) -> Unit = { _, _ -> },
    subtitleTracks: List<Map<String, Any?>> = emptyList()
) {
    val context = LocalContext.current
    val hostActivity = remember(context) {
        var current: Context = context
        while (current !is Activity && current is ContextWrapper) current = current.baseContext
        current as? Activity
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(youtubeVideoId) {
        FullscreenVideoBridge.youtubeVideoId.value = youtubeVideoId
    }
    LaunchedEffect(stretchAnimeId) {
        FullscreenVideoBridge.stretchAnimeId.value = stretchAnimeId
    }
    LaunchedEffect(subtitleTracks) {
        FullscreenVideoBridge.subtitleTracks.value = subtitleTracks
        FullscreenVideoBridge.translatedSubtitleAvailable.value = false
        FullscreenVideoBridge.naturalizedSubtitleAvailable.value = false
        FullscreenVideoBridge.processedSubtitleCues.value = emptyList()
        FullscreenVideoBridge.processedSubtitleLanguage.value = null
        FullscreenVideoBridge.subtitleTranslationProgress.floatValue = -1f
        // Prefer native Indonesian, then English while an automatic translation is prepared.
        FullscreenVideoBridge.selectedSubtitleLanguage.value = preferredSubtitleLanguage(subtitleTracks)
    }
    LaunchedEffect(Unit) {
        FullscreenVideoBridge.subtitleSize.floatValue = PlayerPreferences.subtitleSizeForAnime(context, stretchAnimeId)
        FullscreenVideoBridge.subtitlePosition.floatValue = PlayerPreferences.subtitlePositionForAnime(context, stretchAnimeId)
        FullscreenVideoBridge.subtitleOutline.floatValue = PlayerPreferences.subtitleOutline(context)
        FullscreenVideoBridge.subtitleOpacity.floatValue = PlayerPreferences.subtitleOpacity(context)
        FullscreenVideoBridge.subtitleOutlineOpacity.floatValue = PlayerPreferences.subtitleOutlineOpacity(context)
        FullscreenVideoBridge.subtitleBold.value = PlayerPreferences.subtitleBold(context)
        FullscreenVideoBridge.subtitleFont.value = PlayerPreferences.subtitleFont(context)
        FullscreenVideoBridge.subtitleTextColor.intValue = PlayerPreferences.subtitleTextColor(context)
        FullscreenVideoBridge.subtitleEdgeColor.intValue = PlayerPreferences.subtitleEdgeColor(context)
        FullscreenVideoBridge.subtitleShadowColor.intValue = PlayerPreferences.subtitleShadowColor(context)
        FullscreenVideoBridge.subtitleBackgroundColor.intValue = PlayerPreferences.subtitleBackgroundColor(context)
        FullscreenVideoBridge.subtitleBackgroundOpacity.floatValue = PlayerPreferences.subtitleBackgroundOpacity(context)
        FullscreenVideoBridge.subtitleItalic.value = PlayerPreferences.subtitleItalic(context)
        FullscreenVideoBridge.subtitleOutlineWidth.floatValue = PlayerPreferences.subtitleOutlineWidth(context)
        FullscreenVideoBridge.subtitleShadowWidth.floatValue = PlayerPreferences.subtitleShadowWidth(context)
        FullscreenVideoBridge.subtitleShadowRadius.floatValue = PlayerPreferences.subtitleShadowRadius(context)
        FullscreenVideoBridge.subtitleShadowDistance.floatValue = PlayerPreferences.subtitleShadowDistance(context)
        FullscreenVideoBridge.subtitleShadowAngle.floatValue = PlayerPreferences.subtitleShadowAngle(context)
        FullscreenVideoBridge.subtitleFontWeight.intValue = PlayerPreferences.subtitleFontWeight(context)
        FullscreenVideoBridge.subtitleShadowSpread.floatValue = PlayerPreferences.subtitleShadowSpread(context)
    }

    var isMuted by remember { mutableStateOf(startMuted) }
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var bufferedPositionMs by remember { mutableLongStateOf(0L) }
    var aniSkipSegments by remember(url, aniskipMalId, aniskipEpisodeNumber) { mutableStateOf<List<AniSkipSegment>>(emptyList()) }
    var isScrubbing by remember { mutableStateOf(false) }
    var videoAspectRatio by remember { mutableFloatStateOf(DEFAULT_VIDEO_ASPECT) }
    var displayMode by remember(url) { mutableStateOf(PlayerPreferences.displayMode(context)) }
    var playerState by remember { mutableStateOf(PlayerState.Loading) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // The inline surface detaches while the same player is rendered in a fullscreen Popup
    // inside this Activity. No Activity launch or player handoff occurs.
    var handedOff by remember { mutableStateOf(false) }
    var fullscreenOverlayVisible by remember { mutableStateOf(false) }
    val originalRequestedOrientation = remember(hostActivity) {
        hostActivity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    val isHandedOff by rememberUpdatedState(handedOff)
    val currentOnPlaybackEnded by rememberUpdatedState(onPlaybackEnded)
    val currentOnAutoNextChange by rememberUpdatedState(onAutoNextChange)
    val currentOnBufferComplete by rememberUpdatedState(onBufferComplete)
    val currentOnPlaybackPositionChange by rememberUpdatedState(onPlaybackPositionChange)
    // Auto Next replaces the media item without recreating this player effect.
    // Read the latest URL when disposing so the final playhead is not compared to
    // the first episode URL captured when the listener was installed.
    val currentPlaybackUrl by rememberUpdatedState(url)
    var bufferCompletionNotified by remember(url) { mutableStateOf(false) }
    var previousVideoUrl by remember { mutableStateOf(url) }
    var inlineMediaTransitionKey by remember { mutableIntStateOf(0) }
    LaunchedEffect(url) {
        if (previousVideoUrl != url) {
            inlineMediaTransitionKey++
            previousVideoUrl = url
        }
    }
    LaunchedEffect(url, aniskipMalId, aniskipEpisodeNumber, durationMs) {
        aniSkipSegments = emptyList()
        FullscreenVideoBridge.aniSkipSegments.value = emptyList()
        val id = aniskipMalId
        val number = aniskipEpisodeNumber
        if (id != null && id > 0 && number != null && number > 0 && durationMs > 0L) {
            val segments = AniSkipRepository.getSegments(id, number, durationMs)
            aniSkipSegments = segments
            FullscreenVideoBridge.aniSkipSegments.value = segments
        }
    }
    var playbackEndHandled by remember { mutableStateOf(false) }
    var selectedAudioRenderer by remember(useWsolaAudio) {
        mutableStateOf(
            if (useWsolaAudio) EpisodeAudioRendererPreferences.get(context)
            else EpisodeAudioRenderer.MEDIA3_SONIC
        )
    }
    var pendingRendererResumeMs by remember(url) { mutableLongStateOf(0L) }

    LaunchedEffect(headers, httpClient, mimeType, useWsolaAudio, selectedAudioRenderer) {
        FullscreenVideoBridge.requestHeaders = headers
        FullscreenVideoBridge.requestHttpClient = httpClient
        FullscreenVideoBridge.requestMimeType = mimeType
        FullscreenVideoBridge.requestUseWsolaAudio = useWsolaAudio
        FullscreenVideoBridge.requestAudioRenderer = selectedAudioRenderer
    }

    // Recreate only episode players when the selected audio path changes; retain the playhead.
    val exoPlayer = if (playerCache != null && !useWsolaAudio && httpClient == null) {
        remember(url, headers) { playerCache.getOrCreate(url, headers) }
    } else {
        // Keep the same ExoPlayer instance while the episode URL changes. The media-item
        // effect below performs the transition in-place, which is essential while the fullscreen
        // Dialog owns the decoder surface; recreating the player here can strand fullscreen on
        // the old surface until a rotation forces it to reconnect.
        remember(headers, httpClient, mimeType, useWsolaAudio, selectedAudioRenderer, startMuted, loop, autoPlay) {
            buildVideoExoPlayer(
                context.applicationContext,
                url,
                startMuted,
                loop,
                autoPlay,
                headers = headers,
                httpClient = httpClient,
                mimeType = mimeType,
                useWsolaAudio = useWsolaAudio,
                audioRenderer = selectedAudioRenderer
            )
        }
    }

    val translationScope = rememberCoroutineScope()
    val translateEnglishSubtitle: (String) -> Unit = { englishUrl ->
        if (FullscreenVideoBridge.subtitleTranslationProgress.floatValue < 0f &&
            !FullscreenVideoBridge.translatedSubtitleAvailable.value
        ) {
            translationScope.launch {
                FullscreenVideoBridge.subtitleTranslationProgress.floatValue = 0f

                // Start the on-device ML Kit pass immediately. It can populate the same
                // Indonesian translated track while the existing Google Translate pass runs.
                // Google Translate remains authoritative and replaces the temporary cues later.
                val mlKitJob = launch {
                    val quickCues = runCatching {
                        withContext(Dispatchers.IO) {
                            SubtitleTranslationUtils.translateEnglishSubtitleWithMlKit(
                                context = context,
                                url = englishUrl,
                                headers = headers,
                                httpClient = httpClient
                            )
                        }
                    }.getOrDefault(emptyList())

                    if (quickCues.isNotEmpty() &&
                        !FullscreenVideoBridge.translatedSubtitleAvailable.value &&
                        exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString() == url
                    ) {
                        FullscreenVideoBridge.processedSubtitleCues.value = quickCues
                        FullscreenVideoBridge.processedSubtitleLanguage.value = "id-translated"
                        FullscreenVideoBridge.selectedSubtitleLanguage.value = "id-translated"
                        FullscreenVideoBridge.translatedSubtitleAvailable.value = true
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                            .build()
                    }
                }

                val translatedCues = runCatching {
                    withContext(Dispatchers.IO) {
                        val file = SubtitleTranslationUtils.translateEnglishSubtitle(
                            context = context,
                            url = englishUrl,
                            headers = headers,
                            httpClient = httpClient
                        ) { percent ->
                            FullscreenVideoBridge.subtitleTranslationProgress.floatValue = percent.toFloat()
                        }
                        file?.let { SubtitleTranslationUtils.parseTimedCues(it) }.orEmpty()
                    }
                }.getOrDefault(emptyList())

                if (translatedCues.isNotEmpty() &&
                    exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString() == url
                ) {
                    // Render the processed subtitle as a sidecar overlay. Do not replace the
                    // MediaItem or call prepare(): that would reload the video and interrupt playback.
                    FullscreenVideoBridge.processedSubtitleCues.value = translatedCues
                    FullscreenVideoBridge.processedSubtitleLanguage.value = "id-translated"
                    FullscreenVideoBridge.selectedSubtitleLanguage.value = "id-translated"
                    FullscreenVideoBridge.translatedSubtitleAvailable.value = true
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                        .build()
                }
                FullscreenVideoBridge.subtitleTranslationProgress.floatValue = -1f
                // Do not let an unfinished quick pass overwrite the final online translation.
                if (translatedCues.isNotEmpty()) mlKitJob.cancel()
            }
        }
    }
    DisposableEffect(exoPlayer, url) {
        FullscreenVideoBridge.translateSubtitle = translateEnglishSubtitle
        onDispose {
            if (FullscreenVideoBridge.translateSubtitle === translateEnglishSubtitle) {
                FullscreenVideoBridge.translateSubtitle = null
            }
        }
    }

    LaunchedEffect(exoPlayer) {
        val resumeAt = pendingRendererResumeMs
        if (resumeAt > 0L) {
            exoPlayer.seekTo(resumeAt)
            pendingRendererResumeMs = 0L
        }
    }

    // YouTube adaptive manifests expose separate video renditions. Cap the selected
    // track height so the quality menu changes the actual Media3 track without restarting
    // playback or losing the current position.
    LaunchedEffect(exoPlayer, preferredVideoHeight) {
        val maxHeight = preferredVideoHeight ?: Int.MAX_VALUE
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setMaxVideoSize(Int.MAX_VALUE, maxHeight)
            .build()
    }

    // Keep one player instance for the lifetime of this episode panel. When Auto Next changes
    // the source, the fullscreen overlay follows the replacement player without an Activity handoff.
    LaunchedEffect(exoPlayer, url, mimeType, subtitleTracks) {
        val currentUri = exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString()
        val selectedLanguage = preferredSubtitleLanguage(subtitleTracks)
        if (currentUri != url || exoPlayer.currentMediaItem?.localConfiguration?.subtitleConfigurations?.size != subtitleTracks.size) {
            // Auto Next reaches this effect after STATE_ENDED. Preserve the last visible frame
            // before Media3 replaces the TextureView contents with the next media item.
            if (playbackEndHandled && currentUri != null && currentUri != url) {
                PlayerSurfaceRegistry.captureTransitionFrame(exoPlayer)
            }
            playbackEndHandled = false
            isScrubbing = false
            positionMs = 0L
            durationMs = 0L
            bufferedPositionMs = 0L
            errorMessage = null
            playerState = PlayerState.Loading
            val subtitleConfigurations = subtitleTracks.mapNotNull { subtitle ->
                val subtitleUrl = (subtitle["url"] ?: subtitle["file"] ?: subtitle["src"])?.toString()?.takeIf { it.startsWith("http://") || it.startsWith("https://") } ?: return@mapNotNull null
                val rawLanguage = (subtitle["label"] ?: subtitle["name"] ?: subtitle["lang"] ?: subtitle["language"] ?: subtitle["title"])?.toString()?.takeIf(String::isNotBlank) ?: "und"
                val language = subtitleTrackLanguage(subtitle)
                val lowerUrl = subtitleUrl.substringBefore('?').lowercase()
                val subtitleMime = when {
                    lowerUrl.endsWith(".vtt") -> "text/vtt"
                    lowerUrl.endsWith(".srt") -> "application/x-subrip"
                    lowerUrl.endsWith(".ass") || lowerUrl.endsWith(".ssa") -> "text/x-ssa"
                    lowerUrl.endsWith(".ttml") || lowerUrl.endsWith(".xml") -> "application/ttml+xml"
                    else -> (subtitle["mimeType"] ?: subtitle["mime_type"])?.toString() ?: "text/vtt"
                }
                MediaItem.SubtitleConfiguration.Builder(android.net.Uri.parse(subtitleUrl))
                    .setMimeType(subtitleMime)
                    .setLanguage(language)
                    .setLabel(rawLanguage)
                    .setSelectionFlags(0)
                    .build()
            }
            FullscreenVideoBridge.translatedSubtitleAvailable.value = false
            FullscreenVideoBridge.naturalizedSubtitleAvailable.value = false
            FullscreenVideoBridge.processedSubtitleCues.value = emptyList()
            FullscreenVideoBridge.processedSubtitleLanguage.value = null
            FullscreenVideoBridge.subtitleTranslationProgress.floatValue = -1f
            FullscreenVideoBridge.selectedSubtitleLanguage.value = selectedLanguage
            DiagnosticLog.appendAsync("VideoPlayer", "I", "setMediaItem mimeType=$mimeType subtitleTracks=${subtitleConfigurations.size} wsola=$useWsolaAudio")
            exoPlayer.setMediaItem(
                MediaItem.Builder()
                    .setUri(url)
                    .setMimeType(mimeType)
                    .setSubtitleConfigurations(subtitleConfigurations)
                    .build()
            )
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, selectedLanguage.isNullOrBlank())
                .apply { if (!selectedLanguage.isNullOrBlank()) setPreferredTextLanguage(selectedLanguage) }
                .build()
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true

            FullscreenVideoBridge.translatedSubtitleAvailable.value = false
            FullscreenVideoBridge.subtitleTranslationProgress.floatValue = -1f

        }

        // Run even when this player already has the same media item (for example, when
        // reopening a cached player). The translation handler prevents duplicate work.
        if (selectedLanguage == "en") {
            val englishSubtitleUrl = subtitleTracks.firstOrNull {
                subtitleTrackLanguage(it) == "en"
            }?.let { track ->
                (track["url"] ?: track["file"] ?: track["src"])?.toString()
                    ?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
            }
            if (englishSubtitleUrl != null) translateEnglishSubtitle(englishSubtitleUrl)
        }

        // Restore after Media3 is ready; the player may already have been created with this URL.
        if (initialPositionMs > 0L) {
            var attempts = 0
            while (exoPlayer.playbackState != Player.STATE_READY && attempts < 120) {
                delay(100L)
                attempts++
            }
            if (exoPlayer.playbackState == Player.STATE_READY) exoPlayer.seekTo(initialPositionMs)
        }

        // Prepare naturalized Indonesian as an overlay, without replacing the active MediaItem.
        val nativeIndonesian = subtitleTracks.firstOrNull { track ->
            subtitleTrackLanguage(track) == "id"
        }
        val nativeSubtitleUrl = (nativeIndonesian?.get("url") ?: nativeIndonesian?.get("file") ?: nativeIndonesian?.get("src"))
            ?.toString()?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
        val alreadyProcessedIndonesian =
            FullscreenVideoBridge.processedSubtitleLanguage.value == "id" &&
                FullscreenVideoBridge.processedSubtitleCues.value.isNotEmpty()
        if (nativeSubtitleUrl != null && !alreadyProcessedIndonesian) {
            val naturalizedCues = runCatching {
                withContext(Dispatchers.IO) {
                    val file = SubtitleTranslationUtils.naturalizeIndonesianSubtitle(
                        context = context,
                        url = nativeSubtitleUrl,
                        headers = headers,
                        httpClient = httpClient
                    ) { }
                    file?.let { SubtitleTranslationUtils.parseTimedCues(it) }.orEmpty()
                }
            }.getOrDefault(emptyList())
            if (naturalizedCues.isNotEmpty() &&
                exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString() == url
            ) {
                FullscreenVideoBridge.processedSubtitleCues.value = naturalizedCues
                FullscreenVideoBridge.processedSubtitleLanguage.value = "id"
                FullscreenVideoBridge.naturalizedSubtitleAvailable.value = true
                if (FullscreenVideoBridge.selectedSubtitleLanguage.value == "id") {
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                        .build()
                }
            }
        }
    }

    LaunchedEffect(exoPlayer, handedOff) {
        if (handedOff && FullscreenVideoBridge.isFullscreen &&
            FullscreenVideoBridge.player !== exoPlayer
        ) {
            val previousPlayer = FullscreenVideoBridge.player
            exoPlayer.playWhenReady = true
            FullscreenVideoBridge.player = exoPlayer
            // Give the fullscreen overlay time to attach the replacement surface before
            // disposing the previous decoder. Cached players remain owned by their cache.
            delay(150L)
            if (previousPlayer != null && previousPlayer !== exoPlayer &&
                FullscreenVideoBridge.player === exoPlayer
            ) {
                if (playerCache == null || useWsolaAudio) previousPlayer.release()
                else previousPlayer.pause()
            }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspectRatio = videoSize.displayAspectRatio()
                }
            }

            override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                DiagnosticLog.appendAsync("VideoPlayer", "I", "isPlaying=$isPlayingNow state=${exoPlayer.playbackState} positionMs=${exoPlayer.currentPosition.coerceAtLeast(0L)}")
                isPlaying = isPlayingNow
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                DiagnosticLog.appendAsync("VideoPlayer", "I", "playbackState=$playbackState playWhenReady=${exoPlayer.playWhenReady} isPlaying=${exoPlayer.isPlaying} positionMs=${exoPlayer.currentPosition.coerceAtLeast(0L)} bufferedMs=${exoPlayer.bufferedPosition.coerceAtLeast(0L)}")
                if (playbackState == Player.STATE_READY &&
                    exoPlayer.playWhenReady && !exoPlayer.isPlaying
                ) {
                    exoPlayer.play()
                }
                if (playbackState == Player.STATE_ENDED && !isHandedOff && !playbackEndHandled) {
                    playbackEndHandled = true
                    currentOnPlaybackEnded()
                }
                if (playbackState == Player.STATE_READY) {
                    val d = exoPlayer.duration
                    if (d > 0) durationMs = d
                }
                playerState = mapPlaybackState(playbackState, playerState)
            }

            override fun onPlayerError(error: PlaybackException) {
                // Already being retried by the player itself, see buildVideoExoPlayer.
                if (exoPlayer.playbackState != Player.STATE_IDLE) return
                android.util.Log.e(
                    "VideoPlayer",
                    "Playback error code: ${error.errorCode}, message: ${error.message}",
                    error
                )
                DiagnosticLog.append(
                    "VideoPlayer",
                    "E",
                    "Playback error code=${error.errorCode} name=${error.errorCodeName} state=${exoPlayer.playbackState} positionMs=${exoPlayer.currentPosition.coerceAtLeast(0L)}",
                    error
                )
                DiagnosticLog.appendMemorySnapshot("player-error")
                playerState = PlayerState.Error
                errorMessage = playbackErrorMessage(context, error)
            }
        }

        // Sync initial state from an already-prepared cached player.
        if (exoPlayer.playbackState == Player.STATE_READY) {
            playerState = PlayerState.Ready
            if (exoPlayer.duration > 0) durationMs = exoPlayer.duration
            bufferedPositionMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
        }
        if (exoPlayer.videoSize.width > 0 && exoPlayer.videoSize.height > 0) {
            videoAspectRatio = exoPlayer.videoSize.displayAspectRatio()
        }
        isPlaying = exoPlayer.isPlaying
        val initialSpeed = playbackSpeedOverride ?: PlayerPreferences.playbackSpeed(context)
        DiagnosticLog.appendAsync("VideoPlayer", "I", "player attached state=${exoPlayer.playbackState} speed=$initialSpeed wsola=$useWsolaAudio")
        exoPlayer.setPlaybackParameters(PlaybackParameters(initialSpeed, 1f))
        exoPlayer.volume = if (PlayerPreferences.isMuted(context, startMuted)) 0f else FullscreenVideoBridge.volumeGain.floatValue
        isMuted = exoPlayer.volume == 0f
        exoPlayer.addListener(listener)

        onDispose {
            // Capture the actual Media3 playhead before this player is detached or released.
            // The periodic 250 ms reporter can be between ticks when the episode sheet closes.
            val disposedMediaUrl = exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString()
            if (disposedMediaUrl == currentPlaybackUrl) {
                val finalPosition = exoPlayer.currentPosition.coerceAtLeast(0L)
                val finalDuration = exoPlayer.duration.takeIf { it > 0L } ?: durationMs
                if (finalPosition > 0L) {
                    currentOnPlaybackPositionChange(finalPosition, finalDuration)
                }
            }
            exoPlayer.removeListener(listener)
            // This composable owns self-managed episode players. If its episode sheet is removed
            // during a rotation, a fullscreen dialog hosted inside that sheet is removed too;
            // retaining the bridge reference would leave an audio-only orphan playing underneath
            // the next episode. Auto Next replaces the bridge player before the old effect disposes,
            // so the previous player still follows the normal release path.
            if (FullscreenVideoBridge.player === exoPlayer && isHandedOff) {
                // The fullscreen host lives outside the episode sheet. If rotation disposes the
                // sheet window, keep the decoder alive for that host instead of orphaning playback.
                FullscreenVideoBridge.ownerDisposed = true
            } else {
                if (FullscreenVideoBridge.player === exoPlayer) {
                    FullscreenVideoBridge.player = null
                    FullscreenVideoBridge.isFullscreen = false
                }
                if (playerCache == null || useWsolaAudio) exoPlayer.release() else exoPlayer.pause()
            }
        }
    }

    // Start warming the next source as soon as its URL is resolved. Waiting for the
    // current episode's large forward buffer delayed this work until playback was nearly over,
    // which made Auto Next visibly pause between episodes.
    LaunchedEffect(exoPlayer, preloadUrl, preloadHeaders) {
        val nextUrl = preloadUrl?.takeIf { it.isNotBlank() && it != url } ?: return@LaunchedEffect
        val nextPlayer = buildVideoExoPlayer(
            context.applicationContext,
            nextUrl,
            muted = true,
            loop = false,
            autoPlay = false,
            headers = preloadHeaders,
            useWsolaAudio = useWsolaAudio,
            audioRenderer = selectedAudioRenderer,
            preloadBufferPercent = 80
        )
        try {
            // prepare() starts reading the opening segment into the shared disk cache.
            awaitCancellation()
        } finally {
            nextPlayer.release()
        }
    }

    // Some audio processors can delay Media3's STATE_ENDED callback after the video reaches
    // its final timestamp. Stop at the real media duration and dispatch auto-next exactly once.
    LaunchedEffect(exoPlayer, isPlaying, isHandedOff, durationMs) {
        if (!exoPlayer.playWhenReady || isHandedOff || durationMs <= 0L || playbackEndHandled) return@LaunchedEffect
        while (exoPlayer.playWhenReady && !isHandedOff && !playbackEndHandled) {
            if (exoPlayer.playbackState == Player.STATE_READY &&
                exoPlayer.currentPosition >= durationMs - 400L
            ) {
                delay(700L)
                if (!playbackEndHandled &&
                    exoPlayer.playbackState != Player.STATE_BUFFERING &&
                    exoPlayer.currentPosition >= durationMs - 250L
                ) {
                    playbackEndHandled = true
                    exoPlayer.pause()
                    currentOnPlaybackEnded()
                    break
                }
            }
            delay(150L)
        }
    }

    // Keep the timeline and buffered range moving during both playback and buffering.
    // isPlaying becomes false while Media3 is buffering, so gating this loop on isPlaying
    // freezes the buffer bar precisely when it needs to show progress.
    LaunchedEffect(exoPlayer, url, isScrubbing) {
        while (!isScrubbing) {
            // During Auto Next without a preload, the same ExoPlayer is kept mounted while
            // the next episode's source is resolved. Do not publish the previous item's playhead
            // under the newly selected episode key during that transition.
            val activeMediaUrl = exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString()
            // Buffer telemetry must keep updating so buffer-complete detection can trigger
            // next-episode source resolution. Only gate the persisted playhead by episode URL.
            bufferedPositionMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
            val d = exoPlayer.duration
            if (d > 0) durationMs = d
            if (activeMediaUrl == url) {
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                currentOnPlaybackPositionChange(positionMs, d.takeIf { it > 0L } ?: durationMs)
            }
            delay(250L)
        }
    }

    // Resolve the next episode only when the current episode is fully buffered.
    // This avoids network/provider work during normal playback.
    LaunchedEffect(url, bufferedPositionMs, durationMs, bufferCompletionNotified) {
        if (!bufferCompletionNotified &&
            durationMs > 0L &&
            bufferedPositionMs >= durationMs
        ) {
            bufferCompletionNotified = true
            currentOnBufferComplete()
        }
    }

    // Pause on background, resume on foreground (only if it was playing). Skipped while the
    // fullscreen overlay is active; its playback observer owns foreground/background handling.
    DisposableEffect(lifecycleOwner, exoPlayer) {
        var resumeAfterLifecyclePause = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    if (!isHandedOff) {
                        resumeAfterLifecyclePause = exoPlayer.isPlaying
                        if (resumeAfterLifecyclePause) exoPlayer.pause()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (resumeAfterLifecyclePause && !isHandedOff) exoPlayer.play()
                    resumeAfterLifecyclePause = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(exoPlayer) {
        FullscreenVideoBridge.onPlaybackEnded = {
            // Auto Next changes the media item while the fullscreen overlay remains mounted.
            currentOnPlaybackEnded()
        }
        FullscreenVideoBridge.onAutoNextChange = { currentOnAutoNextChange(it) }
        onDispose {
            // The parent fullscreen host may outlive the sheet's platform window during rotation.
            // Keep callbacks alive for the handed-off player until fullscreen actually exits.
            if (!isHandedOff) {
                FullscreenVideoBridge.onPlaybackEnded = null
                FullscreenVideoBridge.onAutoNextChange = null
            }
        }
    }

    val onPlayPause: () -> Unit = { if (exoPlayer.playWhenReady) exoPlayer.pause() else exoPlayer.play() }
    val onToggleMute: () -> Unit = {
        isMuted = !isMuted
        PlayerPreferences.setMuted(context, isMuted)
        exoPlayer.volume = if (isMuted) 0f else FullscreenVideoBridge.volumeGain.floatValue
    }
    val onSeek: (Float) -> Unit = { fraction ->
        isScrubbing = true
        val d = durationMs
        if (d > 0) {
            positionMs = (fraction * d).toLong()
            exoPlayer.seekTo(positionMs)
        }
    }
    val onSeekFinished: () -> Unit = { isScrubbing = false }
    val onRetry: () -> Unit = {
        playerState = PlayerState.Loading
        errorMessage = null
        // The failed source stays set, so preparing again retries it with whatever extractor
        // settings the player last chose for this file.
        exoPlayer.prepare()
    }
    val closeFullscreen: () -> Unit = {
        fullscreenOverlayVisible = false
        handedOff = false
        FullscreenVideoBridge.isFullscreen = false
        FullscreenVideoBridge.player = null
        FullscreenVideoBridge.requestCloseFullscreen = null
        hostActivity?.requestedOrientation = originalRequestedOrientation
        if (FullscreenVideoBridge.ownerDisposed) {
            FullscreenVideoBridge.ownerDisposed = false
            FullscreenVideoBridge.onPlaybackEnded = null
            FullscreenVideoBridge.onAutoNextChange = null
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                { exoPlayer.release() },
                180L
            )
        }
        onFullscreenExited()
    }
    val onEnterFullscreen: () -> Unit = {
        if (!fullscreenOverlayVisible && !FullscreenVideoBridge.isFullscreen) {
            FullscreenVideoBridge.player = exoPlayer
            FullscreenVideoBridge.aspectRatio.floatValue = videoAspectRatio
            FullscreenVideoBridge.ownerDisposed = false
            FullscreenVideoBridge.requestCloseFullscreen = closeFullscreen
            FullscreenVideoBridge.isFullscreen = true
            handedOff = true
            fullscreenOverlayVisible = true
            // Keep the existing fullscreen orientation behavior unchanged.
            hostActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            onFullscreenEntered()
        }
    }

    // System bars follow the actual display orientation, not just the fullscreen flag.
    // MainActivity handles orientation changes without being recreated, so include the
    // current configuration in the effect keys and re-apply immersive mode after each rotation.
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    LaunchedEffect(fullscreenOverlayVisible, hostActivity, isLandscape) {
        val window = hostActivity?.window ?: return@LaunchedEffect
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (fullscreenOverlayVisible && isLandscape) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Never leave the Activity in immersive mode if the player composition is removed.
    DisposableEffect(hostActivity) {
        onDispose {
            hostActivity?.window?.let { window ->
                WindowInsetsControllerCompat(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    LaunchedEffect(
        playerState,
        autoEnterFullscreen,
        handedOff,
        FullscreenVideoBridge.isFullscreen
    ) {
        // The fullscreen host survives the sheet's window being recreated on rotation. A fresh
        // inline composition must not interpret its Ready state as a new auto-fullscreen request.
        if (autoEnterFullscreen &&
            playerState == PlayerState.Ready &&
            !handedOff &&
            !FullscreenVideoBridge.isFullscreen
        ) {
            onEnterFullscreen()
        }
    }

    // Keep the source's real aspect ratio: the frame always takes the full available width,
    // then grows vertically for portrait video instead of cropping it into a fixed 4:5 box.
    val displayAspect = videoAspectRatio.coerceAtLeast(0.1f)

    Box(
        modifier = (if (forceContentFit) {
            // Fixed-frame embeds (such as YouTube's 16:9 player) must use the parent's
            // full bounds; PlayerSurface then fits the source video inside that frame.
            modifier.fillMaxSize()
        } else {
            modifier.fillMaxWidth().aspectRatio(displayAspect)
        })
            .clip(RoundedCornerShape(containerCornerRadius))
            // Black, not a surface tint: any letterboxing a clip's aspect leaves should read as
            // part of the picture rather than a pale frame around it.
            .background(Color.Black)
    ) {
        if (playerState != PlayerState.Error) {
            PlayerSurface(
                exoPlayer = exoPlayer,
                active = !handedOff,
                sourceUrl = url,
                requestHeaders = headers,
                requestHttpClient = httpClient,
                requestMimeType = mimeType,
                useWsolaAudio = useWsolaAudio,
                audioRenderer = selectedAudioRenderer,
                modifier = Modifier.fillMaxSize(),
                contentScale = if (forceContentFit) ContentScale.Fit else when (displayMode) {
                    "Isi layar" -> ContentScale.Crop
                    "Stretch" -> ContentScale.FillBounds
                    else -> ContentScale.Fit
                }
            )
            if (artwork != null) {
                Box(Modifier.fillMaxSize()) { artwork() }
            }
        }

        PlayerStatusVisuals(
            isLoading = playerState == PlayerState.Loading,
            isBuffering = playerState == PlayerState.Buffering,
            errorMessage = if (playerState == PlayerState.Error) errorMessage else null,
            showShimmer = true,
            onRetry = onRetry
        )

        if (playerState == PlayerState.Ready || playerState == PlayerState.Buffering || playerState == PlayerState.Loading || playerState == PlayerState.Error) {
            VideoControlsOverlay(
                isPlaying = isPlaying,
                isBuffering = playerState == PlayerState.Buffering || playerState == PlayerState.Loading,
                isMuted = isMuted,
                positionMs = positionMs,
                durationMs = durationMs,
                bufferedPositionMs = bufferedPositionMs,
                skipSegments = aniSkipSegments,
                isFullscreen = false,
                onPlayPause = onPlayPause,
                onToggleMute = onToggleMute,
                onSetVolumeGain = { gain ->
                    FullscreenVideoBridge.volumeGain.floatValue = gain
                    if (!isMuted) exoPlayer.volume = gain
                },
                onSeek = onSeek,
                onSeekBy = { delta ->
                    val target = (exoPlayer.currentPosition + delta).coerceIn(0L, durationMs.coerceAtLeast(0L))
                    exoPlayer.seekTo(target)
                    positionMs = target
                },
                onSeekFinished = onSeekFinished,
                onSetPlaybackSpeed = { exoPlayer.setPlaybackParameters(PlaybackParameters(it, 1f)) },
                playbackSpeedOverride = playbackSpeedOverride,
                audioRenderer = if (useWsolaAudio) selectedAudioRenderer else null,
                onSelectAudioRenderer = { renderer ->
                    pendingRendererResumeMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    playerState = PlayerState.Loading
                    EpisodeAudioRendererPreferences.set(context, renderer)
                    selectedAudioRenderer = renderer
                },
                sourceOptions = sourceOptions,
                onSelectSource = onSelectSource,
                onAutoNextChange = onAutoNextChange,
                onCinematicLightingChange = { intensity -> FullscreenVideoBridge.cinematicIntensity.floatValue = intensity },
                displayMode = displayMode,
                onDisplayModeChange = { mode ->
                    displayMode = mode
                    PlayerPreferences.setDisplayMode(context, mode)
                },
                onToggleFullscreen = onEnterFullscreen,
                onBack = null,
                openInYouTubeVideoId = youtubeVideoId,
                youtubeQuality = preferredVideoHeight.takeIf { !youtubeVideoId.isNullOrBlank() },
                onYouTubeQualityChange = onPreferredVideoHeightChange,
                streamQuality = preferredVideoHeight.takeIf { youtubeVideoId.isNullOrBlank() },
                onStreamQualityChange = onPreferredVideoHeightChange,
                controlsTransitionKey = inlineMediaTransitionKey,
                subtitleAnimeId = FullscreenVideoBridge.stretchAnimeId.value,
                subtitleTracks = subtitleTracks,
                onTranslateSubtitle = translateEnglishSubtitle,
                onSelectSubtitle = { language ->
                    val languageCode = if (language == "id-translated") "id-translated" else language?.let(::normalizeSubtitleLanguage)
                    FullscreenVideoBridge.selectedSubtitleLanguage.value = languageCode
                    val useProcessedOverlay = languageCode != null &&
                        languageCode == FullscreenVideoBridge.processedSubtitleLanguage.value &&
                        FullscreenVideoBridge.processedSubtitleCues.value.isNotEmpty()
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, languageCode == null || useProcessedOverlay)
                        .apply { if (languageCode != null && !useProcessedOverlay) setPreferredTextLanguage(languageCode) }
                        .build()
                }
            )
        }
    }


}

/**
 * Activity-composition sibling for episode sheets. Keeping this Dialog outside the
 * ModalBottomSheet's platform window prevents a rotation from disposing the fullscreen player
 * together with the sheet. The sheet can remain visually/modal underneath without owning this
 * window or its decoder surface.
 */
@OptIn(UnstableApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun FullscreenVideoHost() {
    val player = FullscreenVideoBridge.player
    if (!FullscreenVideoBridge.isFullscreen || player == null) return

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = false
        )
    ) {
        BackHandler(enabled = true) {
            FullscreenVideoBridge.requestCloseFullscreen?.invoke()
        }
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        val dialogConfiguration = LocalConfiguration.current
        val dialogIsLandscape = dialogConfiguration.orientation == Configuration.ORIENTATION_LANDSCAPE
        DisposableEffect(dialogWindow, dialogIsLandscape) {
            val window = dialogWindow
            if (window != null && dialogIsLandscape) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else if (window != null) {
                WindowInsetsControllerCompat(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
            onDispose {
                if (window != null) {
                    WindowInsetsControllerCompat(window, window.decorView)
                        .show(WindowInsetsCompat.Type.systemBars())
                }
            }
        }
        LaunchedEffect(dialogWindow, dialogIsLandscape) {
            val window = dialogWindow ?: return@LaunchedEffect
            if (dialogIsLandscape) {
                repeat(4) {
                    WindowInsetsControllerCompat(window, window.decorView)
                        .hide(WindowInsetsCompat.Type.systemBars())
                    delay(250L)
                }
            }
        }
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            FullscreenVideoContent(
                player = player,
                aspectRatio = FullscreenVideoBridge.aspectRatio.floatValue,
                stretchAnimeId = FullscreenVideoBridge.stretchAnimeId.value,
                onClose = { FullscreenVideoBridge.requestCloseFullscreen?.invoke() }
            )
        }
    }
}

/** Maps an ExoPlayer playback-state int to a [PlayerState], preserving the buffering/loading nuance. */
internal fun mapPlaybackState(playbackState: Int, current: PlayerState): PlayerState = when (playbackState) {
    Player.STATE_READY -> PlayerState.Ready
    Player.STATE_BUFFERING ->
        if (current == PlayerState.Ready || current == PlayerState.Buffering) PlayerState.Buffering
        else PlayerState.Loading
    Player.STATE_ENDED -> PlayerState.Ready
    Player.STATE_IDLE -> current
    else -> current
}

/** Friendly, user-facing copy for a playback failure. */
internal fun playbackErrorMessage(context: Context, error: PlaybackException): String {
    val status = error.httpStatusCode()
    val messageRes = when {
        status == HTTP_TOO_MANY_REQUESTS -> R.string.player_error_rate_limited
        status != null && status >= 500 -> R.string.player_error_server
        status == HTTP_NOT_FOUND || status == HTTP_GONE -> R.string.player_error_missing

        else -> when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                R.string.player_error_network

            PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> R.string.player_error_missing

            // The host answered with something that is not video, which in practice is an
            // error page from a struggling CDN rather than a dead file.
            PlaybackException.ERROR_CODE_IO_INVALID_HTTP_CONTENT_TYPE,
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> R.string.player_error_server

            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FAILED -> R.string.player_error_format

            else -> R.string.player_error_generic
        }
    }
    return context.getString(messageRes)
}

/**
 * The HTTP status behind a playback failure, when there was one.
 *
 * Media3 reports a 503 and a 404 under codes that read alike, so the status is what separates
 * "the host is down, wait" from "this file is gone, do not bother waiting". It sits on the
 * cause chain rather than the exception itself.
 */
private fun PlaybackException.httpStatusCode(): Int? {
    var cause: Throwable? = this
    while (cause != null) {
        if (cause is InvalidResponseCodeException) return cause.responseCode
        cause = cause.cause
    }
    return null
}

private const val HTTP_TOO_MANY_REQUESTS = 429
private const val HTTP_NOT_FOUND = 404
private const val HTTP_GONE = 410

/**
 * Tracks the one TextureView currently allowed to own an ExoPlayer output.
 *
 * During the inline/fullscreen handoff, Compose can dispose the old view after the new view has
 * already attached. A blind clear from that stale view would then clear the new output too,
 * leaving audio running over a black picture. Detach is therefore conditional on the view still
 * being the registered owner.
 */
@OptIn(UnstableApi::class)
private object PlayerSurfaceRegistry {
    private data class AttachedSurface(
        val view: TextureView,
        val surfaceTexture: android.graphics.SurfaceTexture?
    )
    private val attachedViews = java.util.WeakHashMap<ExoPlayer, AttachedSurface>()
    private val transitionFrames = java.util.WeakHashMap<ExoPlayer, androidx.compose.runtime.MutableState<android.graphics.Bitmap?>>()

    fun transitionFrameState(player: ExoPlayer): androidx.compose.runtime.MutableState<android.graphics.Bitmap?> =
        synchronized(this) {
            transitionFrames.getOrPut(player) { mutableStateOf(null) }
        }

    fun captureTransitionFrame(player: ExoPlayer) {
        val view = synchronized(this) { attachedViews[player]?.view } ?: return
        if (!view.isAttachedToWindow || !view.isAvailable || view.width <= 0 || view.height <= 0) return
        val scale = minOf(1f, 720f / view.width.toFloat())
        val bitmapWidth = (view.width * scale).roundToInt().coerceAtLeast(1)
        val bitmapHeight = (view.height * scale).roundToInt().coerceAtLeast(1)
        val bitmap = runCatching { view.getBitmap(bitmapWidth, bitmapHeight) }.getOrNull() ?: return
        transitionFrameState(player).value = bitmap
    }

    fun clearTransitionFrame(player: ExoPlayer) {
        transitionFrameState(player).value = null
    }

    @Synchronized
    fun attach(player: ExoPlayer, view: TextureView, force: Boolean = false) {
        if (!view.isAttachedToWindow || !view.isAvailable) return
        val currentSurface = view.surfaceTexture
        val attached = attachedViews[player]
        // Normally keep the decoder output untouched. After returning from fullscreen or a
        // display rotation, however, Android can keep the same TextureView/SurfaceTexture object
        // while Media3's output has been detached internally. Force one explicit rebind then.
        if (attached?.view === view && attached.surfaceTexture === currentSurface && !force) return
        if (force && attached?.view === view) {
            player.clearVideoTextureView(view)
            attachedViews.remove(player)
        }
        player.setVideoTextureView(view)
        attachedViews[player] = AttachedSurface(view, currentSurface)
    }

    @Synchronized
    fun detach(player: ExoPlayer, view: TextureView) {
        if (attachedViews[player]?.view !== view) return
        player.clearVideoTextureView(view)
        attachedViews.remove(player)
    }
}

private class CinematicBackdropView(context: Context) : android.view.View(context) {
    private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)
    private var frame: android.graphics.Bitmap? = null
    private var frameWidth = 0
    private var frameHeight = 0
    private var zoom = 1.22f

    fun capture(source: TextureView, blurDp: Float, zoomFactor: Float, resolutionPercent: Float) {
        if (!source.isAvailable || source.width <= 0 || source.height <= 0) return
        val scale = resolutionPercent.coerceIn(0f, 100f) / 100f
        val width = (source.width * scale).toInt().coerceAtLeast(1)
        val height = (source.height * scale).toInt().coerceAtLeast(1)
        if (frame == null || frameWidth != width || frameHeight != height) {
            frame?.recycle()
            frame = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
            frameWidth = width
            frameHeight = height
        }
        try {
            val targetFrame = frame ?: return
            source.getBitmap(targetFrame)
            zoom = zoomFactor.coerceIn(1f, 1.8f)
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                val radius = blurDp * resources.displayMetrics.density
                setRenderEffect(if (radius > 0f) android.graphics.RenderEffect.createBlurEffect(radius, radius, android.graphics.Shader.TileMode.CLAMP) else null)
            }
            invalidate()
        } catch (_: Throwable) {
            // Surface recreation during rotation is transient; the next capture refreshes it.
        }
    }

    override fun onDraw(canvas: android.graphics.Canvas) {
        super.onDraw(canvas)
        val bitmap = frame ?: return
        val scale = maxOf(width.toFloat() / bitmap.width, height.toFloat() / bitmap.height) * zoom
        val drawWidth = bitmap.width * scale
        val drawHeight = bitmap.height * scale
        val left = (width - drawWidth) / 2f
        val top = (height - drawHeight) / 2f
        canvas.drawBitmap(bitmap, null, android.graphics.RectF(left, top, left + drawWidth, top + drawHeight), paint)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        frame?.recycle()
        frame = null
        frameWidth = 0
        frameHeight = 0
    }
}


/**
 * The native video surface. [active] hands the shared [exoPlayer] to exactly one surface at a time
 * (inline vs. fullscreen activity), so the two never fight over it. [ContentScale.Fit] letterboxes
 * the real video inside whatever frame it's given. A TextureView rather than a SurfaceView, so the
 * video respects Compose clipping and z-order in animated and bottom-sheet containers.
 */
@OptIn(UnstableApi::class)
@Composable
internal fun PlayerSurface(
    exoPlayer: ExoPlayer,
    active: Boolean,
    sourceUrl: String? = exoPlayer.currentMediaItem?.localConfiguration?.uri?.toString(),
    requestHeaders: Map<String, String> = emptyMap(),
    requestHttpClient: OkHttpClient? = null,
    requestMimeType: String? = null,
    useWsolaAudio: Boolean = false,
    audioRenderer: EpisodeAudioRenderer = EpisodeAudioRenderer.MEDIA3_SONIC,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    stretchScaleX: Float = 1f
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var textureView by remember(exoPlayer) { mutableStateOf<TextureView?>(null) }
    val transitionFrameState = remember(exoPlayer) { PlayerSurfaceRegistry.transitionFrameState(exoPlayer) }
    val transitionFrame by transitionFrameState
    var subtitleCues by remember(exoPlayer) { mutableStateOf<List<Cue>>(emptyList()) }
    var subtitlePlaybackPositionMs by remember(exoPlayer) { mutableLongStateOf(exoPlayer.currentPosition.coerceAtLeast(0L)) }
    LaunchedEffect(exoPlayer) {
        while (true) {
            subtitlePlaybackPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            delay(100L)
        }
    }
    var videoSize by remember(exoPlayer) { mutableStateOf(exoPlayer.videoSize) }
    val cinematicEnabled = PlayerPreferences.cinematicEnabled(context)
    val latestContentScale by rememberUpdatedState(contentScale)
    val latestStretchScaleX by rememberUpdatedState(stretchScaleX)
    val latestActive by rememberUpdatedState(active)
    fun updateTextureTransform(view: TextureView) {
        val width = view.width.toFloat()
        val height = view.height.toFloat()
        val sourceWidth = videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio
        val sourceHeight = videoSize.height.toFloat()
        if (width <= 0f || height <= 0f || sourceWidth <= 0f || sourceHeight <= 0f) return
        val sourceAspect = videoSize.displayAspectRatio()
        val targetAspect = width / height
        var scaleX = 1f
        var scaleY = 1f
        when (latestContentScale) {
            ContentScale.Fit -> if (sourceAspect > targetAspect) scaleY = targetAspect / sourceAspect else scaleX = sourceAspect / targetAspect
            ContentScale.Crop -> if (sourceAspect > targetAspect) scaleX = sourceAspect / targetAspect else scaleY = targetAspect / sourceAspect
            else -> Unit
        }
        val matrix = Matrix().apply {
            setRotate(videoSize.unappliedRotationDegrees.toFloat(), width / 2f, height / 2f)
            postScale(scaleX, scaleY, width / 2f, height / 2f)
        }
        view.setTransform(matrix)
    }
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(size: VideoSize) { videoSize = size }
            override fun onCues(cueGroup: CueGroup) { subtitleCues = cueGroup.cues }
            override fun onRenderedFirstFrame() {
                PlayerSurfaceRegistry.clearTransitionFrame(exoPlayer)
            }
            override fun onPlayerError(error: PlaybackException) {
                PlayerSurfaceRegistry.clearTransitionFrame(exoPlayer)
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }
    val cinematicIntensity = FullscreenVideoBridge.cinematicIntensity.floatValue
    val blur = FullscreenVideoBridge.cinematicBlur.floatValue
    val brightness = FullscreenVideoBridge.cinematicBrightness.floatValue
    val vignette = FullscreenVideoBridge.cinematicVignette.floatValue
    val zoom = FullscreenVideoBridge.cinematicZoom.floatValue
    val resolutionPercent = FullscreenVideoBridge.cinematicResolutionPercent.floatValue
    val subtitleAnimeId = FullscreenVideoBridge.stretchAnimeId.value
    var cinematicBackdrop by remember(exoPlayer) { mutableStateOf<CinematicBackdropView?>(null) }
    LaunchedEffect(exoPlayer, active, textureView) {
        val view = textureView ?: return@LaunchedEffect
        if (active) {
            if (exoPlayer.playbackState == Player.STATE_IDLE) exoPlayer.prepare()
            // Wait only for the initial TextureView surface. Rotation and surface recreation are
            // handled by the view's attach/layout callbacks below, not by perpetual polling.
            while (!view.isAvailable) delay(16L)
            PlayerSurfaceRegistry.attach(exoPlayer, view, force = true)
        } else {
            PlayerSurfaceRegistry.detach(exoPlayer, view)
        }
    }
    DisposableEffect(exoPlayer, textureView) {
        onDispose {
            textureView?.let { PlayerSurfaceRegistry.detach(exoPlayer, it) }
        }
    }
    // Do not forcibly clear/rebind the output after STATE_READY or a media transition.
    // This can detach the decoder while the next episode's audio continues, producing
    // the frozen-picture/audio-only state. Reattach only when the owning surface actually changes.
    DisposableEffect(exoPlayer, textureView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                textureView?.let { view ->
                    view.post {
                        if (latestActive && view.isAttachedToWindow && view.isAvailable) {
                            PlayerSurfaceRegistry.attach(exoPlayer, view, force = true)
                            updateTextureTransform(view)
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val cinematicActive = active && cinematicEnabled && cinematicIntensity > 0f
    // One ExoPlayer/decoder feeds the sharp TextureView. The ambient layer mirrors frames from
    // that same output at reduced resolution; it never creates or synchronizes a second player.
    LaunchedEffect(exoPlayer, textureView, cinematicBackdrop, cinematicActive, blur, zoom, resolutionPercent) {
        val source = textureView
        val backdrop = cinematicBackdrop
        if (!cinematicActive || source == null || backdrop == null) return@LaunchedEffect
        // Capture once per display vsync instead of polling at 12 fps. The mirrored
        // layer therefore updates at the same presentation cadence as the TextureView output.
        while (true) {
            withFrameNanos { }
            if (source.isAttachedToWindow && source.isAvailable) {
                backdrop.capture(source, blur, zoom, resolutionPercent)
            }
        }
    }

    BoxWithConstraints(modifier) {
        val subtitleContainerHeight = maxHeight
        val subtitleContainerHeightPx = with(LocalDensity.current) { subtitleContainerHeight.toPx() }
        if (cinematicActive) {
            // Keep all cinematic color overlays inside the duplicated backdrop layer.
            // The foreground TextureView below must remain completely untouched.
            Box(Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx -> CinematicBackdropView(ctx).also { cinematicBackdrop = it } },
                    update = { view -> if (cinematicBackdrop !== view) cinematicBackdrop = view },
                    modifier = Modifier.fillMaxSize()
                )
                if (brightness < 0f) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = -brightness * 0.75f)))
                }
                if (brightness > 0f) {
                    Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = brightness * 0.45f)))
                }
                if (vignette > 0f) {
                    Box(Modifier.fillMaxSize().background(
                        Brush.radialGradient(
                            0.0f to Color.Transparent,
                            0.45f to Color.Black.copy(alpha = vignette * 0.45f),
                            1.0f to Color.Black.copy(alpha = vignette),
                            radius = 900f
                        )
                    ))
                }
            }
        }
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).also { view ->
                    textureView = view
                    view.addOnAttachStateChangeListener(object : android.view.View.OnAttachStateChangeListener {
                        override fun onViewAttachedToWindow(attachedView: android.view.View) {
                            attachedView.post {
                                val texture = attachedView as TextureView
                                if (latestActive && texture.isAvailable) {
                                    PlayerSurfaceRegistry.attach(exoPlayer, texture, force = true)
                                    updateTextureTransform(texture)
                                }
                            }
                        }
                        override fun onViewDetachedFromWindow(detachedView: android.view.View) = Unit
                    })
                    view.addOnLayoutChangeListener { changed, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
                        val texture = changed as TextureView
                        updateTextureTransform(texture)
                        // Reattach when rotation recreates the underlying SurfaceTexture
                        // without replacing the Compose TextureView instance.
                        val sizeChanged = (right - left) != (oldRight - oldLeft) ||
                            (bottom - top) != (oldBottom - oldTop)
                        if (latestActive && texture.isAvailable && sizeChanged) {
                            PlayerSurfaceRegistry.attach(exoPlayer, texture, force = true)
                        }
                    }
                }
            },
            update = { view ->
                // AndroidView keeps its TextureView instance when the surrounding player changes
                // (server switch or Auto Next). The TextureView must be registered again for the
                // new ExoPlayer; otherwise audio advances while the old final frame stays visible
                // until a rotation happens to recreate the AndroidView.
                if (textureView !== view) textureView = view
                view.scaleX = latestStretchScaleX
                updateTextureTransform(view)
            },
            // Keep the foreground video sharp and at its original scale. Only the
            // duplicated background surface receives cinematic zoom and blur.
            modifier = Modifier.fillMaxSize()
        )
        // Keep the previous episode's final picture above TextureView until the next
        // episode has actually rendered its first video frame.
        transitionFrame?.let { frame ->
            Image(
                bitmap = frame.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Live cues and the style preview share this exact AniSync subtitle renderer.
        val processedSubtitleLanguage = FullscreenVideoBridge.processedSubtitleLanguage.value
        val selectedLanguage = FullscreenVideoBridge.selectedSubtitleLanguage.value
        val processedSubtitleText = if (
            processedSubtitleLanguage != null && selectedLanguage == processedSubtitleLanguage
        ) {
            FullscreenVideoBridge.processedSubtitleCues.value
                .filter { subtitlePlaybackPositionMs >= it.startMs && subtitlePlaybackPositionMs < it.endMs }
                .joinToString("\n") { it.text }
        } else ""
        val subtitleText = if (processedSubtitleText.isNotBlank()) {
            processedSubtitleText
        } else if (processedSubtitleLanguage != null && selectedLanguage == processedSubtitleLanguage) {
            ""
        } else {
            subtitleCues.mapNotNull { it.text?.toString()?.takeIf(String::isNotBlank) }
                .joinToString("\n")
        }
        val subtitleTextOpacity = FullscreenVideoBridge.subtitleOpacity.floatValue
        val subtitleOutlineOpacity = FullscreenVideoBridge.subtitleOutlineOpacity.floatValue
        val subtitleTextBase = FullscreenVideoBridge.subtitleTextColor.intValue
        val subtitleEdgeBase = FullscreenVideoBridge.subtitleEdgeColor.intValue
        val subtitleBackgroundBase = FullscreenVideoBridge.subtitleBackgroundColor.intValue
        val subtitleBackgroundOpacity = FullscreenVideoBridge.subtitleBackgroundOpacity.floatValue
        val subtitleFontName = FullscreenVideoBridge.subtitleFont.value
        val subtitleFontWeight = FullscreenVideoBridge.subtitleFontWeight.intValue
        val subtitleItalic = FullscreenVideoBridge.subtitleItalic.value
        val subtitleOutlineWidth = FullscreenVideoBridge.subtitleOutlineWidth.floatValue
        val subtitleShadowBlur = FullscreenVideoBridge.subtitleShadowRadius.floatValue
        val subtitleShadowSpread = FullscreenVideoBridge.subtitleShadowSpread.floatValue
        val subtitleShadowWidth = FullscreenVideoBridge.subtitleShadowWidth.floatValue
        val subtitleShadowDistance = FullscreenVideoBridge.subtitleShadowDistance.floatValue
        val subtitleShadowAngle = FullscreenVideoBridge.subtitleShadowAngle.floatValue
        val subtitleShadowColor = FullscreenVideoBridge.subtitleShadowColor.intValue
        val subtitleSize = FullscreenVideoBridge.subtitleSize.floatValue
        val subtitlePosition = FullscreenVideoBridge.subtitlePosition.floatValue

        if (active && subtitleText.isNotBlank() && FullscreenVideoBridge.selectedSubtitleLanguage.value != null) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = maxHeight * subtitlePosition.coerceIn(0f, 0.75f))
                    .fillMaxWidth(0.94f)
                    .wrapContentHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                SubtitleStylePreviewText(
                    text = subtitleText,
                    font = subtitleFontName,
                    sizeSp = subtitleSize.coerceIn(16f, 80f),
                    weight = subtitleFontWeight,
                    italic = subtitleItalic,
                    textColor = subtitleTextBase,
                    textOpacity = subtitleTextOpacity,
                    outlineColor = subtitleEdgeBase,
                    outlineOpacity = subtitleOutlineOpacity,
                    outlineWidthDp = subtitleOutlineWidth,
                    shadowColor = subtitleShadowColor,
                    shadowRadiusDp = subtitleShadowBlur,
                    shadowSpreadDp = subtitleShadowSpread,
                    shadowWidthDp = subtitleShadowWidth,
                    shadowDistanceDp = subtitleShadowDistance,
                    shadowAngleDegrees = subtitleShadowAngle,
                    backgroundColor = subtitleBackgroundBase,
                    backgroundOpacity = subtitleBackgroundOpacity
                )
            }
        }

    }
}

/**
 * Non-interactive (except retry) status layer: loading skeleton, mid-playback buffering spinner, and
 * error card. Shared by the inline and fullscreen presentations.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlayerStatusVisuals(
    isLoading: Boolean,
    isBuffering: Boolean,
    errorMessage: String?,
    showShimmer: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Keep the loading timer alive when Media3 transitions from initial Loading to Buffering.
    // The player continues buffering immediately; only the visual indicator is delayed.
    var showLoadingIndicator by remember { mutableStateOf(false) }
    val loadingActive = isLoading || isBuffering
    LaunchedEffect(loadingActive) {
        showLoadingIndicator = false
        if (loadingActive) {
            delay(1_000L)
            showLoadingIndicator = true
        }
    }

    Box(modifier.fillMaxSize()) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (showShimmer) Modifier.shimmerEffect() else Modifier.background(Color.Black)),
                contentAlignment = Alignment.Center
            ) {
                // Keep the loading background responsive, but only show the spinner after
                // one uninterrupted second of loading or buffering.
                if (showLoadingIndicator) {
                    LoadingIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (isBuffering && !isLoading && errorMessage == null && showLoadingIndicator) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(
                    modifier = Modifier.size(48.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        AnimatedVisibility(visible = errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                // The player is locked to the clip's aspect ratio, so this column has to fit a
                // box it does not control. It scrolls rather than clipping, which is what used
                // to cut the retry button in half once a message ran to two lines.
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.BrokenImage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = errorMessage ?: stringResource(R.string.player_error_generic),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(10.dp))

                    FilledTonalButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(100),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.retry),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelGestureHud(
    percent: Int,
    accentColor: Color,
    contentColor: Color,
    icon: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accentColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Box(
                Modifier.width(104.dp).height(5.dp).clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.24f))
            ) {
                Box(
                    Modifier.fillMaxWidth(percent.coerceIn(0, 100) / 100f)
                        .height(5.dp).clip(CircleShape)
                        .background(contentColor)
                )
            }
        }
    }
}

/**
 * The auto-hiding control surface drawn over the video. Owns its own visibility so the inline and
 * fullscreen instances hide independently. A single tap on empty space toggles the controls; the
 * centre button — not the whole surface — toggles playback, which avoids accidental pauses.
 *
 * @param onBack When non-null, a back affordance is shown (used by fullscreen to close).
 */
@Composable
internal fun VideoControlsOverlay(
    isPlaying: Boolean,
    isBuffering: Boolean,
    isMuted: Boolean,
    positionMs: Long,
    durationMs: Long,
    bufferedPositionMs: Long = 0L,
    skipSegments: List<AniSkipSegment> = emptyList(),
    isFullscreen: Boolean,
    onPlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onSetVolumeGain: (Float) -> Unit = {},
    onSeek: (Float) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekFinished: () -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    audioRenderer: EpisodeAudioRenderer? = null,
    onSelectAudioRenderer: (EpisodeAudioRenderer) -> Unit = {},
    sourceOptions: List<String>,
    onSelectSource: (Int) -> Unit,
    onAutoNextChange: (Boolean) -> Unit = {},
    onCinematicLightingChange: (Float) -> Unit = {},
    onResetStretch: () -> Unit = {},
    displayMode: String = "Fit",
    onDisplayModeChange: (String) -> Unit = {},
    onToggleFullscreen: () -> Unit,
    onBack: (() -> Unit)?,
    openInYouTubeVideoId: String? = null,
    youtubeQuality: Int? = null,
    onYouTubeQualityChange: (Int) -> Unit = {},
    streamQuality: Int? = null,
    onStreamQualityChange: (Int) -> Unit = {},
    controlsTransitionKey: Int? = null,
    playbackSpeedOverride: Float? = null,
    subtitleAnimeId: Int? = null,
    subtitleTracks: List<Map<String, Any?>> = emptyList(),
    onSelectSubtitle: (String?) -> Unit = {},
    onTranslateSubtitle: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var customSubtitleFonts by remember {
        mutableStateOf(runCatching {
            val raw = context.getSharedPreferences("anisync_custom_subtitle_fonts", Context.MODE_PRIVATE)
                .getString("items", "[]") ?: "[]"
            val array = org.json.JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val name = item.optString("name")
                val file = item.optString("file")
                if (name.isNotBlank() && file.isNotBlank() && File(context.filesDir, "subtitle_fonts/$file").isFile) name to file else null
            }
        }.getOrDefault(emptyList()))
    }
    val importSubtitleFontLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val displayName = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                    .orEmpty()
                val extension = displayName.substringAfterLast('.', "").lowercase()
                require(extension in setOf("ttf", "otf", "ttc")) { "Pilih file font TTF, OTF, atau TTC." }
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("File font tidak bisa dibaca.")
                val digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(bytes).joinToString("") { "%02x".format(it) }.take(20)
                val fileName = "$digest.$extension"
                val directory = File(context.filesDir, "subtitle_fonts").apply { mkdirs() }
                val fontFile = File(directory, fileName)
                fontFile.writeBytes(bytes)
                Typeface.createFromFile(fontFile)
                val fontName = displayName.substringBeforeLast('.', displayName).ifBlank { "Font impor" }
                val updated = customSubtitleFonts.filterNot { it.second == fileName } + (fontName to fileName)
                customSubtitleFonts = updated
                val array = org.json.JSONArray()
                updated.forEach { (name, file) ->
                    array.put(org.json.JSONObject().put("name", name).put("file", file))
                }
                context.getSharedPreferences("anisync_custom_subtitle_fonts", Context.MODE_PRIVATE)
                    .edit().putString("items", array.toString()).apply()
                val fontToken = "custom-font-file:$fileName"
                FullscreenVideoBridge.subtitleFont.value = fontToken
                PlayerPreferences.setSubtitleFont(context, fontToken)
                Toast.makeText(context, "Font subtitle berhasil diimpor: $fontName", Toast.LENGTH_SHORT).show()
            }.onFailure { error ->
                Toast.makeText(context, error.message ?: "Gagal mengimpor font.", Toast.LENGTH_LONG).show()
            }
        }
    }
    val hostWindow = remember(context) {
        var current = context
        while (current !is android.app.Activity && current is ContextWrapper) current = current.baseContext
        (current as? android.app.Activity)?.window
    }
    val audioManager = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val originalWindowBrightness = remember(hostWindow) { hostWindow?.attributes?.screenBrightness ?: -1f }
    var brightnessLevel by remember(hostWindow) {
        mutableFloatStateOf(
            if (originalWindowBrightness >= 0f) originalWindowBrightness
            else (AndroidSettings.System.getInt(context.contentResolver, AndroidSettings.System.SCREEN_BRIGHTNESS, 128) / 255f)
        )
    }
    var volumeLevel by remember(audioManager) {
        mutableFloatStateOf(
            FullscreenVideoBridge.volumePercent.floatValue.takeIf { it >= 0f }
                ?: audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() /
                    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        )
    }
    var levelHud by remember { mutableStateOf<String?>(null) }
    var levelHudRevision by remember { mutableIntStateOf(0) }
    var controlsVisible by remember { mutableStateOf(true) }
    // Subtitle language tags are not unique: providers often expose several tracks as FRA/und.
    // Track the selected URL so the checkmark belongs to one exact provider track only.
    var selectedSubtitleTrackUrl by remember(subtitleTracks) { mutableStateOf<String?>(null) }
    var suppressPauseReveal by remember { mutableStateOf(false) }
    var lastControlsTransitionKey by remember { mutableStateOf(controlsTransitionKey) }
    // Bumped on every interaction to restart the auto-hide countdown.
    var interactions by remember { mutableIntStateOf(0) }
    var seekFeedback by remember { mutableStateOf<String?>(null) }
    // Keep the label through AnimatedVisibility's exit transition so text and pill fade together.
    var seekFeedbackText by remember { mutableStateOf<String?>(null) }
    var seekFeedbackForward by remember { mutableStateOf(true) }
    var accumulatedSeekMs by remember { mutableLongStateOf(0L) }
    var quickSettingsExpanded by remember { mutableStateOf(false) }
    val seekInteractionSource = remember { MutableInteractionSource() }
    val isSeekDragging by seekInteractionSource.collectIsDraggedAsState()
    var subtitleSettingsExpanded by remember { mutableStateOf(false) }
    var subtitleStyleExpanded by remember { mutableStateOf(false) }
    var subtitleTouchLocked by remember {
        mutableStateOf(context.getSharedPreferences("anisync_subtitle_touch", Context.MODE_PRIVATE).getBoolean("locked", false))
    }
    var selectedSpeed by remember { mutableFloatStateOf(playbackSpeedOverride ?: PlayerPreferences.playbackSpeed(context)) }
    var temporarySpeedActive by remember { mutableStateOf(false) }
    var autoNextEnabled by remember { mutableStateOf(PlayerPreferences.autoNext(context)) }
    var rememberPlaybackStateEnabled by remember { mutableStateOf(PlayerPreferences.rememberPlaybackState(context)) }
    var autoSkipOpeningEnabled by remember { mutableStateOf(PlayerPreferences.autoSkipOpening(context)) }
    var autoSkipEndingEnabled by remember { mutableStateOf(PlayerPreferences.autoSkipEnding(context)) }
    var skipNotice by remember { mutableStateOf<String?>(null) }
    // Retain the label until AnimatedVisibility finishes fading out the pill.
    var skipNoticeText by remember { mutableStateOf<String?>(null) }
    var lastAutoSkippedSegment by remember { mutableStateOf<String?>(null) }
    var cinematicEnabled by remember { mutableStateOf(PlayerPreferences.cinematicEnabled(context)) }
    var cinematicSettingsExpanded by remember { mutableStateOf(false) }
    var cinematicIntensity by remember { mutableFloatStateOf(PlayerPreferences.cinematicIntensity(context)) }
    var cinematicBlur by remember { mutableFloatStateOf(PlayerPreferences.cinematicBlur(context)) }
    var cinematicBrightness by remember { mutableFloatStateOf(PlayerPreferences.cinematicBrightness(context)) }
    var cinematicVignette by remember { mutableFloatStateOf(PlayerPreferences.cinematicVignette(context)) }
    var cinematicZoom by remember { mutableFloatStateOf(PlayerPreferences.cinematicZoom(context)) }
    var cinematicResolutionPercent by remember { mutableFloatStateOf(PlayerPreferences.cinematicResolutionPercent(context)) }
    LaunchedEffect(Unit) {
        FullscreenVideoBridge.cinematicIntensity.floatValue = if (cinematicEnabled) cinematicIntensity else 0f
        FullscreenVideoBridge.cinematicBlur.floatValue = cinematicBlur
        FullscreenVideoBridge.cinematicBrightness.floatValue = cinematicBrightness
        FullscreenVideoBridge.cinematicVignette.floatValue = cinematicVignette
        FullscreenVideoBridge.cinematicZoom.floatValue = cinematicZoom
        FullscreenVideoBridge.cinematicResolutionPercent.floatValue = cinematicResolutionPercent
    }

    // Restore the window's original brightness when this player surface is disposed.
    DisposableEffect(hostWindow) {
        onDispose {
            hostWindow?.let { window ->
                window.attributes = window.attributes.apply {
                    screenBrightness = originalWindowBrightness
                }
            }
        }
    }
    LaunchedEffect(levelHud, levelHudRevision) {
        if (levelHud != null) {
            delay(1100)
            levelHud = null
        }
    }

    // Push the saved preference to the host player so auto-next behaves consistently after reopening.
    LaunchedEffect(Unit) { onAutoNextChange(autoNextEnabled) }

    // Keep controls pinned while a player panel is open or the seek bar is being dragged.
    val controlsPinned = cinematicSettingsExpanded || quickSettingsExpanded ||
        subtitleSettingsExpanded || subtitleStyleExpanded || isSeekDragging
    LaunchedEffect(controlsPinned) {
        if (controlsPinned) controlsVisible = true
    }
    // Auto-hide while playing, but never while the user is interacting with an open panel or seek bar.
    LaunchedEffect(controlsVisible, isPlaying, isBuffering, interactions, controlsPinned) {
        if (controlsVisible && isPlaying && !isBuffering && !controlsPinned) {
            delay(CONTROLS_HIDE_DELAY_MS)
            if (!controlsPinned) controlsVisible = false
        }
    }
    // A new media item (Auto Next) starts with controls hidden. Suppress the
    // normal pause-reveal behavior during the brief transition between items.
    LaunchedEffect(controlsTransitionKey) {
        if (controlsTransitionKey != null && lastControlsTransitionKey != controlsTransitionKey) {
            controlsVisible = false
            suppressPauseReveal = true
            lastControlsTransitionKey = controlsTransitionKey
        }
    }
    LaunchedEffect(isPlaying, suppressPauseReveal) {
        if (isPlaying && suppressPauseReveal) suppressPauseReveal = false
    }

    // Always reveal controls when playback pauses or stalls.
    LaunchedEffect(isPlaying, isBuffering, controlsPinned) {
        if (isBuffering && !controlsPinned) controlsVisible = false
        else if (!isPlaying && !suppressPauseReveal) controlsVisible = true
    }

    val poke: () -> Unit = { interactions++ }
    val handleSeekDoubleTap: (Boolean) -> Unit = { forward ->
        val step = if (forward) 10_000L else -10_000L
        accumulatedSeekMs = if (seekFeedback != null && seekFeedbackForward == forward) {
            accumulatedSeekMs + step
        } else {
            step
        }
        seekFeedbackForward = forward
        onSeekBy(step)
        val seconds = kotlin.math.abs(accumulatedSeekMs / 1000L)
        seekFeedbackText = (if (forward) "+" else "-") + "$seconds detik"
        seekFeedback = seekFeedbackText
        controlsVisible = false
    }
    LaunchedEffect(seekFeedback) {
        if (seekFeedback != null) {
            delay(850)
            seekFeedback = null
        } else {
            // Wait for AnimatedVisibility's fade-out before clearing the retained label.
            delay(240)
            seekFeedbackText = null
            accumulatedSeekMs = 0L
        }
    }
    val fraction = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val bufferedFraction = if (durationMs > 0) (bufferedPositionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val activeSkipSegment = skipSegments.firstOrNull { positionMs >= it.startMs && positionMs < it.endMs }

    LaunchedEffect(activeSkipSegment?.startMs, activeSkipSegment?.endMs, durationMs, autoSkipOpeningEnabled, autoSkipEndingEnabled) {
        val segment = activeSkipSegment
        if (segment == null) {
            lastAutoSkippedSegment = null
            return@LaunchedEffect
        }
        val segmentKey = "${segment.label}:${segment.startMs}:${segment.endMs}"
        if (lastAutoSkippedSegment == segmentKey) return@LaunchedEffect
        val shouldSkip = when (segment.label) {
            "Opening" -> autoSkipOpeningEnabled
            "Ending" -> autoSkipEndingEnabled
            else -> false
        }
        if (shouldSkip && durationMs > 0L) {
            // Mark before seeking so a quick recomposition cannot trigger a second seek.
            lastAutoSkippedSegment = segmentKey
            onSeek((segment.endMs.toFloat() / durationMs).coerceIn(0f, 1f))
            onSeekFinished()
            skipNoticeText = "${segment.label} dilewati"
            skipNotice = skipNoticeText
            controlsVisible = false
        }
    }
    LaunchedEffect(skipNotice) {
        if (skipNotice != null) {
            delay(1400L)
            skipNotice = null
        } else {
            // Keep the text alive during the pill's fade-out, just like seek feedback.
            delay(260L)
            skipNoticeText = null
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        // Controls are laid out against the surface they sit on, not the device: a tablet's
        // fullscreen video is two to three times the width of a phone's, and phone-sized touch
        // targets look stranded on it.
        val wide = maxWidth >= WIDE_CONTROLS_MIN_WIDTH
        val buttonSize = if (wide) 56.dp else 40.dp
        val buttonIconSize = if (wide) 28.dp else 20.dp
        val playSize = when {
            wide -> 96.dp
            isFullscreen -> 72.dp
            else -> 64.dp
        }
        val playIconSize = when {
            wide -> 48.dp
            isFullscreen -> 36.dp
            else -> 30.dp
        }
        val edgePadding = if (wide) 20.dp else 12.dp
        val timeStyle = if (wide) MaterialTheme.typography.titleSmall
        else MaterialTheme.typography.labelSmall

        // Single tap reveals/hides controls. Double tap: left/right seeks cumulatively,
        // while the centre pauses or resumes instead of seeking.
        val subtitleTouchHeightPx = with(LocalDensity.current) { 140.dp.toPx() }
        val subtitleTouchEnabled = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE && !subtitleTouchLocked
        fun isSubtitleTouch(offset: Offset, width: Float, height: Float): Boolean {
            if (!subtitleTouchEnabled) return false
            val bottom = height - height * FullscreenVideoBridge.subtitlePosition.floatValue
            val top = bottom - subtitleTouchHeightPx
            return offset.x in (width * 0.03f)..(width * 0.97f) &&
                offset.y in top..bottom &&
                FullscreenVideoBridge.selectedSubtitleLanguage.value != null
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(subtitleAnimeId, subtitleTouchEnabled) {
                    if (!subtitleTouchEnabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (!isSubtitleTouch(down.position, size.width.toFloat(), size.height.toFloat())) {
                            return@awaitEachGesture
                        }
                        // Claim the subtitle gesture from the Initial pass so the video-level
                        // pinch/stretch recognizer cannot process the same two-finger movement.
                        down.consume()
                        var previousCentroid = down.position
                        var previousSpan = 0f
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break
                            val centroid = Offset(
                                pressed.map { it.position.x }.average().toFloat(),
                                pressed.map { it.position.y }.average().toFloat()
                            )
                            val panY = centroid.y - previousCentroid.y
                            // Vertical movement changes subtitle position only with one finger.
                            // With two fingers, reserve the whole gesture for subtitle scaling.
                            if (pressed.size == 1 && panY != 0f) {
                                val current = FullscreenVideoBridge.subtitlePosition.floatValue
                                val moved = (current - panY / size.height.coerceAtLeast(1).toFloat())
                                    .coerceIn(0f, 0.75f)
                                FullscreenVideoBridge.subtitlePosition.floatValue = moved
                                PlayerPreferences.setSubtitlePositionForAnime(context, subtitleAnimeId, moved)
                            }
                            if (pressed.size >= 2) {
                                val dx = pressed[0].position.x - pressed[1].position.x
                                val dy = pressed[0].position.y - pressed[1].position.y
                                val span = kotlin.math.hypot(dx, dy)
                                if (previousSpan > 0f && span > 0f) {
                                    val zoom = span / previousSpan
                                    val current = FullscreenVideoBridge.subtitleSize.floatValue
                                    val resized = (current * zoom).coerceIn(16f, 80f)
                                    FullscreenVideoBridge.subtitleSize.floatValue = resized
                                    PlayerPreferences.setSubtitleSize(context, resized)
                                }
                                previousSpan = span
                            } else {
                                previousSpan = 0f
                            }
                            event.changes.forEach { it.consume() }
                            previousCentroid = centroid
                        } while (event.changes.any { it.pressed })
                    }
                }
                .pointerInput(Unit) {
                    // detectTapGestures waits for the double-tap window before firing onTap.
                    // This prevents the first tap from briefly revealing controls when the user
                    // is actually performing a double-tap seek/play-pause gesture.
                    detectTapGestures(
                        onPress = { offset ->
                            tryAwaitRelease()
                            if (!isSubtitleTouch(offset, size.width.toFloat(), size.height.toFloat()) && temporarySpeedActive) {
                                temporarySpeedActive = false
                                onSetPlaybackSpeed(selectedSpeed)
                            }
                        },
                        onLongPress = { offset ->
                            if (!isSubtitleTouch(offset, size.width.toFloat(), size.height.toFloat())) {
                                temporarySpeedActive = true
                                onSetPlaybackSpeed(2f)
                                controlsVisible = false
                            }
                        },
                        onTap = { offset ->
                            if (!isSubtitleTouch(offset, size.width.toFloat(), size.height.toFloat())) {
                                suppressPauseReveal = false
                                controlsVisible = !controlsVisible
                                poke()
                            }
                        },
                        onDoubleTap = { offset ->
                            if (!isSubtitleTouch(offset, size.width.toFloat(), size.height.toFloat())) {
                            val xFraction = offset.x / size.width.toFloat().coerceAtLeast(1f)
                            when {
                                xFraction < 0.35f || xFraction > 0.65f -> {
                                    handleSeekDoubleTap(xFraction > 0.65f)
                                }
                                else -> {
                                    accumulatedSeekMs = 0L
                                    seekFeedback = null
                                    suppressPauseReveal = true
                                    onPlayPause()
                                }
                            }
                            controlsVisible = false
                            }
                        }
                    )
                }
                .pointerInput(hostWindow, audioManager) {
                    var brightnessGesture = false
                    var gestureEnabled = false
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            val horizontalDeadZone = 36.dp.toPx()
                            val verticalDeadZone = 36.dp.toPx()
                            gestureEnabled = offset.x >= horizontalDeadZone &&
                                offset.x <= size.width - horizontalDeadZone &&
                                offset.y >= verticalDeadZone &&
                                offset.y <= size.height - verticalDeadZone &&
                                !isSubtitleTouch(offset, size.width.toFloat(), size.height.toFloat())
                            if (!gestureEnabled) {
                                levelHud = null
                                return@detectVerticalDragGestures
                            }
                            brightnessGesture = offset.x < size.width / 2f
                            if (!brightnessGesture) {
                                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                volumeLevel = FullscreenVideoBridge.volumePercent.floatValue.takeIf { it >= 0f }
                                    ?: audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume
                            }
                            levelHud = if (brightnessGesture) "brightness" else "volume"
                            controlsVisible = false
                        },
                        onVerticalDrag = { change, dragAmount ->
                            if (!gestureEnabled) return@detectVerticalDragGestures
                            change.consume()
                            val delta = -dragAmount / size.height.coerceAtLeast(1).toFloat() * 1.6f
                            if (brightnessGesture) {
                                brightnessLevel = (brightnessLevel + delta).coerceIn(0.01f, 1f)
                                hostWindow?.let { window ->
                                    window.attributes = window.attributes.apply {
                                        screenBrightness = brightnessLevel
                                    }
                                }
                            } else {
                                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                // Keep the gesture's full 0–100% range. Select the next
                                // higher system step, then attenuate it slightly in ExoPlayer.
                                // This fills the gaps without requiring gain above 1.0.
                                volumeLevel = (volumeLevel + delta).coerceIn(0f, 1f)
                                FullscreenVideoBridge.volumePercent.floatValue = volumeLevel
                                val upperStep = kotlin.math.ceil(volumeLevel * maxVolume)
                                    .toInt().coerceIn(0, maxVolume)
                                val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                if (upperStep != current) {
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, upperStep, 0)
                                }
                                val upperLevel = upperStep.toFloat() / maxVolume
                                val gain = if (upperStep == 0) 0f
                                    else (volumeLevel / upperLevel).coerceIn(0f, 1f)
                                onSetVolumeGain(gain)
                            }
                            levelHudRevision++
                        },
                        onDragEnd = { gestureEnabled = false },
                        onDragCancel = { gestureEnabled = false }
                    )
                }
        )

        AnimatedVisibility(
            visible = levelHud == "brightness",
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = edgePadding)
        ) {
            LevelGestureHud(
                percent = (brightnessLevel * 100).roundToInt(),
                accentColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Filled.Brightness6, contentDescription = null) }
            )
        }
        AnimatedVisibility(
            visible = levelHud == "volume",
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = edgePadding)
        ) {
            LevelGestureHud(
                percent = (volumeLevel * 100).roundToInt(),
                accentColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null) }
            )
        }

        AnimatedVisibility(
            visible = seekFeedback != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(if (seekFeedbackForward) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(horizontal = edgePadding)
                // Route double-taps on the feedback pill itself to the same seek action.
                // The direction is the side currently showing the feedback.
                .pointerInput(seekFeedbackForward) {
                    detectTapGestures(
                        onDoubleTap = { handleSeekDoubleTap(seekFeedbackForward) }
                    )
                }
        ) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.Black.copy(alpha = 0.72f), contentColor = Color.White) {
                Text(
                    text = seekFeedbackText.orEmpty(),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        AnimatedVisibility(
            visible = skipNotice != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = edgePadding)
        ) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = Color.Black.copy(alpha = 0.76f),
                contentColor = Color.White
            ) {
                Text(
                    text = skipNoticeText.orEmpty(),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // The visible controls layer sits above the video tap surface. Let taps
                    // on its empty areas dismiss the controls; child buttons keep their clicks.
            ) {
                // Back (fullscreen only).
                if (onBack != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.5f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(edgePadding)
                            .size(buttonSize)
                    ) {
                        IconButton(onClick = { poke(); onBack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                modifier = Modifier.size(buttonIconSize)
                            )
                        }
                    }
                }

                // Quick Settings (top-end), replacing the old mute shortcut.
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.5f),
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(edgePadding)
                        .size(buttonSize)
                ) {
                    IconButton(onClick = { poke(); quickSettingsExpanded = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Pengaturan cepat", modifier = Modifier.size(buttonIconSize))
                    }
                }
                if (subtitleSettingsExpanded && subtitleTracks.isNotEmpty()) {
                    Dialog(
                        onDismissRequest = { subtitleSettingsExpanded = false },
                        properties = DialogProperties(usePlatformDefaultWidth = false)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.92f).dp),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Subtitle", style = MaterialTheme.typography.headlineSmall)
                                        Text(
                                            "Pilih trek dan atur tampilannya",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TextButton(onClick = { subtitleSettingsExpanded = false }) {
                                        Text("Selesai")
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = { subtitleStyleExpanded = true; poke() },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Kustomisasi Subtitle") }
                                    Text(
                                        "Atur font, ukuran, warna, outline, bayangan, transparansi, dan posisi subtitle.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    SubtitleSettingsSection("Pilih subtitle") {
                                        val availableTracks = subtitleTracks.mapIndexedNotNull { index, sub ->
                                            val subtitleUrl = (sub["url"] ?: sub["file"] ?: sub["src"])?.toString()
                                                ?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
                                                ?: return@mapIndexedNotNull null
                                            val label = (sub["label"] ?: sub["name"] ?: sub["lang"] ?: sub["language"] ?: sub["title"])?.toString()
                                                ?.takeIf(String::isNotBlank) ?: "Subtitle ${index + 1}"
                                            Triple(subtitleTrackLanguage(sub), label, subtitleUrl)
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (FullscreenVideoBridge.selectedSubtitleLanguage.value == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                                                .clickable { selectedSubtitleTrackUrl = null; onSelectSubtitle(null); poke() }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Mati", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                                            if (FullscreenVideoBridge.selectedSubtitleLanguage.value == null) {
                                                Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        availableTracks.forEach { (language, label, subtitleUrl) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Media3 auto-selects the first track matching its preferred language.
                                                // When no URL was chosen manually, mirror that same first-track rule
                                                // so automatic Indonesian selection is visibly checked in this menu.
                                                val firstTrackForLanguage = availableTracks.firstOrNull { it.first == language }?.third
                                                val selected = if (selectedSubtitleTrackUrl != null) {
                                                    selectedSubtitleTrackUrl == subtitleUrl
                                                } else {
                                                    FullscreenVideoBridge.selectedSubtitleLanguage.value == language &&
                                                        subtitleUrl == firstTrackForLanguage
                                                }
                                                Row(
                                                    modifier = Modifier.weight(1f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                                                        .clickable { selectedSubtitleTrackUrl = subtitleUrl; onSelectSubtitle(language); poke() }
                                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                                    if (selected) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        if (FullscreenVideoBridge.translatedSubtitleAvailable.value) {
                                            val selected = FullscreenVideoBridge.selectedSubtitleLanguage.value == "id-translated"
                                            Row(
                                                modifier = Modifier.fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                                                    .clickable { onSelectSubtitle("id-translated"); poke() }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                            ) {
                                                Text("Indonesia (translated)", modifier = Modifier.weight(1f))
                                                if (selected) Text("✓", color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }


                                }
                            }
                        }
                    }
                }

                if (subtitleStyleExpanded) {
                    Dialog(
                        onDismissRequest = { subtitleStyleExpanded = false },
                        properties = DialogProperties(usePlatformDefaultWidth = false)
                    ) {
                        val screenHeight = LocalConfiguration.current.screenHeightDp.toFloat().coerceAtLeast(1f)
                        val accent = Color(0xFFFF710D)
                        val bg = Color(0xFF17110D)
                        val card = Color(0xFF211914)
                        val line = Color(0xFF35271E)
                        var colorTarget by remember { mutableStateOf<String?>(null) }
                        var fontPickerExpanded by remember { mutableStateOf(false) }
                        var colorHex by remember { mutableStateOf("FFFFFF") }
                        var hue by remember { mutableFloatStateOf(0f) }
                        var saturation by remember { mutableFloatStateOf(0f) }

                        var brightness by remember { mutableFloatStateOf(1f) }
                        var subtitlePresets by remember {
                            mutableStateOf(runCatching {
                                val raw = context.getSharedPreferences("anisync_subtitle_presets", Context.MODE_PRIVATE)
                                    .getString("items", "[]") ?: "[]"
                                val array = org.json.JSONArray(raw)
                                (0 until array.length()).mapNotNull { index ->
                                    val item = array.optJSONObject(index) ?: return@mapNotNull null
                                    item.optString("name").takeIf { it.isNotBlank() }?.let { it to item.optString("style") }
                                }
                            }.getOrDefault(emptyList()))
                        }
                        var showAddPresetDialog by remember { mutableStateOf(false) }
                        var newPresetName by remember { mutableStateOf("") }

                        fun currentSubtitleStyle(): org.json.JSONObject = org.json.JSONObject().apply {
                            put("size", FullscreenVideoBridge.subtitleSize.floatValue)
                            put("position", FullscreenVideoBridge.subtitlePosition.floatValue)
                            put("font", FullscreenVideoBridge.subtitleFont.value)
                            put("weight", FullscreenVideoBridge.subtitleFontWeight.intValue)
                            put("bold", FullscreenVideoBridge.subtitleBold.value)
                            put("italic", FullscreenVideoBridge.subtitleItalic.value)
                            put("textColor", FullscreenVideoBridge.subtitleTextColor.intValue)
                            put("edgeColor", FullscreenVideoBridge.subtitleEdgeColor.intValue)
                            put("shadowColor", FullscreenVideoBridge.subtitleShadowColor.intValue)
                            put("backgroundColor", FullscreenVideoBridge.subtitleBackgroundColor.intValue)
                            put("opacity", FullscreenVideoBridge.subtitleOpacity.floatValue)
                            put("outlineOpacity", FullscreenVideoBridge.subtitleOutlineOpacity.floatValue)
                            put("backgroundOpacity", FullscreenVideoBridge.subtitleBackgroundOpacity.floatValue)
                            put("outlineWidth", FullscreenVideoBridge.subtitleOutlineWidth.floatValue)
                            put("shadowWidth", FullscreenVideoBridge.subtitleShadowWidth.floatValue)
                            put("shadowDistance", FullscreenVideoBridge.subtitleShadowDistance.floatValue)
                            put("shadowRadius", FullscreenVideoBridge.subtitleShadowRadius.floatValue)
                            put("shadowSpread", FullscreenVideoBridge.subtitleShadowSpread.floatValue)
                            put("shadowAngle", FullscreenVideoBridge.subtitleShadowAngle.floatValue)
                        }

                        fun persistSubtitlePresets(items: List<Pair<String, String>>) {
                            subtitlePresets = items
                            val array = org.json.JSONArray()
                            items.forEach { (name, style) ->
                                array.put(org.json.JSONObject().put("name", name).put("style", style))
                            }
                            context.getSharedPreferences("anisync_subtitle_presets", Context.MODE_PRIVATE)
                                .edit().putString("items", array.toString()).apply()
                        }

                        fun applySubtitlePreset(rawStyle: String) {
                            val style = org.json.JSONObject(rawStyle)
                            FullscreenVideoBridge.subtitleSize.floatValue = style.optDouble("size", 25.0).toFloat()
                            FullscreenVideoBridge.subtitlePosition.floatValue = style.optDouble("position", 0.04).toFloat()
                            FullscreenVideoBridge.subtitleFont.value = style.optString("font", "")
                            FullscreenVideoBridge.subtitleFontWeight.intValue = style.optInt("weight", 400)
                            FullscreenVideoBridge.subtitleBold.value = style.optBoolean("bold", false)
                            FullscreenVideoBridge.subtitleItalic.value = style.optBoolean("italic", false)
                            FullscreenVideoBridge.subtitleTextColor.intValue = style.optInt("textColor", android.graphics.Color.WHITE)
                            FullscreenVideoBridge.subtitleEdgeColor.intValue = style.optInt("edgeColor", android.graphics.Color.BLACK)
                            FullscreenVideoBridge.subtitleShadowColor.intValue = style.optInt("shadowColor", android.graphics.Color.BLACK)
                            FullscreenVideoBridge.subtitleBackgroundColor.intValue = style.optInt("backgroundColor", android.graphics.Color.BLACK)
                            FullscreenVideoBridge.subtitleOpacity.floatValue = style.optDouble("opacity", 1.0).toFloat()
                            FullscreenVideoBridge.subtitleOutlineOpacity.floatValue = style.optDouble("outlineOpacity", 1.0).toFloat()
                            FullscreenVideoBridge.subtitleBackgroundOpacity.floatValue = style.optDouble("backgroundOpacity", 0.0).toFloat()
                            FullscreenVideoBridge.subtitleOutlineWidth.floatValue = style.optDouble("outlineWidth", 2.5).toFloat()
                            FullscreenVideoBridge.subtitleShadowWidth.floatValue = style.optDouble("shadowWidth", 2.5).toFloat()
                            FullscreenVideoBridge.subtitleShadowDistance.floatValue = style.optDouble("shadowDistance", 2.5).toFloat()
                            FullscreenVideoBridge.subtitleShadowRadius.floatValue = style.optDouble("shadowRadius", 2.5).toFloat()
                            FullscreenVideoBridge.subtitleShadowSpread.floatValue = style.optDouble("shadowSpread", 2.5).toFloat()
                            FullscreenVideoBridge.subtitleShadowAngle.floatValue = style.optDouble("shadowAngle", 0.0).toFloat()
                            PlayerPreferences.setSubtitleSize(context, FullscreenVideoBridge.subtitleSize.floatValue)
                            PlayerPreferences.setSubtitlePosition(context, FullscreenVideoBridge.subtitlePosition.floatValue)
                            PlayerPreferences.setSubtitleFont(context, FullscreenVideoBridge.subtitleFont.value)
                            PlayerPreferences.setSubtitleFontWeight(context, FullscreenVideoBridge.subtitleFontWeight.intValue)
                            PlayerPreferences.setSubtitleBold(context, FullscreenVideoBridge.subtitleBold.value)
                            PlayerPreferences.setSubtitleItalic(context, FullscreenVideoBridge.subtitleItalic.value)
                            PlayerPreferences.setSubtitleTextColor(context, FullscreenVideoBridge.subtitleTextColor.intValue)
                            PlayerPreferences.setSubtitleEdgeColor(context, FullscreenVideoBridge.subtitleEdgeColor.intValue)
                            PlayerPreferences.setSubtitleShadowColor(context, FullscreenVideoBridge.subtitleShadowColor.intValue)
                            PlayerPreferences.setSubtitleBackgroundColor(context, FullscreenVideoBridge.subtitleBackgroundColor.intValue)
                            PlayerPreferences.setSubtitleOpacity(context, FullscreenVideoBridge.subtitleOpacity.floatValue)
                            PlayerPreferences.setSubtitleOutlineOpacity(context, FullscreenVideoBridge.subtitleOutlineOpacity.floatValue)
                            PlayerPreferences.setSubtitleBackgroundOpacity(context, FullscreenVideoBridge.subtitleBackgroundOpacity.floatValue)
                            PlayerPreferences.setSubtitleOutlineWidth(context, FullscreenVideoBridge.subtitleOutlineWidth.floatValue)
                            PlayerPreferences.setSubtitleShadowWidth(context, FullscreenVideoBridge.subtitleShadowWidth.floatValue)
                            PlayerPreferences.setSubtitleShadowDistance(context, FullscreenVideoBridge.subtitleShadowDistance.floatValue)
                            PlayerPreferences.setSubtitleShadowRadius(context, FullscreenVideoBridge.subtitleShadowRadius.floatValue)
                            PlayerPreferences.setSubtitleShadowSpread(context, FullscreenVideoBridge.subtitleShadowSpread.floatValue)
                            PlayerPreferences.setSubtitleShadowAngle(context, FullscreenVideoBridge.subtitleShadowAngle.floatValue)
                            poke()
                        }

                        fun currentColor(target: String): Int = when (target) {
                            "outline" -> FullscreenVideoBridge.subtitleEdgeColor.intValue
                            "shadow" -> FullscreenVideoBridge.subtitleShadowColor.intValue
                            "background" -> FullscreenVideoBridge.subtitleBackgroundColor.intValue
                            else -> FullscreenVideoBridge.subtitleTextColor.intValue
                        }
                        fun openColor(target: String) {
                            colorTarget = target
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(currentColor(target), hsv)
                            hue = hsv[0]; saturation = hsv[1]; brightness = hsv[2]
                            colorHex = "%06X".format(currentColor(target) and 0x00FFFFFF)
                        }
                        fun saveColor(target: String, value: Int) {
                            when (target) {
                                "outline" -> { FullscreenVideoBridge.subtitleEdgeColor.intValue = value; PlayerPreferences.setSubtitleEdgeColor(context, value) }
                                "shadow" -> { FullscreenVideoBridge.subtitleShadowColor.intValue = value; PlayerPreferences.setSubtitleShadowColor(context, value) }
                                "background" -> { FullscreenVideoBridge.subtitleBackgroundColor.intValue = value; PlayerPreferences.setSubtitleBackgroundColor(context, value) }
                                else -> { FullscreenVideoBridge.subtitleTextColor.intValue = value; PlayerPreferences.setSubtitleTextColor(context, value) }
                            }
                        }

                        Surface(Modifier.fillMaxSize(), shape = RoundedCornerShape(18.dp), color = bg) {
                            Column(Modifier.fillMaxSize()) {
                                Row(
                                    Modifier.fillMaxWidth().statusBarsPadding().padding(start = 18.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Kustomisasi Subtitle", Modifier.weight(1f), color = Color.White, style = MaterialTheme.typography.titleLarge)
                                    IconButton(onClick = {
                                        subtitleTouchLocked = !subtitleTouchLocked
                                        context.getSharedPreferences("anisync_subtitle_touch", Context.MODE_PRIVATE)
                                            .edit().putBoolean("locked", subtitleTouchLocked).apply()
                                        poke()
                                    }) {
                                        Icon(
                                            if (subtitleTouchLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                            contentDescription = if (subtitleTouchLocked) "Buka kunci sentuhan subtitle" else "Kunci sentuhan subtitle",
                                            tint = if (subtitleTouchLocked) accent else Color.White
                                        )
                                    }
                                    TextButton(onClick = {
                                        FullscreenVideoBridge.subtitleSize.floatValue = 25f
                                        FullscreenVideoBridge.subtitlePosition.floatValue = 0.04f
                                        FullscreenVideoBridge.subtitleFont.value = ""
                                        FullscreenVideoBridge.subtitleFontWeight.intValue = 400
                                        FullscreenVideoBridge.subtitleBold.value = false
                                        FullscreenVideoBridge.subtitleItalic.value = false
                                        FullscreenVideoBridge.subtitleTextColor.intValue = android.graphics.Color.WHITE
                                        FullscreenVideoBridge.subtitleEdgeColor.intValue = android.graphics.Color.BLACK
                                        FullscreenVideoBridge.subtitleShadowColor.intValue = android.graphics.Color.BLACK
                                        FullscreenVideoBridge.subtitleBackgroundColor.intValue = android.graphics.Color.BLACK
                                        FullscreenVideoBridge.subtitleOpacity.floatValue = 1f
                                        FullscreenVideoBridge.subtitleOutlineOpacity.floatValue = 1f
                                        FullscreenVideoBridge.subtitleBackgroundOpacity.floatValue = 0f
                                        FullscreenVideoBridge.subtitleOutlineWidth.floatValue = 2.5f
                                        FullscreenVideoBridge.subtitleShadowWidth.floatValue = 2.5f
                                        FullscreenVideoBridge.subtitleShadowDistance.floatValue = 2.5f
                                        FullscreenVideoBridge.subtitleShadowRadius.floatValue = 2.5f
                                        FullscreenVideoBridge.subtitleShadowSpread.floatValue = 2.5f
                                        PlayerPreferences.setSubtitleSize(context, 25f)
                                        PlayerPreferences.setSubtitlePosition(context, 0.04f)
                                        PlayerPreferences.setSubtitleFont(context, "")
                                        PlayerPreferences.setSubtitleFontWeight(context, 400)
                                        PlayerPreferences.setSubtitleBold(context, false)
                                        PlayerPreferences.setSubtitleItalic(context, false)
                                        PlayerPreferences.setSubtitleTextColor(context, android.graphics.Color.WHITE)
                                        PlayerPreferences.setSubtitleEdgeColor(context, android.graphics.Color.BLACK)
                                        PlayerPreferences.setSubtitleShadowColor(context, android.graphics.Color.BLACK)
                                        PlayerPreferences.setSubtitleBackgroundColor(context, android.graphics.Color.BLACK)
                                        PlayerPreferences.setSubtitleOpacity(context, 1f)
                                        PlayerPreferences.setSubtitleOutlineOpacity(context, 1f)
                                        PlayerPreferences.setSubtitleBackgroundOpacity(context, 0f)
                                        PlayerPreferences.setSubtitleOutlineWidth(context, 2.5f)
                                        PlayerPreferences.setSubtitleShadowWidth(context, 2.5f)
                                        PlayerPreferences.setSubtitleShadowDistance(context, 2.5f)
                                        PlayerPreferences.setSubtitleShadowRadius(context, 2.5f)
                                        PlayerPreferences.setSubtitleShadowSpread(context, 2.5f)
                                        poke()
                                    }) { Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = accent) }
                                    IconButton(onClick = { subtitleStyleExpanded = false }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tutup", tint = Color.White)
                                    }
                                }
                                Column(
                                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Box(
                                        Modifier.fillMaxWidth().padding(bottom = 13.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            Modifier.fillMaxWidth(0.72f).height(190.dp).clip(RoundedCornerShape(16.dp))
                                                .background(Brush.linearGradient(listOf(Color(0xFF5A4A48), Color(0xFFB87972), Color(0xFF463B3B)))),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Column(
                                                Modifier.fillMaxWidth().padding(bottom = 18.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text("Subtitle Non Dialogue", color = Color.White, fontSize = 11.sp, modifier = Modifier.background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 5.dp))
                                                SubtitleStylePreviewText(
                                                    text = "Love Anidesu!!!",
                                                    font = "sans-serif",
                                                    sizeSp = 14f,
                                                    weight = 700,
                                                    italic = false,
                                                    textColor = FullscreenVideoBridge.subtitleTextColor.intValue,
                                                    textOpacity = FullscreenVideoBridge.subtitleOpacity.floatValue,
                                                    outlineColor = FullscreenVideoBridge.subtitleEdgeColor.intValue,
                                                    outlineOpacity = 1f,
                                                    outlineWidthDp = FullscreenVideoBridge.subtitleOutlineWidth.floatValue,
                                                    shadowColor = FullscreenVideoBridge.subtitleShadowColor.intValue,
                                                    shadowRadiusDp = FullscreenVideoBridge.subtitleShadowRadius.floatValue,
                                                    shadowSpreadDp = 0f,
                                                    shadowWidthDp = FullscreenVideoBridge.subtitleShadowWidth.floatValue,
                                                    shadowDistanceDp = FullscreenVideoBridge.subtitleShadowDistance.floatValue,
                                                    shadowAngleDegrees = FullscreenVideoBridge.subtitleShadowAngle.floatValue,
                                                    backgroundColor = android.graphics.Color.BLACK,
                                                    backgroundOpacity = 0f
                                                )
                                                Spacer(Modifier.height(7.dp))
                                                Text("Subtitle Dialogue", color = Color.White, fontSize = 11.sp, modifier = Modifier.background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 5.dp))
                                                SubtitleStylePreviewText(
                                                    text = "Love Anidesu!!!",
                                                    font = FullscreenVideoBridge.subtitleFont.value,
                                                    sizeSp = 18f,
                                                    weight = FullscreenVideoBridge.subtitleFontWeight.intValue,
                                                    italic = FullscreenVideoBridge.subtitleItalic.value,
                                                    textColor = FullscreenVideoBridge.subtitleTextColor.intValue,
                                                    textOpacity = FullscreenVideoBridge.subtitleOpacity.floatValue,
                                                    outlineColor = FullscreenVideoBridge.subtitleEdgeColor.intValue,
                                                    outlineOpacity = 1f,
                                                    outlineWidthDp = FullscreenVideoBridge.subtitleOutlineWidth.floatValue,
                                                    shadowColor = FullscreenVideoBridge.subtitleShadowColor.intValue,
                                                    shadowRadiusDp = FullscreenVideoBridge.subtitleShadowRadius.floatValue,
                                                    shadowSpreadDp = 0f,
                                                    shadowWidthDp = FullscreenVideoBridge.subtitleShadowWidth.floatValue,
                                                    shadowDistanceDp = FullscreenVideoBridge.subtitleShadowDistance.floatValue,
                                                    shadowAngleDegrees = FullscreenVideoBridge.subtitleShadowAngle.floatValue,
                                                    backgroundColor = android.graphics.Color.BLACK,
                                                    backgroundOpacity = 0f
                                                )
                                            }
                                        }
                                    }


                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Preset Subtitle", Modifier.weight(1f), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                            TextButton(onClick = { newPresetName = ""; showAddPresetDialog = true }) {
                                                Icon(Icons.Default.Add, contentDescription = null, tint = accent)
                                                Text("Tambah", color = accent)
                                            }
                                        }
                                        if (subtitlePresets.isEmpty()) {
                                            Text("Belum ada preset. Simpan gaya yang sedang digunakan agar mudah dipakai lagi.", color = Color(0xFF82958A), fontSize = 12.sp)
                                        } else {
                                            subtitlePresets.forEachIndexed { index, (name, style) ->
                                                Surface(
                                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).clickable {
                                                        runCatching { applySubtitlePreset(style) }
                                                            .onFailure { Toast.makeText(context, "Preset tidak dapat diterapkan", Toast.LENGTH_SHORT).show() }
                                                    },
                                                    shape = RoundedCornerShape(13.dp), color = card,
                                                    border = androidx.compose.foundation.BorderStroke(1.dp, line)
                                                ) {
                                                    Row(
                                                        Modifier.padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(name, Modifier.weight(1f), color = Color.White, fontSize = 14.sp)
                                                        IconButton(onClick = {
                                                            persistSubtitlePresets(subtitlePresets.filterIndexed { i, _ -> i != index })
                                                        }) {
                                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus preset $name", tint = Color(0xFFCF8B78))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (showAddPresetDialog) {
                                        AlertDialog(
                                            onDismissRequest = { showAddPresetDialog = false },
                                            containerColor = card,
                                            title = { Text("Simpan preset subtitle", color = Color.White) },
                                            text = {
                                                OutlinedTextField(
                                                    value = newPresetName,
                                                    onValueChange = { newPresetName = it },
                                                    singleLine = true,
                                                    label = { Text("Nama preset") }
                                                )
                                            },
                                            confirmButton = {
                                                TextButton(
                                                    enabled = newPresetName.isNotBlank(),
                                                    onClick = {
                                                        val name = newPresetName.trim()
                                                        val style = currentSubtitleStyle().toString()
                                                        val updated = subtitlePresets.filterNot { it.first.equals(name, ignoreCase = true) } + (name to style)
                                                        persistSubtitlePresets(updated)
                                                        showAddPresetDialog = false
                                                        Toast.makeText(context, "Preset \"$name\" disimpan", Toast.LENGTH_SHORT).show()
                                                    }
                                                ) { Text("Simpan", color = accent) }
                                            },
                                            dismissButton = {
                                                TextButton(onClick = { showAddPresetDialog = false }) { Text("Batal", color = Color.White) }
                                            }
                                        )
                                    }

                                    Surface(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).clickable {
                                            fontPickerExpanded = true
                                        },
                                        shape = RoundedCornerShape(17.dp), color = card,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, line)
                                    ) {
                                        Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text("Gaya Font", Modifier.weight(1f), color = Color.White, fontSize = 14.sp)
                                            Column(horizontalAlignment = Alignment.End) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp).graphicsLayer(rotationZ = 180f))
                                                Text(
                                                    if (FullscreenVideoBridge.subtitleFont.value.isBlank() || FullscreenVideoBridge.subtitleFont.value == "sans-serif-medium") "Bawaan Anidesu (Roboto Medium)" else FullscreenVideoBridge.subtitleFont.value,
                                                    color = Color(0xFF82958A), fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }

                                    SubtitleStyleStepper("Ukuran Font", FullscreenVideoBridge.subtitleSize.floatValue, 16f, 80f, 0.32f, "%.1f px".format(FullscreenVideoBridge.subtitleSize.floatValue)) {
                                        FullscreenVideoBridge.subtitleSize.floatValue = it; PlayerPreferences.setSubtitleSize(context, it); poke()
                                    }
                                    SubtitleStyleStepper("Ketebalan Font", FullscreenVideoBridge.subtitleFontWeight.intValue.toFloat(), 100f, 900f, 100f, FullscreenVideoBridge.subtitleFontWeight.intValue.toString()) {
                                        val weight = it.roundToInt(); FullscreenVideoBridge.subtitleFontWeight.intValue = weight; FullscreenVideoBridge.subtitleBold.value = weight >= 600
                                        PlayerPreferences.setSubtitleFontWeight(context, weight); PlayerPreferences.setSubtitleBold(context, weight >= 600); poke()
                                    }
                                    SubtitleStyleColorRow("Warna Font", Color(FullscreenVideoBridge.subtitleTextColor.intValue)) { openColor("text") }
                                    SubtitleStyleStepper("Ketebalan Garis Tepi", FullscreenVideoBridge.subtitleOutlineWidth.floatValue, 0f, 8f, 0.25f, "%.1f px".format(FullscreenVideoBridge.subtitleOutlineWidth.floatValue)) {
                                        FullscreenVideoBridge.subtitleOutlineWidth.floatValue = it; PlayerPreferences.setSubtitleOutlineWidth(context, it); poke()
                                    }
                                    SubtitleStyleColorRow("Warna Garis Tepi", Color(FullscreenVideoBridge.subtitleEdgeColor.intValue)) { openColor("outline") }
                                    SubtitleStyleStepper("Sudut Bayangan", FullscreenVideoBridge.subtitleShadowAngle.floatValue, 0f, 360f, 15f, "%.0f°".format(FullscreenVideoBridge.subtitleShadowAngle.floatValue)) {
                                        FullscreenVideoBridge.subtitleShadowAngle.floatValue = it; PlayerPreferences.setSubtitleShadowAngle(context, it); poke()
                                    }
                                    SubtitleStyleStepper("Ketebalan Bayangan", FullscreenVideoBridge.subtitleShadowWidth.floatValue, 0f, 8f, 0.25f, "%.1f px".format(FullscreenVideoBridge.subtitleShadowWidth.floatValue)) {
                                        FullscreenVideoBridge.subtitleShadowWidth.floatValue = it; PlayerPreferences.setSubtitleShadowWidth(context, it); poke()
                                    }
                                    SubtitleStyleStepper("Jarak Bayangan", FullscreenVideoBridge.subtitleShadowDistance.floatValue, 0f, 20f, 0.25f, "%.1f px".format(FullscreenVideoBridge.subtitleShadowDistance.floatValue)) {
                                        FullscreenVideoBridge.subtitleShadowDistance.floatValue = it; PlayerPreferences.setSubtitleShadowDistance(context, it); poke()
                                    }
                                    SubtitleStyleStepper("Ukuran Sebaran Bayangan", FullscreenVideoBridge.subtitleShadowRadius.floatValue, 0f, 20f, 0.25f, "%.1f px".format(FullscreenVideoBridge.subtitleShadowRadius.floatValue)) {
                                        FullscreenVideoBridge.subtitleShadowRadius.floatValue = it; PlayerPreferences.setSubtitleShadowRadius(context, it); poke()
                                    }
                                    SubtitleStyleColorRow("Warna Bayangan", Color(FullscreenVideoBridge.subtitleShadowColor.intValue)) { openColor("shadow") }
                                    SubtitleStyleColorRow("Warna Latar", Color.Black) {
                                        FullscreenVideoBridge.subtitleBackgroundOpacity.floatValue = 0f
                                        PlayerPreferences.setSubtitleBackgroundOpacity(context, 0f)
                                        poke()
                                    }
                                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), color = card, border = androidx.compose.foundation.BorderStroke(1.dp, line)) {
                                        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("Transparansi Subtitle", Modifier.weight(1f), color = Color.White, fontSize = 14.sp)
                                                Text("${(FullscreenVideoBridge.subtitleOpacity.floatValue * 100).roundToInt()}%", color = Color(0xFF82958A), fontSize = 13.sp)
                                            }
                                            Slider(
                                                value = FullscreenVideoBridge.subtitleOpacity.floatValue,
                                                onValueChange = {
                                                    FullscreenVideoBridge.subtitleOpacity.floatValue = it
                                                    PlayerPreferences.setSubtitleOpacity(context, it)
                                                    poke()
                                                },
                                                valueRange = 0f..1f,
                                                steps = 99,
                                                colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                                            )
                                        }
                                    }
                                    Text(
                                        "Subtitle dialog mengikuti semua pengaturan tampilan. Subtitle non-dialog hanya mengikuti gaya font yang dipilih.",
                                        color = Color(0xFF82958A), fontSize = 13.sp, lineHeight = 19.sp,
                                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 3.dp)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                }
                                Surface(color = bg) {
                                    androidx.compose.material3.Button(
                                        onClick = { subtitleStyleExpanded = false },
                                        modifier = Modifier.fillMaxWidth().height(52.dp).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 0.dp),
                                        shape = RoundedCornerShape(30.dp),
                                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                                    ) { Text("Simpan") }
                                }
                            }
                        }

                        if (fontPickerExpanded) {
                            val fonts = listOf(
                                "" to "Bawaan Anidesu (Roboto Medium)",
                                "Inter" to "Inter",
                                "Poppins" to "Poppins",
                                "Roboto" to "Roboto",
                                "Open Sans" to "Open Sans",
                                "Lato" to "Lato",
                                "Montserrat" to "Montserrat",
                                "Nunito" to "Nunito",
                                "Rubik" to "Rubik",
                                "Noto Sans" to "Noto Sans",
                                "Source Sans 3" to "Source Sans 3"
                            )
                            AlertDialog(
                                onDismissRequest = { fontPickerExpanded = false },
                                containerColor = card,
                                title = { Text("Gaya Font", color = Color.White) },
                                text = {
                                    Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                                        TextButton(
                                            onClick = { importSubtitleFontLauncher.launch(arrayOf("*/*")) },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = accent)
                                            Text("Impor font dari file", color = accent)
                                        }
                                        fonts.forEach { (font, label) ->
                                            Row(
                                                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                                    .background(if (FullscreenVideoBridge.subtitleFont.value == font) accent.copy(alpha = 0.16f) else Color.Transparent)
                                                    .clickable {
                                                        FullscreenVideoBridge.subtitleFont.value = font
                                                        PlayerPreferences.setSubtitleFont(context, font)
                                                        fontPickerExpanded = false
                                                        poke()
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(label, Modifier.weight(1f), color = Color.White)
                                                if (FullscreenVideoBridge.subtitleFont.value == font) Text("✓", color = accent)
                                            }
                                        }
                                        if (customSubtitleFonts.isNotEmpty()) {
                                            Text("Font yang diimpor", color = accent, fontSize = 12.sp, modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp))
                                            customSubtitleFonts.forEach { (label, fileName) ->
                                                val font = "custom-font-file:$fileName"
                                                Row(
                                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                                        .background(if (FullscreenVideoBridge.subtitleFont.value == font) accent.copy(alpha = 0.16f) else Color.Transparent)
                                                        .clickable {
                                                            FullscreenVideoBridge.subtitleFont.value = font
                                                            PlayerPreferences.setSubtitleFont(context, font)
                                                            fontPickerExpanded = false
                                                            poke()
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(label, Modifier.weight(1f), color = Color.White)
                                                    if (FullscreenVideoBridge.subtitleFont.value == font) Text("✓", color = accent)
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = { TextButton(onClick = { fontPickerExpanded = false }) { Text("Tutup", color = accent) } }
                            )
                        }

                        if (colorTarget != null) {
                            val target = colorTarget!!
                            val selectedColor = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness))
                            AlertDialog(
                                onDismissRequest = { colorTarget = null },
                                title = { Text(when (target) { "outline" -> "Warna Garis Tepi"; "shadow" -> "Warna Bayangan"; "background" -> "Warna Latar"; else -> "Warna Font" }) },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(9.dp)).background(Color(selectedColor)))
                                        Text("Warna")
                                        Slider(value = hue.coerceIn(0f, 360f), onValueChange = { hue = it }, valueRange = 0f..360f)
                                        Text("Saturasi")
                                        Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..1f)
                                        Text("Kecerahan")
                                        Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 0f..1f)
                                        OutlinedTextField(
                                            value = colorHex,
                                            onValueChange = { value ->
                                                val normalized = value.filter { it.isDigit() || it.uppercaseChar() in 'A'..'F' }.take(6).uppercase()
                                                colorHex = normalized
                                                if (normalized.length == 6) runCatching {
                                                    val parsed = android.graphics.Color.parseColor("#$normalized")
                                                    val hsv = FloatArray(3); android.graphics.Color.colorToHSV(parsed, hsv)
                                                    hue = hsv[0]; saturation = hsv[1]; brightness = hsv[2]
                                                }
                                            },
                                            label = { Text("Kode warna") },
                                            prefix = { Text("#") },
                                            singleLine = true
                                        )
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        saveColor(target, android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness)))
                                        colorTarget = null; poke()
                                    }) { Text("Pilih", color = accent) }
                                },
                                dismissButton = { TextButton(onClick = { colorTarget = null }) { Text("Batal") } }
                            )
                        }
                    }
                }

                if (cinematicSettingsExpanded) {
                    AlertDialog(
                        onDismissRequest = { cinematicSettingsExpanded = false },
                        title = { Text("Pencahayaan sinematik") },
                        text = {
                            val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
                            DisposableEffect(dialogWindow) {
                                val previousDimAmount = dialogWindow?.attributes?.dimAmount ?: 0f
                                dialogWindow?.setDimAmount(0f)
                                onDispose { dialogWindow?.setDimAmount(previousDimAmount) }
                            }
                            Column(
                                modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Aktifkan pencahayaan")
                                    androidx.compose.material3.Switch(checked = cinematicEnabled, onCheckedChange = { enabled -> cinematicEnabled = enabled; PlayerPreferences.setCinematicEnabled(context, enabled); onCinematicLightingChange(if (enabled) cinematicIntensity else 0f) })
                                }
                                Text("Resolusi background")
                                Slider(value = cinematicResolutionPercent, onValueChange = { val snapped = if (kotlin.math.abs(it - 50f) <= 2.5f) 50f else it; cinematicResolutionPercent = snapped; FullscreenVideoBridge.cinematicResolutionPercent.floatValue = snapped }, onValueChangeFinished = { PlayerPreferences.setCinematicResolutionPercent(context, cinematicResolutionPercent) }, valueRange = 0f..150f, enabled = cinematicEnabled)
                                Text("Blur")
                                Slider(value = cinematicBlur, onValueChange = { val snapped = if (kotlin.math.abs(it - 30f) <= 1.5f) 30f else it; cinematicBlur = snapped; FullscreenVideoBridge.cinematicBlur.floatValue = snapped }, onValueChangeFinished = { PlayerPreferences.setCinematicBlur(context, cinematicBlur) }, valueRange = 0f..100f, enabled = cinematicEnabled)
                                Text("Kecerahan")
                                Slider(value = cinematicBrightness, onValueChange = { val snapped = if (kotlin.math.abs(it) <= 0.05f) 0f else it; cinematicBrightness = snapped; FullscreenVideoBridge.cinematicBrightness.floatValue = snapped }, onValueChangeFinished = { PlayerPreferences.setCinematicBrightness(context, cinematicBrightness) }, valueRange = -1f..1f, enabled = cinematicEnabled)
                                Text("Vignette")
                                Slider(value = cinematicVignette, onValueChange = { val snapped = if (kotlin.math.abs(it - 0.5f) <= 0.025f) 0.5f else it; cinematicVignette = snapped; FullscreenVideoBridge.cinematicVignette.floatValue = snapped }, onValueChangeFinished = { PlayerPreferences.setCinematicVignette(context, cinematicVignette) }, valueRange = 0f..1f, enabled = cinematicEnabled)
                                Text("Zoom")
                                Slider(value = cinematicZoom, onValueChange = { val snapped = if (kotlin.math.abs(it - 1.4f) <= 0.02f) 1.4f else it; cinematicZoom = snapped; FullscreenVideoBridge.cinematicZoom.floatValue = snapped }, onValueChangeFinished = { PlayerPreferences.setCinematicZoom(context, cinematicZoom) }, valueRange = 1f..1.8f, enabled = cinematicEnabled)
                                Text("Video utama tetap tajam; efek hanya diterapkan ke background.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        confirmButton = { TextButton(onClick = { cinematicSettingsExpanded = false }) { Text("Selesai") } }
                    )
                }

                DropdownMenu(expanded = quickSettingsExpanded, onDismissRequest = { quickSettingsExpanded = false }) {
                    if (youtubeQuality != null && !openInYouTubeVideoId.isNullOrBlank()) {
                    if (subtitleTracks.isNotEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Subtitle") },
                            onClick = {
                                quickSettingsExpanded = false
                                subtitleSettingsExpanded = true
                                poke()
                            }
                        )
                    }
                        listOf(1080, 720, 480, 360).forEach { height ->
                            DropdownMenuItem(
                                text = { Text("${if (youtubeQuality == height) "✓ " else ""}${height}p") },
                                onClick = {
                                    context.getSharedPreferences("anisync_playback_state", Context.MODE_PRIVATE)
                                        .edit()
                                        .putInt("youtube_global_quality", height)
                                        .apply()
                                    onYouTubeQualityChange(height)
                                    quickSettingsExpanded = false
                                    poke()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Pencahayaan sinematik") },
                            onClick = {
                                quickSettingsExpanded = false
                                cinematicSettingsExpanded = true
                                poke()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Buka di YouTube") },
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com/watch?v=$openInYouTubeVideoId"))
                                )
                                quickSettingsExpanded = false
                                poke()
                            }
                        )
                    } else {
                    if (subtitleTracks.isNotEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Subtitle") },
                            onClick = {
                                quickSettingsExpanded = false
                                subtitleSettingsExpanded = true
                                poke()
                            }
                        )
                    }
                        listOf(0.5f, 1f, 2f, 3f, 4f).forEach { speed ->
                            DropdownMenuItem(
                                text = { Text("${if (selectedSpeed == speed) "✓ " else ""}${speed}x") },
                                onClick = {
                                    selectedSpeed = speed
                                    if (playbackSpeedOverride == null) PlayerPreferences.setPlaybackSpeed(context, speed)
                                    onSetPlaybackSpeed(speed)
                                    quickSettingsExpanded = false
                                    poke()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("${if (autoNextEnabled) "✓ " else ""}Putar episode berikutnya otomatis") },
                            onClick = {
                                autoNextEnabled = !autoNextEnabled
                                PlayerPreferences.setAutoNext(context, autoNextEnabled)
                                onAutoNextChange(autoNextEnabled)
                                quickSettingsExpanded = false
                                poke()
                            }
                        )
                        val autoSkipBothEnabled = autoSkipOpeningEnabled && autoSkipEndingEnabled
                        DropdownMenuItem(
                            text = { Text("${if (autoSkipBothEnabled) "✓ " else ""}Lewati opening & ending otomatis") },
                            onClick = {
                                val enabled = !autoSkipBothEnabled
                                autoSkipOpeningEnabled = enabled
                                autoSkipEndingEnabled = enabled
                                PlayerPreferences.setAutoSkipOpening(context, enabled)
                                PlayerPreferences.setAutoSkipEnding(context, enabled)
                                quickSettingsExpanded = false
                                poke()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Pencahayaan sinematik") },
                            onClick = {
                                quickSettingsExpanded = false
                                cinematicSettingsExpanded = true
                                poke()
                            }
                        )
                    }
                }

                // Centre play / pause (hidden while buffering — the spinner shows instead).
                if (!isBuffering) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.6f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(playSize)
                    ) {
                        IconButton(onClick = { poke(); onPlayPause() }, modifier = Modifier.fillMaxSize()) {
                            Crossfade(targetState = isPlaying, label = "playpause_crossfade") { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (playing) stringResource(R.string.cd_pause) else stringResource(R.string.cd_play),
                                    modifier = Modifier.size(playIconSize)
                                )
                            }
                        }
                    }
                }

                // Bottom bar: elapsed · scrubber · duration · fullscreen toggle.
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                                                .padding(start = edgePadding, end = edgePadding / 3, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTime(positionMs),
                        style = timeStyle,
                        color = Color.White
                    )

                    val seekState = remember { SliderState(fraction) }
                    seekState.value = fraction
                    val sliderColors = SliderDefaults.colors(
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                        thumbColor = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        state = seekState,
                        interactionSource = seekInteractionSource,
                        onValueChange = { poke(); onSeek(it) },
                        onValueChangeFinished = onSeekFinished,
                        thumb = {
                            SliderDefaults.Thumb(
                                interactionSource = remember { MutableInteractionSource() },
                                thumbSize = if (wide) DpSize(16.dp, 16.dp) else DpSize(12.dp, 12.dp),
                                colors = sliderColors
                            )
                        },
                        colors = sliderColors,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = if (wide) 12.dp else 8.dp)
                            .height(if (wide) 40.dp else 32.dp),
                        track = { sliderState ->
                            // Use Material 3's own track, with only the buffer and OP/ED fills
                            // painted inside its existing 4dp track.
                            SliderDefaults.Track(
                                sliderState = sliderState,
                                trackCornerSize = 2.dp,
                                colors = sliderColors,
                                drawStopIndicator = null,
                                thumbTrackGapSize = 6.dp,
                                trackInsideCornerSize = 2.dp,
                                modifier = Modifier.drawWithContent {
                                    drawContent()

                                    val trackHeight = size.height
                                    val trackWidth = size.width
                                    // Buffer and OP/ED fills use square ends; the native Material track remains unchanged.
                                    val played = sliderState.value.coerceIn(0f, 1f)
                                    val buffered = bufferedFraction.coerceIn(played, 1f)

                                    // Keep Material's thumb gap clear so fills never paint over it.
                                    val thumbHalfGap = (if (wide) 16.dp else 12.dp).toPx() / 2f + 6.dp.toPx()
                                    val playheadX = trackWidth * played
                                    val gapStart = (playheadX - thumbHalfGap).coerceAtLeast(0f)
                                    val gapEnd = (playheadX + thumbHalfGap).coerceAtMost(trackWidth)

                                    fun drawFill(startFraction: Float, endFraction: Float, color: Color) {
                                        val startX = (trackWidth * startFraction).coerceIn(0f, trackWidth)
                                        val endX = (trackWidth * endFraction).coerceIn(startX, trackWidth)
                                        if (endX <= startX) return

                                        // Split any fill that crosses the playhead, preserving the
                                        // original Material thumb-to-track gap.
                                        if (startX < gapStart) {
                                            val leftEnd = minOf(endX, gapStart)
                                            if (leftEnd > startX) {
                                                drawRect(
                                                    color = color,
                                                    topLeft = androidx.compose.ui.geometry.Offset(startX, 0f),
                                                    size = androidx.compose.ui.geometry.Size(leftEnd - startX, trackHeight)
                                                )
                                            }
                                        }
                                        if (endX > gapEnd) {
                                            val rightStart = maxOf(startX, gapEnd)
                                            if (endX > rightStart) {
                                                drawRect(
                                                    color = color,
                                                    topLeft = androidx.compose.ui.geometry.Offset(rightStart, 0f),
                                                    size = androidx.compose.ui.geometry.Size(endX - rightStart, trackHeight)
                                                )
                                            }
                                        }
                                    }

                                    if (buffered > played) {
                                        drawFill(
                                            played,
                                            buffered,
                                            Color.White.copy(alpha = 0.45f)
                                        )
                                    }

                                    if (durationMs > 0L) {
                                        skipSegments
                                            .filter { it.label == "Opening" || it.label == "Ending" }
                                            .forEach { segment ->
                                                val segmentStart = (segment.startMs.toFloat() / durationMs)
                                                    .coerceIn(0f, 1f)
                                                val segmentEnd = (segment.endMs.toFloat() / durationMs)
                                                    .coerceIn(segmentStart, 1f)
                                                if (segmentEnd > segmentStart) {
                                                    drawFill(segmentStart, segmentEnd, Color(0xFFFFD54F).copy(alpha = 0.55f))
                                                }
                                            }
                                    }
                                }
                            )
                        }
                    )

                    Text(
                        text = formatTime(durationMs),
                        style = timeStyle,
                        color = Color.White
                    )

                    Spacer(Modifier.width(4.dp))

                    IconButton(onClick = { poke(); onToggleFullscreen() }) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = if (isFullscreen) stringResource(R.string.cd_exit_fullscreen) else stringResource(R.string.cd_fullscreen),
                            tint = Color.White,
                            modifier = Modifier.size(if (wide) 28.dp else 22.dp)
                        )
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = temporarySpeedActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.78f),
                contentColor = Color.White,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "2x",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
        // Keep the skip action available even while the normal controls are hidden.
        AnimatedVisibility(
            visible = activeSkipSegment != null && durationMs > 0L,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = edgePadding, bottom = if (controlsVisible) 58.dp else 18.dp)
        ) {
            val segment = activeSkipSegment
            if (segment != null) {
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onSeek((segment.endMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f))
                            onSeekFinished()
                            skipNoticeText = "${segment.label} dilewati"
                            skipNotice = skipNoticeText
                            controlsVisible = false
                        },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.78f),
                    contentColor = Color.White
                ) {
                    Text(
                        text = if (segment.label == "Opening") "Lewati Opening" else "Lewati Ending",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

/** Formats a millisecond position as m:ss, or h:mm:ss for durations of an hour or more. */
internal fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1_000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}
