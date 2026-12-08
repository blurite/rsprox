package net.rsprox.gui.sessions

import org.jdesktop.swingx.JXTreeTable
import org.jdesktop.swingx.treetable.DefaultMutableTreeTableNode
import java.awt.Dimension
import java.awt.Point
import java.awt.event.MouseWheelEvent
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTable
import javax.swing.SwingUtilities
import javax.swing.tree.TreePath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LiveTranscriptViewportTest {
    @Test
    fun `trimming rendered rows removes the oldest packet subtrees`() {
        SwingUtilities.invokeAndWait {
            val root = DefaultMutableTreeTableNode("Root")
            val model = LiveTranscriptModel().apply { setRoot(root) }
            val history = LiveTranscriptHistory(model, root, limit = 12)
            val stream = DefaultMutableTreeTableNode("Stream")
            val tick = DefaultMutableTreeTableNode("Tick")
            history.insert(stream, root)
            history.insert(tick, stream)

            val packets = List(12) { index -> DefaultMutableTreeTableNode("Packet $index") }
            val removed = mutableListOf<Any?>()
            for (packet in packets) {
                packet.insert(DefaultMutableTreeTableNode("Details"), 0)
                history.insert(packet, tick)
                history.trim(stream) { removed += it.userObject }
                assertTrue(history.rowCount <= history.limit)
            }
            val visible = (0 until tick.childCount).map { tick.getChildAt(it).userObject }
            assertEquals(packets.map { it.userObject }, removed + visible)
            assertEquals(2 + visible.size * 2, history.rowCount)
        }
    }

    @Test
    fun `revealing earlier rows keeps the reading position and resized columns`() {
        lateinit var checkRestored: () -> Unit
        SwingUtilities.invokeAndWait {
            val root = DefaultMutableTreeTableNode("Root")
            val model =
                LiveTranscriptModel().apply {
                    setColumnIdentifiers(listOf("Protocol", "Content"))
                    setRoot(root)
                }
            val history = LiveTranscriptHistory(model, root)
            val stream = DefaultMutableTreeTableNode("Stream")
            val table = JXTreeTable(model).apply { autoResizeMode = JTable.AUTO_RESIZE_OFF }
            val scroll = JScrollPane(table)
            val anchor = "Reading here"

            fun path(): TreePath {
                val tick = stream.getChildAt(0)
                val row = (0 until tick.childCount).map(tick::getChildAt).first { it.userObject == anchor }
                return TreePath(model.getPathToRoot(row))
            }

            fun populate(earlierRows: Int) {
                val tick = DefaultMutableTreeTableNode("Tick")
                history.insert(tick, stream)
                repeat(earlierRows) { history.insert(DefaultMutableTreeTableNode("Earlier $it"), tick) }
                history.insert(DefaultMutableTreeTableNode(anchor), tick)
                repeat(50) { history.insert(DefaultMutableTreeTableNode("Later $it"), tick) }
            }
            history.insert(stream, root)
            populate(10)
            table.expandAll()
            scroll.setSize(400, 180)
            scroll.doLayout()
            scroll.viewport.viewSize = table.preferredSize
            val viewport = LiveTranscriptViewport(table, scroll) { path() }
            val column = table.columnModel.getColumn(0)
            column.preferredWidth = 210
            column.width = 210

            val offset = 3
            val oldY = table.getCellRect(table.getRowForPath(path()), 0, true).y
            scroll.viewport.viewPosition = Point(0, oldY + offset)
            // A live insert may already have scheduled a viewport adjustment when preview starts.
            viewport.beforeUpdate()
            viewport.updateImmediately {
                history.rebuild(stream) { populate(30) }
                table.expandAll()
            }
            checkRestored = {
                val newY = table.getCellRect(table.getRowForPath(path()), 0, true).y
                assertEquals(newY + offset, scroll.viewport.viewPosition.y)
                assertSame(column, table.columnModel.getColumn(0))
                assertEquals(210, column.width)
            }
            // Verify before the EDT can paint or run deferred SwingX model events.
            checkRestored()
        }
        SwingUtilities.invokeAndWait {}
        SwingUtilities.invokeAndWait { checkRestored() }
    }

    @Test
    fun `dragging the scrollbar takes priority over a queued live update`() {
        lateinit var scroll: JScrollPane
        SwingUtilities.invokeAndWait {
            val table = JXTreeTable()
            table.preferredSize = Dimension(300, 2_000)
            scroll = JScrollPane(table)
            scroll.setSize(300, 180)
            scroll.doLayout()
            scroll.viewport.doLayout()
            val viewport = LiveTranscriptViewport(table, scroll) { null }
            viewport.beforeUpdate()
            scroll.verticalScrollBar.valueIsAdjusting = true
            scroll.verticalScrollBar.value = 120
        }
        SwingUtilities.invokeAndWait {
            assertEquals(120, scroll.verticalScrollBar.value)
            scroll.verticalScrollBar.valueIsAdjusting = false
        }
    }

    @Test
    fun `the viewport gets notified before the wheel moves it`() {
        SwingUtilities.invokeAndWait {
            val view = JPanel().apply { preferredSize = Dimension(1_000, 2_000) }
            val scroll = LiveTranscriptScrollPane().apply { setViewportView(view) }
            scroll.setSize(300, 180)
            scroll.doLayout()
            scroll.viewport.doLayout()
            scroll.verticalScrollBar.unitIncrement = 16
            var valueBeforeScroll = -1
            scroll.beforeWheelScroll = { valueBeforeScroll = scroll.verticalScrollBar.value }

            val wheel =
                MouseWheelEvent(
                    scroll,
                    MouseWheelEvent.MOUSE_WHEEL,
                    0L,
                    0,
                    20,
                    20,
                    0,
                    false,
                    MouseWheelEvent.WHEEL_UNIT_SCROLL,
                    3,
                    1,
                )
            scroll.dispatchEvent(wheel)

            assertEquals(0, valueBeforeScroll)
            assertTrue(scroll.verticalScrollBar.value > 0)
            assertEquals(0, scroll.horizontalScrollBar.value)
            assertTrue(wheel.isConsumed)
        }
    }
}
