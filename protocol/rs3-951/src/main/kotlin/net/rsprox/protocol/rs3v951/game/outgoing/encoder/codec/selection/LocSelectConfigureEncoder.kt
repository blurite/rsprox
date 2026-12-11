package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectConfigure
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class LocSelectConfigureEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, LocSelectConfigure> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocSelectConfigure,
    ) {
        buffer.p4Alt2(message.maximumCoordinate)
        buffer.p4Alt3(message.minimumCoordinate)
        buffer.p1Alt1(message.flags)
        buffer.p1Alt3(message.enabled.toInt())
        buffer.p4Alt3(message.id)
    }
}
