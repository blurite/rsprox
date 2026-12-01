package net.rsprox.protocol.world

import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoDecoder
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2Decoder
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoDecoder

public class World(
    public val npcInfo: NpcInfoDecoder,
    public val playerInfoV2: PlayerInfoV2Decoder,
    public val worldEntity: WorldEntityInfoDecoder,
    public val sizeX: Int = 16384,
    public val sizeZ: Int = 16384,
) {
    public var baseX: Int = 0
    public var baseZ: Int = 0
    public var level: Int = 0
}
