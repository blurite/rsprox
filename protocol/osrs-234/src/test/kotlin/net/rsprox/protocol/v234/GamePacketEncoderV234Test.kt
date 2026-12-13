package net.rsprox.protocol.v234

import net.rsprox.protocol.encoder.GamePacketEncoderTest
import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoDecoder
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2Decoder
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoDecoder
import net.rsprox.protocol.v234.game.incoming.decoder.prot.ClientMessageDecoderRepository
import net.rsprox.protocol.v234.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.ServerMessageDecoderRepository
import net.rsprox.protocol.v234.game.outgoing.model.info.npcinfo.NpcInfoClient
import net.rsprox.protocol.v234.game.outgoing.model.info.playerinfo.PlayerInfoClient
import net.rsprox.protocol.v234.game.outgoing.model.info.worldentityinfo.WorldEntityInfoClient

@OptIn(ExperimentalStdlibApi::class)
internal class GamePacketEncoderV234Test :
    GamePacketEncoderTest<GameClientProt, GameServerProt>(
        revision = 234,
        entityInfoPackets = setOf("PLAYER_INFO_V2", "NPC_INFO_LARGE_V5", "NPC_INFO_SMALL_V5"),
        worldEntityPackets = setOf("WORLDENTITY_INFO_V6"),
        enclosedPackets =
            setOf(
                "LOC_MERGE",
                "OBJ_ADD_V3",
                "MAP_PROJANIM_V5",
                "MAP_ANIM",
                "LOC_ANIM",
                "OBJ_UNCUSTOMISE",
                "OBJ_ENABLED_OPS",
                "SOUND_AREA_V2",
                "OBJ_DEL_V3",
                "LOC_DEL",
                "OBJ_COUNT_V2",
                "LOC_ADD_CHANGE_V3",
                "OBJ_CUSTOMISE",
            ),
    ) {
    private val encoder = GamePacketEncoderV234(huffman)

    override val client: PacketCodec<GameClientProt> =
        PacketCodec(
            GameClientProt.entries,
            encoder::encode,
            ClientPacketDecoderServiceV234(huffman)::decode,
            encoder::supports,
        ) { ClientMessageDecoderRepository.build(huffman) }

    override val server: PacketCodec<GameServerProt> =
        PacketCodec(
            GameServerProt.entries,
            encoder::encode,
            ServerPacketDecoderServiceV234(huffman, cache)::decode,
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
