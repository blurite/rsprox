package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.header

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
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameZoneProt
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.LocAddChangeEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.LocAnimEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.LocCustomiseEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.LocDelEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.ObjAddEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.ObjCountEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.ObjDelEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.ObjRevealEncoder
import net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.payload.SoundAreaV2Encoder

internal class UpdateZonePartialEnclosedEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateZonePartialEnclosed> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZonePartialEnclosed,
    ) {
        buffer.p1Alt3(message.level)
        buffer.p1Alt2(message.zoneX)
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
                bind(0, ObjAddEncoder(GameServerProt.OBJ_ADD_V2))
                bind(1, SoundAreaV2Encoder(GameZoneProt.SOUND_AREA_V2))
                bind(2, MapAnimV2Encoder(GameServerProt.MAP_ANIM_V2))
                bind(3, LocPrefetchEncoder(GameServerProt.LOC_PREFETCH))
                bind(4, SoundAreaV1Encoder(GameServerProt.SOUND_AREA_V1))
                bind(5, MapProjAnimHalfsqEncoder(GameServerProt.MAP_PROJANIM_HALFSQ))
                bind(6, ObjCountEncoder(GameServerProt.OBJ_COUNT_V2))
                bind(7, LocCustomiseEncoder(GameServerProt.LOC_CUSTOMISE))
                bind(8, LocAddChangeEncoder(GameServerProt.LOC_ADD_CHANGE))
                bind(9, ObjRevealEncoder(GameZoneProt.OBJ_REVEAL_V2))
                bind(10, ObjDelEncoder(GameServerProt.OBJ_DEL_V2))
                bind(11, MapAnimV1Encoder(GameServerProt.MAP_ANIM_V1))
                bind(12, LocDelEncoder(GameServerProt.LOC_DEL))
                bind(13, LocAnimEncoder(GameServerProt.LOC_ANIM))
                bind(14, LocPrefetchEncoder(GameServerProt.LOC_PREFETCH))
                bind(15, MapProjAnimEncoder(GameServerProt.MAP_PROJANIM))
                bind(16, MapProjAnimV2Encoder(GameServerProt.MAP_PROJANIM_V2))
                bind(17, MapProjAnimHalfsqV2Encoder(GameServerProt.MAP_PROJANIM_HALFSQ_V2))
            }
    }
}
