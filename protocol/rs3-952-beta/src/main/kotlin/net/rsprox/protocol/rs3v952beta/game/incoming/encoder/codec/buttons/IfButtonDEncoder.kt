package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class IfButtonDEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonD> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonD,
    ) {
        buffer.p4(message.targetCombinedId)
        buffer.p2(message.targetSub)
        buffer.p3(message.sourceObj)
        buffer.p2Alt2(message.sourceSub)
        buffer.p3Alt1(message.targetObj)
        buffer.p4(message.sourceCombinedId)
    }
}
