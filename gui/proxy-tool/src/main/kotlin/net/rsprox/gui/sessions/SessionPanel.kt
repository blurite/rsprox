package net.rsprox.gui.sessions

import com.formdev.flatlaf.FlatLaf
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatToggleButton
import com.formdev.flatlaf.extras.components.FlatToolBar
import com.formdev.flatlaf.util.ColorFunctions
import com.github.michaelbull.logging.InlineLogger
import net.rsprox.cache.api.CacheProvider
import net.rsprox.cache.api.rs3.Rs3Gamevals
import net.rsprox.cache.api.type.ClientScriptDefinitionProvider
import net.rsprox.gui.App
import net.rsprox.gui.AppIcons
import net.rsprox.gui.components.SpecialCharacterHighlighter
import net.rsprox.gui.diagnostics.ObserverDiagnostics
import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.ObservedClient
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.downloader.JagexNativeClientDownloader
import net.rsprox.proxy.rs3.Rs3SessionMonitor
import net.rsprox.proxy.rs3.UnsupportedRs3RevisionException
import net.rsprox.proxy.rs3.gameval.Rs3GamevalLookup
import net.rsprox.proxy.target.ProxyTargetConfig
import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.account.JagexCharacter
import net.rsprox.shared.property.OmitFilteredPropertyTreeFormatter
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.PropertyFormatterCollection
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.isExcluded
import net.rsprox.shared.property.regular.GroupProperty
import net.rsprox.shared.property.regular.ListProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.symbols.SymbolDictionaryProvider
import net.rsprox.transcriber.rs3.text.Rs3PropertyFormatter
import net.rsprox.transcriber.text.RetainedTranscriptEntry
import net.rsprox.transcriber.text.RetainedTranscriptMonitor
import net.rsprox.transcriber.text.RetainedTranscriptView
import net.rsprox.transcriber.text.TranscriptRowKey
import org.jdesktop.swingx.JXTreeTable
import org.jdesktop.swingx.decorator.ColorHighlighter
import org.jdesktop.swingx.decorator.HighlightPredicate
import org.jdesktop.swingx.search.TableSearchable
import org.jdesktop.swingx.treetable.AbstractMutableTreeTableNode
import org.jdesktop.swingx.treetable.DefaultMutableTreeTableNode
import java.awt.BorderLayout
import java.awt.Color
import java.awt.FlowLayout
import java.awt.event.KeyEvent
import java.text.SimpleDateFormat
import java.util.concurrent.ForkJoinPool
import javax.swing.BorderFactory
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.ScrollPaneConstants
import javax.swing.SwingUtilities
import javax.swing.tree.TreePath
import kotlin.time.measureTime

