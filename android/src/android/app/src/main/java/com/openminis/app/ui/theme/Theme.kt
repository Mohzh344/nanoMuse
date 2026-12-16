package com.openminis.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight // nanoMuse
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Accent: iOS blue, desaturated. [T-android-accent-blue-parity]
//
// Was a teal (#2E8B8B / #4DD9D9) that predated iOS settling on blue. The hue
// now comes from iOS Assets.xcassets/AccentColor.colorset (sRGB components
// r0.212 g0.525 b0.933 -> #3686EE light, r0.329 g0.565 b0.894 -> #5490E4 dark),
// but iOS's saturation (84% / 73%) read as glaring on Android's darker
// surfaces, so SATURATION is dialled back ~30% with hue and lightness kept:
//   light  #3686EE  S84% L57%  ->  #528AD2  S59% L57%
//   dark   #5490E4  S73% L61%  ->  #6A94CE  S51% L61%
//
// Lightness is deliberately NOT raised, which is the other way to "lighten".
// It would have softened dark mode further but pushed light-mode contrast on
// white from 3.62 to 2.62 — below WCAG AA's 4.5 for text. Desaturating keeps
// dark mode at 5.93 (passing) and leaves light mode where it was.
//
// Names keep the `Teal` prefix only to avoid churning 90+ call sites; the
// value is the contract, not the name.
private val TealPrimary = Color(0xFF015CFB)
private val TealOnPrimary = Color(0xFFFFFFFF)
private val TealPrimaryContainer = Color(0xFFE5F0FF)
private val TealOnPrimaryContainer = Color(0xFF012F80)
private val TealSecondary = Color(0xFF4F5B6E)
private val TealOnSecondary = Color(0xFFFFFFFF)
private val TealSecondaryContainer = Color(0xFFDCE6F5)
private val TealOnSecondaryContainer = Color(0xFF101C2E)
private val TealTertiary = Color(0xFF46617A)
private val TealOnTertiary = Color(0xFFFFFFFF)
private val TealTertiaryContainer = Color(0xFFCDE5FF)
private val TealOnTertiaryContainer = Color(0xFF001D32)
private val TealBackground = Color(0xFFF2F2F7)
private val TealOnBackground = Color(0xFF1C1C1E)
private val TealSurface = Color(0xFFF2F2F7)
private val TealOnSurface = Color(0xFF1C1C1E)
private val TealSurfaceVariant = Color(0xFFE5E5EA)
private val TealOnSurfaceVariant = Color(0xFF3C3C43)
private val TealOutline = Color(0xFF6E6E73)

private val TealDarkPrimary = Color(0xFF4C8DFF)
private val TealDarkOnPrimary = Color(0xFF0B1B33)
private val TealDarkPrimaryContainer = Color(0xFF1A2B4A)
private val TealDarkOnPrimaryContainer = Color(0xFFE5F0FF)
private val TealDarkSecondary = Color(0xFFB8C6DA)
private val TealDarkOnSecondary = Color(0xFF22304A)
private val TealDarkSecondaryContainer = Color(0xFF334159)
private val TealDarkOnSecondaryContainer = Color(0xFFDCE6F5)
// nanoMuse: Muse's dark page and cards, sampled from his reference screenshots
// (page #1F1F1F, card #353638, secondary text #8B8C8E). The previous pair was
// pure black with #1C1C1E cards, which read as "OLED black", not as Muse.
private val TealDarkBackground = Color(0xFF1F1F1F)
private val TealDarkOnBackground = Color(0xFFFFFFFF)
private val TealDarkSurface = Color(0xFF1F1F1F)
private val TealDarkOnSurface = Color(0xFFFFFFFF)
private val TealDarkSurfaceVariant = Color(0xFF353638)
private val TealDarkOnSurfaceVariant = Color(0xFFA9AAAD)
private val TealDarkOutline = Color(0xFF4A4B4E)

// Neutral grouped-card surfaces (iOS-style system-grouped background).
// Override Material3's tonal `surfaceContainer*` so cards don't pick up the
// teal primary tint.
// Light: page = #F2F2F7 gray, card = white
// Dark:  page = #000, card = #1C1C1E
private val NeutralGroupedBg = Color(0xFFF2F2F7)
private val NeutralGroupedCard = Color(0xFFFFFFFF)
private val NeutralGroupedCardElevated = Color(0xFFF7F7FA)
private val NeutralOutline = Color(0xFFD1D1D6)

