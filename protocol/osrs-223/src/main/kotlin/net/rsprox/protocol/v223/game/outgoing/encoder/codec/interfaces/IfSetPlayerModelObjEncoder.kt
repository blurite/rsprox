package net.rsprox.protocol.v223.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelObj
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelObjEncoder : MessageEncoder<GameServerProt, IfSetPlayerModelObj> {
    override val prot: GameServerProt = GameServerProt.IF_SETPLAYERMODEL_OBJ

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelObj,
    ) {
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p4Alt3(message.obj)
    }
}
