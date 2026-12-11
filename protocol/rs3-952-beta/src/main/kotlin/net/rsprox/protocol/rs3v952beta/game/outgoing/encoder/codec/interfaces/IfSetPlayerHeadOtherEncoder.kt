package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadOther
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerHeadOtherEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerHeadOther> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerHeadOther,
    ) {
        buffer.p2(message.playerIndex)
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p4Alt2(message.secondaryModelId)
    }
}
