package net.rsprox.protocol.rs3v951beta

import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.prot.ClientPacketEncoderRepository

/** Encodes recorded client packet payloads for this protocol revision. */
public class ClientPacketEncoderServiceRs3V951Beta(
    huffmanCodec: HuffmanCodec,
    definitions: Rs3PacketDefinitions? = null,
) {
    private val repository = ClientPacketEncoderRepository.build(huffmanCodec, definitions)

    public fun supports(prot: GameClientProt): Boolean {
        return repository.supports(prot)
    }

    public fun encode(
        prot: GameClientProt,
        message: IncomingMessage,
    ): ByteArray {
        return repository.encode(prot, message)
    }
}
