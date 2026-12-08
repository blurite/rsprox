package net.rsprox.gui.sessions

import java.awt.Component
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.beans.PropertyChangeEvent
import javax.swing.JButton
import javax.swing.JTextField
import javax.swing.SwingUtilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TranscriptPreviewShortcutTest {
    @Test
    fun `F3 previews across controls until released`() {
        SwingUtilities.invokeAndWait {
            val filter = JButton()
            val search = JTextField()
            val changes = mutableListOf<Boolean>()
            val preview = TranscriptPreviewShortcut({ it === filter || it === search }) { changes.add(it) }
            val press = keyEvent(filter, KeyEvent.KEY_PRESSED)
            assertFalse(preview.dispatchKeyEvent(press))
            preview.dispatchKeyEvent(keyEvent(search, KeyEvent.KEY_PRESSED))
            assertEquals(listOf(true), changes)
            preview.dispatchKeyEvent(keyEvent(search, KeyEvent.KEY_RELEASED))
            assertEquals(listOf(true, false), changes)
            assertFalse(press.isConsumed)
        }
    }

    @Test
    fun `leaving the window clears a held preview`() {
        SwingUtilities.invokeAndWait {
            val control = JButton()
            val otherWindow = JButton()
            val changes = mutableListOf<Boolean>()
            val preview = TranscriptPreviewShortcut({ it === control }) { changes.add(it) }
            preview.dispatchKeyEvent(keyEvent(otherWindow, KeyEvent.KEY_PRESSED))
            assertEquals(emptyList(), changes)
            preview.dispatchKeyEvent(keyEvent(control, KeyEvent.KEY_PRESSED))
            preview.propertyChange(PropertyChangeEvent(control, "focusedWindow", control, null))
            preview.dispatchKeyEvent(keyEvent(otherWindow, KeyEvent.KEY_RELEASED))
            assertEquals(listOf(true, false), changes)
        }
    }

    @Test
    fun `selection modifiers and modified F3 do not toggle preview`() {
        SwingUtilities.invokeAndWait {
            val control = JButton()
            val changes = mutableListOf<Boolean>()
            val preview = TranscriptPreviewShortcut({ it === control }) { changes.add(it) }
            assertFalse(preview.dispatchKeyEvent(keyEvent(control, KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT)))
            assertFalse(preview.dispatchKeyEvent(keyEvent(control, KeyEvent.KEY_PRESSED, KeyEvent.VK_CONTROL)))
            val modifiedShortcut = keyEvent(control, KeyEvent.KEY_PRESSED, modifiers = InputEvent.CTRL_DOWN_MASK)
            assertFalse(preview.dispatchKeyEvent(modifiedShortcut))
            assertEquals(emptyList(), changes)
        }
    }

    private fun keyEvent(
        source: Component,
        id: Int,
        key: Int = KeyEvent.VK_F3,
        modifiers: Int = 0,
    ): KeyEvent {
        return KeyEvent(source, id, 0, modifiers, key, KeyEvent.CHAR_UNDEFINED)
    }
}
