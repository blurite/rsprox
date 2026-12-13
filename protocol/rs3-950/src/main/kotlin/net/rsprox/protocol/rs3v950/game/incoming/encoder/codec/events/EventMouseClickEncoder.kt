package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventMouseClick
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class EventMouseClickEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, EventMouseClick> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventMouseClick,
    ) {
        buffer.p4(message.packedPosition)
        buffer.p2(message.buttonAndDelta)
    }
}
