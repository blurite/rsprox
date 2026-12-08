package net.rsprox.gui

import com.formdev.flatlaf.extras.FlatSVGUtils
import com.formdev.flatlaf.extras.components.FlatMenuBar
import com.formdev.flatlaf.util.SystemFileChooser
import com.formdev.flatlaf.util.UIScale
import io.netty.buffer.ByteBufAllocator
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.capture.CaptureTaskbarIndicator
import net.rsprox.gui.components.LaunchBar
import net.rsprox.gui.diagnostics.ApplicationConsole
import net.rsprox.gui.diagnostics.ConsoleDialog
import net.rsprox.gui.dialogs.AboutDialog
import net.rsprox.gui.dialogs.Dialogs
import net.rsprox.gui.dialogs.SponsorshipDialog
import net.rsprox.gui.linux.LinuxCapturePermissionDialog
import net.rsprox.gui.macos.MacCapturePermissionDialog
import net.rsprox.gui.macos.MacCaptureSetupPrompt
import net.rsprox.gui.sessions.SessionPanel
import net.rsprox.gui.sessions.SessionsPanel
import net.rsprox.gui.sidebar.SideBar
import net.rsprox.gui.updates.UpdateHistoryDialog
import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationListener
import net.rsprox.observer.ObservationStatus
import net.rsprox.proxy.ProxyService
import net.rsprox.proxy.config.BINARY_PATH
import net.rsprox.proxy.config.ERROR_LOGS_PATH
import java.awt.CardLayout
import java.awt.Desktop
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.net.URI
import java.nio.file.Path
import java.util.concurrent.Executors
import java.util.prefs.Preferences
import javax.swing.BorderFactory
import javax.swing.JFrame
import javax.swing.JMenu
import javax.swing.JMenuItem
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.KeyStroke
import javax.swing.SwingUtilities
import javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE
import kotlin.concurrent.thread
import kotlin.system.exitProcess

public class App {
    private val frame: JFrame = JFrame()
    private val captureTaskbar = CaptureTaskbarIndicator(frame)
    private val sessionsPanel: SessionsPanel = SessionsPanel(this)
    private val launchBar: LaunchBar = LaunchBar(sessionsPanel)
    private val sessionWorkspaceLayout: CardLayout = CardLayout()
    private val sessionWorkspacePanel: JPanel = JPanel(sessionWorkspaceLayout)
    private val replayPanel: ReplayPanel = ReplayPanel()
    private val transcriptionManager: TranscriptionManager = TranscriptionManager()
    private val recordingCatalog = service.createRecordingCatalog()
    private val recordingsPanel by lazy {
        RecordingsPanel(recordingCatalog, ::openReplayDump) { path, onSuccess ->
            transcriptionManager.submitBinary(service, path.toFile(), onSuccess)
        }
    }
    public val statusBar: StatusBar = StatusBar(transcriptionManager)
    private var consoleDialog: ConsoleDialog? = null
    private var updateHistoryDialog: UpdateHistoryDialog? = null
    private var closing = false
    private lateinit var sideBar: SideBar
    private lateinit var homePanel: HomePanel
    private val observationExecutor =
        Executors.newSingleThreadExecutor { Thread(it, "Capture control").apply { isDaemon = true } }

    @Volatile private var automaticCaptureEnabled = false

    @Volatile private var observationGeneration = 0L

