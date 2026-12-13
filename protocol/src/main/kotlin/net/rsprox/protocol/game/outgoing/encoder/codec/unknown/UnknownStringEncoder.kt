package net.rsprox.protocol.game.outgoing.encoder.codec.unknown

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.unknown.UnknownString

@Consistent
public class UnknownStringEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UnknownString> {
    override fun encode(
        buffer: JagByteBuf,
        message: UnknownString,
    ) {
        buffer.pjstr(message.string)
    }
}
