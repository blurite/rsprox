package net.rsprox.protocol.v233.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.AnimSpecific
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class AnimSpecificEncoder : MessageEncoder<GameServerProt, AnimSpecific> {
    override val prot: GameServerProt = GameServerProt.ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: AnimSpecific,
    ) {
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.delay)
    }
}
