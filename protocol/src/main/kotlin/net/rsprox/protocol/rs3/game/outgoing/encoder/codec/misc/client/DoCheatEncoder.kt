package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.DoCheat

@Consistent
public class DoCheatEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, DoCheat> {
    override fun encode(
        buffer: JagByteBuf,
        message: DoCheat,
    ) {
        buffer.pStringCp1252(message.command)
    }
}
