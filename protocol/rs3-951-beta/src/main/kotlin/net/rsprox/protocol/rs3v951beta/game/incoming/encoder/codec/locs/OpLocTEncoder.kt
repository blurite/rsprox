package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLocT
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class OpLocTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpLocT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpLocT,
    ) {
        buffer.p4Alt2(message.id)
        buffer.p3Alt2(message.selectedObj)
        buffer.p2Alt2(message.x)
        buffer.p2(message.z)
        buffer.p4Alt2(message.selectedCombinedId)
        buffer.p1(message.controlKey)
        buffer.p2Alt1(message.selectedSub)
    }
}
