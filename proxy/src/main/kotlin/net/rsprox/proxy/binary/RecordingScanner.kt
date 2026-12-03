package net.rsprox.proxy.binary

import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.cipher.NopStreamCipher
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.AppearanceExtendedInfo
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.replay.ReplayCacheProvider
import net.rsprox.proxy.replay.isReplayServerTickEnd
import net.rsprox.proxy.rs3.Rs3DecoderLoader
import net.rsprox.proxy.rs3.Rs3ProtocolRevision
import net.rsprox.proxy.rs3.Rs3RevisionDecoder
import net.rsprox.proxy.rs3.binary.Rs3RecordingInitialization
import net.rsprox.proxy.rs3.binary.Rs3RecordingProt
import net.rsprox.proxy.rs3.login.lobbyDisplayName
import net.rsprox.shared.StreamDirection
import java.nio.channels.FileChannel
import java.nio.file.Path

internal class RecordingScanner {
    private val osrsDecoders = DecoderLoader()
    private val rs3Decoders = mutableMapOf<Int, Rs3RevisionDecoder>()

    data class Result(
        val startedAt: Long,
        val serverTicks: Long,
        val displayName: String?,
    )

    fun supports(header: RecordingHeader): Boolean =
        if (header.rs3) {
            Rs3ProtocolRevision.supportedRevisions.any { it.value == header.revision }
        } else {
            header.revision in osrsDecoders.supportedRevisions
        }

    fun scan(path: Path): Result {
        FileChannel.open(path).use { channel ->
            val buffer = Unpooled.buffer(MAX_BINARY_HEADER_BYTES, MAX_BINARY_HEADER_BYTES)
            try {
                fun fillBuffer() {
                    while (buffer.isWritable && buffer.writeBytes(channel, buffer.writableBytes()) > 0) {
                        // FileChannel reads may be shorter than requested.
                    }
                }

                fillBuffer()
                val header = decodeBinaryHeader(buffer)
                val stream = BinaryStream(buffer)
                var atEnd = buffer.isWritable
                val prepareBuffer = {
                    if (!atEnd && buffer.readableBytes() < MAX_PACKET_BYTES) {
                        buffer.discardReadBytes()
                        fillBuffer()
                        atEnd = buffer.isWritable
                    }
                }
                return if (header.isRuneScape3()) {
                    scanRs3(header, stream, prepareBuffer)
                } else {
                    scanOsrs(header, stream, prepareBuffer)
                }
            } finally {
                buffer.release()
            }
        }
    }

    private fun scanOsrs(
        header: BinaryHeader,
        stream: BinaryStream,
        prepareBuffer: () -> Unit,
    ): Result {
        osrsDecoders.load(ReplayCacheProvider, header.revision)
        val decoder = osrsDecoders.getDecoder(header.revision, ReplayCacheProvider)
        val session = Session(header.localPlayerIndex, AttributeMap())
        var serverTicks = 0L
        var displayName: String? = null
        for (packet in stream.packets(
            header,
            decoder.gameClientProtProvider,
            decoder.gameServerProtProvider,
            prepareBuffer,
        )) {
            if (packet.direction != StreamDirection.SERVER_TO_CLIENT) continue
            if (packet.prot.isReplayServerTickEnd()) serverTicks++
            if (displayName != null) continue
            val protocol = packet.prot.toString()
            // These packets initialize or update the state required to decode player appearance.
            if (protocol != "PLAYER_INFO_V2" &&
                protocol != "RECONNECT" &&
                !protocol.startsWith("REBUILD_") &&
                !protocol.startsWith("SET_ACTIVE_WORLD") &&
                !protocol.startsWith("WORLDENTITY_INFO")
            ) {
                continue
            }
            val message =
                try {
                    decoder.decodeServerPacket(packet.prot.opcode, packet.payload.toJagByteBuf(), session)
                } catch (_: Exception) {
                    continue // Name extraction is best effort. Packet framing can still supply an exact tick count.
                } catch (_: NotImplementedError) {
                    continue
                }
            if (message is PlayerInfoV2) {
                val appearance =
                    when (val update = message.updates[header.localPlayerIndex]) {
                        is PlayerUpdateType.HighResolutionIdle -> update.extendedInfo
                        is PlayerUpdateType.HighResolutionMovement -> update.extendedInfo
                        is PlayerUpdateType.LowResolutionToHighResolution -> update.extendedInfo
                        else -> emptyList()
                    }.firstOrNull { it is AppearanceExtendedInfo } as? AppearanceExtendedInfo
                displayName = appearance?.name?.takeIf(String::isNotBlank)
            }
        }
        return Result(header.timestamp, serverTicks, displayName)
    }

    private fun scanRs3(
        header: BinaryHeader,
        stream: BinaryStream,
        prepareBuffer: () -> Unit,
    ): Result {
        val decoder =
            rs3Decoders.getOrPut(header.revision) {
                Rs3DecoderLoader.load(header.revision, HuffmanProvider.get()) { NopStreamCipher }
            }
        var serverTicks = 0L
        var startedAt = header.timestamp
        var displayName: String? = null
        val initialization =
            Rs3RecordingInitialization(header) { world, _, bytes ->
                if (!world) displayName = lobbyDisplayName(bytes)?.takeIf(String::isNotBlank)
            }
        val serverProts = Rs3RecordingProt.provider(decoder.gameServerProtProvider)
        for (packet in stream.packets(header, decoder.gameClientProtProvider, serverProts, prepareBuffer)) {
            when (packet.prot) {
                Rs3RecordingProt.LOGIN_INITIALIZATION -> initialization.initialization(packet.payload)
                Rs3RecordingProt.LOBBY_TRANSFER -> {
                    initialization.transfer(packet.payload, packet.epochTimeMillis)
                    startedAt = packet.epochTimeMillis
                }
                else -> {
                    // The preamble carries copied lobby context, which may contain its own tick ends.
                    initialization.packet()
                    if (initialization.gameReady &&
                        packet.direction == StreamDirection.SERVER_TO_CLIENT &&
                        packet.prot.isReplayServerTickEnd()
                    ) {
                        serverTicks++
                    }
                }
            }
        }
        initialization.finish()
        return Result(startedAt, serverTicks, displayName)
    }

    private companion object {
        // A variable-short payload plus the timestamp, opcode, and length prefix.
        const val MAX_PACKET_BYTES = 65535 + 5 + 2 + 2
    }
}
