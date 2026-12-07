package net.rsprox.gui.sessions

import java.awt.Component
import java.awt.event.KeyEvent
import java.beans.PropertyChangeEvent
import javax.swing.JButton
import javax.swing.JTextField
import javax.swing.SwingUtilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TranscriptShiftPreviewTest {
    @Test
    fun `preview spans controls and lasts until the last Shift key is released`() {
        SwingUtilities.invokeAndWait {
            val filter = JButton()
            val search = JTextField()
            val changes = mutableListOf<Boolean>()
            val preview = TranscriptShiftPreview({ it === filter || it === search }) { changes.add(it) }
            val left = shiftEvent(filter, KeyEvent.KEY_PRESSED, KeyEvent.KEY_LOCATION_LEFT)
            assertFalse(preview.dispatchKeyEvent(left))
            preview.dispatchKeyEvent(left)
            preview.dispatchKeyEvent(shiftEvent(search, KeyEvent.KEY_PRESSED, KeyEvent.KEY_LOCATION_RIGHT))
            preview.dispatchKeyEvent(shiftEvent(search, KeyEvent.KEY_RELEASED, KeyEvent.KEY_LOCATION_LEFT))
            assertEquals(listOf(true), changes)
            preview.dispatchKeyEvent(shiftEvent(search, KeyEvent.KEY_RELEASED, KeyEvent.KEY_LOCATION_RIGHT))
            assertEquals(listOf(true, false), changes)
            assertFalse(left.isConsumed)
        }
    }

    @Test
    fun `leaving the window clears a held preview`() {
        SwingUtilities.invokeAndWait {
            val control = JButton()
            val otherWindow = JButton()
            val changes = mutableListOf<Boolean>()
            val preview = TranscriptShiftPreview({ it === control }) { changes.add(it) }
            preview.dispatchKeyEvent(shiftEvent(otherWindow, KeyEvent.KEY_PRESSED, KeyEvent.KEY_LOCATION_LEFT))
            assertEquals(emptyList(), changes)
            preview.dispatchKeyEvent(shiftEvent(control, KeyEvent.KEY_PRESSED, KeyEvent.KEY_LOCATION_LEFT))
            preview.propertyChange(PropertyChangeEvent(control, "focusedWindow", control, null))
            preview.dispatchKeyEvent(shiftEvent(otherWindow, KeyEvent.KEY_RELEASED, KeyEvent.KEY_LOCATION_LEFT))
            assertEquals(listOf(true, false), changes)
        }
    }

    private fun shiftEvent(
        source: Component,
        id: Int,
        location: Int,
    ): KeyEvent {
        return KeyEvent(source, id, 0, 0, KeyEvent.VK_SHIFT, KeyEvent.CHAR_UNDEFINED, location)
    }
}
