package net.rsprox.gui.util

import com.formdev.flatlaf.FlatClientProperties
import java.awt.AWTEvent
import java.awt.Component
import java.awt.KeyboardFocusManager
import java.awt.Toolkit
import java.awt.event.FocusEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.util.function.Predicate
import javax.swing.JComponent
import javax.swing.JViewport

internal object KeyboardFocusIndicator {
    private var installed = false
    private var keyboardFocusVisible = false
    private val keyboardFocusOwner = Predicate<JComponent> { keyboardFocusVisible && it.isEnabled && it.hasFocus() }

    fun install() {
        if (installed) return
        Toolkit.getDefaultToolkit().addAWTEventListener(
            ::onEvent,
            AWTEvent.FOCUS_EVENT_MASK or AWTEvent.MOUSE_EVENT_MASK,
        )
        // Observe Tab before Swing consumes it for focus traversal.
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(::onKeyEvent)
        installed = true
    }

    private fun onEvent(event: AWTEvent) {
        when (event.id) {
            MouseEvent.MOUSE_PRESSED -> setKeyboardFocusVisible(false)
            FocusEvent.FOCUS_GAINED -> focusGained(event as FocusEvent)
        }
    }

    private fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.id != KeyEvent.KEY_PRESSED) return false
        when (event.keyCode) {
            KeyEvent.VK_SHIFT,
            KeyEvent.VK_CONTROL,
            KeyEvent.VK_ALT,
            KeyEvent.VK_ALT_GRAPH,
            KeyEvent.VK_META,
            -> Unit
            else -> setKeyboardFocusVisible(true)
        }
        return false
    }

    private fun focusGained(event: FocusEvent) {
        // Swing can report traversal when restoring focus after a tab closes.
        if (event.cause == FocusEvent.Cause.MOUSE_EVENT) {
            setKeyboardFocusVisible(false)
        }
        val component = event.component as? JComponent ?: return
        val property = FlatClientProperties.COMPONENT_FOCUS_OWNER
        if (component.getClientProperty(property) == null) {
            component.putClientProperty(property, keyboardFocusOwner)
        }
        repaintFocus(component)
    }

    private fun setKeyboardFocusVisible(visible: Boolean) {
        if (keyboardFocusVisible == visible) return
        keyboardFocusVisible = visible
        KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner?.let(::repaintFocus)
    }

    private fun repaintFocus(component: Component) {
        // A scroll pane paints the focus border of its view.
        val scrollPane = (component.parent as? JViewport)?.parent
        (scrollPane ?: component).repaint()
    }
}
