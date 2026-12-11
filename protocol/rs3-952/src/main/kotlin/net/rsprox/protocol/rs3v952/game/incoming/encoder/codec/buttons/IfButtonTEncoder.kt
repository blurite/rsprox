package net.rsprox.protocol.rs3v952.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt

internal class IfButtonTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonT> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonT,
    ) {
        buffer.p2Alt2(message.selectedSub)
        buffer.p4Alt1(message.selectedCombinedId)
        buffer.p4Alt1(message.targetCombinedId)
        buffer.p3Alt2(message.selectedObj)
        buffer.p2Alt1(message.targetSub)
        buffer.p3(message.targetObj)
    }
}
