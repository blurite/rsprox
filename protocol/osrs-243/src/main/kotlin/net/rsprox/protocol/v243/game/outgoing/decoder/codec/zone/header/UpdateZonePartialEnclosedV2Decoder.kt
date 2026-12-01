package net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.IncomingZoneProt
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocAddChangeV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocAddChangeV4Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocAnimDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocDelDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocMergeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.MapAnimDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.MapProjAnimV5Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ObjAddV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ObjCountV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ObjCustomiseDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ObjDelV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ObjEnabledOpsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ObjUncustomiseDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ScriptedProjAddDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.ScriptedProjChangeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.SoundAreaV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZonePartialEnclosedV2Decoder : ProxyMessageDecoder<UpdateZonePartialEnclosedV2> {
    override val prot: ClientProt = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateZonePartialEnclosedV2 {
        val zoneZ = buffer.g1Alt2()
        val zoneX = buffer.g1Alt2()
        val level = buffer.g1()
        val packets =
            buildList {
                while (buffer.isReadable) {
                    val index = buffer.g1()
                    val decoder = IndexedZoneProtDecoder.entries[index]
                    add(decoder.decoder.decode(buffer, session) as IncomingZoneProt)
                }
            }
        return UpdateZonePartialEnclosedV2(
            zoneX,
            zoneZ,
            level,
            packets,
        )
    }

    private enum class IndexedZoneProtDecoder(
        val decoder: ProxyMessageDecoder<*>,
    ) {
        LOC_MERGE(LocMergeDecoder()),
        OBJ_ADD_V3(ObjAddV3Decoder()),
        SCRIPTEDPROJ_CHANGE(ScriptedProjChangeDecoder()),
        SCRIPTEDPROJ_ADD(ScriptedProjAddDecoder()),
        OBJ_ENABLED_OPS(ObjEnabledOpsDecoder()),
        OBJ_UNCUSTOMISE(ObjUncustomiseDecoder()),
        MAP_ANIM(MapAnimDecoder()),
        LOC_ADD_CHANGE_V4(LocAddChangeV4Decoder()),
        OBJ_CUSTOMISE(ObjCustomiseDecoder()),
        LOC_ADD_CHANGE_V3(LocAddChangeV3Decoder()),
        OBJ_DEL_V3(ObjDelV3Decoder()),
        LOC_DEL(LocDelDecoder()),
        OBJ_COUNT_V2(ObjCountV2Decoder()),
        MAP_PROJANIM_V5(MapProjAnimV5Decoder()),
        LOC_ANIM(LocAnimDecoder()),
        SOUND_AREA_V2(SoundAreaV2Decoder()),
    }
}
