package net.rsprox.gui

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.extras.components.FlatSeparator
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.components.SponsorButton
import net.rsprox.gui.components.SwitchCheckBox
import net.rsprox.gui.sessions.SessionType
import net.rsprox.proxy.config.LiveGameRevisions
import net.rsprox.proxy.rs3.Rs3ProtocolRevision
import java.awt.Component
import java.awt.Cursor
import java.awt.Desktop
import java.awt.Dimension
import java.awt.Rectangle
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.text.DateFormat
import java.util.Date
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.ScrollPaneConstants
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.SwingWorker
import javax.swing.Timer

public class HomePanel(
    private val launchBar: JComponent,
    private val osrsRevisions: List<Int>,
    private val onReplay: () -> Unit,
    private val onBrowseRecordings: () -> Unit,
    private val onReplayDump: (Path) -> Unit,
    private val onOpenLogs: () -> Unit,
    private val onReportBug: () -> Unit,
    automaticCaptureEnabled: Boolean,
    private val onAutomaticCapture: (Boolean) -> Unit,
) : JPanel() {
    private val automaticCapture =
        SwitchCheckBox("Enable automatic capture").apply {
            isSelected = automaticCaptureEnabled
            addActionListener { onAutomaticCapture(isSelected) }
        }
    private var recentDumpRowsPanel: JPanel? = null
    private val osrsVersionWarning = versionWarningBadge()
    private val rs3VersionWarning = versionWarningBadge()
    private val rs3LiveRevisions =
        Rs3ProtocolRevision.supportedRevisions
            .filter {
                it.obfuscationVersion == 0
            }.map { it.wireRevision }
    private val versionCheckTimer = Timer(10 * 60 * 1000) { checkLiveVersions() }
    private var versionCheck: SwingWorker<LiveGameRevisions, Void>? = null

    init {
        layout = MigLayout("ins 0, gap 0, fill", "[fill, grow]", "[fill, grow]")
        border = BorderFactory.createEmptyBorder()

        val content =
            JPanel(
                MigLayout(
                    "ins 38 0 42 0, gap 18, fill",
                    "push[870!, fill]push",
                    "[][]",
                ),
            ).apply {
                add(createHeader(), "growx, wrap")
                add(createBodyColumns(), "growx, top")
            }

        add(
            JScrollPane(content).apply {
                border = null
                horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
                verticalScrollBar.unitIncrement = 16
            },
            "grow",
        )
    }

    override fun addNotify() {
        super.addNotify()
        checkLiveVersions()
        versionCheckTimer.start()
    }

    override fun removeNotify() {
        versionCheckTimer.stop()
        versionCheck?.cancel(true)
        versionCheck = null
        super.removeNotify()
    }

    private fun checkLiveVersions() {
        if (versionCheck != null) return
        versionCheck =
            object : SwingWorker<LiveGameRevisions, Void>() {
                override fun doInBackground(): LiveGameRevisions = LiveGameRevisions.fetch()

                override fun done() {
                    if (versionCheck !== this) return
                    versionCheck = null
                    runCatching { get() }.getOrNull()?.let(::updateLiveVersions)
                }
            }
        versionCheck?.execute()
    }

    internal fun updateLiveVersions(versions: LiveGameRevisions) {
        osrsVersionWarning.showNewVersion(versions.oldSchool, osrsRevisions.maxOrNull())
        rs3VersionWarning.showNewVersion(versions.runeScape, rs3LiveRevisions.maxOrNull())
    }

    public fun refreshRecentDumps() {
        val rowsPanel = recentDumpRowsPanel ?: return
        populateRecentDumps(rowsPanel)
    }

    internal fun focusAutomaticCapture() {
        automaticCapture.scrollRectToVisible(Rectangle(automaticCapture.size))
        automaticCapture.requestFocusInWindow()
    }

    private fun createHeader(): JPanel {
        return JPanel(MigLayout("ins 0 0 12 0, gap 4, fillx", "[center]", "[][]")).apply {
            isOpaque = false
            add(
                JPanel(MigLayout("ins 0, gap 6", "[][]", "[]")).apply {
                    isOpaque = false
                    add(
                        FlatLabel().apply {
                            text = "Welcome to"
                            font = font.deriveFont(24f)
                        },
                    )
                    add(
                        FlatLabel().apply {
                            text = "RSProx"
                            useStyleClass(STYLE_ACCENT_LABEL)
                            font = font.deriveFont(24f)
                        },
                    )
                },
                "wrap",
            )
            add(
                FlatLabel().apply {
                    text = "Start a capture, browse recordings, or replay a dump."
                    useStyleClass(STYLE_MUTED_LABEL)
                    horizontalAlignment = FlatLabel.CENTER
                },
                "growx",
            )
        }
    }

    private fun createBodyColumns(): JPanel {
        return JPanel(MigLayout("ins 0, gap 18, fillx", "[500!, fill][352!, fill]", "[]")).apply {
            isOpaque = false
            add(
                JPanel(MigLayout("ins 0, gapy 18, fillx", "[fill, grow]", "[][][][]")).apply {
                    isOpaque = false
                    minimumSize = Dimension(0, 0)
                    add(createAutomaticCaptureSection(), "growx, top, wrap")
                    add(createLaunchSection(), "growx, top, wrap")
                    add(createSupportedRevisionsSection(), "growx, top, wrap")
                    add(createSponsorSection(), "growx, top, hmin 156")
                },
                "w 500!, growx, top",
            )
            add(
                JPanel(MigLayout("ins 0, gapy 18, fillx", "[fill, grow]", "[][][][]")).apply {
                    isOpaque = false
                    minimumSize = Dimension(0, 0)
                    add(
                        createActionPanel("Recordings", "Browse saved captures.", onBrowseRecordings),
                        "growx, top, wrap",
                    )
                    add(createActionPanel("Replay", "Open the replay tool.", onReplay), "growx, top, wrap")
                    add(createRecentDumpsSection(), "growx, top, wrap")
                    add(createQuickLinksSection(), "growx, top")
                },
                "w 352!, growx, top",
            )
        }
    }

    private fun createLaunchSection(): JPanel {
        return createPanel("New Session", "Configure and launch a capture.").apply {
            add(launchBar, "growx, gaptop 18, wrap")
        }
    }

    private fun createAutomaticCaptureSection(): JPanel =
        createPanel(
            "Automatic Capture · Experimental",
            "<html>Capture clients opened normally or through Jagex Launcher.<br>" +
                "Enable to check permissions and start detecting clients.</html>",
        ).apply {
            add(
                FlatLabel().apply {
                    text = captureClientSupport(System.getProperty("os.name"))
                    useStyleClass(STYLE_MUTED_LABEL)
                },
                "growx, gaptop 6, wrap",
            )
            add(automaticCapture, "alignx left, gaptop 8")
        }

    private fun captureClientSupport(os: String): String =
        when {
            os.startsWith("Windows") ->
                "<html>Supported on Windows:<br>" +
                    "OSRS: RuneLite, HDOS, official client<br>" +
                    "RS3: official client (OpenGL or Vulkan)</html>"
            os.startsWith("Mac") ->
                "<html>Supported on macOS:<br>" +
                    "OSRS: RuneLite, HDOS, official client<br>" +
                    "RS3: official client (OpenGL)</html>"
            os == "Linux" ->
                "<html>Supported on Linux:<br>" +
                    "OSRS: RuneLite, HDOS<br>" +
                    "RS3: native Linux client (OpenGL)</html>"
            else -> "Automatic capture is unavailable on this operating system."
        }

    private fun createSupportedRevisionsSection(): JPanel =
        createPanel("Supported Versions").apply {
            val rs3Beta =
                Rs3ProtocolRevision.supportedRevisions
                    .filter { it.obfuscationVersion != 0 }
                    .map { it.wireRevision }
            val games =
                JPanel(MigLayout("ins 0, gapx 7, gapy 8, fillx, wrap 2", "[grow, fill][]", "[center][center]")).apply {
                    isOpaque = false
                    add(
                        FlatLabel().apply {
                            text = "Old School RuneScape"
                            icon = SessionType.Native.icon
                        },
                    )
                    add(versionBadgeRow(revisionBadge(osrsRevisions), osrsVersionWarning), "alignx right")
                    add(
                        FlatLabel().apply {
                            text = "RuneScape 3"
                            icon = SessionType.RS3.icon
                        },
                    )
                    add(
                        versionBadgeRow(
                            rs3Beta.takeIf { it.isNotEmpty() }?.let { revisionBadge(it, beta = true) },
                            revisionBadge(rs3LiveRevisions),
                            rs3VersionWarning,
                        ),
                        "alignx right",
                    )
                }
            add(games, "growx, gaptop 6")
        }

    private fun versionBadgeRow(vararg badges: FlatLabel?): JPanel =
        JPanel(MigLayout("ins 0, gapx 7, hidemode 3", "", "[center]")).apply {
            isOpaque = false
            badges.filterNotNull().forEach { add(it) }
        }

    private fun revisionBadge(
        revisions: List<Int>,
        beta: Boolean = false,
    ): FlatLabel {
        val range = formatRevisionRanges(revisions)
        val channel = if (beta) "Beta" else "Live"
        val accent =
            if (beta) {
                "contrast(\$Panel.background,#6639ba,#d2a8ff)"
            } else {
                "contrast(\$Panel.background,#116329,#7ee787)"
            }
        return versionBadge(accent).apply {
            text = range
            toolTipText = channel
            accessibleContext.accessibleName = "$channel versions $range"
        }
    }

    private fun versionWarningBadge(): FlatLabel =
        versionBadge("contrast(\$Panel.background,#b4232d,#ff7b83)").apply {
            isVisible = false
        }

    private fun FlatLabel.showNewVersion(
        current: Int?,
        latestSupported: Int?,
    ) {
        if (current == null || latestSupported == null || current <= latestSupported) {
            isVisible = false
            return
        }
        text = "$current unsupported"
        toolTipText =
            "The official live game is on version $current. This RSProx build supports up to $latestSupported."
        accessibleContext.accessibleName = toolTipText
        isVisible = true
    }

    private fun versionBadge(accent: String): FlatLabel =
        FlatLabel().apply {
            isOpaque = true
            putClientProperty(
                FlatClientProperties.STYLE,
                "arc: 22; font: bold; foreground: $accent; background: mix(\$Panel.background,$accent,86%); " +
                    "border: 3,9,3,9,mix(\$Panel.background,$accent,60%),1,22",
            )
        }

    private fun formatRevisionRanges(revisions: List<Int>): String {
        val ranges = mutableListOf<IntRange>()
        for (revision in revisions.distinct().sorted()) {
            val last = ranges.lastOrNull()
            if (last != null && revision == last.last + 1) {
                ranges[ranges.lastIndex] = last.first..revision
            } else {
                ranges += revision..revision
            }
        }
        return ranges.joinToString { range ->
            if (range.first == range.last) "${range.first}" else "${range.first}–${range.last}"
        }
    }

    private fun createRecentDumpsSection(): JPanel {
        return createPanel("Recent Dumps", "Quick replay from history.").apply {
            val rowsPanel =
                JPanel(MigLayout("ins 0, gapy 0, fillx", "[fill, grow]", "[]")).apply {
                    isOpaque = false
                    minimumSize = Dimension(0, 0)
                }
            recentDumpRowsPanel = rowsPanel
            add(rowsPanel, "growx, gaptop 12")
            populateRecentDumps(rowsPanel)
        }
    }

    private fun createSponsorSection(): JPanel {
        return createPanel(
            "Help keep RSProx free",
            "<html>Your sponsorship helps make continued development sustainable.<br>" +
                "If RSProx is part of your toolkit, please consider supporting it.</html>",
        ).apply {
            add(
                SponsorButton { openUrl(SPONSORS_URI) },
                "alignx left, growx 0, gaptop 4, pad 0 -8 0 -8",
            )
        }
    }

    private fun createQuickLinksSection(): JPanel {
        return createPanel("Quick Links", "Common local destinations.").apply {
            add(createLinkRow("Binary Logs", "Open capture output folder.", onOpenLogs), "growx, gaptop 12, wrap")
            add(createLinkRow("Report a Bug", "Open RSProx issues.", onReportBug), "growx")
        }
    }

    private fun createPanel(
        title: String,
        subtitle: String? = null,
        titleSizeDelta: Float = 4f,
        action: (() -> Unit)? = null,
    ): JPanel {
        return JPanel(MigLayout("ins 18, gap 5, fillx, wrap 1", "[fill, grow]", "[][]")).apply {
            minimumSize = Dimension(0, 0)
            useStyleClass(STYLE_HOME_CARD)
            add(
                FlatLabel().apply {
                    text = title
                    useStyleClass(STYLE_ACCENT_LABEL)
                    font = font.deriveFont(font.size2D + titleSizeDelta)
                    horizontalAlignment = SwingConstants.LEFT
                },
                "growx, wrap",
            )
            if (subtitle != null) {
                add(
                    FlatLabel().apply {
                        text = subtitle
                        useStyleClass(STYLE_MUTED_LABEL)
                        horizontalAlignment = SwingConstants.LEFT
                    },
                    "growx, wrap",
                )
            }
            action?.let { installHoverAction(this, STYLE_HOME_CARD, STYLE_HOME_CARD_HOVER, it) }
        }
    }

    private fun createActionPanel(
        title: String,
        subtitle: String,
        action: () -> Unit,
    ): JPanel {
        return createPanel(title, subtitle, titleSizeDelta = 2f, action = action)
    }

    private fun createRecentDumpRow(dump: RecentDump): JPanel {
        return createInteractiveRow(
            title = dump.path.fileName?.toString() ?: dump.path.toString(),
            subtitle = "${dump.modifiedText}  |  ${dump.parentText}",
            trailing = null,
            action = { onReplayDump(dump.path) },
        ).apply {
            toolTipText = dump.path.toString()
        }
    }

    private fun populateRecentDumps(rowsPanel: JPanel) {
        rowsPanel.removeAll()
        val dumps = recentDumps()
        if (dumps.isEmpty()) {
            rowsPanel.add(
                FlatLabel().apply {
                    text = "No replay dumps opened yet."
                    useStyleClass(STYLE_MUTED_LABEL)
                },
                "gaptop 2",
            )
        } else {
            dumps.forEachIndexed { index, dump ->
                if (index > 0) {
                    rowsPanel.add(FlatSeparator(), "growx, wrap")
                }
                rowsPanel.add(createRecentDumpRow(dump), "growx, wrap")
            }
        }
        rowsPanel.revalidate()
        rowsPanel.repaint()
    }

    private fun createLinkRow(
        title: String,
        subtitle: String,
        action: () -> Unit,
    ): JPanel {
        return createInteractiveRow(
            title = title,
            subtitle = subtitle,
            trailing = null,
            action = action,
        )
    }

    private fun createInteractiveRow(
        title: String,
        subtitle: String,
        trailing: String?,
        action: (() -> Unit)?,
    ): JPanel {
        return JPanel(MigLayout("ins 7 4 7 4, gap 8, fillx", "[fill, grow][]", "[][]")).apply {
            minimumSize = Dimension(0, 0)
            useStyleClass(STYLE_HOME_ROW)
            add(
                FlatLabel().apply {
                    text = title
                    toolTipText = title
                    horizontalAlignment = SwingConstants.LEFT
                },
                if (trailing == null) "spanx 2, growx, wrap" else "growx",
            )
            if (trailing != null) {
                add(
                    FlatLabel().apply {
                        text = trailing
                        useStyleClass(STYLE_ACCENT_LABEL)
                        horizontalAlignment = SwingConstants.RIGHT
                    },
                    "wrap",
                )
            }
            add(
                FlatLabel().apply {
                    text = subtitle
                    useStyleClass(STYLE_MUTED_LABEL)
                    toolTipText = subtitle
                    horizontalAlignment = SwingConstants.LEFT
                },
                "spanx 2, growx",
            )
            action?.let { installHoverAction(this, STYLE_HOME_ROW, STYLE_HOME_ROW_HOVER, it) }
        }
    }

    private fun installHoverAction(
        panel: JPanel,
        normalStyleClass: String,
        hoverStyleClass: String,
        action: () -> Unit,
    ) {
        val listener =
            object : MouseAdapter() {
                override fun mouseClicked(e: MouseEvent) {
                    if (panel.isEnabled) action()
                }

                override fun mouseEntered(e: MouseEvent) {
                    if (panel.isEnabled) {
                        panel.useStyleClass(hoverStyleClass)
                        panel.repaint()
                    }
                }

                override fun mouseExited(e: MouseEvent) {
                    val point = SwingUtilities.convertPoint(e.component, e.point, panel)
                    if (!panel.contains(point)) {
                        panel.useStyleClass(normalStyleClass)
                        panel.repaint()
                    }
                }
            }
        panel.useStyleClass(normalStyleClass)
        installRecursiveHover(panel, panel, listener)
    }

    private fun installRecursiveHover(
        root: JPanel,
        component: Component,
        listener: MouseAdapter,
    ) {
        component.cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        component.addMouseListener(listener)
        if (component is JPanel) {
            component.isOpaque = component === root
            component.components.forEach { child ->
                installRecursiveHover(root, child, listener)
            }
        }
    }

    private fun Component.useStyleClass(styleClass: String) {
        if (this is JPanel || this is FlatLabel) {
            (this as javax.swing.JComponent).putClientProperty(FlatClientProperties.STYLE_CLASS, styleClass)
        }
    }

    private fun openUrl(uri: URI) {
        if (!Desktop.isDesktopSupported()) {
            return
        }
        runCatching { Desktop.getDesktop().browse(uri) }
    }

    private fun recentDumps(): List<RecentDump> {
        return RecentReplayDumps
            .list(3)
            .map { path ->
                RecentDump(
                    path = path,
                    modified = Files.getLastModifiedTime(path).toMillis(),
                )
            }
    }

    private data class RecentDump(
        val path: Path,
        val modified: Long,
    ) {
        val modifiedText: String =
            DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(modified))
        val parentText: String =
            path.parent
                ?.fileName
                ?.toString()
                ?.takeLast(28)
                ?: path.parent?.toString().orEmpty()
    }

    private companion object {
        private val SPONSORS_URI: URI = URI("https://github.com/sponsors/blurite")
        private const val STYLE_HOME_CARD = "rsproxHomeCard"
        private const val STYLE_HOME_CARD_HOVER = "rsproxHomeCardHover"
        private const val STYLE_HOME_ROW = "rsproxHomeRow"
        private const val STYLE_HOME_ROW_HOVER = "rsproxHomeRowHover"
        private const val STYLE_ACCENT_LABEL = "rsproxAccent"
        private const val STYLE_MUTED_LABEL = "rsproxMuted"
    }
}
