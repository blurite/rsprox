package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfPlayer
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class IfPlayerEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfPlayer> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfPlayer,
    ) {
        buffer.p2Alt3(message.sub)
        buffer.pStringCp1252(message.playerName)
        buffer.p1Alt3(message.linkType)
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p1Alt1(message.op)
    }
}
