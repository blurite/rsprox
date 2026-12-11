package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.players

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.players.OpPlayerT
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class OpPlayerTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpPlayerT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpPlayerT,
    ) {
        buffer.p1Alt2(message.controlKey)
        buffer.p2Alt2(message.index)
        buffer.p2Alt2(message.selectedSub)
        buffer.p3(message.selectedObj)
        buffer.p4Alt2(message.selectedCombinedId)
    }
}
