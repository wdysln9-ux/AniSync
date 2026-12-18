package com.anisync.android.presentation.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anisync.android.R
import com.anisync.android.presentation.util.shimmerEffect
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.anisync.android.presentation.components.hiddenWhilePulled

// Placeholders for the title page while only part of it is known. Each takes the size of the
// section it stands for, so the page around it stays still when the section arrives.

private val TrackedCardHeight = 138.dp
private val UntrackedActionsHeight = 56.dp

/** Card padding, the 48dp label row, the 110dp clamp and the read more row. */
private val SynopsisCardHeight = 238.dp

@Composable
internal fun PlaceholderBlock(modifier: Modifier, shape: RoundedCornerShape = RoundedCornerShape(4.dp)) {
    Box(modifier = modifier.clip(shape).shimmerEffect())
}

/** The cover, title and metadata lines of a header nothing is known about yet. */
@Composable
fun HeaderContentPlaceholder(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(R.dimen.spacing_large)),
        verticalAlignment = Alignment.Bottom
    ) {
        PlaceholderBlock(
            modifier = Modifier
                .width(120.dp)
                .height(180.dp),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large))
        )
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_medium)))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 6.dp)
        ) {
            PlaceholderBlock(Modifier.fillMaxWidth().height(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            PlaceholderBlock(Modifier.fillMaxWidth(0.6f).height(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlaceholderBlock(Modifier.width(36.dp).height(14.dp))
                PlaceholderBlock(Modifier.width(36.dp).height(14.dp))
                PlaceholderBlock(Modifier.width(42.dp).height(14.dp))
            }
        }
    }
}

/** The tracker, at the height of the state the opening card expected. */
@Composable
fun TrackingCardPlaceholder(tracked: Boolean, modifier: Modifier = Modifier) {
    PlaceholderBlock(
        modifier = modifier
            .fillMaxWidth()
            .height(if (tracked) TrackedCardHeight else UntrackedActionsHeight),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_extra_large))
    )
}

/** The streaming row: its label line and a row of 32dp link chips. */
@Composable
fun WatchOnRowPlaceholder(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = dimensionResource(R.dimen.spacing_large))) {
        PlaceholderBlock(Modifier.width(72.dp).height(14.dp))
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
            listOf(108.dp, 76.dp, 88.dp).forEach { width ->
                PlaceholderBlock(Modifier.width(width).height(32.dp), shape = CircleShape)
            }
        }
    }
}

@Composable
fun SynopsisPlaceholder(modifier: Modifier = Modifier) {
    PlaceholderBlock(
        modifier = modifier
            .fillMaxWidth()
            .height(SynopsisCardHeight),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_extra_large))
    )
}

/** The section title and the facts card under it. */
@Composable
fun InformationPlaceholder(modifier: Modifier = Modifier) {
    SectionPlaceholder(modifier) {
        PlaceholderBlock(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.spacing_large))
                .fillMaxWidth()
                .height(196.dp),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_extra_large))
        )
    }
}

/** The section title and two rows of genre and tag chips. */
@Composable
fun CategoriesPlaceholder(modifier: Modifier = Modifier) {
    SectionPlaceholder(modifier) {
        Column(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            listOf(listOf(80.dp, 64.dp, 96.dp), listOf(72.dp, 104.dp, 60.dp, 84.dp)).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                    row.forEach { width ->
                        PlaceholderBlock(Modifier.width(width).height(32.dp), shape = CircleShape)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionPlaceholder(modifier: Modifier, body: @Composable () -> Unit) {
    Column(modifier = modifier) {
        PlaceholderBlock(
            Modifier
                .padding(horizontal = dimensionResource(R.dimen.spacing_large))
                .width(120.dp)
                .height(SectionTitleHeight)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
        body()
    }
}

private val SectionTitleHeight: Dp = 24.dp

@Composable
fun CharacterSkeletonContent() {
    // Matches the real header, which carries the status-bar height.
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Header Skeleton
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topInset + 320.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topInset + 240.dp)
                        .shimmerEffect()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp)
                        .width(130.dp)
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shimmerEffect()
                )
            }
        }

        // Content Skeleton
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmerEffect()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmerEffect()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .shimmerEffect()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .shimmerEffect()
                )
            }
        }
    }
}







@Composable
fun DetailsSkeletonBanner(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(220.dp).shimmerEffect())
}

