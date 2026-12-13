package net.rsprox.protocol.v226.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfMoveSub
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class IfMoveSubEncoder : MessageEncoder<GameServerProt, IfMoveSub> {
    override val prot: GameServerProt = GameServerProt.IF_MOVESUB

    override fun encode(
        buffer: JagByteBuf,
        message: IfMoveSub,
    ) {
        buffer.p4Alt2(message.sourceCombinedId.combinedId)
        buffer.p4Alt2(message.destinationCombinedId.combinedId)
    }
}
