package net.rsprox.protocol.v233.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetRotateSpeed
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class IfSetRotateSpeedEncoder : MessageEncoder<GameServerProt, IfSetRotateSpeed> {
    override val prot: GameServerProt = GameServerProt.IF_SETROTATESPEED

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetRotateSpeed,
    ) {
        buffer.p2Alt3(message.xSpeed)
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p2Alt2(message.ySpeed)
    }
}
