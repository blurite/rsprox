package net.rsprox.gui.sessions

import com.formdev.flatlaf.extras.components.FlatScrollPane
import java.awt.event.InputEvent
import java.awt.event.MouseWheelEvent

/** Keeps the regular vertical wheel behavior while Shift is used to preview transcript rows. */
internal class LiveTranscriptScrollPane(
    private val isPreviewing: () -> Boolean,
) : FlatScrollPane() {
    internal var beforeWheelScroll: (() -> Unit)? = null

    override fun processMouseWheelEvent(event: MouseWheelEvent) {
        beforeWheelScroll?.invoke()
        if (!event.isShiftDown || !isPreviewing()) {
            super.processMouseWheelEvent(event)
            return
        }
        val vertical =
            MouseWheelEvent(
                this,
                event.id,
                event.`when`,
                event.modifiersEx and InputEvent.SHIFT_DOWN_MASK.inv(),
                event.x,
                event.y,
                event.xOnScreen,
                event.yOnScreen,
                event.clickCount,
                event.isPopupTrigger,
                event.scrollType,
                event.scrollAmount,
                event.wheelRotation,
                event.preciseWheelRotation,
            )
        super.processMouseWheelEvent(vertical)
        if (vertical.isConsumed) event.consume()
    }
}
