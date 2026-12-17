package com.openminis.app.ui.chat

import io.github.nanomuse.ui.icons.NmIcons

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.openminis.app.R
import java.util.Locale

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.ui.graphics.Color

// [T-android-split-chat] Pure tool-label / duration / timestamp formatting
// helpers extracted verbatim from ChatScreen.kt. `internal` so the rest of the
// chat package (still in ChatScreen.kt) can call them across the file boundary.
// No logic change — code moved as-is.

internal val stepTimestampFormatter: java.text.SimpleDateFormat =
    java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US)

internal fun formatStepTimestamp(epochMs: Long): String =
    stepTimestampFormatter.format(java.util.Date(epochMs))

// [T-step-timestamp v2 aa8b1128] Short "elapsed-or-final duration"
// label for the tool detail header. Cross-platform format contract:
//   < 60s   → "3s"
//   < 1h    → "2m30s" (drops the seconds suffix when seconds == 0)
//   ≥ 1h    → "1h12m"
// When `stillRunning` is true the result is suffixed "…" so the
// header reads "12s…" while the tool is in flight.
// Negative / non-positive values clamp to 0.
internal fun formatStepDuration(seconds: Long, stillRunning: Boolean): String {
    val safe = seconds.coerceAtLeast(0L)
    val base = when {
        safe < 60L -> "${safe}s"
        safe < 3600L -> {
            val m = safe / 60L
            val s = safe % 60L
            if (s == 0L) "${m}m" else "${m}m${s}s"
        }
        else -> {
            val h = safe / 3600L
            val m = (safe % 3600L) / 60L
            if (m == 0L) "${h}h" else "${h}h${m}m"
        }
    }
    return if (stillRunning) "$base…" else base
}

// Helper: tool accent color
internal fun toolAccentColor(toolName: String): Color = when (toolName) {
    "shell_execute" -> Color(0xFF34C759)
    "file_read" -> Color(0xFF32ADE6)
    "file_write" -> Color(0xFF015CFB)
    "file_edit" -> Color(0xFFFF9500)
    "browser_use" -> Color(0xFF015CFB)
    "hands_run" -> Color(0xFF34C759)
    "read_image" -> Color(0xFFAF52DE)
    "memory_write", "memory_get" -> Color(0xFFFF2D55)
    "web_search" -> Color(0xFF32ADE6)    // iOS: .cyan for search
    else -> Color(0xFF8E8E93)
}

// Helper: tool icon (iOS: distinct SF Symbols per tool type)
internal fun toolIconFor(toolName: String) = when (toolName) {
    "shell_execute" -> NmIcons.Terminal
    "file_read" -> NmIcons.Description         // iOS: doc.text
    "file_write" -> NmIcons.NoteAdd   // iOS: doc.text.fill (filled variant)
    "file_edit" -> NmIcons.EditNote             // iOS: square.and.pencil
    "browser_use" -> NmIcons.Language            // iOS: globe
    "hands_run" -> NmIcons.Smartphone
    "read_image" -> NmIcons.Image                // iOS: photo
    "memory_write", "memory_get" -> NmIcons.Psychology // iOS: brain.head.profile
    "web_search" -> NmIcons.Search               // iOS: magnifyingglass
    else -> NmIcons.Build
}

// Helper: tool display name for "nanoMuse is using X"
internal fun toolDisplayName(toolName: String): String = when (toolName) {
    "shell_execute" -> "terminal"
    "file_read" -> "file reader"
    "file_write" -> "file writer"
    "file_edit" -> "file editor"
    "browser_use" -> "browser"
    "hands_run" -> "screen"
    "read_image" -> "image viewer"
    "memory_write" -> "memory"
    "memory_get" -> "memory"
    "web_search" -> "search"
    else -> toolName
}

/**
 * Full "nanoMuse is …" label shown in the tool detail sheet's bottom bar.
 * Mirrors iOS ToolLiveSheet.toolTitle so the wording matches per tool.
 */
internal fun toolTitleLabel(toolName: String): String = when (toolName) {
    "shell_execute" -> "nanoMuse is using Shell"
    "file_read" -> "nanoMuse is reading File"
    "file_write" -> "nanoMuse is using Editor"
    "file_edit" -> "nanoMuse is editing File"
    "browser_use" -> "nanoMuse is using Browser"
    "hands_run" -> "nanoMuse is using Screen"
    "read_image" -> "nanoMuse is reading Image"
    "memory_write", "memory_get" -> "nanoMuse is using Memory"
    "web_search" -> "nanoMuse is using Search"
    else -> "nanoMuse is using ${toolDisplayName(toolName)}"
}

