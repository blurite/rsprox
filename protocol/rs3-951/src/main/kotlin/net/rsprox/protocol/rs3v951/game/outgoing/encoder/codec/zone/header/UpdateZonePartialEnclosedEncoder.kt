package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.header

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
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameZoneProt
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.LocAddChangeEncoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.LocAnimEncoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.LocCustomiseEncoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.LocDelEncoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.ObjAddV2Encoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.ObjAddV3Encoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.ObjCountV2Encoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.ObjCountV3Encoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.ObjDelEncoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.ObjRevealEncoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.ObjRevealV3Encoder
import net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload.SoundAreaV2Encoder

internal class UpdateZonePartialEnclosedEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateZonePartialEnclosed> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZonePartialEnclosed,
    ) {
        buffer.p1Alt2(message.zoneX)
        buffer.p1Alt2(message.level)
        buffer.p1(message.zoneZ)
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
                bind(1, MapAnimV2Encoder(GameServerProt.MAP_ANIM_V2))
                bind(2, ObjDelEncoder(GameServerProt.OBJ_DEL_V2))
                bind(3, ObjRevealEncoder(GameZoneProt.OBJ_REVEAL))
                bind(4, ObjRevealV3Encoder(GameZoneProt.OBJ_REVEAL_V3))
                bind(5, MapAnimV1Encoder(GameServerProt.MAP_ANIM_V1))
                bind(6, MapProjAnimEncoder(GameServerProt.MAP_PROJANIM))
                bind(7, SoundAreaV1Encoder(GameServerProt.SOUND_AREA_V1))
                bind(8, SoundAreaV2Encoder(GameZoneProt.SOUND_AREA_V2))
                bind(9, ObjAddV3Encoder(GameServerProt.OBJ_ADD_V3))
                bind(10, LocAnimEncoder(GameServerProt.LOC_ANIM))
                bind(11, ObjCountV2Encoder(GameServerProt.OBJ_COUNT_V2))
                bind(12, ObjCountV3Encoder(GameServerProt.OBJ_COUNT_V3))
                bind(13, ObjAddV2Encoder(GameZoneProt.OBJ_ADD_V2))
                bind(14, LocPrefetchEncoder(GameServerProt.LOC_PREFETCH))
                bind(15, MapProjAnimV2Encoder(GameServerProt.MAP_PROJANIM_V2))
                bind(16, LocDelEncoder(GameServerProt.LOC_DEL))
                bind(17, MapProjAnimHalfsqEncoder(GameServerProt.MAP_PROJANIM_HALFSQ))
                bind(18, LocCustomiseEncoder(GameServerProt.LOC_CUSTOMISE))
                bind(19, MapProjAnimHalfsqV2Encoder(GameServerProt.MAP_PROJANIM_HALFSQ_V2))
                bind(20, LocPrefetchEncoder(GameServerProt.LOC_PREFETCH))
            }
    }
}
