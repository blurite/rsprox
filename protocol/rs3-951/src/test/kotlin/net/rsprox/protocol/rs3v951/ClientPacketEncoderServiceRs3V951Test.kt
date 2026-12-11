package net.rsprox.protocol.rs3v951

import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.encoder.Rs3ClientEncoderTest
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.ClientMessageDecoderRepository
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.GameClientProt

@OptIn(ExperimentalStdlibApi::class)
internal class ClientPacketEncoderServiceRs3V951Test : Rs3ClientEncoderTest<GameClientProt>(revision = 951) {
    private val encoder = ClientPacketEncoderServiceRs3V951(huffman, definitions)

    override val codec: PacketCodec<GameClientProt> =
        PacketCodec(
            GameClientProt.entries,
            encoder::encode,
            ClientPacketDecoderServiceRs3V951(huffman)::decode,
            encoder::supports,
        ) { ClientMessageDecoderRepository.build(huffman) }
}
