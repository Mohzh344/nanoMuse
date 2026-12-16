package com.openminis.app.ui.theme

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import com.openminis.app.ui.settings.getAppearancePrefs

/**
 * nanoMuse: the AMOLED option. Dark is the default Muse palette (#1F1F1F page,
 * #353638 cards); AMOLED turns the page true black and lifts the cards only as
 * far as they need to sit above it, so the app reads as black rather than grey.
 *
 * The value is a state object, so switching is instant everywhere and survives a
 * restart through the appearance preferences.
 */
object NmAmoled {
    const val KEY = "nm.theme_amoled"

    val enabled = mutableStateOf(false)
    private var initialized = false

    fun read(context: Context): Boolean = getAppearancePrefs(context).getBoolean(KEY, false)

    /** Called from the theme so the stored choice is live from the first frame. */
    fun init(context: Context) {
        if (initialized) return
        enabled.value = read(context)
        initialized = true
    }

    fun set(context: Context, on: Boolean) {
        enabled.value = on
        getAppearancePrefs(context).edit().putBoolean(KEY, on).apply()
    }
}
