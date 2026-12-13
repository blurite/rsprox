package net.rsprox.protocol.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.CloseModal

@Consistent
public class CloseModalEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, CloseModal> {
    override fun encode(
        buffer: JagByteBuf,
        message: CloseModal,
    ) {
    }
}
