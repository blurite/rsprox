package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ApCoordT
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class ApCoordTEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, ApCoordT> {
    override fun encode(
        buffer: JagByteBuf,
        message: ApCoordT,
    ) {
        buffer.p3Alt3(message.selectedObj)
        buffer.p2Alt2(message.selectedSub)
        buffer.p2(message.z)
        buffer.p2Alt3(message.x)
        buffer.p4Alt2(message.selectedCombinedId)
    }
}
