package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.selection.writeSelectedLocTransform
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectAdd
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class LocSelectAddEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, LocSelectAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocSelectAdd,
    ) {
        buffer.p4Alt1(message.id)
        buffer.p1Alt2(message.shapeRotation)
        buffer.p2Alt3(message.coordinate)
        buffer.writeSelectedLocTransform(message)
    }
}
