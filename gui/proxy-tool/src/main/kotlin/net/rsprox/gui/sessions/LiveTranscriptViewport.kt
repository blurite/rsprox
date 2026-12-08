package net.rsprox.gui.sessions

import org.jdesktop.swingx.JXTreeTable
import java.awt.Point
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import javax.swing.JScrollPane
import javax.swing.SwingUtilities
import javax.swing.tree.TreePath

/** Keeps model updates from being mistaken for user scrolling. */
internal class LiveTranscriptViewport(
    private val table: JXTreeTable,
    private val scrollPane: JScrollPane,
    private val restorePath: (TreePath) -> TreePath?,
) {
    private var followingTail = true
    private var pendingScroll: ScrollAnchor? = null
    private var previousMaximum = scrollPane.verticalScrollBar.model.maximum
    private var previousExtent = scrollPane.verticalScrollBar.model.extent

    init {
        scrollPane.verticalScrollBar.addAdjustmentListener { event ->
            val model = scrollPane.verticalScrollBar.model
            val resized = model.maximum != previousMaximum || model.extent != previousExtent
            previousMaximum = model.maximum
            previousExtent = model.extent
            if (event.valueIsAdjusting && pendingScroll == null) {
                followingTail = false
            } else if (pendingScroll == null && !resized) {
                followingTail = model.value + model.extent >= model.maximum
            }
        }
        table.addComponentListener(
            object : ComponentAdapter() {
                override fun componentResized(e: ComponentEvent) {
                    if (pendingScroll == null && followingTail) scrollToBottom()
                }
            },
        )
    }

    internal fun followTail() {
        followingTail = true
        beforeUpdate()
    }

    internal fun beforeUpdate() {
        if (pendingScroll != null || scrollPane.verticalScrollBar.valueIsAdjusting) return
        val anchor = captureAnchor()
        pendingScroll = anchor
        // Coalesce ordinary live packet inserts.
        SwingUtilities.invokeLater {
            if (pendingScroll !== anchor) return@invokeLater
            if (scrollPane.verticalScrollBar.valueIsAdjusting) {
                followingTail = false
                beforeUserScroll()
            } else {
                restorePosition(anchor)
            }
        }
    }

    internal fun beforeUserScroll() {
        pendingScroll = null
    }

    internal fun updateImmediately(update: () -> Unit) {
        val anchor = pendingScroll ?: captureAnchor()
        pendingScroll = anchor
        try {
            update()
        } finally {
            // Finish laying out the replacement and position it before Swing can paint it.
            restorePosition(anchor)
        }
    }

    private fun captureAnchor(): ScrollAnchor {
        val position = scrollPane.viewport.viewPosition
        val row = table.rowAtPoint(Point(0, position.y))
        val path = if (row >= 0) table.getPathForRow(row) else null
        val offset = if (row >= 0) position.y - table.getCellRect(row, 0, true).y else 0
        return ScrollAnchor(position, path, offset)
    }

    private fun restorePosition(anchor: ScrollAnchor) {
        try {
            scrollPane.doLayout()
            scrollPane.viewport.doLayout()
            val maximum = maximumY()
            val y =
                if (followingTail) {
                    maximum
                } else {
                    val original = anchor.path?.let(table::getRowForPath) ?: -1
                    val row = if (original >= 0) original else visibleRow(anchor.path?.let(restorePath))
                    if (row >= 0) table.getCellRect(row, 0, true).y + anchor.offset else anchor.position.y
                }
            scrollPane.viewport.viewPosition = Point(anchor.position.x, y.coerceIn(0, maximum))
        } finally {
            pendingScroll = null
        }
    }

    private fun visibleRow(path: TreePath?): Int {
        var current = path
        while (current != null) {
            val row = table.getRowForPath(current)
            if (row >= 0) return row
            current = current.parentPath
        }
        return -1
    }

    private fun maximumY(): Int {
        val viewport = scrollPane.viewport
        return (viewport.viewSize.height - viewport.extentSize.height).coerceAtLeast(0)
    }

    private fun scrollToBottom() {
        val viewport = scrollPane.viewport
        viewport.viewPosition = Point(viewport.viewPosition.x, maximumY())
    }

    private class ScrollAnchor(
        val position: Point,
        val path: TreePath?,
        val offset: Int,
    )
}
