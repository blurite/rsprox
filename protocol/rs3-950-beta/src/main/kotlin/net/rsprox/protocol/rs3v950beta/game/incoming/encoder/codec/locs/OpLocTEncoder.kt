package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLocT
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class OpLocTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpLocT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpLocT,
    ) {
        buffer.p2Alt3(message.x)
        buffer.p1Alt1(message.controlKey)
        buffer.p2Alt3(message.selectedSub)
        buffer.p4Alt3(message.selectedCombinedId)
        buffer.p2(message.z)
        buffer.p3Alt2(message.selectedObj)
        buffer.p4Alt1(message.id)
    }
}
