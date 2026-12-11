package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfMoveSub
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfMoveSubEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfMoveSub> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfMoveSub,
    ) {
        buffer.p4Alt2(message.sourceCombinedId.combinedId)
        buffer.p4Alt1(message.destinationCombinedId.combinedId)
    }
}
