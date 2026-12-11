package net.rsprox.protocol.v224.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.map.writePlayerInfoInit
import net.rsprox.protocol.game.outgoing.encoder.codec.map.writeXteaKeys
import net.rsprox.protocol.game.outgoing.model.map.RebuildLogin
import net.rsprox.protocol.game.outgoing.model.map.StaticRebuildMessage
import net.rsprox.protocol.v224.game.outgoing.decoder.prot.GameServerProt

internal class StaticRebuildEncoder : MessageEncoder<GameServerProt, StaticRebuildMessage> {
    override val prot: GameServerProt = GameServerProt.REBUILD_NORMAL_V2

    override fun encode(
        buffer: JagByteBuf,
        message: StaticRebuildMessage,
    ) {
        if (message is RebuildLogin) buffer.writePlayerInfoInit(message.playerInfoInitBlock)
        buffer.p2Alt1(message.zoneZ)
        buffer.p2Alt3(message.worldArea)
        buffer.p2Alt2(message.zoneX)
        require(message.keys.size <= UShort.MAX_VALUE.toInt())
        buffer.p2(message.keys.size)
        buffer.writeXteaKeys(message.keys)
    }
}
