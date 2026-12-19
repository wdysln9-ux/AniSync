package com.anisync.android.presentation.profile.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import android.graphics.BitmapFactory
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.anisync.android.R
import com.anisync.android.data.WhatsNewItem
import com.anisync.android.domain.UserProfile
import com.anisync.android.presentation.components.DonatorBadge
import com.anisync.android.presentation.components.DonatorBadgePlacement
import com.anisync.android.presentation.components.UserAvatar
import com.anisync.android.presentation.components.WhatsNewPill
import com.anisync.android.presentation.components.bannerScrimBrush
import com.anisync.android.presentation.components.bannerScrimHeight
import com.anisync.android.presentation.components.menu.Menu
import com.anisync.android.presentation.components.menu.MenuScope
import com.anisync.android.presentation.components.navigation.BackTrailButton
import com.anisync.android.presentation.components.rememberActiveWhatsNew
import com.anisync.android.presentation.util.copyOnLongPress
import com.anisync.android.presentation.util.formatMonthYear
import com.anisync.android.presentation.util.openUrl
import com.anisync.android.presentation.util.pluralStringResourceOrDefault
import com.anisync.android.presentation.util.rememberCopyToClipboard
import com.anisync.android.presentation.util.rememberHapticFeedback
import com.anisync.android.ui.theme.emphasis
import com.anisync.android.util.AniListUrls
import com.anisync.android.util.ShareUtils
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import kotlin.random.Random
import com.anisync.android.presentation.util.rememberIntegerFormat
import com.anisync.android.presentation.profile.util.isProfileOnline

private fun formatLastSeenWhatsApp(timestampMillis: Long): String {
    val now = Calendar.getInstance()
    val seen = Calendar.getInstance().apply { timeInMillis = timestampMillis }
    val time = SimpleDateFormat("HH.mm", Locale("id", "ID")).format(Date(timestampMillis))

    val sameDay = now.get(Calendar.YEAR) == seen.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == seen.get(Calendar.DAY_OF_YEAR)
    val yesterday = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -1)
    }.let {
        it.get(Calendar.YEAR) == seen.get(Calendar.YEAR) &&
            it.get(Calendar.DAY_OF_YEAR) == seen.get(Calendar.DAY_OF_YEAR)
    }

    return when {
        sameDay -> "hari ini pukul $time"
        yesterday -> "kemarin pukul $time"
        now.timeInMillis - timestampMillis in (2L * 24 * 60 * 60 * 1000)..<(7L * 24 * 60 * 60 * 1000) ->
            SimpleDateFormat("EEEE", Locale("id", "ID")).format(Date(timestampMillis))
                .replaceFirstChar { it.titlecase(Locale("id", "ID")) } + " pukul $time"
        else -> SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).format(Date(timestampMillis))
    }
}


/**
 * Header pieces shared by the phone header ([ProfileTopSection]) and the wide identity column
 * (`ProfileWideLayout`), which arrange them each their own way.
 */

/** Avatar diameter shared by the compact header overlay and the wide identity pane. */
val ProfileAvatarSize = 100.dp
val ProfileAvatarHalfSize = ProfileAvatarSize / 2

/**
 * The user's banner image with a top and bottom scrim, back at its start and [endControl] at its
 * end. [height] lets the phone header use its taller banner while the wide column uses a card.
 */
@Composable
fun ProfileBannerSurface(
    profile: UserProfile? = null,
    bannerUrl: String? = profile?.bannerUrl,
    name: String = profile?.name.orEmpty(),
    height: Dp,
    endControl: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    onBackClick: (() -> Unit)? = null,
    onBannerClick: () -> Unit = {},
    /** The controls' row, which keeps them as far from its sides as from its top. */
    chromeHeight: Dp = 72.dp,
    /** False for a card that does not reach the status bar, which has no system icons to carry. */
    statusScrim: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (bannerUrl != null) {
            AsyncImage(
                model = bannerUrl,
                contentDescription = stringResource(R.string.content_description_cover, name),
                contentScale = ContentScale.Crop,
                // Anchor the crop to the top so the banner shows from above — banners often carry the
                // details the user put up top, which center-cropping would hide.
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize().clickable(onClick = onBannerClick)
            )

            val scrimBrush = remember {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.5f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.2f)
                    )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush)
            )
        }

        // The banner runs under the status bar, and its own gradient has faded too far by the time
        // it reaches the clock to carry the system icons.
        if (statusScrim) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bannerScrimHeight())
                    .background(bannerScrimBrush())
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .height(chromeHeight)
                .padding(horizontal = (chromeHeight - ChromeButtonSize) / 2)
        ) {
            if (onBackClick != null) BackTrailButton(onClick = onBackClick, colors = bannerChromeColors())
            Spacer(modifier = Modifier.weight(1f))
            endControl()
        }
    }
}

