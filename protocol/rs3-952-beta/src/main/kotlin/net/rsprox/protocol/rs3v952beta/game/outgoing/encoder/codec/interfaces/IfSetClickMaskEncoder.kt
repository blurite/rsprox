package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetClickMask
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class IfSetClickMaskEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetClickMask> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetClickMask,
    ) {
        buffer.p1(message.enabled.toInt())
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
