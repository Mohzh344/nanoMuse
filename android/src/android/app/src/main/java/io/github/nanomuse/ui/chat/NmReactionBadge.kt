package io.github.nanomuse.ui.chat

import androidx.compose.foundation.background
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    val emoji = remember(messageId, refresh) { NmReactions.of(context, messageId) } ?: return
    Row(
        modifier = Modifier
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MuseTones.surface)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(emoji, fontSize = 13.sp)
    }
}