/** Every control on the banner takes a 48dp touch target. */
private val ChromeButtonSize = 48.dp

/** Settings on the wide column's banner card, a filled button with the What's new dot. */
@Composable
internal fun ProfileCardSettingsButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(ChromeButtonSize),
        shape = CircleShape,
        colors = bannerChromeColors()
    ) {
        val showDot = rememberActiveWhatsNew().any { it.place == WhatsNewItem.Place.SETTINGS }
        BadgedBox(badge = { if (showDot) Badge() }) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(R.string.settings),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/** Report and block are website only, the API has neither. */
@Composable
internal fun ProfileMenuButton(
    name: String,
    colors: IconButtonColors,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reportLabel = stringResource(R.string.profile_report_on_anilist)
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        FilledTonalIconButton(
            onClick = { expanded = true },
            shape = CircleShape,
            colors = colors,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.profile_menu))
        }
        Menu(expanded = expanded, onDismissRequest = { expanded = false }) {
            UserLinkItems(name = name, onClose = { expanded = false })
            gap()
            item(
                text = reportLabel,
                leadingIcon = Icons.Outlined.Flag,
                onClick = {
                    expanded = false
                    openUrl(context, AniListUrls.userUrl(name))
                }
            )
        }
    }
}

/** Copy username, Share and Open on AniList, the items every menu about a person starts with. */
@Composable
internal fun MenuScope.UserLinkItems(name: String, onClose: () -> Unit) {
    val context = LocalContext.current
    val copy = rememberCopyToClipboard()
    val copiedMessage = stringResource(R.string.profile_username_copied, name)
    val clipLabel = stringResource(R.string.profile_username)
    item(
        text = stringResource(R.string.profile_copy_username),
        leadingIcon = Icons.Default.ContentCopy,
        onClick = {
            onClose()
            copy(clipLabel, name, copiedMessage)
        }
    )
    item(
        text = stringResource(R.string.profile_share),
        leadingIcon = Icons.Default.Share,
        onClick = {
            onClose()
            ShareUtils.shareUser(context, name)
        }
    )
    item(
        text = stringResource(R.string.profile_open_on_anilist),
        leadingIcon = Icons.AutoMirrored.Filled.OpenInNew,
        onClick = {
            onClose()
            openUrl(context, AniListUrls.userUrl(name))
        }
    )
}

/**
 * The identity column: display name, donator badge, moderator role chips, and the
 * active/joined meta. Self-contained (no avatar or banner) so it drops into both the compact header
 * card and the wide identity pane.
 */
@Composable
fun ProfileIdentityInfo(
    profile: UserProfile,
    isOwnProfile: Boolean,
    modifier: Modifier = Modifier,
    /** Whether the authenticated viewer follows this user (drives the Mutual vs Follows you label). */
    viewerFollows: Boolean = false,
    /** Whether this user follows the authenticated viewer back. */
    followsViewer: Boolean = false,
    followingTotal: Int? = null,
    followersTotal: Int? = null,
    onPeopleClick: (() -> Unit)? = null,
    /** On your own profile the name opens the accounts on this device. */
    accounts: ProfileAccounts? = null
) {
    Column(modifier = modifier) {
        ProfileDisplayName(name = profile.name, accounts = accounts)
        ProfileIdentityDetails(
            profile = profile,
            isOwnProfile = isOwnProfile,
            viewerFollows = viewerFollows,
            followsViewer = followsViewer,
            followingTotal = followingTotal,
            followersTotal = followersTotal,
            onPeopleClick = onPeopleClick
        )
    }
}

/**
 * The display name. On your own profile it is also the account switcher, the name and an arrow
 * opening the accounts menu the way the forum's feed button opens its feeds. A long press copies it
 * either way.
 */
