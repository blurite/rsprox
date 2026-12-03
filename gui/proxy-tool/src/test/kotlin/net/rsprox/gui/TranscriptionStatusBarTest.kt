package net.rsprox.gui

import java.awt.Dimension
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TranscriptionStatusBarTest {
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
