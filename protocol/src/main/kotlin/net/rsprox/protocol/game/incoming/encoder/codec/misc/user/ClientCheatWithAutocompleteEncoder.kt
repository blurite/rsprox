package net.rsprox.protocol.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.toInt

@Consistent
public class ClientCheatWithAutocompleteEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ClientCheat> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClientCheat,
    ) {
        buffer.pjstr(message.command)
        message.autocomplete?.let { buffer.p1(it.toInt()) }
    }
}
