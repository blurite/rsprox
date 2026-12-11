package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadIgnoreWorn
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPlayerHeadIgnoreWornEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPlayerHeadIgnoreWorn> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPlayerHeadIgnoreWorn,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p2(message.appearanceId)
        buffer.p2Alt3(message.playerIndex)
        buffer.p2Alt3((message.appearanceId ushr Short.SIZE_BITS))
    }
}
