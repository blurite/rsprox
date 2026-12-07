package net.rsprox.gui.sessions

import java.awt.Component
import java.awt.KeyEventDispatcher
import java.awt.KeyboardFocusManager
import java.awt.event.KeyEvent
import java.beans.PropertyChangeEvent
import java.beans.PropertyChangeListener

internal class TranscriptShiftPreview(
    private val acceptsSource: (Component) -> Boolean,
    private val onChange: (Boolean) -> Unit,
) : KeyEventDispatcher,
    PropertyChangeListener {
    private val heldKeys = mutableSetOf<Int>()
    private var focusManager: KeyboardFocusManager? = null

    internal fun install() {
        val manager = KeyboardFocusManager.getCurrentKeyboardFocusManager()
        focusManager = manager
        manager.addKeyEventDispatcher(this)
        manager.addPropertyChangeListener("focusedWindow", this)
    }

    internal fun uninstall() {
        focusManager?.removeKeyEventDispatcher(this)
        focusManager?.removePropertyChangeListener("focusedWindow", this)
        focusManager = null
        reset()
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.keyCode != KeyEvent.VK_SHIFT) return false
        when (e.id) {
            KeyEvent.KEY_PRESSED -> {
                if (!acceptsSource(e.component) || e.isControlDown || e.isAltDown || e.isMetaDown) return false
                val wasHeld = heldKeys.isNotEmpty()
                heldKeys.add(e.keyLocation)
                if (!wasHeld) onChange(true)
            }
            KeyEvent.KEY_RELEASED -> if (heldKeys.remove(e.keyLocation) && heldKeys.isEmpty()) onChange(false)
        }
        return false
    }

    override fun propertyChange(event: PropertyChangeEvent) {
        reset()
    }

    internal fun reset() {
        if (heldKeys.isEmpty()) return
        heldKeys.clear()
        onChange(false)
    }
}
