package net.rsprox.proxy.observer

import net.rsprox.observer.LoginSnapshot
import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.TrafficDirection
import net.rsprox.proxy.filters.DefaultPropertyFilterSetStore
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.settings.DefaultSettingSetStore
import net.rsprox.proxy.util.NopSessionMonitor
import org.junit.jupiter.api.io.TempDir
import java.io.IOException
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ObservedClientSessionTest {
    @TempDir
    internal lateinit var directory: Path

    private val statuses = mutableListOf<ObservationStatus>()
    private val diagnostics = mutableListOf<ObservationDiagnostic>()
    private val snapshot = LoginSnapshot(emptyList(), 301, "", 0, emptyList())

    @Test
    fun `only a unique match can start a recording`() {
        assertEquals(ObservationFailureKind.LOGIN_NO_MATCH, loginMatchFailure(0))
        assertNull(loginMatchFailure(1))
        assertEquals(ObservationFailureKind.LOGIN_AMBIGUOUS, loginMatchFailure(2))
    }

    @Test
    fun `a skipped first login ignores late events and allows a new attempt before disconnect`() {
        observe { session ->
            session.event(ObservationEvent.Login(1, snapshot))
            session.event(request(1))
            session.event(response(1, 15))
            assertEquals(ObservationFailureKind.RECONNECT_UNAVAILABLE, diagnostics.single().kind)
            assertEquals(ObservationStage.DECODING_SESSION, diagnostics.single().stage)
            assertEquals(listOf(ObservationStatus.STARTING, ObservationStatus.LOGIN_SKIPPED), statuses)

            session.event(ObservationEvent.Login(1, snapshot))
            session.event(response(1, 15))
            assertEquals(1, diagnostics.size)
            session.event(request(2))
            session.event(response(2, 15))
            session.event(ObservationEvent.Login(2, snapshot))
            assertEquals(2, statuses.count { it == ObservationStatus.STARTING })
            assertEquals(2, diagnostics.size)
        }
    }

    @Test
    fun `disconnect allows reuse of a skipped connection ID and server rejection stays silent`() {
        observe { session ->
            session.event(ObservationEvent.Login(1, snapshot))
            session.event(request(1))
            session.event(response(1, 2)) // Missing metadata.
            assertEquals(ObservationFailureKind.LOGIN_INVALID, diagnostics.single().kind)
            session.event(ObservationEvent.Disconnected(1))
            assertEquals(ObservationStatus.DISCONNECTED, statuses.last())

            session.event(ObservationEvent.Login(1, snapshot))
            session.event(request(1))
            session.event(response(1, 3))
            session.event(ObservationEvent.Disconnected(1))
            assertEquals(1, diagnostics.size)

            session.event(ObservationEvent.Login(1, snapshot))
            session.event(request(1))
            session.event(response(1, 15))
            assertEquals(ObservationFailureKind.RECONNECT_UNAVAILABLE, diagnostics.last().kind)
        }
    }

    @Test
    fun `login buffer overflow is reported once even if the snapshot arrives late`() {
        observe { session ->
            val overflow = ByteArray(4 * 1024 * 1024 + 1)
            session.event(ObservationEvent.Bytes(1, TrafficDirection.SERVER_TO_CLIENT, overflow))
            session.event(ObservationEvent.Login(1, snapshot))
            session.event(request(1))
            assertEquals(ObservationFailureKind.LOGIN_BUFFER_LIMIT, diagnostics.single().kind)
            assertEquals(listOf(ObservationStatus.LOGIN_SKIPPED), statuses)
        }
    }

    @Test
    fun `a fresh login reaches cache setup after a skip and setup failures still reach the worker`() {
        observe { session ->
            session.event(ObservationEvent.Login(1, snapshot))
            session.event(request(1))
            session.event(response(1, 2))
            session.event(ObservationEvent.Disconnected(1))
            session.event(ObservationEvent.Login(2, snapshot))
            session.event(request(2))
            // A valid envelope with no cache available is a setup failure.
            val reply =
                ByteArray(23).apply {
                    this[9] = 2
                    this[10] = 13
                }
            assertFailsWith<IOException> {
                session.event(ObservationEvent.Bytes(2, TrafficDirection.SERVER_TO_CLIENT, reply))
            }
            assertEquals(ObservationStatus.STARTING, statuses.last())
            assertEquals(ObservationFailureKind.LOGIN_INVALID, diagnostics.single().kind)
        }
    }

    private fun observe(block: (ObservedClientSession) -> Unit) {
        ObservedCacheStore().use { caches ->
            ObservedClientSession(
                caches,
                DecoderLoader(),
                NopSessionMonitor,
                DefaultPropertyFilterSetStore(directory),
                DefaultSettingSetStore(directory),
                60,
                onStatus = { status, _ -> statuses.add(status) },
                onDiagnostic = diagnostics::add,
                stop = { error("A skipped login must not stop observation.") },
            ).use(block)
        }
    }

    private fun request(id: Long): ObservationEvent.Bytes {
        val bytes = ByteArray(18)
        bytes[0] = 14
        bytes[1] = 16
        bytes[3] = 14
        return ObservationEvent.Bytes(id, TrafficDirection.CLIENT_TO_SERVER, bytes)
    }

    private fun response(id: Long, code: Byte): ObservationEvent.Bytes =
        ObservationEvent.Bytes(id, TrafficDirection.SERVER_TO_CLIENT, ByteArray(12).apply { this[9] = code })
}
