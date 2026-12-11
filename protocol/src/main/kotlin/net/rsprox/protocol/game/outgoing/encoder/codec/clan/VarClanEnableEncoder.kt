package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.VarClanEnable

@Consistent
public class VarClanEnableEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VarClanEnable> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarClanEnable,
    ) {
    }
}
