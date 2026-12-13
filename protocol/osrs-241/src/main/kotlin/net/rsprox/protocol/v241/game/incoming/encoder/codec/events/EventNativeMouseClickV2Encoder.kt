package net.rsprox.protocol.v241.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseClickV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v241.game.incoming.decoder.prot.GameClientProt

internal class EventNativeMouseClickV2Encoder : MessageEncoder<GameClientProt, EventNativeMouseClickV2> {
    override val prot: GameClientProt = GameClientProt.EVENT_NATIVE_MOUSE_CLICK_V2

    override fun encode(
        buffer: JagByteBuf,
        message: EventNativeMouseClickV2,
    ) {
        buffer.p2Alt3(message.y)
        buffer.p2Alt3(message.x)
        buffer.p2Alt2((message.lastTransmittedMouseClick shl 1) or message.rightClick.toInt())
        buffer.p1Alt2(message.code)
    }
}
