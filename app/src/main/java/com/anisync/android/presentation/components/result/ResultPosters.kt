package com.anisync.android.presentation.components.result

import com.anisync.android.presentation.details.offerAsHandoff
import com.anisync.android.presentation.navigation.MorphCardHost
import com.anisync.android.presentation.navigation.Morphs
import com.anisync.android.presentation.navigation.coverFlight
import com.anisync.android.presentation.navigation.morphCard
import com.anisync.android.presentation.components.toAniListCoverColor
import com.anisync.android.presentation.components.ListIndicator
import com.anisync.android.presentation.components.ListIndicatorStyle
import com.anisync.android.presentation.components.communityScoreTint
import com.anisync.android.presentation.components.ScoreStar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.anisync.android.R
import com.anisync.android.data.TitleLanguage
import com.anisync.android.domain.LibraryEntry
import com.anisync.android.domain.LocalCoverQuality
import com.anisync.android.domain.url
import com.anisync.android.presentation.library.components.PosterAspect
import com.anisync.android.presentation.library.components.PosterFacts
import com.anisync.android.presentation.library.components.PosterStateChip
import com.anisync.android.presentation.library.components.PosterTitle
import com.anisync.android.presentation.library.components.PosterValueText
import com.anisync.android.presentation.util.LocalLibraryStatuses
import com.anisync.android.presentation.util.TransitionKeys
import com.anisync.android.presentation.util.LocalLibraryEntryEditor
import com.anisync.android.presentation.util.bouncyCombinedClickable
import com.anisync.android.presentation.util.communityScoreLabel
import com.anisync.android.presentation.util.formatAndYear
import com.anisync.android.presentation.util.selectedPaneItem
import com.anisync.android.ui.theme.ExpressiveShapes
import com.anisync.android.type.MediaType
import com.anisync.android.util.getTitle

/**
 * A title in Discover search, as the Library grid card draws one. The bottom-end corner is the list
 * tab when the title is tracked and Add to list when it is not; the airing countdown is top-right.
 */
@Composable
fun DiscoverResultPoster(
    entry: LibraryEntry,
    titleLanguage: TitleLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    val title = entry.getTitle(titleLanguage)
    val listStatus = LocalLibraryStatuses.current[entry.mediaId]
    val onEditEntry = LocalLibraryEntryEditor.current
    val coverUrl = entry.cover.url() ?: entry.coverUrl
    val cacheKey = TransitionKeys.imageCacheKey(TransitionKeys.DISCOVER, entry.mediaId) +
        "-" + LocalCoverQuality.current.name + TransitionKeys.coverVersion(coverUrl)
    val open = {
        entry.offerAsHandoff(onList = listStatus)
        onClick()
    }

    PosterFrame(
        title = title,
        onClick = open,
        onLongClick = if (entry.type == MediaType.ANIME) ({ onEditEntry(entry) }) else null,
        selected = selected,
        modifier = modifier,
        morphKey = Morphs.titleKey(TransitionKeys.DISCOVER, entry.mediaId)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PosterAspect)
                .coverFlight(TransitionKeys.cover(TransitionKeys.DISCOVER, entry.mediaId), ExpressiveShapes.mediaCover)
                .clip(ExpressiveShapes.mediaCover)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(coverUrl)
                    .crossfade(true)
                    .placeholderMemoryCacheKey(cacheKey)
                    .memoryCacheKey(cacheKey)
                    .build(),
                contentDescription = stringResource(R.string.a11y_media_poster, title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().background(entry.coverColor.toAniListCoverColor() ?: Color.Transparent)
            )
            // Score badge: no filled container, with both the star and value using the
            // same score-tier color as AnimeW.
            entry.communityScoreLabel()?.let { score ->
                val scoreColor = communityScoreTint((entry.averageScore ?: 0).toDouble())
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    ScoreStar(
                        score = (entry.averageScore ?: 0).toDouble(),
                        tint = scoreColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = score,
                        color = scoreColor,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            // Episode count and AniList popularity share the lower-left metadata row.
            if (entry.type == MediaType.ANIME &&
                (entry.totalEpisodes?.let { it > 0 } == true || entry.popularity?.let { it > 0 } == true)
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    entry.totalEpisodes?.takeIf { it > 0 }?.let { episodeCount ->
                        Text(
                            text = "Ep $episodeCount",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    entry.popularity?.takeIf { it > 0 }?.let { popularity ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = Color.Black.copy(alpha = 0.8f),
                                    modifier = Modifier.size(12.dp).offset(x = 0.5.dp, y = 0.5.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Popularitas",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = formatPopularity(popularity),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(0.5f, 0.5f), 0f)
                                )
                            )
                        }
                    }
                }
            }
            // Keep the next-episode countdown in the upper-left corner, opposite the score.
            PosterStateChip(
                entry = entry,
                aired = null,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                backgroundAlpha = 0.6f
            )
            if (listStatus != null) {
                ListIndicator(
                    status = listStatus,
                    type = entry.type,
                    style = ListIndicatorStyle.Corner,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
        PosterText(title = title) {
            PosterFacts(facts = entry.formatAndYear(), value = null)
        }
    }
}

/** A character or staff member, the portrait where a cover goes and favourites where a score does. */
@Composable
fun PersonResultPoster(
    name: String,
    detail: String?,
    imageUrl: String?,
    favourites: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    morphKey: String? = null
) {
    PosterFrame(title = name, onClick = onClick, selected = selected, modifier = modifier, morphKey = morphKey) {
        PersonPortrait(
            imageUrl = imageUrl,
            contentDescription = name,
            shape = ExpressiveShapes.mediaCover,
            modifier = Modifier.fillMaxWidth().aspectRatio(PosterAspect)
        )
        PosterText(title = name) {
            PosterFacts(
                facts = detail,
                value = favourites?.let { { FavouritesValue(it) } }
            )
        }
    }
}

/** A user: the avatar square across the card, the name under it. */
@Composable
fun UserResultCard(
    name: String,
    avatarUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    donatorTier: Int = 0,
    donatorBadge: String? = null,
    morphKey: String? = null
) {
    PosterFrame(title = name, onClick = onClick, modifier = modifier, morphKey = morphKey) {
        // The badge sits on the avatar, so a donator's card keeps the height of the cards beside it.
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            PersonPortrait(
                imageUrl = avatarUrl,
                contentDescription = name,
                shape = ExpressiveShapes.mediaCover,
                modifier = Modifier.fillMaxSize()
            )
            com.anisync.android.presentation.components.DonatorBadge(
                tier = donatorTier,
                badgeText = donatorBadge,
                placement = com.anisync.android.presentation.components.DonatorBadgePlacement.NextToName,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
            )
        }
        Box(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp)) {
            PosterTitle(name, maxLines = 1)
        }
    }
}

