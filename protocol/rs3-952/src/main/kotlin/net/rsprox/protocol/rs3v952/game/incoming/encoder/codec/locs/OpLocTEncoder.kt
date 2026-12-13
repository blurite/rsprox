package net.rsprox.protocol.rs3v952.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLocT
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt

internal class OpLocTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpLocT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpLocT,
    ) {
        buffer.p2(message.x)
        buffer.p2Alt2(message.z)
        buffer.p1(message.controlKey)
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p2Alt2(message.selectedSub)
        buffer.p4(message.id)
        buffer.p3Alt1(message.selectedObj)
    }
}
