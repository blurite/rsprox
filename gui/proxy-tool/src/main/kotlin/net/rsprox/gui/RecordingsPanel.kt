package net.rsprox.gui

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.util.UIScale
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.sessions.SessionType
import net.rsprox.proxy.binary.RecordingCatalog
import net.rsprox.proxy.binary.RecordingCatalogSnapshot
import net.rsprox.proxy.binary.RecordingEntry
import net.rsprox.proxy.binary.RecordingHeader
import net.rsprox.proxy.binary.RecordingWorldMembership
import net.rsprox.proxy.cli.TranscribeCommand.Companion.transcriptPath
import net.rsprox.proxy.rs3.Rs3ProtocolRevision
import net.rsprox.proxy.util.OperatingSystem
import net.rsprox.proxy.util.getOperatingSystem
import net.rsprox.proxy.util.scrollExplorerSelectionIntoView
import java.awt.BorderLayout
import java.awt.Desktop
import java.awt.event.ActionEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.math.RoundingMode
import java.nio.file.Files
import java.nio.file.Path
import java.text.DecimalFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.prefs.Preferences
import javax.swing.AbstractAction
import javax.swing.ButtonGroup
import javax.swing.JButton
import javax.swing.JLabel
import javax.swing.JMenu
import javax.swing.JMenuItem
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JPopupMenu
import javax.swing.JRadioButtonMenuItem
import javax.swing.JScrollPane
import javax.swing.JTable
import javax.swing.JTextField
import javax.swing.KeyStroke
import javax.swing.ListSelectionModel
import javax.swing.RowFilter
import javax.swing.RowSorter
import javax.swing.SortOrder
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.Timer
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener
import javax.swing.table.AbstractTableModel
import javax.swing.table.DefaultTableCellRenderer
import javax.swing.table.TableCellRenderer
import javax.swing.table.TableRowSorter
import kotlin.concurrent.thread

