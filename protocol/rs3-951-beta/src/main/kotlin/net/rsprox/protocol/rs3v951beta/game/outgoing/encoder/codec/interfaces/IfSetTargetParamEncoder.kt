package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTargetParam
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetTargetParamEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetTargetParam> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetTargetParam,
    ) {
        buffer.p2(message.fromSlot)
        buffer.p2Alt2(message.toSlot)
        buffer.p2Alt2(message.targetParam)
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}
