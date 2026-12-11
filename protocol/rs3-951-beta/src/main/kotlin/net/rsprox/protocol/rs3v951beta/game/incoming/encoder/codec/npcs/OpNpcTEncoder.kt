package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.npcs.OpNpcT
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class OpNpcTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpNpcT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpNpcT,
    ) {
        buffer.p4Alt1(message.selectedCombinedId)
        buffer.p2Alt3(message.selectedSub)
        buffer.p3(message.selectedObj)
        buffer.p1(message.controlKey)
        buffer.p2Alt2(message.index)
    }
}
