package net.rsprox.proxy.binary

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.pMidiVarLen
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.Js5MasterIndex
import net.rsprox.protocol.GamePacketEncoder
import net.rsprox.protocol.exceptions.DecodeError
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupStart
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.cache.CachedCaches
import net.rsprox.proxy.cache.StatefulCacheProvider
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.plugin.RevisionDecoder
import net.rsprox.scrubber.OldSchoolNameScrubber
import net.rsprox.shared.StreamDirection
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

internal class OldSchoolRecordingScrubber(
    private val caches: CachedCaches,
) {
    fun scrub(
        input: Path,
        output: Path,
    ): Int {
        require(Files.notExists(output)) {
            "The output path must be a new file."
        }
        val source = Unpooled.wrappedBuffer(Files.readAllBytes(input))
        try {
            val header = decodeBinaryHeader(source)
            require(!header.isRuneScape3() && header.headerVersion == BinaryHeader.HEADER_VERSION) {
                "Only current-format Old School recordings can be scrubbed."
            }
            val encoder = oldSchoolRecordingEncoder(header.revision, HuffmanProvider.get())
            val decoder = loadDecoder(header)
            val stream = source.slice()
            val original = packets(stream, header, decoder)
            val scrubber =
                OldSchoolNameScrubber.forRecording(
                    header.localPlayerIndex,
                    original.mapNotNull {
                        it.second as? IncomingGameMessage
                    },
                )
            val cleaned = Unpooled.buffer()
            try {
                cleaned.writeBytes(source, 0, source.readerIndex())
                val changed = rewrite(packets(stream, header, decoder), header.timestamp, scrubber, encoder, cleaned)
                writeNewFile(output, cleaned)
                return changed
            } finally {
                cleaned.release()
            }
        } finally {
            source.release()
        }
    }

    private fun loadDecoder(header: BinaryHeader): RevisionDecoder {
        val cache = StatefulCacheProvider(caches)
        cache.update(Js5MasterIndex.trimmed(header.revision, header.js5MasterIndex))
        val loader = DecoderLoader()
        loader.load(cache, header.revision)
        return loader.getDecoder(header.revision, cache)
    }

    private fun packets(
        stream: ByteBuf,
        header: BinaryHeader,
        decoder: RevisionDecoder,
    ): Sequence<Pair<BinaryPacket, IncomingMessage>> {
        val session = Session(header.localPlayerIndex, AttributeMap())
        val reader = BinaryStream(stream.duplicate())
        return reader
            .toBinaryPacketSequence(header, decoder.gameClientProtProvider, decoder.gameServerProtProvider)
            .mapIndexed { index, packet ->
                val payload = packet.payload.duplicate().toJagByteBuf()
                try {
                    val opcode = packet.prot.opcode
                    val message =
                        if (packet.direction == StreamDirection.CLIENT_TO_SERVER) {
                            decoder.decodeClientPacket(opcode, payload, session)
                        } else {
                            decoder.decodeServerPacket(opcode, payload, session)
                        }
                    packet to message
                } catch (error: DecodeError) {
                    throw IOException("Unable to decode packet ${index + 1} (${packet.prot}).", error)
                } catch (error: Exception) {
                    throw IOException("Unable to decode packet ${index + 1} (${packet.prot}).", error)
                }
            }
    }

    private fun rewrite(
        packets: Sequence<Pair<BinaryPacket, IncomingMessage>>,
        startTime: Long,
        scrubber: OldSchoolNameScrubber,
        encoder: GamePacketEncoder,
        buffer: ByteBuf,
    ): Int {
        var previousTime = startTime
        var group: PacketGroup? = null
        var changed = 0
        for ((packet, message) in packets) {
            val scrubbed =
                when (message) {
                    is IncomingServerGameMessage -> scrubber.scrubServer(message)
                    is IncomingGameMessage -> scrubber.scrubClient(message)
                    else -> message
                }
            val payload =
                if (scrubbed != message) {
                    changed++
                    encoder.encode(packet.prot, scrubbed)
                } else {
                    null
                }
            val size = payload?.size ?: packet.size
            val server = packet.direction == StreamDirection.SERVER_TO_CLIENT
            val delta = packet.epochTimeMillis - previousTime
            require(delta in 0..Int.MAX_VALUE) { "Invalid recorded packet delay." }
            buffer.pMidiVarLen((delta.toInt() shl 1) or if (server) 1 else 0)
            val frameStart = buffer.writerIndex()
            writeHeader(buffer, packet.prot, size, server)
            val payloadStart = buffer.writerIndex()
            if (payload == null) {
                buffer.writeBytes(packet.payload, packet.payload.readerIndex(), packet.size)
            } else {
                buffer.writeBytes(payload)
            }
            if (server) {
                val pending = group
                if (pending != null) {
                    pending.remaining -= packet.size + payloadStart - frameStart
                    require(pending.remaining >= 0) { "A recorded packet crosses the packet-group boundary." }
                    pending.sizeChange += size - packet.size
                    if (pending.remaining == 0) {
                        pending.updateLength(buffer)
                        group = null
                    }
                } else if (message is PacketGroupStart && message.length > 0) {
                    group = PacketGroup(message.length, payloadStart)
                }
            }
            previousTime = packet.epochTimeMillis
        }
        require(group == null) { "The recording ends inside a packet group." }
        return changed
    }

    private fun writeHeader(
        buffer: ByteBuf,
        prot: Prot,
        size: Int,
        server: Boolean,
    ) {
        val opcode = prot.opcode
        if (server && opcode >= 128) {
            buffer.writeByte(128 + (opcode ushr 8))
        }
        buffer.writeByte(opcode)
        when (prot.size) {
            Prot.VAR_BYTE -> {
                require(size <= 255) { "$prot exceeds the one-byte packet length." }
                buffer.writeByte(size)
            }
            Prot.VAR_SHORT -> {
                require(size <= 65535) { "$prot exceeds the two-byte packet length." }
                buffer.writeShort(size)
            }
            else -> require(size == prot.size) { "$prot has an unexpected fixed packet length." }
        }
    }

    private fun writeNewFile(
        output: Path,
        buffer: ByteBuf,
    ) {
        val target = output.toAbsolutePath()
        val temporary = Files.createTempFile(target.parent, ".scrub-", ".tmp")
        try {
            Files.newOutputStream(temporary).use { stream ->
                buffer.getBytes(buffer.readerIndex(), stream, buffer.readableBytes())
            }
            Files.move(temporary, target)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    private class PacketGroup(
        private val length: Int,
        private val payloadOffset: Int,
    ) {
        var remaining = length
        var sizeChange = 0

        fun updateLength(buffer: ByteBuf) {
            val updated = length + sizeChange
            require(updated in 1..Short.MAX_VALUE.toInt()) { "The scrubbed packet group is too large." }
            buffer.setShort(payloadOffset, updated)
        }
    }
}
