package net.rsprox.protocol.rs3v950beta

import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.prot.ServerPacketEncoderRepository
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.world.encodeWorldList as encodeWorldListPackets

/** Encodes recorded server packet payloads for this protocol revision. */
public class ServerPacketEncoderServiceRs3V950Beta(
    huffmanCodec: HuffmanCodec,
    definitions: Rs3PacketDefinitions? = null,
) {
    private val repository = ServerPacketEncoderRepository.build(huffmanCodec, definitions)

    public fun supports(prot: GameServerProt): Boolean {
        return repository.supports(prot)
    }

    public fun encode(
        prot: GameServerProt,
        message: IncomingMessage,
    ): ByteArray {
        return repository.encode(prot, message)
    }

    public fun encodeWorldList(chunks: List<WorldlistFetchReply>): List<ByteArray> {
        return encodeWorldListPackets(GameServerProt.WORLDLIST_FETCH_REPLY, chunks)
    }
}
