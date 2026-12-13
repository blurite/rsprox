package net.rsprox.protocol.v239.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.map.writePlayerInfoInit
import net.rsprox.protocol.game.outgoing.model.map.RebuildLoginV2
import net.rsprox.protocol.game.outgoing.model.map.StaticRebuildMessageV2
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt

internal class StaticRebuildV2Encoder : MessageEncoder<GameServerProt, StaticRebuildMessageV2> {
    override val prot: GameServerProt = GameServerProt.REBUILD_NORMAL_V3

    override fun encode(
        buffer: JagByteBuf,
        message: StaticRebuildMessageV2,
    ) {
        if (message is RebuildLoginV2) buffer.writePlayerInfoInit(message.playerInfoInitBlock)
        buffer.p2Alt1(message.worldArea)
        buffer.p2Alt2(message.zoneZ)
        buffer.p2Alt2(message.zoneX)
    }
}
