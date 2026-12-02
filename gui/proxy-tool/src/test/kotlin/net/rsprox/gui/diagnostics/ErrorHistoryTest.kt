package net.rsprox.gui.diagnostics

import org.apache.logging.log4j.Level
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.core.config.DefaultConfiguration
import org.apache.logging.log4j.core.config.LoggerConfig
import java.awt.EventQueue
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ErrorHistoryTest {
    @Test
    fun `captures error logs including non-additive loggers and keeps their causes`() {
        val history = ErrorHistory()
        LoggerContext("error-history-test").use { context ->
            val configuration = DefaultConfiguration()
            configuration.rootLogger.level = Level.ALL
            configuration.addLogger("isolated", LoggerConfig("isolated", Level.ALL, false))
            context.start(configuration)
            attachErrorLogAppender(context, history)

            val logger = context.getLogger("test")
            logger.warn("Normal warning", IllegalArgumentException("Recovered"))
            assertEquals(0L, history.snapshot().total)

            logger.error("A background job failed", IllegalStateException("Root cause"))
            context.getLogger("isolated.child").fatal("A fatal error without a throwable")

            val snapshot = history.snapshot()
            assertEquals(2L, snapshot.total)
            val (fatal, error) = snapshot.entries
            assertEquals("FATAL", fatal.details.level)
            assertEquals("isolated.child", fatal.details.source)
            assertEquals("A background job failed", error.details.message)
            assertTrue(
                error.details.stackTrace
                    .orEmpty()
                    .contains("IllegalStateException: Root cause"),
            )
        }
    }

    @Test
    fun `groups repeated errors and keeps a bounded history`() {
        val history = ErrorHistory(capacity = 2)
        history.recordAt(10, "First")
        val firstId =
            history
                .snapshot()
                .entries
                .single()
                .id
        history.recordAt(20, "Second")
        history.recordAt(30, "First")

        val repeated = history.snapshot().entries.first()
        assertEquals(firstId, repeated.id)
        assertEquals(2L, repeated.occurrences)
        assertEquals(Instant.ofEpochSecond(10), repeated.firstSeen)
        assertEquals(Instant.ofEpochSecond(30), repeated.lastSeen)
        history.recordAt(40, "Third")

        val snapshot = history.snapshot()
        assertEquals(4L, snapshot.total)
        assertEquals(listOf("Third", "First"), snapshot.entries.map { it.details.message })
        history.clear()
        assertEquals(ErrorHistory.Snapshot(0L, emptyList()), history.snapshot())
    }

    @Test
    fun `delivers startup errors and background updates on the event dispatch thread`() {
        val history = ErrorHistory()
        val totals = mutableListOf<Long>()
        history.recordAt(10, "Startup error")
        lateinit var subscription: AutoCloseable
        EventQueue.invokeAndWait {
            subscription =
                history.subscribe {
                    assertTrue(EventQueue.isDispatchThread())
                    totals.add(it.total)
                }
        }
        history.recordAt(20, "Worker error")
        EventQueue.invokeAndWait {
            assertEquals(listOf(1L, 2L), totals)
            subscription.close()
        }
        history.clear()
        EventQueue.invokeAndWait {
            assertEquals(listOf(1L, 2L), totals)
        }
    }

    private fun ErrorHistory.recordAt(
        seconds: Long,
        message: String,
    ) {
        record(Instant.ofEpochSecond(seconds), "ERROR", "test", "worker", message, null)
    }
}
