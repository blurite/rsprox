package net.rsprox.observer.internal.macos

import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.TrafficDirection
import net.rsprox.observer.internal.EventMailbox
import net.rsprox.observer.internal.NetworkObserver
import net.rsprox.observer.internal.ServerLoginProbe
import net.rsprox.observer.macos.MacBroker
import net.rsprox.observer.macos.MacProcesses
import java.io.EOFException
import java.io.IOException
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicBoolean

/** Passive capture: no breakpoints or pauses. Every game flow must be observed from its TCP SYN. */
internal class MacNetworkObserver(
    private val identity: ProcessIdentity,
    private val reader: LoginCapture,
    private val mailbox: EventMailbox,
    private val options: ObservationOptions,
) : NetworkObserver {
    private data class Endpoints(
        val client: InetSocketAddress,
        val server: InetSocketAddress,
    )

    private val stopping = AtomicBoolean()
    private val flows = LinkedHashMap<Endpoints, Flow>()
    private val budget = TrafficBudget(options.maximumBufferedBytes)
    private var nextConnection = 0L

    @Volatile private var capture: MacBroker.Capture? = null

    private inner class Flow(
        val endpoints: Endpoints,
    ) : AutoCloseable {
        val id = ++nextConnection
        var game: Boolean? = null
        var awaitingCapture = false
        private var captured = false
        private var deadline = 0L
        private var outgoingPrefix = 0
        private var loginAssociated = false
        private var serverPrefix = 0
        private val probe = ServerLoginProbe()
        val outgoing = TcpStream(budget) { bytes -> accept(false, bytes) }
        val incoming = TcpStream(budget) { bytes -> accept(true, bytes) }

        private fun accept(
            server: Boolean,
            bytes: ByteArray,
        ) {
            if (game == null && !server) {
                game = bytes.first().toInt() and 255 == LOGIN_HANDSHAKE
                if (game == true) {
                    reader.loginStarted(id)
                    if (!reader.captureOnLoginRequest) reader.loginSent(id, endpoints.server)
                }
            }
            if (game != true) return
            if (reader.captureOnLoginRequest && !loginAssociated) {
                if (server) {
                    require(serverPrefix <= MAX_LOGIN_PREFIX_BYTES - bytes.size) { "Native login prefix is too large." }
                    serverPrefix += bytes.size
                } else {
                    for (byte in bytes) {
                        if (outgoingPrefix++ == 0) continue // One-byte game handshake.
                        require(byte.toInt() and 255 in reader.loginRequestTypes) { "Unexpected native login request." }
                        reader.loginSent(id, endpoints.server, serverPrefix)
                        loginAssociated = true
                        awaitingCapture = true
                        deadline = System.nanoTime() + CAPTURE_TIMEOUT_NANOS
                        break
                    }
                }
            }
            mailbox.publish(
                EventMailbox.Item.Event(
                    ObservationEvent.Bytes(
                        id,
                        if (server) TrafficDirection.SERVER_TO_CLIENT else TrafficDirection.CLIENT_TO_SERVER,
                        bytes,
                    ),
                ),
            )
            if (!reader.captureOnLoginRequest && server && !captured && probe.beforeDelivery(bytes)) {
                awaitingCapture = true
                deadline = System.nanoTime() + CAPTURE_TIMEOUT_NANOS
            }
        }

        fun snapshot() {
            if (!awaitingCapture) return
            if (System.nanoTime() >=
                deadline
            ) {
                throw ObservationException(ObservationFailureKind.LOGIN_CONTEXT, ObservationStage.RECOVERING_LOGIN)
            }
            try {
                val value = reader.capture(id)
                mailbox.publish(EventMailbox.Item.Event(ObservationEvent.Login(id, value)) { reader.validate(value) })
                captured = true
                awaitingCapture = false
            } catch (error: IllegalArgumentException) {
                if (System.nanoTime() >=
                    deadline
                ) {
                    throw ObservationException(
                        ObservationFailureKind.LOGIN_CONTEXT,
                        ObservationStage.RECOVERING_LOGIN,
                        error,
                    )
                }
            } catch (error: IOException) {
                if (System.nanoTime() >=
                    deadline
                ) {
                    throw ObservationException(
                        ObservationFailureKind.LOGIN_CONTEXT,
                        ObservationStage.RECOVERING_LOGIN,
                        error,
                    )
                }
            }
        }

        override fun close() {
            outgoing.close()
            incoming.close()
            if (game == true && !stopping.get()) {
                reader.disconnected(id)
                mailbox.publish(EventMailbox.Item.Event(ObservationEvent.Disconnected(id)))
            }
        }
    }

    override fun run() {
        require(reader.networkApi == "pktap")
        val process = MacProcesses.inspect(identity.pid.toInt())
        require(process.startedAt == identity.startedAt) { "Client process identity changed." }
        MacBroker.capture(process.pid, process.identity, options.maximumBufferedBytes).use { stream ->
            capture = stream
            if (stopping.get()) return
            mailbox.publish(EventMailbox.Item.Status(ObservationStatus.READY, "Waiting for login."))
            try {
                while (!stopping.get()) {
                    val packet = stream.next()
                    if (packet != null) receive(packet)
                    for (flow in flows.values) {
                        if (flow.game == true) {
                            flow.outgoing.checkGap()
                            flow.incoming.checkGap()
                            flow.snapshot()
                        }
                    }
                }
            } catch (_: EOFException) {
                if (ProcessHandle.of(identity.pid).map { it.isAlive }.orElse(false) && !stopping.get()) {
                    throw IOException("The macOS capture service disconnected.")
                }
            } catch (error: IOException) {
                if (!stopping.get()) throw error
            } finally {
                flows.values.forEach { it.close() }
                flows.clear()
                capture = null
            }
        }
    }

    private fun receive(packet: MacBroker.Packet) {
        val direct = Endpoints(packet.source, packet.destination)
        val reverse = Endpoints(packet.destination, packet.source)
        if (packet.flags and SYN != 0 && packet.flags and ACK == 0 && direct !in flows) {
            if (flows.size >= MAX_CONNECTIONS) throw IOException("Too many client TCP connections.")
            flows[direct] = Flow(direct)
        }
        val flow = flows[direct] ?: flows[reverse] ?: return
        // A refused, unrelated connection may reset before its server SYN is ever seen.
        if (packet.flags and RST != 0 && flow.game != true) {
            flows.remove(flow.endpoints)
            flow.close()
            return
        }
        val target = if (direct == flow.endpoints) flow.outgoing else flow.incoming
        try {
            target.accept(packet.sequence, packet.flags, packet.payload)
        } catch (error: IllegalArgumentException) {
            throw ObservationException(ObservationFailureKind.CAPTURE_LOSS, ObservationStage.CAPTURING_TRAFFIC, error)
        }
        if (flow.game == false) {
            flows.remove(flow.endpoints)
            flow.close()
            return
        }
        val closed = packet.flags and RST != 0 || (flow.outgoing.finished && flow.incoming.finished)
        if (closed) {
            if (flow.game == true &&
                (flow.outgoing.hasGap || flow.incoming.hasGap)
            ) {
                throw ObservationException(ObservationFailureKind.CAPTURE_LOSS, ObservationStage.CAPTURING_TRAFFIC)
            }
            flow.snapshot()
            flows.remove(flow.endpoints)
            flow.close()
        }
    }

    override fun close() {
        stopping.set(true)
        capture?.close()
    }

    private companion object {
        const val LOGIN_HANDSHAKE = 14
        const val SYN = 2
        const val ACK = 16
        const val RST = 4
        const val MAX_CONNECTIONS = 64
        const val CAPTURE_TIMEOUT_NANOS = 5_000_000_000L
        const val MAX_LOGIN_PREFIX_BYTES = 4 * 1024 * 1024
    }
}