@Composable
private fun ProfileDisplayName(name: String, modifier: Modifier = Modifier, accounts: ProfileAccounts? = null) {
    val style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold)
    val clipLabel = stringResource(R.string.profile_username)
    val copiedMessage = stringResource(R.string.profile_username_copied, name)
    if (accounts == null) {
        Text(
            text = name,
            style = style,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = modifier.copyOnLongPress(text = name, clipLabel = clipLabel, copiedMessage = copiedMessage)
        )
        return
    }
    var expanded by remember { mutableStateOf(false) }
    val haptic = rememberHapticFeedback()
    val arrowColor = MaterialTheme.colorScheme.onBackground
    Box(modifier = modifier) {
        Text(
            // The joiner keeps the arrow on the name's last line when a long name wraps.
            text = buildAnnotatedString {
                append(name)
                append('\u2060')
                appendInlineContent(NAME_SWITCH_ARROW)
            },
            inlineContent = mapOf(
                NAME_SWITCH_ARROW to InlineTextContent(
                    Placeholder(width = 1.em, height = 1.em, placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = arrowColor,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            ),
            style = style,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                // Read as the name alone, without the joiner and the arrow's placeholder.
                .semantics { contentDescription = name }
                .copyOnLongPress(
                    text = name,
                    clipLabel = clipLabel,
                    copiedMessage = copiedMessage,
                    onClickLabel = stringResource(R.string.account_switch),
                    role = Role.Button
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = true
                }
        )
        AccountMenu(expanded = expanded, accounts = accounts, onDismiss = { expanded = false })
    }
}

private const val NAME_SWITCH_ARROW = "account_switch_arrow"

private enum class ProfileOreIcon(val assetName: String) {
    COAL("coal"),
    IRON_INGOT("iron_ingot"),
    GOLD_INGOT("gold_ingot"),
    EMERALD("emerald"),
    DIAMOND("diamond"),
    NETHERITE_INGOT("netherite_ingot"),
    NETHER_STAR("nether_star")
}

private data class ProfileOreTier(
    val background: Color,
    val foreground: Color,
    val primary: Color,
    val highlight: Color,
    val icon: ProfileOreIcon
)

private fun profileOreTier(episodes: Int): ProfileOreTier = when {
    episodes >= 15_000 -> ProfileOreTier(
        Color(0xFF3B3158), Color(0xFFF2E8FF), Color(0xFFE9D8FF), Color(0xFFFFFFFF), ProfileOreIcon.NETHER_STAR
    )
    episodes >= 10_000 -> ProfileOreTier(
        Color(0xFF4A1825), Color(0xFFFFD5D9), Color(0xFFD9364B), Color(0xFFFF9AA5), ProfileOreIcon.NETHERITE_INGOT
    )
    episodes >= 7_500 -> ProfileOreTier(
        Color(0xFF153D50), Color(0xFF8BEAFF), Color(0xFF39B9D5), Color(0xFFB8F5FF), ProfileOreIcon.DIAMOND
    )
    episodes >= 5_000 -> ProfileOreTier(
        Color(0xFF173F2D), Color(0xFF8AF0AE), Color(0xFF35B96C), Color(0xFFB5FFD0), ProfileOreIcon.EMERALD
    )
    episodes >= 2_500 -> ProfileOreTier(
        Color(0xFF4A3918), Color(0xFFFFDA78), Color(0xFFD6A52F), Color(0xFFFFE9A8), ProfileOreIcon.GOLD_INGOT
    )
    episodes >= 500 -> ProfileOreTier(
        Color(0xFF747B80), Color(0xFFFFFFFF), Color(0xFFB0B7BB), Color(0xFFE0E3E4), ProfileOreIcon.IRON_INGOT
    )
    else -> ProfileOreTier(
        Color(0xFF343638), Color(0xFFF0F0F0), Color(0xFF484B4D), Color(0xFF606365), ProfileOreIcon.COAL
    )
}

/**
 * Loads a replaceable PNG from res/drawable-nodpi.
 * File names use Minecraft item names: coal.png, iron_ingot.png, gold_ingot.png, etc.
 * Keeps the current pixel sprite as a fallback until the PNG is added.
 */
@Composable
private fun OrePixelIcon(
    primary: Color,
    highlight: Color,
    icon: ProfileOreIcon,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(icon) {
        val resourceId = context.resources.getIdentifier(
            icon.assetName,
            "drawable",
            context.packageName
        )
        if (resourceId != 0) {
            runCatching {
                BitmapFactory.decodeResource(context.resources, resourceId)?.asImageBitmap()
            }.getOrNull()
        } else {
            null
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        OrePixelFallback(
            primary = primary,
            highlight = highlight,
            icon = icon,
            modifier = modifier
        )
    }
}

/** Existing pixel-art fallback, used until a matching PNG is added. */
@Composable
private fun OrePixelFallback(
    primary: Color,
    highlight: Color,
    icon: ProfileOreIcon,
    modifier: Modifier = Modifier
) {
    val dark = when (icon) {
        ProfileOreIcon.COAL -> Color(0xFF282A2C)
        ProfileOreIcon.IRON_INGOT -> Color(0xFF747B80)
        ProfileOreIcon.GOLD_INGOT -> Color(0xFF96651F)
        ProfileOreIcon.EMERALD -> Color(0xFF086238)
        ProfileOreIcon.DIAMOND -> Color(0xFF176E86)
        ProfileOreIcon.NETHERITE_INGOT -> Color(0xFF5A1726)
        ProfileOreIcon.NETHER_STAR -> Color(0xFF60438C)
    }
    val deepest = when (icon) {
        ProfileOreIcon.COAL -> Color(0xFF1D1F21)
        ProfileOreIcon.IRON_INGOT -> Color(0xFF50565A)
        ProfileOreIcon.GOLD_INGOT -> Color(0xFF684619)
        ProfileOreIcon.EMERALD -> Color(0xFF043D25)
        ProfileOreIcon.DIAMOND -> Color(0xFF104F66)
        ProfileOreIcon.NETHERITE_INGOT -> Color(0xFF310D18)
        ProfileOreIcon.NETHER_STAR -> Color(0xFF382650)
    }
    val rows = when (icon) {
        ProfileOreIcon.COAL -> listOf(
            "................", "......kkkk......", "....kkddddkk....",
            "...kddmmmmddk...", "..kddmmmmmmddk..", ".kddmmllmmmdddk.",
            ".kddmllllmmdddk.", "kddmmllhhmmdddk.", "kddmmllhhmmdddk.",
            ".kddmmllmmmdddk.", ".kddmmmmmmdddk..", "..kddmmmmddk....",
            "...kkddddkk.....", ".....kkkk.......", "................", "................"
        )
        ProfileOreIcon.IRON_INGOT -> listOf(
            "................", "................", ".........kk.....",
            ".......kkddk....", ".....kkddmmk....", "...kkddmmmmlk...",
            "..kddmmmmmmmlk..", ".kddmmmmmmlllk...", "kddmmmmmmllk.....",
            ".kddmmmmllk......", "..kkddllk........", "....kkk..........",
            "................", "................", "................", "................"
        )
        ProfileOreIcon.GOLD_INGOT -> listOf(
            "................", "................", ".........kk.....",
            ".......kkddk....", ".....kkddmmk....", "...kkddmmmmlk...",
            "..kddmmmmmmmlk..", ".kddmmmmmmlllk...", "kddmmmmmmllk.....",
            ".kddmmmmllk......", "..kkddllk........", "....kkk..........",
            "................", "................", "................", "................"
        )
        ProfileOreIcon.EMERALD -> listOf(
            "................", "......kkkk......", "....kkdmmkk.....",
            "...kddmmllmk....", "..kddmmllhhmlk...", ".kddmmllhhmmmlk..",
            "kddmmllhhmmmmlk..", "kddmmllhmmmmmlk..", "kddmmllhmmmmmlk..",
            ".kddmmllmmmmmlk..", "..kddmmllmmmmlk...", "...kddmmmmmlk....",
            "....kkddmmkk.....", "......kkkk.......", "................", "................"
        )
        ProfileOreIcon.DIAMOND -> listOf(
            "................", "......kkkk......", "....kkdmmkk.....",
            "...kddmmllmk....", "..kddmmllhhmlk...", ".kddmmllhhmmmlk..",
            "kddmmllhhmmmmlk..", "kddmmllhmmmmmlk..", "kddmmllhmmmmmlk..",
            ".kddmmllmmmmmlk..", "..kddmmllmmmmlk...", "...kddmmmmmlk....",
            "....kkddmmkk.....", "......kkkk.......", "................", "................"
        )
        ProfileOreIcon.NETHERITE_INGOT -> listOf(
            "................", "................", "....kkkkkk......",
            "...kddmmmmk.....", "..kddmmllmmk....", ".kddmmllhhmmk...",
            "kddmmllhhmmmmlk..", "kddmmllhhmmmmlk..", ".kddmmllmmmmmlk..",
            "..kddmmmmmmmlk...", "...kkddmmmmlk....", ".....kkkkkk......",
            "................", "................", "................", "................"
        )
        ProfileOreIcon.NETHER_STAR -> listOf(
            ".......kk.......", "......kddk......", ".....kdmmlk.....",
            "kk..kdmllmk..kk.", "kdk.kdmllmk.kdk.", ".kdddmllmmdddk..",
            "..kddmmllmmddk...", "...kddmmmmddk....", "....kddmmddk.....",
            "...kddmmllddk....", "..kddmmllmmddk...", ".kddmmllllmmddk..",
            "kddmmllhhllmmddk.", "..kddmmmmmmddk...", "...kkddddkk......", ".....kkkk........"
        )
    }
    val palette = mapOf(
        '.' to Color.Transparent,
        'k' to deepest,
        'd' to dark,
        'm' to primary,
        'l' to highlight.copy(alpha = 0.78f),
        'h' to highlight
    )
    Canvas(modifier = modifier) {
        val cellWidth = size.width / 16f
        val cellHeight = size.height / 16f
        rows.forEachIndexed { y, row ->
            row.take(16).forEachIndexed { x, pixel ->
                val color = palette[pixel] ?: Color.Transparent
                if (color.alpha > 0f) {
                    drawRect(
                        color = color,
                        topLeft = androidx.compose.ui.geometry.Offset(x * cellWidth, y * cellHeight),
                        size = androidx.compose.ui.geometry.Size(cellWidth, cellHeight)
                    )
                }
            }
        }
    }
}

/**
 * Everything under the display name: level + donator badges, the mutual-follow chip, moderator role
 * chips, the active/joined meta, the counts and the way to People.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileIdentityDetails(
    profile: UserProfile,
    isOwnProfile: Boolean,
    modifier: Modifier = Modifier,
    viewerFollows: Boolean = false,
    followsViewer: Boolean = false,
    followingTotal: Int? = null,
    followersTotal: Int? = null,
    onPeopleClick: (() -> Unit)? = null
) {
    val locale = LocalConfiguration.current.locales[0]
    val joinedDate = remember(profile.createdAt, locale) {
        profile.createdAt?.let { formatMonthYear(YearMonth.from(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())), locale) }
    }

    Column(modifier = modifier) {
        Spacer(modifier = Modifier.height(4.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val level = remember(profile.episodesWatched) {
                profile.episodesWatched.coerceAtLeast(0)
            }
            val formattedLevel = rememberIntegerFormat().format(level)
            val oreTier = remember(level) { profileOreTier(level) }
            val shimmer = rememberInfiniteTransition(label = "profile-level-shimmer")
            val shimmerProgress by shimmer.animateFloat(
                initialValue = -1f,
                targetValue = 2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2400),
                    repeatMode = RepeatMode.Restart
                ),
                label = "profile-level-shimmer-progress"
            )
            val gradientColors = remember(oreTier.icon) {
                when (oreTier.icon) {
                    ProfileOreIcon.COAL -> listOf(
                        Color(0xFF343638), Color(0xFF484B4D), Color(0xFF606365)
                    )
                    ProfileOreIcon.IRON_INGOT -> listOf(
                        Color(0xFF747B80), Color(0xFFB0B7BB), Color(0xFFE0E3E4)
                    )
                    ProfileOreIcon.GOLD_INGOT -> listOf(
                        Color(0xFFA85E24), Color(0xFFE0A638), Color(0xFFEBD17B)
                    )
                    ProfileOreIcon.EMERALD -> listOf(
                        Color(0xFF12634C), Color(0xFF28A77A), Color(0xFF91C98A)
                    )
                    ProfileOreIcon.DIAMOND -> listOf(
                        Color(0xFF2858A1), Color(0xFF26A9C8), Color(0xFF7B83D4), Color(0xFF8EDCE8)
                    )
                    ProfileOreIcon.NETHERITE_INGOT -> listOf(
                        Color(0xFF792542), Color(0xFFC13C59), Color(0xFFA744A0), Color(0xFF7652B9)
                    )
                    ProfileOreIcon.NETHER_STAR -> listOf(
                        Color(0xFF50328C), Color(0xFFA34FC2), Color(0xFFD66FAD),
                        Color(0xFF65B7D6), Color(0xFFD6AE55)
                    )
                }
            }
            val gradientStart = remember { Random.nextFloat() * 0.4f }
            val gradientProgress by shimmer.animateFloat(
                initialValue = gradientStart,
                targetValue = gradientStart + 0.55f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = when (oreTier.icon) {
                            ProfileOreIcon.COAL -> 15000
                            ProfileOreIcon.IRON_INGOT -> 14000
                            ProfileOreIcon.GOLD_INGOT -> 13000
                            ProfileOreIcon.EMERALD -> 12000
                            ProfileOreIcon.DIAMOND -> 11000
                            ProfileOreIcon.NETHERITE_INGOT -> 10000
                            ProfileOreIcon.NETHER_STAR -> 9500
                        }
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "profile-level-gradient-progress"
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = gradientColors,
                            start = Offset(gradientProgress * 520f, 0f),
                            end = Offset((gradientProgress + 1f) * 520f, 220f)
                        )
                    )
                    .border(1.dp, oreTier.highlight.copy(alpha = 0.9f), CircleShape)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    OrePixelIcon(
                        primary = oreTier.primary,
                        highlight = oreTier.highlight,
                        icon = oreTier.icon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = buildAnnotatedString {
                            pushStyle(
                                SpanStyle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(oreTier.highlight, oreTier.foreground, oreTier.highlight)
                                    )
                                )
                            )
                            append(stringResource(R.string.profile_level, formattedLevel))
                            pop()
                        },
                        style = MaterialTheme.typography.labelLarge.emphasis()
                    )
                }
                Canvas(Modifier.matchParentSize()) {
                    val startX = shimmerProgress * size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0f),
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0f)
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(startX + size.width * 0.42f, size.height)
                        )
                    )
                }
            }

            DonatorBadge(
                tier = profile.donatorTier,
                badgeText = profile.donatorBadge,
                placement = DonatorBadgePlacement.ProfileHeader
            )

            // Mutual-follow indicator (#81): only on others' profiles, and only when they
            // follow the viewer. "Mutual" when the viewer follows back, else "Follows you".
            if (!isOwnProfile && followsViewer) {
                FollowRelationshipChip(isMutual = viewerFollows)
            }
        }

        if (profile.moderatorRoles.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                profile.moderatorRoles.forEach { role ->
                    val formattedRole = remember(role) { formatModeratorRole(role) }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = formattedRole,
                            style = MaterialTheme.typography.labelSmall.emphasis(),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        if (!isOwnProfile) {
            Spacer(modifier = Modifier.height(8.dp))
            val isOnline = isProfileOnline(profile.activeAt)
            val activeTime = remember(profile.activeAt) {
                profile.activeAt?.takeIf { it > 0L }?.let(::formatLastSeenWhatsApp).orEmpty()
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.Center
            ) {
                joinedDate?.let {
                    Text(
                        text = stringResource(R.string.profile_joined, it) + if (isOnline || activeTime.isNotEmpty()) "  ·" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (isOnline) {
                    Text(
                        text = "Online",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF22C55E),
                        maxLines = 1,
                        softWrap = false
                    )
                } else if (activeTime.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.profile_active, activeTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        } else if (joinedDate != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.profile_joined, joinedDate),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val numbers = rememberIntegerFormat()
        Spacer(modifier = Modifier.height(12.dp))
        val anime = numbers.format(profile.animeCount)
        val manga = numbers.format(profile.mangaCount)
        val days = profile.daysWatched.toInt()
        val daysText = numbers.format(days)
        val counts = listOf(
            boldNumbers(stringResource(R.string.profile_count_anime, anime), anime),
            boldNumbers(stringResource(R.string.profile_count_manga, manga), manga),
            boldNumbers(pluralStringResourceOrDefault(R.plurals.profile_days_watched, days, daysText), daysText)
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            counts.forEachIndexed { index, part ->
                Text(
                    text = if (index < counts.lastIndex) part + AnnotatedString("  ·") else part,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        if (onPeopleClick != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onPeopleClick)
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    text = if (followingTotal != null && followersTotal != null) {
                        val following = numbers.format(followingTotal)
                        val followers = numbers.format(followersTotal)
                        boldNumbers(stringResource(R.string.profile_people_counts, following, followers), following, followers)
                    } else {
                        AnnotatedString(stringResource(R.string.profile_people))
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                if (WhatsNewItem.PROFILE_PEOPLE_MOVED in rememberActiveWhatsNew()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    WhatsNewPill(WhatsNewItem.Kind.MOVED)
                }
            }
        }
    }
}

/**
 * The header action buttons: Edit profile and notifications on your own profile, Follow and Message
 * on others'. The caller positions the [Row].
 */
@Composable
fun ProfileActionButtons(
    isOwnProfile: Boolean,
    isFollowing: Boolean,
    isFollowLoading: Boolean,
    onFollowClick: () -> Unit,
    onMessageClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    unreadNotificationCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (isOwnProfile) {
            FilledTonalButton(onClick = onEditProfileClick, contentPadding = LabelledButtonPadding) {
                ButtonContent(Icons.Default.Edit, stringResource(R.string.profile_edit))
            }
            IconButton(onClick = onNotificationsClick) {
                NotificationsIcon(unreadNotificationCount)
            }
        } else {
            if (isFollowing) {
                FilledTonalButton(
                    onClick = onFollowClick,
                    enabled = !isFollowLoading,
                    contentPadding = LabelledButtonPadding
                ) {
                    ButtonContent(Icons.Default.Check, stringResource(R.string.profile_following))
                }
            } else {
                Button(
                    onClick = onFollowClick,
                    enabled = !isFollowLoading,
                    contentPadding = LabelledButtonPadding
                ) {
                    ButtonContent(Icons.Default.PersonAdd, stringResource(R.string.profile_follow))
                }
            }
            FilledTonalButton(onClick = onMessageClick, contentPadding = LabelledButtonPadding) {
                ButtonContent(Icons.Default.Mail, stringResource(R.string.profile_message))
            }
        }
    }
}

/** The bell with the unread count on it, which TalkBack reads out with the button. */
@Composable
private fun NotificationsIcon(unreadNotificationCount: Int) {
    if (unreadNotificationCount > 0) {
        // Keep the badge inside a 32dp content box so it does not rely on BadgedBox's
        // intentional overflow beyond the 24dp icon bounds. This leaves room inside the
        // 48dp IconButton while preserving Material 3's original badge and label sizing.
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(R.string.notifications_open) + ", " +
                    unreadCountAccessibilityLabel(unreadNotificationCount),
                modifier = Modifier.size(24.dp)
            )
            Badge(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
            ) {
                Text(
                    text = formatBadgeCount(unreadNotificationCount),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    } else {
        Icon(Icons.Outlined.Notifications, contentDescription = stringResource(R.string.notifications_open))
    }
}

/**
 * Mutual-follow chip shown in the identity badge row on another user's profile. Reads "Mutual" when
 * the viewer and the user follow each other, or "Follows you" when only the user follows the viewer.
 * Styled like the sibling level/donator chips so it sits inline with them.
 */
@Composable
private fun FollowRelationshipChip(isMutual: Boolean, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = stringResource(
                if (isMutual) R.string.profile_mutual else R.string.profile_follows_you
            ),
            style = MaterialTheme.typography.labelLarge.emphasis(),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/** Extracted pure formatting function outside of Compose scope. */
private fun formatModeratorRole(role: String): String {
    return role.replace("_", " ").lowercase()
        .replaceFirstChar { it.uppercase() }
        .replace(" [a-z]".toRegex()) { it.value.uppercase() }
}

/**
 * Per Material 3, large numeric badges overflow to "999+" when the count exceeds three digits —
 * keeps the badge legible without truncating.
 */
private fun formatBadgeCount(count: Int): String =
    if (count > 999) "999+" else count.toString()

/**
 * TalkBack label for the inbox badge. M3 accessibility guidance: numeric badges announce the count
 * via a pluralised string; counts beyond the displayed cap read as "more than {cap}".
 */
@Composable
private fun unreadCountAccessibilityLabel(count: Int): String =
    if (count > 999) {
        stringResource(R.string.notifications_unread_overflow_a11y)
    } else {
        pluralStringResourceOrDefault(
            R.plurals.notifications_unread_count_a11y,
            count,
            count
        )
    }

private val LabelledButtonPadding = PaddingValues(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)

@Composable
private fun ButtonContent(icon: ImageVector, text: String) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.size(8.dp))
    Text(
        text = text,
        maxLines = 1,
        softWrap = false,
        autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 14.sp)
    )
}