    public fun init() {
        installFileChooserStateStore()
        val width = service.getAppWidth()
        val height = service.getAppHeight()
        val defaultSize = UIScale.scale(Dimension(width, height))
        val posX = service.getAppPositionX()
        val posY = service.getAppPositionY()
        if (posX != null && posY != null) {
            frame.setLocation(posX, posY)
        } else {
            frame.setLocationRelativeTo(null)
        }

        val maximized = service.getAppMaximized()
        if (maximized != null) {
            frame.extendedState = if (maximized) JFrame.MAXIMIZED_BOTH else JFrame.NORMAL
        }

        // Configure the app frame.
        frame.title = "RSProx v${AppProperties.version}"
        frame.defaultCloseOperation = DO_NOTHING_ON_CLOSE
        frame.size = defaultSize
        frame.minimumSize = UIScale.scale(Dimension(800, 600))
        frame.iconImages = FlatSVGUtils.createWindowIconImages("/favicon.svg")
        if (!validFramePosition(frame)) {
            frame.setLocationRelativeTo(null)
        }
        val windowHandler =
            object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    if (closing) return
                    val confirmed =
                        !service.hasAliveProcesses() ||
                            JOptionPane.showConfirmDialog(
                                frame,
                                "Are you sure you want to exit?",
                                "Exit",
                                JOptionPane.YES_NO_OPTION,
                            ) == JOptionPane.YES_OPTION
                    if (confirmed) {
                        closing = true
                        automaticCaptureEnabled = false
                        observationGeneration++
                        captureTaskbar.clear()
                        MacCaptureSetupPrompt.stop(frame)
                        frame.isEnabled = false
                        frame.title += " — Closing…"
                        thread(name = "RSProx shutdown") {
                            try {
                                recordingCatalog.close()
                            } finally {
                                try {
                                    service.safeShutdown()
                                } finally {
                                    exitProcess(0)
                                }
                            }
                        }
                    }
                }

