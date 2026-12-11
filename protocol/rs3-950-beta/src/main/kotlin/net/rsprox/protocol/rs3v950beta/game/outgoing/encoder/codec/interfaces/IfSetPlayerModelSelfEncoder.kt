package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelSelf
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelSelfEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerModelSelf> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelSelf,
    ) {
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
