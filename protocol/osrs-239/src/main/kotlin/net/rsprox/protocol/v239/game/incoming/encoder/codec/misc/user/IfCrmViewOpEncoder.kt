package net.rsprox.protocol.v239.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.IfCrmViewOp
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt

internal class IfCrmViewOpEncoder : MessageEncoder<GameClientProt, IfCrmViewOp> {
    override val prot: GameClientProt = GameClientProt.IF_CRMVIEW_OP

    override fun encode(
        buffer: JagByteBuf,
        message: IfCrmViewOp,
    ) {
        buffer.p4Alt2(message.combinedId)
        buffer.p4(message.crmServerTarget)
        buffer.p4Alt2(message.behaviour1)
        buffer.p4Alt2(message.behaviour3)
        buffer.p4Alt1(message.behaviour2)
        buffer.p2Alt1(message.sub)
    }
}
