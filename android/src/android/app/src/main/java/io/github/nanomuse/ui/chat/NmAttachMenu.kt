package io.github.nanomuse.ui.chat

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.nanomuse.ui.home.MuseTones
import io.github.nanomuse.ui.muse.NmType

/** One row of the composer's plus menu. */
data class NmAttachItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * nanoMuse: the composer's plus menu, in the same shape as the long-press
 * message menu — one large-radius capsule card floating above the composer,
 * thin icons from the app's single set, tall rows with room to breathe, and the
 * icon on the leading edge so it mirrors in Arabic without special cases.
 */
/**
 * The card itself, without the popup, so its shape can be rendered and checked
 * off-device.
 */
@Composable
fun NmAttachMenuCard(
    items: List<NmAttachItem>,
    onPick: (NmAttachItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(min = 188.dp, max = 232.dp)
            .shadow(18.dp, RoundedCornerShape(22.dp), clip = false)
            .clip(RoundedCornerShape(22.dp))
            .background(MuseTones.surface)
            .border(0.75.dp, MuseTones.hairline, RoundedCornerShape(22.dp))
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPick(item) }
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = item.label,
                    fontFamily = NmType.forText(item.label),
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun NmAttachMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    items: List<NmAttachItem>,
) {
    if (!expanded) return
    // Muse opens this from the plus button: a quick scale and fade, no spring.
    var shown by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { shown = true }
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(120, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "nm-attach-menu",
    )
    Popup(
        alignment = Alignment.BottomStart,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        NmAttachMenuCard(
            items = items,
            onPick = { item ->
                onDismiss()
                item.onClick()
            },
            modifier = Modifier
                .graphicsLayer {
                    alpha = progress
                    val sc = 0.9f + 0.1f * progress
                    scaleX = sc
                    scaleY = sc
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 1f)
                }
                .padding(start = 12.dp, bottom = 8.dp),
        )
    }
}
