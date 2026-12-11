package net.rsprox.protocol.encoder

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock

internal fun initialPlayerPositions(): PlayerInfoInitBlock {
    return PlayerInfoInitBlock(1, CoordGrid(0x10000001), IntArray(2048).also { it[2] = 1 })
}
