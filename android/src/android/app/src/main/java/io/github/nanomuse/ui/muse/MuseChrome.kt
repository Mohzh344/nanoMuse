package io.github.nanomuse.ui.muse

import androidx.compose.ui.draw.blur
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.drawBehind
import io.github.nanomuse.ui.icons.NmIcons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import io.github.nanomuse.ui.home.MuseTones

/**
 * Muse's page bar: the back glyph on a white disc at the start, the title centred, actions at
 * the end, no elevation or tint. A drop-in for Material's `TopAppBar` — same parameter names,
 * so an upstream screen switches bars by changing one call — which is why `colors`,
 * `scrollBehavior`, `windowInsets` and `expandedHeight` are accepted and not all used.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UNUSED_PARAMETER")
@Composable
fun MuseTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    /** Put the navigation glyph on Muse's white disc; off for a text action such as "Cancel". */
    disc: Boolean = true,
    expandedHeight: Dp = 56.dp,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    /** True once content has scrolled under the bar: a soft shadow and a denser surface fade in. */
    scrolled: Boolean = false,
    /** The scrolling content's haze state, so the disc can frost what passes beneath it. */
    hazeState: HazeState? = null,
    /** The settings scaffold paints its own fade behind this title. */
    transparent: Boolean = false,
) {
    // Muse's bar is flush at rest and lifts the moment content passes under it.
    val lift by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 140),
        label = "nm-bar-lift",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (transparent) Color.Transparent else androidx.compose.ui.graphics.lerp(
                    MuseTones.canvas,
                    MuseTones.surface,
                    lift * 0.75f,
                ),
            )
            .windowInsetsPadding(windowInsets)
            .height(expandedHeight),
    ) {
        // The title first and centred on the whole bar, as Muse centres it on the screen, not
        // between the buttons.
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 64.dp),
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                LocalContentColor provides MaterialTheme.colorScheme.onSurface,
            ) {
                Box(contentAlignment = Alignment.Center) { title() }
            }
        }
        // nanoMuse: a text action (Cancel) still sits in the bar. The back control
        // does NOT live here any more — it is an overlay above the scrolling
        // content (see MuseBackDisc), so rows pass behind it.
        if (navigationIcon != null && !disc) {
            Box(modifier = Modifier.align(Alignment.CenterStart)) {
                navigationIcon()
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
        // nanoMuse: the lift — a short shadow under the bar, only while content
        // is passing beneath it. No blur band, no scrim over the page.
        if (!transparent && lift > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(10.dp)
                    .offset(y = 10.dp)
                    .drawBehind {
                        drawRect(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.30f * lift),
                                1f to Color.Transparent,
                            ),
                        )
                    },
            )
        }
    }
}

/** A circular composited face over a separate unclipped shadow. */
@Composable
fun MuseDisc(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    content: @Composable () -> Unit,
) {
    // nanoMuse: the floating control, done the Material 3 way — a small Surface
    // with tonal elevation and a real cast shadow, lifted off the bar, with a
    // hairline edge and a slightly translucent face so the content beneath reads
    // through it. 44dp: Muse's control is a touch larger than a Material icon
    // button, and 44dp is also the platform's comfortable target.
    // The real thing: the content scrolling under the disc is blurred behind it,
    // then a translucent face and a hairline sit on top.
    // Read the tones here: the haze block is not a composable scope.
    val face = MuseTones.surface
    val hazeModifier: Modifier = if (hazeState != null) {
        Modifier.hazeEffect(state = hazeState) {
            style = HazeStyle(
                // Nearly opaque over the blur: what passes behind is a hint, the
                // arrow stays crisp.
                backgroundColor = face.copy(alpha = 0.92f),
                blurRadius = 18.dp,
                noiseFactor = 0.06f,
                tints = emptyList(),
            )
        }
    } else {
        Modifier
    }
    Box(modifier = modifier.size(44.dp)) {
        // nanoMuse: on the true-black page a dark shadow has nothing to fall on, so the disc
        // gets a soft halo of light instead — the edge it floats on there.
        val halo = MuseTones.discHalo
        if (halo.alpha > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 1.dp)
                    .blur(11.dp, edgeTreatment = androidx.compose.ui.draw.BlurredEdgeTreatment.Unbounded)
                    .background(halo, CircleShape),
            )
        }
        // nanoMuse: a real cast shadow, offset down so it separates the disc from
        // whatever it floats over. A blurred dark disc does the work on API 31+;
        // older devices fall back to a Material shadow.
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 5.dp)
                    .blur(9.dp, edgeTreatment = androidx.compose.ui.draw.BlurredEdgeTreatment.Unbounded)
                    .background(Color.Black.copy(alpha = 0.62f), CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 3.dp)
                    .shadow(10.dp, CircleShape, clip = false, ambientColor = Color.Black.copy(alpha = 0.6f), spotColor = Color.Black.copy(alpha = 0.7f))
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape),
            )
        }
        androidx.compose.material3.Surface(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .then(hazeModifier),
            shape = CircleShape,
            color = face.copy(alpha = 0.92f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 6.dp,
            border = androidx.compose.foundation.BorderStroke(0.75.dp, MuseTones.hairline),
        ) {
            // Put the press indication inside the face's clip, not on the
            // outer layout that also owns the shadow and placement padding.
            Box(
                modifier = Modifier.fillMaxSize().clip(CircleShape)
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    content()
                }
            }
        }
    }
}

