package net.rsprox.protocol.game.outgoing.decoder.codec.group

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.group.GroupVarLong
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVarUpdate
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVariable
import net.rsprox.protocol.session.Session

@Consistent
public class GroupVarLongDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<GroupVarLong> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): GroupVarLong {
        val index = buffer.g1()
        val packedGroupVar = buffer.g4()
        val value = buffer.g8()
        return GroupVarLong(
            GroupVarUpdate(
                index,
                packedGroupVar,
                GroupVariable.LongGroupVariable(value),
            ),
        )
    }
}
