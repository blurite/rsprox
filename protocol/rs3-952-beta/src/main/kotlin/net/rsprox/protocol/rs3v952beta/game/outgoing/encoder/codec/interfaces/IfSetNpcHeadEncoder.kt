package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetNpcHead
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetNpcHeadEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetNpcHead> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetNpcHead,
    ) {
        buffer.p4(message.npcId)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}
