package net.rsprox.protocol.rs3v951.game.incoming.encoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLocT
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.GameClientProt

internal class OpLocTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, OpLocT> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpLocT,
    ) {
        buffer.p4(message.id)
        buffer.p2Alt3(message.x)
        buffer.p4Alt1(message.selectedCombinedId)
        buffer.p1Alt3(message.controlKey)
        buffer.p2Alt2(message.z)
        buffer.p3Alt1(message.selectedObj)
        buffer.p2Alt3(message.selectedSub)
    }
}
