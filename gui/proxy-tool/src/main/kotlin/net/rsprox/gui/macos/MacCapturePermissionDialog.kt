package net.rsprox.gui.macos

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.icons.FlatOptionPaneWarningIcon
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.AppIcons
import net.rsprox.observer.macos.MacCaptureService
import java.awt.Color
import java.awt.Component
import java.awt.Dialog
import java.awt.Font
import java.awt.Toolkit
import java.awt.Window
import java.awt.datatransfer.StringSelection
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JTextArea
import javax.swing.KeyStroke
import javax.swing.SwingUtilities
import javax.swing.SwingWorker
import javax.swing.Timer
import javax.swing.UIManager

internal object MacCapturePermissionDialog {
    fun show(parent: Component) {
        check(SwingUtilities.isEventDispatchThread())
        if (!System.getProperty("os.name").startsWith("Mac")) return
        val dialog =
            JDialog(
                parent as? Window ?: SwingUtilities.getWindowAncestor(parent),
                "macOS capture permissions",
                Dialog.ModalityType.APPLICATION_MODAL,
            )
        val panel = JPanel(MigLayout("ins 24, gapy 14, wrap 1", "[600!, fill]"))

        fun paragraph(text: String): JLabel = JLabel("<html><body style='width: 440px'>$text</body></html>")
        val error =
            JTextArea().apply {
                isEditable = false
                isOpaque = false
                lineWrap = true
                wrapStyleWord = true
                font = UIManager.getFont("Label.font")
                foreground = UIManager.getColor("Actions.Red") ?: Color(0xe5534b)
                isVisible = false
            }
        panel.add(
            JLabel("Allow game capture on macOS", FlatOptionPaneWarningIcon(), JLabel.LEADING).apply {
                font = font.deriveFont(Font.BOLD, 20f)
                iconTextGap = 12
            },
        )
        panel.add(
            paragraph(
                "Capture needs a one-time macOS setup. After setup, RSProx can observe supported game clients " +
                    "automatically after normal restarts.",
            ),
        )
        val allowed = MacCaptureService.debuggingAllowed()
        panel.add(
            paragraph(
                if (allowed == true) {
                    "<b>1. Debugging access is enabled.</b>"
                } else {
                    "<b>1. Allow debugging access in macOS Recovery.</b>"
                },
            ),
        )
        if (allowed != true) {
            val arm = System.getProperty("os.arch") in setOf("aarch64", "arm64")
            panel.add(
                paragraph(
                    if (arm) {
                        "Shut down your Mac. Hold its power button until startup options appear, " +
                            "then choose Options and Continue. " +
                            "Authorize your account and open Utilities → Terminal."
                    } else {
                        "Restart your Mac while holding Command-R. In Recovery, open Utilities → Terminal."
                    },
                ),
            )
            panel.add(commandBox("csrutil enable --without debug", error), "growx")
            panel.add(
                paragraph(
                    "Then restart normally. This persistent setting relaxes the system's debugging protection, " +
                        "not just access for RSProx. macOS labels this a custom configuration. " +
                        if (arm) {
                            "Apple silicon may also require acknowledging a startup-security change."
                        } else {
                            "Other SIP protections remain enabled."
                        },
                ),
            )
            panel.add(paragraph("To restore the standard SIP configuration later, run this from Recovery:"))
            panel.add(commandBox("csrutil enable", error), "growx")
        }
        panel.add(paragraph("<b>2. Enable RSProx's on-demand capture component.</b>"))
        panel.add(
            paragraph(
                "Approve the administrator prompt. The component reads supported clients and captures their traffic. " +
                    "It starts when needed and exits within 10 seconds after capture connections close. " +
                    "No capture process stays running while it is unused.",
            ),
        )
        val install =
            FlatButton().apply {
                text =
                    if (MacCaptureService.installed()) "Reinstall capture component…" else "Enable capture…"
            }
        val close =
            FlatButton().apply {
                text = "Close"
                addActionListener { dialog.dispose() }
            }
        val remove =
            FlatButton().apply {
                text = "Remove component…"
                isVisible = MacCaptureService.present()
            }
        remove.addActionListener {
            remove.isEnabled = false
            install.isEnabled = false
            error.isVisible = false
            object : SwingWorker<Boolean, Unit>() {
                override fun doInBackground(): Boolean = MacCaptureService.uninstall()

                override fun done() {
                    if (!dialog.isDisplayable) return
                    remove.isEnabled = true
                    install.isEnabled = true
                    try {
                        if (get()) {
                            dialog.dispose()
                        } else {
                            error.text = "Authorization was cancelled."
                            error.isVisible = true
                        }
                    } catch (failure: Exception) {
                        error.text = failure.cause?.message ?: failure.message ?: "macOS capture removal failed."
                        error.isVisible = true
                    }
                    dialog.pack()
                    dialog.setLocationRelativeTo(dialog.owner)
                }
            }.execute()
        }
        install.addActionListener {
            install.isEnabled = false
            remove.isEnabled = false
            install.text = "Authorizing…"
            error.isVisible = false
            object : SwingWorker<Boolean, Unit>() {
                override fun doInBackground(): Boolean = MacCaptureService.install()

                override fun done() {
                    if (!dialog.isDisplayable) return
                    install.isEnabled = true
                    remove.isEnabled = true
                    install.text = "Enable capture…"
                    try {
                        if (get()) {
                            remove.isVisible = true
                            if (MacCaptureService.debuggingAllowed() == true) {
                                dialog.dispose()
                            } else {
                                install.text = "Capture component installed"
                                install.isEnabled = false
                            }
                        } else {
                            error.text = "Authorization was cancelled."
                            error.isVisible = true
                        }
                    } catch (failure: Exception) {
                        error.text = failure.cause?.message ?: failure.message ?: "macOS capture setup failed."
                        error.isVisible = true
                    }
                    dialog.pack()
                    dialog.setLocationRelativeTo(dialog.owner)
                }
            }.execute()
        }
        panel.add(error)
        if (allowed == true) {
            panel.add(
                paragraph("Optional: restore the standard SIP configuration later by running this from Recovery:"),
            )
            panel.add(commandBox("csrutil enable", error), "growx")
        }
        panel.add(
            JPanel(MigLayout("ins 0, fillx, hidemode 3", "[grow][][]", "[]")).apply {
                add(close, "align left")
                add(remove, "align right")
                add(install, "align right")
            },
        )
        dialog.contentPane = panel
        dialog.defaultCloseOperation = JDialog.DISPOSE_ON_CLOSE
        dialog.rootPane.registerKeyboardAction({
            dialog.dispose()
        }, KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW)
        dialog.isResizable = false
        dialog.pack()
        dialog.setLocationRelativeTo(dialog.owner)
        dialog.isVisible = true
    }