@Composable
fun DetailsSkeletonContent(onBackClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val horizontalPadding = dimensionResource(R.dimen.spacing_large)
    val cardShape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_extra_large))

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // Hero area: banner is drawn by DetailsSkeletonBanner behind this content.
        item(key = "skeleton_hero") {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                ) {
                    PlaceholderBlock(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = horizontalPadding)
                            .width(116.dp)
                            .height(164.dp),
                        shape = cardShape
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(start = 140.dp, end = horizontalPadding, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        PlaceholderBlock(Modifier.fillMaxWidth().height(23.dp))
                        PlaceholderBlock(Modifier.fillMaxWidth(0.72f).height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlaceholderBlock(Modifier.width(38.dp).height(13.dp))
                            PlaceholderBlock(Modifier.width(44.dp).height(13.dp))
                            PlaceholderBlock(Modifier.width(34.dp).height(13.dp))
                        }
                        PlaceholderBlock(Modifier.fillMaxWidth(0.82f).height(16.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                // Favorite/share and list-tracking actions.
                Row(
                    modifier = Modifier.padding(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlaceholderBlock(Modifier.weight(1f).height(46.dp), shape = CircleShape)
                    PlaceholderBlock(Modifier.width(48.dp).height(46.dp), shape = CircleShape)
                }
                Spacer(Modifier.height(12.dp))
                PlaceholderBlock(
                    Modifier.padding(horizontal = horizontalPadding).fillMaxWidth().height(112.dp),
                    shape = cardShape
                )
                Spacer(Modifier.height(16.dp))
                Column(Modifier.padding(horizontal = horizontalPadding)) {
                    PlaceholderBlock(Modifier.width(76.dp).height(14.dp))
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(92.dp, 76.dp, 104.dp).forEach { chipWidth ->
                            PlaceholderBlock(Modifier.width(chipWidth).height(32.dp), shape = CircleShape)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }

        // Tab strip, matching the real shared tabs.
        item(key = "skeleton_tabs") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(76.dp, 58.dp, 58.dp, 62.dp, 62.dp).forEachIndexed { index, width ->
                    PlaceholderBlock(
                        Modifier.width(width).height(40.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        // Overview tab: synopsis, information, genres/tags and external services.
        item(key = "skeleton_synopsis") {
            Column(Modifier.padding(horizontal = horizontalPadding)) {
                PlaceholderBlock(Modifier.width(112.dp).height(20.dp))
                Spacer(Modifier.height(12.dp))
                PlaceholderBlock(Modifier.fillMaxWidth().height(14.dp))
                Spacer(Modifier.height(8.dp))
                PlaceholderBlock(Modifier.fillMaxWidth(0.96f).height(14.dp))
                Spacer(Modifier.height(8.dp))
                PlaceholderBlock(Modifier.fillMaxWidth(0.84f).height(14.dp))
                Spacer(Modifier.height(8.dp))
                PlaceholderBlock(Modifier.fillMaxWidth(0.62f).height(14.dp))
                Spacer(Modifier.height(22.dp))
            }
        }
        item(key = "skeleton_information") {
            Column(Modifier.padding(horizontal = horizontalPadding)) {
                PlaceholderBlock(Modifier.width(132.dp).height(20.dp))
                Spacer(Modifier.height(12.dp))
                PlaceholderBlock(Modifier.fillMaxWidth().height(190.dp), shape = cardShape)
                Spacer(Modifier.height(22.dp))
            }
        }
        item(key = "skeleton_categories") {
            Column(Modifier.padding(horizontal = horizontalPadding)) {
                PlaceholderBlock(Modifier.width(104.dp).height(20.dp))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(78.dp, 96.dp, 70.dp).forEach { w ->
                        PlaceholderBlock(Modifier.width(w).height(32.dp), shape = CircleShape)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(88.dp, 68.dp, 102.dp, 72.dp).forEach { w ->
                        PlaceholderBlock(Modifier.width(w).height(32.dp), shape = CircleShape)
                    }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        item(key = "skeleton_links") {
            Column(Modifier.padding(horizontal = horizontalPadding)) {
                PlaceholderBlock(Modifier.width(116.dp).height(20.dp))
                Spacer(Modifier.height(12.dp))
                repeat(3) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlaceholderBlock(Modifier.size(36.dp), shape = CircleShape)
                        Spacer(Modifier.width(12.dp))
                        PlaceholderBlock(Modifier.fillMaxWidth(0.58f).height(15.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // Lower-page rails are represented too, so the skeleton feels like a full page.
        items(2) { rail ->
            Column {
                PlaceholderBlock(
                    Modifier.padding(horizontal = horizontalPadding).width(if (rail == 0) 142.dp else 124.dp).height(20.dp)
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(3) {
                        Column(Modifier.width(112.dp)) {
                            PlaceholderBlock(Modifier.fillMaxWidth().height(148.dp), shape = cardShape)
                            Spacer(Modifier.height(8.dp))
                            PlaceholderBlock(Modifier.fillMaxWidth().height(13.dp))
                            Spacer(Modifier.height(6.dp))
                            PlaceholderBlock(Modifier.fillMaxWidth(0.64f).height(12.dp))
                        }
                    }
                }
                Spacer(Modifier.height(26.dp))
            }
        }
    }
}

@Composable
fun PendingLine(width: Dp, @Suppress("UNUSED_PARAMETER") style: androidx.compose.ui.text.TextStyle) {
    Spacer(modifier = Modifier.width(width).height(18.dp).shimmerEffect())
}
