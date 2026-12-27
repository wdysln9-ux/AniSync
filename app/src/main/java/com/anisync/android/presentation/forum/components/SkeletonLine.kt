package com.anisync.android.presentation.forum.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anisync.android.presentation.util.shimmerEffect

/**
 * Forum loading line, using the same theme-aware shimmer as the rest of the app.
 * Keeps the existing call shape so loading layouts do not need to change.
 */
@Composable
fun SkeletonLine(
    fraction: Float,
    height: Dp,
    modifier: Modifier = Modifier,
    color: Color? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth(fraction)
            .height(height)
            .clip(RoundedCornerShape(4.dp))
            .then(
                if (color == null) Modifier.shimmerEffect()
                else Modifier.shimmerEffect(
                    colors = listOf(
                        color.copy(alpha = 0.65f),
                        color.copy(alpha = 0.25f),
                        color.copy(alpha = 0.65f)
                    )
                )
            )
    )
}
