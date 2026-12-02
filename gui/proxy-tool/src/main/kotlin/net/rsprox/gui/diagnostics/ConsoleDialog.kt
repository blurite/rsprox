package net.rsprox.gui.diagnostics

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.util.UIScale
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Window
import javax.swing.BorderFactory
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.KeyStroke
import javax.swing.Timer
import javax.swing.UIManager
import javax.swing.WindowConstants
import javax.swing.text.DefaultCaret

internal class ConsoleDialog(
    owner: Window?,
    private val output: ConsoleOutput,
) : JDialog(owner, "RSProx Console", ModalityType.MODELESS) {
    private val text =
        JTextArea().apply {
            isEditable = false
            font = UIManager.getFont("monospaced.font") ?: font
            val inset = UIScale.scale(8)
            border = BorderFactory.createEmptyBorder(inset, inset, inset, inset)
            (caret as? DefaultCaret)?.updatePolicy = DefaultCaret.NEVER_UPDATE
            accessibleContext.accessibleName = "Console output"
        }
    private val follow = JCheckBox("Follow output", true)
    private val refreshTimer = Timer(150) { refresh() }
    private var startOffset = 0L
    private var endOffset = 0L

    init {
        defaultCloseOperation = WindowConstants.DISPOSE_ON_CLOSE
        val scrollPane =
            JScrollPane(text).apply {
                putClientProperty(
                    FlatClientProperties.STYLE,
                    "focusWidth: 0; focusedBorderColor: \$Component.borderColor",
                )
            }
        val clear =
            JButton("Clear").apply {
                addActionListener {
                    output.clear()
                    refresh()
                }
            }
        val close =
            JButton("Close").apply {
                addActionListener { dispose() }
            }
        follow.addActionListener {
            if (follow.isSelected) scrollToEnd()
        }
        rootPane.registerKeyboardAction(
            { dispose() },
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW,
        )
        contentPane =
            JPanel(BorderLayout(0, UIScale.scale(6))).apply {
                val inset = UIScale.scale(10)
                border = BorderFactory.createEmptyBorder(inset, inset, inset, inset)
                add(scrollPane, BorderLayout.CENTER)
                add(
                    JPanel(FlowLayout(FlowLayout.TRAILING, UIScale.scale(6), 0)).apply {
                        add(follow)
                        add(clear)
                        add(close)
                    },
                    BorderLayout.SOUTH,
                )
            }
        minimumSize = UIScale.scale(Dimension(420, 290))
        size = UIScale.scale(Dimension(860, 500))
        setLocationRelativeTo(owner)
    }

    override fun addNotify() {
        super.addNotify()
        refresh()
        refreshTimer.start()
    }

    override fun removeNotify() {
        refreshTimer.stop()
        super.removeNotify()
    }

    private fun refresh() {
        val update = output.readAfter(endOffset)
        if (update.startOffset == startOffset && update.endOffset == endOffset) return
        val document = text.document
        val removed = (update.startOffset - startOffset).coerceIn(0L, document.length.toLong()).toInt()
        if (removed > 0) document.remove(0, removed)
        text.append(update.text)
        startOffset = update.startOffset
        endOffset = update.endOffset
        if (follow.isSelected) scrollToEnd()
    }

    private fun scrollToEnd() {
        text.caretPosition = text.document.length
    }
}
