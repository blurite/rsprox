package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLocT
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class OpLocTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpLocT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpLocT,
    ) {
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p2Alt1(message.z)
        buffer.p2(message.selectedSub)
        buffer.p4(message.id)
        buffer.p1(message.controlKey)
        buffer.p3(message.selectedObj)
        buffer.p2Alt1(message.x)
    }
}
