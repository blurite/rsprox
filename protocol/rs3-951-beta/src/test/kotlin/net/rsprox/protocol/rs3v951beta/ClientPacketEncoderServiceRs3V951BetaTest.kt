package net.rsprox.protocol.rs3v951beta

import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.encoder.Rs3ClientEncoderTest
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.ClientMessageDecoderRepository
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

@OptIn(ExperimentalStdlibApi::class)
internal class ClientPacketEncoderServiceRs3V951BetaTest :
    Rs3ClientEncoderTest<GameClientProt>(revision = 951, isBeta = true) {
    private val encoder = ClientPacketEncoderServiceRs3V951Beta(huffman, definitions)

    override val codec: PacketCodec<GameClientProt> =
        PacketCodec(
            GameClientProt.entries,
            encoder::encode,
            ClientPacketDecoderServiceRs3V951Beta(huffman)::decode,
            encoder::supports,
        ) { ClientMessageDecoderRepository.build(huffman) }
}
