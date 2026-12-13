package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventNativeMouseClick
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class EventNativeMouseClickEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, EventNativeMouseClick> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventNativeMouseClick,
    ) {
        buffer.p2Alt1(message.y)
        buffer.p2Alt1(message.x)
        buffer.p1Alt1(message.code)
        buffer.p2Alt2(message.lastTransmittedMouseClick)
    }
}
