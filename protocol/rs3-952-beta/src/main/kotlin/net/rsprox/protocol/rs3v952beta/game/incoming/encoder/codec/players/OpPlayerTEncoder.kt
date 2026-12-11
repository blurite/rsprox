package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.players.OpPlayerT
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class OpPlayerTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpPlayerT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayerT,
    ) {
        buffer.p2Alt3(message.index)
        buffer.p3Alt3(message.selectedObj)
        buffer.p2Alt1(message.selectedSub)
        buffer.p1(message.controlKey)
        buffer.p4(message.selectedCombinedId)
    }
}
