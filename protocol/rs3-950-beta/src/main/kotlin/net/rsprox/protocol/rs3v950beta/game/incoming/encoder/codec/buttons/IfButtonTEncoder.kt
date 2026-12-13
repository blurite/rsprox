package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class IfButtonTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonT> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonT,
    ) {
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p4(message.targetCombinedId)
        buffer.p3(message.targetObj)
        buffer.p2Alt3(message.selectedSub)
        buffer.p3Alt3(message.selectedObj)
        buffer.p2Alt3(message.targetSub)
    }
}
