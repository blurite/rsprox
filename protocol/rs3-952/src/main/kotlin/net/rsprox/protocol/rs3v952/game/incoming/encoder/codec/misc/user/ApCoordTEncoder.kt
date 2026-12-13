package net.rsprox.protocol.rs3v952.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ApCoordT
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt

internal class ApCoordTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, ApCoordT> {
    override fun encode(
        buffer: JagByteBuf,
        message: ApCoordT,
    ) {
        buffer.p2Alt3(message.z)
        buffer.p3Alt2(message.selectedObj)
        buffer.p4(message.selectedCombinedId)
        buffer.p2Alt1(message.x)
        buffer.p2(message.selectedSub)
    }
}
