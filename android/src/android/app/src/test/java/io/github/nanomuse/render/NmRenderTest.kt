package io.github.nanomuse.render

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import io.github.nanomuse.ui.chat.NmConversationAction
import io.github.nanomuse.ui.chat.NmConversationMenuRow
import com.openminis.app.ui.components.MinisMenuCard
import com.openminis.app.ui.components.MinisMenuDivider
import com.openminis.app.ui.settings.SettingsSwitch
import io.github.nanomuse.ui.icons.NmIcons
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.hazeSource
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.openminis.app.R
import com.openminis.app.ui.markdown.MarkdownText
import com.openminis.app.ui.theme.ChatColors
import com.openminis.app.ui.theme.MinisTheme
import io.github.nanomuse.ui.home.MuseTones
import io.github.nanomuse.ui.muse.MuseCard
import io.github.nanomuse.ui.muse.MuseRow
import io.github.nanomuse.ui.muse.MuseRowDivider
import io.github.nanomuse.ui.muse.MuseSectionLabel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * nanoMuse: headless renders of the real composables, so a screen can be looked
 * at without a device or an emulator. Robolectric's native graphics draws with
 * the same Skia the phone uses, including real bidi and the bundled fonts, and
 * `captureToImage` hands back the pixels.
 *
 * Run: ./gradlew :app:testDebugUnitTest --tests 'io.github.nanomuse.render.*'
 * Output: PNGs under app/build/reports/render/
 */
@RunWith(RobolectricTestRunner::class)
// A plain Application: MinisApp.onCreate wires the sandbox, the relay and the
// database, none of which a render needs, and it dies in a JVM test on the
// external files dir being absent.
@Config(sdk = [34], application = android.app.Application::class)
class NmRenderTest {

    // An Activity rule, not a bare compose rule: the picture is taken by drawing
    // the activity's decor view into a bitmap, which is the one capture path that
    // works under Robolectric (Compose's own captureToImage waits for a hardware
    // redraw that never happens in a JVM test).
    @get:Rule
    val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    // Absolute on purpose: a relative File resolves through
    // System.getProperty("user.dir"), and inside the Robolectric sandbox that
    // property can be absent, which surfaces as a bare NullPointerException in
    // java.io.File before any pixel is drawn.
    private val outDir = File(System.getenv("NM_RENDER_OUT") ?: "/tmp/nm-render").apply { mkdirs() }

    private fun localized(language: String) =
        RuntimeEnvironment.getApplication().let { base ->
            val config = Configuration(base.resources.configuration)
            config.setLocale(Locale(language))
            base.createConfigurationContext(config)
        }

