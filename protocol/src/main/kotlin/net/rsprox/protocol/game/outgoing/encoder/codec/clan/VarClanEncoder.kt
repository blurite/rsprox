package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.VarClan

@Consistent
public class VarClanEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VarClan> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarClan,
    ) {
        buffer.p2(message.id)
        val value = message.value
        require(value is VarClan.UnknownVarClanData) { "VARCLAN stores clan var values as raw bytes" }
        buffer.pdata(value.data)
    }
}
