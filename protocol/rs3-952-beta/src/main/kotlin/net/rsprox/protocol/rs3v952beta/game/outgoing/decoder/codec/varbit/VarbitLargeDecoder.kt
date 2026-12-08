package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.varbit

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.VarbitLarge
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.info.npcinfo.updateNpcMorphVarbit
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class VarbitLargeDecoder : ProxyMessageDecoder<VarbitLarge> {
    override val prot: ClientProt = GameServerProt.VARBIT_LARGE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarbitLarge {
        val value = buffer.g4Alt2()
        val id = buffer.g2Alt3()
        session.updateNpcMorphVarbit(id, value)
        return VarbitLarge(
            id,
            value,
        )
    }
}
