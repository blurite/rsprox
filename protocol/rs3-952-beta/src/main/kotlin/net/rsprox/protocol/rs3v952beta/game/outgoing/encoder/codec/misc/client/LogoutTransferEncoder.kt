package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.LogoutTransfer
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class LogoutTransferEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, LogoutTransfer> {
    override fun encode(
        buffer: JagByteBuf,
        message: LogoutTransfer,
    ) {
        buffer.p2(message.world)
        buffer.pjstr(message.host)
        buffer.p2(message.port)
        buffer.p2(message.alternatePort)
        buffer.p1(message.transferFlag)
    }
}
