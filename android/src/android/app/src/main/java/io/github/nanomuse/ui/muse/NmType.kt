package io.github.nanomuse.ui.muse

import androidx.compose.ui.text.font.FontFamily
import com.openminis.app.ui.theme.NmFonts

/**
 * nanoMuse: the one place Muse's chrome asks "which face does this string
 * want". A thin alias over [NmFonts] so the UI layer reads as its own design
 * vocabulary instead of reaching into the theme package at every call site.
 */
object NmType {
    val latin: FontFamily = NmFonts.Inter
    val arabic: FontFamily = NmFonts.Arabic

    fun forText(text: CharSequence?): FontFamily = NmFonts.forText(text)
}
