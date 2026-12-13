package net.rsprox.protocol.rs3v952.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt

internal class IfButtonDEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonD> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonD,
    ) {
        buffer.p3Alt2(message.targetObj)
        buffer.p2(message.sourceSub)
        buffer.p3Alt2(message.sourceObj)
        buffer.p2(message.targetSub)
        buffer.p4(message.targetCombinedId)
        buffer.p4Alt1(message.sourceCombinedId)
    }
}