@Composable
internal fun bannerChromeColors(): IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(
    containerColor = Color.Black.copy(alpha = 0.4f),
    contentColor = Color.White
)

/** The menu button where there is no banner to sit on, on the tonal band or above the wide column. */
@Composable
internal fun bandChromeColors(): IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(
    containerColor = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface
)

/** Drawn from its bottom edge, so an unshaped avatar taller than wide overflows upward rather than be cropped. */
@Composable
internal fun ProfileHeaderAvatar(
    url: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .height(ProfileAvatarSize)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.BottomStart
    ) {
        UserAvatar(
            url = url,
            contentDescription = stringResource(R.string.content_description_profile_avatar),
            size = ProfileAvatarSize,
            borderWidth = 2.dp,
            framePadding = 3.dp,
            isProfileHeader = true,
            modifier = Modifier.wrapContentHeight(Alignment.Bottom, unbounded = true)
        )
    }
}

private fun boldNumbers(text: String, vararg numbers: String): AnnotatedString = buildAnnotatedString {
    append(text)
    var from = 0
    numbers.forEach { number ->
        val at = text.indexOf(number, from)
        if (at >= 0) {
            addStyle(SpanStyle(fontWeight = FontWeight.Bold), at, at + number.length)
            from = at + number.length
        }
    }
}

