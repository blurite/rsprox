package net.rsprox.protocol.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.ExitFreecam

@Consistent
public class ExitFreecamEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ExitFreecam> {
    override fun encode(
        buffer: JagByteBuf,
        message: ExitFreecam,
    ) {
    }
}