// nanoMuse: Muse's canvas/card pair on the dark theme (see the note above).
private val NeutralDarkGroupedBg = Color(0xFF1F1F1F)
private val NeutralDarkGroupedCard = Color(0xFF353638)
private val NeutralDarkGroupedCardElevated = Color(0xFF3D3E40)
private val NeutralDarkOutline = Color(0xFF4A4B4E)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = TealOnPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = TealOnPrimaryContainer,
    secondary = TealSecondary,
    onSecondary = TealOnSecondary,
    secondaryContainer = TealSecondaryContainer,
    onSecondaryContainer = TealOnSecondaryContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    tertiaryContainer = TealTertiaryContainer,
    onTertiaryContainer = TealOnTertiaryContainer,
    background = NeutralGroupedBg,
    onBackground = TealOnBackground,
    surface = NeutralGroupedBg,
    onSurface = TealOnSurface,
    surfaceVariant = NeutralGroupedCard,
    onSurfaceVariant = TealOnSurfaceVariant,
    surfaceContainerLowest = NeutralGroupedBg,
    surfaceContainerLow = NeutralGroupedCard,
    surfaceContainer = NeutralGroupedCard,
    surfaceContainerHigh = NeutralGroupedCardElevated,
    surfaceContainerHighest = NeutralGroupedCardElevated,
    outline = NeutralOutline,
    outlineVariant = NeutralOutline,
)

private val DarkColorScheme = darkColorScheme(
    primary = TealDarkPrimary,
    onPrimary = TealDarkOnPrimary,
    primaryContainer = TealDarkPrimaryContainer,
    onPrimaryContainer = TealDarkOnPrimaryContainer,
    secondary = TealDarkSecondary,
    onSecondary = TealDarkOnSecondary,
    secondaryContainer = TealDarkSecondaryContainer,
    onSecondaryContainer = TealDarkOnSecondaryContainer,
    background = NeutralDarkGroupedBg,
    onBackground = TealDarkOnBackground,
    surface = NeutralDarkGroupedBg,
    onSurface = TealDarkOnSurface,
    surfaceVariant = NeutralDarkGroupedCard,
    onSurfaceVariant = TealDarkOnSurfaceVariant,
    surfaceContainerLowest = NeutralDarkGroupedBg,
    surfaceContainerLow = NeutralDarkGroupedCard,
    surfaceContainer = NeutralDarkGroupedCard,
    surfaceContainerHigh = NeutralDarkGroupedCardElevated,
    surfaceContainerHighest = NeutralDarkGroupedCardElevated,
    outline = NeutralDarkOutline,
    outlineVariant = NeutralDarkOutline,
)

// App-wide FAB accent color (warm beige, matching iOS New Chat button).
// Reads from ChatPalette so it follows the in-app theme override (theme_mode pref),
// not android.isSystemInDarkTheme(), which only tracks the system setting.
@Composable
fun minisFabColor(): Color = LocalChatPalette.current.fabAccent

// App-wide shape system — larger corners for a modern, friendly feel
// DropdownMenu uses extraSmall, Dialog uses extraLarge, BottomSheet uses extraLarge
private val MinisShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),   // DropdownMenu, Tooltip, OutlinedTextField default
    small = RoundedCornerShape(16.dp),        // Chip, TextField
    medium = RoundedCornerShape(24.dp),       // Card, Snackbar
    large = RoundedCornerShape(28.dp),        // NavigationDrawer
    extraLarge = RoundedCornerShape(32.dp),   // Dialog, BottomSheet
)

@Composable
fun MinisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = scaledTypography(fontScale)
    val basePalette = if (darkTheme) DarkChatPalette else LightChatPalette
    // nanoMuse: his own colour for the message he sent, if he picked one. The
    // ink flips to black or white by the fill's luminance so the text stays
    // readable on any hue he chooses (see UserBubbleColor).
    UserBubbleColor.init(androidx.compose.ui.platform.LocalContext.current)
    // nanoMuse: the AMOLED option, live from the first frame.
    NmAmoled.init(androidx.compose.ui.platform.LocalContext.current)
    val amoled = darkTheme && NmAmoled.enabled.value
    val custom = UserBubbleColor.override.value
    val base = if (amoled) {
        basePalette.copy(
            background = androidx.compose.ui.graphics.Color(0xFF000000),
            userBubble = androidx.compose.ui.graphics.Color(0xFF1B1B1D),
            assistantBubble = androidx.compose.ui.graphics.Color(0xFF141416),
            secondaryBg = androidx.compose.ui.graphics.Color(0xFF0E0E10),
            inputBg = androidx.compose.ui.graphics.Color(0xFF141416),
            inputIconBg = androidx.compose.ui.graphics.Color(0xFF1B1B1D),
            toolBg = androidx.compose.ui.graphics.Color(0xFF141416),
            toolCapsuleBg = androidx.compose.ui.graphics.Color(0xFF1B1B1D),
            codeBlockBg = androidx.compose.ui.graphics.Color(0xFF0B0B0C),
            separator = androidx.compose.ui.graphics.Color(0xFF26262A),
            sheetHeaderBg = androidx.compose.ui.graphics.Color(0xFF141416),
        )
    } else {
        basePalette
    }
    val chatPalette = if (custom == null) base else base.copy(
        userBubble = custom,
        onUserBubble = UserBubbleColor.inkOn(custom),
        sendButton = custom,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = MinisShapes,
        typography = typography,
    ) {
        CompositionLocalProvider(
            LocalChatPalette provides chatPalette,
            // Anything that does not pass an explicit style still gets the
            // content-direction rule, so a bare Text cannot fall back to the
            // locale's direction.
            androidx.compose.material3.LocalTextStyle provides
                androidx.compose.material3.LocalTextStyle.current.copy(
                    fontFamily = NmFonts.Inter,
                    textDirection = androidx.compose.ui.text.style.TextDirection.Content,
                ),
            content = content,
        )
    }
}

