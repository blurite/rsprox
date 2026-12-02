package net.rsprox.gui.dialogs

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.FlatSVGUtils
import java.awt.Component
import java.awt.event.KeyEvent
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JOptionPane
import javax.swing.KeyStroke
import javax.swing.UIManager

public object Dialogs {
    public fun showInputString(
        parent: Component? = null,
        title: String,
        message: String,
        initialValue: String = "",
    ): String? {
        return JOptionPane.showInputDialog(
            parent,
            message,
            title,
            JOptionPane.QUESTION_MESSAGE,
            null,
            null,
            initialValue,
        ) as String?
    }

    public fun showError(
        parent: Component? = null,
        title: String = "Error",
        message: String,
    ) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE)
    }

    internal fun showStartupError(
        title: String,
        message: String,
    ) {
        val accent = UIManager.getColor("Button.focusedBorderColor")
        val ok =
            JButton(UIManager.getString("OptionPane.okButtonText") ?: "OK").apply {
                isDefaultCapable = false
                isRolloverEnabled = true
                putClientProperty(
                    FlatClientProperties.STYLE,
                    mapOf(
                        "focusColor" to UIManager.getColor("Label.disabledForeground"),
                        "focusedBackground" to UIManager.getColor("Button.background"),
                        "focusedForeground" to UIManager.getColor("Button.foreground"),
                        "focusedBorderColor" to UIManager.getColor("Button.borderColor"),
                        "hoverBorderColor" to accent,
                        "pressedBorderColor" to accent,
                    ),
                )
            }
        val pane = JOptionPane(message, JOptionPane.ERROR_MESSAGE, JOptionPane.DEFAULT_OPTION, null, arrayOf(ok))
        ok.addActionListener { pane.value = JOptionPane.OK_OPTION }

        val dialog = pane.createDialog(null, title)
        try {
            dialog.iconImages = FlatSVGUtils.createWindowIconImages("/favicon.svg")
            dialog.rootPane.putClientProperty(FlatClientProperties.USE_WINDOW_DECORATIONS, true)
            dialog.rootPane.putClientProperty(FlatClientProperties.TITLE_BAR_SHOW_ICON, true)
            dialog.rootPane.registerKeyboardAction(
                { ok.doClick(0) },
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW,
            )
            dialog.isVisible = true
        } finally {
            dialog.dispose()
        }
    }
}
