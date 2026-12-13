package net.rsprox.protocol.v231.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.PlayerSpotAnimSpecificV2
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class PlayerSpotAnimSpecificV2Encoder : MessageEncoder<GameServerProt, PlayerSpotAnimSpecificV2> {
    override val prot: GameServerProt = GameServerProt.PLAYER_SPOTANIM_SPECIFIC_V2

    override fun encode(
        buffer: JagByteBuf,
        message: PlayerSpotAnimSpecificV2,
    ) {
        buffer.p1Alt2(message.slot)
        buffer.p2Alt2(message.index)
        buffer.p2Alt2(message.id)
        buffer.p4Alt2((message.height shl 16) or message.delay)
    }
}