// nanoMuse: the same label once the step is over (issue #67 — the sheet's bottom bar
// kept saying "is using" for a step that had finished long ago). Present tense while it
// runs; what happened afterwards.
internal fun toolTitleLabel(toolName: String, status: ToolBlockStatus?): String = when (status) {
    null, ToolBlockStatus.RUNNING, ToolBlockStatus.STREAMING, ToolBlockStatus.PENDING -> toolTitleLabel(toolName)
    ToolBlockStatus.SUCCESS -> when (toolName) {
        "shell_execute" -> "nanoMuse used Shell"
        "file_read" -> "nanoMuse read File"
        "file_write" -> "nanoMuse used Editor"
        "file_edit" -> "nanoMuse edited File"
        "browser_use" -> "nanoMuse used Browser"
        "hands_run" -> "nanoMuse used Screen"
        "read_image" -> "nanoMuse read Image"
        "memory_write", "memory_get" -> "nanoMuse used Memory"
        "web_search" -> "nanoMuse used Search"
        else -> "nanoMuse used ${toolDisplayName(toolName)}"
    }
    ToolBlockStatus.FAILED -> "${toolDisplayName(toolName).replaceFirstChar { it.uppercase() }} failed"
    ToolBlockStatus.CANCELLED -> "${toolDisplayName(toolName).replaceFirstChar { it.uppercase() }} stopped"
    ToolBlockStatus.TIMEOUT -> "${toolDisplayName(toolName).replaceFirstChar { it.uppercase() }} timed out"
}

// Helper: format duration (iOS: < 1s → "0.1s", < 60s → "45s", >= 60s → "2m 10s")
internal fun formatToolDuration(ms: Long): String {
    val seconds = ms / 1000.0
    return when {
        seconds < 1 -> String.format("%.1fs", seconds)
        seconds < 60 -> String.format("%.0fs", seconds)
        else -> {
            val m = (seconds / 60).toInt()
            val s = (seconds % 60).toInt()
            "${m}m ${s}s"
        }
    }
}

// nanoMuse: the same labels, read through resources, so the panel and the transcript chip speak
// the app's language instead of English inside an Arabic UI. Layout already mirrors; this is
// strings only. Unknown tools keep the provider's own title.
private fun toolNounRes(toolName: String): Int? = when (toolName) {
    "shell_execute" -> R.string.nm_tool_name_shell
    "file_read" -> R.string.nm_tool_name_file
    "file_write", "file_edit" -> R.string.nm_tool_name_editor
    "browser_use" -> R.string.nm_tool_name_browser
    "hands_run" -> R.string.nm_tool_name_screen
    "read_image" -> R.string.nm_tool_name_image
    "memory_write", "memory_get" -> R.string.nm_tool_name_memory
    "web_search" -> R.string.nm_tool_name_search
    else -> null
}

@Composable
internal fun toolTitleText(toolName: String, status: ToolBlockStatus?, fallback: String): String {
    val nounRes = toolNounRes(toolName) ?: return fallback
    val noun = stringResource(nounRes)
    return when (status) {
        null, ToolBlockStatus.RUNNING, ToolBlockStatus.STREAMING, ToolBlockStatus.PENDING ->
            stringResource(R.string.nm_tool_title_using, noun)
        ToolBlockStatus.SUCCESS -> stringResource(R.string.nm_tool_title_used, noun)
        ToolBlockStatus.FAILED -> stringResource(R.string.nm_tool_title_failed, noun)
        ToolBlockStatus.CANCELLED -> stringResource(R.string.nm_tool_title_stopped, noun)
        ToolBlockStatus.TIMEOUT -> stringResource(R.string.nm_tool_title_timed_out, noun)
    }
}

@Composable
internal fun toolDurationText(ms: Long): String {
    val seconds = ms / 1000.0
    return if (seconds < 60) {
        val pattern = if (seconds < 1) "%.1f" else "%.0f"
        stringResource(R.string.nm_tool_duration_seconds, String.format(Locale.getDefault(), pattern, seconds))
    } else {
        stringResource(
            R.string.nm_tool_duration_minutes,
            (seconds / 60).toInt().toString(),
            (seconds % 60).toInt().toString(),
        )
    }
}
