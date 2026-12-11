package net.rsprox.protocol.v223.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseClick
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt

internal class EventNativeMouseClickEncoder : MessageEncoder<GameClientProt, EventNativeMouseClick> {
    override val prot: GameClientProt = GameClientProt.EVENT_NATIVE_MOUSE_CLICK

    override fun encode(
        buffer: JagByteBuf,
        message: EventNativeMouseClick,
    ) {
        buffer.p4Alt3((message.y shl 16) or message.x)
        buffer.p1Alt3(message.code)
        buffer.p2Alt3(message.lastTransmittedMouseClick)
    }
}