    private fun shot(name: String, lang: String, rtl: Boolean, content: @Composable () -> Unit) {
        val localizedContext = localized(lang)
        compose.setContent {
            MinisTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                    androidx.compose.ui.platform.LocalContext provides localizedContext,
                ) {
                    Box(Modifier.fillMaxSize().background(MuseTones.canvas)) { content() }
                }
            }
        }
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1),
            view.height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        view.draw(android.graphics.Canvas(bitmap))
        FileOutputStream(File(outDir, "$name.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Composable
    private fun SettingsPage(strings: android.content.Context) {
        com.openminis.app.ui.settings.SettingsScreen(
            onBack = {},
            onProvidersClick = {},
            onModelGroupsClick = {},
            onLockSettingsClick = {},
        )
    }

    /** Every connector mark on its own tile, six to a row, for a whole-set check. */
    /** A settings-style list scrolled so a row passes under the floating back disc. */
    @Composable
    private fun ConversationMenu(strings: android.content.Context) {
        Box(Modifier.fillMaxSize().background(MuseTones.canvas), contentAlignment = Alignment.Center) {
            val ar = strings.resources.configuration.locales[0].language == "ar"
            com.openminis.app.ui.components.MinisMenuCard(minWidth = 220.dp) {
                MenuRow(strings.getString(R.string.nm_msg_copy), NmIcons.ContentCopy)
                MenuRow(if (ar) "إعادة تسمية" else "Rename", NmIcons.Edit)
                MenuRow(strings.getString(R.string.nm_msg_share), NmIcons.Share)
                MenuRow(if (ar) "تثبيت" else "Pin", NmIcons.PushPin)
                MenuRow(if (ar) "حذف" else "Delete", NmIcons.Delete)
            }
        }
    }

    @Composable
    private fun MenuRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(label, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }

    @Composable
    private fun AttachMenuCard(strings: android.content.Context) {
        Box(Modifier.fillMaxSize().background(MuseTones.canvas), contentAlignment = Alignment.Center) {
            io.github.nanomuse.ui.chat.NmAttachMenuCard(
                items = listOf(
                    io.github.nanomuse.ui.chat.NmAttachItem(strings.getString(R.string.nm_attach_commands), NmIcons.Terminal, {}),
                    io.github.nanomuse.ui.chat.NmAttachItem(strings.getString(R.string.chat_attach_take_photo), NmIcons.CameraAlt, {}),
                    io.github.nanomuse.ui.chat.NmAttachItem(strings.getString(R.string.nm_attach_photos), NmIcons.PhotoLibrary, {}),
                    io.github.nanomuse.ui.chat.NmAttachItem(strings.getString(R.string.chat_attach_add_file), NmIcons.Description, {}),
                ),
                onPick = {},
            )
        }
    }

    @Composable
    private fun ScrolledWithDisc(strings: android.content.Context) {
        val scroll = androidx.compose.foundation.rememberScrollState()
        val haze = dev.chrisbanes.haze.rememberHazeState()
        androidx.compose.runtime.LaunchedEffect(Unit) {
            // let the list measure first, otherwise maxValue is still 0
            androidx.compose.runtime.withFrameNanos { }
            androidx.compose.runtime.withFrameNanos { }
            scroll.scrollTo(392)
        }
        // Mirrors SettingsScaffold after the "surface to the top" change: the
        // content is clipped at y=0 and the 64dp clearance sits inside the scroll,
        // so a row can genuinely sit half under the disc.
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .hazeSource(haze),
            ) {
                Spacer(Modifier.height(64.dp))
                io.github.nanomuse.ui.muse.MuseCard {
                    Row1(strings, R.string.nm_models_title, NmIcons.Psychology)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_soul, NmIcons.AutoAwesome)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_avatar_title, NmIcons.Face)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_memory, NmIcons.Psychology)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_sysfiles_title, NmIcons.Description)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_skills, NmIcons.StarOutline)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_connectors_title, NmIcons.Link)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_hands_title, NmIcons.TouchApp)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_pc_title, NmIcons.Computer)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_coding_title, NmIcons.Terminal)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_env_vars, NmIcons.Terminal)
                }
                io.github.nanomuse.ui.muse.MuseGap()
                io.github.nanomuse.ui.muse.MuseCard {
                    Row1(strings, R.string.settings_section_permissions, NmIcons.Shield)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.bg_section_header, NmIcons.BatteryFull)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_section_storage, NmIcons.Inventory2)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_shared_folders, NmIcons.Folder)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_mount_external_folders, NmIcons.FolderShared)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_backup_restore, NmIcons.Backup)
                }
                io.github.nanomuse.ui.muse.MuseGap()
                io.github.nanomuse.ui.muse.MuseCard {
                    Row1(strings, R.string.settings_section_appearance, NmIcons.Palette)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_data_title, NmIcons.Storage)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_access_settings_title, NmIcons.Shield)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.nm_network_title, NmIcons.Language)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_section_logs, NmIcons.Description)
                }
                io.github.nanomuse.ui.muse.MuseGap()
                io.github.nanomuse.ui.muse.MuseCard {
                    Row1(strings, R.string.nm_announcements_title, NmIcons.Info)
                    io.github.nanomuse.ui.muse.MuseRowDivider()
                    Row1(strings, R.string.settings_about_minis, NmIcons.Info)
                }
                Spacer(Modifier.height(24.dp))
            }
            io.github.nanomuse.ui.muse.MuseBackDisc(
                onClick = {},
                hazeState = haze,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 14.dp)
                    .zIndex(2f),
            )
        }
    }

    @Test
    fun phoneRowsEnglish() = shot("phone-rows-en", "en", rtl = false) { PhoneRows(localized("en")) }

    @Test
    fun phoneRowsArabic() = shot("phone-rows-ar", "ar", rtl = true) { PhoneRows(localized("ar")) }

    /** The phone card of Settings, so its last two rows are visible for inspection. */
    @Composable
    private fun PhoneRows(strings: android.content.Context) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            io.github.nanomuse.ui.muse.MuseCard {
                Row1(strings, R.string.settings_section_permissions, NmIcons.Shield)
                io.github.nanomuse.ui.muse.MuseRowDivider()
                Row1(strings, R.string.bg_section_header, NmIcons.BatteryFull)
                io.github.nanomuse.ui.muse.MuseRowDivider()
                Row1(strings, R.string.settings_section_storage, NmIcons.Inventory2)
                io.github.nanomuse.ui.muse.MuseRowDivider()
                Row1(strings, R.string.settings_shared_folders, NmIcons.Folder)
                io.github.nanomuse.ui.muse.MuseRowDivider()
                Row1(strings, R.string.settings_mount_external_folders, NmIcons.FolderShared)
                io.github.nanomuse.ui.muse.MuseRowDivider()
                Row1(strings, R.string.settings_backup_restore, NmIcons.Backup)
            }
        }
    }

    @Composable
    private fun Row1(strings: android.content.Context, title: Int, icon: androidx.compose.ui.graphics.vector.ImageVector) {
        io.github.nanomuse.ui.muse.MuseRow(strings.getString(title), {}, icon)
    }

    @Composable
    private fun BrandMarkGrid(ids: List<String>) {
        val tile = 44.dp
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            ids.chunked(6).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                    row.forEach { id ->
                        val res = io.github.nanomuse.ui.connectors.ConnectorIcons.forId(id)
                        Box(
                            modifier = Modifier.size(tile).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                .background(MuseTones.surface),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (res != null) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(res),
                                    contentDescription = id,
                                    tint = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.size(tile * 0.66f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ReactedBubbles() {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Column {
                    Box(
                        Modifier
                            .widthIn(max = 320.dp)
                            .background(ChatColors.assistantBubble, androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = "That's the one, 2 files left",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChatColors.primaryText,
                        )
                    }
                    io.github.nanomuse.ui.chat.NmReactionBadge("render-reacted")
                }
            }
        }
    }

    @Composable
    private fun ComputersPage() {
        io.github.nanomuse.ui.reach.ComputersScreen(onBack = {})
    }

    @Composable
    private fun BackgroundPage() {
        com.openminis.app.ui.settings.BackgroundSettingsScreen(onBack = {})
    }

    @Composable
    private fun CodingPage() {
        io.github.nanomuse.ui.coding.CodingScreen(onBack = {}, onOpenDevices = {})
    }

    @Composable
    private fun HandsPage() {
        io.github.nanomuse.ui.hands.HandsScreen(onBack = {}, onOpenProviders = {}, onOpenShizuku = {})
    }

    @Composable
    private fun SettingsRows(strings: android.content.Context) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MuseSectionLabel(strings.getString(R.string.nm_appearance_section_bubble))
            MuseCard {
                MuseRow(
                    strings.getString(R.string.nm_hands_title),
                    {},
                    Icons.Outlined.TouchApp,
                    value = strings.getString(R.string.nm_hands_on),
                )
                MuseRowDivider()
                MuseRow(
                    strings.getString(R.string.nm_pc_title),
                    {},
                    Icons.Outlined.Computer,
                    value = "1",
                )
                MuseRowDivider()
                MuseRow(
                    strings.getString(R.string.nm_coding_title),
                    {},
                    Icons.Outlined.Terminal,
                    value = "1",
                )
                MuseRowDivider()
                MuseRow(strings.getString(R.string.nm_connectors_title), {}, Icons.Outlined.Link)
            }
        }
    }

    /** The bidi case from his screenshot: Arabic prose carrying numbers, brackets and Latin words. */
    private val mixed = """
        النظام: Linux على نواة Ubuntu 24.04 (معالج aarch64)
        مدة التشغيل: يومان و55 دقيقة دون انقطاع
        القرص: 193GB إجمالي — مستخدم 35GB (19%) — 158GB متبقٍ
        كل ما يمكنني فعله على الحاسوب:
        1. تشغيل أوامر shell — كما فعلت الآن
        2. نقل الملفات — رفع ملفات إليه أو سحب منها إلى هذه المحادثة
    """.trimIndent()

    @Composable
    private fun ChatBubbles() {
        // Mirrors how ChatScreen lays a turn out: the assistant's bubble on the
        // conversation's start side, the person's bubble on its end side. That
        // side follows the UI direction (End flips with the layout), never the
        // direction of the message text — an Arabic message in an English UI is
        // still the person's own message and stays on the right.
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
                Box(
                    Modifier
                        .widthIn(max = 420.dp)
                        .background(ChatColors.assistantBubble, androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) { MarkdownText(mixed, color = ChatColors.primaryText) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    Modifier
                        .widthIn(max = 320.dp)
                        .background(ChatColors.userBubble, androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                ) {
                    Text(
                        text = "هل وش كتقدر تهدر بالعربية؟ Hello, 2026 عام",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ChatColors.onUserBubble,
                    )
                }
            }
        }
    }

    @Composable
    private fun ConnectorList(strings: android.content.Context) {
        val catalogue = io.github.nanomuse.connectors.ConnectorsCatalogue.parse(
            strings.assets.open("nanomuse/connectors.json").bufferedReader().readText(),
        ).second
        val shown = catalogue.filter { it.id in setOf("notion", "linear", "atlassian", "asana", "monday", "clickup", "todoist", "airtable", "hubspot", "slack", "github", "figma") }
        Column(Modifier.fillMaxWidth()) {
            Text(
                text = strings.getString(R.string.nm_connectors_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp),
            )
            MuseSectionLabel(strings.getString(R.string.nm_connectors_segment_available))
            MuseCard {
                shown.forEachIndexed { index, connector ->
                    if (index > 0) MuseRowDivider(inset = 64.dp)
                    io.github.nanomuse.ui.connectors.ConnectorRow(
                        connector = connector,
                        state = if (index % 3 == 0) io.github.nanomuse.connectors.Connectors.State.Connected
                        else io.github.nanomuse.connectors.Connectors.State.Off,
                    ) {}
                }
            }
        }
    }

    @Composable
    private fun DrawerPage(strings: android.content.Context) {
        Column(Modifier.fillMaxSize().background(ChatColors.background)) {
            Text(
                text = "Muse",
                style = MaterialTheme.typography.headlineMedium,
                color = ChatColors.primaryText,
                modifier = Modifier.padding(start = 20.dp, top = 22.dp, bottom = 18.dp),
            )
            io.github.nanomuse.ui.home.NmDrawerRow(
                label = strings.getString(R.string.nm_drawer_main_chat),
                icon = Icons.Outlined.Home,
                selected = true,
                onClick = {},
            )
            io.github.nanomuse.ui.home.NmDrawerRow(
                label = strings.getString(R.string.nm_devices_title),
                icon = Icons.Outlined.Devices,
                value = strings.resources.getQuantityString(R.plurals.nm_hub_service_devices, 2, 2),
                onClick = {},
            )
            io.github.nanomuse.ui.home.NmDrawerRow(
                label = strings.getString(R.string.nm_coding_title),
                icon = Icons.Outlined.Terminal,
                value = "1",
                onClick = {},
            )
            Text(
                text = strings.getString(R.string.nm_drawer_side_chats).uppercase(),
                fontSize = 12.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = ChatColors.secondaryText,
                modifier = Modifier.padding(start = 26.dp, end = 12.dp, top = 16.dp, bottom = 4.dp),
            )
            io.github.nanomuse.ui.home.NmDrawerRow(
                label = "Asking About Connected Computer",
                icon = Icons.Outlined.Forum,
                value = "just now",
                onClick = {},
            )
        }
    }

    @Composable
    private fun MenuCard(strings: android.content.Context) {
        Box(Modifier.fillMaxSize().background(MuseTones.canvas), contentAlignment = Alignment.Center) {
            io.github.nanomuse.ui.chat.NmMessageActionsCard(
                messageId = "render-menu",
                text = "sample",
                onDismiss = {},
                onReply = {},
                onSelect = {},
                onShare = {},
                onCopy = {},
            )
        }
    }

    @Test
    fun drawerEnglish() = shot("drawer-en", "en", rtl = false) { DrawerPage(localized("en")) }

    @Test
    fun drawerArabic() = shot("drawer-ar", "ar", rtl = true) { DrawerPage(localized("ar")) }

    @Test
    fun menuEnglish() = shot("menu-en", "en", rtl = false) { MenuCard(localized("en")) }

    @Test
    fun menuArabic() = shot("menu-ar", "ar", rtl = true) { MenuCard(localized("ar")) }

    @Test
    fun connectorsEnglish() = shot("connectors-en", "en", rtl = false) { ConnectorList(localized("en")) }

    @Test
    fun connectorsArabic() = shot("connectors-ar", "ar", rtl = true) { ConnectorList(localized("ar")) }

    @Test
    fun settingsEnglish() = shot("settings-en", "en", rtl = false) { SettingsPage(localized("en")) }

    @Test
    fun settingsArabic() = shot("settings-ar", "ar", rtl = true) { SettingsPage(localized("ar")) }

    @Test
    fun reactedEnglish() {
        io.github.nanomuse.ui.chat.NmReactions.toggle(localized("en"), "render-reacted", "\u2764\uFE0F")
        shot("reacted-en", "en", rtl = false) { ReactedBubbles() }
    }

    @Test
    fun reactedArabic() {
        io.github.nanomuse.ui.chat.NmReactions.toggle(localized("ar"), "render-reacted", "\u2764\uFE0F")
        shot("reacted-ar", "ar", rtl = true) { ReactedBubbles() }
    }

    @Composable
    private fun ChatActionMenu() {
        Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
            MinisMenuCard(
                minWidth = 300.dp,
                maxWidth = 300.dp,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, MuseTones.hairline),
            ) {
                Spacer(Modifier.height(6.dp))
                panelGroups.forEachIndexed { index, group ->
                    if (index > 0) MinisMenuDivider()
                    for (action in group) {
                        val toggle: (@Composable () -> Unit)? = when (action) {
                            NmConversationAction.ReadReplies -> ({ SettingsSwitch(checked = false, onCheckedChange = {}) })
                            NmConversationAction.AutoCompact -> ({ SettingsSwitch(checked = true, onCheckedChange = {}) })
                            else -> null
                        }
                        NmConversationMenuRow(
                            action = action,
                            detail = if (action == NmConversationAction.Model) "Qwen 3.5" else null,
                            onClick = {},
                            trailingIcon = toggle,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    @Test
    fun panelCapsulesArabic() = shot("panel-A-capsules-ar", "ar", rtl = true) { ConversationPanelOption(PanelLayout.Capsules) }

    @Test
    fun panelIconChipsArabic() = shot("panel-B-icon-chips-ar", "ar", rtl = true) { ConversationPanelOption(PanelLayout.IconChips) }

    @Test
    fun panelGridArabic() = shot("panel-C-grid-ar", "ar", rtl = true) { ConversationPanelOption(PanelLayout.Grid) }

    @Test
    fun chatActionsEnglish() = shot("chat-actions-en", "en", rtl = false) { ChatActionMenu() }

    @Test
    fun chatActionsArabic() = shot("chat-actions-ar", "ar", rtl = true) { ChatActionMenu() }

    @Test
    fun conversationMenuEnglish() = shot("conv-menu-en", "en", rtl = false) { ConversationMenu(localized("en")) }

    @Test
    fun conversationMenuArabic() = shot("conv-menu-ar", "ar", rtl = true) { ConversationMenu(localized("ar")) }

    @Test
    fun attachMenuEnglish() = shot("attach-menu-en", "en", rtl = false) { AttachMenuCard(localized("en")) }

    @Test
    fun attachMenuArabic() = shot("attach-menu-ar", "ar", rtl = true) { AttachMenuCard(localized("ar")) }

    @Test
    fun discOverScrolledListEnglish() = shot("disc-scrolled-en", "en", rtl = false) { ScrolledWithDisc(localized("en")) }

    @Test
    fun discOverScrolledListArabic() = shot("disc-scrolled-ar", "ar", rtl = true) { ScrolledWithDisc(localized("ar")) }

    @Test
    fun brandMarkGrid() {
        val ctx = localized("en")
        val catalogue = io.github.nanomuse.connectors.ConnectorsCatalogue.parse(
            ctx.assets.open("nanomuse/connectors.json").bufferedReader().readText(),
        ).second
        val ids = catalogue.map { it.id }.filter { io.github.nanomuse.ui.connectors.ConnectorIcons.forId(it) != null }
        shot("brand-marks", "en", rtl = false) { BrandMarkGrid(ids) }

        // Assert each mark is centred in its tile and fills the intended fraction of it.
        val png = File(outDir, "brand-marks.png")
        val bmp = android.graphics.BitmapFactory.decodeFile(png.absolutePath)
        val density = compose.activity.resources.displayMetrics.density
        val tilePx = (44 * density).toInt()
        val gapPx = (10 * density).toInt()
        val padPx = (12 * density).toInt()
        val failures = mutableListOf<String>()
        ids.chunked(6).forEachIndexed { rowIndex, row ->
            row.forEachIndexed { colIndex, id ->
                val left = padPx + colIndex * (tilePx + gapPx)
                val top = padPx + rowIndex * (tilePx + gapPx)
                var minX = Int.MAX_VALUE; var maxX = -1; var minY = Int.MAX_VALUE; var maxY = -1
                for (y in top until (top + tilePx).coerceAtMost(bmp.height)) {
                    for (x in left until (left + tilePx).coerceAtMost(bmp.width)) {
                        val c = bmp.getPixel(x, y)
                        val r = android.graphics.Color.red(c); val g = android.graphics.Color.green(c)
                        val b = android.graphics.Color.blue(c)
                        // ink = anything clearly lighter than the tile surface
                        if (r > 120 && g > 120 && b > 120) {
                            if (x < minX) minX = x; if (x > maxX) maxX = x
                            if (y < minY) minY = y; if (y > maxY) maxY = y
                        }
                    }
                }
                if (maxX < 0) { failures.add("$id: no ink"); return@forEachIndexed }
                val cx = (minX + maxX) / 2f
                val cy = (minY + maxY) / 2f
                val tileCx = left + tilePx / 2f
                val tileCy = top + tilePx / 2f
                val offX = kotlin.math.abs(cx - tileCx) / tilePx
                val offY = kotlin.math.abs(cy - tileCy) / tilePx
                val fill = maxOf(maxX - minX, maxY - minY) / tilePx.toFloat()
                if (offX > 0.12f || offY > 0.12f) failures.add("%s: off centre (%.2f, %.2f)".format(id, offX, offY))
                if (fill < 0.5f || fill > 0.95f) failures.add("%s: fill %.2f".format(id, fill))
            }
        }
        println("BRAND-MARK CHECK: ${ids.size} marks, failures=$failures")
        org.junit.Assert.assertTrue("brand marks off centre or mis-sized: $failures", failures.isEmpty())
    }

    @Test
    fun computersEnglish() = shot("computers-en", "en", rtl = false) { ComputersPage() }

    @Test
    fun computersArabic() = shot("computers-ar", "ar", rtl = true) { ComputersPage() }

    @Test
    fun backgroundEnglish() = shot("background-en", "en", rtl = false) { BackgroundPage() }

    @Test
    fun backgroundArabic() = shot("background-ar", "ar", rtl = true) { BackgroundPage() }

    @Test
    fun codingEnglish() = shot("coding-en", "en", rtl = false) { CodingPage() }

    @Test
    fun codingArabic() = shot("coding-ar", "ar", rtl = true) { CodingPage() }

    @Test
    fun handsEnglish() = shot("hands-en", "en", rtl = false) { HandsPage() }

    @Test
    fun handsArabic() = shot("hands-ar", "ar", rtl = true) { HandsPage() }

    @Test
    fun settingsRowsEnglish() = shot("settings-rows-en", "en", rtl = false) { SettingsRows(localized("en")) }

    @Test
    fun settingsRowsArabic() = shot("settings-rows-ar", "ar", rtl = true) { SettingsRows(localized("ar")) }

    @Test
    fun chatMixedEnglishUi() = shot("chat-mixed-ltr", "en", rtl = false) { ChatBubbles() }

    @Test
    fun chatMixedArabicUi() = shot("chat-mixed-rtl", "ar", rtl = true) { ChatBubbles() }
}