/** A white card of rows on Muse's grey canvas. */
@Composable
fun MuseCard(modifier: Modifier = Modifier, inset: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MuseTones.surface,
        // 28dp: Muse's cards are generous capsules, not 16dp iOS cards.
        shape = RoundedCornerShape(28.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = inset),
    ) {
        Column(content = content)
    }
}

/** Muse's settings row: an outlined glyph, the label, a chevron. */
@Composable
fun MuseRow(
    title: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    value: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    chevron: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            // Tall, generously padded rows: his reference rows are ~62dp with
            // the label sitting well clear of the card edge.
            .heightIn(min = 62.dp)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(16.dp))
        }
        // nanoMuse: align to the row's leading edge in either direction, so an
        // English label in an Arabic UI still hugs the right like its Arabic
        // neighbours instead of drifting to the left.
        val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
            androidx.compose.ui.unit.LayoutDirection.Rtl
        Text(
            text = title,
            // The face follows the string: Arabic in IBM Plex Sans Arabic,
            // everything else in Inter.
            fontFamily = io.github.nanomuse.ui.muse.NmType.forText(title),
            fontSize = 17.sp,
            lineHeight = 22.sp,
            color = titleColor,
            textAlign = if (rtl) androidx.compose.ui.text.style.TextAlign.Right
            else androidx.compose.ui.text.style.TextAlign.Left,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            Text(
                text = value,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
            )
        }
        if (trailing != null) trailing()
        if (chevron) {
            Icon(
                imageVector = NmIcons.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** The hairline between two [MuseRow]s, inset past the glyph. */
@Composable
fun MuseRowDivider(inset: Dp = 60.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = inset),
        thickness = 0.6.dp,
        color = MuseTones.hairline,
    )
}

/** The small grey caption Muse sets under a card ("永久删除你的 Muse 数据…"). */
@Composable
fun MuseCaption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = NmType.forText(text),
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 36.dp, vertical = 8.dp),
    )
}

/** The small grey label Muse sets above a card ("聊天主题", "模式"). */
@Composable
fun MuseSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = NmType.forText(text),
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 36.dp, end = 36.dp, top = 20.dp, bottom = 8.dp),
    )
}

/** Vertical rhythm between cards on a Muse page. */
@Composable
fun MuseGap(height: Dp = 12.dp) = Spacer(Modifier.height(height))


/**
 * nanoMuse: the floating back control. It is drawn as an overlay above the
 * scrolling content — never inside the header — so a list physically passes
 * behind it: haze blurs what is underneath, the shadow falls on the page, and a
 * hairline keeps the edge crisp in both directions.
 */
@Composable
fun MuseBackDisc(
    onClick: () -> Unit,
    hazeState: dev.chrisbanes.haze.HazeState? = null,
    modifier: Modifier = Modifier,
) {
    MuseDisc(
        onClick = onClick,
        modifier = modifier,
        hazeState = hazeState,
    ) {
        androidx.compose.material3.Icon(
            imageVector = io.github.nanomuse.ui.icons.NmIcons.ArrowBack,
            contentDescription = androidx.compose.ui.res.stringResource(com.openminis.app.R.string.settings_back),
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
