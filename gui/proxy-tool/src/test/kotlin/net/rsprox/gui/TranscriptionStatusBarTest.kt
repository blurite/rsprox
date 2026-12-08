package net.rsprox.gui

import net.rsprox.observer.ObservationStatus
import java.awt.Component
import java.awt.Container
import java.awt.Dimension
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.TimeUnit
import javax.swing.JLabel
import javax.swing.SwingUtilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TranscriptionStatusBarTest {
    @Test
    fun `bandwidth stays at the right edge when connection labels change`() {
        val pool = ForkJoinPool(1)
        try {
            SwingUtilities.invokeAndWait {
                val bar = StatusBar(TranscriptionManager(pool))
                bar.setSize(1_500, bar.preferredSize.height)

                fun layout(component: Container) {
                    component.doLayout()
                    component.components.filterIsInstance<Container>().forEach(::layout)
                }

                fun labels(component: Component): Sequence<JLabel> =
                    when (component) {
                        is JLabel -> sequenceOf(component)
                        is Container -> component.components.asSequence().flatMap(::labels)
                        else -> emptySequence()
                    }

                fun bandwidthRightEdge(): Int {
                    layout(bar)
                    val upload = labels(bar).single { it.isVisible && it.text?.startsWith("Up:") == true }
                    return SwingUtilities.convertPoint(upload, upload.width, 0, bar).x
                }

                bar.updateBandIn(1)
                bar.updateBandOut(0)
                val rightEdge = bandwidthRightEdge()
                assertTrue(rightEdge > 1_475, "Bandwidth ended at x=$rightEdge")
                bar.updateUser("Example player")
                bar.updateWorld("Lobby 1149")
                assertEquals(rightEdge, bandwidthRightEdge())
                bar.updateObservationStatus(ObservationStatus.PREPARING, "Connecting")
                bar.updateWorld("")
                assertEquals(rightEdge, bandwidthRightEdge())
                bar.hideBandwidth()
                bar.updateBandIn(20_000)
                bar.updateBandOut(32)
                assertEquals(rightEdge, bandwidthRightEdge())
            }
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `transcription progress keeps the status bar the same size`() {
        val pool = ForkJoinPool(1)
        val release = CountDownLatch(1)
        val manager = TranscriptionManager(pool)
        lateinit var statusBar: StatusBar
        lateinit var initialSize: Dimension
        try {
            SwingUtilities.invokeAndWait {
                statusBar = StatusBar(manager)
                initialSize = statusBar.preferredSize
                manager.submit("Example recording") { release.await() }
                assertEquals(initialSize, statusBar.preferredSize)
            }
            release.countDown()
            assertTrue(pool.awaitQuiescence(5, TimeUnit.SECONDS))
            SwingUtilities.invokeAndWait {
                assertEquals(initialSize, statusBar.preferredSize)
                manager.clearFinished()
                assertEquals(initialSize, statusBar.preferredSize)
            }
        } finally {
            release.countDown()
            pool.shutdownNow()
        }
    }
}
