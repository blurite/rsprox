package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetAnim
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetAnimEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetAnim> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetAnim,
    ) {
        buffer.p4(message.animId)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}
