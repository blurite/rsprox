package net.rsprox.gui

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.extras.components.FlatSeparator
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.capture.CaptureInformationDialog
import net.rsprox.gui.components.SponsorButton
import net.rsprox.gui.components.SwitchCheckBox
import net.rsprox.gui.sessions.SessionType
import net.rsprox.gui.updates.UpdateHistory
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
import java.util.logging.Level
import java.util.logging.Logger
import javax.swing.BorderFactory
import javax.swing.Icon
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
    private val onBrowseRecordings: () -> Unit,
    private val onOpenLogs: () -> Unit,
    private val onReportBug: () -> Unit,
    private val onUpdateHistory: () -> Unit,
    automaticCaptureEnabled: Boolean,
    private val onAutomaticCapture: (Boolean) -> Unit,
) : JPanel() {
    private val automaticCapture =
        SwitchCheckBox("Enable automatic capture").apply {
            isSelected = automaticCaptureEnabled
            addActionListener { onAutomaticCapture(isSelected) }
        }
    private val osrsVersionWarning = versionWarningBadge()
    private val rs3VersionWarning = versionWarningBadge()
    private val rs3LiveRevisions =
        Rs3ProtocolRevision.supportedRevisions
            .filter {
                it.obfuscationVersion == 0
            }.map { it.wireRevision }
    private val rs3BetaRevisions =
        Rs3ProtocolRevision.supportedRevisions.filter { it.obfuscationVersion != 0 }.map { it.wireRevision }
    private val versionCheckTimer = Timer(10 * 60 * 1000) { checkLiveVersions() }
    private var versionCheck: SwingWorker<LiveGameRevisions, Void>? = null
    private var captureInformation: CaptureInformationDialog? = null
    private var updateHistoryRead = false
    private val updateHistoryLink =
        FlatLabel().apply {
            text = "What's new"
            horizontalTextPosition = SwingConstants.LEFT
            iconTextGap = 7
        }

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
        checkUnreadUpdates()
    }

    private fun checkUnreadUpdates() {
        object : SwingWorker<Boolean, Void>() {
            override fun doInBackground(): Boolean = UpdateHistory.hasUnreadUpdates()

            override fun done() {
                if (updateHistoryRead) return
                val unread = runCatching { get() }.getOrDefault(false)
                updateHistoryLink.icon = if (unread) AppIcons.Unread else null
                updateHistoryLink.toolTipText = if (unread) "What's new — Unread updates" else "What's new"
                updateHistoryLink.accessibleContext.accessibleDescription = if (unread) "Unread updates" else null
            }
        }.execute()
    }

    internal fun markUpdateHistoryRead() {
        if (updateHistoryRead) return
        updateHistoryRead = true
        updateHistoryLink.icon = null
        updateHistoryLink.toolTipText = "What's new"
        updateHistoryLink.accessibleContext.accessibleDescription = null
        object : SwingWorker<Unit, Void>() {
            override fun doInBackground() {
                UpdateHistory.markRead()
            }

            override fun done() {
                runCatching { get() }.onFailure {
                    val logger = Logger.getLogger(HomePanel::class.java.name)
                    logger.log(Level.WARNING, "Could not save update-history read state.", it)
                }
            }
        }.execute()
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
        osrsVersionWarning.showNewVersions(VersionChannel("OSRS", versions.oldSchool, osrsRevisions))
        rs3VersionWarning.showNewVersions(
            VersionChannel("Live", versions.runeScape, rs3LiveRevisions),
            VersionChannel("Beta", versions.runeScapeBeta, rs3BetaRevisions),
        )
    }

    internal fun focusAutomaticCapture() {
        automaticCapture.scrollRectToVisible(Rectangle(automaticCapture.size))
        automaticCapture.requestFocusInWindow()
    }

    internal fun setAutomaticCaptureEnabled(enabled: Boolean) {
        automaticCapture.isSelected = enabled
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
                JPanel(MigLayout("ins 0, gapy 18, fillx", "[fill, grow]", "[][][]")).apply {
                    isOpaque = false
                    minimumSize = Dimension(0, 0)
                    add(createLaunchSection(), "growx, top, wrap")
                    add(createSupportedRevisionsSection(), "growx, top, wrap")
                    add(createSponsorSection(), "growx, top, hmin 156")
                },
                "w 500!, growx, top",
            )
            add(
                JPanel(MigLayout("ins 0, gapy 18, fillx", "[fill, grow]", "[][][]")).apply {
                    isOpaque = false
                    minimumSize = Dimension(0, 0)
                    add(
                        createActionPanel("Recordings", "Browse saved captures.", onBrowseRecordings),
                        "growx, top, wrap",
                    )
                    add(createAutomaticCaptureSection(), "growx, top, wrap")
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
            "Automatic Capture",
            "<html>Capture clients opened normally or<br>through Jagex Launcher.</html>",
            headerBadge = badge("contrast(\$Panel.background,#9a4800,#ffa657)").apply { text = "Experimental" },
        ).apply {
            add(
                JPanel(MigLayout("ins 0, gap 4, fillx", "[grow, fill][]", "[center]")).apply {
                    isOpaque = false
                    add(automaticCapture, "alignx left")
                    add(
                        FlatButton().apply {
                            text = "More information…"
                            buttonType = FlatButton.ButtonType.toolBarButton
                            toolTipText = "Read the overview or technical explanation of automatic capture."
                            addActionListener { showCaptureInformation() }
                        },
                        "alignx right",
                    )
                },
                "growx, gaptop 8, wrap",
            )
            add(createCaptureClients(System.getProperty("os.name")), "growx, gaptop 8")
        }

    private fun showCaptureInformation() {
        val dialog =
            captureInformation?.takeIf { it.isDisplayable }
                ?: CaptureInformationDialog(SwingUtilities.getWindowAncestor(this)).also { captureInformation = it }
        dialog.isVisible = true
        dialog.toFront()
    }

    private fun createCaptureClients(os: String): JPanel =
        JPanel(MigLayout("ins 0, gapy 4, fillx, wrap 1", "[grow, fill]")).apply {
            isOpaque = false
            val platform =
                when {
                    os.startsWith("Windows") -> "Windows"
                    os.startsWith("Mac") -> "macOS"
                    os == "Linux" -> "Linux"
                    else -> null
                }
            if (platform == null) {
                add(FlatLabel().apply { text = "Capture is unavailable on this operating system." })
                return@apply
            }
            add(captureClientLabel("RuneLite", SessionType.RuneLite))
            add(captureClientLabel("HDOS", SessionType.HDOS))
            if (platform != "Linux") {
                add(captureClientLabel("Official Client", SessionType.Native))
            }
            add(FlatSeparator(), "growx, gapy 3 3")
            val rs3 =
                when (platform) {
                    "Windows" -> "Official Client (OpenGL / Vulkan)"
                    "macOS" -> "Official Client (OpenGL)"
                    else -> "Native Linux Client (OpenGL)"
                }
            add(captureClientLabel(rs3, SessionType.RS3))
        }

    private fun captureClientLabel(
        name: String,
        type: SessionType,
    ): FlatLabel =
        FlatLabel().apply {
            text = name
            icon = type.icon
            iconTextGap = 7
            toolTipText = type.displayName
            accessibleContext.accessibleName = "${type.displayName}: $name"
        }

    private fun createSupportedRevisionsSection(): JPanel =
        createPanel("Supported Versions").apply {
            add(
                JPanel(MigLayout("ins 0, gapy 8, fillx, wrap 1", "[grow, fill]")).apply {
                    isOpaque = false
                    add(
                        versionGameRow(
                            "Old School RuneScape",
                            SessionType.Native,
                            osrsVersionWarning,
                            revisionBadge(osrsRevisions),
                        ),
                        "growx",
                    )
                    add(
                        versionGameRow(
                            "RuneScape 3",
                            SessionType.RS3,
                            rs3VersionWarning,
                            rs3BetaRevisions.takeIf { it.isNotEmpty() }?.let { revisionBadge(it, beta = true) },
                            revisionBadge(rs3LiveRevisions),
                        ),
                        "growx",
                    )
                },
                "growx, gaptop 6",
            )
        }

    private fun versionGameRow(
        name: String,
        type: SessionType,
        warning: FlatLabel,
        vararg supported: FlatLabel?,
    ): JPanel =
        JPanel(MigLayout("ins 0, gapx 7, fillx, hidemode 3", "[][grow, fill][]", "[center]")).apply {
            isOpaque = false
            add(
                FlatLabel().apply {
                    text = name
                    icon = type.icon
                },
                "cell 0 0",
            )
            add(warning, "cell 1 0, alignx right, growx 0")
            add(versionBadgeRow(*supported), "cell 2 0, alignx right")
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
        return badge(accent).apply {
            text = range
            toolTipText = channel
            accessibleContext.accessibleName = "$channel versions $range"
        }
    }

    private fun versionWarningBadge(): FlatLabel =
        badge("contrast(\$Panel.background,#b4232d,#ff7b83)").apply {
            isVisible = false
        }

    private fun FlatLabel.showNewVersions(vararg channels: VersionChannel) {
        val unsupported =
            channels.filter { channel ->
                val latest = channel.supported.maxOrNull()
                channel.current != null && latest != null && channel.current > latest
            }
        if (unsupported.isEmpty()) {
            isVisible = false
            return
        }
        text = unsupported.joinToString(", ") { "${it.name} ${it.current}" } + " unsupported"
        val details =
            unsupported.map {
                "${it.name} is currently on version ${it.current}. This RSProx build supports ${formatRevisionRanges(
                    it.supported,
                )}."
            }
        toolTipText = "<html>${details.joinToString("<br>")}</html>"
        accessibleContext.accessibleName = details.joinToString(" ")
        isVisible = true
    }

    private data class VersionChannel(
        val name: String,
        val current: Int?,
        val supported: List<Int>,
    )

    private fun badge(accent: String): FlatLabel =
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
        return createPanel("Quick Links", "Resources and help.").apply {
            add(
                createLinkRow(
                    updateHistoryLink,
                    "Browse RSProx update history.",
                    AppIcons.History.derive(20, 20),
                    onUpdateHistory,
                ),
                "growx, gaptop 12, wrap",
            )
            add(
                createLinkRow(
                    FlatLabel().apply { text = "Binary Logs" },
                    "Open capture output folder.",
                    AppIcons.Folder.derive(20, 20),
                    onOpenLogs,
                ),
                "growx, wrap",
            )
            add(
                createLinkRow(
                    FlatLabel().apply { text = "Report a Bug" },
                    "Open RSProx issues.",
                    AppIcons.Bug.derive(20, 20),
                    onReportBug,
                ),
                "growx",
            )
        }
    }

    private fun createPanel(
        title: String,
        subtitle: String? = null,
        titleSizeDelta: Float = 4f,
        action: (() -> Unit)? = null,
        headerBadge: FlatLabel? = null,
    ): JPanel {
        return JPanel(MigLayout("ins 18, gap 5, fillx, wrap 1", "[fill, grow]", "[][]")).apply {
            minimumSize = Dimension(0, 0)
            useStyleClass(STYLE_HOME_CARD)
            val heading =
                FlatLabel().apply {
                    text = title
                    useStyleClass(STYLE_ACCENT_LABEL)
                    font = font.deriveFont(font.size2D + titleSizeDelta)
                    horizontalAlignment = SwingConstants.LEFT
                }
            if (headerBadge == null) {
                add(heading, "growx, wrap")
            } else {
                add(
                    JPanel(MigLayout("ins 0, gap 8, fillx", "[grow, fill][]", "[center]")).apply {
                        isOpaque = false
                        add(heading, "growx")
                        add(headerBadge, "alignx right")
                    },
                    "growx, wrap",
                )
            }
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

    private fun createLinkRow(
        title: FlatLabel,
        subtitle: String,
        icon: Icon,
        action: () -> Unit,
    ): JPanel {
        return JPanel(MigLayout("ins 7 4 7 4, gap 8, fillx", "[][fill, grow]", "[][]")).apply {
            minimumSize = Dimension(0, 0)
            useStyleClass(STYLE_HOME_ROW)
            add(FlatLabel().apply { this.icon = icon }, "spany 2, aligny center")
            add(
                title.apply {
                    toolTipText = text
                    horizontalAlignment = SwingConstants.LEFT
                },
                "growx, wrap",
            )
            add(
                FlatLabel().apply {
                    text = subtitle
                    useStyleClass(STYLE_MUTED_LABEL)
                    toolTipText = subtitle
                    horizontalAlignment = SwingConstants.LEFT
                },
                "growx",
            )
            installHoverAction(this, STYLE_HOME_ROW, STYLE_HOME_ROW_HOVER, action)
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
                    if (panel.isEnabled) {
                        panel.useStyleClass(normalStyleClass)
                        panel.repaint()
                        action()
                    }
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