internal class RecordingsPanel(
    private val catalog: RecordingCatalog,
    private val onReplay: (Path) -> Unit,
    private val onTranscribe: (Path, ((Path) -> Unit)?) -> Unit,
) : JPanel(MigLayout("insets 8 12 12 12, fill, wrap 1", "[grow, fill]", "[][grow, fill][][]")) {
    private val model = RecordingsTableModel()
    private val sorter = TableRowSorter(model)
    private val table = JTable(model)
    private val search = JTextField()
    private val status = JLabel()
    private val details = JLabel(" ")
    private val preferences = Preferences.userNodeForPackage(App::class.java).node("recordings")
    private var doubleClickAction =
        preferences.get(DOUBLE_CLICK_ACTION, "").let { saved ->
            RecordingAction.entries.firstOrNull { it.name == saved } ?: RecordingAction.REPLAY
        }
    private val actions =
        mapOf(
            RecordingAction.REPLAY to
                recordingAction(RecordingAction.REPLAY) {
                    withSelectedRecording(onReplay)
                },
            RecordingAction.TRANSCRIBE to
                recordingAction(RecordingAction.TRANSCRIBE) {
                    for (entry in selectedEntries().filter { it.canOpenRecording() }) {
                        withExistingFile(catalog.pathFor(entry)) { onTranscribe(it, null) }
                    }
                },
            RecordingAction.TRANSCRIBE_AND_OPEN to
                recordingAction(RecordingAction.TRANSCRIBE_AND_OPEN) {
                    withSelectedRecording { path -> onTranscribe(path, ::openTranscript) }
                },
            RecordingAction.OPEN_TRANSCRIPT to
                recordingAction(RecordingAction.OPEN_TRANSCRIPT) {
                    selectedEntries().singleOrNull()?.let { entry ->
                        openTranscript(transcriptPath(catalog.pathFor(entry)))
                    }
                },
            RecordingAction.SHOW_IN_FOLDER to
                recordingAction(RecordingAction.SHOW_IN_FOLDER) {
                    withSelectedRecording { path ->
                        fileAction("Unable to select the recording in the file manager") { revealRecording(path) }
                    }
                },
        )
    private val recordingMenu by lazy { createRecordingMenu() }
    private val timer = Timer(750) { if (isShowing) refresh() }
    private var lastSnapshot: RecordingCatalogSnapshot? = null

    init {
        search.putClientProperty(
            FlatClientProperties.PLACEHOLDER_TEXT,
            "Search character, world, activity, or filename",
        )
        search.accessibleContext.accessibleName = "Search recordings"
        search.inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearSearch")
        search.actionMap.put(
            "clearSearch",
            object : AbstractAction() {
                override fun actionPerformed(event: ActionEvent) {
                    search.text = ""
                }
            },
        )
        search.document.addDocumentListener(
            object : DocumentListener {
                override fun insertUpdate(e: DocumentEvent) = filter()

                override fun removeUpdate(e: DocumentEvent) = filter()

                override fun changedUpdate(e: DocumentEvent) = filter()
            },
        )

        table.rowSorter = sorter
        sorter.sortKeys = listOf(RowSorter.SortKey(RecordingsTableModel.STARTED, SortOrder.DESCENDING))
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION)
        table.fillsViewportHeight = true
        table.rowHeight = UIScale.scale(25)
        table.columnModel.getColumn(RecordingsTableModel.GAME).apply {
            cellRenderer = gameRenderer()
            minWidth = UIScale.scale(52)
            maxWidth = UIScale.scale(64)
        }
        table.columnModel.getColumn(RecordingsTableModel.STARTED).cellRenderer = formattedLong(::formatStart)
        table.columnModel.getColumn(RecordingsTableModel.DURATION).cellRenderer = formattedLong(::formatDuration)
        table.columnModel.getColumn(RecordingsTableModel.WORLD).cellRenderer = worldRenderer()
        for ((column, width) in listOf(58, 160, 92, 130, 170, 160).withIndex()) {
            val alignment =
                when (column) {
                    RecordingsTableModel.GAME -> SwingConstants.CENTER
                    RecordingsTableModel.DURATION -> SwingConstants.TRAILING
                    else -> SwingConstants.LEADING
                }
            table.columnModel.getColumn(column).apply {
                preferredWidth = UIScale.scale(width)
                (cellRenderer as? JLabel)?.horizontalAlignment = alignment
                headerRenderer =
                    TableCellRenderer { table, value, selected, focused, row, viewColumn ->
                        table.tableHeader.defaultRenderer
                            .getTableCellRendererComponent(table, value, selected, focused, row, viewColumn)
                            .apply { if (this is JLabel) horizontalAlignment = alignment }
                    }
            }
        }
        table.selectionModel.addListSelectionListener { if (!it.valueIsAdjusting) updateActions() }
        table.addMouseListener(
            object : MouseAdapter() {
                override fun mousePressed(e: MouseEvent) = showRecordingMenu(e)

                override fun mouseReleased(e: MouseEvent) = showRecordingMenu(e)

                override fun mouseClicked(e: MouseEvent) {
                    if (SwingUtilities.isLeftMouseButton(e) && e.clickCount == 2 && table.rowAtPoint(e.point) >= 0) {
                        updateActions()
                        val action = actions.getValue(doubleClickAction)
                        if (action.isEnabled) {
                            action.actionPerformed(
                                ActionEvent(table, ActionEvent.ACTION_PERFORMED, doubleClickAction.name),
                            )
                        } else if (doubleClickAction == RecordingAction.OPEN_TRANSCRIPT) {
                            JOptionPane.showMessageDialog(
                                this@RecordingsPanel,
                                "Transcribe this recording first.",
                                "Recordings",
                                JOptionPane.INFORMATION_MESSAGE,
                            )
                        }
                    }
                }
            },
        )

        add(search)
        add(JScrollPane(table))
        add(
            JPanel(BorderLayout(UIScale.scale(12), 0)).apply {
                add(details, BorderLayout.CENTER)
                add(status, BorderLayout.LINE_END)
            },
        )
        add(
            JPanel(MigLayout("insets 0, gap 6", "[][][][][]")).apply {
                actions.values.forEach { add(JButton(it)) }
            },
        )
        refresh()
    }

    override fun addNotify() {
        super.addNotify()
        refresh()
        timer.start()
    }

    override fun removeNotify() {
        timer.stop()
        super.removeNotify()
    }

    private fun createRecordingMenu(): JPopupMenu =
        JPopupMenu().apply {
            actions.values.forEach { add(JMenuItem(it)) }
            addSeparator()
            add(
                JMenu("Double-Click Action").apply {
                    val choices = ButtonGroup()
                    for (recordingAction in RecordingAction.entries) {
                        val choice = JRadioButtonMenuItem(recordingAction.label, recordingAction == doubleClickAction)
                        choice.addActionListener {
                            doubleClickAction = recordingAction
                            preferences.put(DOUBLE_CLICK_ACTION, recordingAction.name)
                        }
                        choices.add(choice)
                        add(choice)
                    }
                },
            )
        }

    private fun showRecordingMenu(event: MouseEvent) {
        if (!event.isPopupTrigger) return
        val row = table.rowAtPoint(event.point)
        if (row < 0) return
        if (!table.isRowSelected(row)) table.setRowSelectionInterval(row, row)
        updateActions()
        recordingMenu.show(table, event.x, event.y)
    }

    private fun worldRenderer(): DefaultTableCellRenderer =
        object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(
                table: JTable,
                value: Any?,
                isSelected: Boolean,
                hasFocus: Boolean,
                row: Int,
                column: Int,
            ): java.awt.Component {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column)
                val membership = model.entries[table.convertRowIndexToModel(row)].header?.membership
                icon =
                    when (membership) {
                        RecordingWorldMembership.MEMBERS -> AppIcons.MembersWorld
                        RecordingWorldMembership.FREE_TO_PLAY -> AppIcons.FreeToPlayWorld
                        else -> null
                    }
                toolTipText =
                    when (membership) {
                        RecordingWorldMembership.MEMBERS -> "Members world"
                        RecordingWorldMembership.FREE_TO_PLAY -> "Free-to-play world"
                        else -> null
                    }
                getAccessibleContext().accessibleName = listOfNotNull(value?.toString(), toolTipText).joinToString(", ")
                return this
            }
        }

    private fun refresh() {
        val snapshot = catalog.snapshot
        if (snapshot !== lastSnapshot) {
            lastSnapshot = snapshot
            if (snapshot.entries != model.entries) {
                val selection = selectedEntries().mapTo(mutableSetOf(), RecordingEntry::relativePath)
                table.selectionModel.valueIsAdjusting = true
                try {
                    table.clearSelection()
                    model.entries = snapshot.entries
                    for ((modelRow, entry) in model.entries.withIndex()) {
                        if (entry.relativePath !in selection) continue
                        val viewRow = table.convertRowIndexToView(modelRow)
                        if (viewRow >= 0) table.addRowSelectionInterval(viewRow, viewRow)
                    }
                } finally {
                    table.selectionModel.valueIsAdjusting = false
                }
            }
            updateStatus()
        }
        updateActions()
    }

    private fun filter() {
        val query = search.text.trim()
        sorter.rowFilter =
            if (query.isEmpty()) {
                null
            } else {
                object : RowFilter<RecordingsTableModel, Int>() {
                    override fun include(entry: Entry<out RecordingsTableModel, out Int>): Boolean {
                        val recording = model.entries[entry.identifier]
                        val header = recording.header
                        return listOfNotNull(
                            recording.relativePath,
                            recording.displayName,
                            header?.worldId?.toString(),
                            header?.worldActivity,
                            header?.worldHost,
                            header?.gameLabel(),
                            if (header?.membership == RecordingWorldMembership.MEMBERS) "Members" else null,
                            if (header?.membership ==
                                RecordingWorldMembership.FREE_TO_PLAY
                            ) {
                                "Free-to-play F2P"
                            } else {
                                null
                            },
                        ).any { it.contains(query, ignoreCase = true) }
                    }
                }
            }
        updateStatus()
        updateActions()
    }

    private fun updateStatus() {
        val snapshot = lastSnapshot ?: return
        val pending = snapshot.entries.count { it.serverTicks == null && it.issue == null }
        status.text =
            when {
                snapshot.issue != null -> "Couldn't refresh the recordings index"
                snapshot.entries.isEmpty() && snapshot.refreshing -> "Finding recordings…"
                snapshot.entries.isEmpty() -> "No recordings found"
                else ->
                    buildString {
                        append(
                            when (table.rowCount) {
                                0 -> "No matching recordings"
                                1 -> "1 recording"
                                else -> "%,d recordings".format(table.rowCount)
                            },
                        )
                        if (pending > 0) append(" · %,d awaiting metadata".format(pending))
                    }
            }
        status.toolTipText = snapshot.issue?.let { "Index error: $it" }
    }

    private fun updateActions() {
        val selected = selectedEntries()
        val entry = selected.singleOrNull()
        actions.getValue(RecordingAction.REPLAY).isEnabled = entry?.canOpenRecording() == true
        actions.getValue(RecordingAction.TRANSCRIBE).isEnabled = selected.any { it.canOpenRecording() }
        actions.getValue(RecordingAction.TRANSCRIBE_AND_OPEN).isEnabled = entry?.canOpenRecording() == true
        actions.getValue(RecordingAction.OPEN_TRANSCRIPT).isEnabled =
            entry != null &&
            Files.isRegularFile(transcriptPath(catalog.pathFor(entry)))
        actions.getValue(RecordingAction.SHOW_IN_FOLDER).isEnabled = entry != null
        val metadata = entry?.header
        details.text =
            when {
                entry == null -> if (selected.isEmpty()) " " else "%,d selected".format(selected.size)
                else ->
                    listOfNotNull(
                        metadata?.let { "Revision ${it.revisionLabel()}" },
                        formatFileSize(entry.size),
                        entry.serverTicks?.let { "${"%,d".format(it)} ticks" },
                        "Incomplete capture".takeIf {
                            entry.relativePath.endsWith(
                                ".incomplete.bin",
                                ignoreCase = true,
                            )
                        },
                        when {
                            lastSnapshot?.activePaths?.contains(
                                catalog.pathFor(entry).normalize(),
                            ) == true -> "Capture in progress"
                            entry.issue != null -> entry.issue
                            entry.header == null -> "Waiting for header scan"
                            entry.serverTicks == null -> "Waiting for packet scan"
                            else -> null
                        },
                    ).joinToString(" · ")
            }
        details.toolTipText = entry?.let { "Recording: ${catalog.pathFor(it)}" }
    }

    private fun selectedEntries(): List<RecordingEntry> =
        table.selectedRows.map { model.entries[table.convertRowIndexToModel(it)] }

    private fun withSelectedRecording(action: (Path) -> Unit) {
        selectedEntries().singleOrNull()?.let { withExistingFile(catalog.pathFor(it), action) }
    }

    private fun openTranscript(path: Path) {
        withExistingFile(path) { fileAction("Unable to open the transcript") { TranscriptEditor.open(it) } }
    }

    private fun withExistingFile(
        path: Path,
        action: (Path) -> Unit,
    ) {
        if (Files.isRegularFile(path)) {
            action(path)
        } else {
            JOptionPane.showMessageDialog(
                this,
                "The file is no longer available.\n$path",
                "Recordings",
                JOptionPane.WARNING_MESSAGE,
            )
        }
    }

    private fun fileAction(
        message: String,
        action: () -> Unit,
    ) {
        try {
            action()
        } catch (error: Exception) {
            JOptionPane.showMessageDialog(this, "$message.\n${error.message}", "Recordings", JOptionPane.ERROR_MESSAGE)
        }
    }

    private companion object {
        const val DOUBLE_CLICK_ACTION = "doubleClickAction"
    }
}

