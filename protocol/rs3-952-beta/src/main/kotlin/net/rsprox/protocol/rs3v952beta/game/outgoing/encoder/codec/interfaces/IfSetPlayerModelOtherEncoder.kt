package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelOther
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelOtherEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerModelOther> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelOther,
    ) {
        buffer.p4Alt2(message.secondaryModelId)
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p2Alt1(message.playerIndex)
    }
}
