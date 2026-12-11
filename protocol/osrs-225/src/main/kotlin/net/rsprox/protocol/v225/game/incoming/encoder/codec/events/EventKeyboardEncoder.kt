package net.rsprox.protocol.v225.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventKeyboard
import net.rsprox.protocol.v225.game.incoming.decoder.prot.GameClientProt

internal class EventKeyboardEncoder : MessageEncoder<GameClientProt, EventKeyboard> {
    override val prot: GameClientProt = GameClientProt.EVENT_KEYBOARD

    override fun encode(
        buffer: JagByteBuf,
        message: EventKeyboard,
    ) {
        message.keysPressed.asByteArray().forEachIndexed { index, key ->
            // The client writes zero for all deltas following the first key.
            buffer.p1Alt1(key.toInt())
            buffer.p3Alt2(if (index == 0) message.lastTransmittedKeyPress else 0)
        }
    }
}
