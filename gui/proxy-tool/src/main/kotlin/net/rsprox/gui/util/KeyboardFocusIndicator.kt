package net.rsprox.gui.util

import com.formdev.flatlaf.FlatClientProperties
import java.awt.AWTEvent
import java.awt.Component
import java.awt.EventQueue
import java.awt.KeyboardFocusManager
import java.awt.Window
import java.awt.event.AWTEventListener
import java.awt.event.FocusEvent
import java.awt.event.HierarchyEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.util.function.Predicate
import javax.swing.JComponent
import javax.swing.JPopupMenu
import javax.swing.SwingUtilities

internal fun Component.showFocusForKeyboardNavigation() {
    var keyboardFocusVisible = EventQueue.getCurrentEvent() is KeyEvent
    val keyboardFocusOwner = Predicate<JComponent> { keyboardFocusVisible && it.isEnabled && it.hasFocus() }
    val listener =
        AWTEventListener { event ->
            if (event.id != MouseEvent.MOUSE_PRESSED && event.id != FocusEvent.FOCUS_GAINED) return@AWTEventListener
            val source = event.source as? Component ?: return@AWTEventListener
            if (!source.belongsTo(this)) return@AWTEventListener

            when (event) {
                is MouseEvent -> {
                    keyboardFocusVisible = false
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner?.repaint()
                }
                is FocusEvent -> {
                    when (event.cause) {
                        FocusEvent.Cause.TRAVERSAL,
                        FocusEvent.Cause.TRAVERSAL_FORWARD,
                        FocusEvent.Cause.TRAVERSAL_BACKWARD,
                        FocusEvent.Cause.TRAVERSAL_UP,
                        FocusEvent.Cause.TRAVERSAL_DOWN,
                        -> keyboardFocusVisible = true
                        else -> Unit
                    }
                    (source as? JComponent)?.putClientProperty(
                        FlatClientProperties.COMPONENT_FOCUS_OWNER,
                        keyboardFocusOwner,
                    )
                    source.repaint()
                }
            }
        }
    addHierarchyListener { event ->
        if (event.changeFlags and HierarchyEvent.DISPLAYABILITY_CHANGED.toLong() == 0L) return@addHierarchyListener
        if (isDisplayable) {
            toolkit.addAWTEventListener(listener, AWTEvent.FOCUS_EVENT_MASK or AWTEvent.MOUSE_EVENT_MASK)
        } else {
            toolkit.removeAWTEventListener(listener)
        }
    }
}

private fun Component.belongsTo(root: Component): Boolean {
    // Combo box popups can live in another window. Their invoker identifies the owning control.
    val popup = (this as? JPopupMenu) ?: SwingUtilities.getAncestorOfClass(JPopupMenu::class.java, this) as? JPopupMenu
    val source = popup?.invoker ?: this
    if (SwingUtilities.isDescendingFrom(source, root)) return true
    if (root !is Window) return false

    val window = (source as? Window) ?: SwingUtilities.getWindowAncestor(source)
    return generateSequence(window) { it.owner }.any { it === root }
}
