package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadIgnoreWorn
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerHeadIgnoreWornEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerHeadIgnoreWorn> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerHeadIgnoreWorn,
    ) {
        buffer.p2Alt2(message.playerIndex)
        buffer.p2Alt1((message.appearanceId ushr Short.SIZE_BITS))
        buffer.p2Alt2(message.appearanceId)
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}
