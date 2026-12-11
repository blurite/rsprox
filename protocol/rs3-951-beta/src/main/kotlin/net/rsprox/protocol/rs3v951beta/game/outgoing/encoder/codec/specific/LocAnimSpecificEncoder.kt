package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class LocAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, LocAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocAnimSpecific,
    ) {
        buffer.p4Alt3(message.animation)
        buffer.p1Alt3(message.shapeRotation)
        buffer.p1(message.delay)
        buffer.p4Alt2(message.coordinate)
    }
}
