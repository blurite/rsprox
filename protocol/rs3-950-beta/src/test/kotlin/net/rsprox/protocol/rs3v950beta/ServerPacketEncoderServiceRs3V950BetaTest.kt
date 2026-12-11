package net.rsprox.protocol.rs3v950beta

import net.rsprot.crypto.cipher.NopStreamCipher
import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.encoder.Rs3ServerEncoderTest
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.ServerMessageDecoderRepository

@OptIn(ExperimentalStdlibApi::class)
internal class ServerPacketEncoderServiceRs3V950BetaTest :
    Rs3ServerEncoderTest<GameServerProt>(revision = 950, isBeta = true) {
    private val encoder = ServerPacketEncoderServiceRs3V950Beta(huffman, definitions)
    override val codec: PacketCodec<GameServerProt> =
        PacketCodec(
            GameServerProt.entries,
            encoder::encode,
            ServerPacketDecoderServiceRs3V950Beta(huffman) { NopStreamCipher }::decode,
            encoder::supports,
        ) { ServerMessageDecoderRepository.build(huffman) { NopStreamCipher } }

    override fun encodeWorldList(chunks: List<WorldlistFetchReply>): List<ByteArray> {
        return encoder.encodeWorldList(chunks)
    }
}
