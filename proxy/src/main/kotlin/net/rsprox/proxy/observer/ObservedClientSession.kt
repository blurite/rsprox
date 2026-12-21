package net.rsprox.proxy.observer

import net.rsprox.observer.LoginSnapshot
import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationListener
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.TrafficDirection
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.util.UserUid
import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.StreamDirection
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.settings.SettingSetStore
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

internal fun loginMatchFailure(count: Int): ObservationFailureKind? =
    when (count) {
        0 -> ObservationFailureKind.LOGIN_NO_MATCH
        1 -> null
        else -> ObservationFailureKind.LOGIN_AMBIGUOUS
    }

/** A client can produce multiple independent login/world-hop connections in the same tab. */
public class ObservedClientSession internal constructor(
    private val caches: ObservedCacheStore,
    private val decoderLoader: DecoderLoader,
    private val monitor: SessionMonitor<BinaryHeader>,
    private val filters: PropertyFilterSetStore,
    private val settings: SettingSetStore,
    private val writeIntervalSeconds: Int,
    private val onStatus: (ObservationStatus, String) -> Unit,
    private val clientName: String = "RuneLite",
    private val prepareContext: (LoginSnapshot, Int) -> LoginSnapshot = { context, _ -> context },
    private val onDiagnostic: (ObservationDiagnostic) -> Unit = {},
    private val stop: () -> Unit = {},
) : ObservationListener {
    private val connections = HashMap<Long, Connection>()
    private val recordingId = UUID.randomUUID().toString().toByteArray(Charsets.UTF_8)
    private var previous: PreviousLogin? = null
    private val failed = AtomicBoolean()

    private fun failed(error: Throwable) {
        if (failed.compareAndSet(false, true)) {
            val diagnostic = ObservationDiagnostic.from(error, ObservationStage.DECODING_SESSION)
            onDiagnostic(diagnostic)
            onStatus(ObservationStatus.FAILED, "${diagnostic.kind.summary} ${diagnostic.kind.nextStep}")
            stop()
        }
    }

    private data class PreviousLogin(
        val player: Int,
        val world: Int,
        val incomingPath: String,
        val userId: Long?,
        val userHash: Long?,
    )

    override fun status(
        status: ObservationStatus,
        message: String,
    ): Unit = onStatus(status, message)

    override fun event(event: ObservationEvent) {
        when (event) {
            is ObservationEvent.Bytes ->
                connections
                    .getOrPut(
                        event.connection,
                    ) { Connection() }
                    .bytes(event.direction, event.bytes)
            is ObservationEvent.Login ->
                connections
                    .getOrPut(
                        event.connection,
                    ) { Connection() }
                    .snapshot(event.snapshot)
            is ObservationEvent.Disconnected -> {
                connections.remove(event.connection)?.close()
                if (connections.values.none { it.recording }) {
                    onStatus(ObservationStatus.DISCONNECTED, "$clientName disconnected. Waiting for the next login.")
                }
            }
        }
    }

    override fun close() {
        val active = connections.values.toList()
        connections.clear()
        var failure: Exception? = null
        for (connection in active) {
            try {
                connection.close()
            } catch (error: Exception) {
                failure = error
            }
        }
        if (failure != null) throw failure
    }

    private class Chunk(
        val direction: TrafficDirection,
        val bytes: ByteArray,
    )

    private inner class Connection : AutoCloseable {
        private val sent = ByteArrayOutputStream()
        private val received = ByteArrayOutputStream()
        private val buffered = ArrayList<Chunk>()
        private var context: LoginSnapshot? = null
        private var session: ObservedSession? = null
        private var outgoingSkip = 0
        private var incomingSkip = 0
        private var size = 0
        private var rejected = false
        val recording: Boolean get() = session != null

        fun bytes(
            direction: TrafficDirection,
            bytes: ByteArray,
        ) {
            if (rejected) return
            if (session != null) {
                feed(direction, bytes)
                return
            }
            if (bytes.size > 4 * 1024 * 1024 - size) return skipLogin(ObservationFailureKind.LOGIN_BUFFER_LIMIT)
            size += bytes.size
            (if (direction == TrafficDirection.CLIENT_TO_SERVER) sent else received).write(bytes)
            buffered += Chunk(direction, bytes)
            startIfReady()
        }

        fun snapshot(snapshot: LoginSnapshot) {
            if (rejected) return
            check(!recording)
            if (context != null) return skipLogin(ObservationFailureKind.LOGIN_INVALID)
            context = snapshot
            startIfReady()
        }

        // Keep ignoring this connection until its disconnect, including late login events.
        private fun discardLogin() {
            rejected = true
            buffered.clear()
            sent.reset()
            received.reset()
            context = null
        }

        private fun skipLogin(
            kind: ObservationFailureKind,
            cause: Exception? = null,
        ) {
            check(!recording)
            discardLogin()
            // A later reconnect must not inherit the identity from before an unrecorded login.
            previous = null
            val error = ObservationException(kind, ObservationStage.DECODING_SESSION, cause)
            onDiagnostic(ObservationDiagnostic.from(error, error.stage))
            if (connections.values.any { it.recording }) {
                onStatus(ObservationStatus.RECORDING, "Recording $clientName traffic.")
            } else {
                onStatus(ObservationStatus.LOGIN_SKIPPED, "${kind.summary} ${kind.nextStep}")
            }
        }

        private fun startIfReady() {
            val capturedContext = context ?: return
            val tx = sent.toByteArray()
            val rx = received.toByteArray()
            if (tx.size < 18 || rx.size < 12) return
            val envelope: LoginEnvelope
            val request: Int
            try {
                require(tx[0].toInt() == 14 && tx[1].toInt() in listOf(16, 18) && rx[0].toInt() == 0)
                envelope = LoginEnvelope.parse(rx) ?: return
                request = LoginEnvelope.lastRequest(tx) ?: return
            } catch (_: LoginRejected) {
                return discardLogin()
            } catch (error: IllegalArgumentException) {
                return skipLogin(ObservationFailureKind.LOGIN_INVALID, error)
            }
            outgoingSkip = tx.size
            incomingSkip = envelope.gameOffset
            if (!envelope.reconnect && rx.size < incomingSkip + 2) return
            val consumed = envelope.tokenValues
            val revision = i32(tx, request + 3)
            onStatus(ObservationStatus.STARTING, "Preparing the recording for this login.")
            val context = prepareContext(capturedContext, revision)
            val last = previous
            if (envelope.reconnect &&
                (last == null || last.world != context.worldId || last.incomingPath !in context.cipherPaths)
            ) {
                return skipLogin(ObservationFailureKind.RECONNECT_UNAVAILABLE)
            }
            val lease = caches.acquire(revision, context)
            val cache = lease.cache
            var retained = false
            try {
                decoderLoader.load(cache.provider, revision)
                val decoder = decoderLoader.getDecoder(revision, cache.provider)
                val matches =
                    if (envelope.reconnect) {
                        listOf(context.cipherPaths.indexOf(last!!.incomingPath))
                    } else {
                        val candidates =
                            context.incomingCipherIndex?.let { index ->
                                if (index !in context.ciphers.indices) {
                                    return skipLogin(ObservationFailureKind.LOGIN_INVALID)
                                }
                                listOf(index)
                            } ?: context.ciphers.indices.toList()
                        candidates.filter { index ->
                            val candidate = context.ciphers[index].cipher()
                            repeat(consumed) { candidate.nextInt() }
                            var opcode = ((rx[incomingSkip].toInt() and 255) - candidate.nextInt()) and 255
                            if (opcode >=
                                128
                            ) {
                                opcode =
                                    ((opcode - 128) shl 8) or
                                    (((rx[incomingSkip + 1].toInt() and 255) - candidate.nextInt()) and 255)
                            }
                            try {
                                decoder.gameServerProtProvider[opcode].toString().startsWith("REBUILD_")
                            } catch (
                                _: IllegalArgumentException,
                            ) {
                                false
                            } catch (_: IllegalStateException) {
                                false
                            }
                        }
                    }
                loginMatchFailure(matches.size)?.let { return skipLogin(it) }
                val incoming = matches.single()
                val serverCipher = context.ciphers[incoming].cipher()
                repeat(consumed) { serverCipher.nextInt() }
                val clientOffset = request + if (revision >= 232) 15 else 11
                if (tx.size <= clientOffset + 1) return skipLogin(ObservationFailureKind.LOGIN_INVALID)
                val player = if (envelope.reconnect) last!!.player else u16(rx, envelope.metadataOffset + 7)
                if (player !in 0..2047) return skipLogin(ObservationFailureKind.LOGIN_INVALID)
                val hasIdentity = !envelope.reconnect && incomingSkip - envelope.metadataOffset >= 34
                val userId = if (hasIdentity) i64(rx, envelope.metadataOffset + 18) else last?.userId
                val userHash = if (hasIdentity) i64(rx, envelope.metadataOffset + 26) else last?.userHash
                val accountHash =
                    if (userId != null &&
                        userHash != null
                    ) {
                        UserUid(userId, userHash).hash
                    } else {
                        MessageDigest
                            .getInstance("SHA-256")
                            .digest(recordingId)
                    }
                val header =
                    BinaryHeader(
                        BinaryHeader.HEADER_VERSION,
                        revision,
                        i32(tx, request + 7),
                        tx[clientOffset].toInt() and 255,
                        tx[clientOffset + 1].toInt() and 255,
                        System.currentTimeMillis(),
                        context.worldId,
                        context.worldProperties,
                        0,
                        context.worldHost,
                        "",
                        player,
                        accountHash,
                        clientName,
                        cache.wireMaster(),
                    )
                retained = true
                session =
                    ObservedSession(
                        header,
                        context.ciphers[1 - incoming].cipher(),
                        serverCipher,
                        lease,
                        decoderLoader,
                        monitor,
                        filters,
                        settings,
                        writeIntervalSeconds,
                        if (envelope.reconnect) rx.copyOfRange(envelope.metadataOffset, incomingSkip) else null,
                        userId,
                        userHash,
                        onFailure = ::failed,
                    )
                previous =
                    PreviousLogin(
                        player,
                        context.worldId,
                        context.cipherPaths.getOrElse(incoming) { "" },
                        userId,
                        userHash,
                    )
                for (chunk in buffered) feed(chunk.direction, chunk.bytes)
                buffered.clear()
                sent.reset()
                received.reset()
                size = 0
                onStatus(ObservationStatus.RECORDING, "Recording $clientName traffic.")
            } finally {
                if (!retained) lease.close()
            }
        }

        private fun feed(
            direction: TrafficDirection,
            bytes: ByteArray,
        ) {
            val skip =
                minOf(
                    bytes.size,
                    if (direction ==
                        TrafficDirection.CLIENT_TO_SERVER
                    ) {
                        outgoingSkip
                    } else {
                        incomingSkip
                    },
                )
            if (direction == TrafficDirection.CLIENT_TO_SERVER) outgoingSkip -= skip else incomingSkip -= skip
            if (skip <
                bytes.size
            ) {
                session!!.accept(
                    if (direction ==
                        TrafficDirection.CLIENT_TO_SERVER
                    ) {
                        StreamDirection.CLIENT_TO_SERVER
                    } else {
                        StreamDirection.SERVER_TO_CLIENT
                    },
                    bytes.copyOfRange(skip, bytes.size),
                )
            }
        }

        override fun close() {
            session?.close()
            buffered.clear()
            sent.reset()
            received.reset()
        }
    }

    private companion object {
        fun u16(
            bytes: ByteArray,
            offset: Int,
        ): Int = ((bytes[offset].toInt() and 255) shl 8) or (bytes[offset + 1].toInt() and 255)

        fun i32(
            bytes: ByteArray,
            offset: Int,
        ): Int =
            ByteBuffer
                .wrap(bytes, offset, 4)
                .int

        fun i64(
            bytes: ByteArray,
            offset: Int,
        ): Long =
            ByteBuffer
                .wrap(bytes, offset, 8)
                .long
    }
}
