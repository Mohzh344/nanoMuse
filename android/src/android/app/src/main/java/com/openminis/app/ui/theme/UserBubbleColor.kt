package com.openminis.app.ui.theme

import io.github.nanomuse.ui.icons.NmIcons

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.openminis.app.R
import com.openminis.app.ui.settings.getAppearancePrefs
import io.github.nanomuse.ui.home.MuseTones

/**
 * nanoMuse: the colour of the bubble around the message he sent.
 *
 * Stored as an ARGB int in the appearance preferences, `0` meaning "the theme's
 * own colour" so an untouched install keeps Muse's black-on-white / white-on-black
 * pair. [override] is a snapshot state so picking a colour repaints the chat
 * without a restart: MinisTheme reads it, and [set] writes it.
 */
object UserBubbleColor {
    const val KEY = "nm.user_bubble_color"

    val override = mutableStateOf<Color?>(null)
    private var initialized = false

    fun read(context: Context): Color? {
        val v = getAppearancePrefs(context).getInt(KEY, 0)
        return if (v == 0) null else Color(v)
    }

    /** Call once from the theme so the stored choice is live from the first frame. */
    fun init(context: Context) {
        if (initialized) return
        override.value = read(context)
        initialized = true
    }

    fun set(context: Context, color: Color?) {
        getAppearancePrefs(context).edit()
            .putInt(KEY, color?.toArgb() ?: 0)
            .apply()
        override.value = color
    }

    /**
     * Ink that stays readable on [fill]: black on a light bubble, white on a
     * dark one, with the 0.5 luminance pivot the WCAG contrast maths puts at
     * the crossover for a 4.5:1 ratio on both sides.
     */
    fun inkOn(fill: Color): Color =
        if (fill.luminance() > 0.5f) Color(0xFF0A0A0A) else Color(0xFFFFFFFF)

    /** The swatches offered in the picker: Muse's own pair plus a range of hues. */
    val presets: List<Color> = listOf(
        Color(0xFF0A84FF), // iOS blue
        Color(0xFF2F6BFF), // deep blue
        Color(0xFF6E5BE8), // indigo
        Color(0xFFB44BE0), // purple
        Color(0xFFE0479B), // pink
        Color(0xFFE04B4B), // red
        Color(0xFFE2762E), // orange
        Color(0xFFD9A227), // amber
        Color(0xFF3BA55D), // green
        Color(0xFF2AA6A0), // teal
        Color(0xFF5B6470), // graphite
        Color(0xFF1C1C1E), // near-black
    )
}

/**
 * The picker: a grid of swatches, a hue slider for anything not in the grid,
 * and the live bubble it will produce. Muse's sheet chrome, so it matches the
 * rest of the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserBubbleColorSheet(onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val current = UserBubbleColor.override.value
    var hue by remember { mutableStateOf(current?.let { hsvHueOf(it) } ?: 0.58f) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MuseTones.canvas,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text(
                text = stringResource(R.string.nm_bubble_color_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            Text(
                text = stringResource(R.string.nm_bubble_color_sub),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            // The live preview: exactly the pill the chat draws.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(current ?: MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = stringResource(R.string.nm_bubble_color_preview),
                        style = MaterialTheme.typography.bodyMedium,
                        color = UserBubbleColor.inkOn(current ?: MaterialTheme.colorScheme.primary),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            // Swatches, five to a row, 44dp targets.
            val rows = UserBubbleColor.presets.chunked(5)
            for (row in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    for (c in row) {
                        val selected = current != null && current.value == c.value
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selected) 2.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape,
                                )
                                .clickable { UserBubbleColor.set(context, c) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    NmIcons.Check,
                                    contentDescription = null,
                                    tint = UserBubbleColor.inkOn(c),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Anything else: a hue slider over the spectrum.
            Text(
                text = stringResource(R.string.nm_bubble_color_custom),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
            )
            Slider(
                value = hue,
                onValueChange = {
                    hue = it
                    UserBubbleColor.set(context, Color.hsv(it * 360f, 0.72f, 0.92f))
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.hsv(hue * 360f, 0.72f, 0.92f),
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth().background(
                    brush = Brush.horizontalGradient(
                        (0..12).map { i -> Color.hsv(i * 30f, 0.72f, 0.92f) },
                    ),
                    shape = RoundedCornerShape(999.dp),
                ).height(36.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { UserBubbleColor.set(context, null); onDismiss() }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.nm_bubble_color_default),
                    style = MaterialTheme.typography.labelLarge,
                    color = MuseTones.action,
                )
            }
        }
    }
}

/** Hue of a colour in 0..1, for seeding the slider. */
private fun hsvHueOf(c: Color): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.argb(255, (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt()),
        hsv,
    )
    return hsv[0] / 360f
}
