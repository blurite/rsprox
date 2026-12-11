package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfCrmViewOp
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class IfCrmViewOpEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfCrmViewOp> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfCrmViewOp,
    ) {
        buffer.p2Alt1(message.sub)
        buffer.p4Alt1(message.behaviour1)
        buffer.p4Alt2(message.behaviour3)
        buffer.p4Alt1(message.behaviour2)
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p4Alt3(message.crmServerTarget)
    }
}
