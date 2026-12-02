package net.rsprox.gui.diagnostics

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.util.UIScale
import net.rsprox.gui.components.SpecialCharacterTextArea
import net.rsprox.gui.components.outlineSpecialCharacters
import java.awt.BorderLayout
import java.awt.Component
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Window
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.swing.BorderFactory
import javax.swing.DefaultListCellRenderer
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JList
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSplitPane
import javax.swing.KeyStroke
import javax.swing.ListCellRenderer
import javax.swing.ListSelectionModel
import javax.swing.UIManager
import javax.swing.WindowConstants

internal class ErrorHistoryDialog(
    owner: Window?,
    private val history: ErrorHistory,
    title: String = "RSProx Errors",
) : JDialog(owner, title, ModalityType.MODELESS) {
    private val errorList = JList<ErrorHistory.Entry>()
    private val details =
        SpecialCharacterTextArea().apply {
            lineWrap = true
            wrapStyleWord = true
            border =
                BorderFactory.createEmptyBorder(
                    UIScale.scale(8),
                    UIScale.scale(10),
                    UIScale.scale(8),
                    UIScale.scale(10),
                )
            font = UIManager.getFont("monospaced.font") ?: font
            accessibleContext.accessibleName = "Error details"
        }
    private val copyButton = JButton("Copy details")
    private val clearButton = JButton("Clear history")
    private var subscription: AutoCloseable? = null

    init {
        defaultCloseOperation = WindowConstants.DISPOSE_ON_CLOSE
        errorList.selectionMode = ListSelectionModel.SINGLE_SELECTION
        errorList.accessibleContext.accessibleName = "Recorded errors"
        val renderer =
            DefaultListCellRenderer().apply {
                putClientProperty("html.disable", true)
            }
        errorList.cellRenderer =
            ListCellRenderer { list, entry, index, selected, focused ->
                val message =
                    entry.details.message
                        .lineSequence()
                        .first()
                        .take(170)
                val count = if (entry.occurrences > 1) " · ${entry.occurrences}×" else ""
                val label = "${TIME.format(entry.lastSeen)}  ${entry.details.level}  $message$count"
                renderer.getListCellRendererComponent(list, label, index, selected, focused)
                renderer.outlineSpecialCharacters()
                renderer
            }
        errorList.addListSelectionListener {
            if (!it.valueIsAdjusting) showDetails(errorList.selectedValue)
        }

        val closeButton = JButton("Close")
        closeButton.addActionListener { dispose() }
        clearButton.addActionListener { history.clear() }
        copyButton.addActionListener {
            val selectionStart = details.selectionStart
            val selectionEnd = details.selectionEnd
            details.selectAll()
            details.copy()
            details.select(selectionStart, selectionEnd)
        }
        rootPane.registerKeyboardAction(
            { dispose() },
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW,
        )

        val split =
            JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollPane(errorList), scrollPane(details)).apply {
                resizeWeight = 0.30
                dividerLocation = UIScale.scale(140)
            }
        contentPane =
            JPanel(BorderLayout(0, UIScale.scale(6))).apply {
                val inset = UIScale.scale(10)
                border = BorderFactory.createEmptyBorder(inset, inset, inset, inset)
                add(split, BorderLayout.CENTER)
                add(
                    JPanel(FlowLayout(FlowLayout.TRAILING, UIScale.scale(6), 0)).apply {
                        add(clearButton)
                        add(copyButton)
                        add(closeButton)
                    },
                    BorderLayout.SOUTH,
                )
            }
        minimumSize = UIScale.scale(Dimension(420, 290))
        size = UIScale.scale(Dimension(720, 470))
        setLocationRelativeTo(owner)
    }

    private fun scrollPane(view: Component): JScrollPane =
        JScrollPane(view).apply {
            putClientProperty(FlatClientProperties.STYLE, "focusWidth: 0; focusedBorderColor: \$Component.borderColor")
        }

    override fun addNotify() {
        super.addNotify()
        subscription = history.subscribe(::refresh)
    }

    override fun removeNotify() {
        subscription?.close()
        subscription = null
        super.removeNotify()
    }

    private fun refresh(snapshot: ErrorHistory.Snapshot) {
        val previousId = errorList.selectedValue?.id
        val previousScroll = details.caretPosition
        errorList.setListData(snapshot.entries.toTypedArray())
        val index = snapshot.entries.indexOfFirst { it.id == previousId }.coerceAtLeast(0)
        if (snapshot.entries.isNotEmpty()) {
            errorList.selectedIndex = index
            errorList.ensureIndexIsVisible(index)
        } else {
            showDetails(null)
        }
        if (previousId != null && previousId == errorList.selectedValue?.id) {
            details.caretPosition = previousScroll.coerceAtMost(details.document.length)
        }
        clearButton.isEnabled = snapshot.entries.isNotEmpty()
    }

    private fun showDetails(entry: ErrorHistory.Entry?) {
        copyButton.isEnabled = entry != null
        details.replaceOriginalText(
            if (entry == null) {
                "No errors recorded."
            } else {
                buildString {
                    appendLine(entry.details.message)
                    appendLine()
                    appendLine("${entry.details.level} · ${entry.details.source}")
                    appendLine("Thread · ${entry.thread}")
                    appendLine("First seen · ${DATE_TIME.format(entry.firstSeen)}")
                    if (entry.occurrences > 1) {
                        appendLine("Last seen · ${DATE_TIME.format(entry.lastSeen)} · ${entry.occurrences} occurrences")
                    }
                    entry.details.stackTrace?.let {
                        appendLine()
                        append(it)
                    }
                }
            },
        )
        details.caretPosition = 0
    }

    private companion object {
        private val TIME = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault())
        private val DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())
    }
}
