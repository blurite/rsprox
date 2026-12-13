package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.players.OpPlayerT
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class OpPlayerTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpPlayerT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayerT,
    ) {
        buffer.p1Alt1(message.controlKey)
        buffer.p4Alt1(message.selectedCombinedId)
        buffer.p2Alt1(message.index)
        buffer.p3Alt1(message.selectedObj)
        buffer.p2Alt1(message.selectedSub)
    }
}
