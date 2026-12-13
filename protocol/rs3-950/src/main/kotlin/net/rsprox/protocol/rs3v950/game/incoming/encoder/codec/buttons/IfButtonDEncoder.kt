package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class IfButtonDEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonD> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonD,
    ) {
        buffer.p2Alt1(message.sourceSub)
        buffer.p4Alt2(message.sourceCombinedId)
        buffer.p3Alt1(message.sourceObj)
        buffer.p2Alt1(message.targetSub)
        buffer.p4Alt3(message.targetCombinedId)
        buffer.p3Alt2(message.targetObj)
    }
}
