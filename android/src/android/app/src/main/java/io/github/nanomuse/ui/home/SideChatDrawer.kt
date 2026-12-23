package io.github.nanomuse.ui.home

import io.github.nanomuse.ui.icons.NmIcons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openminis.app.R
import com.openminis.app.data.db.ChatSessionEntity
import com.openminis.app.data.repository.ChatRepository
import com.openminis.app.ui.theme.ChatColors
import io.github.nanomuse.cloud.NanoMuseCloud
import io.github.nanomuse.hub.DeviceConversations
import io.github.nanomuse.hub.Hub
import io.github.nanomuse.hub.HubStatus
import io.github.nanomuse.ui.cloud.deviceConversationColor
import io.github.nanomuse.ui.cloud.deviceConversationLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.DateFormat
import java.util.Date

/**
 * Muse's chats drawer: the agent's name, the "main chat" row, then side chats by topic, with
 * search, settings and "new" along the bottom. The archive glyph beside the section title opens
 * the full OpenMinis session list (folders, groups, search, bulk actions) — nothing upstream is
 * lost, it just moved one tap away.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SideChatDrawer(
    agentName: String,
    chatRepository: ChatRepository,
    mainSessionId: String?,
    currentSessionId: String?,
    currentDeviceChatId: String? = null,
    onOpenMain: () -> Unit,
    onOpenSession: (String) -> Unit,
    onOpenDeviceChat: (String) -> Unit = {},
    onNewChat: () -> Unit,
    onAllChats: () -> Unit = {},
    onSettings: () -> Unit,
    onSetMain: (String) -> Unit,
    onDeleteSession: ((String) -> Unit)? = null,
    onDeleteAllSideChats: ((List<String>) -> Unit)? = null,
    onSystemFiles: (() -> Unit)? = null,
    onDevices: (() -> Unit)? = null,
    onCoding: (() -> Unit)? = null,
    // nanoMuse: the five destinations the bottom capsule carries, listed in the panel too.
    selectedTab: HomeTab = HomeTab.CHAT,
    onOpenTab: (HomeTab) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    var renameTarget by remember { mutableStateOf<ChatSessionEntity?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<ChatSessionEntity?>(null) }
    var deleteAllConfirm by remember { mutableStateOf(false) }
    val sessions by chatRepository.observeSessions().collectAsState(initial = emptyList())
    // nanoMuse: the account's other devices, for the row under the main chat
    val hubStatus by Hub.status.collectAsState()
    val hubDevices by Hub.devices.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    var query by remember { mutableStateOf("") }
    val accountId = NanoMuseCloud.account(context)?.accountId?.takeIf { it.isNotBlank() }
    var deviceChats by remember(accountId) { mutableStateOf(emptyList<JSONObject>()) }
    LaunchedEffect(accountId, currentDeviceChatId) {
        deviceChats = if (accountId == null) emptyList() else runCatching {
            withContext(Dispatchers.IO) { DeviceConversations.open(context, accountId).list() }
        }.getOrDefault(emptyList())
    }
    val drawerScope = rememberCoroutineScope()
    val visibleDeviceChats = remember(deviceChats, hubDevices, query, currentDeviceChatId) {
        deviceChats.filter { row ->
            val id = row.optString("id")
            val hasTurnsOrDraft = DeviceConversations.turns(row).isNotEmpty() || row.optString("draft").isNotBlank()
            if (!hasTurnsOrDraft && id != currentDeviceChatId) return@filter false
            val target = hubDevices.find { it.id == row.optString("device") }
            query.isBlank() || (target?.name ?: row.optString("name")).contains(query, ignoreCase = true)
        }
    }
    val othersOnline = remember(hubDevices) { hubDevices.count { it.online && it.kind != "web" && it.id != Hub.deviceId(context) } }
    // nanoMuse: computers whose runtime can show and steer coding agents (Cursor, Codex, Claude Code)
    val codingComputers = remember(hubDevices) {
        hubDevices.count { it.online && it.actions.contains("coding.sessions") && it.id != Hub.deviceId(context) }
    }
    val trackedGoals by remember(context) { io.github.nanomuse.goals.GoalStore.get(context).goals }.collectAsState()
    val goalSessionIds = remember(trackedGoals) { trackedGoals.mapNotNull { it.sessionId }.toSet() }
    // nanoMuse: a chat from another device of the account is the same chat here (contract C8) — no
    // badge per chat; the turns written elsewhere carry "From Pixel 8" in the bubble instead
    val sideChats = remember(sessions, mainSessionId, query) {
        sessions
            .filter { it.id != mainSessionId }
            .filter { query.isBlank() || (it.title ?: "").contains(query, ignoreCase = true) }
            .sortedWith(compareByDescending<ChatSessionEntity> { it.pinnedAt ?: 0L }.thenByDescending { it.updatedAt })
    }
    // #959: bulk "Delete all side chats" must never wipe tracked goal sessions.
    val deletableSideChatIds = remember(sideChats, goalSessionIds) {
        sideChats.map { it.id }.filterNot { it in goalSessionIds }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatColors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // nanoMuse: Muse's drawer voice: the agent name big and plain, rows in
        // quiet pills, everything monochrome.
        val nmDark = ChatColors.isDark
        val nmRowSelected = if (nmDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.06f)
        val nmInk = ChatColors.primaryText
        val nmMuted = ChatColors.secondaryText
        Text(
            text = agentName,
            fontFamily = io.github.nanomuse.ui.muse.NmType.forText(agentName),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = nmInk,
            modifier = Modifier.padding(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 18.dp),
        )

        val mainSelected = currentSessionId == null || currentSessionId == mainSessionId

        // nanoMuse: Devices — the account's other Muses, one tap away like a chat (docs/every-device.md)
        if (onDevices != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onDevices)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
            ) {
                Icon(NmIcons.Devices, contentDescription = null, modifier = Modifier.size(26.dp), tint = nmInk)
                Spacer(Modifier.size(14.dp))
                Text(
                    text = stringResource(R.string.nm_devices_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = nmInk,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = when {
                        hubStatus != HubStatus.CONNECTED -> stringResource(hubStatus.label)
                        othersOnline == 0 -> stringResource(R.string.nm_hub_service_alone_short)
                        else -> pluralStringResource(R.plurals.nm_hub_service_devices, othersOnline, othersOnline)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    color = nmMuted,
                )
            }
        }

        // nanoMuse: Coding — the coding agents on the account's computers, shown once one is online
        if (onCoding != null && codingComputers > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onCoding)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
            ) {
                Icon(NmIcons.Terminal, contentDescription = null, modifier = Modifier.size(26.dp), tint = nmInk)
                Spacer(Modifier.size(14.dp))
                Text(
                    text = stringResource(R.string.nm_coding_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = nmInk,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = codingComputers.toString(),
                    fontSize = 13.sp,
                    color = nmMuted,
                )
            }
        }

        if (visibleDeviceChats.isNotEmpty()) {
            Text(
                text = stringResource(R.string.nm_device_chats).uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = nmMuted,
                modifier = Modifier.padding(start = 26.dp, end = 12.dp, top = 14.dp, bottom = 4.dp),
            )
            Column(Modifier.heightIn(max = 200.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                visibleDeviceChats.forEach { row ->
                    val id = row.getString("id")
                    val deviceId = row.getString("device")
                    val target = hubDevices.find { it.id == deviceId }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 1.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (id == currentDeviceChatId) nmRowSelected else Color.Transparent)
                            .clickable { onOpenDeviceChat(id) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = if ((target?.kind ?: row.optString("kind")) == "phone") {
                                NmIcons.Smartphone
                            } else {
                                NmIcons.Computer
                            },
                            contentDescription = null,
                            tint = deviceConversationColor(deviceId),
                            modifier = Modifier.padding(end = 10.dp).size(18.dp),
                        )
                        val firstSnippet = DeviceConversations.turns(row).firstOrNull()?.optString("text")?.trim()?.take(40).orEmpty()
                        val statusLabel = stringResource(hubStatus.peerLabel(target?.online == true))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${target?.name ?: row.getString("name")} · ${deviceId.takeLast(6)}",
                                fontSize = 14.sp,
                                color = deviceConversationColor(deviceId),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (firstSnippet.isNotEmpty()) "$statusLabel · $firstSnippet" else statusLabel,
                                fontSize = 12.sp,
                                color = nmMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (accountId != null) {
                            IconButton(
                                onClick = {
                                    drawerScope.launch {
                                        runCatching {
                                            withContext(Dispatchers.IO) {
                                                DeviceConversations.open(context, accountId).delete(id)
                                            }
                                            deviceChats = deviceChats.filterNot { it.optString("id") == id }
                                        }
                                    }
                                },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = stringResource(R.string.common_delete),
                                    tint = nmMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // nanoMuse: his brief — Muse's TABS live in the panel too: the same five
        // destinations the bottom capsule carries, same order, same glyphs, so the
        // drawer reaches them as well. The one you are on keeps a rounded highlight.
        // The capsule itself is untouched.
        Spacer(Modifier.height(6.dp))
        NmDrawerRow(
            label = stringResource(R.string.nm_drawer_main_chat),
            // Muse's main chat is a filled speech bubble, not a house.
            icon = NmChatBubbleFilled,
            selected = selectedTab == HomeTab.CHAT && mainSelected,
            muted = nmMuted,
            ink = nmInk,
            onClick = onOpenMain,
            trailing = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    io.github.nanomuse.ui.chat.ChatRunningIndicator(mainSessionId, nmMuted)
                    io.github.nanomuse.ui.chat.UnreadReplyDot(mainSessionId)
                }
            },
        )
        HomeTab.entries.filter { it != HomeTab.CHAT }.forEach { entry ->
            NmDrawerRow(
                label = stringResource(entry.label),
                icon = entry.icon,
                selected = selectedTab == entry,
                muted = nmMuted,
                ink = nmInk,
                onClick = { onOpenTab(entry) },
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 26.dp, end = 12.dp, top = 14.dp, bottom = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.nm_drawer_side_chats).uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = nmMuted,
                modifier = Modifier.weight(1f),
            )
            if (deletableSideChatIds.size >= 2 && query.isBlank()) {
                Text(
                    text = stringResource(R.string.nm_drawer_delete_all_side),
                    fontSize = 12.sp,
                    color = nmMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { deleteAllConfirm = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        if (sideChats.isEmpty() && visibleDeviceChats.isEmpty()) {
            // nanoMuse: his brief — no explainer block. One quiet grey line, the
            // way Muse says "Will appear here if you start one."
            Text(
                text = stringResource(R.string.nm_drawer_empty_body),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = nmMuted,
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .padding(start = 26.dp, end = 26.dp, top = 6.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp)) {
                items(sideChats, key = { it.id }) { session ->
                    SideChatRow(
                        session = session,
                        selected = session.id == currentSessionId,
                        selectedFill = nmRowSelected,
                        ink = nmInk,
                        muted = nmMuted,
                        onClick = { onOpenSession(session.id) },
                        onSetMain = { onSetMain(session.id) },
                        onRename = {
                            renameTarget = session
                            renameText = session.title.orEmpty()
                        },
                        onDelete = { deleteTarget = session },
                    )
                }
            }
        }

        // Bottom strip: settings · search · new, Muse's circular buttons round a search pill.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp, top = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(nmRowSelected)
                    .clickable(onClick = onSettings),
                contentAlignment = Alignment.Center,
            ) {
                Icon(NmIcons.Settings, contentDescription = stringResource(R.string.nm_drawer_settings), tint = nmInk, modifier = Modifier.size(22.dp))
            }
            if (onSystemFiles != null) {
                Spacer(Modifier.size(8.dp))
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(nmRowSelected)
                        .clickable(onClick = onSystemFiles),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(NmIcons.Description, contentDescription = stringResource(R.string.nm_sysfiles_title), tint = nmInk, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.size(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(nmRowSelected)
                    .padding(horizontal = 14.dp),
            ) {
                Icon(NmIcons.Search, contentDescription = null, tint = nmMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            stringResource(R.string.nm_drawer_search),
                            color = nmMuted,
                            fontSize = 15.sp,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = nmInk, fontSize = 15.sp),
                        cursorBrush = SolidColor(nmInk),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(nmRowSelected)
                    .clickable(onClick = onNewChat),
                contentAlignment = Alignment.Center,
            ) {
                Icon(NmIcons.Edit, contentDescription = stringResource(R.string.nm_drawer_new_chat), tint = nmInk, modifier = Modifier.size(22.dp))
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text(stringResource(R.string.nm_chat_menu_rename)) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = renameText.trim()
                        renameTarget = null
                        if (trimmed.isNotEmpty()) {
                            scope.launch(Dispatchers.IO) {
                                chatRepository.updateSessionTitle(target.id, trimmed)
                            }
                        }
                    },
                ) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete)) },
            text = {
                Text(target.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.nm_drawer_untitled))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = target.id
                        deleteTarget = null
                        if (onDeleteSession != null) {
                            onDeleteSession(id)
                        } else {
                            scope.launch(Dispatchers.IO) {
                                chatRepository.deleteSession(id)
                            }
                        }
                    },
                ) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }

    if (deleteAllConfirm) {
        val ids = deletableSideChatIds
        AlertDialog(
            onDismissRequest = { deleteAllConfirm = false },
            title = { Text(stringResource(R.string.nm_drawer_delete_all_side_title)) },
            text = { Text(stringResource(R.string.nm_drawer_delete_all_side_confirm, ids.size)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteAllConfirm = false
                        if (ids.isEmpty()) return@TextButton
                        if (onDeleteAllSideChats != null) {
                            onDeleteAllSideChats(ids)
                        } else {
                            scope.launch(Dispatchers.IO) {
                                for (id in ids) chatRepository.deleteSession(id)
                            }
                        }
                    },
                ) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteAllConfirm = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SideChatRow(
    session: ChatSessionEntity,
    selected: Boolean,
    selectedFill: androidx.compose.ui.graphics.Color,
    ink: androidx.compose.ui.graphics.Color,
    muted: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    onSetMain: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 1.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) selectedFill else Color.Transparent)
                .combinedClickable(onClick = onClick, onLongClick = { menu = true })
                .padding(horizontal = 14.dp, vertical = 11.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = session.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.nm_drawer_untitled),
                    fontSize = 15.sp,
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                io.github.nanomuse.ui.chat.ChatRunningIndicator(session.id, muted)
                io.github.nanomuse.ui.chat.UnreadReplyDot(session.id)
            }
            Spacer(Modifier.size(10.dp))
            Text(
                text = relativeDay(androidx.compose.ui.platform.LocalContext.current, session.updatedAt),
                fontSize = 12.sp,
                color = muted,
            )
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.nm_drawer_set_main)) },
                onClick = { menu = false; onSetMain() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.nm_chat_menu_rename)) },
                leadingIcon = { Icon(NmIcons.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
                onClick = { menu = false; onRename() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) },
                leadingIcon = { Icon(NmIcons.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) },
                onClick = { menu = false; onDelete() },
            )
        }
    }
}

internal fun relativeDay(context: android.content.Context, ms: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - ms
    return when {
        diff < 60_000L -> context.getString(R.string.nm_time_just_now)
        android.text.format.DateUtils.isToday(ms) -> DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(ms))
        diff < 7L * 24 * 3600_000L -> java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault()).format(Date(ms))
        else -> DateFormat.getDateInstance(DateFormat.SHORT).format(Date(ms))
    }
}

/**
 * nanoMuse: one row of the drawer — a thin glyph, a label, an optional count or
 * timestamp at the trailing edge, and a rounded highlight when it is the row you
 * are on. Extracted so the drawer's own look can be rendered and checked without
 * a chat repository behind it.
 */