private fun TextStyle.scale(factor: Float): TextStyle =
    if (factor == 1f) this else copy(fontSize = fontSize * factor)

// nanoMuse: Muse's type, on the system face. Material's scale carries tracking
// (0.1–0.5sp) and small labels (11–12sp) that read as "Android"; Muse sets
// everything at zero tracking, runs body at 16 and its captions at 13, and
// weights titles SemiBold. The face stays the device's default so the app
// matches Muse on the same phone (MiSans, Roboto, …) and Chinese and Latin
// never come from two fonts.
private fun museTypography(): Typography {
    val base = Typography()
    // nanoMuse: two changes over Muse's own scale.
    //  - the face is Inter (bundled, see NmFonts) instead of the device default,
    //    so the app looks the same on a Samsung as on a Pixel and the Latin in a
    //    mixed Arabic sentence keeps its rhythm;
    //  - every style carries TextDirection.Content. That is the bidi fix at the
    //    source: a paragraph's base direction now follows its first strong
    //    character instead of the UI locale, so an Arabic sentence in an
    //    English-language app is laid out RTL and its numbers, brackets and
    //    Latin words keep their places instead of being reordered by LTR rules.
    fun TextStyle.muse(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
        copy(
            fontSize = size.sp,
            lineHeight = line.sp,
            letterSpacing = 0.sp,
            fontWeight = weight,
            fontFamily = NmFonts.Inter,
            textDirection = androidx.compose.ui.text.style.TextDirection.Content,
        )
    return Typography(
        displayLarge = base.displayLarge.muse(56, 64, FontWeight.SemiBold),
        displayMedium = base.displayMedium.muse(44, 52, FontWeight.SemiBold),
        displaySmall = base.displaySmall.muse(36, 44, FontWeight.SemiBold),
        headlineLarge = base.headlineLarge.muse(32, 40, FontWeight.SemiBold),
        headlineMedium = base.headlineMedium.muse(28, 36, FontWeight.SemiBold),
        headlineSmall = base.headlineSmall.muse(24, 32, FontWeight.SemiBold),
        titleLarge = base.titleLarge.muse(22, 28, FontWeight.SemiBold),
        titleMedium = base.titleMedium.muse(17, 22, FontWeight.SemiBold),
        titleSmall = base.titleSmall.muse(15, 20, FontWeight.Medium),
        bodyLarge = base.bodyLarge.muse(16, 24),
        bodyMedium = base.bodyMedium.muse(14, 20),
        bodySmall = base.bodySmall.muse(13, 18),
        labelLarge = base.labelLarge.muse(15, 20, FontWeight.Medium),
        labelMedium = base.labelMedium.muse(13, 18, FontWeight.Medium),
        labelSmall = base.labelSmall.muse(12, 16, FontWeight.Medium),
    )
}

private fun scaledTypography(factor: Float): Typography {
    val base = museTypography() // nanoMuse: was Material's default scale
    return Typography(
        displayLarge = base.displayLarge.scale(factor),
        displayMedium = base.displayMedium.scale(factor),
        displaySmall = base.displaySmall.scale(factor),
        headlineLarge = base.headlineLarge.scale(factor),
        headlineMedium = base.headlineMedium.scale(factor),
        headlineSmall = base.headlineSmall.scale(factor),
        titleLarge = base.titleLarge.scale(factor),
        titleMedium = base.titleMedium.scale(factor),
        titleSmall = base.titleSmall.scale(factor),
        bodyLarge = base.bodyLarge.scale(factor),
        bodyMedium = base.bodyMedium.scale(factor),
        bodySmall = base.bodySmall.scale(factor),
        labelLarge = base.labelLarge.scale(factor),
        labelMedium = base.labelMedium.scale(factor),
        labelSmall = base.labelSmall.scale(factor),
    )
}
