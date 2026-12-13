package net.rsprox.protocol.v235.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHeadActive
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt

internal class IfSetNpcHeadActiveEncoder : MessageEncoder<GameServerProt, IfSetNpcHeadActive> {
    override val prot: GameServerProt = GameServerProt.IF_SETNPCHEAD_ACTIVE

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetNpcHeadActive,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p2Alt1(message.index)
    }
}
