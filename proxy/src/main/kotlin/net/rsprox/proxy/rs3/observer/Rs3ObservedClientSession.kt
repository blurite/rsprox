package net.rsprox.proxy.rs3.observer

import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.cipher.NopStreamCipher
import net.rsprot.crypto.cipher.StreamCipherPair
import net.rsprox.observer.LoginSnapshot
import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationListener
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.TrafficDirection
import net.rsprox.protocol.rs3.cache.rs3PacketDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.rs3AppearanceDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.rs3PlayerInfoInitPending
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.rs3.Rs3DecoderLoader
import net.rsprox.proxy.rs3.Rs3RevisionDecoder
import net.rsprox.proxy.rs3.Rs3SessionMonitor
import net.rsprox.proxy.rs3.binary.Rs3BinaryRecorder
import net.rsprox.proxy.rs3.gameval.Rs3GamevalLookup
import net.rsprox.proxy.rs3.login.Rs3LoginSuccessFramer
import net.rsprox.proxy.rs3.login.Rs3ServerLoginResponseFramer
import net.rsprox.proxy.rs3.login.Rs3WorldContinueAckSkipper
import net.rsprox.proxy.rs3.login.Rs3WorldLoginResponseFramer
import net.rsprox.proxy.rs3.privacy.Rs3LivePacketDecoder
import net.rsprox.proxy.rs3.privacy.Rs3PacketSanitizer
import net.rsprox.proxy.rs3.relay.Rs3ConnectionRecording
import net.rsprox.proxy.rs3.relay.Rs3PacketStream
import net.rsprox.proxy.rs3.relay.Rs3WirePacket
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.rs3.Rs3TranscriberSession
import net.rsprox.transcriber.rs3.text.TextRs3TranscriberProvider
import net.rsprox.transcriber.text.MonitoredMessageConsumerContainer
import net.rsprox.transcriber.text.TextMessageConsumerContainer
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** A client's lobby and game sockets have independent ciphers and share its recorded lobby baseline. */
internal class Rs3ObservedClientSession(
    private val client: ObservedClient,
    private val resources: Rs3ObservedResources,
    private val monitor: Rs3SessionMonitor,
    private val filters: PropertyFilterSetStore,
    private val settings: SettingSetStore,
    private val onStatus: (ObservationStatus, String) -> Unit,
    private val stop: () -> Unit,
    private val onDiagnostic: (ObservationDiagnostic) -> Unit = {},
) : ObservationListener {
    private val connections = HashMap<Long, Connection>()
    private val failure = AtomicReference<Exception>()
    private var bundle: Rs3ObservedResources.Bundle? = null
    private var decoder: Rs3RevisionDecoder? = null
    private var recordings: Rs3BinaryRecorder? = null
    private var endpoints: Rs3ObservedEndpoints? = null
    private var game: State? = null
    private var closed = false
    private val updates =
        Executors.newSingleThreadScheduledExecutor {
            Thread(it, "Observed RS3 session updates").apply { isDaemon = true }
        }

    init {
        updates.scheduleWithFixedDelay(::update, 1, 1, TimeUnit.SECONDS)
    }

    private class State(
        val world: Boolean,
        val endpoint: Int,
        val recording: Rs3ConnectionRecording,
        val transcriber: Rs3TranscriberSession,
        val serverAttributes: AttributeMap,
        val clientAttributes: AttributeMap,
        var connection: Long,
    ) {
        var ownIndex = -1
        var userId = -1L
        var userHash = -1L
        var successful = false
        var ended = false
        var disconnectedAt: Long? = null
    }

    override fun status(
        status: ObservationStatus,
        message: String,
    ): Unit = onStatus(status, message)

    @Synchronized
    override fun event(event: ObservationEvent) {
        failure.get()?.let { throw IllegalStateException("RS3 observation failed.", it) }
        if (closed) return
        when (event) {
            is ObservationEvent.Bytes ->
                connections
                    .getOrPut(event.connection) { Connection(event.connection) }
                    .bytes(event.direction, event.bytes)
            is ObservationEvent.Login ->
                connections
                    .getOrPut(event.connection) { Connection(event.connection) }
                    .snapshot(event.snapshot)
            is ObservationEvent.Disconnected -> {
                connections.remove(event.connection)?.close()
                monitor.onConnectionClosed(event.connection)
                if (connections.values.none { it.successful }) {
                    onStatus(ObservationStatus.DISCONNECTED, "RS3 disconnected. Waiting for the next login.")
                }
            }
        }
        require(connections.size <= MAX_CONNECTIONS) { "Too many observed RS3 connections." }
    }

    @Synchronized
    private fun update() {
        if (closed) return
        monitor.updateBandwidth()
        game?.let { state ->
            val time = state.disconnectedAt
            if (time != null && System.nanoTime() - time >= RECONNECT_NANOS) finish(state)
        }
    }

    private fun prepare(major: Int) {
        bundle?.let {
            require((it.revision and 65535) == major) { "RS3 revision changed within the observed client." }
            return
        }
        onStatus(ObservationStatus.STARTING, "Preparing RS3 definitions and recording.")
        val loaded = resources.get(client, major)
        HuffmanProvider.load()
        val renderer = if (client.type == ObservedClientType.RS3_VULKAN) "Vulkan" else "OpenGL"
        val recorder =
            Rs3BinaryRecorder(
                loaded.revision,
                loaded.masterIndex,
                clientName = "RS3 Native ($renderer)",
                onFailure = ::failed,
            )
        recordings = recorder
        endpoints = Rs3ObservedEndpoints(recorder).also { it.lobby(loaded.lobby) }
        decoder = Rs3DecoderLoader.load(loaded.revision, HuffmanProvider.get()) { NopStreamCipher }
        monitor.onPacketDefinitionsUpdate(loaded.definitions)
        monitor.onClientScriptsUpdate(loaded.scripts)
        bundle = loaded
    }

    private fun failed(error: Exception) {
        if (failure.compareAndSet(null, error)) {
            val diagnostic = ObservationDiagnostic.from(error, ObservationStage.RECORDING_SESSION)
            onDiagnostic(diagnostic)
            onStatus(ObservationStatus.FAILED, "${diagnostic.kind.summary} ${diagnostic.kind.nextStep}")
            stop()
        }
    }

    private fun finish(state: State) {
        if (state.ended) return
        state.ended = true
        state.recording.close()
        if (game === state) game = null
    }

    private inner class Connection(
        val id: Long,
    ) : AutoCloseable {
        private val sent = ByteArrayOutputStream()
        private val buffered = ArrayList<Pair<TrafficDirection, ByteArray>>()
        private var context: LoginSnapshot? = null
        private var pendingBytes = 0
        private var outgoingSkip = 0
        private var incomingSkip = 0
        private var state: State? = null
        private var framer: Rs3LoginSuccessFramer? = null
        private var acknowledgement: Rs3WorldContinueAckSkipper? = null
        private var ciphers: StreamCipherPair? = null
        private var incoming: Rs3PacketStream? = null
        private var outgoing: Rs3PacketStream? = null
        private var liveDecoder: Rs3LivePacketDecoder? = null
        private var reconnect = false
        private var rejected = false
        val successful: Boolean get() = state?.let { it.successful && !it.ended && it.connection == id } == true

        fun snapshot(value: LoginSnapshot) {
            check(context == null)
            context = value
            startIfReady()
        }

        fun bytes(
            direction: TrafficDirection,
            bytes: ByteArray,
        ) {
            if (rejected || state?.let { it.ended || it.connection != id } == true) return
            if (state != null) {
                feed(direction, bytes)
                return
            }
            require(bytes.size <= MAX_LOGIN_BYTES - pendingBytes) { "RS3 login buffering limit exceeded." }
            pendingBytes += bytes.size
            if (direction == TrafficDirection.CLIENT_TO_SERVER) sent.write(bytes)
            buffered += direction to bytes
            startIfReady()
        }

        private fun startIfReady() {
            val context = context ?: return
            val tx = sent.toByteArray()
            if (tx.size < LOGIN_HEADER_BYTES) return
            require(tx[0].toInt() == HANDSHAKE)
            val type = tx[1].toInt() and 255
            require(type == LOBBY_LOGIN || type == WORLD_LOGIN) { "Unsupported RS3 observed login type." }
            val length = ((tx[2].toInt() and 255) shl 8) or (tx[3].toInt() and 255)
            require(length >= LOGIN_HEADER_BYTES - LOGIN_PREFIX_BYTES) { "Truncated RS3 login request." }
            val end = LOGIN_PREFIX_BYTES + length
            if (tx.size < end) return
            val major = ByteBuffer.wrap(tx, 4, 4).int
            val minor = ByteBuffer.wrap(tx, 8, 4).int
            val world = type == WORLD_LOGIN
            reconnect = world && tx[12].toInt() == 1
            if (world) require(tx[12].toInt() in 0..1)
            prepare(major)
            val target = checkNotNull(endpoints).resolve(world, context.worldHost, context.endpointPort)
            val decoder = checkNotNull(this@Rs3ObservedClientSession.decoder)
            val loaded = checkNotNull(bundle)
            val pair = StreamCipherPair(context.ciphers[0].cipher(), context.ciphers[1].cipher())
            ciphers = pair
            val active =
                if (reconnect) {
                    checkNotNull(game) { "RS3 reconnect has no captured game session." }.also {
                        require(world && !it.ended && it.endpoint == target.endpoint.id && it.ownIndex in 1..2047) {
                            "RS3 reconnect does not match the captured world session."
                        }
                        it.recording.suspend()
                        it.connection = id
                        it.disconnectedAt = null
                    }
                } else {
                    val serverAttributes = AttributeMap()
                    val clientAttributes = AttributeMap()
                    Session(-1, serverAttributes).rs3AppearanceDefinitions = loaded.definitions
                    Session(-1, serverAttributes).rs3PacketDefinitions = loaded.definitions
                    Session(-1, clientAttributes).rs3PacketDefinitions = loaded.definitions
                    val transcriber =
                        TextRs3TranscriberProvider(
                            Rs3GamevalLookup(loaded.definitions.gamevals),
                            loaded.definitions,
                        ).provide(
                            MonitoredMessageConsumerContainer(TextMessageConsumerContainer(emptyList()), monitor),
                            filters,
                            settings,
                            loaded.scripts,
                            isLobby = !world,
                        )
                    val recorder = checkNotNull(recordings)
                    val recording =
                        Rs3ConnectionRecording(
                            recorder,
                            recorder.connection(world, target.endpoint.id, target.host, context.endpointPort),
                            loaded.revision,
                            decoder.serverProtTable,
                            decoder.clientProtTable,
                            HuffmanProvider.get(),
                        ) { throw IllegalStateException("RS3 recording failed.", it) }
                    State(world, target.endpoint.id, recording, transcriber, serverAttributes, clientAttributes, id)
                }
            state = active
            active.recording.begin(
                StreamCipherPair(context.ciphers[0].cipher(), context.ciphers[1].cipher()),
                major,
                minor,
            )
            liveDecoder =
                Rs3LivePacketDecoder(decoder, Rs3PacketSanitizer(HuffmanProvider.get(), loaded.revision)) {
                    pair.decodeCipher
                }
            incoming = Rs3PacketStream(decoder.serverProtTable, { pair.decodeCipher }, true)
            outgoing = Rs3PacketStream(decoder.clientProtTable, { pair.encoderCipher }, false)
            acknowledgement = if (world && !reconnect) Rs3WorldContinueAckSkipper() else null
            framer =
                if (world) {
                    Rs3WorldLoginResponseFramer(retainVariables = true, reconnect = reconnect) {
                        checkNotNull(acknowledgement).expect()
                    }
                } else {
                    Rs3ServerLoginResponseFramer()
                }
            outgoingSkip = end
            incomingSkip = context.serverPrefixBytes
            for ((direction, bytes) in buffered) feed(direction, bytes)
            buffered.clear()
            sent.reset()
            pendingBytes = 0
        }

        private fun feed(
            direction: TrafficDirection,
            bytes: ByteArray,
        ) {
            val server = direction == TrafficDirection.SERVER_TO_CLIENT
            val skip = minOf(bytes.size, if (server) incomingSkip else outgoingSkip)
            if (server) incomingSkip -= skip else outgoingSkip -= skip
            if (skip == bytes.size) return
            var payload = bytes.copyOfRange(skip, bytes.size)
            val login = checkNotNull(framer)
            if (server && !login.isDone) {
                payload = login.consume(payload) ?: byteArrayOf()
                if (login.isDone) {
                    if (!login.isSuccessful) {
                        rejected = true
                        finish(checkNotNull(state))
                        return
                    }
                    loggedIn(login)
                }
            } else if (!server && acknowledgement?.isDone == false) {
                payload = checkNotNull(acknowledgement).consume(payload) ?: byteArrayOf()
            }
            if (payload.isNotEmpty()) {
                check(login.isSuccessful) { "RS3 game bytes arrived before successful login." }
                val state = checkNotNull(state)
                monitor.onBytes(id, server, payload.size)
                state.recording.accept(server, payload)
                checkNotNull(if (server) incoming else outgoing).accept(payload) { packet -> packet(server, packet) }
            }
        }

        private fun loggedIn(login: Rs3LoginSuccessFramer) {
            val state = checkNotNull(state)
            val decoder = checkNotNull(this@Rs3ObservedClientSession.decoder)
            if (reconnect) {
                val payload = checkNotNull(login.reconnectData)
                val buffer = Unpooled.wrappedBuffer(payload)
                try {
                    val message =
                        decoder.serverPacketDecoder.decode(
                            RECONNECT_OPCODE,
                            buffer.toJagByteBuf(),
                            Session(state.ownIndex, state.serverAttributes),
                        )
                    state.recording.reconnect(payload)
                    state.transcriber.onServerPacket(decoder.gameServerProtProvider[RECONNECT_OPCODE], message)
                } finally {
                    buffer.release()
                }
            } else {
                if (state.world) game?.takeIf { it !== state }?.let(::finish)
                state.recording.login(login)
                state.userId = login.userId ?: -1L
                state.userHash = login.userHash ?: -1L
                state.successful = true
                if (state.world) game = state
            }
            repeat(login.initialCipherDraws) { checkNotNull(ciphers).decodeCipher.nextInt() }
            if (login is Rs3WorldLoginResponseFramer && !reconnect) {
                state.ownIndex = checkNotNull(login.ownIndex)
                require(state.ownIndex in 1..2047)
                state.transcriber.sessionState.localPlayerIndex = state.ownIndex
                Session(state.ownIndex, state.serverAttributes).rs3PlayerInfoInitPending = true
                monitor.onGameLogin(state.endpoint, state.ownIndex)
            } else if (login is Rs3ServerLoginResponseFramer) {
                checkNotNull(endpoints).lobbySuccess(checkNotNull(login.loginData))
            }
            monitor.onConnectionLogin(
                id,
                state.world,
                state.endpoint,
                (login as? Rs3ServerLoginResponseFramer)?.displayName,
                state.userId,
                state.userHash,
            )
            onStatus(
                ObservationStatus.RECORDING,
                if (state.world) "Recording RS3 world ${state.endpoint}." else "Capturing RS3 lobby traffic.",
            )
        }

        private fun packet(
            server: Boolean,
            packet: Rs3WirePacket,
        ) {
            val state = checkNotNull(state)
            val decoder = checkNotNull(this@Rs3ObservedClientSession.decoder)
            val session = Session(state.ownIndex, if (server) state.serverAttributes else state.clientAttributes)
            val message = checkNotNull(liveDecoder).decode(server, packet.opcode, packet.payload, session) ?: return
            if (server) {
                checkNotNull(endpoints).message(message)
                state.transcriber.onServerPacket(decoder.gameServerProtProvider[packet.opcode], message)
                val transcript = state.transcriber.sessionState
                transcript
                    .getPlayerOrNull(
                        transcript.localPlayerIndex,
                    )?.name
                    ?.let { monitor.onConnectionNameUpdate(id, it) }
                if (packet.entry.name in SESSION_END_PACKETS) finish(state)
            } else {
                state.transcriber.onClientProt(decoder.gameClientProtProvider[packet.opcode], message)
            }
        }

        override fun close() {
            incoming?.close()
            outgoing?.close()
            buffered.clear()
            sent.reset()
            val state = state ?: return
            if (state.connection != id || state.ended) return
            if (state.world && state.successful && !closed) {
                state.recording.suspend()
                state.disconnectedAt = System.nanoTime()
            } else {
                finish(state)
            }
        }
    }

    @Synchronized
    override fun close() {
        if (closed) return
        closed = true
        updates.shutdownNow()
        try {
            connections.values.forEach { it.close() }
            connections.clear()
            game?.let(::finish)
            endpoints?.close()
        } finally {
            try {
                recordings?.shutdown()?.get(RECORDING_CLOSE_SECONDS, TimeUnit.SECONDS)
            } catch (error: Exception) {
                val detail =
                    ObservationException(ObservationFailureKind.RECORDING, ObservationStage.RECORDING_SESSION, error)
                failed(detail)
                throw detail
            } finally {
                monitor.onLogout(Unit)
            }
        }
    }

    private companion object {
        const val MAX_CONNECTIONS = 1024
        const val RECORDING_CLOSE_SECONDS = 5L
        const val MAX_LOGIN_BYTES = 4 * 1024 * 1024
        const val LOGIN_HEADER_BYTES = 13
        const val LOGIN_PREFIX_BYTES = 4
        const val HANDSHAKE = 14
        const val LOBBY_LOGIN = 19
        const val WORLD_LOGIN = 16
        const val RECONNECT_OPCODE = 0xFF
        const val RECONNECT_NANOS = 90 * 1_000_000_000L
        val SESSION_END_PACKETS = setOf("LOGOUT", "LOGOUT_FULL", "LOGOUT_TRANSFER")
    }
}
