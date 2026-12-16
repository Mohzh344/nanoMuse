package io.github.nanomuse.ui.home

import io.github.nanomuse.ui.icons.NmIcons

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.automirrored.filled.Feed
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.automirrored.outlined.Feed
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.ui.graphics.vector.ImageVector
import com.openminis.app.R

/**
 * The bottom bar, in Muse's order: chat, feed, ideas, goals, library. Icons are outlined at rest
 * and filled when selected, no labels — the bar reads as glyphs, the way Muse draws it.
 */
enum class HomeTab(
    @StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    CHAT(R.string.nm_tab_chat, NmIcons.ChatBubbleOutline, NmIcons.ChatBubble),
    FEED(R.string.nm_tab_feed, NmIcons.Feed, NmIcons.Feed),
    IDEAS(R.string.nm_tab_ideas, NmIcons.Lightbulb, NmIcons.Lightbulb),
    GOALS(R.string.nm_tab_goals, NmIcons.CheckBox, NmIcons.CheckBox),
    LIBRARY(R.string.nm_tab_library, NmIcons.Category, NmIcons.Category),
}