@Composable
fun NmDrawerRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean = false,
    value: String? = null,
    muted: androidx.compose.ui.graphics.Color = ChatColors.secondaryText,
    ink: androidx.compose.ui.graphics.Color = ChatColors.primaryText,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    val fill = if (selected) {
        if (ChatColors.isDark) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.09f)
        else androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.06f)
    } else androidx.compose.ui.graphics.Color.Transparent
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 1.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(fill)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 15.dp),
    ) {
        // nanoMuse: Muse's drawer glyphs are bigger than the old 24dp and read at the
        // same optical weight as its rows; every row uses this one size.
        Icon(icon, contentDescription = null, modifier = Modifier.size(26.dp), tint = ink)
        Spacer(Modifier.size(16.dp))
        Text(
            text = label,
            fontFamily = io.github.nanomuse.ui.muse.NmType.forText(label),
            fontSize = 17.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium,
            color = ink,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailing != null) {
            trailing()
        } else if (value != null) {
            Text(
                text = value,
                fontFamily = io.github.nanomuse.ui.muse.NmType.forText(value),
                fontSize = 14.sp,
                color = muted,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

/**
 * Muse's main-chat glyph: Material Symbols Rounded `chat_bubble` at FILL 1, the solid bubble.
 * NmIcons carries the outlined one only and that file is generated from the official sources,
 * so the filled variant lives here instead of being hand-added to the generated set.
 */
private val NmChatBubbleFilled: androidx.compose.ui.graphics.vector.ImageVector by lazy {
    androidx.compose.ui.graphics.vector.ImageVector.Builder(
        name = "nm.chat_bubble_filled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 960f,
        viewportHeight = 960f,
    ).apply {
        addGroup(translationX = 0f, translationY = 960f)
        addPath(
            pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(
                "M241.54-260l-80.08 80.07q-17.07 17.08-39.27 7.74Q100-181.54 100-205.85v-581.84" +
                    "Q100-818 121-839q21-21 51.31-21h615.38Q818-860 839-839q21 21 21 51.31v455.38" +
                    "Q860-302 839-281q-21 21-51.31 21H241.54Z",
            ).toNodes(),
            fill = SolidColor(Color.Black),
        )
        clearGroup()
    }.build()
}
