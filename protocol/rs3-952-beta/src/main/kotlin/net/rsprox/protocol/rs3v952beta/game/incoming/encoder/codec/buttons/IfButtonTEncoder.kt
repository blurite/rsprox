package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class IfButtonTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonT> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonT,
    ) {
        buffer.p4(message.selectedCombinedId)
        buffer.p3Alt1(message.selectedObj)
        buffer.p2Alt3(message.targetSub)
        buffer.p4Alt1(message.targetCombinedId)
        buffer.p3(message.targetObj)
        buffer.p2Alt1(message.selectedSub)
    }
}
