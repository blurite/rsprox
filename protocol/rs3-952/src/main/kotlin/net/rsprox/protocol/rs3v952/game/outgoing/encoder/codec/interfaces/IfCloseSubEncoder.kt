package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfCloseSub
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class IfCloseSubEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfCloseSub> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfCloseSub,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
