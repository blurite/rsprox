package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfPlayer
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class IfPlayerEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfPlayer> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfPlayer,
    ) {
        buffer.pStringCp1252(message.playerName)
        buffer.p1Alt2(message.linkType)
        buffer.p1Alt2(message.op)
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p2Alt1(message.sub)
    }
}
