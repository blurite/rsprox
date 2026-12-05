package net.rsprox.gui.macos

import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.icons.FlatOptionPaneInformationIcon
import com.formdev.flatlaf.icons.FlatOptionPaneWarningIcon
import com.formdev.flatlaf.util.UIScale
import net.miginfocom.swing.MigLayout
import net.rsprox.observer.macos.MacCaptureService
import net.rsprox.observer.macos.MacCaptureService.ComponentStatus
import net.rsprox.observer.macos.MacCaptureService.SetupStatus
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.Font
import java.awt.Window
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JFileChooser
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.KeyStroke
import javax.swing.SwingWorker
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

/** A state-driven checklist. Reading it never requests authorization or changes system settings. */
internal class MacCapturePermissionDialog(
    owner: Window?,
    private var state: SetupStatus,
    private val recheck: () -> Unit,
) : JDialog(owner, "Set up game capture", ModalityType.MODELESS) {
    private var busy = false
    val isBusy: Boolean get() = busy
    private var errorText: String? = null
    private var managementVisible = false

    init {
        defaultCloseOperation = DISPOSE_ON_CLOSE
        rootPane.registerKeyboardAction(
            { dispose() },
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW,
        )
        isResizable = true
        render()
        setLocationRelativeTo(owner)
    }

    fun update(state: SetupStatus) {
        this.state = state
        busy = false
        render()
    }

    fun checking() {
        busy = true
        render()
    }

    private fun paragraph(text: String): JLabel = JLabel("<html><body style='width: 425px'>$text</body></html>")

    private fun render() {
        val panel = JPanel(MigLayout("ins 22, gapy 12, wrap 1, hidemode 3", "[580!, fill]"))
        panel.add(
            JLabel(
                if (state.complete) "Capture setup is complete" else "Set up game capture",
                if (state.complete) FlatOptionPaneInformationIcon() else FlatOptionPaneWarningIcon(),
                JLabel.LEADING,
            ).apply {
                font = font.deriveFont(Font.BOLD, 20f)
                iconTextGap = 12
            },
        )
        panel.add(paragraph("Return here anytime from <b>Help → Capture…</b>, even without a game client open."))
        panel.add(
            paragraph(
                when (state.debuggingAllowed) {
                    true -> "<b>1. Allow memory access — Complete</b>"
                    false -> "<b>1. Allow memory access — Recovery required</b>"
                    null -> "<b>1. Allow memory access — Could not check</b>"
                },
            ),
        )
        if (state.debuggingAllowed == true) {
            panel.add(paragraph("The Recovery setting is already enabled. You do not need to repeat it."))
        } else {
            if (state.debuggingAllowed == null) {
                panel.add(
                    paragraph("RSProx could not verify the Recovery setting. Click <b>Recheck</b> before changing it."),
                )
            }
            panel.add(
                paragraph(
                    "<b>Before restarting, write down the command below or photograph these steps.</b> " +
                        "Do not rely on the clipboard in Recovery. You can also save these instructions.",
                ),
            )
            panel.add(paragraph(recoveryInstructions(state.appleSilicon)))
            panel.add(paragraph("In Recovery, open <b>Utilities → Terminal</b> and type:"))
            panel.add(commandBox(RECOVERY_COMMAND))
            panel.add(
                paragraph(
                    "Follow any account or startup-security prompts, then restart normally and open RSProx. " +
                        "We will show the remaining step automatically. You can also use <b>Help → Capture…</b>.",
                ),
            )
            panel.add(
                paragraph(
                    "This persistent setting relaxes macOS debugging protection system-wide. " +
                        "Other SIP protections remain enabled; macOS calls it a custom configuration.",
                ),
            )
        }
        panel.add(paragraph("<b>2. Install the capture component — ${componentLabel()}</b>"))
        panel.add(
            paragraph(
                when (state.component) {
                    ComponentStatus.READY ->
                        "The on-demand component is installed and registered. It runs only while needed."
                    ComponentStatus.MISSING ->
                        "Install RSProx's capture component here after completing step 1. " +
                            "macOS will ask for administrator approval."
                    ComponentStatus.UPDATE_REQUIRED ->
                        "The component needs updating. Approve the administrator prompt to update it."
                    ComponentStatus.UNAVAILABLE ->
                        "The component is installed but unavailable. Repair it here, then recheck."
                    ComponentStatus.UNKNOWN ->
                        "RSProx could not verify the component. Recheck, or repair the installation."
                },
            ),
        )
        if (state.component != ComponentStatus.READY) {
            panel.add(
                FlatButton().apply {
                    text =
                        if (busy) {
                            "Working…"
                        } else {
                            when (state.component) {
                                ComponentStatus.MISSING -> "Install capture component…"
                                ComponentStatus.UPDATE_REQUIRED -> "Update capture component…"
                                else -> "Repair capture component…"
                            }
                        }
                    isEnabled = !busy && state.debuggingAllowed == true
                    addActionListener { authorize(remove = false) }
                },
                "align left",
            )
            if (state.debuggingAllowed != true) {
                panel.add(
                    paragraph(
                        "Complete step 1 and restart first. This button will become available when access is verified.",
                    ),
                )
            }
        }
        if (state.complete) {
            panel.add(
                paragraph(
                    "Open a supported client normally. Wait for <b>Waiting for login</b> in its RSProx tab before logging in.",
                ),
            )
            panel.add(paragraph("If capture still fails, use <b>Diagnostics…</b> in that client's tab."))
        }
        if (state.componentPresent || state.debuggingAllowed == true) {
            panel.add(
                FlatButton().apply {
                    text = if (managementVisible) "Hide management options" else "Manage or remove capture setup…"
                    buttonType = FlatButton.ButtonType.toolBarButton
                    isEnabled = !busy
                    addActionListener {
                        managementVisible = !managementVisible
                        render()
                    }
                },
                "align left",
            )
        }
        if (managementVisible) {
            panel.add(paragraph("<b>Optional maintenance — not part of initial setup</b>"))
            if (state.componentPresent) {
                panel.add(
                    JPanel(MigLayout("ins 0, gap 8", "[][]")).apply {
                        add(
                            FlatButton().apply {
                                text = "Reinstall component…"
                                isEnabled = !busy && state.debuggingAllowed == true
                                addActionListener { authorize(remove = false) }
                            },
                        )
                        add(
                            FlatButton().apply {
                                text = "Remove component…"
                                isEnabled = !busy
                                addActionListener { authorize(remove = true) }
                            },
                        )
                    },
                )
            }
            panel.add(
                paragraph(
                    "To restore standard SIP protections later, restart into Recovery and type the command below. " +
                        "This disables external capture. Removing the component alone does not reset SIP.",
                ),
            )
            panel.add(commandBox("csrutil enable"))
        }
        errorText?.let {
            panel.add(
                JTextArea(it).apply {
                    isEditable = false
                    isOpaque = false
                    lineWrap = true
                    wrapStyleWord = true
                    font = UIManager.getFont("Label.font")
                    foreground = UIManager.getColor("Actions.Red") ?: Color(0xe5534b)
                },
            )
        }
        val footer = JPanel(MigLayout("ins 0, fillx", "[grow][][]"))
        footer.add(
            FlatButton().apply {
                text = "Close"
                isEnabled = !busy
                addActionListener { dispose() }
            },
            "align left",
        )
        footer.add(
            FlatButton().apply {
                text = "Save instructions…"
                isEnabled = !busy
                addActionListener { saveInstructions() }
            },
        )
        footer.add(
            FlatButton().apply {
                text = if (busy) "Checking / working…" else "Recheck"
                isEnabled = !busy
                addActionListener { recheck() }
            },
        )
        panel.add(footer, "gapy 8 0")
        contentPane =
            JScrollPane(panel).apply {
                border = BorderFactory.createEmptyBorder()
                horizontalScrollBarPolicy = JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
            }
        pack()
        val available = graphicsConfiguration?.bounds?.height ?: UIScale.scale(900)
        size = Dimension(width, minOf(height, available - UIScale.scale(100)))
        minimumSize = UIScale.scale(Dimension(500, 300))
        revalidate()
        repaint()
        setLocationRelativeTo(owner)
    }

    private fun componentLabel(): String =
        when (state.component) {
            ComponentStatus.READY -> "Complete"
            ComponentStatus.MISSING -> if (state.debuggingAllowed == true) "Required" else "After restart"
            ComponentStatus.UPDATE_REQUIRED -> "Update required"
            ComponentStatus.UNAVAILABLE -> "Repair required"
            ComponentStatus.UNKNOWN -> "Could not check"
        }

    private fun authorize(remove: Boolean) {
        busy = true
        errorText = null
        render()
        object : SwingWorker<Boolean, Unit>() {
            override fun doInBackground(): Boolean =
                if (remove) MacCaptureService.uninstall() else MacCaptureService.install()

            override fun done() {
                if (!isDisplayable) {
                    recheck()
                    return
                }
                try {
                    if (!get()) errorText = "Authorization was cancelled. No further action was taken."
                } catch (failure: Exception) {
                    errorText =
                        failure.cause?.message ?: failure.message ?: "Capture setup could not finish. Please retry."
                }
                busy = false
                render()
                recheck()
            }
        }.execute()
    }

    private fun saveInstructions() {
        val chooser =
            JFileChooser().apply {
                dialogTitle = "Save capture setup instructions"
                fileFilter = FileNameExtensionFilter("Text files", "txt")
                selectedFile = File("RSProx-macOS-capture-setup.txt")
            }
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return
        val path = chooser.selectedFile.toPath()
        val replace = Files.exists(path)
        if (replace &&
            JOptionPane.showConfirmDialog(
                this,
                "Replace the existing file?",
                "Save instructions",
                JOptionPane.YES_NO_OPTION,
            ) !=
            JOptionPane.YES_OPTION
        ) {
            return
        }
        val text = instructions(state.appleSilicon)
        object : SwingWorker<Unit, Unit>() {
            override fun doInBackground() {
                Files.writeString(
                    path,
                    text,
                    StandardOpenOption.WRITE,
                    if (replace) StandardOpenOption.TRUNCATE_EXISTING else StandardOpenOption.CREATE_NEW,
                )
            }

            override fun done() {
                if (!isDisplayable) return
                try {
                    get()
                } catch (_: Exception) {
                    errorText = "Could not save the instructions. Check the folder's permissions and try again."
                    render()
                }
            }
        }.execute()
    }

    private fun commandBox(command: String): JPanel =
        JPanel(MigLayout("ins 10, fillx", "[grow, fill]")).apply {
            background = UIManager.getColor("TextArea.background")
            border = BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor") ?: Color(0x55585c))
            add(
                JTextArea(command).apply {
                    isEditable = false
                    isOpaque = false
                    font = UIManager.getFont("monospaced.font") ?: Font(Font.MONOSPACED, Font.PLAIN, 13)
                },
            )
        }

    companion object {
        const val RECOVERY_COMMAND = "csrutil enable --without debug"

        fun show(parent: Component) = MacCaptureSetupPrompt.show(parent)

        private fun recoveryInstructions(appleSilicon: Boolean?): String =
            when (appleSilicon) {
                true ->
                    "Shut down your Mac. Hold the power button until startup options appear, " +
                        "then choose <b>Options → Continue</b>."
                false -> "Restart your Mac and immediately hold <b>Command-R</b> until Recovery opens."
                null ->
                    "<b>Apple silicon:</b> Shut down, hold the power button, then choose Options → Continue.<br>" +
                        "<b>Intel:</b> Restart and immediately hold Command-R."
            }

        fun instructions(appleSilicon: Boolean?): String {
            val recovery =
                recoveryInstructions(appleSilicon)
                    .replace("<b>", "")
                    .replace("</b>", "")
                    .replace("<br>", "\n")
            return buildString {
                appendLine("RSProx macOS capture setup")
                appendLine()
                appendLine("Reopen setup at any time: Help -> Capture... in RSProx.")
                appendLine()
                appendLine("1. Before restarting, write down the command below or photograph these steps.")
                appendLine("   Do not rely on the clipboard being available in Recovery.")
                appendLine(recovery.prependIndent("   "))
                appendLine("   Open Utilities -> Terminal and type:")
                appendLine()
                appendLine("   $RECOVERY_COMMAND")
                appendLine()
                appendLine("   Follow any account/startup-security prompts. Restart normally and open RSProx.")
                appendLine("   The setup window will show the remaining step automatically, or use Help -> Capture...")
                appendLine(
                    "   This setting relaxes system-wide debugging protection. Other SIP protections stay enabled.",
                )
                appendLine()
                appendLine("2. In RSProx, click Install/Update capture component and approve the administrator prompt.")
                appendLine(
                    "   Once both steps say Complete, open a supported client normally and wait for Waiting for login.",
                )
                appendLine()
                appendLine("Apple's Recovery guide: https://support.apple.com/en-us/102518")
            }
        }
    }
}
