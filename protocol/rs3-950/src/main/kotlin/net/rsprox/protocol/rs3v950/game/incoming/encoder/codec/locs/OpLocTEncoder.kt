package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLocT
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class OpLocTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpLocT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpLocT,
    ) {
        buffer.p1Alt2(message.controlKey)
        buffer.p2Alt2(message.x)
        buffer.p2(message.selectedSub)
        buffer.p2Alt3(message.z)
        buffer.p3Alt1(message.selectedObj)
        buffer.p4Alt1(message.id)
        buffer.p4Alt2(message.selectedCombinedId)
    }
}
