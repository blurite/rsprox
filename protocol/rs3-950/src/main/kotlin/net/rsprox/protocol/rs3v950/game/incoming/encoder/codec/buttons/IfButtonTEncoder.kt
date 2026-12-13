package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class IfButtonTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfButtonT> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfButtonT,
    ) {
        buffer.p2Alt2(message.selectedSub)
        buffer.p3Alt2(message.selectedObj)
        buffer.p4Alt2(message.targetCombinedId)
        buffer.p2(message.targetSub)
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p3Alt1(message.targetObj)
    }
}
