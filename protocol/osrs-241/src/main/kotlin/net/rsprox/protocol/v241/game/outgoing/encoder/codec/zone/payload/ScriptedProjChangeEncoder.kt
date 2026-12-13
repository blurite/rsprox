package net.rsprox.protocol.v241.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjChange
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class ScriptedProjChangeEncoder : MessageEncoder<GameServerProt, ScriptedProjChange> {
    override val prot: GameServerProt = GameServerProt.SCRIPTEDPROJ_CHANGE

    override fun encode(
        buffer: JagByteBuf,
        message: ScriptedProjChange,
    ) {
        buffer.p2Alt3(message.targetOffsetX)
        buffer.p3Alt3(message.targetIndex)
        buffer.p2(message.targetHeight)
        buffer.p1Alt2(message.deleteOnFreezeEnd.toInt())
        buffer.p2Alt1(message.slot)
        buffer.p2Alt3(message.freezeDuration)
        buffer.p2Alt3(message.targetOffsetZ)
        buffer.p4Alt2(message.targetCoord.packed)
    }
}
