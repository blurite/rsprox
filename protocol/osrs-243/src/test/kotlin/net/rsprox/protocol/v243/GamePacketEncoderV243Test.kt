package net.rsprox.protocol.v243

import net.rsprox.protocol.encoder.GamePacketEncoderTest
import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoDecoder
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2Decoder
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoDecoder
import net.rsprox.protocol.v243.game.incoming.decoder.prot.ClientMessageDecoderRepository
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.ServerMessageDecoderRepository
import net.rsprox.protocol.v243.game.outgoing.model.info.npcinfo.NpcInfoClient
import net.rsprox.protocol.v243.game.outgoing.model.info.playerinfo.PlayerInfoClient
import net.rsprox.protocol.v243.game.outgoing.model.info.worldentityinfo.WorldEntityInfoClient

@OptIn(ExperimentalStdlibApi::class)
internal class GamePacketEncoderV243Test :
    GamePacketEncoderTest<GameClientProt, GameServerProt>(
        revision = 243,
        entityInfoPackets = setOf("PLAYER_INFO_V2", "NPC_INFO_SMALL_V6", "NPC_INFO_LARGE_V6"),
        worldEntityPackets = setOf("WORLDENTITY_INFO_V7"),
    ) {
    private val encoder = GamePacketEncoderV243(huffman)

    override val client: PacketCodec<GameClientProt> =
        PacketCodec(
            GameClientProt.entries,
            encoder::encode,
            ClientPacketDecoderServiceV243(huffman)::decode,
            encoder::supports,
        ) { ClientMessageDecoderRepository.build(huffman) }

    override val server: PacketCodec<GameServerProt> =
        PacketCodec(
            GameServerProt.entries,
            encoder::encode,
            ServerPacketDecoderServiceV243(huffman, cache)::decode,
            encoder::supports,
        ) { ServerMessageDecoderRepository.build(huffman, cache) }

    override fun createPlayerInfoDecoder(): PlayerInfoV2Decoder {
        return PlayerInfoClient(1, huffman)
    }

    override fun createNpcInfoDecoder(): NpcInfoDecoder {
        return NpcInfoClient(cache)
    }

    override fun createWorldEntityInfoDecoder(): WorldEntityInfoDecoder {
        return WorldEntityInfoClient()
    }
}
