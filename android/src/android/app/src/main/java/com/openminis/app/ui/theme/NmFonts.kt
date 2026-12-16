package com.openminis.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.openminis.app.R

/**
 * nanoMuse: the app's two faces, both under the SIL Open Font License 1.1 and
 * both bundled as resources so the app looks the same on every device instead
 * of inheriting whatever the OEM shipped.
 *
 * - [Inter] carries Latin, digits and punctuation. It is the face Linear,
 *   Figma, GitHub and Mozilla use for their product UI: a tall x-height, tight
 *   sidebearings, and a neutral, slightly humanist skeleton that stays legible
 *   at 13sp.
 * - [Arabic] carries Arabic script (IBM Plex Sans Arabic). Inter has no Arabic
 *   glyphs, and the platform fallback is Noto Naskh — a book face whose thick
 *   and thin strokes and short ascenders read as a document, not an app. Plex
 *   Sans Arabic is the sans companion: even stroke weight, open counters, and
 *   a ن/ت/ث tooth height that stays crisp at 13sp on a 411dp screen.
 *
 * Both are picked per string, not per locale: an Arabic sentence in an English
 * UI and an English word inside an Arabic sentence both render in the right
 * face. [forText] does that test, and the type scale in Theme.kt applies it to
 * every style the app uses.
 */
object NmFonts {
    val Inter = FontFamily(
        Font(R.font.nm_inter_regular, FontWeight.Normal),
        Font(R.font.nm_inter_medium, FontWeight.Medium),
        Font(R.font.nm_inter_semibold, FontWeight.SemiBold),
        Font(R.font.nm_inter_bold, FontWeight.Bold),
    )

    val Arabic = FontFamily(
        Font(R.font.nm_arabic_regular, FontWeight.Normal),
        Font(R.font.nm_arabic_medium, FontWeight.Medium),
        Font(R.font.nm_arabic_semibold, FontWeight.SemiBold),
        Font(R.font.nm_arabic_bold, FontWeight.Bold),
    )

    /**
     * True when [text] contains at least one Arabic-script character: the
     * Arabic block, its supplement, and the presentation forms A/B that
     * keyboards and RTL converters emit. Digits and Latin inside an Arabic
     * sentence stay in Inter through the same run, which is what the mixed
     * sentence in the chat bubbles needs.
     */
    fun hasArabic(text: CharSequence?): Boolean {
        if (text.isNullOrEmpty()) return false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c.code in 0x0600..0x06FF || // Arabic
                c.code in 0x0750..0x077F || // Arabic Supplement
                c.code in 0x08A0..0x08FF || // Arabic Extended-A
                c.code in 0xFB50..0xFDFF || // Arabic Presentation Forms-A
                c.code in 0xFE70..0xFEFF    // Arabic Presentation Forms-B
            ) return true
            i++
        }
        return false
    }

    /** The family for a whole string. Empty falls back to [Inter]. */
    fun forText(text: CharSequence?): FontFamily = if (hasArabic(text)) Arabic else Inter

    /**
     * [style] with the family chosen for [text]. Used where a single style is
     * shared by strings in both scripts (rows, captions, list titles).
     */
    fun styleFor(text: CharSequence?, style: TextStyle): TextStyle =
        style.copy(fontFamily = forText(text))
}
