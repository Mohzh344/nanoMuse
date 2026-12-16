package io.github.nanomuse.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nanomuse.ui.home.MuseTones

/**
 * nanoMuse: the reaction a message carries, drawn as a small pill on the
 * message's own side — Muse's shape, and the visible half of the reaction strip
 * in the long-press menu.
 *
 * [refresh] lets the owner force a re-read after the menu writes a new value;
 * the store is a plain preference file, not a flow, so the message list is not
 * observing it.
 */
@Composable
fun NmReactionBadge(messageId: String, refresh: Int = 0) {
    val context = LocalContext.current
    // Reading the store's counter subscribes this badge, so choosing an emoji in
    // the menu draws the capsule at once instead of on the next rebind.
    val stamp = NmReactions.version.intValue + refresh
    val emoji = remember(messageId, stamp) { NmReactions.of(context, messageId) } ?: return
    // nanoMuse: Muse's reaction chip — a small capsule that sits on the bubble's
    // bottom edge rather than under it, on the card tone so it reads as a badge
    // and not as a glyph floating on the page.
    Row(
        modifier = Modifier
            // Half the chip sits on the bubble's bottom edge, the way Muse hangs it.
            .offset(y = (-14).dp)
            .padding(start = 16.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MuseTones.disc)
            .border(0.75.dp, MuseTones.hairline, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 13.sp, lineHeight = 13.sp)
    }
}
