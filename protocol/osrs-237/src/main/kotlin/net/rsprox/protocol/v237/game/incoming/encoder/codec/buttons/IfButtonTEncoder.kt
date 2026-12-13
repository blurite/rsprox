package net.rsprox.protocol.v237.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.v237.game.incoming.decoder.prot.GameClientProt

internal class IfButtonTEncoder : MessageEncoder<GameClientProt, IfButtonT> {
    override val prot: GameClientProt = GameClientProt.IF_BUTTONT

    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonT,
    ) {
        buffer.p2(message.selectedSub)
        buffer.p2(message.targetObj)
        buffer.p4(message.targetCombinedId)
        buffer.p2(message.targetSub)
        buffer.p2(message.selectedObj)
        buffer.p4Alt1(message.selectedCombinedId)
    }
}