                override fun windowStateChanged(e: WindowEvent) {
                    service.setAppMaximized(e.newState == JFrame.MAXIMIZED_BOTH)
                }
            }

        frame.addWindowListener(windowHandler)
        frame.addWindowStateListener(windowHandler)

        frame.addComponentListener(
            object : ComponentAdapter() {
                override fun componentResized(e: ComponentEvent) {
                    if (frame.extendedState == JFrame.NORMAL) {
                        service.setAppSize(e.component.width, e.component.height)
                    }
                }

                override fun componentMoved(e: ComponentEvent) {
                    if (frame.extendedState == JFrame.NORMAL) {
                        service.setAppPosition(e.component.x, e.component.y)
                    }
                }
            },
        )

        // Configure the app content.
        val content = JPanel()
        content.layout = MigLayout("gap 0, ins 0, hidemode 3", "[fill, grow][]", "[fill, grow][fill]")
        content.border = BorderFactory.createEmptyBorder()
        content.add(createSessionsPanelContainer())
        content.add(createSideBar(), "wrap")
        content.add(statusBar, "spanx 2")
        frame.contentPane = content

        // Configure the app menu bar.
        setupMenuBar()

        frame.transferHandler =
            FileDropHandler(
                service,
                transcriptionManager,
                openReplay = { openReplayDump(it) },
            )
    }

    public fun start() {
        frame.isVisible = true
        if (service.isAutomaticCaptureEnabled()) applyAutomaticCapture(true, interactive = false)
        recordingCatalog.start()
        thread(isDaemon = true, name = "proxy-target-refresh") {
            if (service.refreshProxyTargetSources()) {
                SwingUtilities.invokeLater { launchBar.reloadProxyTargets() }
            }
        }
        SwingUtilities.invokeLater {
            if (frame.isShowing && !service.hasSeenSponsorshipMessage()) {
                val dialog = SponsorshipDialog(frame)
                dialog.addWindowListener(
                    object : WindowAdapter() {
                        override fun windowOpened(e: WindowEvent) {
                            service.markSponsorshipMessageShown()
                        }
                    },
                )
                dialog.isVisible = true
            }
        }
    }

    private fun setAutomaticCapture(enabled: Boolean) {
        try {
            service.setAutomaticCaptureEnabled(enabled)
        } catch (_: Exception) {
            homePanel.setAutomaticCaptureEnabled(!enabled)
            Dialogs.showError(
                frame,
                "Automatic capture",
                "Could not save the capture setting. Check that RSProx's data folder is writable and has free space.",
            )
            return
        }
        applyAutomaticCapture(enabled, interactive = true)
    }

    private fun applyAutomaticCapture(
        enabled: Boolean,
        interactive: Boolean,
    ) {
        check(SwingUtilities.isEventDispatchThread())
        automaticCaptureEnabled = enabled
        captureTaskbar.clear()
        statusBar.automaticCaptureEnabled(enabled)
        val generation = ++observationGeneration
        if (enabled) {
            MacCaptureSetupPrompt.start(frame, statusBar::updateMacCaptureSetup, showIncomplete = interactive)
            if (interactive && System.getProperty("os.name") == "Linux") {
                SwingUtilities.invokeLater {
                    if (isCurrentObservation(generation)) LinuxCapturePermissionDialog.show(frame)
                }
            }
        } else {
            MacCaptureSetupPrompt.stop(frame)
            statusBar.clearMacCaptureSetup()
        }
        observationExecutor.execute {
            service.stopClientObservation()
            if (isCurrentObservation(generation)) startClientObservation(generation)
        }
    }

    private fun isCurrentObservation(generation: Long): Boolean =
        automaticCaptureEnabled && observationGeneration == generation

    private fun startClientObservation(generation: Long) {
        service.startClientObservation capture@{ client, stop ->
            var panel: SessionPanel? = null
            SwingUtilities.invokeAndWait {
                if (isCurrentObservation(generation)) {
                    panel = sessionsPanel.createObservedSession(client, stop).also(captureTaskbar::register)
                }
            }
            val session = panel
            if (session == null) {
                stop()
                return@capture object : ObservationListener {
                    override fun status(
                        status: ObservationStatus,
                        message: String,
                    ) {}

                    override fun event(event: ObservationEvent) {}

                    override fun close() {}
                }
            }
            val listener =
                if (client.type.isRs3) {
                    service.createObservedRs3Session(
                        client,
                        session.rs3ObservationMonitor(),
                        session::observationStatus,
                        stop,
                        session::observationDiagnostic,
                    )
                } else {
                    service.createObservedSession(
                        session.observationMonitor(),
                        session::observationStatus,
                        client.type,
                        session::observationDiagnostic,
                        stop,
                    )
                }
            object : ObservationListener by listener {
                override fun diagnostic(diagnostic: ObservationDiagnostic) {
                    session.observationDiagnostic(diagnostic)
                    if (diagnostic.macHelperMissing != null) {
                        SwingUtilities.invokeLater {
                            if (isCurrentObservation(generation)) MacCaptureSetupPrompt.permissionRequired(frame)
                        }
                    }
                }

                override fun event(event: ObservationEvent) {
                    session.observationDiagnostics?.event(event)
                    listener.event(event)
                }

                override fun close() {
                    try {
                        listener.close()
                    } finally {
                        session.observationStatus(ObservationStatus.STOPPED, "Capture stopped.")
                    }
                }
            }
        }
    }

    private fun showCaptureSetup() {
        val os = System.getProperty("os.name")
        if (os != "Linux" && !os.startsWith("Mac")) return
        if (!automaticCaptureEnabled) {
            sessionsPanel.showHomePanel()
            homePanel.focusAutomaticCapture()
            return
        }
        when {
            os.startsWith("Mac") -> MacCapturePermissionDialog.show(frame)
            os == "Linux" -> LinuxCapturePermissionDialog.show(frame, showStatus = true)
        }
    }

    internal fun captureStatusChanged(
        session: SessionPanel,
        status: ObservationStatus,
    ) = captureTaskbar.update(session, status)

    internal fun captureSessionClosed(session: SessionPanel) = captureTaskbar.remove(session)

    private fun setupMenuBar() {
        val menuBar = FlatMenuBar()
        menuBar.createFileMenu()
        menuBar.createThemes()
        menuBar.createHelpItems()
        frame.jMenuBar = menuBar
    }

    private fun showConsole() {
        consoleDialog?.takeIf { it.isDisplayable }?.let {
            it.toFront()
            return
        }
        val dialog = ConsoleDialog(frame, ApplicationConsole.output)
        consoleDialog = dialog
        dialog.isVisible = true
    }

    private fun showUpdateHistory() {
        val dialog =
            updateHistoryDialog?.takeIf { it.isDisplayable }
                ?: try {
                    UpdateHistoryDialog(frame, homePanel::markUpdateHistoryRead).also { updateHistoryDialog = it }
                } catch (_: Exception) {
                    Dialogs.showError(
                        frame,
                        "Update history",
                        "Update history could not be loaded from this RSProx build.",
                    )
                    return
                }
        dialog.isVisible = true
        dialog.toFront()
    }

    private fun FlatMenuBar.createFileMenu() {
        add(
            JMenu("File").apply {
                mnemonic = 'F'.code

                add(JMenuItem("Transcript Editor…").apply { addActionListener { TranscriptEditor.configure(frame) } })

                val openBinaryLogsFolder = JMenuItem("Open Binary Logs Folder")
                openBinaryLogsFolder.mnemonic = 'O'.code
                openBinaryLogsFolder.addActionListener {
                    this@App.openBinaryLogsFolder()
                }
                add(openBinaryLogsFolder)

                val openErrorLogsFolder = JMenuItem("Open Error Logs Folder")
                openErrorLogsFolder.mnemonic = '1'.code
                openErrorLogsFolder.addActionListener {
                    this@App.openErrorLogsFolder()
                }
                add(openErrorLogsFolder)

                if (System.getProperty("os.name").startsWith("Mac")) {
                    add(
                        JMenuItem("Capture permissions…").apply {
                            addActionListener {
                                showCaptureSetup()
                            }
                        },
                    )
                }

                addSeparator()

                val exitItem = JMenuItem("Exit")
                exitItem.mnemonic = 'X'.code
                exitItem.accelerator = KeyStroke.getKeyStroke("alt F4")
                exitItem.addActionListener {
                    frame.dispatchEvent(WindowEvent(frame, WindowEvent.WINDOW_CLOSING))
                }

                add(exitItem)
            },
        )
    }

    private fun FlatMenuBar.createThemes() {
        val menu = JMenu("Themes")
        menu.mnemonic = 'T'.code

        menu.add(
            JMenuItem("RuneLite (default)").apply {
                addActionListener {
                    service.setAppTheme("RuneLite")
                    AppThemes.applyTheme("RuneLite")
                }
            },
        )

        AppThemes.THEMES.forEach {
            val name = it.name
            menu.add(
                JMenuItem(name).apply {
                    addActionListener {
                        service.setAppTheme(name)
                        AppThemes.applyTheme(name)
                    }
                },
            )
        }

        add(menu)
    }

    private fun FlatMenuBar.createHelpItems() {
        add(
            JMenu("Help").apply {
                mnemonic = 'H'.code
                add(JMenuItem("Update history…").apply { addActionListener { showUpdateHistory() } })
                add(JMenuItem("Console").apply { addActionListener { showConsole() } })
                val os = System.getProperty("os.name")
                if (os == "Linux" || os.startsWith("Mac")) {
                    add(
                        JMenuItem("Capture…").apply {
                            addActionListener { showCaptureSetup() }
                        },
                    )
                }
                addSeparator()
                val aboutItem = JMenuItem("About")
                aboutItem.accelerator = KeyStroke.getKeyStroke("F1")
                aboutItem.mnemonic = 'A'.code
                aboutItem.addActionListener {
                    val dialog = AboutDialog(frame)
                    dialog.isVisible = true
                }
                add(aboutItem)
            },
        )
    }

    private fun createSideBar(): SideBar {
        sideBar =
            SideBar().apply {
                addButton(
                    AppIcons.Settings,
                    "Settings",
                    SettingsSidePanel(service.settingsStore, sessionsPanel::transcriptPresentationChanged),
                )
                addButton(
                    AppIcons.Filter,
                    "Filters",
                    FiltersSidePanel(service, sessionsPanel::transcriptPresentationChanged),
                )
                @Suppress("LiftReturnOrAssignment")
                try {
                    selectedIndex = service.getFiltersStatus()
                } catch (_: IndexOutOfBoundsException) {
                    // Fall back to the first tab; this can only happen in development of a new tab
                    // on another branch (and switching to an older branch). Avoids crashing the app
                    // entirely and allows normal usage without needing to edit the config files.
                    selectedIndex = 0
                }
            }
        return sideBar
    }

    private fun createSessionsPanelContainer() =
        JPanel().apply {
            layout = MigLayout("ins 0, gap 0", "[fill, grow]", "[fill, grow]")
            add(createSessionWorkspacePanel(), "grow, push")
        }

    private fun createSessionWorkspacePanel(): JPanel {
        homePanel =
            HomePanel(
                launchBar = launchBar,
                osrsRevisions = service.decoderLoader.supportedRevisions,
                onBrowseRecordings = { openRecordingsPanel() },
                onOpenLogs = { openBinaryLogsFolder() },
                onReportBug = { openUrl(BUG_REPORT_URI) },
                onUpdateHistory = ::showUpdateHistory,
                automaticCaptureEnabled = service.isAutomaticCaptureEnabled(),
                onAutomaticCapture = ::setAutomaticCapture,
            )
        sessionsPanel.installHomePanel(homePanel)
        sessionsPanel.installReplayPanel(replayPanel)
        sessionWorkspacePanel.add(sessionsPanel, SESSIONS_VIEW)
        refreshSessionWorkspace()
        return sessionWorkspacePanel
    }

    public fun refreshSessionWorkspace() {
        sessionWorkspaceLayout.show(sessionWorkspacePanel, SESSIONS_VIEW)
    }

    private fun openReplayPanel() {
        sessionsPanel.showReplayPanel()
    }

    private fun openRecordingsPanel() {
        sessionsPanel.showRecordingsPanel(recordingsPanel)
    }

    private fun openReplayDump(path: Path) {
        openReplayPanel()
        replayPanel.openReplayFile(path)
    }

    private fun openBinaryLogsFolder() {
        openFolder(BINARY_PATH, "You have not created any logs yet.")
    }

    private fun openErrorLogsFolder() {
        openFolder(ERROR_LOGS_PATH, "You have not had any error logs yet.")
    }

    private fun openFolder(
        path: Path,
        missingMessage: String,
    ) {
        val file = path.toFile()
        if (file.exists()) {
            Desktop.getDesktop().open(file)
        } else {
            JOptionPane.showMessageDialog(
                frame,
                missingMessage,
                "Error",
                JOptionPane.ERROR_MESSAGE,
            )
        }
    }

    private fun openUrl(uri: URI) {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(uri)
        }
    }

    /**
     * Checks if the frame intersects with any screen device. If the function returns false, the window
     * is completely outside the device's visible area, meaning the user would not be able to interact
     * with the window.
     */
    private fun validFramePosition(frame: JFrame): Boolean {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.any { device ->
            device.defaultConfiguration.bounds.intersects(frame.bounds)
        }
    }

    private fun installFileChooserStateStore() {
        if (SystemFileChooser.getStateStore() != null) {
            return
        }
        val preferences = Preferences.userNodeForPackage(App::class.java).node("fileChooser")
        SystemFileChooser.setStateStore(
            object : SystemFileChooser.StateStore {
                override fun get(
                    key: String,
                    def: String?,
                ): String? = preferences.get(key, def)

                override fun put(
                    key: String,
                    value: String?,
                ) {
                    if (value == null) {
                        preferences.remove(key)
                    } else {
                        preferences.put(key, value)
                    }
                }
            },
        )
    }

    public companion object {
        public val service: ProxyService = ProxyService(ByteBufAllocator.DEFAULT, ApplicationConsole::forwardChild)
        private val BUG_REPORT_URI: URI = URI("https://github.com/blurite/rsprox/issues/new")
        private const val SESSIONS_VIEW: String = "sessions"
    }
}
