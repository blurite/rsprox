package net.rsprox.protocol.v238.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.AnimSpecific
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class AnimSpecificEncoder : MessageEncoder<GameServerProt, AnimSpecific> {
    override val prot: GameServerProt = GameServerProt.ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: AnimSpecific,
    ) {
        buffer.p1(message.delay)
        buffer.p2Alt3(message.id)
    }
}