/** Settings, the one control left over your own profile's banner or band. */
@Composable
internal fun ProfileOwnTopBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(start = 16.dp, end = 8.dp)
    ) {
        Spacer(modifier = Modifier.weight(1f))
        ProfileSettingsButton(onBanner = false, onClick = onSettingsClick)
    }
}

/**
 * Your own profile once the header has scrolled away. The name switches accounts here too, with the
 * same menu as the name in the header.
 */
@Composable
internal fun ProfileOwnDockedBar(
    name: String,
    avatarUrl: String?,
    accounts: ProfileAccounts?,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = rememberHapticFeedback()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(start = 8.dp, end = 8.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .copyOnLongPress(
                        text = name,
                        clipLabel = stringResource(R.string.profile_username),
                        copiedMessage = stringResource(R.string.profile_username_copied, name),
                        onClickLabel = accounts?.let { stringResource(R.string.account_switch) },
                        role = accounts?.let { Role.Button }
                    ) {
                        if (accounts != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            expanded = true
                        }
                    }
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
            ) {
                UserAvatar(contentDescription = null, size = 32.dp, url = avatarUrl)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (accounts != null) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(24.dp)
                    )
                }
            }
            if (accounts != null) {
                AccountMenu(expanded = expanded, accounts = accounts, onDismiss = { expanded = false })
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        ProfileSettingsButton(onBanner = false, onClick = onSettingsClick)
    }
}