public class SessionPanel private constructor(
    public val type: SessionType,
    private val sessionsPanel: SessionsPanel,
    character: JagexCharacter?,
    private val rs3Beta: Boolean,
    private val stopObservation: (() -> Unit)?,
    private val proxyTarget: ProxyTargetConfig = App.service.currentProxyTarget,
    observedClient: ObservedClient? = null,
) : JPanel() {
    public constructor(
        type: SessionType,
        sessionsPanel: SessionsPanel,
        character: JagexCharacter?,
        rs3Beta: Boolean = false,
        proxyTarget: ProxyTargetConfig = App.service.currentProxyTarget,
    ) : this(type, sessionsPanel, character, rs3Beta, null, proxyTarget)

    internal constructor(
        sessionsPanel: SessionsPanel,
        stop: () -> Unit,
        type: SessionType,
        client: ObservedClient,
    ) : this(
        type,
        sessionsPanel,
        null,
        false,
        stop,
        observedClient = client,
    )

    internal val observationDiagnostics = observedClient?.let { ObserverDiagnostics(it.type, it.identity.pid) }

    internal var observationState: ObservationStatus? =
        if (stopObservation !=
            null
        ) {
            ObservationStatus.PREPARING
        } else {
            null
        }
        private set
    internal var observationMessage: String? =
        if (stopObservation !=
            null
        ) {
            "Connecting traffic capture to ${type.displayName}."
        } else {
            null
        }
        private set

    @Volatile private var disposed = false
    private val treeTable = JXTreeTable()
    private val tableModel = LiveTranscriptModel()
    private val root = DefaultMutableTreeTableNode("Root")
    private val history = LiveTranscriptHistory(tableModel, root)
    private val transcriptUpdates = LiveTranscriptUpdates()
    private val capturedPackets = ArrayDeque<CapturedPacket>()
    private val historyWeightLimit = if (type.isRs3) 50_000 else 20_000
    private val historyTrimTarget = historyWeightLimit * 4 / 5
    private var capturedWeight = 0
    private val showFilteredButton = FlatToggleButton()
    private var previewHeld = false
    private var showingFilteredPackets = false
    private var transcriptRefreshNeeded = false
    private val scrollPane: LiveTranscriptScrollPane
    private val transcriptViewport: LiveTranscriptViewport
    public var metrics: SessionMetrics = SessionMetrics()

    @Volatile
    private var paused = false
    private var streamNode: StreamTreeTableNode? = null
    private var rs3Connected = false
    public val isActive: Boolean
        get() = if (type.isRs3) rs3Connected else streamNode != null
    private var portNumber: Int = -1
    private val launchProgress = if (type.isRs3 && stopObservation == null) Rs3LaunchProgressPanel() else null

    private var rs3ClientScripts = ClientScriptDefinitionProvider.EMPTY
    private var rs3Gamevals = Rs3Gamevals.EMPTY
    private var rs3Formatter =
        Rs3PropertyFormatter.create(App.service.settingsStore, Rs3GamevalLookup(rs3Gamevals)) { id ->
            rs3ClientScripts.getClientScriptDefinition(id)
        }

    init {
        layout = BorderLayout()

        tableModel.setColumnIdentifiers(listOf("Protocol", "Content"))
        tableModel.setRoot(root)

        treeTable.treeTableModel = tableModel

        treeTable.isEditable = false
        treeTable.rowSelectionAllowed = true
        treeTable.isDoubleBuffered = true
        treeTable.isColumnControlVisible = true
        treeTable.isLargeModel = true
        treeTable.searchable = TableSearchable(treeTable)
        treeTable.autoResizeMode = JXTreeTable.AUTO_RESIZE_LAST_COLUMN

        treeTable.columnModel.getColumn(0).apply {
            minWidth = 150
            maxWidth = 250
            preferredWidth = 200
            width = preferredWidth
        }

        val highlighter = ColorHighlighter(HighlightPredicate.ODD, getOddRowColor(), null)
        treeTable.addHighlighter(highlighter)
        val revealedPredicate =
            HighlightPredicate { _, cell ->
                val row = treeTable.getPathForRow(cell.row)?.lastPathComponent as? MessageTreeTableNode
                row?.revealed == true
            }
        val revealedHighlighter =
            ColorHighlighter(revealedPredicate).apply {
                foreground = ColorFunctions.mix(treeTable.foreground, treeTable.background, 0.6f)
                selectedForeground =
                    ColorFunctions.mix(treeTable.selectionForeground, treeTable.selectionBackground, 0.75f)
            }
        treeTable.addHighlighter(revealedHighlighter)
        treeTable.addHighlighter(SpecialCharacterHighlighter())

        treeTable.addPropertyChangeListener { evt ->
            if ("UI" == evt.propertyName) {
                highlighter.background = getOddRowColor()
                revealedHighlighter.foreground = ColorFunctions.mix(treeTable.foreground, treeTable.background, 0.6f)
                revealedHighlighter.selectedForeground =
                    ColorFunctions.mix(treeTable.selectionForeground, treeTable.selectionBackground, 0.75f)
                treeTable.repaint()
            }
        }

        treeTable.expandAll()
        scrollPane =
            LiveTranscriptScrollPane().apply {
                border = BorderFactory.createEmptyBorder()
                viewportBorder = BorderFactory.createEmptyBorder()
                verticalScrollBarPolicy = ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS
                verticalScrollBar.unitIncrement = 16
                setViewportView(treeTable)
            }
        transcriptViewport =
            LiveTranscriptViewport(treeTable, scrollPane) { path ->
                restoreTranscriptPath(path) ?: nearestTranscriptPath(path)
            }
        scrollPane.beforeWheelScroll = transcriptViewport::beforeUserScroll
        add(scrollPane, BorderLayout.CENTER)
        launchProgress?.let { add(it, BorderLayout.NORTH) }

        val toolbar = FlatToolBar()
        toolbar.layout = FlowLayout(FlowLayout.CENTER)
        toolbar.isFloatable = false
        toolbar.isRollover = true

        // pause and resume buttons
        val pauseButton = FlatButton()
        pauseButton.buttonType = FlatButton.ButtonType.toolBarButton
        pauseButton.icon = AppIcons.Pause
        pauseButton.selectedIcon = AppIcons.Resume
        pauseButton.isSelected = paused
        pauseButton.toolTipText = if (paused) "Resume" else "Pause"
        pauseButton.addActionListener {
            paused = !paused
            transcriptUpdates.discardPending()
            pauseButton.isSelected = paused
            pauseButton.toolTipText = if (paused) "Resume" else "Pause"
        }
        toolbar.add(pauseButton)

        val clearAllButton = FlatButton()
        clearAllButton.buttonType = FlatButton.ButtonType.toolBarButton
        clearAllButton.icon = AppIcons.Delete
        clearAllButton.toolTipText = "Clear all"
        clearAllButton.addActionListener {
            transcriptUpdates.discardPending()
            capturedPackets.clear()
            capturedWeight = 0
            transcriptViewport.followTail()
            val streamNode = this@SessionPanel.streamNode
            history.clear(streamNode)
            if (streamNode != null) {
                // Retain the node identity used by this recording's delayed callbacks.
                streamNode.tickNode = null
                treeTable.expandPath(TreePath(tableModel.getPathToRoot(streamNode)))
            }
        }
        toolbar.add(clearAllButton)

        val revealTooltip = "Show filtered-out packets (hold ${KeyEvent.getKeyText(TRANSCRIPT_PREVIEW_KEY)} to preview)"
        showFilteredButton.apply {
            buttonType = FlatButton.ButtonType.toolBarButton
            icon = AppIcons.VisibilityOff
            selectedIcon = AppIcons.Visibility
            accessibleContext.accessibleName = "Show filtered-out packets"
            toolTipText = revealTooltip
            addActionListener {
                toolTipText = if (isSelected) "Hide filtered-out packets" else revealTooltip
                updateFilteredPacketVisibility()
            }
        }
        toolbar.add(showFilteredButton)

        add(toolbar, BorderLayout.SOUTH)

        if (stopObservation == null) launchClient(character)
    }

    internal fun rs3ObservationMonitor(): Rs3SessionMonitor {
        val rs3SessionMonitor = Rs3SessionMonitor()
        rs3SessionMonitor.stateListener = { state ->
            SwingUtilities.invokeLater {
                rs3ClientScripts = state.clientScripts
                val gamevals = state.packetDefinitions?.gamevals ?: Rs3Gamevals.EMPTY
                if (rs3Gamevals !== gamevals) {
                    rs3Gamevals = gamevals
                    rs3Formatter =
                        Rs3PropertyFormatter.create(
                            App.service.settingsStore,
                            Rs3GamevalLookup(gamevals),
                        ) { id ->
                            rs3ClientScripts.getClientScriptDefinition(id)
                        }
                }
                val status = state.status
                val name = status?.name.orEmpty()
                val identityChanged =
                    metrics.username != name ||
                        metrics.userId != state.userId ||
                        metrics.userHash != state.userHash
                rs3Connected = status != null
                metrics.username = status?.name?.ifBlank { "Connected" }.orEmpty()
                metrics.userId = state.userId
                metrics.userHash = state.userHash
                metrics.worldName =
                    when {
                        status == null -> ""
                        status.world -> "World ${status.endpoint}"
                        status.endpoint <= 0 -> "Lobby"
                        else -> "Lobby ${status.endpoint}"
                    }
                metrics.bandInPerSec =
                    state.incomingBytesPerSecond.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                metrics.bandOutPerSec =
                    state.outgoingBytesPerSecond.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                if (identityChanged &&
                    name.isNotBlank() &&
                    state.userId != -1L &&
                    state.userHash != -1L
                ) {
                    App.service.updateCredentials(name, state.userId, state.userHash)
                }
                if (observationState != ObservationStatus.UNAVAILABLE) {
                    sessionsPanel.updateTabTitle(
                        this@SessionPanel,
                        status?.name?.ifBlank { "RuneScape 3" } ?: "RuneScape 3",
                    )
                }
                notifyMetricsChanged()
            }
        }
        rs3SessionMonitor.listener = { cycle, property ->
            if (!paused) {
                transcriptUpdates.submit(property) update@{
                    if (paused) return@update
                    recordPacket(
                        CapturedPacket(rs3Stream(), cycle, rs3Formatter, RS3_LOGIN_MARKER_WEIGHT, marker = property),
                    )
                }
            }
        }
        rs3SessionMonitor.retainedListener = { cycle, entry ->
            if (!paused) {
                enqueueTranscript(cycle, entry) { rs3Stream() to rs3Formatter }
            }
        }
        return rs3SessionMonitor
    }

    private fun rs3Stream(): StreamTreeTableNode {
        return streamNode ?: StreamTreeTableNode("RS3 Session").also { streamNode = it }
    }

    internal fun observationMonitor(): SessionMonitor<BinaryHeader> = UiSessionMonitor()

    internal fun observationStatus(
        status: ObservationStatus,
        message: String,
    ) {
        SwingUtilities.invokeLater {
            if (!disposed) {
                if (observationState == ObservationStatus.FAILED &&
                    status != ObservationStatus.FAILED
                ) {
                    return@invokeLater
                }
                observationState = status
                observationMessage = message
                sessionsPanel.observationStatusChanged(this, status)
                observationDiagnostics?.status(status)
                notifyMetricsChanged()
            }
        }
    }

    internal fun observationDiagnostic(diagnostic: ObservationDiagnostic) {
        SwingUtilities.invokeLater {
            if (!disposed) {
                observationDiagnostics?.diagnostic(diagnostic)
                notifyMetricsChanged()
            }
        }
    }

    private fun launchClient(character: JagexCharacter?) {
        ForkJoinPool.commonPool().submit {
            logger.info { "$type client thread: ${Thread.currentThread().name}" }
            val time =
                measureTime {
                    try {
                        when (type) {
                            SessionType.Java -> TODO()
                            SessionType.HDOS -> error("HDOS must be launched externally.")
                            SessionType.Native -> {
                                portNumber = App.service.allocatePort()
                                val target = App.service.initializeHttpServer(portNumber, proxyTarget)
                                App.service.launchNativeClient(
                                    UiSessionMonitor(),
                                    character,
                                    portNumber,
                                    target,
                                )
                            }

                            SessionType.RuneLite -> {
                                portNumber = App.service.allocatePort()
                                val target = App.service.initializeHttpServer(portNumber, proxyTarget)
                                App.service.launchRuneLiteClient(
                                    UiSessionMonitor(),
                                    character,
                                    portNumber,
                                    target,
                                )
                            }

                            SessionType.RS3, SessionType.RS3_VULKAN -> {
                                val rs3SessionMonitor = rs3ObservationMonitor()
                                val handle =
                                    App.service.launchRs3Client(
                                        rs3SessionMonitor,
                                        character,
                                        upstreamJavConfigUrl =
                                            if (rs3Beta) {
                                                if (type == SessionType.RS3_VULKAN) {
                                                    JagexNativeClientDownloader.BETA_VULKAN_RS3_JAV_CONFIG_URL
                                                } else {
                                                    JagexNativeClientDownloader.BETA_RS3_JAV_CONFIG_URL
                                                }
                                            } else if (type == SessionType.RS3_VULKAN) {
                                                JagexNativeClientDownloader.VULKAN_RS3_JAV_CONFIG_URL
                                            } else {
                                                JagexNativeClientDownloader.DEFAULT_RS3_JAV_CONFIG_URL
                                            },
                                        onProgress = { launchProgress?.update(it) },
                                        beta = rs3Beta,
                                    )
                                portNumber = handle.port
                            }
                        }
                    } catch (e: Exception) {
                        val unsupported = e as? UnsupportedRs3RevisionException
                        if (unsupported != null) {
                            logger.error {
                                "Unable to launch $type client: ${unsupported.message} " +
                                    "(protocol key ${unsupported.revision.value})."
                            }
                        } else {
                            logger.error(e) { "Unable to launch $type client" }
                        }
                        launchProgress?.finish(
                            success = false,
                            failure = e.message,
                            failureSummary = unsupported?.summary,
                        )
                        if (!type.isRs3 && proxyTarget.id != 0) {
                            SwingUtilities.invokeLater {
                                if (sessionsPanel.indexOfComponent(this@SessionPanel) >= 0) {
                                    JOptionPane.showMessageDialog(
                                        this@SessionPanel,
                                        e.message ?: "Unable to launch ${proxyTarget.name}.",
                                        "Unable to launch client",
                                        JOptionPane.ERROR_MESSAGE,
                                    )
                                }
                            }
                        }
                        return@submit
                    }
                }
            logger.info { "$type client started in $time" }
            launchProgress?.finish(success = true)
        }
    }

    public fun notifyMetricsChanged() {
        sessionsPanel.syncSessionMetricsInfo(this)
    }

    private fun getOddRowColor(): Color {
        val background = treeTable.background
        val alternateRowColor =
            if (FlatLaf.isLafDark()) {
                ColorFunctions.lighten(background, 0.05f)
            } else {
                ColorFunctions.darken(background, 0.05f)
            }
        return alternateRowColor
    }

    private fun enqueueTranscript(
        cycle: Int,
        entry: RetainedTranscriptEntry,
        context: () -> Pair<StreamTreeTableNode, OmitFilteredPropertyTreeFormatter>?,
    ) {
        val weight = entry.historyWeight
        transcriptUpdates.submit(weight) update@{
            if (paused) return@update
            val (owner, formatter) = context() ?: return@update
            recordPacket(CapturedPacket(owner, cycle, formatter, weight, entry = entry))
        }
    }

    private fun recordPacket(packet: CapturedPacket) {
        capturedPackets.addLast(packet)
        capturedWeight += packet.weight
        if (capturedWeight > historyWeightLimit) {
            transcriptViewport.beforeUpdate()
            if (type.isRs3 && App.service.settingsStore.getActive()[Setting.HIDE_RS3_LOBBY]) {
                // Lobby traffic can arrive after logout. Expire hidden lobby rows before game history.
                val entries = capturedPackets.iterator()
                while (capturedWeight > historyTrimTarget && capturedPackets.size > 1 && entries.hasNext()) {
                    val oldest = entries.next()
                    if (oldest.entry?.isRs3Lobby != true) continue
                    entries.remove()
                    removeCapturedPacket(oldest)
                }
            }
            if (capturedWeight > historyWeightLimit) {
                while (capturedWeight > historyTrimTarget && capturedPackets.size > 1) {
                    removeCapturedPacket(capturedPackets.removeFirst())
                }
            }
        }
        if (capturedPackets.lastOrNull() === packet) {
            for (node in projectPacket(packet)) appendMessageNode(packet, node)
        }
    }

    private fun removeCapturedPacket(packet: CapturedPacket) {
        capturedWeight -= packet.weight
        for (row in packet.rows) history.removePacket(row, streamNode)
        packet.rows.clear()
    }

    internal fun transcriptViewChanged() {
        transcriptRefreshNeeded = true
        refreshTranscriptIfNeeded()
    }

    internal fun refreshTranscriptIfNeeded() {
        if (transcriptRefreshNeeded && isShowing) {
            rebuildTranscript()
        }
    }

    internal fun setFilterPreviewHeld(held: Boolean) {
        previewHeld = held
        updateFilteredPacketVisibility()
    }

    private fun updateFilteredPacketVisibility() {
        val reveal = previewHeld || showFilteredButton.isSelected
        if (showingFilteredPackets == reveal) return
        showingFilteredPackets = reveal
        transcriptViewChanged()
    }

    private fun rebuildTranscript() {
        if (disposed) return
        transcriptRefreshNeeded = false
        val selection =
            treeTable.selectedRows
                .asSequence()
                .mapNotNull(treeTable::getPathForRow)
                .toList()
        val collapsed =
            (treeTable.rowCount - 1 downTo 0).mapNotNull { row ->
                val path = treeTable.getPathForRow(row) ?: return@mapNotNull null
                val node = path.lastPathComponent as AbstractMutableTreeTableNode
                path.takeIf { node.childCount > 0 && !treeTable.isExpanded(path) }
            }
        transcriptViewport.updateImmediately {
            for (packet in capturedPackets) packet.rows.clear()
            val newest = newestTranscriptRows()
            history.rebuild(streamNode) {
                for ((packet, node) in newest) appendMessageNode(packet, node)
                val current = streamNode
                if (current != null && current.parent !== root) history.insert(current, root)
            }
            treeTable.expandAll()
            for (path in collapsed) restoreTranscriptPath(path)?.let(treeTable::collapsePath)
            for (path in selection) {
                val row = restoreTranscriptPath(path)?.let(treeTable::getRowForPath) ?: continue
                if (row >= 0) treeTable.addRowSelectionInterval(row, row)
            }
        }
    }

    private fun restoreTranscriptPath(path: TreePath): TreePath? {
        val packet = (path.path.getOrNull(3) as? MessageTreeTableNode)?.packet
        if (packet != null) {
            val key = (path.lastPathComponent as? MessageTreeTableNode)?.key
            val row =
                if (key ==
                    null
                ) {
                    packet.rows.firstOrNull()
                } else {
                    packet.rows.firstNotNullOfOrNull { it.findRow(key) }
                }
            if (row != null) return TreePath(tableModel.getPathToRoot(row))
            return null
        }
        val stream = path.path.getOrNull(1) as? StreamTreeTableNode
        if (stream?.parent === root) {
            val tick = path.path.getOrNull(2) as? TickTreeTableNode
            if (tick != null) {
                for (i in 0 until stream.childCount) {
                    val replacement = stream.getChildAt(i) as TickTreeTableNode
                    if (replacement.tickNumber ==
                        tick.tickNumber
                    ) {
                        return TreePath(tableModel.getPathToRoot(replacement))
                    }
                }
            }
            if (path.pathCount == 2) return TreePath(tableModel.getPathToRoot(stream))
        }
        return null
    }

    private fun nearestTranscriptPath(path: TreePath): TreePath? {
        val tick = path.path.getOrNull(2) as? TickTreeTableNode
        val row = path.path.getOrNull(3) as? MessageTreeTableNode
        val firstInTick = if (tick != null && tick.childCount > 0) tick.getChildAt(0) as MessageTreeTableNode else null
        val packet = (row ?: firstInTick)?.packet
        if (packet != null) {
            val index = capturedPackets.indexOf(packet)
            if (index >= 0) {
                for (i in index until capturedPackets.size) {
                    val row = capturedPackets[i].rows.firstOrNull() ?: continue
                    return TreePath(tableModel.getPathToRoot(row))
                }
                for (i in index - 1 downTo 0) {
                    val row = capturedPackets[i].rows.lastOrNull() ?: continue
                    return TreePath(tableModel.getPathToRoot(row))
                }
            }
        }
        return path.parentPath?.let(::restoreTranscriptPath)
    }

    private fun newestTranscriptRows(): ArrayDeque<Pair<CapturedPacket, MessageTreeTableNode>> {
        val newest = ArrayDeque<Pair<CapturedPacket, MessageTreeTableNode>>()
        val cycles = mutableMapOf<StreamTreeTableNode, Int>()
        val current = streamNode
        // The connected stream still needs a row if it has no visible packets.
        var remaining = history.limit - if (current == null) 0 else 1
        for (packet in capturedPackets.asReversed()) {
            var groupRows = 0
            if (packet.owner !== current && packet.owner !in cycles) groupRows++
            if (cycles[packet.owner] != packet.cycle) groupRows++
            for (node in projectPacket(packet, newestFirst = true)) {
                val rows = history.countRows(node) + groupRows
                if (rows > remaining) return newest
                newest.addFirst(packet to node)
                remaining -= rows
                if (remaining == 0) return newest
                cycles[packet.owner] = packet.cycle
                groupRows = 0
            }
        }
        return newest
    }

    private fun projectPacket(
        packet: CapturedPacket,
        newestFirst: Boolean = false,
    ): Sequence<MessageTreeTableNode> {
        val view =
            packet.entry?.view(
                App.service.filterSetStore.getActive(),
                App.service.settingsStore.getActive(),
                packet.formatter,
                showingFilteredPackets,
            )
        val rows = view?.rows ?: listOf(checkNotNull(packet.marker))
        return (if (newestFirst) rows.asReversed() else rows).asSequence().mapNotNull {
            createMessageNode(packet, it, view)
        }
    }

    private fun createMessageNode(
        capture: CapturedPacket,
        property: RootProperty,
        view: RetainedTranscriptView?,
    ): MessageTreeTableNode? {
        val formatter = capture.formatter
        val previewText = getPreviewText(property, formatter)
        val rootNode =
            MessageTreeTableNode(
                previewText,
                property.prot,
                view?.rowKey(property),
                view?.wasFiltered(property) == true,
                capture,
            )
        // Build off-model, then notify Swing once instead of once per extended-info row.
        createMessageChildNodes(rootNode, property, formatter, view)
        return rootNode.takeIf(history::canRetainPacket)
    }

    private fun appendMessageNode(
        capture: CapturedPacket,
        node: MessageTreeTableNode,
    ) {
        val owner = capture.owner
        if (owner.parent !== root) addNodeAndExpand(owner, root, root.childCount)
        val tickNode = findOrCreateTickNode(capture.cycle, owner)
        addNodeAndExpand(node, tickNode, tickNode.childCount)
        capture.rows.add(node)
        if (!history.rebuilding) trimRenderedRows()
    }

    private fun trimRenderedRows() {
        history.trim(streamNode) { node ->
            val row = node as MessageTreeTableNode
            row.packet?.rows?.remove(row)
        }
    }

    private fun getPreviewText(
        property: Property,
        formatter: OmitFilteredPropertyTreeFormatter,
        indent: Int = 0,
    ): String {
        val children = property.children
        // Groups are rows even when empty; formatting them inline appends their label to the parent.
        val previewProps = children.filter { it !is GroupProperty && it.children.isEmpty() }
        val previewText =
            if (previewProps.isNotEmpty()) {
                val lines = mutableListOf<String>()
                val builder = StringBuilder()
                var count = 0
                for (child in previewProps) {
                    if (child.isExcluded()) {
                        continue
                    }
                    val linePrefix = if (count++ == 0) null else ", "
                    formatter.writeChild(child, builder, lines, indent, linePrefix)
                }
                lines.add(builder.toString())
                lines.joinToString(separator = System.lineSeparator())
            } else {
                ""
            }
        return previewText
    }

    private fun createMessageChildNodes(
        parentNode: AbstractMutableTreeTableNode,
        property: Property,
        formatter: OmitFilteredPropertyTreeFormatter,
        view: RetainedTranscriptView?,
        indent: Int = 0,
    ) {
        for (child in property.children) {
            if (child.isExcluded()) continue
            if (child !is GroupProperty && child.children.isEmpty()) continue
            when (child) {
                is GroupProperty, is ListProperty -> {
                    val previewText = getPreviewText(child, formatter, indent)
                    val groupNode =
                        MessageTreeTableNode(
                            previewText,
                            child.propertyName,
                            view?.rowKey(child),
                            view?.wasFiltered(child) == true,
                        )
                    parentNode.insert(groupNode, parentNode.childCount)
                    if (child is GroupProperty) createMessageChildNodes(groupNode, child, formatter, view, indent + 1)
                }

                else -> {
                    error("Unsupported property with children. Property type: ${child::class.simpleName}")
                }
            }
        }
    }

    private inner class UiSessionMonitor :
        SessionMonitor<BinaryHeader>,
        RetainedTranscriptMonitor {
        override val needsLegacyTranscript: Boolean = false

        private var sessionStreamNode: StreamTreeTableNode? = null
        private var lastCacheProvider: CacheProvider? = null
        private val formatter =
            OmitFilteredPropertyTreeFormatter(
                PropertyFormatterCollection.default(
                    SymbolDictionaryProvider.get(),
                    App.service.settingsStore,
                ) { this.lastCacheProvider?.get() ?: error("Cache unavailable") },
            )

        override fun forSession(header: BinaryHeader): SessionMonitor<BinaryHeader> = UiSessionMonitor()

        override fun onCacheUpdate(cacheProvider: CacheProvider) {
            this.lastCacheProvider = cacheProvider
        }

        override fun onLogin(header: BinaryHeader) {
            // Create a new root node for the logged in session.
            SwingUtilities.invokeLater {
                metrics.worldName = "World ${header.worldId}" +
                    if (header.worldActivity.isBlank()) "" else " (${header.worldActivity})"
                val streamNode = StreamTreeTableNode(header)
                addNodeAndExpand(streamNode, root, root.childCount)
                sessionStreamNode = streamNode
                this@SessionPanel.streamNode = streamNode
                trimRenderedRows()
                notifyMetricsChanged()
            }
        }

        override fun onLogout(header: BinaryHeader) {
            SwingUtilities.invokeLater {
                if (streamNode !== sessionStreamNode) return@invokeLater
                metrics.username = ""
                streamNode = null
                // Keep sessionStreamNode for final rows still queued by the worker.
                notifyMetricsChanged()
            }
        }

        override fun onIncomingBytesPerSecondUpdate(bytesPerLastSecond: Long) {
            metrics.bandInPerSec = bytesPerLastSecond.toInt()
            notifyMetricsChanged()
        }

        override fun onOutgoingBytesPerSecondUpdate(bytesPerLastSecond: Long) {
            metrics.bandOutPerSec = bytesPerLastSecond.toInt()
            notifyMetricsChanged()
        }

        override fun onNameUpdate(name: String) {
            SwingUtilities.invokeLater {
                if (streamNode !== sessionStreamNode || streamNode == null) return@invokeLater
                metrics.username = name
                sessionsPanel.updateTabTitle(this@SessionPanel, name)
                notifyMetricsChanged()
                if (metrics.userId != -1L && metrics.userHash != -1L) {
                    App.service.updateCredentials(name, metrics.userId, metrics.userHash)
                }
            }
        }

        override fun onUserInformationUpdate(
            userId: Long,
            userHash: Long,
        ) {
            metrics.userId = userId
            metrics.userHash = userHash
        }

        override fun onRetainedTranscript(
            cycle: Int,
            entry: RetainedTranscriptEntry,
        ) {
            if (paused) return
            enqueueTranscript(cycle, entry) {
                sessionStreamNode?.let { it to formatter }
            }
        }

        override fun onTranscribe(
            cycle: Int,
            property: RootProperty,
        ) {
            // The retained callback supplies the live table.
        }
    }

    private fun findOrCreateTickNode(
        tickNumber: Int,
        streamNode: StreamTreeTableNode = checkNotNull(this.streamNode),
    ): AbstractMutableTreeTableNode {
        var tickNode = streamNode.tickNode
        if (tickNode == null || tickNode.parent !== streamNode || streamNode.lastCycle != tickNumber) {
            streamNode.lastCycle = tickNumber
            tickNode = TickTreeTableNode(tickNumber)
            streamNode.tickNode = tickNode
            addNodeAndExpand(tickNode, streamNode, streamNode.childCount)
        }
        return tickNode
    }

    private fun addNodeAndExpand(
        newChild: AbstractMutableTreeTableNode,
        parent: AbstractMutableTreeTableNode,
        index: Int,
    ) {
        check(index == parent.childCount)
        if (!history.rebuilding) transcriptViewport.beforeUpdate()
        history.insert(newChild, parent)
        if (history.rebuilding) return
        treeTable.expandPath(TreePath(tableModel.getPathToRoot(parent)))
        expandNode(newChild)
    }

    private fun expandNode(node: AbstractMutableTreeTableNode) {
        if (node.childCount == 0) return
        treeTable.expandPath(TreePath(tableModel.getPathToRoot(node)))
        for (i in 0 until node.childCount) {
            expandNode(node.getChildAt(i) as AbstractMutableTreeTableNode)
        }
    }

    public fun kill() {
        disposed = true
        paused = true
        transcriptUpdates.discardPending()
        if (stopObservation != null) {
            stopObservation.invoke()
            return
        }
        if (portNumber == -1) return
        App.service.killAliveProcess(portNumber)
    }

    private companion object {
        private const val RS3_LOGIN_MARKER_WEIGHT = 5

        private class CapturedPacket(
            val owner: StreamTreeTableNode,
            val cycle: Int,
            val formatter: OmitFilteredPropertyTreeFormatter,
            val weight: Int,
            val entry: RetainedTranscriptEntry? = null,
            val marker: RootProperty? = null,
        ) {
            val rows = mutableListOf<MessageTreeTableNode>()
        }

        private class StreamTreeTableNode private constructor(
            val header: BinaryHeader?,
            val label: String?,
        ) : SessionBaseTreeTableNode() {
            var tickNode: TickTreeTableNode? = null
            var lastCycle: Int = -1

            constructor(header: BinaryHeader) : this(header, null)

            constructor(label: String) : this(null, label)

            override fun getValueAt(column: Int) =
                when (column) {
                    0 -> "Stream"
                    1 -> {
                        val h = header
                        if (h != null) {
                            "${h.worldId} (${h.worldActivity}) at ${
                                SimpleDateFormat.getTimeInstance().format(h.timestamp)
                            }"
                        } else {
                            label ?: ""
                        }
                    }

                    else -> error("Invalid column index: $column")
                }

            override fun getColumnCount() = 2
        }

        private class TickTreeTableNode(
            val tickNumber: Int,
        ) : SessionBaseTreeTableNode() {
            override fun getValueAt(column: Int) =
                when (column) {
                    0 -> "Tick $tickNumber"
                    1 -> null
                    else -> error("Invalid column index: $column")
                }

            override fun getColumnCount() = 2
        }

        private class MessageTreeTableNode(
            private val message: String,
            private val protocol: Any?,
            val key: TranscriptRowKey?,
            val revealed: Boolean,
            val packet: CapturedPacket? = null,
        ) : SessionBaseTreeTableNode() {
            fun findRow(key: TranscriptRowKey): MessageTreeTableNode? {
                if (this.key == key) return this
                for (index in 0 until childCount) {
                    val child = getChildAt(index) as MessageTreeTableNode
                    child.findRow(key)?.let { return it }
                }
                return null
            }

            override fun getValueAt(column: Int) =
                when (column) {
                    0 -> protocol?.toString()?.lowercase()
                    1 -> message
                    else -> error("Invalid column index: $column")
                }

            override fun getColumnCount() = 2
        }

        private abstract class SessionBaseTreeTableNode : AbstractMutableTreeTableNode(null, true)

        private val logger = InlineLogger()
    }
}
