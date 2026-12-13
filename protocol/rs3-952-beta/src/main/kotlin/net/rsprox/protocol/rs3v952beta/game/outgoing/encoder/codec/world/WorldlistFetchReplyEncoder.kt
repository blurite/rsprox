package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.world

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.world.writeWorldListChunk
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class WorldlistFetchReplyEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, WorldlistFetchReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: WorldlistFetchReply,
    ) {
        buffer.writeWorldListChunk(message)
    }
}
