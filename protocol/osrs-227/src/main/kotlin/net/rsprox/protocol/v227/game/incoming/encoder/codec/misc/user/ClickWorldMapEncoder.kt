package net.rsprox.protocol.v227.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.ClickWorldMap
import net.rsprox.protocol.v227.game.incoming.decoder.prot.GameClientProt

internal class ClickWorldMapEncoder : MessageEncoder<GameClientProt, ClickWorldMap> {
    override val prot: GameClientProt = GameClientProt.CLICKWORLDMAP

    override fun encode(
        buffer: JagByteBuf,
        message: ClickWorldMap,
    ) {
        buffer.p4Alt2(message.coordGrid.packed)
    }
}
