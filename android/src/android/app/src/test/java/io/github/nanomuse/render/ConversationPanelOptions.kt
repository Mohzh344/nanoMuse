package io.github.nanomuse.render

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.openminis.app.ui.components.MinisMenuDivider
import com.openminis.app.ui.settings.SettingsSwitch
import io.github.nanomuse.ui.chat.NmConversationAction
import io.github.nanomuse.ui.chat.NmConversationAction.*
import io.github.nanomuse.ui.home.MuseTones

internal val panelGroups = listOf(
    listOf(Protect, NewChat, Rename, Model),
    listOf(Clear),
    listOf(Terminal, Browser, Files),
    listOf(Skills, Servers, Memory, ReadReplies),
    listOf(TokenUsage, AutoCompact),
)

internal enum class PanelLayout { Capsules, IconChips, Grid }

/** Design studies only. Labels, glyphs and switch styling come from the actual menu. */
@Composable
internal fun ConversationPanelOption(layout: PanelLayout) {
    Box(Modifier.fillMaxSize().background(MuseTones.canvas).padding(12.dp), contentAlignment = Alignment.Center) {
        val shape = RoundedCornerShape(24.dp)
        val panelWidth = Modifier.widthIn(max = 300.dp).fillMaxWidth()
        if (layout == PanelLayout.Capsules) {
            Column(panelWidth, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                panelGroups.forEach { group ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        group.forEach { action ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = CircleShape,
                                color = MuseTones.surface,
                                shadowElevation = 3.dp,
                                border = BorderStroke(0.5.dp, MuseTones.hairline),
                            ) { LinearOption(action, chip = false) }
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = panelWidth.shadow(16.dp, shape),
                shape = shape,
                color = MuseTones.surface,
                border = BorderStroke(0.5.dp, MuseTones.hairline),
            ) {
                Column(Modifier.padding(vertical = 6.dp)) {
                    panelGroups.forEachIndexed { index, group ->
                        if (index > 0) MinisMenuDivider()
                        if (layout == PanelLayout.IconChips) {
                            group.forEach { LinearOption(it, chip = true) }
                        } else {
                            Column(Modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                group.chunked(2).forEach { pair ->
                                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        pair.forEach { Tile(it, Modifier.weight(1f).fillMaxHeight()) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinearOption(action: NmConversationAction, chip: Boolean) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (chip) 48.dp else 44.dp).padding(horizontal = 14.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (chip) {
            val fill = if (action == Clear) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
            Box(Modifier.size(34.dp).background(fill, CircleShape), contentAlignment = Alignment.Center) { Glyph(action) }
        } else {
            Toggle(action)
        }
        Label(action, Modifier.weight(1f), centered = false)
        if (chip) Toggle(action) else Glyph(action)
    }
}

@Composable
private fun Tile(action: NmConversationAction, modifier: Modifier = Modifier) {
    val background = if (action == Clear) MaterialTheme.colorScheme.error.copy(alpha = 0.07f)
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.045f)
    Column(
        modifier.heightIn(min = 67.dp).background(background, RoundedCornerShape(12.dp)).padding(horizontal = 5.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Glyph(action)
        Label(action, Modifier.fillMaxWidth(), centered = true)
        Toggle(action)
    }
}

@Composable
private fun Label(action: NmConversationAction, modifier: Modifier, centered: Boolean) {
    Column(modifier, horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
        Text(
            stringResource(action.label),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            color = if (action == Clear) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
        if (action == Model) Text(
            "Qwen 3.5",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun Glyph(action: NmConversationAction) {
    Icon(
        action.icon, contentDescription = null,
        modifier = Modifier.size(24.dp),
        tint = if (action == Clear) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Toggle(action: NmConversationAction) {
    if (action == ReadReplies || action == AutoCompact) {
        SettingsSwitch(checked = action == AutoCompact, onCheckedChange = {})
    }
}
