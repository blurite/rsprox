package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetModel
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetModelEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetModel> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetModel,
    ) {
        buffer.p4(message.combinedId.combinedId)
        buffer.p4Alt2(message.modelId)
    }
}
