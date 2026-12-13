package net.rsprox.protocol.rs3v951beta

import net.rsprot.crypto.cipher.NopStreamCipher
import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.encoder.Rs3ServerEncoderTest
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.ServerMessageDecoderRepository

@OptIn(ExperimentalStdlibApi::class)
internal class ServerPacketEncoderServiceRs3V951BetaTest :
    Rs3ServerEncoderTest<GameServerProt>(revision = 951, isBeta = true) {
    private val encoder = ServerPacketEncoderServiceRs3V951Beta(huffman, definitions)
    override val codec: PacketCodec<GameServerProt> =
        PacketCodec(
            GameServerProt.entries,
            encoder::encode,
            ServerPacketDecoderServiceRs3V951Beta(huffman) { NopStreamCipher }::decode,
            encoder::supports,
        ) { ServerMessageDecoderRepository.build(huffman) { NopStreamCipher } }

    override fun encodeWorldList(chunks: List<WorldlistFetchReply>): List<ByteArray> {
        return encoder.encodeWorldList(chunks)
    }
}
