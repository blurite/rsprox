package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfCrmViewOp
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class IfCrmViewOpEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfCrmViewOp> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfCrmViewOp,
    ) {
        buffer.p4(message.behaviour1)
        buffer.p4Alt3(message.crmServerTarget)
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p4Alt3(message.behaviour3)
        buffer.p2Alt2(message.sub)
        buffer.p4(message.behaviour2)
    }
}
