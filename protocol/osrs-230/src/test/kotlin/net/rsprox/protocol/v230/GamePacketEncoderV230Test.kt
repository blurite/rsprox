package net.rsprox.protocol.v230

import net.rsprox.protocol.encoder.GamePacketEncoderTest
import net.rsprox.protocol.encoder.PacketCodec
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoDecoder
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2Decoder
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.GenericWorldEntityInfoClient
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoDecoder
import net.rsprox.protocol.v230.game.incoming.decoder.prot.ClientMessageDecoderRepository
import net.rsprox.protocol.v230.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.ServerMessageDecoderRepository
import net.rsprox.protocol.v230.game.outgoing.model.info.npcinfo.NpcInfoClient
import net.rsprox.protocol.v230.game.outgoing.model.info.playerinfo.PlayerInfoClient

@OptIn(ExperimentalStdlibApi::class)
internal class GamePacketEncoderV230Test :
    GamePacketEncoderTest<GameClientProt, GameServerProt>(
        revision = 230,
        entityInfoPackets = setOf("PLAYER_INFO_V2", "NPC_INFO_LARGE_V5", "NPC_INFO_SMALL_V5"),
        worldEntityPackets = setOf("WORLDENTITY_INFO_V5"),
        enclosedPackets =
            setOf(
                "OBJ_DEL_V3",
                "OBJ_UNCUSTOMISE",
                "OBJ_CUSTOMISE",
                "LOC_DEL",
                "LOC_ADD_CHANGE_V3",
                "OBJ_ENABLED_OPS",
                "OBJ_ADD_V3",
                "MAP_PROJANIM_V4",
                "OBJ_COUNT_V2",
                "LOC_ANIM",
                "SOUND_AREA_V2",
                "MAP_ANIM",
                "LOC_MERGE",
            ),
    ) {
    private val encoder = GamePacketEncoderV230(huffman)

    override val client: PacketCodec<GameClientProt> =
        PacketCodec(
            GameClientProt.entries,
            encoder::encode,
            ClientPacketDecoderServiceV230(huffman)::decode,
            encoder::supports,
        ) { ClientMessageDecoderRepository.build(huffman) }

    override val server: PacketCodec<GameServerProt> =
        PacketCodec(
            GameServerProt.entries,
            encoder::encode,
            ServerPacketDecoderServiceV230(huffman, cache)::decode,
            encoder::supports,
        ) { ServerMessageDecoderRepository.build(huffman, cache) }

    override fun createPlayerInfoDecoder(): PlayerInfoV2Decoder {
        return PlayerInfoClient(1, huffman)
    }

    override fun createNpcInfoDecoder(): NpcInfoDecoder {
        return NpcInfoClient(cache)
    }

    override fun createWorldEntityInfoDecoder(): WorldEntityInfoDecoder {
        return GenericWorldEntityInfoClient()
    }
}
