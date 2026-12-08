package net.rsprox.observer

import net.rsprox.observer.internal.EventMailbox
import net.rsprox.observer.internal.NetworkObserver
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClientObserverTest {
    @TempDir
    internal lateinit var directory: Path

    @Test
    fun `a missed login waits for the login screen and starts a fresh capture in the same listener`() {
        val handle = ProcessHandle.current()
        val identity = ProcessIdentity(handle.pid(), handle.info().startInstant().orElse(Instant.EPOCH))
        val client = ObservedClient(identity, directory.resolve("test-client"))
        val preparations = AtomicInteger()
        val captures = AtomicInteger()
        val listeners = AtomicInteger()
        val nextLogin = CountDownLatch(1)
        val statuses = CopyOnWriteArrayList<ObservationStatus>()
        val events = CopyOnWriteArrayList<String>()
        val process =
            object : ObservedProcess(client, 0) {
                override fun prepare(options: ObservationOptions): LoginCapture {
                    if (preparations.incrementAndGet() == 2) {
                        throw ObservationException(
                            ObservationFailureKind.LOGIN_CONTEXT,
                            ObservationStage.STARTING_READER,
                        )
                    }
                    return object : LoginCapture {
                        override val networkApi = "test"

                        override fun capture(connection: Long): LoginSnapshot {
                            error("The test publishes login events directly.")
                        }

                        override fun close() {}
                    }
                }
            }
        val discovery =
            object : ProcessDiscovery {
                private var discovered = false

                override fun poll(): List<ObservedProcess> {
                    if (discovered) return emptyList()
                    discovered = true
                    return listOf(process)
                }

                override fun close() {}
            }
        val factory =
            ObservationListenerFactory { _, _ ->
                listeners.incrementAndGet()
                object : ObservationListener {
                    override fun status(
                        status: ObservationStatus,
                        message: String,
                    ) {
                        statuses.add(status)
                    }

                    override fun event(event: ObservationEvent) {
                        when (event) {
                            is ObservationEvent.Login -> {
                                events.add("login ${event.connection} ${event.snapshot.worldId}")
                                if (event.snapshot.worldId == 302) nextLogin.countDown()
                            }
                            is ObservationEvent.Bytes -> events.add("bytes ${event.connection}")
                            is ObservationEvent.Disconnected -> events.add("disconnect ${event.connection}")
                        }
                    }

                    override fun close() {}
                }
            }
        ClientObserver(
            ObservationOptions(directory, pollMillis = 100),
            ManagedClientRegistry(),
            factory,
            listOf(discovery),
        ) { _, _, mailbox, _ ->
            val attempt = captures.incrementAndGet()
            object : NetworkObserver {
                override fun run() {
                    mailbox.publish(EventMailbox.Item.Status(ObservationStatus.READY, "Waiting for login."))
                    val snapshot = LoginSnapshot(emptyList(), 300 + attempt, "test", 0, emptyList())
                    mailbox.publish(
                        EventMailbox.Item.Event(ObservationEvent.Login(1, snapshot)) {
                            events.add("validated ${snapshot.worldId}")
                        },
                    )
                    if (attempt == 1) {
                        mailbox.publish(
                            EventMailbox.Item.Event(
                                ObservationEvent.Bytes(2, TrafficDirection.CLIENT_TO_SERVER, byteArrayOf(1)),
                            ),
                        )
                        throw ObservationException(
                            ObservationFailureKind.LOGIN_CONTEXT,
                            ObservationStage.RECOVERING_LOGIN,
                        )
                    }
                }

                override fun close() {}
            }
        }.use {
            assertTrue(nextLogin.await(15, TimeUnit.SECONDS), "Capture did not recover")
        }

        assertEquals(1, listeners.get())
        assertEquals(3, preparations.get())
        assertEquals(2, captures.get())
        assertTrue(ObservationStatus.FAILED !in statuses)
        assertEquals(
            listOf(
                "validated 301",
                "login 1 301",
                "bytes 2",
                "disconnect 1",
                "disconnect 2",
                "validated 302",
                "login 1 302",
            ),
            events.toList(),
        )
        assertEquals(
            listOf(
                ObservationStatus.READY,
                ObservationStatus.WAITING_FOR_LOGIN_SCREEN,
                ObservationStatus.WAITING_FOR_LOGIN_SCREEN,
                ObservationStatus.READY,
            ),
            statuses.filter { it == ObservationStatus.READY || it == ObservationStatus.WAITING_FOR_LOGIN_SCREEN },
        )
    }
}
