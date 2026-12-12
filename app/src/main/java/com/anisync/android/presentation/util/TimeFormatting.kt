package com.anisync.android.presentation.util

import java.util.Locale

/** Formats a retry countdown in the active app locale. */
fun formatClock(seconds: Long, locale: Locale): String {
    val safe = seconds.coerceAtLeast(0L)
    val minutes = safe / 60L
    val remainder = safe % 60L
    return if (minutes >= 60L) {
        String.format(locale, "%d:%02d:%02d", minutes / 60L, minutes % 60L, remainder)
    } else {
        String.format(locale, "%d:%02d", minutes, remainder)
    }
}

/** Formats a video duration supplied in milliseconds, using the active app locale. */
fun formatClipLength(durationMs: Long, locale: Locale): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) / 1_000L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(locale, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(locale, "%d:%02d", minutes, seconds)
    }
}
