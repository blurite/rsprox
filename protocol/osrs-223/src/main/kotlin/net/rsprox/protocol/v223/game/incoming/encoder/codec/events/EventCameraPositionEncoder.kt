package net.rsprox.protocol.v223.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventCameraPosition
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class EventCameraPositionEncoder : MessageEncoder<GameClientProt, EventCameraPosition> {
    override val prot: GameClientProt = GameClientProt.EVENT_CAMERA_POSITION

    override fun encode(
        buffer: JagByteBuf,
        message: EventCameraPosition,
    ) {
        buffer.p2Alt2(message.angleY)
        buffer.p2Alt3(message.angleX)
    }
}
