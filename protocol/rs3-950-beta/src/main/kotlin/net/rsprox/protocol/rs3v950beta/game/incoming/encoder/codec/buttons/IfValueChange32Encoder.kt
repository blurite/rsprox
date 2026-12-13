package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfValueChange32
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class IfValueChange32Encoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfValueChange32> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfValueChange32,
    ) {
        buffer.p1(message.flags)
        buffer.p4Alt3(message.combinedId)
        buffer.p4Alt2(message.value)
        buffer.p2Alt2(message.sub)
    }
}
