package net.rsprox.gui.sessions

import com.formdev.flatlaf.extras.components.FlatScrollPane
import java.awt.event.MouseWheelEvent

internal class LiveTranscriptScrollPane : FlatScrollPane() {
    internal var beforeWheelScroll: (() -> Unit)? = null

    override fun processMouseWheelEvent(event: MouseWheelEvent) {
        beforeWheelScroll?.invoke()
        super.processMouseWheelEvent(event)
    }
}