private enum class RecordingAction(
    val label: String,
) {
    REPLAY("Replay"),
    TRANSCRIBE("Transcribe"),
    TRANSCRIBE_AND_OPEN("Transcribe & Open"),
    OPEN_TRANSCRIPT("Open Transcript"),
    SHOW_IN_FOLDER("Show in Folder"),
}

private fun recordingAction(
    type: RecordingAction,
    run: () -> Unit,
): AbstractAction =
    object : AbstractAction(type.label) {
        override fun actionPerformed(event: ActionEvent) = run()
    }

internal fun revealRecording(path: Path) {
    val file = path.toAbsolutePath().normalize()
    if (getOperatingSystem() == OperatingSystem.WINDOWS) {
        // Explorer uses commas as delimiters, so quote even names without spaces.
        ProcessBuilder("explorer.exe", "/select,", "\"$file\"").start()
        thread(isDaemon = true, name = "explorer-recording-selection") { scrollExplorerSelectionIntoView(file) }
    } else {
        Desktop.getDesktop().browseFileDirectory(file.toFile())
    }
}

private fun RecordingEntry.canOpenRecording(): Boolean = header != null || issue == null

private class RecordingsTableModel : AbstractTableModel() {
    var entries: List<RecordingEntry> = emptyList()
        set(value) {
            field = value
            fireTableDataChanged()
        }

