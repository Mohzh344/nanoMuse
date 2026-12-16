package io.github.nanomuse.debug

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.openminis.app.ui.chat.AssistantBlock
import com.openminis.app.ui.chat.ToolBlockStatus
import com.openminis.app.ui.chat.ToolDetailSheet

/**
 * Debug-only: opens the real tool panel with one synthetic screen-run block, so the panel can
 * be photographed in the installed app in both languages without a model or a live run.
 *
 * Nothing here is compiled into a release build — MainActivity only reaches it behind
 * `BuildConfig.DEBUG` and the `nm_debug_panel` intent extra.
 */
@Composable
fun ToolPanelShowcase(mode: String, step: String?, previewPath: String?) {
    val live = mode != "done"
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
    ToolDetailSheet(toolBlocks = listOf(block), initialIndex = 0, onDismiss = {})
}
