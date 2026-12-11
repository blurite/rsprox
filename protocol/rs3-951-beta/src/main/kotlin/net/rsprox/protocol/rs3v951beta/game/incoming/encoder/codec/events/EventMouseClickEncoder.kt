package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventMouseClick
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class EventMouseClickEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, EventMouseClick> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventMouseClick,
    ) {
        buffer.p2Alt1(message.buttonAndDelta)
        buffer.p4Alt3(message.packedPosition)
    }
}