/** A studio: the tile where its artwork would be, then the name and its favourites. */
@Composable
fun StudioResultCard(
    name: String,
    favourites: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    morphKey: String? = null
) {
    PosterFrame(title = name, onClick = onClick, selected = selected, modifier = modifier, morphKey = morphKey) {
        Box(modifier = Modifier.padding(start = 12.dp, top = 16.dp)) {
            StudioTile(size = 56.dp)
        }
        PosterText(title = name) {
            PosterFacts(
                facts = stringResource(R.string.search_result_studio),
                value = favourites?.let { { FavouritesValue(it) } }
            )
        }
    }
}

@Composable
private fun PosterFrame(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    morphKey: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = ExpressiveShapes.mediaCover
    MorphCardHost(modifier = modifier) {
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .selectedPaneItem(selected, shape)
            .bouncyCombinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                role = Role.Button,
                onClickLabel = stringResource(R.string.a11y_action_open_details, title),
                onLongClickLabel = stringResource(R.string.a11y_action_edit_entry),
                clipShape = shape
            )
            .morphCard(morphKey, shape)
    ) {
        Column(content = content)
    }
    }
}

/** The title on its two reserved lines, then one 18dp meta row. */
@Composable
private fun PosterText(title: String, meta: @Composable RowScope.() -> Unit) {
    Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp)) {
        PosterTitle(title)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            content = meta
        )
    }
}

@Composable
private fun FavouritesValue(count: Int) {
    PosterIconValue(
        icon = Icons.Default.Favorite,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        value = formatCount(count),
        iconSize = 14.dp
    )
}

/** Compact AniList popularity, matching AnimeW's poster notation. */
private fun formatPopularity(value: Int): String = when {
    value >= 1_000_000 -> "${(value / 1_000_000.0).toStringOneDecimal()}jt"
    value >= 10_000 -> "${value / 1_000}rb"
    value >= 1_000 -> "${(value / 1_000.0).toStringOneDecimal()}rb"
    else -> value.toString()
}

private fun Double.toStringOneDecimal(): String =
    String.format(java.util.Locale.US, "%.1f", this)
        .removeSuffix(".0")
        .replace('.', ',')

/** A glyph before a bold value: the score with its star, favourites with their heart. */
@Composable
private fun PosterIconValue(icon: ImageVector, tint: Color, value: String, iconSize: Dp) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
        PosterValueText(value)
    }
}
