package net.rsprox.protocol.v242.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjChange
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class ScriptedProjChangeEncoder : MessageEncoder<GameServerProt, ScriptedProjChange> {
    override val prot: GameServerProt = GameServerProt.SCRIPTEDPROJ_CHANGE

    override fun encode(
        buffer: JagByteBuf,
        message: ScriptedProjChange,
    ) {
        buffer.p3Alt3(message.targetIndex)
        buffer.p1(message.deleteOnFreezeEnd.toInt())
        buffer.p4Alt3(message.targetCoord.packed)
        buffer.p2Alt1(message.targetOffsetX)
        buffer.p2Alt2(message.targetOffsetZ)
        buffer.p2Alt1(message.freezeDuration)
        buffer.p2(message.targetHeight)
        buffer.p2Alt3(message.slot)
    }
}
