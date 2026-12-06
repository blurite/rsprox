package net.rsprox.gui.linux

import net.rsprox.gui.dialogs.Dialogs
import net.rsprox.observer.linux.LinuxPtracePolicy
import java.awt.Component
import java.awt.Dialog
import java.awt.Toolkit
import java.awt.Window
import java.awt.datatransfer.StringSelection
import java.awt.event.KeyEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JOptionPane
import javax.swing.KeyStroke
import javax.swing.SwingUtilities
import javax.swing.SwingWorker

internal object LinuxCapturePermissionDialog {
    fun show(
        parent: Component,
        showStatus: Boolean = false,
    ) {
        check(SwingUtilities.isEventDispatchThread())
        if (System.getProperty("os.name") != "Linux") return
        val scope = LinuxPtracePolicy.read()
        if (scope == null) {
            if (showStatus) {
                JOptionPane.showMessageDialog(
                    parent,
                    "RSProx could not read the Yama tracing policy. This kernel may not provide Yama.\n" +
                        "If client capture fails, use Diagnostics… in that client's RSProx tab to check access.",
                    "Linux capture permissions",
                    JOptionPane.INFORMATION_MESSAGE,
                )
            }
            return
        }
        if (scope == LinuxPtracePolicy.CLASSIC) {
            if (showStatus) {
                JOptionPane.showMessageDialog(
                    parent,
                    "Linux tracing permissions are already enabled. No Yama permission change is needed.\n" +
                        "If client capture still fails, use Diagnostics… in that client's RSProx tab.",
                    "Linux capture permissions",
                    JOptionPane.INFORMATION_MESSAGE,
                )
            }
            return
        }
        if (scope !in setOf(LinuxPtracePolicy.RESTRICTED, LinuxPtracePolicy.ADMIN_ONLY)) {
            Dialogs.showError(
                parent,
                "Linux capture permissions",
                "This kernel policy cannot be enabled here. Check your ptrace permissions; a locked Yama policy requires a reboot.",
            )
            return
        }
        val authorization = LinuxPermissionAuthorization()
        val dialog =
            JDialog(
                parent as? Window ?: SwingUtilities.getWindowAncestor(parent),
                "Linux capture permissions",
                Dialog.ModalityType.APPLICATION_MODAL,
            )
        var worker: SwingWorker<Boolean, Unit>? = null
        lateinit var content: LinuxPermissionPrompt

        fun close() {
            worker?.cancel(true)
            dialog.dispose()
        }
        content =
            LinuxPermissionPrompt(
                checkNotNull(scope),
                authorization.available,
                authorize = { permanent ->
                    if (worker == null) {
                        content.busy(true)
                        worker =
                            object : SwingWorker<Boolean, Unit>() {
                                override fun doInBackground(): Boolean = authorization.enable(permanent)

                                override fun done() {
                                    if (!dialog.isDisplayable) return
                                    worker = null
                                    content.busy(false)
                                    try {
                                        if (get()) {
                                            dialog.dispose()
                                        } else {
                                            content.showError(
                                                "Authorization was cancelled. " +
                                                    "You can retry or use the terminal command.",
                                            )
                                        }
                                    } catch (error: Exception) {
                                        content.showError(
                                            error.cause?.message ?: error.message ?: "Authorization failed.",
                                        )
                                    }
                                    if (dialog.isDisplayable) dialog.pack()
                                }
                            }.also { it.execute() }
                    }
                },
                copy = { command ->
                    runCatching {
                        Toolkit.getDefaultToolkit().systemClipboard.setContents(
                            StringSelection(command),
                            null,
                        )
                    }.onFailure {
                        content.showError("The clipboard is unavailable. Select and copy the command manually.")
                        dialog.pack()
                    }.isSuccess
                },
                cancel = ::close,
            )
        dialog.contentPane = content
        dialog.defaultCloseOperation = JDialog.DO_NOTHING_ON_CLOSE
        dialog.addWindowListener(
            object : WindowAdapter() {
                override fun windowClosing(event: WindowEvent) = close()
            },
        )
        dialog.rootPane.registerKeyboardAction({
            close()
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW)
        dialog.isResizable = false
        dialog.pack()
        dialog.setLocationRelativeTo(dialog.owner)
        dialog.isVisible = true
    }
}
