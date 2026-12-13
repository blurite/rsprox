package net.rsprox.protocol.v240.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlagV2
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class SetMapFlagV2Encoder : MessageEncoder<GameServerProt, SetMapFlagV2> {
    override val prot: GameServerProt = GameServerProt.SET_MAP_FLAG_V2

    override fun encode(
        buffer: JagByteBuf,
        message: SetMapFlagV2,
    ) {
        buffer.p4(message.coordGrid.packed)
    }
}
