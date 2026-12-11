package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.MoveScripted
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class MoveScriptedEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, MoveScripted> {
    override fun encode(
        buffer: JagByteBuf,
        message: MoveScripted,
    ) {
        buffer.p2Alt1(message.z)
        buffer.p2Alt1(message.x)
        buffer.p1Alt1(message.mode)
    }
}
