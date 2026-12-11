package net.rsprox.protocol.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.UpdatePlayerModel

@Consistent
public class UpdatePlayerModelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, UpdatePlayerModel> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdatePlayerModel,
    ) {
        require(message.getIdentKitsByteArray().size == 7 && message.getColoursByteArray().size == 5)
        buffer.p1(message.bodyType)
        buffer.pdata(message.getIdentKitsByteArray())
        buffer.pdata(message.getColoursByteArray())
    }
}
