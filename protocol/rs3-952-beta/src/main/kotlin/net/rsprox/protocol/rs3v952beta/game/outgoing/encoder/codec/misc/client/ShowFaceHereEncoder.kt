package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ShowFaceHere
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class ShowFaceHereEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ShowFaceHere> {
    override fun encode(
        buffer: JagByteBuf,
        message: ShowFaceHere,
    ) {
        buffer.p1Alt2(message.enabled.toInt())
    }
}
