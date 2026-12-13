package net.rsprox.protocol.v242.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class IfSetTextEncoder : MessageEncoder<GameServerProt, IfSetText> {
    override val prot: GameServerProt = GameServerProt.IF_SETTEXT

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetText,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.pjstr(message.text)
    }
}
