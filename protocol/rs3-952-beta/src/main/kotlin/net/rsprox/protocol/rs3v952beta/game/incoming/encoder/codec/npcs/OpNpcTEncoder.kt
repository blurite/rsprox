package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.npcs.OpNpcT
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class OpNpcTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpNpcT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpNpcT,
    ) {
        buffer.p2Alt2(message.index)
        buffer.p1(message.controlKey)
        buffer.p3Alt1(message.selectedObj)
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p2Alt1(message.selectedSub)
    }
}
