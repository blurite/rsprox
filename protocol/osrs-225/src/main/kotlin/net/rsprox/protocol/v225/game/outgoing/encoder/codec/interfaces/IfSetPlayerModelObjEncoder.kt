package net.rsprox.protocol.v225.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelObj
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelObjEncoder : MessageEncoder<GameServerProt, IfSetPlayerModelObj> {
    override val prot: GameServerProt = GameServerProt.IF_SETPLAYERMODEL_OBJ

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelObj,
    ) {
        buffer.p4Alt2(message.obj)
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
