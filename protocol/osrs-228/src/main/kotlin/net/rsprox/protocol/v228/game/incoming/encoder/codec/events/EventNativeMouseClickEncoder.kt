package net.rsprox.protocol.v228.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseClick
import net.rsprox.protocol.v228.game.incoming.decoder.prot.GameClientProt

internal class EventNativeMouseClickEncoder : MessageEncoder<GameClientProt, EventNativeMouseClick> {
    override val prot: GameClientProt = GameClientProt.EVENT_NATIVE_MOUSE_CLICK

    override fun encode(
        buffer: JagByteBuf,
        message: EventNativeMouseClick,
    ) {
        buffer.p1Alt1(message.code)
        buffer.p2Alt2(message.lastTransmittedMouseClick)
        buffer.p4Alt2((message.y shl 16) or message.x)
    }
}
