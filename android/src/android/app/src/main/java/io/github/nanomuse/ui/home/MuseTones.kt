package io.github.nanomuse.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.openminis.app.ui.theme.ChatColors

/**
 * The few neutrals Muse's pages are built from. OpenMinis' Material scheme uses iOS grouped
 * colours (`surface` is the grey page, `surfaceVariant` the white card), which is the opposite
 * of what a Muse page needs, so the shell names its own.
 */
object MuseTones {
    private val dark: Boolean
        @Composable @ReadOnlyComposable get() = ChatColors.background.luminance() < 0.5f

    /** True in the dark theme (the chat palette's, which follows the in-app override). */
    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = dark

    /**
     * nanoMuse: the AMOLED option — true black page, cards lifted just enough to
     * sit above it. Everything below reads through this, so the whole app follows.
     */
    private val amoled: Boolean
        @Composable @ReadOnlyComposable get() = dark && com.openminis.app.ui.theme.NmAmoled.enabled.value

    /**
     * Cards, pills, round buttons, sheets, the drawer. Sampled from his Muse
     * reference (card #353638 on a #1F1F1F page); the old #1C1C1E sat on pure
     * black and read as an OLED panel rather than Muse.
     */
    val surface: Color
        @Composable @ReadOnlyComposable get() = if (dark) if (amoled) Color(0xFF141416) else Color(0xFF353638) else Color.White

    /** A selected row, the active segment, the disc under the face. */
    val fill: Color
        @Composable @ReadOnlyComposable get() = if (dark) if (amoled) Color(0xFF232326) else Color(0xFF45464A) else Color(0xFFF1F1F4)

    /** The agent's message bubble and the composer pill (Muse: #E9EAEC on #FCFCFC). */
    val bubble: Color
        @Composable @ReadOnlyComposable get() = if (dark) if (amoled) Color(0xFF1B1B1D) else Color(0xFF2C2D30) else Color(0xFFE9EAEC)

    /** The warm disc under the face (Muse's is a shade warmer than its greys). */
    val disc: Color
        @Composable @ReadOnlyComposable get() = if (dark) if (amoled) Color(0xFF1A1A1C) else Color(0xFF3D3E40) else Color(0xFFF1EFEB)

    /** Hairlines and row separators. */
    val hairline: Color
        @Composable @ReadOnlyComposable get() = if (dark) if (amoled) Color(0xFF26262A) else Color(0xFF4A4B4E) else Color(0xFFE5E5EA)

    /**
     * nanoMuse: the Settings title band. On the grey page the band is the page colour, which
     * is what it has always been. On AMOLED the page is true black, so a page-coloured band is
     * invisible as a surface and only its bottom edge shows; the band sits a shade above the
     * page there (#0E0E10, between the page and the #141416 cards) so it reads as a header.
     */
    val band: Color
        @Composable @ReadOnlyComposable get() = if (dark && amoled) Color(0xFF0E0E10) else canvas

    /**
     * nanoMuse: the light a floating disc casts when the page is true black. A dark shadow on a
     * black page is invisible, which left the disc looking half-drawn; this soft halo gives it
     * an edge to float on.
     */
    val discHalo: Color
        @Composable @ReadOnlyComposable get() = if (dark && amoled) Color.White.copy(alpha = 0.10f) else Color.Transparent

    /** The grey canvas a page of white cards sits on (the feed). */
    val canvas: Color
        @Composable @ReadOnlyComposable get() = if (dark) if (amoled) Color(0xFF000000) else Color(0xFF1F1F1F) else Color(0xFFF3F3F5)

    /**
     * Muse's action blue (the "Let's go" button), lifted for the dark theme:
     * #0A66E4 on a #1F1F1F page is 3.2:1, under the 4.5:1 the "View"/"Change"
     * links need at 15sp.
     */
    val action: Color
        @Composable @ReadOnlyComposable get() = if (dark) Color(0xFF4C8DFF) else Color(0xFF0A66E4)

    private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue
}
