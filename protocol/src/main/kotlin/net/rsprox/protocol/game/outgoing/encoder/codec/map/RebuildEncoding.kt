package net.rsprox.protocol.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock
import net.rsprox.protocol.game.outgoing.model.map.util.BuildArea
import net.rsprox.protocol.toInt

public fun JagByteBuf.writePlayerInfoInit(block: PlayerInfoInitBlock) {
    require(block.localPlayerIndex in 1..<PLAYER_SLOTS) { "Invalid local player index" }
    buffer.ensureWritable((30 + 18 * (PLAYER_SLOTS - 2) + 7) / 8)
    buffer.toBitBuf().use { bits ->
        bits.pBits(30, block.localPlayerCoord.packed)
        for (index in 1..<PLAYER_SLOTS) {
            if (index != block.localPlayerIndex) bits.pBits(18, block.getLowResolutionPosition(index).packed)
        }
    }
}

public fun JagByteBuf.writeBuildArea(area: BuildArea) {
    val mapsquares = mutableSetOf<Int>()
    var bitCount = 0
    area.forEachZone { zone ->
        bitCount++
        if (!zone.invalid) {
            mapsquares.add(zone.mapsquareId)
            bitCount += 26
        }
    }
    p2(mapsquares.size)
    writeBuildAreaZones(area, bitCount)
}

private fun JagByteBuf.writeBuildAreaZones(
    area: BuildArea,
    bitCount: Int,
) {
    buffer.ensureWritable((bitCount + 7) / 8)
    buffer.toBitBuf().use { bits ->
        area.forEachZone { zone ->
            bits.pBits(1, (!zone.invalid).toInt())
            if (!zone.invalid) bits.pBits(26, zone.packed)
        }
    }
}

public fun JagByteBuf.writeXteaKeys(keys: List<XteaKey>) {
    keys.forEach { key -> key.key.forEach { p4(it) } }
}

public fun JagByteBuf.writeLegacyBuildArea(
    area: BuildArea,
    keys: List<XteaKey>,
) {
    require(keys.size <= UShort.MAX_VALUE.toInt()) { "Too many rebuild map keys" }
    p2(keys.size)
    var bitCount = 0
    area.forEachZone { zone -> bitCount += if (zone.invalid) 1 else 27 }
    writeBuildAreaZones(area, bitCount)
    writeXteaKeys(keys)
}

private const val PLAYER_SLOTS = 2048
