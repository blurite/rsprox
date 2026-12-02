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
            AWTEvent.FOCUS_EVENT_MASK or AWTEvent.MOUSE_EVENT_MASK or AWTEvent.KEY_EVENT_MASK,
        )
        installed = true
    }

    private fun onEvent(event: AWTEvent) {
        when (event.id) {
            MouseEvent.MOUSE_PRESSED -> setKeyboardFocusVisible(false)
            KeyEvent.KEY_PRESSED -> {
                when ((event as KeyEvent).keyCode) {
                    KeyEvent.VK_SHIFT,
                    KeyEvent.VK_CONTROL,
                    KeyEvent.VK_ALT,
                    KeyEvent.VK_ALT_GRAPH,
                    KeyEvent.VK_META,
                    -> Unit
                    else -> setKeyboardFocusVisible(true)
                }
            }
            FocusEvent.FOCUS_GAINED -> focusGained(event as FocusEvent)
        }
    }

    private fun focusGained(event: FocusEvent) {
        when (event.cause) {
            FocusEvent.Cause.MOUSE_EVENT -> setKeyboardFocusVisible(false)
            FocusEvent.Cause.TRAVERSAL,
            FocusEvent.Cause.TRAVERSAL_FORWARD,
            FocusEvent.Cause.TRAVERSAL_BACKWARD,
            FocusEvent.Cause.TRAVERSAL_UP,
            FocusEvent.Cause.TRAVERSAL_DOWN,
            -> setKeyboardFocusVisible(true)
            else -> Unit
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
