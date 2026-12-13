package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetClickMask
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class IfSetClickMaskEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetClickMask> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetClickMask,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p1Alt1(message.enabled.toInt())
    }
}