    override fun getRowCount(): Int = entries.size

    override fun getColumnCount(): Int = COLUMNS.size

    override fun getColumnName(column: Int): String = COLUMNS[column]

    override fun getColumnClass(columnIndex: Int): Class<*> =
        when (columnIndex) {
            GAME -> Boolean::class.javaObjectType
            STARTED, DURATION -> Long::class.javaObjectType
            else -> String::class.java
        }

    override fun getValueAt(
        rowIndex: Int,
        columnIndex: Int,
    ): Any? {
        val entry = entries[rowIndex]
        val header = entry.header
        return when (columnIndex) {
            GAME -> header?.rs3
            STARTED -> header?.startedAt
            DURATION -> entry.serverTicks
            CHARACTER -> entry.displayName ?: if (entry.serverTicks != null) "Unknown character" else "—"
            WORLD ->
                header?.let {
                    val activity = it.worldActivity.takeUnless { activity -> activity.isBlank() || activity == "-" }
                    if (activity == null) it.worldId.toString() else "${it.worldId} · $activity"
                }
            else -> Path.of(entry.relativePath).parent?.toString() ?: "—"
        }
    }

    companion object {
        const val GAME = 0
        const val STARTED = 1
        const val DURATION = 2
        const val CHARACTER = 3
        const val WORLD = 4
        private val COLUMNS = listOf("Game", "Started", "Duration", "Character", "World / Activity", "Folder")
    }
}

