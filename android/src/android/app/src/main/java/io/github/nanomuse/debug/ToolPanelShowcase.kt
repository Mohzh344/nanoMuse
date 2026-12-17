package io.github.nanomuse.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.openminis.app.ui.chat.AssistantBlock
import com.openminis.app.ui.chat.ChatMessage
import com.openminis.app.ui.chat.FlatChatItem
import com.openminis.app.ui.chat.ToolBlockStatus
import com.openminis.app.ui.chat.ToolCallPill
import com.openminis.app.ui.chat.ToolDetailSheet
import com.openminis.app.ui.chat.buildFlatChatItems
import com.openminis.app.ui.theme.ChatColors

/**
 * Debug-only: opens the real tool panel with one synthetic screen-run block, so the panel can
 * be photographed in the installed app in both languages without a model or a live run.
 *
 * Modes: `live` / `done` open the sheet itself; `chat` renders the transcript's chip and opens
 * the sheet when it is tapped; `steps-off` runs the shipping row builder with the steps switch
 * off, which is where the chip has to survive for the panel to stay reachable.
 *
 * Nothing here is compiled into a release build — MainActivity only reaches it behind
 * `BuildConfig.DEBUG` and the `nm_debug_panel` intent extra.
 */
@Composable
fun ToolPanelShowcase(mode: String, step: String?, previewPath: String?) {
    val live = mode == "live"
    val block = remember(mode, step, previewPath) {
        AssistantBlock(
            id = "capture-hands-run",
            kind = "tool_use",
            toolName = "hands_run",
            toolArgs = "{}",
            toolStatus = if (live) ToolBlockStatus.RUNNING else ToolBlockStatus.SUCCESS,
            toolTitle = "nanoMuse is using Screen",
            durationMs = if (live) 0L else 23_000L,
            startTimeMs = System.currentTimeMillis() - 41_000L,
            imageFilePath = previewPath,
            handsProgress = step,
        )
    }

    if (mode == "chat" || mode == "steps-off") {
        // The shipped entry points, exercised for real: the transcript's chip, the same
        // id-selection the chat uses, and the same sheet. Only the block's data is synthetic.
        val pills: List<AssistantBlock> = remember(mode, block) {
            if (mode == "steps-off") {
                buildFlatChatItems(
                    listOf(
                        ChatMessage(
                            id = "capture-message",
                            role = "assistant",
                            content = "",
                            toolBlocks = listOf(block),
                        ),
                    ),
                    showSteps = false,
                ).filterIsInstance<FlatChatItem.AssistantToolUse>().map { it.block }
            } else {
                listOf(block)
            }
        }
        var openId by remember { mutableStateOf<String?>(null) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ChatColors.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            pills.forEach { pill ->
                ToolCallPill(
                    block = pill,
                    allToolBlocks = pills,
                    onOpenDetail = { openId = it },
                )
            }
        }
        if (openId != null) {
            ToolDetailSheet(toolBlocks = listOf(block), initialIndex = 0, onDismiss = { openId = null })
        }
        return
    }

    ToolDetailSheet(toolBlocks = listOf(block), initialIndex = 0, onDismiss = {})
}
