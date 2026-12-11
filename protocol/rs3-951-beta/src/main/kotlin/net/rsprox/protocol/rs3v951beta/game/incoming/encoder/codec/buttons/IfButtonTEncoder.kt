package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class IfButtonTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonT> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonT,
    ) {
        buffer.p3Alt1(message.targetObj)
        buffer.p4(message.targetCombinedId)
        buffer.p2Alt1(message.selectedSub)
        buffer.p2Alt1(message.targetSub)
        buffer.p4(message.selectedCombinedId)
        buffer.p3(message.selectedObj)
    }
}
