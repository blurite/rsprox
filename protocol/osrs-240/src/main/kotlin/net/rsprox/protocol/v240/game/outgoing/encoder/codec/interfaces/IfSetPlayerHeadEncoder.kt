package net.rsprox.protocol.v240.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerHead
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerHeadEncoder : MessageEncoder<GameServerProt, IfSetPlayerHead> {
    override val prot: GameServerProt = GameServerProt.IF_SETPLAYERHEAD

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerHead,
    ) {
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
