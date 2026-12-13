package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventCameraPosition
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class EventCameraPositionEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, EventCameraPosition> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventCameraPosition,
    ) {
        buffer.p2Alt3(message.yaw)
        buffer.p2Alt1(message.pitch)
    }
}
