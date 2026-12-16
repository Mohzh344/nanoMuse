package io.github.nanomuse.ui.chat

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
@Composable
fun NmAttachMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    items: List<NmAttachItem>,
) {
    if (!expanded) return
    val maxWidth = minOf(280, LocalConfiguration.current.screenWidthDp - 32).dp
    Popup(
        alignment = Alignment.BottomStart,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .padding(start = 12.dp, bottom = 8.dp)
                .widthIn(min = 220.dp, max = maxWidth)
                .shadow(16.dp, RoundedCornerShape(24.dp), clip = false)
                .clip(RoundedCornerShape(24.dp))
                .background(MuseTones.surface)
                .border(0.75.dp, MuseTones.hairline, RoundedCornerShape(24.dp))
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            item.onClick()
                        }
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = item.label,
                        fontFamily = NmType.forText(item.label),
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
