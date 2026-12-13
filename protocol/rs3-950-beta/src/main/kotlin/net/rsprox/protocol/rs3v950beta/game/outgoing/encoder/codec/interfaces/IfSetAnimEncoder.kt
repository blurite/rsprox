package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetAnim
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetAnimEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetAnim> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetAnim,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p4Alt3(message.animId)
    }
}