private fun RecordingHeader.gameLabel(): String = if (rs3) "RS3" else "OSRS"

private fun gameRenderer(): DefaultTableCellRenderer =
    object : DefaultTableCellRenderer() {
        override fun setValue(value: Any?) {
            icon =
                when (value) {
                    true -> SessionType.RS3.icon
                    false -> SessionType.Native.icon
                    else -> null
                }
            toolTipText =
                when (value) {
                    true -> "RuneScape 3"
                    false -> "Old School RuneScape"
                    else -> null
                }
            text = if (value == null) "—" else ""
            getAccessibleContext().accessibleName = toolTipText
        }
    }

private fun RecordingHeader.revisionLabel(): String =
    if (rs3 && revision != -1 && revision and 0xffff != 0) {
        Rs3ProtocolRevision(revision).display(subRevision)
    } else {
        "$revision.$subRevision"
    }

private fun formattedLong(format: (Long) -> String): DefaultTableCellRenderer =
    object : DefaultTableCellRenderer() {
        override fun setValue(value: Any?) {
            text = (value as? Long)?.let(format) ?: "—"
        }
    }

private val START_FORMAT = DateTimeFormatter.ofPattern("d MMM uuuu, HH:mm").withZone(ZoneId.systemDefault())

private fun formatStart(epochMillis: Long): String = START_FORMAT.format(Instant.ofEpochMilli(epochMillis))

private val SIZE_UNITS = listOf("bytes", "KB", "MB", "GB", "TB", "PB", "EB")

private fun formatFileSize(bytes: Long): String {
    if (bytes < 1024) return if (bytes == 1L) "1 byte" else "$bytes bytes"
    var amount = bytes.toDouble()
    var unit = 0
    while (amount >= 1024 && unit < SIZE_UNITS.lastIndex) {
        amount /= 1024
        unit++
    }
    val format = DecimalFormat("0.#").apply { roundingMode = RoundingMode.DOWN }
    return "${format.format(amount)} ${SIZE_UNITS[unit]}"
}

private fun formatDuration(ticks: Long): String {
    val millis = ticks * 600
    val seconds = millis / 1000
    val tenths = millis % 1000 / 100
    return buildString {
        if (seconds >= 3600) append("${seconds / 3600}h ")
        if (seconds >= 60) append("${seconds / 60 % 60}m ")
        append(seconds % 60)
        if (tenths != 0L) append('.').append(tenths)
        append('s')
    }
}
