package net.rsprox.protocol.v236

import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.protocol.v236.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.v236.game.incoming.encoder.prot.ClientPacketEncoderRepository
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v236.game.outgoing.encoder.codec.info.WorldEntityInfoV6Encoder
import net.rsprox.protocol.v236.game.outgoing.encoder.codec.info.WorldEntityInfoV7Encoder
import net.rsprox.protocol.v236.game.outgoing.encoder.prot.ServerPacketEncoderRepository

/**
 * Encodes revision 236 game packet payloads in the format used by RSProx recordings.
 * Fields discarded by the decoder use a canonical representation where the layout permits one.
 * Use [WorldEntityInfoV6Encoder] and [WorldEntityInfoV7Encoder] for world-entity packets,
 * which need earlier updates.
 * Player and NPC packets use typed movement commands and extended info blocks.
 */
public class GamePacketEncoderV236(
    huffmanCodec: HuffmanCodec,
) {
    private val client = ClientPacketEncoderRepository.build(huffmanCodec)
    private val server = ServerPacketEncoderRepository.build(huffmanCodec)

    public fun supports(prot: GameClientProt): Boolean {
        return client.supports(prot)
    }

    public fun supports(prot: GameServerProt): Boolean {
        return server.supports(prot)
    }

    /** Returns the payload, excluding the opcode and size fields. */
    public fun encode(
        prot: GameClientProt,
        message: IncomingMessage,
    ): ByteArray {
        return client.encode(prot, message)
    }

    /** Returns the payload, excluding the opcode and size fields. */
    public fun encode(
        prot: GameServerProt,
        message: IncomingMessage,
    ): ByteArray {
        return server.encode(prot, message)
    }
}
