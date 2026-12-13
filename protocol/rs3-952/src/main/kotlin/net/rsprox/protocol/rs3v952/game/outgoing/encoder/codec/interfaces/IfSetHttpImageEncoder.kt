package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetHttpImage
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class IfSetHttpImageEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetHttpImage> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetHttpImage,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p4Alt2(message.imageId)
    }
}
