package net.rsprox.protocol.v242.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjAdd
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class ScriptedProjAddEncoder : MessageEncoder<GameServerProt, ScriptedProjAdd> {
    override val prot: GameServerProt = GameServerProt.SCRIPTEDPROJ_ADD

    override fun encode(
        buffer: JagByteBuf,
        message: ScriptedProjAdd,
    ) {
        buffer.p2Alt2(message.curveScriptH)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p4Alt3(message.targetCoord.packed)
        buffer.p3Alt2(message.targetIndex)
        buffer.p2Alt2(message.endTime)
        buffer.p2Alt2(message.id)
        buffer.p2Alt2(message.targetHeight)
        buffer.p2Alt2(message.sourceOffsetX)
        buffer.p2Alt1(message.startTime)
        buffer.p2Alt3(message.slot)
        buffer.p2Alt1(message.sourceHeight)
        buffer.p2Alt1(message.sourceOffsetZ)
        buffer.p3Alt2(message.sourceIndex)
        buffer.p2(message.curveScriptT)
        buffer.p2Alt1(message.curveScriptA)
        buffer.p2Alt1(message.targetOffsetX)
        buffer.p2Alt2(message.targetOffsetZ)
    }
}
