package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ChangeLobby
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class ChangeLobbyEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ChangeLobby> {
    override fun encode(
        buffer: JagByteBuf,
        message: ChangeLobby,
    ) {
        buffer.pStringCp1252(message.host)
        buffer.p2(message.world)
        buffer.p2(message.port)
        buffer.p2(message.alternatePort)
    }
}
