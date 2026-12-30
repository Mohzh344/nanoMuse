package io.github.nanomuse.ui.chat

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.openminis.app.R
import io.github.nanomuse.ui.icons.NmIcons

/** Stable glyphs for the conversation overflow actions; switches show their own state. */
internal enum class NmConversationAction(@StringRes val label: Int, val icon: ImageVector) {
    Protect(R.string.nm_session_protect, NmIcons.Shield),
    Unprotect(R.string.nm_session_unprotect, NmIcons.LockOpen),
    NewChat(R.string.chat_menu_new_chat, NmIcons.Forum),
    Rename(R.string.nm_chat_menu_rename, NmIcons.Edit),
    Model(R.string.nm_chat_menu_model, NmIcons.Tune),
    CompactNow(R.string.nm_chat_menu_compact_now, NmIcons.Compress),
    Clear(R.string.chat_menu_clear_chat, NmIcons.Delete),
    Terminal(R.string.chat_menu_open_terminal, NmIcons.Terminal),
    Browser(R.string.chat_menu_open_browser, NmIcons.Language),
    Files(R.string.chat_menu_browse_chat_files, NmIcons.Description),
    Skills(R.string.session_skills_title, NmIcons.StarOutline),
    Servers(R.string.session_mcps_title, NmIcons.Dns),
    Memory(R.string.session_memory_title, NmIcons.Psychology),
    ReadReplies(R.string.voice_panel_read_replies, NmIcons.RecordVoiceOver),
    TokenUsage(R.string.settings_token_usage, NmIcons.BarChart),
    EnhancedCache(R.string.chat_menu_enhanced_cache, NmIcons.Bolt),
    FastMode(R.string.chat_menu_fast_mode, NmIcons.Bolt),
    AutoCompact(R.string.chat_menu_auto_compact, NmIcons.Compress),
    Customize(R.string.nm_chat_menu_customize, NmIcons.Tune),
}

@Composable
internal fun NmConversationMenuRow(
    action: NmConversationAction,
    onClick: () -> Unit,
    enabled: Boolean = true,
    detail: String? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    DropdownMenuItem(
        enabled = enabled,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp),
        text = {
            Column {
                Text(
                    stringResource(action.label),
                    color = if (action == NmConversationAction.Clear) MaterialTheme.colorScheme.error else LocalContentColor.current,
                )
                if (!detail.isNullOrBlank()) {
                    Text(
                        detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        leadingIcon = {
            val danger = action == NmConversationAction.Clear
            val fill = if (danger) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
            Box(
                Modifier.size(34.dp).background(fill, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    action.icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (danger) MaterialTheme.colorScheme.error else LocalContentColor.current,
                )
            }
        },
        trailingIcon = trailingIcon,
    )
}
