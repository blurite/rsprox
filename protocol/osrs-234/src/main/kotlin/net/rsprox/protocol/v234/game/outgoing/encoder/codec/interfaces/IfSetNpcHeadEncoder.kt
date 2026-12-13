package net.rsprox.protocol.v234.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHead
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt

internal class IfSetNpcHeadEncoder : MessageEncoder<GameServerProt, IfSetNpcHead> {
    override val prot: GameServerProt = GameServerProt.IF_SETNPCHEAD

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetNpcHead,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p2Alt1(message.npc)
    }
}