    private fun commandBox(
        command: String,
        error: JTextArea,
    ): JPanel {
        val area =
            JTextArea(command).apply {
                isEditable = false
                isOpaque = false
                font = Font(Font.MONOSPACED, Font.PLAIN, 12)
            }
        val copy =
            FlatButton().apply {
                text = "Copy"
                icon = AppIcons.Copy
                buttonType = FlatButton.ButtonType.toolBarButton
                isFocusPainted = false
                putClientProperty(FlatClientProperties.STYLE, "focusWidth: 0; innerFocusWidth: 0")
                getAccessibleContext().accessibleName = "Copy command"
            }
        val normal = copy.foreground
        val feedback =
            Timer(1500) {
                copy.text = "Copy"
                copy.foreground = normal
            }.apply { isRepeats = false }
        copy.addActionListener {
            runCatching { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(command), null) }
                .onSuccess {
                    copy.text = "Copied!"
                    copy.foreground = UIManager.getColor("Actions.Green") ?: Color(0x57ab5a)
                    feedback.restart()
                }.onFailure {
                    error.text = "The clipboard is unavailable. Select and copy the command manually."
                    error.isVisible = true
                }
        }
        return JPanel(MigLayout("ins 8 10, fillx", "[grow, fill][]", "[top]")).apply {
            background = UIManager.getColor("TextArea.background")
            border = BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor") ?: Color(0x55585c))
            add(area)
            add(copy, "w 88!, h 26!")
        }
    }
}
