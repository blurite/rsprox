package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class IfButtonDEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonD> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonD,
    ) {
        buffer.p3(message.sourceObj)
        buffer.p3Alt2(message.targetObj)
        buffer.p4Alt2(message.targetCombinedId)
        buffer.p4(message.sourceCombinedId)
        buffer.p2Alt2(message.targetSub)
        buffer.p2Alt3(message.sourceSub)
    }
}
