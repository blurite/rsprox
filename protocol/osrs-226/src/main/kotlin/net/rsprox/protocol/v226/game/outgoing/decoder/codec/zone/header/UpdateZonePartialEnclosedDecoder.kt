package net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.IncomingZoneProt
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosed
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.LocAddChangeV2Decoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.LocAnimDecoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.LocDelDecoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.LocMergeDecoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.MapAnimDecoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.MapProjAnimV4Decoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.ObjAddV3Decoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.ObjCountV2Decoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.ObjCustomiseDecoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.ObjDelV3Decoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.ObjEnabledOpsDecoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.ObjUncustomiseDecoder
import net.rsprox.protocol.v226.game.outgoing.decoder.codec.zone.payload.SoundAreaV2Decoder
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZonePartialEnclosedDecoder : ProxyMessageDecoder<UpdateZonePartialEnclosed> {
    override val prot: ClientProt = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateZonePartialEnclosed {
        val zoneZ = buffer.g1Alt2()
        val level = buffer.g1Alt3()
        val zoneX = buffer.g1Alt1()
        val packets =
            buildList {
                while (buffer.isReadable) {
                    val index = buffer.g1()
                    val decoder = IndexedZoneProtDecoder.entries[index]
                    add(decoder.decoder.decode(buffer, session) as IncomingZoneProt)
                }
            }
        return UpdateZonePartialEnclosed(
            zoneX,
            zoneZ,
            level,
            packets,
        )
    }

    private enum class IndexedZoneProtDecoder(
        val decoder: ProxyMessageDecoder<*>,
    ) {
        OBJ_UNCUSTOMISE(ObjUncustomiseDecoder()),
        OBJ_COUNT_V2(ObjCountV2Decoder()),
        OBJ_ADD_V3(ObjAddV3Decoder()),
        LOC_MERGE(LocMergeDecoder()),
        LOC_ADD_CHANGE_V2(LocAddChangeV2Decoder()),
        MAP_ANIM(MapAnimDecoder()),
        MAP_PROJANIM(MapProjAnimV4Decoder()),
        LOC_ANIM(LocAnimDecoder()),
        OBJ_DEL_V3(ObjDelV3Decoder()),
        OBJ_ENABLED_OPS(ObjEnabledOpsDecoder()),
        SOUND_AREA_V2(SoundAreaV2Decoder()),
        LOC_DEL(LocDelDecoder()),
        OBJ_CUSTOMISE(ObjCustomiseDecoder()),
    }
}
