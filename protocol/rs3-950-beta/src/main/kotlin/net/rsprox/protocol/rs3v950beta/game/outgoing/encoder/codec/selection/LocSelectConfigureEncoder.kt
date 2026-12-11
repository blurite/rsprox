package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectConfigure
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class LocSelectConfigureEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, LocSelectConfigure> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocSelectConfigure,
    ) {
        buffer.p4Alt2(message.maximumCoordinate)
        buffer.p1Alt2(message.enabled.toInt())
        buffer.p4Alt1(message.id)
        buffer.p4Alt3(message.minimumCoordinate)
        buffer.p1Alt1(message.flags)
    }
}