@Composable
internal fun ProfileSettingsButton(onBanner: Boolean, onClick: () -> Unit) {
    val colors = if (onBanner) bannerChromeColors() else IconButtonDefaults.iconButtonColors()
    val settingsDot = rememberActiveWhatsNew().any { it.place == WhatsNewItem.Place.SETTINGS }
    IconButton(onClick = onClick, colors = colors) {
        BadgedBox(badge = { if (settingsDot) Badge() }) {
            Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings))
        }
    }
}

/** Who this is once the header has scrolled away: back, their name, Follow and the profile menu. */
@Composable
internal fun ProfileVisitBar(
    name: String,
    avatarUrl: String?,
    onBackClick: (() -> Unit)?,
    isFollowing: Boolean,
    isFollowLoading: Boolean,
    onFollowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(start = 4.dp, end = 4.dp)
    ) {
        if (onBackClick != null) {
            BackTrailButton(onClick = onBackClick)
            Spacer(modifier = Modifier.width(8.dp))
        } else {
            Spacer(modifier = Modifier.width(12.dp))
        }
        UserAvatar(contentDescription = null, size = 32.dp, url = avatarUrl)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        FilledTonalButton(
            onClick = onFollowClick,
            enabled = !isFollowLoading,
            contentPadding = LabelledButtonPadding
        ) {
            ButtonContent(
                icon = if (isFollowing) Icons.Default.Check else Icons.Default.PersonAdd,
                text = stringResource(if (isFollowing) R.string.profile_following else R.string.profile_follow)
            )
        }
        ProfileMenuButton(
            name = name,
            colors = IconButtonDefaults.iconButtonColors()
        )
    }
}


/** Banner height used by the wide onboarding identity column. */
fun wideBannerHeight(maxWidth: Dp, compactHeight: Boolean): Dp =
    if (compactHeight) 176.dp else (maxWidth * 0.28f).coerceIn(176.dp, 320.dp)