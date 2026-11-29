package net.rsprox.gui.linux

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.extras.components.FlatSeparator
import com.formdev.flatlaf.icons.FlatOptionPaneWarningIcon
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.AppIcons
import java.awt.Color
import java.awt.Font
import javax.swing.BorderFactory
import javax.swing.JCheckBox
import javax.swing.JPanel
import javax.swing.JTextArea
import javax.swing.SwingUtilities
import javax.swing.Timer
import javax.swing.UIManager

/** Explains the scope and duration of the change before requesting administrator approval. */
internal class LinuxPermissionPrompt(
    private val originalScope: Int,
    private val authorizationAvailable: Boolean,
    authorize: (Boolean) -> Unit,
    copy: (String) -> Boolean,
    cancel: () -> Unit,
) : JPanel(MigLayout("ins 0, gap 0, wrap 1, hidemode 3", "[600!, fill]", "[]0[]0[]")) {
    private val permanent = JCheckBox("Keep enabled after reboot", true)
    private val scopeTitle = FlatLabel().apply { font = font.deriveFont(Font.BOLD) }
    private val scopeExplanation = paragraph("")
    private val command = commandArea()
    private val restore = commandArea()
    private val copyCommand = CopyCommandButton("Copy enable command") { copy(command.text) }
    private val copyRestore = CopyCommandButton("Copy undo commands") { copy(restore.text) }
    private val error =
        JTextArea().apply {
            isEditable = false
            isOpaque = false
            lineWrap = true
            wrapStyleWord = true
            font = UIManager.getFont("Label.font")
            foreground = UIManager.getColor("Actions.Red") ?: Color(0xe5534b)
            isVisible = false
        }
    private val authorizeButton =
        FlatButton().apply {
            text = "Authorize…"
            isEnabled = authorizationAvailable
            toolTipText = "Open your desktop's administrator authentication prompt."
            putClientProperty(
                FlatClientProperties.STYLE,
                "background: #b58129; foreground: #ffffff; borderColor: #b58129; arc: 8",
            )
            addActionListener { authorize(permanent.isSelected) }
        }

    init {
        add(
            JPanel(MigLayout("ins 24, gapy 14, wrap 1, hidemode 3", "[fill, grow]", "[]6[][][][][][]")).apply {
                add(
                    FlatLabel().apply {
                        text = "Allow RuneLite capture on Linux"
                        icon = FlatOptionPaneWarningIcon()
                        iconTextGap = 12
                        font = font.deriveFont(Font.BOLD, 20f)
                    },
                )
                add(
                    paragraph(
                        "Linux is blocking access to RuneLite. Allowing capture requires administrator approval.",
                    ),
                )
                add(permanent)
                add(
                    JPanel(MigLayout("ins 12, gapy 5, wrap 1", "[fill, grow]")).apply {
                        border = BorderFactory.createLineBorder(UIManager.getColor("Actions.Yellow") ?: Color(0xe5b257))
                        add(scopeTitle)
                        add(scopeExplanation)
                    },
                )
                add(
                    paragraph(
                        "Log out of RuneLite and leave it at the login screen. RSProx will retry automatically once access is allowed.",
                    ),
                )
                add(commandBox(command, copyCommand), "growx, w 0:pref")
                add(
                    JPanel(MigLayout("ins 0, gapy 4, wrap 1", "[fill, grow]")).apply {
                        add(paragraph("To undo this change later (optional):"))
                        add(commandBox(restore, copyRestore), "growx, w 0:pref")
                    },
                )
                if (!authorizationAvailable) {
                    add(paragraph("Desktop authorization is unavailable. Copy the command and run it in a terminal."))
                }
                add(error, "growx, w 0:pref")
            },
        )
        permanent.addActionListener {
            updateMode()
            SwingUtilities.getWindowAncestor(this)?.apply {
                pack()
                setLocationRelativeTo(owner)
            }
        }
        updateMode()
        add(FlatSeparator(), "growx")
        add(
            JPanel(MigLayout("ins 16 24, gap 10, fillx", "[]push[]", "[]")).apply {
                add(
                    FlatButton().apply {
                        text = "Cancel"
                        addActionListener { cancel() }
                    },
                    "h 34!",
                )
                add(authorizeButton, "h 34!, w 122!")
            },
        )
    }

    fun busy(busy: Boolean) {
        authorizeButton.isEnabled = authorizationAvailable && !busy
        authorizeButton.text = if (busy) "Authorizing…" else "Authorize…"
        copyCommand.isEnabled = !busy
        copyRestore.isEnabled = !busy
        permanent.isEnabled = !busy
    }

    fun showError(message: String) {
        error.text = message
        error.isVisible = true
        revalidate()
        repaint()
    }

    private fun paragraph(text: String): FlatLabel =
        FlatLabel().apply { this.text = "<html><body style='width: 390px'>$text</body></html>" }

    private fun updateMode() {
        copyCommand.resetFeedback()
        copyRestore.resetFeedback()
        val persistent = permanent.isSelected
        scopeTitle.text = if (persistent) "Persistent, system-wide change" else "Temporary, system-wide change"
        scopeExplanation.text =
            paragraph(
                "Allows programs running as your user to inspect each other. " +
                    if (persistent) {
                        "A dedicated file in /etc/sysctl.d keeps it enabled after reboot until you remove it."
                    } else {
                        "The setting resets when you reboot."
                    },
            ).text
        command.text = LinuxPermissionCommands.enable(persistent)
        command.rows = if (persistent) 3 else 1
        restore.text = LinuxPermissionCommands.restore(originalScope, persistent)
        restore.rows = if (persistent) 2 else 1
        revalidate()
        repaint()
    }

    private fun commandArea(): JTextArea =
        JTextArea().apply {
            isEditable = false
            isOpaque = false
            lineWrap = true
            font = Font(Font.MONOSPACED, Font.PLAIN, 12)
            border = BorderFactory.createEmptyBorder()
        }

    private class CopyCommandButton(
        private val description: String,
        copy: () -> Boolean,
    ) : FlatButton() {
        private val normalForeground = foreground
        private val feedbackTimer = Timer(COPY_CONFIRMATION_MILLIS) { resetFeedback() }.apply { isRepeats = false }

        init {
            text = "Copy"
            icon = AppIcons.Copy
            buttonType = FlatButton.ButtonType.toolBarButton
            isFocusPainted = false
            putClientProperty(FlatClientProperties.STYLE, "focusWidth: 0; innerFocusWidth: 0")
            toolTipText = description
            getAccessibleContext().accessibleName = description
            addActionListener {
                resetFeedback()
                if (copy()) {
                    text = "Copied!"
                    toolTipText = "Copied!"
                    foreground = UIManager.getColor("Actions.Green") ?: Color(0x57ab5a)
                    getAccessibleContext().accessibleDescription = "Command copied to clipboard."
                    feedbackTimer.restart()
                }
            }
        }

        fun resetFeedback() {
            feedbackTimer.stop()
            text = "Copy"
            toolTipText = description
            foreground = normalForeground
            getAccessibleContext().accessibleDescription = null
        }

        override fun removeNotify() {
            resetFeedback()
            super.removeNotify()
        }

        private companion object {
            const val COPY_CONFIRMATION_MILLIS = 1500
        }
    }

    private fun commandBox(
        area: JTextArea,
        copy: FlatButton,
    ): JPanel =
        JPanel(MigLayout("ins 8 10, gap 8, fillx", "[grow, fill][]", "[top]")).apply {
            background = UIManager.getColor("TextArea.background")
            border = BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor") ?: Color(0x55585c))
            add(area, "growx, w 0:pref")
            add(copy, "w 88!, h 26!")
        }
}
