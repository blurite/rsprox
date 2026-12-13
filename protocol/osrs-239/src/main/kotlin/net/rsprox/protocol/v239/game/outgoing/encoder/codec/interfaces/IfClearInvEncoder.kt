package net.rsprox.protocol.v239.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfClearInv
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt

internal class IfClearInvEncoder : MessageEncoder<GameServerProt, IfClearInv> {
    override val prot: GameServerProt = GameServerProt.IF_CLEARINV

    override fun encode(
        buffer: JagByteBuf,
        message: IfClearInv,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
