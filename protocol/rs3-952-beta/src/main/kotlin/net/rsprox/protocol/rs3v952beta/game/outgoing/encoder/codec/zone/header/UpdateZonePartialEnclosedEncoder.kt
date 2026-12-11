package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.ZonePayloadEncoders
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.LocPrefetchEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapAnimV1Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapAnimV2Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimHalfsqEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimHalfsqV2Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimV2Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.SoundAreaV1Encoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZonePartialEnclosed
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameZoneProt
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocAddChangeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocAnimEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocCustomiseEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocDelEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjAddV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjAddV3Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjCountV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjCountV3Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjDelEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjRevealEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjRevealV3Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.SoundAreaV2Encoder

internal class UpdateZonePartialEnclosedEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateZonePartialEnclosed> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZonePartialEnclosed,
    ) {
        buffer.p1Alt3(message.zoneZ)
        buffer.p1Alt1(message.level)
        buffer.p1(message.zoneX)
        require(message.selectors.size == message.packets.size) { "Incorrect enclosed zone selector count" }
        for ((index, packet) in message.packets.withIndex()) {
            val selector = message.selectors[index]
            encoders.encode(buffer, selector, packet)
        }
    }

    private companion object {
        val encoders =
            ZonePayloadEncoders().apply {
                bind(0, LocAddChangeEncoder(GameServerProt.LOC_ADD_CHANGE))
                bind(1, LocDelEncoder(GameServerProt.LOC_DEL))
                bind(2, MapAnimV2Encoder(GameServerProt.MAP_ANIM_V2))
                bind(3, MapProjAnimHalfsqV2Encoder(GameServerProt.MAP_PROJANIM_HALFSQ_V2))
                bind(4, ObjRevealEncoder(GameZoneProt.OBJ_REVEAL))
                bind(5, MapAnimV1Encoder(GameServerProt.MAP_ANIM_V1))
                bind(6, SoundAreaV2Encoder(GameZoneProt.SOUND_AREA_V2))
                bind(7, MapProjAnimEncoder(GameServerProt.MAP_PROJANIM))
                bind(8, ObjAddV3Encoder(GameServerProt.OBJ_ADD_V3))
                bind(9, ObjAddV2Encoder(GameZoneProt.OBJ_ADD_V2))
                bind(10, LocAnimEncoder(GameServerProt.LOC_ANIM))
                bind(11, ObjCountV2Encoder(GameServerProt.OBJ_COUNT_V2))
                bind(12, LocCustomiseEncoder(GameServerProt.LOC_CUSTOMISE))
                bind(13, MapProjAnimV2Encoder(GameServerProt.MAP_PROJANIM_V2))
                bind(14, LocPrefetchEncoder(GameServerProt.LOC_PREFETCH))
                bind(15, MapProjAnimHalfsqEncoder(GameServerProt.MAP_PROJANIM_HALFSQ))
                bind(16, LocPrefetchEncoder(GameServerProt.LOC_PREFETCH))
                bind(17, ObjDelEncoder(GameServerProt.OBJ_DEL_V2))
                bind(18, SoundAreaV1Encoder(GameServerProt.SOUND_AREA_V1))
                bind(19, ObjCountV3Encoder(GameServerProt.OBJ_COUNT_V3))
                bind(20, ObjRevealV3Encoder(GameZoneProt.OBJ_REVEAL_V3))
            }
    }
}
