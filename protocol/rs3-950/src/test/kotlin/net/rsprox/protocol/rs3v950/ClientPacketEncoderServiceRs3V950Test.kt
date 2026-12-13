package net.rsprox.protocol.rs3v950

import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.encoder.Rs3ClientEncoderTest
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.ClientMessageDecoderRepository
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

@OptIn(ExperimentalStdlibApi::class)
internal class ClientPacketEncoderServiceRs3V950Test : Rs3ClientEncoderTest<GameClientProt>(revision = 950) {
    private val encoder = ClientPacketEncoderServiceRs3V950(huffman, definitions)

    override val codec: PacketCodec<GameClientProt> =
        PacketCodec(
            GameClientProt.entries,
            encoder::encode,
            ClientPacketDecoderServiceRs3V950(huffman)::decode,
            encoder::supports,
        ) { ClientMessageDecoderRepository.build(huffman) }
}
