package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetGraphic
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetGraphicEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetGraphic> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetGraphic,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p4Alt1(message.graphicId)
    }
}
