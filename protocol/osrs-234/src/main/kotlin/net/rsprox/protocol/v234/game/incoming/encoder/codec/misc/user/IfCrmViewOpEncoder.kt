package net.rsprox.protocol.v234.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.IfCrmViewOp
import net.rsprox.protocol.v234.game.incoming.decoder.prot.GameClientProt

internal class IfCrmViewOpEncoder : MessageEncoder<GameClientProt, IfCrmViewOp> {
    override val prot: GameClientProt = GameClientProt.IF_CRMVIEW_OP

    override fun encode(
        buffer: JagByteBuf,
        message: IfCrmViewOp,
    ) {
        buffer.p2Alt2(message.sub)
        buffer.p4Alt3(message.combinedId)
        buffer.p4Alt2(message.crmServerTarget)
        buffer.p4Alt1(message.behaviour2)
        buffer.p4Alt3(message.behaviour1)
        buffer.p4(message.behaviour3)
    }
}
