package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class LocAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, LocAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocAnimSpecific,
    ) {
        buffer.p4Alt3(message.coordinate)
        buffer.p4Alt1(message.animation)
        buffer.p1(message.delay)
        buffer.p1Alt1(message.shapeRotation)
    }
}
