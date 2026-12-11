package net.rsprox.protocol.rs3v951.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventNativeMouseClick
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.GameClientProt

internal class EventNativeMouseClickEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, EventNativeMouseClick> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventNativeMouseClick,
    ) {
        buffer.p4Alt3((message.y shl Short.SIZE_BITS) or message.x)
        buffer.p2Alt3(message.lastTransmittedMouseClick)
        buffer.p1(message.code)
    }
}
