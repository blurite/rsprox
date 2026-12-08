package net.rsprox.gui.sessions

import java.awt.Component
import java.awt.KeyEventDispatcher
import java.awt.KeyboardFocusManager
import java.awt.event.KeyEvent
import java.beans.PropertyChangeEvent
import java.beans.PropertyChangeListener

internal const val TRANSCRIPT_PREVIEW_KEY = KeyEvent.VK_F3

internal class TranscriptPreviewShortcut(
    private val acceptsSource: (Component) -> Boolean,
    private val onChange: (Boolean) -> Unit,
) : KeyEventDispatcher,
    PropertyChangeListener {
    private var held = false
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
        if (e.keyCode != TRANSCRIPT_PREVIEW_KEY) return false
        when (e.id) {
            KeyEvent.KEY_PRESSED -> {
                if (!held &&
                    acceptsSource(e.component) &&
                    !e.isShiftDown &&
                    !e.isControlDown &&
                    !e.isAltDown &&
                    !e.isMetaDown
                ) {
                    held = true
                    onChange(true)
                }
            }
            KeyEvent.KEY_RELEASED -> reset()
        }
        return false
    }

    override fun propertyChange(event: PropertyChangeEvent) {
        reset()
    }

    internal fun reset() {
        if (!held) return
        held = false
        onChange(false)
    }
}
