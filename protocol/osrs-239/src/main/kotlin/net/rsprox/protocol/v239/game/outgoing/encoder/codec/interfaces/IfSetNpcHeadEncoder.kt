package net.rsprox.protocol.v239.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHead
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt

internal class IfSetNpcHeadEncoder : MessageEncoder<GameServerProt, IfSetNpcHead> {
    override val prot: GameServerProt = GameServerProt.IF_SETNPCHEAD

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetNpcHead,
    ) {
        buffer.p4(message.combinedId.combinedId)
        buffer.p2Alt3(message.npc)
    }
}
