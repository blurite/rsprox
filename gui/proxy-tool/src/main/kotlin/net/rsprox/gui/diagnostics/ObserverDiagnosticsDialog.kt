package net.rsprox.gui.diagnostics

import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.util.UIScale
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import java.awt.Toolkit
import java.awt.Window
import java.awt.datatransfer.StringSelection
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.KeyStroke
import javax.swing.SwingWorker
import javax.swing.Timer
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

internal class ObserverDiagnosticsDialog(
    owner: Window?,
    private val diagnostics: ObserverDiagnostics,
) : JDialog(owner, "Observer diagnostics", ModalityType.MODELESS) {
    private val details =
        JTextArea().apply {
            isEditable = false
            font = UIManager.getFont("monospaced.font") ?: Font(Font.MONOSPACED, Font.PLAIN, 12)
            val inset = UIScale.scale(10)
            border = BorderFactory.createEmptyBorder(inset, inset, inset, inset)
        }

    init {
        defaultCloseOperation = DISPOSE_ON_CLOSE
        val copy =
            FlatButton().apply {
                text = "Copy report"
                isFocusable = false
                addActionListener {
                    try {
                        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(details.text), null)
                        feedback(this, "Copied", "Copy report")
                    } catch (_: IllegalStateException) {
                        JOptionPane.showMessageDialog(
                            this@ObserverDiagnosticsDialog,
                            "The clipboard is busy. Please try again.",
                        )
                    }
                }
            }
        val save =
            FlatButton().apply {
                text = "Save report…"
                addActionListener { save(this) }
            }
        val refresh =
            FlatButton().apply {
                text = "Refresh"
                addActionListener { refresh() }
            }
        val close =
            FlatButton().apply {
                text = "Close"
                addActionListener { dispose() }
            }
        contentPane =
            JPanel(BorderLayout(0, 8)).apply {
                val inset = UIScale.scale(12)
                border = BorderFactory.createEmptyBorder(inset, inset, inset, inset)
                add(JScrollPane(details), BorderLayout.CENTER)
                add(
                    JPanel(FlowLayout(FlowLayout.TRAILING)).apply {
                        add(refresh)
                        add(copy)
                        add(save)
                        add(close)
                    },
                    BorderLayout.SOUTH,
                )
            }
        rootPane.registerKeyboardAction(
            { dispose() },
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW,
        )
        minimumSize = UIScale.scale(Dimension(540, 320))
        size = UIScale.scale(Dimension(820, 540))
        refresh()
        setLocationRelativeTo(owner)
    }

    private fun refresh() {
        details.text = diagnostics.report()
        details.caretPosition = 0
    }

    private fun save(button: FlatButton) {
        val chooser =
            JFileChooser().apply {
                dialogTitle = "Save observer diagnostic report"
                fileFilter = FileNameExtensionFilter("Text reports", "txt")
                val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                selectedFile = File("rsprox-observer-$stamp.txt")
            }
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return
        val path = chooser.selectedFile.toPath()
        val overwrite = Files.exists(path)
        if (overwrite &&
            JOptionPane.showConfirmDialog(
                this,
                "Replace the existing file?",
                "Save observer report",
                JOptionPane.YES_NO_OPTION,
            ) != JOptionPane.YES_OPTION
        ) {
            return
        }
        val report = details.text
        button.isEnabled = false
        object : SwingWorker<Unit, Unit>() {
            override fun doInBackground() {
                val creation = if (overwrite) StandardOpenOption.TRUNCATE_EXISTING else StandardOpenOption.CREATE_NEW
                Files.writeString(path, report, StandardOpenOption.WRITE, creation)
            }

            override fun done() {
                if (!isDisplayable) return
                button.isEnabled = true
                try {
                    get()
                    feedback(button, "Saved", "Save report…")
                } catch (_: Exception) {
                    JOptionPane.showMessageDialog(
                        this@ObserverDiagnosticsDialog,
                        "Could not save the report. Check the folder's permissions and try again.",
                    )
                }
            }
        }.execute()
    }

    private fun feedback(
        button: FlatButton,
        success: String,
        original: String,
    ) {
        button.text = success
        Timer(2000) { button.text = original }.apply { isRepeats = false }.start()
    }
}
