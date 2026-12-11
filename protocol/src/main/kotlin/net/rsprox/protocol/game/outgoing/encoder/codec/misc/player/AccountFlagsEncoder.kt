package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.AccountFlags

@Consistent
public class AccountFlagsEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, AccountFlags> {
    override fun encode(
        buffer: JagByteBuf,
        message: AccountFlags,
    ) {
        buffer.p8(message.flags)
    }
}
