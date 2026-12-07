package net.rsprox.gui.sessions

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatTabbedPane
import net.rsprox.gui.App
import net.rsprox.gui.AppIcons
import net.rsprox.gui.ReplayPanel
import net.rsprox.observer.ObservedClient
import net.rsprox.proxy.target.ProxyTargetConfig
import net.rsprox.shared.account.JagexCharacter
import java.awt.BorderLayout
import java.awt.Component
import java.awt.Dimension
import java.awt.Insets
import java.awt.event.HierarchyEvent
import javax.swing.BorderFactory
import javax.swing.Icon
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.SwingUtilities

public class SessionsPanel(
    private val app: App,
) : FlatTabbedPane() {
    private var counter = 0
    private val rs3LaunchWarning = Rs3LaunchWarning()
    private var homeComponent: Component? = null
    private var replayComponent: ReplayPanel? = null
    private var transcriptRefreshQueued = false
    private var refreshShiftPreview = false
    private var shiftHeld = false
    private val shiftPreview =
        TranscriptShiftPreview(
            acceptsSource = { source ->
                isShowing && SwingUtilities.getWindowAncestor(this) === SwingUtilities.getWindowAncestor(source)
            },
        ) { held ->
            shiftHeld = held
            updateShiftPreview()
        }

    init {
        isTabsClosable = true
        isHasFullBorder = false
        border = BorderFactory.createEmptyBorder()
        trailingComponent = createHomeButtonContainer()
        addChangeListener {
            SwingUtilities.invokeLater {
                updateShiftPreview()
                (selectedComponent as? SessionPanel)?.refreshTranscriptIfNeeded()
                refreshSelectedSessionMetrics()
            }
        }
        addHierarchyListener { event ->
            if (event.changeFlags and HierarchyEvent.SHOWING_CHANGED.toLong() != 0L && !isShowing) shiftPreview.reset()
        }
    }

    override fun addNotify() {
        super.addNotify()
        shiftPreview.install()
    }

    override fun removeNotify() {
        shiftPreview.uninstall()
        super.removeNotify()
    }

    private fun updateShiftPreview() {
        val selected = selectedComponent
        for (i in 0 until tabCount) {
            val panel = getComponentAt(i) as? SessionPanel ?: continue
            panel.revealFilteredPackets(isShowing && shiftHeld && panel === selected)
        }
    }

    internal fun transcriptFiltersChanged() {
        requestTranscriptRefresh(includeShiftPreview = false)
    }

    internal fun transcriptSettingsChanged() {
        requestTranscriptRefresh(includeShiftPreview = true)
    }

    private fun requestTranscriptRefresh(includeShiftPreview: Boolean) {
        if (includeShiftPreview) refreshShiftPreview = true
        if (transcriptRefreshQueued) return
        transcriptRefreshQueued = true
        SwingUtilities.invokeLater {
            transcriptRefreshQueued = false
            val includePreview = refreshShiftPreview
            refreshShiftPreview = false
            for (i in 0 until tabCount) {
                (getComponentAt(i) as? SessionPanel)?.transcriptViewChanged(includePreview)
            }
        }
    }

    public fun installHomePanel(component: Component) {
        if (homeComponent != null) {
            return
        }
        homeComponent = component
        addTab("", null, component, "Start a new session")
        val homeIndex = indexOfComponent(component)
        setTabClosable(homeIndex, false)
        setMinimumTabWidth(homeIndex, 0)
        setMaximumTabWidth(homeIndex, 0)
        setTabInsets(homeIndex, Insets(0, 0, 0, 0))
        setTabComponentAt(
            homeIndex,
            JPanel().apply {
                isOpaque = false
                preferredSize = Dimension(0, 0)
                minimumSize = preferredSize
                maximumSize = preferredSize
            },
        )
        selectedComponent = component
    }

    public fun installReplayPanel(component: ReplayPanel) {
        if (replayComponent != null) {
            return
        }
        replayComponent = component
    }

    public fun showReplayPanel() {
        val component = replayComponent ?: return
        if (indexOfComponent(component) == -1) {
            addTab("Replay", AppIcons.Run, component, "Replay binary dumps")
            setTabCloseCallback(indexOfComponent(component)) { _, _ ->
                if (component.confirmClose()) {
                    component.closeReplay()
                    val index = indexOfComponent(component)
                    if (index >= 0) removeTabAt(index)
                }
            }
        }
        selectedComponent = component
        app.refreshSessionWorkspace()
    }

    internal fun showRecordingsPanel(component: Component) {
        if (indexOfComponent(component) == -1) {
            addTab("Recordings", AppIcons.Recordings, component, "Browse saved captures")
            setTabCloseCallback(indexOfComponent(component)) { _, index -> removeTabAt(index) }
        }
        selectedComponent = component
        app.refreshSessionWorkspace()
    }

    public fun createSession(
        type: SessionType,
        character: JagexCharacter?,
        rs3Beta: Boolean = false,
        proxyTarget: ProxyTargetConfig = App.service.currentProxyTarget,
    ) {
        if (type.isRs3 && !rs3LaunchWarning.confirm(this)) return

        val session = SessionPanel(type, this, character, rs3Beta = type.isRs3 && rs3Beta, proxyTarget = proxyTarget)
        installSession(session, "Session ${++counter}", type.icon, "")
    }

    internal fun createObservedSession(
        client: ObservedClient,
        stop: () -> Unit,
    ): SessionPanel {
        check(SwingUtilities.isEventDispatchThread())
        val type =
            when (client.type) {
                net.rsprox.observer.ObservedClientType.RUNELITE -> SessionType.RuneLite
                net.rsprox.observer.ObservedClientType.HDOS -> SessionType.HDOS
                net.rsprox.observer.ObservedClientType.NATIVE -> SessionType.Native
                net.rsprox.observer.ObservedClientType.RS3_OPENGL -> SessionType.RS3
                net.rsprox.observer.ObservedClientType.RS3_VULKAN -> SessionType.RS3_VULKAN
            }
        val session = SessionPanel(this, stop, type, client)
        installSession(
            session,
            "${client.type.displayName} ${++counter}",
            type.icon,
            "Observing ${client.type.displayName} (PID ${client.identity.pid}). Closing this tab leaves the client running.",
        )
        return session
    }

    private fun installSession(
        session: SessionPanel,
        title: String,
        icon: Icon,
        tooltip: String,
    ) {
        addTab(title, icon, session, tooltip)
        selectedComponent = session
        setTabCloseCallback(tabCount - 1) { tabbedPane, tabIndex ->
            val confirm =
                !session.isActive ||
                    JOptionPane.showConfirmDialog(
                        tabbedPane,
                        "Are you sure you want to close this session?",
                        "Close Session",
                        JOptionPane.YES_NO_OPTION,
                    ) == JOptionPane.YES_OPTION
            if (confirm) {
                session.kill()
                removeTabAt(tabIndex)
            }
        }
        app.refreshSessionWorkspace()
    }

    override fun removeTabAt(index: Int) {
        super.removeTabAt(index)
        app.refreshSessionWorkspace()
    }

    public fun syncSessionMetricsInfo(panel: SessionPanel) {
        if (panel !== selectedComponent) {
            return
        }
        SwingUtilities.invokeLater(::refreshSelectedSessionMetrics)
    }

    private fun refreshSelectedSessionMetrics() {
        val statusBar = app.statusBar
        val selectedSession = selectedComponent as? SessionPanel
        val metrics = selectedSession?.metrics
        statusBar.updateObservationStatus(
            selectedSession?.observationState,
            selectedSession?.observationMessage,
            selectedSession?.observationDiagnostics,
        )
        statusBar.updateUser(metrics?.username.orEmpty())
        statusBar.updateWorld(metrics?.worldName.orEmpty())
        if (metrics == null ||
            !selectedSession.isActive ||
            (metrics.bandInPerSec == -1 && metrics.bandOutPerSec == -1)
        ) {
            statusBar.hideBandwidth()
        } else {
            statusBar.updateBandIn(metrics.bandInPerSec)
            statusBar.updateBandOut(metrics.bandOutPerSec)
        }
    }

    public fun updateTabTitle(
        sessionPanel: SessionPanel,
        username: String,
    ) {
        val index = indexOfComponent(sessionPanel)
        if (index == -1) return
        setTitleAt(index, username)
    }

    internal fun showHomePanel() {
        val component = homeComponent ?: return
        selectedComponent = component
        app.refreshSessionWorkspace()
    }

    private fun createHomeButton(): FlatButton {
        return FlatButton().apply {
            icon = AppIcons.Add
            text = "New"
            toolTipText = "New Session"
            buttonType = FlatButton.ButtonType.toolBarButton
            isContentAreaFilled = true
            isBorderPainted = false
            isFocusable = false
            horizontalAlignment = CENTER
            verticalAlignment = CENTER
            horizontalTextPosition = RIGHT
            verticalTextPosition = CENTER
            iconTextGap = 6
            preferredSize = Dimension(TAB_ACTION_BUTTON_WIDTH, TAB_ACTION_BUTTON_HEIGHT)
            minimumSize = preferredSize
            maximumSize = preferredSize
            putClientProperty(FlatClientProperties.STYLE_CLASS, "rsproxTabAction")
            addActionListener { showHomePanel() }
        }
    }

    private fun createHomeButtonContainer(): JPanel {
        val button = createHomeButton()
        return JPanel(BorderLayout()).apply {
            isOpaque = false
            preferredSize = Dimension(TAB_ACTION_CONTAINER_WIDTH, TAB_ACTION_CONTAINER_HEIGHT)
            minimumSize = preferredSize
            add(button, BorderLayout.LINE_START)
        }
    }

    private companion object {
        private const val TAB_ACTION_BUTTON_WIDTH = 62
        private const val TAB_ACTION_BUTTON_HEIGHT = 26
        private const val TAB_ACTION_CONTAINER_WIDTH = 70
        private const val TAB_ACTION_CONTAINER_HEIGHT = 32
    }
}
