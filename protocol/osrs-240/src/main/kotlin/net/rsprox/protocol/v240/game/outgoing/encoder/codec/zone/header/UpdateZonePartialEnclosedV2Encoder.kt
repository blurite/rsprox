package net.rsprox.protocol.v240.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.PacketEncoderRepository
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocMerge
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV5
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCountV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjDelV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjEnabledOps
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjUncustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjAdd
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjChange
import net.rsprox.protocol.game.outgoing.model.zone.payload.SoundAreaV2
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZonePartialEnclosedV2Encoder(
    private val repository: PacketEncoderRepository<GameServerProt>,
) : MessageEncoder<GameServerProt, UpdateZonePartialEnclosedV2> {
    override val prot: GameServerProt = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED_V2

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZonePartialEnclosedV2,
    ) {
        buffer.p1Alt3(message.zoneX)
        buffer.p1Alt1(message.zoneZ)
        buffer.p1Alt2(message.level)
        for (packet in message.packets) {
            val (index, prot) =
                when (packet) {
                    is LocAddChangeV3 -> 0 to GameServerProt.LOC_ADD_CHANGE_V3
                    is ScriptedProjChange -> 1 to GameServerProt.SCRIPTEDPROJ_CHANGE
                    is ScriptedProjAdd -> 2 to GameServerProt.SCRIPTEDPROJ_ADD
                    is LocAnim -> 3 to GameServerProt.LOC_ANIM
                    is MapProjAnimV5 -> 4 to GameServerProt.MAP_PROJANIM_V5
                    is LocMerge -> 5 to GameServerProt.LOC_MERGE
                    is ObjAddV3 -> 6 to GameServerProt.OBJ_ADD_V3
                    is ObjCustomise -> 7 to GameServerProt.OBJ_CUSTOMISE
                    is ObjCountV2 -> 8 to GameServerProt.OBJ_COUNT_V2
                    is LocDel -> 9 to GameServerProt.LOC_DEL
                    is ObjEnabledOps -> 10 to GameServerProt.OBJ_ENABLED_OPS
                    is SoundAreaV2 -> 11 to GameServerProt.SOUND_AREA_V2
                    is ObjDelV3 -> 12 to GameServerProt.OBJ_DEL_V3
                    is ObjUncustomise -> 13 to GameServerProt.OBJ_UNCUSTOMISE
                    is MapAnim -> 14 to GameServerProt.MAP_ANIM
                    else -> throw UnsupportedOperationException(
                        "No revision 240 zone encoder for ${packet::class.simpleName}",
                    )
                }
            // Enclosed updates have the zone index and payload, without a separate size prefix.
            buffer.p1(index)
            buffer.pdata(repository.encode(prot, packet))
        }
    }
}
