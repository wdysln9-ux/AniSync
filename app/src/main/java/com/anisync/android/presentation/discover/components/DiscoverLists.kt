package com.anisync.android.presentation.discover.components


import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.anisync.android.data.TitleLanguage
import com.anisync.android.domain.LibraryEntry
import com.anisync.android.presentation.components.MediaPosterCard
import com.anisync.android.presentation.components.MediaPosterCardDefaults
import com.anisync.android.presentation.util.AppMotion
import com.anisync.android.presentation.util.TransitionKeys
import com.anisync.android.presentation.util.shimmerEffect
import kotlinx.coroutines.flow.collect

/** Card width in the Discover rows, matching the 171dp card in the design. */
private val PosterCardWidth = 171.dp

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HorizontalMediaList(
    items: List<LibraryEntry>,
    onItemClick: (Int) -> Unit,
    titleLanguage: TitleLanguage,
    // Section-scoped shared-element prefix (TransitionKeys.DISCOVER_*): the same media can sit
    // in several Discover rows at once, and duplicate keys would misdirect the return morph.
    transitionPrefix: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    cardWidth: androidx.compose.ui.unit.Dp = PosterCardWidth,
    squareBottomCorners: Boolean = false,
    hasNextPage: Boolean = false,
    isLoadingMore: Boolean = false,
    onLoadMore: () -> Unit = {}
) {
    val listState = rememberLazyListState()
    LaunchedEffect(listState, items.size, hasNextPage, isLoadingMore) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .collect { lastVisible ->
                if (hasNextPage && !isLoadingMore && items.isNotEmpty() && lastVisible >= items.size - 3) {
                    onLoadMore()
                }
            }
    }
    val placementSpec = AppMotion.rememberOffsetSpatialSpec()
    val fadeSpec = AppMotion.rememberEffectsSpec()

    // Pinned, so a two-line title scrolling into view cannot resize the row under the finger.
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.height(MediaPosterCardDefaults.rowHeight(cardWidth))
    ) {
        itemsIndexed(
            items,
            key = { index, item -> "horiz_${item.mediaId}_$index" },
            contentType = { _, _ -> "media_card" }
        ) { _, item ->
            val onClick = remember(item.mediaId) { { onItemClick(item.mediaId) } }
            MediaPosterCard(
                item = item,
                onClick = onClick,
                titleLanguage = titleLanguage,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                transitionPrefix = transitionPrefix,
                squareBottomCorners = squareBottomCorners,
                modifier = Modifier
                    .width(cardWidth)
                    .animateItem(
                        fadeInSpec = fadeSpec,
                        fadeOutSpec = fadeSpec,
                        placementSpec = placementSpec
                    )
            )
        }
    }
}

@Composable
fun DiscoverShimmer() {
    Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
        Box(Modifier
            .fillMaxWidth()
            .height(380.dp)
            .clip(RoundedCornerShape(28.dp))
            .shimmerEffect())
        Spacer(Modifier.height(48.dp))
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier
                .size(150.dp, 24.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmerEffect())
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(3) {
                Box(
                    Modifier
                        .width(140.dp)
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .shimmerEffect()
                )
            }
        }
    }
}
