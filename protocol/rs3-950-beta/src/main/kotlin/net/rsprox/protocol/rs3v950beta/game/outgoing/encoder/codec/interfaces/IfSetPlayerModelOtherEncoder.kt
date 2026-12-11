package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelOther
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerModelOtherEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerModelOther> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerModelOther,
    ) {
        buffer.p4Alt2(message.secondaryModelId)
        buffer.p2Alt2(message.playerIndex)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}
