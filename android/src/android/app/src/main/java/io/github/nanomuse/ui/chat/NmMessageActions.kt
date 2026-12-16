package io.github.nanomuse.ui.chat

import io.github.nanomuse.ui.icons.NmIcons

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.openminis.app.R
import io.github.nanomuse.ui.home.MuseTones
import io.github.nanomuse.ui.muse.NmType

/**
 * What a long press on a message carries into the menu: the message, where the
 * finger was, and which text position it landed on so "Select" can start from
 * the same word the person pressed.
 */
data class NmMessageTarget(
    val id: String,
    val text: String,
    val pos: com.openminis.app.ui.chat.TextPosition,
    val point: androidx.compose.ui.unit.IntOffset,
)

/**
 * nanoMuse: the menu a long press on a message opens, in Muse's shape — a
 * floating reaction strip over a rounded card of actions, each an outlined
 * glyph and a label.
 *
 * Reply, Copy and Share act on the message text; Select hands the message to
 * the chat's own text selection so he can drag over part of it. The caller
 * appends whatever else its side needs (Retry, Edit, Delete) through [extra].
 */
@Composable
fun NmMessageActions(
    expanded: Boolean,
    onDismiss: () -> Unit,
    messageId: String,
    text: String,
    onReply: () -> Unit,
    onSelect: (() -> Unit)?,
    /** Where the finger was, in window pixels: the menu opens next to it. */
    pressPoint: androidx.compose.ui.unit.IntOffset? = null,
) {
    if (!expanded) return
    val context = LocalContext.current
    // Muse opens and closes this card from the bubble edge: a quick scale and
    // fade, no spring. Closing waits for the fade so the popup is not torn away.
    var shown by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    LaunchedEffect(closing) {
        if (closing) {
            kotlinx.coroutines.delay(110)
            onDismiss()
        }
    }
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (shown && !closing) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = 140,
            easing = androidx.compose.animation.core.FastOutSlowInEasing,
        ),
        label = "nm-message-menu",
    )
    val close: () -> Unit = { closing = true }
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val provider = remember(pressPoint) {
        object : androidx.compose.ui.window.PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: androidx.compose.ui.unit.IntRect,
                windowSize: androidx.compose.ui.unit.IntSize,
                layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                popupContentSize: androidx.compose.ui.unit.IntSize,
            ): androidx.compose.ui.unit.IntOffset {
                val margin = 12
                val p = pressPoint ?: return androidx.compose.ui.unit.IntOffset(
                    (windowSize.width - popupContentSize.width) / 2,
                    (windowSize.height - popupContentSize.height) / 2,
                )
                // Anchor on the pressed point, mirrored in RTL so the card grows
                // toward the inside of the screen rather than off it.
                val x = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) {
                    p.x - popupContentSize.width
                } else {
                    p.x
                }.coerceIn(margin, (windowSize.width - popupContentSize.width - margin).coerceAtLeast(margin))
                var y = p.y - popupContentSize.height - 16
                if (y < margin) y = (p.y + 24).coerceAtMost((windowSize.height - popupContentSize.height - margin).coerceAtLeast(margin))
                return androidx.compose.ui.unit.IntOffset(x, y)
            }
        }
    }
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = close,
        properties = PopupProperties(focusable = true),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.graphicsLayer {
                alpha = progress
                val s = 0.94f + 0.06f * progress
                scaleX = s
                scaleY = s
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(if (rtl) 1f else 0f, 1f)
            },
        ) {
        NmMessageActionsCard(
            messageId = messageId,
            text = text,
            onDismiss = close,
            onReply = onReply,
            onSelect = onSelect,
            onShare = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                runCatching {
                    context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                onDismiss()
            },
            onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("message", text))
                close()
            },
        )
        }
    }
}

/**
 * The menu itself, without the popup: reactions over the action rows. Extracted
 * so the shape can be rendered and inspected off-device.
 */
@Composable
fun NmMessageActionsCard(
    messageId: String,
    text: String,
    onDismiss: () -> Unit,
    onReply: () -> Unit,
    onSelect: (() -> Unit)?,
    onShare: () -> Unit,
    onCopy: () -> Unit,
) {
    val context = LocalContext.current
    var moreEmoji by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(0) }
    val chosen = remember(messageId, tick) { NmReactions.of(context, messageId) }
    run {
        Column(Modifier.padding(12.dp)) {
            // ── Reactions ──────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MuseTones.surface)
                    .border(0.75.dp, MuseTones.hairline, RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val row = if (moreEmoji) NmReactions.more else NmReactions.quick
                for (emoji in row) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            // Muse's pick is a quiet wash behind the glyph, not a filled disc.
                            .background(
                                if (chosen == emoji) {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                                } else {
                                    Color.Transparent
                                },
                            )
                            .clickable {
                                NmReactions.toggle(context, messageId, emoji)
                                tick++
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { moreEmoji = !moreEmoji },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (moreEmoji) "‹" else "+", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))

            // ── Actions ────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .width(230.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MuseTones.surface)
                    .border(0.75.dp, MuseTones.hairline, RoundedCornerShape(24.dp))
                    .padding(vertical = 6.dp),
            ) {
                NmAction(NmIcons.Reply, stringResource(R.string.nm_msg_reply)) { onReply() }
                NmAction(NmIcons.ContentCopy, stringResource(R.string.nm_msg_copy)) { onCopy() }
                if (onSelect != null) {
                    NmAction(NmIcons.SelectAll, stringResource(R.string.nm_msg_select)) { onSelect() }
                }
                NmAction(NmIcons.Share, stringResource(R.string.nm_msg_share)) { onShare() }
            }
        }
    }
}

@Composable
private fun NmAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontFamily = NmType.forText(label),
            fontSize = 17.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * The reactions a message carries, kept in the appearance preferences as
 * `id=emoji;` pairs — no database migration for a decoration, and it survives
 * a restart. [forMessage] is a snapshot read; [toggle] rewrites it.
 */
object NmReactions {
    const val KEY = "nm.message_reactions"
    val quick = listOf("\uD83D\uDC4D", "\u2764\uFE0F", "\uD83D\uDE02", "\uD83D\uDE2E", "\uD83D\uDE22", "\uD83D\uDE4F")
    val more = listOf("\uD83D\uDD25", "\uD83C\uDF89", "\uD83D\uDC4F", "\uD83D\uDC40", "\uD83E\uDD14", "\u2705")

    fun read(context: Context): Map<String, String> {
        val raw = com.openminis.app.ui.settings.getAppearancePrefs(context).getString(KEY, "") ?: ""
        return raw.split(';').mapNotNull { part ->
            val i = part.indexOf('=')
            if (i <= 0) null else part.substring(0, i) to part.substring(i + 1)
        }.toMap()
    }

    fun of(context: Context, id: String): String? = read(context)[id]

    /**
     * nanoMuse: a counter the badges watch. The store is a preference file, not a
     * flow, so without this a message already on screen would not know that a
     * reaction was just written and the capsule would only appear on rebind.
     */
    val version = androidx.compose.runtime.mutableIntStateOf(0)

    fun toggle(context: Context, id: String, emoji: String) {
        val current = read(context).toMutableMap()
        if (current[id] == emoji) current.remove(id) else current[id] = emoji
        val raw = current.entries.joinToString(";") { "${it.key}=${it.value}" }
        com.openminis.app.ui.settings.getAppearancePrefs(context).edit().putString(KEY, raw).apply()
        version.intValue++
    }
}
