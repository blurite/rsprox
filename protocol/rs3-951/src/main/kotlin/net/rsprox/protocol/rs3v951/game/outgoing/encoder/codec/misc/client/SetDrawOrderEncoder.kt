package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SetDrawOrder
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class SetDrawOrderEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetDrawOrder> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetDrawOrder,
    ) {
        buffer.p1Alt3(message.order)
    }
}
