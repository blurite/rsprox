package net.rsprox.proxy.rs3.binary

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.cipher.NopStreamCipher
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.rs3.Rs3LiveCacheResolver
import net.rsprox.protocol.rs3.cache.rs3PacketDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.rs3AppearanceDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.rs3PlayerInfoInitPending
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.binary.BinaryPacket
import net.rsprox.proxy.binary.BinaryStream
import net.rsprox.proxy.binary.decodeBinaryHeader
import net.rsprox.proxy.binary.isRuneScape3
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.rs3.Rs3DecoderLoader
import net.rsprox.proxy.rs3.Rs3ProtocolRevision
import net.rsprox.proxy.rs3.Rs3RevisionDecoder
import net.rsprox.proxy.rs3.privacy.Rs3PacketSanitizer
import net.rsprox.scrubber.RuneScapeNameScrubber
import net.rsprox.shared.StreamDirection
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

internal class RuneScapeRecordingScrubber(
    private val loadDefinitions: (BinaryHeader) -> Rs3PacketDefinitions = { header ->
        Rs3LiveCacheResolver.loadRecordedPacketDefinitions(
            Rs3ProtocolRevision.supported(header.revision).wireRevision,
            header.js5MasterIndex,
        )
    },
) {
    fun scrub(
        input: Path,
        output: Path,
    ): Int {
        require(Files.notExists(output)) { "The output path must be a new file." }
        val source = Unpooled.wrappedBuffer(Files.readAllBytes(input))
        try {
            val header = decodeBinaryHeader(source)
            require(header.isRuneScape3() && header.headerVersion == BinaryHeader.HEADER_VERSION) {
                "Only current-format RuneScape recordings can be scrubbed."
            }
            val definitions = loadDefinitions(header)
            val huffman = HuffmanProvider.get()
            val decoder = Rs3DecoderLoader.load(header.revision, huffman) { NopStreamCipher }
            val encoder = runeScapeRecordingEncoder(header.revision, huffman, definitions)
            val stream = source.slice()
            val localNames = mutableListOf<String>()
            val scrubber =
                RuneScapeNameScrubber.forRecording(
                    header.localPlayerIndex,
                    frames(
                        stream,
                        header,
                        decoder,
                        definitions,
                        onLocalName = localNames::add,
                    ).mapNotNull { it.message },
                    localNames.asSequence(),
                )
            val cleaned = Unpooled.buffer()
            try {
                cleaned.writeBytes(source, 0, source.readerIndex())
                var previousTime = header.timestamp
                var changed = 0
                for (frame in frames(stream, header, decoder, definitions, scrubber)) {
                    val message = frame.message
                    val scrubbed = message?.let(scrubber::scrub)
                    val payload =
                        if (scrubbed != null && scrubbed != message) {
                            changed++
                            encoder.encode(frame.packet.prot, scrubbed)
                        } else {
                            frame.payload
                        }
                    val packet = frame.packet
                    cleaned.writeBytes(
                        Rs3RecordingEncoding.record(
                            packet.direction == StreamDirection.SERVER_TO_CLIENT,
                            packet.prot.opcode,
                            packet.prot.size,
                            payload,
                            packet.epochTimeMillis - previousTime,
                        ),
                    )
                    previousTime = packet.epochTimeMillis
                }
                writeNewFile(output, cleaned)
                return changed
            } finally {
                cleaned.release()
            }
        } finally {
            source.release()
        }
    }

    private data class Frame(
        val packet: BinaryPacket,
        val payload: ByteArray,
        val message: IncomingGameMessage? = null,
    )

    private data class InitializationBlock(
        val world: Boolean,
        val id: Int,
        val payload: ByteArray,
    )

    private fun frames(
        stream: ByteBuf,
        header: BinaryHeader,
        decoder: Rs3RevisionDecoder,
        definitions: Rs3PacketDefinitions,
        scrubber: RuneScapeNameScrubber? = null,
        onLocalName: (String) -> Unit = {},
    ): Sequence<Frame> {
        return sequence {
            fun session(
                index: Int,
                game: Boolean,
            ): Session {
                return Session(index, AttributeMap()).apply {
                    rs3PacketDefinitions = definitions
                    rs3AppearanceDefinitions = definitions
                    rs3PlayerInfoInitPending = game
                }
            }
            var clientSession = session(-1, false)
            var serverSession = session(-1, false)
            val sanitizer = Rs3PacketSanitizer(HuffmanProvider.get(), header.revision)
            var completed: InitializationBlock? = null
            val initialization =
                Rs3RecordingInitialization(header) { world, block, bytes ->
                    completed = InitializationBlock(world, block, bytes)
                }
            val pending = mutableListOf<BinaryPacket>()
            var variableBytes = 0
            val packets =
                BinaryStream(stream.duplicate()).toBinaryPacketSequence(
                    header,
                    decoder.gameClientProtProvider,
                    Rs3RecordingProt.provider(decoder.gameServerProtProvider),
                )
            for ((index, packet) in packets.withIndex()) {
                val original = ByteArray(packet.size)
                packet.payload.getBytes(packet.payload.readerIndex(), original)
                when (packet.prot) {
                    Rs3RecordingProt.LOGIN_INITIALIZATION -> {
                        pending += packet
                        initialization.initialization(packet.payload.duplicate())
                        val block = completed ?: continue
                        completed = null
                        val (world, id, bytes) = block
                        if (id == 0 && !world) {
                            onLocalName(runeScapeLobbyName(bytes))
                        }
                        val scrubbed =
                            when {
                                id == 0 && scrubber != null ->
                                    scrubRuneScapeLoginSuccess(
                                        bytes,
                                        world,
                                        scrubber::scrubPlayerName,
                                        scrubber::scrubText,
                                    )
                                id == 0 -> Rs3RecordingEncoding.sanitizeSuccess(bytes)
                                scrubber != null ->
                                    scrubRuneScapeInitializationVariables(
                                        bytes,
                                        definitions,
                                        scrubber::scrubText,
                                    )
                                else -> bytes
                            }
                        if (id > 0) {
                            variableBytes += scrubbed.size
                        }
                        if (scrubbed.contentEquals(bytes)) {
                            for (chunk in pending) {
                                val payload = ByteArray(chunk.size)
                                chunk.payload.getBytes(chunk.payload.readerIndex(), payload)
                                yield(Frame(chunk, payload))
                            }
                        } else {
                            val chunks = scrubbed.asList().chunked(INITIALIZATION_CHUNK_SIZE)
                            for ((chunkIndex, chunk) in chunks.withIndex()) {
                                val offset = chunkIndex * INITIALIZATION_CHUNK_SIZE
                                val payload =
                                    Rs3RecordingEncoding.bytes {
                                        it.writeByte(Rs3RecordingEncoding.VERSION)
                                        it.writeBoolean(world)
                                        it.writeShort(id)
                                        it.writeInt(scrubbed.size)
                                        it.writeInt(offset)
                                        it.writeBytes(scrubbed, offset, chunk.size)
                                    }
                                val sourcePacket = pending.getOrElse(chunkIndex) { pending.last() }
                                yield(Frame(sourcePacket, payload))
                            }
                        }
                        pending.clear()
                    }
                    Rs3RecordingProt.LOBBY_TRANSFER -> {
                        initialization.transfer(packet.payload.duplicate(), packet.epochTimeMillis)
                        val payload = Unpooled.wrappedBuffer(original)
                        try {
                            payload.setInt(TRANSFER_VARIABLE_BYTES_OFFSET, variableBytes)
                        } finally {
                            payload.release()
                        }
                        yield(Frame(packet, original))
                        clientSession = session(header.localPlayerIndex, true)
                        serverSession = session(header.localPlayerIndex, true)
                    }
                    else -> {
                        initialization.packet()
                        val server = packet.direction == StreamDirection.SERVER_TO_CLIENT
                        val payload = sanitizer.sanitize(server, packet.prot.toString(), original) ?: continue
                        val buffer = Unpooled.wrappedBuffer(payload)
                        try {
                            val message =
                                if (server) {
                                    decoder.serverPacketDecoder.decode(
                                        packet.prot.opcode,
                                        buffer.toJagByteBuf(),
                                        serverSession,
                                    )
                                } else {
                                    decoder.clientPacketDecoder.decode(
                                        packet.prot.opcode,
                                        buffer.toJagByteBuf(),
                                        clientSession,
                                    )
                                }
                            yield(Frame(packet, payload, message as IncomingGameMessage))
                        } catch (error: Exception) {
                            throw IOException("Unable to scrub RS3 packet ${index + 1} (${packet.prot}).", error)
                        } finally {
                            buffer.release()
                        }
                    }
                }
            }
            initialization.finish()
        }
    }

    private fun writeNewFile(
        output: Path,
        buffer: ByteBuf,
    ) {
        val target = output.toAbsolutePath()
        val temporary = Files.createTempFile(target.parent, ".scrub-", ".tmp")
        try {
            Files.newOutputStream(temporary).use {
                buffer.getBytes(buffer.readerIndex(), it, buffer.readableBytes())
            }
            Files.move(temporary, target)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    private companion object {
        const val INITIALIZATION_CHUNK_SIZE = 65_000
        const val TRANSFER_VARIABLE_BYTES_OFFSET = 28
    }
}
